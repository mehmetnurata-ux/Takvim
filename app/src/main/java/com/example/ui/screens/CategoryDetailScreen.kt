@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package com.example.ui.screens

import android.app.Activity
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.LocalOverscrollConfiguration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.view.WindowCompat
import coil.compose.AsyncImage
import com.example.ui.components.AppConfirmationDialog
import com.example.ui.components.AppTopBar
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.components.CardEditorialVerticalAccent
import com.example.ui.components.CardGlassHorizontalDivider
import com.example.ui.components.DeskClockDisplay
import com.example.ui.components.DeskClockStyle
import com.example.ui.components.ReaderProgressSnapshot
import com.example.ui.components.SleepStatusHeaderPanel
import com.example.ui.components.loadReaderProgressSnapshot
import com.example.ui.components.readerProgressRevision
import com.example.ui.theme.CardCounterOrange
import com.example.ui.theme.LocalActualTurkishFontFamily
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.ClockColorPalettes
import com.example.util.SearchEngine
import com.example.util.SleepSessionManager
import com.example.util.WeatherRepository
import com.example.util.rememberBluetoothHeadsetStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

/**
 * Category Detail Screen showing zikirs in the category with:
 * - Category Header Card at the top (with Edit & Delete action buttons on the right)
 * - Clean title bar with Close (X) icon on the right
 * - Floating + button at bottom-right for adding new Esma/Zikir
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryDetailScreen(
    category: CategoryItem,
    categoryType: String,
    themeColor: Color,
    cardColorId: String = "slate",
    isMixedColors: Boolean = false,
    cardViewMode: String = "full",
    fullCardStyle: String = "style_1",
    searchQuery: String = "",
    bottomOverlayPadding: Dp = 0.dp,
    scrollToTopTrigger: Int = 0,
    shouldFocusSearch: Boolean = false,
    onSearchFocused: () -> Unit = {},
    onAddZikirClick: () -> Unit,
    onZikirClick: (CustomZikir) -> Unit,
    onZikirResumeClick: (CustomZikir, ReaderProgressSnapshot) -> Unit = { zikir, _ -> onZikirClick(zikir) },
    onCoreEsmaClick: (Int) -> Unit = {},
    onCategoryUpdated: (CategoryItem) -> Unit,
    onCategoryDeleted: () -> Unit,
    onBack: () -> Unit,
    onScrollStateChange: (Boolean) -> Unit = {},
    onFullTuvalActiveChange: (Boolean) -> Unit = {},
    onFullTuvalBackdropColorChange: (Color?) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var isEditingCategory by rememberSaveable { mutableStateOf(false) }
    var isAddingSubCategory by rememberSaveable { mutableStateOf(false) }
    var showDeleteConfirmDialog by rememberSaveable { mutableStateOf(false) }
    var selectedSubCategoryId by rememberSaveable(category.id) {
        mutableStateOf(CategoryNavigationStore.getSelectedSubCategoryId(category.id))
    }
    var subSearchQuery by rememberSaveable(category.id) { mutableStateOf("") }
    var isCatCanvasSearchOpen by rememberSaveable(category.id) { mutableStateOf(false) }
    var debouncedSubSearchQuery by rememberSaveable(category.id) { mutableStateOf("") }
    var unifiedSubSearchResults by remember { mutableStateOf(emptyList<UnifiedSearchResult>()) }
    var isSubSearchCalculating by remember { mutableStateOf(false) }

    LaunchedEffect(subSearchQuery) {
        if (subSearchQuery.isBlank()) {
            debouncedSubSearchQuery = ""
            unifiedSubSearchResults = emptyList()
            isSubSearchCalculating = false
        } else {
            delay(40)
            isSubSearchCalculating = true
            val queryToRun = subSearchQuery
            val results = withContext(Dispatchers.Default) {
                SearchEngine.searchAll(queryToRun)
            }
            unifiedSubSearchResults = results
            debouncedSubSearchQuery = queryToRun
            isSubSearchCalculating = false
        }
    }

    val subSearchFocusRequester = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    var draggedSubCategoryId by remember { mutableStateOf<String?>(null) }
    var subDragOffsetY by remember { mutableFloatStateOf(0f) }
    var isSubSettling by remember { mutableStateOf(false) }
    val subSettleAnim = remember { Animatable(0f) }
    val haptic = LocalHapticFeedback.current
    val context = LocalContext.current

    LaunchedEffect(shouldFocusSearch) {
        if (shouldFocusSearch) {
            isCatCanvasSearchOpen = true
            try {
                subSearchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (_: Exception) {}
            onSearchFocused()
        }
    }

    val categories = CategoryDataStore.getCategories(categoryType)
    val currentCategory = CategoryDataStore.findCategoryById(categoryType, category.id) ?: category
    val isProtectedCategory = CategoryDataStore.isProtectedCategory(currentCategory)

    val selectedSubCategoryItem = remember(selectedSubCategoryId, currentCategory) {
        if (selectedSubCategoryId != null) {
            currentCategory.subCategories.find { it.id == selectedSubCategoryId }
        } else null
    }

    if (selectedSubCategoryItem != null) {
        CategoryDetailScreen(
            category = selectedSubCategoryItem,
            categoryType = categoryType,
            themeColor = themeColor,
            cardColorId = cardColorId,
            isMixedColors = isMixedColors,
            cardViewMode = cardViewMode,
            fullCardStyle = fullCardStyle,
            searchQuery = subSearchQuery.ifBlank { searchQuery },
            bottomOverlayPadding = bottomOverlayPadding,
            scrollToTopTrigger = scrollToTopTrigger,
            shouldFocusSearch = shouldFocusSearch,
            onSearchFocused = onSearchFocused,
            onAddZikirClick = onAddZikirClick,
            onZikirClick = onZikirClick,
            onZikirResumeClick = onZikirResumeClick,
            onCoreEsmaClick = onCoreEsmaClick,
            onCategoryUpdated = { updatedSub ->
                CategoryNavigationStore.saveSelectedSubCategory(currentCategory.id, updatedSub.id)
                selectedSubCategoryId = updatedSub.id
                val updatedSubList = currentCategory.subCategories.toMutableList()
                val idx = updatedSubList.indexOfFirst { it.id == updatedSub.id }
                if (idx != -1) {
                    updatedSubList[idx] = updatedSub
                    onCategoryUpdated(currentCategory.copy(subCategories = updatedSubList))
                }
            },
            onCategoryDeleted = {
                CategoryNavigationStore.saveSelectedSubCategory(currentCategory.id, null)
                selectedSubCategoryId = null
            },
            onBack = {
                CategoryNavigationStore.saveSelectedSubCategory(currentCategory.id, null)
                selectedSubCategoryId = null
            },
            onScrollStateChange = onScrollStateChange,
            onFullTuvalActiveChange = onFullTuvalActiveChange,
            onFullTuvalBackdropColorChange = onFullTuvalBackdropColorChange,
            modifier = modifier
        )
        return
    }

    if (isEditingCategory) {
        AddCategoryScreen(
            categoryType = categoryType,
            themeColor = themeColor,
            editingCategory = category,
            onCategorySaved = { updated ->
                onCategoryUpdated(updated)
                isEditingCategory = false
            },
            onBack = { isEditingCategory = false }
        )
        return
    }

    if (isAddingSubCategory) {
        AddCategoryScreen(
            categoryType = categoryType,
            themeColor = themeColor,
            editingCategory = null,
            parentCategoryId = currentCategory.id,
            onCategorySaved = { newSubCat ->
                val updatedSubs = currentCategory.subCategories.toMutableList()
                val existingIdx = updatedSubs.indexOfFirst { it.id == newSubCat.id }
                if (existingIdx != -1) {
                    updatedSubs[existingIdx] = newSubCat
                } else {
                    updatedSubs.add(newSubCat)
                }
                onCategoryUpdated(currentCategory.copy(subCategories = updatedSubs))
                isAddingSubCategory = false
            },
            onBack = { isAddingSubCategory = false }
        )
        return
    }

    val htmlRegex = remember { Regex("<[^>]*>") }

    if (showDeleteConfirmDialog && !isProtectedCategory) {
        AppConfirmationDialog(
            title = "Onay",
            message = "\"${category.name.replace(htmlRegex, "")}\" kategorisini ve içerisindeki tüm notları silmek istediğinizden emin misiniz?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            onConfirm = {
                showDeleteConfirmDialog = false
                CategoryDataStore.deleteCategory(categoryType, category.id)
                onCategoryDeleted()
            },
            onDismiss = { showDeleteConfirmDialog = false },
            themeColor = themeColor
        )
    }

    val categoryIndex = categories.indexOfFirst { it.id == currentCategory.id }.coerceAtLeast(0)
    val headerCardColor = getCardBackgroundColor(
        index = categoryIndex,
        isMixedColors = isMixedColors,
        cardColorId = cardColorId
    )

    val subStatusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val subTopBarEstimatedHeight = subStatusBarHeight + 56.dp
    val initialSubIndex = remember(currentCategory.id) {
        CategoryNavigationStore.getSubCategoryListIndex(currentCategory.id)
    }
    val initialSubOffset = remember(currentCategory.id) {
        CategoryNavigationStore.getSubCategoryListOffset(currentCategory.id)
    }
    val subListState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialSubIndex,
        initialFirstVisibleItemScrollOffset = initialSubOffset
    )

    LaunchedEffect(subListState.firstVisibleItemIndex, subListState.firstVisibleItemScrollOffset) {
        CategoryNavigationStore.saveSubCategoryListPosition(
            currentCategory.id,
            subListState.firstVisibleItemIndex,
            subListState.firstVisibleItemScrollOffset
        )
    }

    val canScrollSubToTop = remember(subListState) {
        derivedStateOf {
            subListState.firstVisibleItemIndex > 0 || subListState.firstVisibleItemScrollOffset > 0
        }
    }

    val coroutineScope = rememberCoroutineScope()

    var isSubHeaderVisible by remember { mutableStateOf(false) }
    var isSubGestureActive by remember { mutableStateOf(false) }
    var activeSubGestureCanToggleHeaderCard by remember { mutableStateOf(false) }
    var activeSubGestureHandledToggle by remember { mutableStateOf(false) }
    var subDragAccumulated by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(subListState.isScrollInProgress) {
        if (!subListState.isScrollInProgress) {
            isSubGestureActive = false
            activeSubGestureHandledToggle = false
            subDragAccumulated = 0f
        }
    }

    val subNestedScrollConnection = remember(subListState, isSubHeaderVisible, draggedSubCategoryId) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (draggedSubCategoryId != null) return Offset.Zero
                val delta = available.y
                if (!isSubGestureActive && source == NestedScrollSource.Drag) {
                    isSubGestureActive = true
                    activeSubGestureHandledToggle = false
                    subDragAccumulated = 0f
                    activeSubGestureCanToggleHeaderCard = (isSubHeaderVisible || (subListState.firstVisibleItemIndex == 0 && subListState.firstVisibleItemScrollOffset <= 4))
                }

                if (activeSubGestureHandledToggle) {
                    return Offset(0f, available.y)
                }

                if (source == NestedScrollSource.Drag) {
                    if (isSubHeaderVisible) {
                        if (delta < 0f) {
                            subDragAccumulated += delta
                            if (delta < -4f || subDragAccumulated < -16f) {
                                isSubHeaderVisible = false
                                activeSubGestureHandledToggle = true
                                coroutineScope.launch {
                                    subListState.scrollToItem(0, 0)
                                }
                            }
                            return Offset(0f, available.y)
                        } else if (delta > 0f) {
                            return Offset.Zero
                        }
                    } else if (activeSubGestureCanToggleHeaderCard) {
                        if (delta > 0f) {
                            subDragAccumulated += delta
                            if (delta > 6f || subDragAccumulated > 18f) {
                                isSubHeaderVisible = true
                                activeSubGestureHandledToggle = true
                                coroutineScope.launch {
                                    subListState.scrollToItem(0, 0)
                                }
                            }
                            return Offset(0f, available.y)
                        } else if (delta < -4f) {
                            activeSubGestureCanToggleHeaderCard = false
                        }
                    }
                }
                return Offset.Zero
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (activeSubGestureHandledToggle) {
                    activeSubGestureHandledToggle = false
                    isSubGestureActive = false
                    subDragAccumulated = 0f
                    return available
                }
                if (isSubHeaderVisible && activeSubGestureCanToggleHeaderCard && available.y < -150f) {
                    isSubHeaderVisible = false
                    activeSubGestureHandledToggle = false
                    isSubGestureActive = false
                    subDragAccumulated = 0f
                    coroutineScope.launch {
                        subListState.scrollToItem(0, 0)
                    }
                    return available
                }
                activeSubGestureHandledToggle = false
                isSubGestureActive = false
                subDragAccumulated = 0f
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                activeSubGestureHandledToggle = false
                isSubGestureActive = false
                subDragAccumulated = 0f
                return Velocity.Zero
            }
        }
    }

    val isSubScrolledAwayFromTop by remember {
        derivedStateOf {
            subListState.firstVisibleItemIndex > 0 || subListState.firstVisibleItemScrollOffset > 0
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val activeCardViewMode = if (isLandscape && cardViewMode == "16_9") "full" else cardViewMode
    val activeFullCardStyle = if (isLandscape) "style_1" else fullCardStyle
    val isCatCanvasMode = activeCardViewMode == "canvas"
    val isSubSearchActive = (debouncedSubSearchQuery.isNotBlank() || (subSearchQuery.isNotBlank() && unifiedSubSearchResults.isNotEmpty()))

    val effectiveSearchQuery = debouncedSubSearchQuery.ifBlank { searchQuery }

    val filteredZikirs = if (effectiveSearchQuery.isBlank()) {
        currentCategory.zikirs
    } else {
        val qNorm = SearchEngine.normalizeTurkish(effectiveSearchQuery)
        val targetNumber = SearchEngine.parseTargetNumber(effectiveSearchQuery)
        currentCategory.zikirs
            .mapIndexedNotNull { idx, zikir ->
                val score = SearchEngine.calculateCustomZikirScore(zikir, effectiveSearchQuery, qNorm, targetNumber, idx)
                if (score > 0.0) {
                    Triple(zikir, score, idx)
                } else if (qNorm.length >= 3 && !qNorm.all { it.isDigit() }) {
                    val titleNorm = SearchEngine.normalizeTurkish(zikir.title)
                    val subtitleNorm = SearchEngine.normalizeTurkish(zikir.cardSubtitle)
                    val trNorm = SearchEngine.normalizeTurkish(zikir.turkishTranslation)
                    val ar1Norm = SearchEngine.normalizeTurkish(zikir.arabicReading1)
                    val ar2Norm = SearchEngine.normalizeTurkish(zikir.arabicReading2)
                    val virtueNorm = SearchEngine.normalizeTurkish(zikir.virtuesAndSecrets)
                    val noteNorm = SearchEngine.normalizeTurkish(zikir.userNote)
                    if (titleNorm.contains(qNorm) ||
                        subtitleNorm.contains(qNorm) ||
                        trNorm.contains(qNorm) ||
                        ar1Norm.contains(qNorm) ||
                        ar2Norm.contains(qNorm) ||
                        virtueNorm.contains(qNorm) ||
                        noteNorm.contains(qNorm)
                    ) {
                        Triple(zikir, 50.0, idx)
                    } else null
                } else null
            }
            .sortedWith(compareByDescending<Triple<CustomZikir, Double, Int>> { it.second }.thenBy { it.third })
            .map { it.first }
    }

    val catProfile = ElementVisibilityManager.profileForCategoryType(categoryType)
    val btStatus = rememberBluetoothHeadsetStatus()
    LaunchedEffect(Unit) {
        WeatherRepository.ensureLoaded(context)
        SleepSessionManager.ensureLoaded(context)
        WeatherRepository.refreshIfNeeded(context)
    }
    val catClockStyle = DeskClockStyle.fromId(catProfile.deskClockStyle)
    val showCatClock = catProfile.showCardClock
    val showCatClockSeconds = catProfile.showDeskClockSeconds
    val catClockPosition = catProfile.cardClockPosition
    val catClockScale = catProfile.cardClockScale.coerceIn(0.55f, 1.45f)
    val isCatBottomRightClock = showCatClock && catClockPosition == "sag_alt"
    val isCatTopSlotClock = showCatClock && !isCatBottomRightClock
    val catClockAlignment = when (catClockPosition) {
        "sol" -> Alignment.CenterStart
        "sag", "sag_alt" -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    val catTopClockMaxHeight = ((if (isLandscape) 42f else 54f) * catClockScale).coerceIn(24f, 84f).dp
    val catBottomRightClockMaxHeight = ((if (isLandscape) 34f else 44f) * catClockScale).coerceIn(22f, 64f).dp
    val showCatSleepBar = catProfile.showCardSleepBar
    val catSleepBarColor = SleepSessionManager.resolveBarColor(catProfile.sleepBarColorId, themeColor)
    val catSleepBarCornerRadiusDp = catProfile.sleepBarCornerRadiusDp
    val catSleepBarHeightDp = catProfile.sleepBarHeightDp
    val catSleepBarWidthFraction = catProfile.sleepBarWidthFraction
    val catSleepBarAlpha = catProfile.sleepBarAlpha
    val showCatSleepBarLabel = catProfile.showSleepBarLabel
    val showCatWeather = catProfile.showCardWeather
    val showCatBluetooth = catProfile.showCardBluetooth
    val catWeatherSnapshot = WeatherRepository.snapshot
    val catClockColor = remember(catProfile.deskClockTextColorId) {
        ClockColorPalettes.resolveColorOrNull(catProfile.deskClockTextColorId) ?: Color.White
    }
    val shouldTickCatClock = showCatClock && activeCardViewMode != "16_9" && filteredZikirs.isNotEmpty()
    var catLiveClockText by remember(showCatClockSeconds) {
        val pattern = if (showCatClockSeconds) "HH:mm:ss" else "HH:mm"
        mutableStateOf(LocalTime.now().format(DateTimeFormatter.ofPattern(pattern, Locale.US)))
    }
    LaunchedEffect(shouldTickCatClock, showCatClockSeconds) {
        if (shouldTickCatClock) {
            val formatter = DateTimeFormatter.ofPattern(
                if (showCatClockSeconds) "HH:mm:ss" else "HH:mm",
                Locale.US
            )
            while (true) {
                val now = LocalTime.now()
                catLiveClockText = now.format(formatter)
                val waitMs = if (showCatClockSeconds) {
                    (1000L - (now.nano / 1_000_000L)).coerceIn(100L, 1000L)
                } else {
                    ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(500L, 60_000L)
                }
                delay(waitMs)
            }
        }
    }
    val catHeaderLabel = currentCategory.innerTitle?.takeIf { it.isNotBlank() }
        ?: currentCategory.name.ifBlank { "Özel Notlar" }

    val initialScrollIndex = remember(currentCategory.id) {
        CategoryNavigationStore.getScrollIndex(currentCategory.id)
    }
    val initialScrollOffset = remember(currentCategory.id) {
        CategoryNavigationStore.getScrollOffset(currentCategory.id)
    }
    val listState = rememberLazyListState(
        initialFirstVisibleItemIndex = initialScrollIndex,
        initialFirstVisibleItemScrollOffset = initialScrollOffset
    )

    val initialPage = remember(currentCategory.id) {
        CategoryNavigationStore.getPagerPage(currentCategory.id, filteredZikirs.size)
    }
    val pagerState = rememberPagerState(initialPage = initialPage) { filteredZikirs.size.coerceAtLeast(1) }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.firstVisibleItemScrollOffset) {
        CategoryNavigationStore.saveScrollPosition(
            currentCategory.id,
            listState.firstVisibleItemIndex,
            listState.firstVisibleItemScrollOffset
        )
    }

    LaunchedEffect(pagerState.currentPage) {
        CategoryNavigationStore.savePagerPage(currentCategory.id, pagerState.currentPage)
    }

    LaunchedEffect(currentCategory.id) {
        val targetZikirId = CategoryNavigationStore.getLastSelectedZikirId(currentCategory.id)
        if (targetZikirId != null) {
            val targetIndex = filteredZikirs.indexOfFirst { it.id == targetZikirId }
            if (targetIndex >= 0) {
                if (activeCardViewMode == "16_9") {
                    if (listState.firstVisibleItemIndex != targetIndex) {
                        listState.scrollToItem(targetIndex, 0)
                    }
                } else {
                    if (pagerState.currentPage != targetIndex) {
                        pagerState.scrollToPage(targetIndex)
                    }
                }
            }
        }
    }

    val isCanvasFullScreenActive = isCatCanvasMode &&
        currentCategory.subCategories.isEmpty() &&
        filteredZikirs.isNotEmpty() &&
        !isSubSearchActive &&
        !isCatCanvasSearchOpen
    val reportFullTuvalEdgeToEdge = isCatCanvasMode &&
        currentCategory.subCategories.isEmpty() &&
        filteredZikirs.isNotEmpty() &&
        !isSubSearchActive

    LaunchedEffect(reportFullTuvalEdgeToEdge) {
        onFullTuvalActiveChange(reportFullTuvalEdgeToEdge)
    }
    LaunchedEffect(isCatCanvasMode) {
        if (!isCatCanvasMode && isCatCanvasSearchOpen) {
            isCatCanvasSearchOpen = false
        }
    }

    val catView = LocalView.current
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
    DisposableEffect(isCanvasFullScreenActive, currentCatCardColor) {
        if (isCanvasFullScreenActive) {
            val window = (context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, catView)
                controller.isAppearanceLightStatusBars = currentCatCardColor.luminance() > 0.60f
            }
        }
        onDispose {}
    }

    var isHeaderCardVisible by remember { mutableStateOf(false) }
    var isGestureActive by remember { mutableStateOf(false) }
    var activeGestureCanToggleHeaderCard by remember { mutableStateOf(false) }
    var activeGestureHandledToggle by remember { mutableStateOf(false) }
    var fullCardDragAccumulated by remember { mutableFloatStateOf(0f) }

    var isSearchScrolling by remember { mutableStateOf(false) }

    val isTopBarScrolling by remember(
        subSearchQuery,
        isSearchScrolling,
        currentCategory.subCategories.isNotEmpty(),
        isSubScrolledAwayFromTop,
        activeCardViewMode,
        listState.firstVisibleItemIndex,
        listState.firstVisibleItemScrollOffset,
        pagerState.isScrollInProgress,
        pagerState.currentPageOffsetFraction
    ) {
        derivedStateOf {
            if (subSearchQuery.isNotBlank()) {
                isSearchScrolling
            } else if (currentCategory.subCategories.isNotEmpty()) {
                isSubScrolledAwayFromTop
            } else if (activeCardViewMode == "16_9") {
                val isAtTop = listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
                !isAtTop
            } else {
                pagerState.isScrollInProgress || abs(pagerState.currentPageOffsetFraction) > 0.005f
            }
        }
    }

    LaunchedEffect(isTopBarScrolling) {
        onScrollStateChange(isTopBarScrolling)
    }

    LaunchedEffect(isHeaderCardVisible) {
        if (!isHeaderCardVisible && listState.firstVisibleItemIndex == 0) {
            listState.scrollToItem(0, 0)
        }
    }

    LaunchedEffect(searchQuery) {
        if (searchQuery.isNotBlank() && filteredZikirs.isNotEmpty()) {
            pagerState.scrollToPage(0)
        }
    }

    var lastHandledTrigger by remember { mutableIntStateOf(scrollToTopTrigger) }

    val canScrollToFirstCard = remember(activeCardViewMode, listState, pagerState) {
        derivedStateOf {
            if (activeCardViewMode == "16_9") {
                listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
            } else {
                pagerState.currentPage > 0
            }
        }
    }

    val handleBackNavigation: () -> Unit = {
        if (showDeleteConfirmDialog) {
            showDeleteConfirmDialog = false
        } else if (isEditingCategory) {
            isEditingCategory = false
        } else if (subSearchQuery.isNotEmpty()) {
            subSearchQuery = ""
            isCatCanvasSearchOpen = false
            keyboardController?.hide()
        } else if (isCatCanvasSearchOpen) {
            isCatCanvasSearchOpen = false
            focusManager.clearFocus()
            keyboardController?.hide()
        } else if (currentCategory.subCategories.isNotEmpty() && canScrollSubToTop.value) {
            coroutineScope.launch {
                try {
                    if (subListState.firstVisibleItemIndex > 6) {
                        subListState.scrollToItem(3)
                    }
                    subListState.animateScrollToItem(0)
                } catch (e: Exception) {
                    subListState.scrollToItem(0)
                }
            }
        } else if (currentCategory.subCategories.isEmpty() && canScrollToFirstCard.value) {
            coroutineScope.launch {
                if (activeCardViewMode == "16_9") {
                    try {
                        if (listState.firstVisibleItemIndex > 6) {
                            listState.scrollToItem(3)
                        }
                        listState.animateScrollToItem(0)
                    } catch (e: Exception) {
                        listState.scrollToItem(0)
                    }
                } else {
                    try {
                        if (pagerState.currentPage > 3) {
                            pagerState.scrollToPage(2)
                        }
                        pagerState.animateScrollToPage(0)
                    } catch (e: Exception) {
                        pagerState.scrollToPage(0)
                    }
                }
            }
        } else {
            onBack()
        }
    }

    BackHandler(enabled = true) {
        handleBackNavigation()
    }

    LaunchedEffect(scrollToTopTrigger) {
        if (scrollToTopTrigger != lastHandledTrigger) {
            lastHandledTrigger = scrollToTopTrigger
            handleBackNavigation()
        }
    }

    val isSingleCardCategory = remember(currentCategory.zikirs.size, filteredZikirs.size) {
        currentCategory.zikirs.size <= 1 || filteredZikirs.size <= 1
    }

    val density = LocalDensity.current
    val maxStretchPx = remember(density) { with(density) { 16.dp.toPx() } }
    var upStretchOffset by remember { mutableFloatStateOf(0f) }
    var downStretchOffset by remember { mutableFloatStateOf(0f) }
    var springJob by remember { mutableStateOf<Job?>(null) }

    LaunchedEffect(pagerState.currentPage) {
        if (upStretchOffset > 0f || downStretchOffset > 0f) {
            springJob?.cancel()
            springJob = null
            upStretchOffset = 0f
            downStretchOffset = 0f
        }
    }

    LaunchedEffect(pagerState.isScrollInProgress) {
        if (!pagerState.isScrollInProgress && (upStretchOffset > 0f || downStretchOffset > 0f) && springJob == null) {
            springJob = coroutineScope.launch {
                val startUp = upStretchOffset
                val startDown = downStretchOffset
                if (startUp > 0f) {
                    animate(
                        initialValue = startUp,
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) { value, _ ->
                        upStretchOffset = value
                    }
                }
                if (startDown > 0f) {
                    animate(
                        initialValue = startDown,
                        targetValue = 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioNoBouncy,
                            stiffness = Spring.StiffnessMedium
                        )
                    ) { value, _ ->
                        downStretchOffset = value
                    }
                }
                springJob = null
            }
        }
    }

    val nestedScrollConnection = remember(activeCardViewMode, pagerState, listState, isSingleCardCategory, maxStretchPx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (activeCardViewMode == "16_9") {
                    if (!isGestureActive && source == NestedScrollSource.Drag) {
                        isGestureActive = true
                        activeGestureHandledToggle = false
                        fullCardDragAccumulated = 0f
                        activeGestureCanToggleHeaderCard = (isHeaderCardVisible || (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset <= 4))
                    }

                    if (activeGestureHandledToggle) {
                        return Offset(0f, available.y)
                    }

                    if (source == NestedScrollSource.Drag) {
                        if (isHeaderCardVisible) {
                            if (delta < 0f) {
                                fullCardDragAccumulated += delta
                                if (delta < -4f || fullCardDragAccumulated < -16f) {
                                    isHeaderCardVisible = false
                                    activeGestureHandledToggle = true
                                    coroutineScope.launch {
                                        listState.scrollToItem(0, 0)
                                    }
                                }
                                return Offset(0f, available.y)
                            } else if (delta > 0f) {
                                return Offset.Zero
                            }
                        } else if (activeGestureCanToggleHeaderCard) {
                            if (delta > 0f) {
                                fullCardDragAccumulated += delta
                                if (delta > 6f || fullCardDragAccumulated > 18f) {
                                    isHeaderCardVisible = true
                                    activeGestureHandledToggle = true
                                    coroutineScope.launch {
                                        listState.scrollToItem(0, 0)
                                    }
                                }
                                return Offset(0f, available.y)
                            } else if (delta < -4f) {
                                activeGestureCanToggleHeaderCard = false
                            }
                        }
                    }
                    return Offset.Zero
                } else {
                    if (!isGestureActive && source == NestedScrollSource.Drag) {
                        isGestureActive = true
                        activeGestureHandledToggle = false
                        fullCardDragAccumulated = 0f
                        activeGestureCanToggleHeaderCard = (pagerState.currentPage == 0 && (isHeaderCardVisible || abs(pagerState.currentPageOffsetFraction) < 0.08f))
                    }

                    if (activeGestureCanToggleHeaderCard && source == NestedScrollSource.Drag) {
                        if (activeGestureHandledToggle) {
                            return Offset(0f, available.y)
                        }

                        if (isHeaderCardVisible) {
                            if (delta < 0f) {
                                fullCardDragAccumulated += delta
                                if (delta < -6f || fullCardDragAccumulated < -18f) {
                                    isHeaderCardVisible = false
                                    activeGestureHandledToggle = true
                                }
                                return Offset(0f, available.y)
                            } else if (delta > 0f) {
                                if (isSingleCardCategory) {
                                    springJob?.cancel()
                                    springJob = null
                                    val current = downStretchOffset
                                    val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                                    downStretchOffset = (current + delta * resistance).coerceIn(0f, maxStretchPx)
                                    return Offset(0f, available.y)
                                }
                                return Offset.Zero
                            }
                        } else {
                            if (delta > 0f) {
                                if (ElementVisibilityManager.showCategoryHeaderCard) {
                                    fullCardDragAccumulated += delta
                                    if (delta > 6f || fullCardDragAccumulated > 18f) {
                                        isHeaderCardVisible = true
                                        activeGestureHandledToggle = true
                                    }
                                    return Offset(0f, available.y)
                                } else if (isSingleCardCategory) {
                                    springJob?.cancel()
                                    springJob = null
                                    val current = downStretchOffset
                                    val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                                    downStretchOffset = (current + delta * resistance).coerceIn(0f, maxStretchPx)
                                    return Offset(0f, available.y)
                                }
                            } else if (delta < -4f) {
                                activeGestureCanToggleHeaderCard = false
                            }
                        }
                    } else {
                        if (pagerState.currentPage > 0) {
                            isHeaderCardVisible = false
                        }
                    }

                    val isLastCard = filteredZikirs.isNotEmpty() &&
                        pagerState.currentPage == (filteredZikirs.size - 1).coerceAtLeast(0) &&
                        abs(pagerState.currentPageOffsetFraction) < 0.01f

                    if (source == NestedScrollSource.Drag) {
                        if (isLastCard && delta < 0f) {
                            if (downStretchOffset > 0f) {
                                springJob?.cancel()
                                springJob = null
                                val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                                val consumed = (downStretchOffset - newOffset) / 0.85f
                                downStretchOffset = newOffset
                                return Offset(0f, -consumed)
                            }
                            springJob?.cancel()
                            springJob = null
                            val current = upStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            upStretchOffset = (current - delta * resistance).coerceIn(0f, maxStretchPx)
                            return Offset(0f, available.y)
                        } else if (delta > 0f && upStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (upStretchOffset - delta * 0.85f).coerceAtLeast(0f)
                            val consumed = (upStretchOffset - newOffset) / 0.85f
                            upStretchOffset = newOffset
                            return Offset(0f, consumed)
                        } else if (isSingleCardCategory && delta > 0f && !isHeaderCardVisible) {
                            springJob?.cancel()
                            springJob = null
                            val current = downStretchOffset
                            val resistance = (1f - (current / maxStretchPx).coerceIn(0f, 0.85f)) * 0.12f
                            downStretchOffset = (current + delta * resistance).coerceIn(0f, maxStretchPx)
                            return Offset(0f, available.y)
                        } else if (delta < 0f && downStretchOffset > 0f) {
                            springJob?.cancel()
                            springJob = null
                            val newOffset = (downStretchOffset - (-delta) * 0.85f).coerceAtLeast(0f)
                            val consumed = (downStretchOffset - newOffset) / 0.85f
                            downStretchOffset = newOffset
                            return Offset(0f, -consumed)
                        }
                    }
                    return Offset.Zero
                }
            }

            override suspend fun onPreFling(available: Velocity): Velocity {
                if (upStretchOffset > 0f || downStretchOffset > 0f) {
                    springJob?.cancel()
                    springJob = coroutineScope.launch {
                        val startUp = upStretchOffset
                        val startDown = downStretchOffset
                        if (startUp > 0f) {
                            animate(
                                initialValue = startUp,
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            ) { value, _ ->
                                upStretchOffset = value
                            }
                        }
                        if (startDown > 0f) {
                            animate(
                                initialValue = startDown,
                                targetValue = 0f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            ) { value, _ ->
                                downStretchOffset = value
                            }
                        }
                        springJob = null
                    }
                    return available
                }
                if (activeGestureHandledToggle) {
                    activeGestureHandledToggle = false
                    isGestureActive = false
                    fullCardDragAccumulated = 0f
                    return available
                }
                if (activeCardViewMode != "16_9" && isHeaderCardVisible && activeGestureCanToggleHeaderCard && available.y < -150f) {
                    isHeaderCardVisible = false
                    activeGestureHandledToggle = false
                    isGestureActive = false
                    fullCardDragAccumulated = 0f
                    return available
                }
                if (activeCardViewMode != "16_9" && pagerState.currentPage == (filteredZikirs.size - 1).coerceAtLeast(0) && available.y < 0f) {
                    activeGestureHandledToggle = false
                    isGestureActive = false
                    fullCardDragAccumulated = 0f
                    return available
                }
                activeGestureHandledToggle = false
                isGestureActive = false
                fullCardDragAccumulated = 0f
                return Velocity.Zero
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                activeGestureHandledToggle = false
                isGestureActive = false
                fullCardDragAccumulated = 0f
                return Velocity.Zero
            }
        }
    }

    val statusBarTopDp = WindowInsets.statusBars.union(WindowInsets.displayCutout).asPaddingValues().calculateTopPadding()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
    ) {
        if (isSubSearchActive) {
            UnifiedSearchResultsScreen(
                searchResults = unifiedSubSearchResults,
                searchQuery = debouncedSubSearchQuery.ifBlank { subSearchQuery },
                cardViewMode = cardViewMode,
                fullCardStyle = fullCardStyle,
                cardColorId = cardColorId,
                isMixedColors = isMixedColors,
                themeColor = themeColor,
                isLoading = isSubSearchCalculating || (subSearchQuery.isNotBlank() && debouncedSubSearchQuery != subSearchQuery),
                onCoreEsmaClick = { cardNumber ->
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    onCoreEsmaClick(cardNumber)
                },
                onCustomZikirClick = { _, cat, zikir ->
                    focusManager.clearFocus()
                    keyboardController?.hide()
                    CategoryNavigationStore.saveLastSelectedZikir(cat.id, zikir.id, 0)
                    onZikirClick(zikir)
                },
                onSuggestionClick = { suggestion ->
                    subSearchQuery = suggestion
                },
                onClearSearch = {
                    subSearchQuery = ""
                    isCatCanvasSearchOpen = false
                    focusManager.clearFocus()
                    keyboardController?.hide()
                },
                onScrollStateChange = { isSearchScrolling = it },
                modifier = Modifier.fillMaxSize()
            )
        } else if (currentCategory.subCategories.isNotEmpty()) {
            LazyColumn(
                state = subListState,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(subListState) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                            isSubGestureActive = false
                            activeSubGestureHandledToggle = false
                            subDragAccumulated = 0f
                        }
                    }
                    .nestedScroll(subNestedScrollConnection)
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(
                    top = topBarEstimatedHeight + 12.dp,
                    bottom = 24.dp + bottomOverlayPadding
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    AnimatedVisibility(
                        visible = isSubHeaderVisible && ElementVisibilityManager.showCategoryHeaderCard,
                        enter = expandVertically(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)),
                        exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280))
                    ) {
                        Box(modifier = Modifier.padding(bottom = 6.dp)) {
                            CategoryDetailHeaderCard(
                                category = currentCategory,
                                backgroundColor = headerCardColor,
                                onAddSubCategoryClick = { isAddingSubCategory = true },
                                onEditClick = { isEditingCategory = true },
                                onDeleteClick = { showDeleteConfirmDialog = true },
                                canDelete = !isProtectedCategory
                            )
                        }
                    }
                }

                itemsIndexed(
                    currentCategory.subCategories,
                    key = { _, subCat -> "sub_cat_${subCat.id}" }
                ) { index, subCat ->
                    val subCardColor = getCardBackgroundColor(
                        index = index,
                        isMixedColors = isMixedColors,
                        cardColorId = cardColorId
                    )
                    val isDragging = draggedSubCategoryId == subCat.id
                    val scale by animateFloatAsState(
                        targetValue = if (isDragging && !isSubSettling) 1.04f else 1.0f,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "sub_category_card_scale"
                    )
                    val elevation by animateDpAsState(
                        targetValue = if (isDragging && !isSubSettling) 14.dp else 0.dp,
                        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                        label = "sub_category_card_elevation"
                    )

                    val isSubListScrolling = subListState.isScrollInProgress
                    val canReorder = subSearchQuery.isBlank() && searchQuery.isBlank() && ElementVisibilityManager.enableDragAndDrop && !isSubListScrolling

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
                                    if (isSubSettling) subSettleAnim.value else subDragOffsetY
                                } else 0f
                                scaleX = scale
                                scaleY = scale
                                shadowElevation = elevation.toPx()
                            }
                            .pointerInput(subCat.id, canReorder) {
                                if (!canReorder) return@pointerInput
                                detectDragGesturesAfterLongPress(
                                    onDragStart = {
                                        if (isSubSettling || isSubListScrolling) return@detectDragGesturesAfterLongPress
                                        draggedSubCategoryId = subCat.id
                                        subDragOffsetY = 0f
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    },
                                    onDrag = { change, dragAmount ->
                                        if (isSubSettling) return@detectDragGesturesAfterLongPress
                                        change.consume()
                                        subDragOffsetY += dragAmount.y

                                        val visibleItems = subListState.layoutInfo.visibleItemsInfo
                                        val itemKey = "sub_cat_${subCat.id}"
                                        val currentInfo = visibleItems.find { it.key == itemKey } ?: return@detectDragGesturesAfterLongPress
                                        val liveParent = CategoryDataStore.findCategoryById(categoryType, currentCategory.id) ?: currentCategory
                                        val subCats = liveParent.subCategories
                                        val currentIndexInList = subCats.indexOfFirst { it.id == subCat.id }
                                        if (currentIndexInList == -1) return@detectDragGesturesAfterLongPress

                                        val draggedTop = currentInfo.offset + subDragOffsetY
                                        val draggedBottom = draggedTop + currentInfo.size
                                        val swapThresholdBuffer = 8f

                                        var swapped = false
                                        if (currentIndexInList < subCats.lastIndex) {
                                            val targetSub = subCats[currentIndexInList + 1]
                                            val targetKey = "sub_cat_${targetSub.id}"
                                            val targetInfo = visibleItems.find { it.key == targetKey }
                                            if (targetInfo == null || currentInfo.offset <= targetInfo.offset) {
                                                val targetHalfway = targetInfo?.let { it.offset + (it.size * 0.5f) }
                                                    ?: (currentInfo.offset + currentInfo.size * 1.1f)
                                                val offsetDiff = targetInfo?.let { (it.offset - currentInfo.offset).toFloat() }
                                                    ?: currentInfo.size.toFloat()

                                                if (draggedBottom > targetHalfway + swapThresholdBuffer) {
                                                    subDragOffsetY -= offsetDiff
                                                    CategoryDataStore.moveSubCategory(categoryType, currentCategory.id, currentIndexInList, currentIndexInList + 1, saveImmediately = false)
                                                    val updatedParent = CategoryDataStore.findCategoryById(categoryType, currentCategory.id) ?: currentCategory
                                                    onCategoryUpdated(updatedParent)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                    swapped = true
                                                }
                                            }
                                        }
                                        if (!swapped && currentIndexInList > 0) {
                                            val targetSub = subCats[currentIndexInList - 1]
                                            val targetKey = "sub_cat_${targetSub.id}"
                                            val targetInfo = visibleItems.find { it.key == targetKey }
                                            if (targetInfo == null || currentInfo.offset >= targetInfo.offset) {
                                                val targetHalfway = targetInfo?.let { it.offset + (it.size * 0.5f) }
                                                    ?: (currentInfo.offset - currentInfo.size * 0.1f)
                                                val offsetDiff = targetInfo?.let { (it.offset - currentInfo.offset).toFloat() }
                                                    ?: (-currentInfo.size.toFloat())

                                                if (draggedTop < targetHalfway - swapThresholdBuffer) {
                                                    subDragOffsetY -= offsetDiff
                                                    CategoryDataStore.moveSubCategory(categoryType, currentCategory.id, currentIndexInList, currentIndexInList - 1, saveImmediately = false)
                                                    val updatedParent = CategoryDataStore.findCategoryById(categoryType, currentCategory.id) ?: currentCategory
                                                    onCategoryUpdated(updatedParent)
                                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                }
                                            }
                                        }

                                        val viewportHeight = subListState.layoutInfo.viewportSize.height
                                        val topThreshold = if (isLandscape) 40f else (viewportHeight * 0.25f).coerceAtMost(subTopBarEstimatedHeight.toPx() + 24f)
                                        val bottomThreshold = if (isLandscape) viewportHeight - 40f else viewportHeight - (viewportHeight * 0.25f).coerceAtMost(80f)
                                        val currentTop = currentInfo.offset + subDragOffsetY
                                        val currentBottom = currentTop + currentInfo.size

                                        if (currentTop < topThreshold) {
                                            val scrollDelta = (topThreshold - currentTop).coerceIn(4f, 20f)
                                            coroutineScope.launch { subListState.scrollBy(-scrollDelta) }
                                        } else if (currentBottom > bottomThreshold) {
                                            val scrollDelta = (currentBottom - bottomThreshold).coerceIn(4f, 20f)
                                            coroutineScope.launch { subListState.scrollBy(scrollDelta) }
                                        }
                                    },
                                    onDragEnd = {
                                        if (subDragOffsetY == 0f) {
                                            draggedSubCategoryId = null
                                            isSubSettling = false
                                            CategoryDataStore.findCategoryById(categoryType, currentCategory.id)?.let { onCategoryUpdated(it) }
                                            context?.let { CategoryDataStore.saveToDb(it) }
                                        } else {
                                            coroutineScope.launch {
                                                isSubSettling = true
                                                val startVal = subDragOffsetY
                                                subSettleAnim.snapTo(startVal)
                                                subSettleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.85f,
                                                        stiffness = 380f
                                                    )
                                                )
                                                subDragOffsetY = 0f
                                                draggedSubCategoryId = null
                                                isSubSettling = false
                                                CategoryDataStore.findCategoryById(categoryType, currentCategory.id)?.let { onCategoryUpdated(it) }
                                                context?.let { CategoryDataStore.saveToDb(it) }
                                            }
                                        }
                                    },
                                    onDragCancel = {
                                        if (subDragOffsetY == 0f) {
                                            draggedSubCategoryId = null
                                            isSubSettling = false
                                            CategoryDataStore.findCategoryById(categoryType, currentCategory.id)?.let { onCategoryUpdated(it) }
                                            context?.let { CategoryDataStore.saveToDb(it) }
                                        } else {
                                            coroutineScope.launch {
                                                isSubSettling = true
                                                val startVal = subDragOffsetY
                                                subSettleAnim.snapTo(startVal)
                                                subSettleAnim.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = 0.85f,
                                                        stiffness = 380f
                                                    )
                                                )
                                                subDragOffsetY = 0f
                                                draggedSubCategoryId = null
                                                isSubSettling = false
                                                CategoryDataStore.findCategoryById(categoryType, currentCategory.id)?.let { onCategoryUpdated(it) }
                                                context?.let { CategoryDataStore.saveToDb(it) }
                                            }
                                        }
                                    }
                                )
                            }
                    ) {
                        CategoryCardItem(
                            category = subCat,
                            backgroundColor = subCardColor,
                            isDragging = isDragging,
                            onClick = {
                                if (draggedSubCategoryId == null) {
                                    CategoryNavigationStore.saveSubCategoryListPosition(currentCategory.id, index, 0)
                                    CategoryNavigationStore.saveSelectedSubCategory(currentCategory.id, subCat.id)
                                    selectedSubCategoryId = subCat.id
                                }
                            }
                        )
                    }
                }

                if (currentCategory.zikirs.isNotEmpty()) {
                    item {
                        Text(
                            text = "NOTLAR (${currentCategory.zikirs.size})",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = themeColor
                            ),
                            modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
                        )
                    }

                    itemsIndexed(
                        currentCategory.zikirs,
                        key = { _, z -> "sub_zikir_${z.id}" }
                    ) { index, zikir ->
                        val cardBgColor = getCardBackgroundColor(
                            index = index,
                            isMixedColors = isMixedColors,
                            cardColorId = cardColorId
                        )
                        val rawDisplayTitle = if (zikir.title.isNotBlank()) zikir.title else "${index + 1}. Not"
                        val displayTitle = remember(rawDisplayTitle) { rawDisplayTitle.replace(htmlRegex, "").trim() }
                        val customNumText = remember(zikir.customNumber) {
                            zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                        }
                        val rawSubtitle = if (zikir.cardSubtitle.isNotBlank()) zikir.cardSubtitle else zikir.turkishTranslation
                        val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }

                        CompositionLocalProvider(
                            LocalTurkishFontFamily provides LocalActualTurkishFontFamily.current
                        ) {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(16f / 9f)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = Color.White),
                                        onClick = {
                                            focusManager.clearFocus()
                                            keyboardController?.hide()
                                            CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, index)
                                            onZikirClick(zikir)
                                        }
                                    ),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = cardBgColor),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(cardBgColor)
                                ) {
                                    if (ElementVisibilityManager.showCustomCoverImages && zikir.coverImageUri169 != null) {
                                        AsyncImage(
                                            model = zikir.coverImageUri169,
                                            contentDescription = null,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(10.dp)
                                            .background(
                                                Color.Black.copy(alpha = 0.55f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                            .padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = currentCategory.name.replace(htmlRegex, ""),
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color.White
                                            )
                                        )
                                    }

                                    Column(
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(start = 12.dp, bottom = 10.dp, end = 12.dp),
                                        horizontalAlignment = Alignment.Start
                                    ) {
                                        if (customNumText.isNotEmpty()) {
                                            Text(
                                                text = customNumText,
                                                style = TextStyle(
                                                    fontFamily = FontFamily.SansSerif,
                                                    fontWeight = FontWeight.ExtraLight,
                                                    fontSize = 38.sp,
                                                    lineHeight = 38.sp,
                                                    color = Color.White
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                        }
                                        Text(
                                            text = displayTitle,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = Color.White
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        if (cleanTurkish.isNotEmpty()) {
                                            Text(
                                                text = cleanTurkish,
                                                style = TextStyle(
                                                    fontFamily = LocalTurkishFontFamily.current,
                                                    fontSize = 12.sp,
                                                    color = Color.White.copy(alpha = 0.85f)
                                                ),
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
        } else {
            val overscrollConfig = LocalOverscrollConfiguration.current

            CompositionLocalProvider(
                LocalOverscrollConfiguration provides overscrollConfig
            ) {
                LaunchedEffect(pagerState.isScrollInProgress) {
                    if (!pagerState.isScrollInProgress) {
                        isGestureActive = false
                        activeGestureHandledToggle = false
                    }
                }

                if (activeCardViewMode == "16_9") {
                    LaunchedEffect(listState.isScrollInProgress) {
                        if (!listState.isScrollInProgress) {
                            isGestureActive = false
                            activeGestureHandledToggle = false
                        }
                    }

                    LazyColumn(
                        state = listState,
                        modifier = Modifier
                            .fillMaxSize()
                            .pointerInput(listState) {
                                awaitEachGesture {
                                    awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                    isGestureActive = false
                                    activeGestureHandledToggle = false
                                    fullCardDragAccumulated = 0f
                                }
                            }
                            .nestedScroll(nestedScrollConnection)
                            .testTag("category_detail_list"),
                        contentPadding = PaddingValues(
                            start = 0.dp,
                            end = 0.dp,
                            top = topBarEstimatedHeight,
                            bottom = 90.dp + bottomOverlayPadding
                        ),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        item {
                            AnimatedVisibility(
                                visible = isHeaderCardVisible && ElementVisibilityManager.showCategoryHeaderCard,
                                enter = expandVertically(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)),
                                exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280))
                            ) {
                                Box(modifier = Modifier.padding(bottom = 6.dp)) {
                                    CategoryDetailHeaderCard(
                                        category = currentCategory,
                                        backgroundColor = headerCardColor,
                                        onAddSubCategoryClick = { isAddingSubCategory = true },
                                        onEditClick = { isEditingCategory = true },
                                        onDeleteClick = { showDeleteConfirmDialog = true },
                                        canDelete = !isProtectedCategory,
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(0.dp)
                                    )
                                }
                            }
                        }

                        if (filteredZikirs.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillParentMaxWidth()
                                        .fillParentMaxHeight()
                                        .pointerInput(Unit) {
                                            detectVerticalDragGestures { _, dragAmount ->
                                                if (dragAmount < -5f) {
                                                    isHeaderCardVisible = false
                                                } else if (dragAmount > 5f) {
                                                    isHeaderCardVisible = true
                                                }
                                            }
                                        }
                                        .padding(
                                            start = 24.dp,
                                            end = 24.dp,
                                            top = 48.dp,
                                            bottom = 48.dp + bottomOverlayPadding
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Box(
                                            modifier = Modifier
                                                .size(68.dp)
                                                .clip(CircleShape)
                                                .background(themeColor.copy(alpha = 0.10f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Folder,
                                                contentDescription = null,
                                                tint = themeColor,
                                                modifier = Modifier.size(32.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(14.dp))
                                        Text(
                                            text = if (searchQuery.isNotBlank()) "Arama sonucu bulunamadı" else "Henüz eklenmiş bir not yok",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = Color(0xFF94A3B8)
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = if (searchQuery.isNotBlank()) "\"$searchQuery\" ile eşleşen not bulunamadı." else "Sağ alttaki + butonuna basarak yeni not ekleyin",
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                filteredZikirs,
                                key = { _, z -> z.id },
                                contentType = { _, _ -> "zikir_card_169" }
                            ) { index, zikir ->
                                val cardNumber = index + 1
                                val cardBgColor = getCardBackgroundColor(
                                    index = index,
                                    isMixedColors = isMixedColors,
                                    cardColorId = cardColorId
                                )
                                CompositionLocalProvider(
                                    LocalTurkishFontFamily provides LocalActualTurkishFontFamily.current
                                ) {
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(16f / 9f)
                                            .testTag("zikir_16_9_card_${zikir.id}")
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = Color.White),
                                                onClick = {
                                                    focusManager.clearFocus()
                                                    keyboardController?.hide()
                                                    CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, index)
                                                    onZikirClick(zikir)
                                                }
                                            ),
                                        shape = RoundedCornerShape(0.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(cardBgColor)
                                        ) {
                                            val hasCat169Cover = ElementVisibilityManager.showCustomCoverImages && zikir.coverImageUri != null
                                            if (hasCat169Cover) {
                                                AsyncImage(
                                                    model = zikir.coverImageUri,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            CardVisualDepthOverlay(
                                                hasCoverImage = hasCat169Cover,
                                                cornerRadius = 0.dp
                                            )

                                            val rawDisplayTitle = if (zikir.title.isNotBlank()) zikir.title else "$cardNumber. Not"
                                            val displayTitle = remember(rawDisplayTitle) { rawDisplayTitle.replace(htmlRegex, "").trim() }
                                            val customNumText = remember(zikir.customNumber) {
                                                zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                                            }
                                            val cat169ProgressRev = readerProgressRevision
                                            val cat169Progress = remember(zikir.id, cat169ProgressRev, context) {
                                                loadReaderProgressSnapshot(context, zikir.id)
                                            }
                                            val showCat169Resume = cat169Progress.hasWordBookmark

                                            if (showCat169Resume) {
                                                CardResumeButton(
                                                    progress = cat169Progress,
                                                    compact = true,
                                                    onClick = {
                                                        focusManager.clearFocus()
                                                        keyboardController?.hide()
                                                        CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, index)
                                                        onZikirResumeClick(zikir, cat169Progress)
                                                    },
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(8.dp)
                                                        .testTag("zikir_16_9_resume_${zikir.id}")
                                                )
                                            }

                                            Column(
                                                modifier = Modifier
                                                    .align(Alignment.BottomStart)
                                                    .padding(
                                                        start = 8.dp,
                                                        end = if (showCat169Resume) 148.dp else 8.dp,
                                                        bottom = 6.dp
                                                    ),
                                                horizontalAlignment = Alignment.Start
                                            ) {
                                                if (ElementVisibilityManager.show169Counter && customNumText.isNotEmpty()) {
                                                    Text(
                                                        text = customNumText,
                                                        style = TextStyle(
                                                            fontFamily = FontFamily.SansSerif,
                                                            fontWeight = FontWeight.ExtraLight,
                                                            fontSize = 46.sp,
                                                            lineHeight = 46.sp,
                                                            letterSpacing = (-1).sp,
                                                            color = Color.White
                                                        ),
                                                        modifier = Modifier.testTag("zikir_16_9_number_${zikir.id}")
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                }

                                                if (ElementVisibilityManager.show169Text) {
                                                    Text(
                                                        text = displayTitle,
                                                        style = TextStyle(
                                                            fontFamily = LocalTurkishFontFamily.current,
                                                            fontWeight = FontWeight.Bold,
                                                            fontSize = 15.sp,
                                                            color = Color.White
                                                        ),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.testTag("zikir_16_9_text_${zikir.id}")
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LaunchedEffect(pagerState.isScrollInProgress, pagerState.currentPage) {
                        if (!pagerState.isScrollInProgress) {
                            isGestureActive = false
                            activeGestureHandledToggle = false
                        }

                        if (pagerState.currentPage > 0) {
                            isHeaderCardVisible = false
                        }
                    }

                    LaunchedEffect(
                        pagerState.currentPage,
                        pagerState.isScrollInProgress,
                        filteredZikirs,
                        ArabicSeparatorManager.separatorUpdateTrigger,
                        ArabicSeparatorManager.separatorStyle,
                        ArabicSeparatorManager.separatorSize,
                        ArabicSeparatorManager.separatorColorId
                    ) {
                        if (pagerState.isScrollInProgress) return@LaunchedEffect
                        val zikir = filteredZikirs.getOrNull(pagerState.currentPage) ?: return@LaunchedEffect
                        delay(120)
                        val zikirKey = if (zikir.id.startsWith("core_esma_")) zikir.id.removePrefix("core_esma_") else zikir.id
                        val (overrideStyle, overrideSize, overrideColorId) =
                            ArabicSeparatorManager.getZikirSeparatorOverrides(context, zikirKey)
                        withContext(Dispatchers.Default) {
                            prewarmReaderContentCache(
                                arabicReading1 = zikir.arabicReading1,
                                virtuesAndSecrets = zikir.virtuesAndSecrets,
                                overrideStyle = overrideStyle,
                                overrideSize = overrideSize,
                                overrideColorId = overrideColorId
                            )
                        }
                    }

                    if (filteredZikirs.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .filterBackground()
                                .pointerInput(Unit) {
                                    detectVerticalDragGestures { _, dragAmount ->
                                        if (dragAmount > 5f && !isHeaderCardVisible) {
                                            isHeaderCardVisible = true
                                        } else if (dragAmount < -5f && isHeaderCardVisible) {
                                            isHeaderCardVisible = false
                                        }
                                    }
                                }
                                .padding(start = 16.dp, end = 16.dp, top = topBarEstimatedHeight + 4.dp, bottom = 80.dp)
                        ) {
                            AnimatedVisibility(
                                visible = isHeaderCardVisible && ElementVisibilityManager.showCategoryHeaderCard,
                                enter = expandVertically(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)),
                                exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280))
                            ) {
                                Box(modifier = Modifier.padding(bottom = 8.dp)) {
                                    CategoryDetailHeaderCard(
                                        category = currentCategory,
                                        backgroundColor = headerCardColor,
                                        onAddSubCategoryClick = { isAddingSubCategory = true },
                                        onEditClick = { isEditingCategory = true },
                                        onDeleteClick = { showDeleteConfirmDialog = true },
                                        canDelete = !isProtectedCategory,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.padding(
                                        start = 24.dp,
                                        end = 24.dp,
                                        bottom = bottomOverlayPadding
                                    )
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
                                        text = if (searchQuery.isNotBlank()) "Arama sonucu bulunamadı" else "Henüz eklenmiş bir not yok",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 16.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (searchQuery.isNotBlank()) "\"$searchQuery\" ile eşleşen not bulunamadı." else "Sağ alttaki + butonuna basarak yeni not ekleyin",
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
                        VerticalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            key = { page -> filteredZikirs.getOrNull(page)?.id ?: page },
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(pagerState) {
                                    awaitEachGesture {
                                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                                        isGestureActive = false
                                        activeGestureHandledToggle = false
                                        fullCardDragAccumulated = 0f
                                    }
                                }
                                .nestedScroll(nestedScrollConnection)
                                .filterBackground()
                                .testTag("category_detail_full_kart_pager"),
                            contentPadding = if (isCatCanvasMode) {
                                PaddingValues(0.dp)
                            } else {
                                PaddingValues(
                                    start = 16.dp,
                                    end = 16.dp,
                                    top = topBarEstimatedHeight + 4.dp,
                                    bottom = 12.dp + bottomOverlayPadding
                                )
                            },
                            pageSpacing = if (isCatCanvasMode) 0.dp else 16.dp
                        ) { page ->
                            val cardNumber = page + 1
                            val zikir = filteredZikirs.getOrNull(page)
                            val cardBgColor = getCardBackgroundColor(
                                index = page,
                                isMixedColors = isMixedColors,
                                cardColorId = cardColorId
                            )

                            if (zikir != null) {
                                Column(
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    if (page == 0) {
                                        AnimatedVisibility(
                                            visible = isHeaderCardVisible && ElementVisibilityManager.showCategoryHeaderCard,
                                            enter = expandVertically(animationSpec = tween(280)) + fadeIn(animationSpec = tween(280)),
                                            exit = shrinkVertically(animationSpec = tween(280)) + fadeOut(animationSpec = tween(280))
                                        ) {
                                            Box(
                                                modifier = Modifier.padding(
                                                    start = if (isCatCanvasMode) 16.dp else 0.dp,
                                                    end = if (isCatCanvasMode) 16.dp else 0.dp,
                                                    top = if (isCatCanvasMode) statusBarTopDp + 8.dp else 0.dp,
                                                    bottom = 8.dp
                                                )
                                            ) {
                                                CategoryDetailHeaderCard(
                                                    category = currentCategory,
                                                    backgroundColor = headerCardColor,
                                                    onAddSubCategoryClick = { isAddingSubCategory = true },
                                                    onEditClick = { isEditingCategory = true },
                                                    onDeleteClick = { showDeleteConfirmDialog = true },
                                                    canDelete = !isProtectedCategory,
                                                    modifier = Modifier.fillMaxWidth()
                                                )
                                            }
                                        }
                                    }

                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .weight(1f)
                                            .graphicsLayer {
                                                val lastPageIndex = (filteredZikirs.size - 1).coerceAtLeast(0)
                                                if (upStretchOffset > 0f) {
                                                    if (page == lastPageIndex && size.height > 0f) {
                                                        transformOrigin = TransformOrigin(0.5f, 1.0f)
                                                        scaleY = 1f + (upStretchOffset / size.height)
                                                    } else if (page < lastPageIndex) {
                                                        translationY = -upStretchOffset
                                                    }
                                                } else if (downStretchOffset > 0f && page == 0 && size.height > 0f) {
                                                    transformOrigin = TransformOrigin(0.5f, 0.0f)
                                                    scaleY = 1f + (downStretchOffset / size.height)
                                                }
                                            }
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = Color.White),
                                                onClick = {
                                                    if (subSearchQuery.isBlank()) {
                                                        isCatCanvasSearchOpen = false
                                                    }
                                                    focusManager.clearFocus()
                                                    keyboardController?.hide()
                                                    CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, page)
                                                    onZikirClick(zikir)
                                                }
                                            )
                                            .testTag("zikir_full_card_${zikir.id}"),
                                        shape = if (isCatCanvasMode) RectangleShape else RoundedCornerShape(24.dp),
                                        colors = CardDefaults.cardColors(containerColor = cardBgColor),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (isCatCanvasMode) 0.dp else 2.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(cardBgColor)
                                        ) {
                                            val hasCatFullCover = ElementVisibilityManager.showCustomCoverImages && zikir.coverImageUri != null
                                            if (hasCatFullCover) {
                                                AsyncImage(
                                                    model = zikir.coverImageUri,
                                                    contentDescription = null,
                                                    contentScale = ContentScale.Crop,
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                            CardVisualDepthOverlay(
                                                hasCoverImage = hasCatFullCover,
                                                cornerRadius = if (isCatCanvasMode) 0.dp else 24.dp
                                            )

                                            Box(
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .padding(
                                                        start = 24.dp,
                                                        end = 24.dp,
                                                        top = if (isCatCanvasMode) statusBarTopDp + 16.dp else 24.dp,
                                                        bottom = if (isCatCanvasMode) 24.dp + bottomOverlayPadding else 24.dp
                                                    )
                                            ) {
                                                val rawDisplayTitle = if (zikir.title.isNotBlank()) zikir.title else "$cardNumber. Not"
                                                val displayTitle = remember(rawDisplayTitle) { rawDisplayTitle.replace(htmlRegex, "").trim() }
                                                val zikirKey = zikir.id
                                                val rawSubtitle = if (zikir.cardSubtitle.isNotBlank()) zikir.cardSubtitle else zikir.turkishTranslation
                                                val cleanTurkish = remember(rawSubtitle) { rawSubtitle.replace(htmlRegex, "").trim() }
                                                val catProgressRev = readerProgressRevision
                                                val catProgress = remember(zikirKey, catProgressRev, context) {
                                                    context?.let { loadReaderProgressSnapshot(it, zikirKey) }
                                                }
                                                val showCatResumeBadge = catProgress?.hasWordBookmark == true
                                                val showCatTitleOnCover = ElementVisibilityManager.showCardTitle && displayTitle.isNotEmpty()
                                                val hasCatTurkishSummary = cleanTurkish.isNotEmpty() && ElementVisibilityManager.showFullTurkishMeaning
                                                val hasCatStatusHeaderPanel = isCatTopSlotClock || showCatSleepBar || showCatWeather || (showCatBluetooth && btStatus.isConnected)
                                                val hasCatCoverPreview = hasCatStatusHeaderPanel || showCatTitleOnCover || hasCatTurkishSummary

                                                if (activeFullCardStyle == "style_1") {
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 8.dp, vertical = 4.dp)
                                                    ) {
                                                        if (hasCatCoverPreview) {
                                                            Column(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .align(Alignment.TopCenter)
                                                                    .padding(
                                                                        top = 0.dp,
                                                                        bottom = if (isLandscape) 44.dp else 82.dp
                                                                    ),
                                                                horizontalAlignment = Alignment.CenterHorizontally
                                                            ) {
                                                                if (hasCatStatusHeaderPanel) {
                                                                    SleepStatusHeaderPanel(
                                                                        calendarMeta = null,
                                                                        filteredHomeCards = emptyList(),
                                                                        todayCardNumber = com.example.dream.DreamCalendarManager.todayCardNumber().coerceAtLeast(1),
                                                                        onSelectCardNumber = {},
                                                                        formattedClockText = catLiveClockText,
                                                                        clockStyle = catClockStyle,
                                                                        clockColor = catClockColor,
                                                                        showTopClock = isCatTopSlotClock,
                                                                        clockAlignment = catClockAlignment,
                                                                        clockScale = catClockScale,
                                                                        topClockMaxHeight = catTopClockMaxHeight,
                                                                        showSleepBar = showCatSleepBar,
                                                                        sleepBarColor = catSleepBarColor,
                                                                        sleepBarCornerRadiusDp = catSleepBarCornerRadiusDp,
                                                                        sleepBarHeightDp = catSleepBarHeightDp,
                                                                        sleepBarWidthFraction = catSleepBarWidthFraction,
                                                                        sleepBarAlpha = catSleepBarAlpha,
                                                                        showSleepBarLabel = showCatSleepBarLabel,
                                                                        showWeather = showCatWeather,
                                                                        weatherSnapshot = catWeatherSnapshot,
                                                                        showBluetooth = showCatBluetooth,
                                                                        bluetoothStatus = btStatus,
                                                                        compact = isLandscape,
                                                                        headerLabelOverride = catHeaderLabel,
                                                                        modifier = Modifier.testTag("zikir_full_card_status_panel_${zikir.id}")
                                                                    )
                                                                    if (showCatTitleOnCover || hasCatTurkishSummary) {
                                                                        Spacer(modifier = Modifier.height(if (isLandscape) 6.dp else 10.dp))
                                                                    }
                                                                }

                                                                if (showCatTitleOnCover) {
                                                                    Text(
                                                                        text = displayTitle,
                                                                        style = TextStyle(
                                                                            fontFamily = LocalTurkishFontFamily.current,
                                                                            fontWeight = FontWeight.Bold,
                                                                            fontSize = if (isLandscape) 18.sp else 22.sp,
                                                                            lineHeight = if (isLandscape) 24.sp else 28.sp,
                                                                            color = Color.White,
                                                                            textAlign = TextAlign.Center
                                                                        ),
                                                                        maxLines = 2,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(horizontal = 6.dp)
                                                                    )
                                                                }

                                                                if (hasCatTurkishSummary) {
                                                                    if (showCatTitleOnCover) {
                                                                        Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 8.dp))
                                                                    }
                                                                    Text(
                                                                        text = cleanTurkish,
                                                                        style = TextStyle(
                                                                            fontFamily = LocalTurkishFontFamily.current,
                                                                            fontWeight = FontWeight.Normal,
                                                                            fontSize = if (isLandscape) 14.sp else 16.5.sp,
                                                                            lineHeight = if (isLandscape) 20.sp else 23.sp,
                                                                            color = Color.White.copy(alpha = 0.90f),
                                                                            textAlign = TextAlign.Center
                                                                        ),
                                                                        maxLines = if (isLandscape) 2 else 3,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(horizontal = 8.dp)
                                                                            .testTag("zikir_full_card_turkish_${zikir.id}")
                                                                    )
                                                                }
                                                            }
                                                        } else {
                                                            Column(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .align(Alignment.Center)
                                                                    .padding(bottom = if (isLandscape) 40.dp else 64.dp),
                                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                                            ) {
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth(0.32f)
                                                                        .height(1.dp)
                                                                        .background(
                                                                            Brush.horizontalGradient(
                                                                                listOf(
                                                                                    Color.Transparent,
                                                                                    Color.White.copy(alpha = 0.50f),
                                                                                    Color.Transparent
                                                                                )
                                                                            )
                                                                        )
                                                                )
                                                                Text(
                                                                    text = displayTitle,
                                                                    style = TextStyle(
                                                                        fontFamily = LocalTurkishFontFamily.current,
                                                                        fontWeight = FontWeight.Bold,
                                                                        fontSize = if (isLandscape) 22.sp else 26.sp,
                                                                        lineHeight = if (isLandscape) 28.sp else 34.sp,
                                                                        color = Color.White,
                                                                        textAlign = TextAlign.Center
                                                                    ),
                                                                    maxLines = 3,
                                                                    overflow = TextOverflow.Ellipsis,
                                                                    modifier = Modifier
                                                                        .fillMaxWidth()
                                                                        .padding(horizontal = 8.dp)
                                                                )
                                                                Box(
                                                                    modifier = Modifier
                                                                        .fillMaxWidth(0.32f)
                                                                        .height(1.dp)
                                                                        .background(
                                                                            Brush.horizontalGradient(
                                                                                listOf(
                                                                                    Color.Transparent,
                                                                                    Color.White.copy(alpha = 0.50f),
                                                                                    Color.Transparent
                                                                                )
                                                                            )
                                                                        )
                                                                )
                                                            }
                                                        }

                                                        val customNumText = remember(zikir.customNumber) {
                                                            zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                                                        }

                                                        Column(
                                                             modifier = Modifier
                                                                 .align(Alignment.BottomCenter)
                                                                 .fillMaxWidth()
                                                                 .padding(horizontal = 2.dp, vertical = 2.dp),
                                                             horizontalAlignment = Alignment.Start
                                                         ) {
                                                             if (customNumText.isNotEmpty() || isCatBottomRightClock || (showCatResumeBadge && catProgress != null)) {
                                                                 Row(
                                                                     modifier = Modifier.fillMaxWidth(),
                                                                     horizontalArrangement = if (customNumText.isNotEmpty()) Arrangement.SpaceBetween else Arrangement.End,
                                                                     verticalAlignment = Alignment.Bottom
                                                                 ) {
                                                                     if (customNumText.isNotEmpty()) {
                                                                         Text(
                                                                             text = customNumText,
                                                                             style = TextStyle(
                                                                                 fontFamily = FontFamily.SansSerif,
                                                                                 fontWeight = FontWeight.ExtraLight,
                                                                                 fontSize = if (isLandscape) 44.sp else 60.sp,
                                                                                 lineHeight = if (isLandscape) 44.sp else 40.sp,
                                                                                 letterSpacing = (-1).sp,
                                                                                 color = CardCounterOrange
                                                                             ),
                                                                             modifier = Modifier.testTag("zikir_full_card_number_${zikir.id}")
                                                                         )
                                                                     }
                                                                     if (isCatBottomRightClock || (showCatResumeBadge && catProgress != null)) {
                                                                         Column(
                                                                             modifier = Modifier
                                                                                 .weight(1f)
                                                                                 .padding(start = if (customNumText.isNotEmpty()) 10.dp else 0.dp, bottom = 4.dp),
                                                                             horizontalAlignment = Alignment.End,
                                                                             verticalArrangement = Arrangement.spacedBy(6.dp)
                                                                         ) {
                                                                             if (isCatBottomRightClock) {
                                                                                 Box(
                                                                                     modifier = Modifier
                                                                                         .fillMaxWidth()
                                                                                         .testTag("zikir_full_card_clock_${zikir.id}"),
                                                                                     contentAlignment = Alignment.CenterEnd
                                                                                 ) {
                                                                                     DeskClockDisplay(
                                                                                         formattedTime = catLiveClockText,
                                                                                         style = catClockStyle,
                                                                                         fgPrimary = catClockColor,
                                                                                         baseFontSize = (32f * catClockScale).sp,
                                                                                         isExpanded = true,
                                                                                         isDeskClock = false,
                                                                                         maxClockHeight = catBottomRightClockMaxHeight,
                                                                                         contentAlignment = Alignment.CenterEnd,
                                                                                         modifier = Modifier.fillMaxWidth()
                                                                                     )
                                                                                 }
                                                                             }
                                                                             if (showCatResumeBadge && catProgress != null) {
                                                                                 CardResumeButton(
                                                                                     progress = catProgress,
                                                                                     onClick = {
                                                                                         focusManager.clearFocus()
                                                                                         keyboardController?.hide()
                                                                                         CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, page)
                                                                                         onZikirResumeClick(zikir, catProgress)
                                                                                     },
                                                                                     modifier = Modifier
                                                                                         .padding(bottom = 2.dp)
                                                                                         .testTag("zikir_full_resume_${zikir.id}")
                                                                                 )
                                                                             }
                                                                         }
                                                                     }
                                                                 }
                                                             }
                                                             Text(
                                                                 text = displayTitle.uppercase(),
                                                                 style = TextStyle(
                                                                     fontFamily = LocalTurkishFontFamily.current,
                                                                     fontWeight = FontWeight.Bold,
                                                                     fontSize = 12.sp,
                                                                     letterSpacing = 1.4.sp,
                                                                     color = Color.White.copy(alpha = 0.90f)
                                                                 ),
                                                                 maxLines = 2,
                                                                 overflow = TextOverflow.Ellipsis,
                                                                 modifier = Modifier
                                                                     .fillMaxWidth()
                                                                     .padding(top = if (customNumText.isNotEmpty()) 2.dp else 0.dp)
                                                                     .testTag("zikir_full_card_title_${zikir.id}")
                                                             )
                                                         }
                                                    }
                                                } else {
                                                    val customNumText = remember(zikir.customNumber) {
                                                        zikir.customNumber?.trim()?.toIntOrNull()?.let { String.format("%02d", it) } ?: zikir.customNumber?.trim().orEmpty()
                                                    }

                                                    val catBottomAccessoryReserve = when {
                                                        isCatBottomRightClock && showCatResumeBadge && catProgress != null -> 112.dp
                                                        isCatBottomRightClock -> 68.dp
                                                        showCatResumeBadge && catProgress != null -> 46.dp
                                                        else -> 0.dp
                                                    }
                                                    Box(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(horizontal = 8.dp, vertical = 8.dp)
                                                    ) {
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxSize()
                                                                .padding(bottom = catBottomAccessoryReserve)
                                                        ) {
                                                            Row(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .padding(bottom = 12.dp)
                                                                    .offset(y = if (isLandscape) 20.dp else 0.dp),
                                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                                verticalAlignment = Alignment.Top
                                                            ) {
                                                                Column(
                                                                    modifier = Modifier.weight(1f),
                                                                    horizontalAlignment = Alignment.Start
                                                                ) {
                                                                    if (customNumText.isNotEmpty()) {
                                                                        Text(
                                                                            text = customNumText,
                                                                            style = TextStyle(
                                                                                fontFamily = FontFamily.SansSerif,
                                                                                fontWeight = FontWeight.ExtraLight,
                                                                                fontSize = 60.sp,
                                                                                lineHeight = 40.sp,
                                                                                letterSpacing = (-1).sp,
                                                                                color = CardCounterOrange
                                                                            ),
                                                                            modifier = Modifier.testTag("zikir_full_card_number_${zikir.id}")
                                                                        )
                                                                    }
                                                                    Text(
                                                                        text = displayTitle.uppercase(),
                                                                        style = TextStyle(
                                                                            fontFamily = LocalTurkishFontFamily.current,
                                                                            fontWeight = FontWeight.Bold,
                                                                            fontSize = 13.sp,
                                                                            letterSpacing = 1.4.sp,
                                                                            color = Color.White.copy(alpha = 0.92f)
                                                                        ),
                                                                        maxLines = 2,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        modifier = Modifier.padding(top = if (customNumText.isNotEmpty()) 2.dp else 0.dp)
                                                                    )
                                                                }
                                                            }

                                                            if (hasCatStatusHeaderPanel) {
                                                                SleepStatusHeaderPanel(
                                                                    calendarMeta = null,
                                                                    filteredHomeCards = emptyList(),
                                                                    todayCardNumber = com.example.dream.DreamCalendarManager.todayCardNumber().coerceAtLeast(1),
                                                                    onSelectCardNumber = {},
                                                                    formattedClockText = catLiveClockText,
                                                                    clockStyle = catClockStyle,
                                                                    clockColor = catClockColor,
                                                                    showTopClock = isCatTopSlotClock,
                                                                    clockAlignment = catClockAlignment,
                                                                    clockScale = catClockScale,
                                                                    topClockMaxHeight = catTopClockMaxHeight,
                                                                    showSleepBar = showCatSleepBar,
                                                                    sleepBarColor = catSleepBarColor,
                                                                    sleepBarCornerRadiusDp = catSleepBarCornerRadiusDp,
                                                                    sleepBarHeightDp = catSleepBarHeightDp,
                                                                    sleepBarWidthFraction = catSleepBarWidthFraction,
                                                                    sleepBarAlpha = catSleepBarAlpha,
                                                                    showSleepBarLabel = showCatSleepBarLabel,
                                                                    showWeather = showCatWeather,
                                                                    weatherSnapshot = catWeatherSnapshot,
                                                                    showBluetooth = showCatBluetooth,
                                                                    bluetoothStatus = btStatus,
                                                                    compact = isLandscape,
                                                                    headerLabelOverride = catHeaderLabel,
                                                                    modifier = Modifier
                                                                        .padding(vertical = 4.dp)
                                                                        .testTag("zikir_full_card_status_panel_${zikir.id}")
                                                                )
                                                            }

                                                            Column(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .weight(1f),
                                                                verticalArrangement = Arrangement.Center
                                                            ) {

                                                                if (hasCatTurkishSummary) {
                                                                    Row(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .padding(bottom = 6.dp),
                                                                        verticalAlignment = Alignment.CenterVertically
                                                                    ) {
                                                                        CardEditorialVerticalAccent()
                                                                        Spacer(modifier = Modifier.width(14.dp))
                                                                        Text(
                                                                            text = cleanTurkish,
                                                                            style = TextStyle(
                                                                                fontFamily = LocalTurkishFontFamily.current,
                                                                                fontWeight = FontWeight.Medium,
                                                                                fontSize = 18.sp,
                                                                                lineHeight = 26.sp,
                                                                                color = Color.White.copy(alpha = 0.94f),
                                                                                textAlign = TextAlign.Start
                                                                            ),
                                                                            maxLines = 4,
                                                                            overflow = TextOverflow.Ellipsis,
                                                                            modifier = Modifier
                                                                                .weight(1f)
                                                                                .testTag("zikir_full_card_turkish_${zikir.id}")
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }

                                                        if (isCatBottomRightClock || (showCatResumeBadge && catProgress != null)) {
                                                            Column(
                                                                modifier = Modifier
                                                                    .fillMaxWidth()
                                                                    .align(Alignment.BottomEnd),
                                                                horizontalAlignment = Alignment.End,
                                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                                            ) {
                                                                if (isCatBottomRightClock) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .fillMaxWidth()
                                                                            .testTag("zikir_full_card_clock_${zikir.id}"),
                                                                        contentAlignment = Alignment.CenterEnd
                                                                    ) {
                                                                        DeskClockDisplay(
                                                                            formattedTime = catLiveClockText,
                                                                            style = catClockStyle,
                                                                            fgPrimary = catClockColor,
                                                                            baseFontSize = (32f * catClockScale).sp,
                                                                            isExpanded = true,
                                                                            isDeskClock = false,
                                                                            maxClockHeight = catBottomRightClockMaxHeight,
                                                                            contentAlignment = Alignment.CenterEnd,
                                                                            modifier = Modifier.fillMaxWidth()
                                                                        )
                                                                    }
                                                                }
                                                                if (showCatResumeBadge && catProgress != null) {
                                                                    CardResumeButton(
                                                                        progress = catProgress,
                                                                        onClick = {
                                                                            focusManager.clearFocus()
                                                                            keyboardController?.hide()
                                                                            CategoryNavigationStore.saveLastSelectedZikir(currentCategory.id, zikir.id, page)
                                                                            onZikirResumeClick(zikir, catProgress)
                                                                        },
                                                                        modifier = Modifier.testTag("zikir_full_resume_${zikir.id}")
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        val effectiveCategoryDetailTitle = currentCategory.innerTitle?.takeIf { it.isNotBlank() }
            ?: currentCategory.name.ifBlank { "Özel Notlar" }

        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .then(
                    if (isCanvasFullScreenActive) {
                        Modifier
                            .height(0.dp)
                            .clipToBounds()
                            .graphicsLayer { alpha = 0f }
                    } else {
                        Modifier.wrapContentHeight()
                    }
                )
        ) {
            AppTopBar(
                title = effectiveCategoryDetailTitle,
                searchQuery = subSearchQuery,
                onSearchQueryChange = { subSearchQuery = it },
                isScrolling = isTopBarScrolling,
                themeColor = themeColor,
                focusRequester = subSearchFocusRequester,
                showSearch = true,
                manageStatusBar = !isCanvasFullScreenActive,
                screenKey = Pair(currentCategory.id, subSearchQuery.isNotBlank())
            )
        }

        val isFabVisible = if (categoryType == "records") ElementVisibilityManager.showRecordsFab else ElementVisibilityManager.showMemorizationFab
        if (subSearchQuery.isBlank() && currentCategory.subCategories.isEmpty() && isFabVisible) {
            FloatingActionButton(
                onClick = onAddZikirClick,
                containerColor = themeColor,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(
                        end = 24.dp,
                        bottom = 24.dp + bottomOverlayPadding
                    )
                    .size(56.dp)
                    .testTag("add_zikir_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Yeni Not Ekle",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
