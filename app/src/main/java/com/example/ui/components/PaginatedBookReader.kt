package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.ui.theme.LocalTurkishFontFamily

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalViewConfiguration
import androidx.compose.ui.unit.TextUnit
import com.example.ui.screens.DailyVirdHatimManager
import com.example.util.AppHaptics
import kotlinx.coroutines.launch
import kotlin.math.abs

data class ExternalPageJumpRequest(
    val targetMode: ReaderContentMode? = null,
    val targetPageIndex: Int,
    val nonce: Int
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PaginatedBookReader(
    zikirKey: String,
    hasBeenEdited: Boolean,
    allPassages: List<ReaderPassageBlock>,
    contentMode: ReaderContentMode,
    styleConfig: ReaderStyleConfig,
    selectionState: TextSelectionState,
    onSelectionChange: (TextSelectionState) -> Unit,
    onClearSelection: () -> Unit,
    isEditMode: Boolean,
    isFullScreenMode: Boolean,
    onToggleFullScreen: () -> Unit,
    isActivityScrolling: Boolean,
    topPadding: Dp,
    textVerticalOffsetDp: Int,
    themeColor: Color,
    visualNoteImageUris: List<String>,
    onImageClick: (Int) -> Unit,
    userNoteText: String,
    isNoteEditMode: Boolean,
    onUserNoteChange: (String) -> Unit,
    onNoteEditToggleSave: () -> Unit,
    onScrollSignalsChanged: (isScrolledAwayFromTop: Boolean, isScrollInProgress: Boolean) -> Unit,
    onSelectMode: (ReaderContentMode) -> Unit = {},
    externalPageJumpRequest: ExternalPageJumpRequest? = null,
    onPagesUpdated: (List<BookReaderPage>, Int) -> Unit = { _, _ -> },
    onPaginationMetricsChanged: (availableWidthPx: Int, availableHeightPx: Int) -> Unit = { _, _ -> },
    dailyHizbCardNumber: Int? = null,
    onNextSection: (() -> Unit)? = null,
    onPreviousSection: (() -> Unit)? = null,
    openAtFirstPage: Boolean = false,
    openAtLastPage: Boolean = false,
    openAtPage: Int? = null,
    openAtBookmark: Boolean = false,
    noteFontSizePx: Int = REFERENCE_PAGINATION_FONT_SIZE_PX,
    noteLineSpacingOffset: Int = 0,
    noteLetterSpacingOffset: Float = 0f,
    noteVerticalOffsetDp: Int = 0,
    trackerCardNumber: Int? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val viewConfig = LocalViewConfiguration.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val noteFocusRequester = remember(zikirKey) { FocusRequester() }
    val imeBottomPx = WindowInsets.ime.getBottom(density)
    val isImeOpen = imeBottomPx > 0

    val filteredPassages = remember(allPassages, contentMode) {
        filterPassagesForMode(allPassages, contentMode)
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(isEditMode, isNoteEditMode, selectionState.isSelected, selectionState.editingAnnotationId) {
                detectTapGestures {
                    if (selectionState.isSelected || selectionState.editingAnnotationId != null) {
                        onClearSelection()
                    } else if (!isEditMode && !isNoteEditMode) {
                        onToggleFullScreen()
                    }
                }
            }
            .testTag("reader_scroll_container")
    ) {
        val horizontalPaddingDp = 11.dp
        val bottomReservedDp = 40.dp

        var stableMaxWidthDp by remember { mutableStateOf(maxWidth) }
        var stableMaxHeightDp by remember { mutableStateOf(maxHeight) }
        if (!isImeOpen) {
            if (maxWidth != stableMaxWidthDp) stableMaxWidthDp = maxWidth
            if (maxHeight != stableMaxHeightDp) stableMaxHeightDp = maxHeight
        }

        val availableWidthPx = remember(stableMaxWidthDp, density) {
            with(density) { (stableMaxWidthDp - horizontalPaddingDp * 2).coerceAtLeast(100.dp).roundToPx() }
        }
        val stableAvailableHeightPx = remember(stableMaxHeightDp, density) {
            with(density) { (stableMaxHeightDp - 80.dp - 60.dp).coerceAtLeast(160.dp).roundToPx() }
        }
        LaunchedEffect(availableWidthPx, stableAvailableHeightPx) {
            onPaginationMetricsChanged(availableWidthPx, stableAvailableHeightPx)
        }

        val paginationStyleConfig = remember(
            styleConfig.arabicFontFamily,
            styleConfig.turkishFontFamily,
            styleConfig.arabic1Align,
            styleConfig.arabic2Align,
            styleConfig.turkishAlign,
            styleConfig.virtuesTrAlign,
            styleConfig.virtuesArAlign,
            styleConfig.separatorStyle,
            styleConfig.separatorSize,
            styleConfig.separatorColorId,
            styleConfig.themeColor
        ) {
            styleConfig.copy(
                fontSizePx = REFERENCE_PAGINATION_FONT_SIZE_PX,
                effectiveArabicLineSpacingOffset = 0,
                effectiveArabicLetterSpacingOffset = 0f
            )
        }

        val pages = remember(
            filteredPassages,
            availableWidthPx,
            stableAvailableHeightPx,
            paginationStyleConfig,
            hasBeenEdited
        ) {
            paginateReaderPassages(
                passages = if (hasBeenEdited) filteredPassages else emptyList(),
                textMeasurer = textMeasurer,
                maxWidthPx = availableWidthPx,
                maxHeightPx = stableAvailableHeightPx,
                density = density,
                styleConfig = paginationStyleConfig,
                estimatedNotesFooterHeightPx = 0,
                includeNotes = true,
                allowTrailingNotesPage = true,
                alwaysTrailingNotesPage = true
            )
        }

        val initialPage = remember(zikirKey, contentMode, pages.size, openAtFirstPage, openAtLastPage, openAtPage, openAtBookmark) {
            val maxIdx = (pages.size - 1).coerceAtLeast(0)
            val bookmarkPageIdx = if (openAtBookmark) {
                findReadingBookmarkForZikir(zikirKey)
                    ?.takeIf { it.mode == contentMode }
                    ?.let { findPageIndexForBookmark(pages, it) }
                    ?.takeIf { it >= 0 }
            } else null
            when {
                openAtLastPage -> maxIdx
                openAtFirstPage -> 0
                bookmarkPageIdx != null -> bookmarkPageIdx.coerceIn(0, maxIdx)
                openAtPage != null -> openAtPage.coerceIn(0, maxIdx)
                else -> loadReaderLastPage(context, zikirKey, contentMode).coerceIn(0, maxIdx)
            }
        }

        val pagerState = rememberPagerState(
            initialPage = initialPage,
            pageCount = { pages.size.coerceAtLeast(1) }
        )

        var hasAppliedOpenBookmarkJump by remember(zikirKey, openAtBookmark) { mutableStateOf(false) }
        val bookmarkAnnotationsSnapshot = if (openAtBookmark) globalUserAnnotations.toList() else emptyList()
        LaunchedEffect(zikirKey, contentMode, pages, openAtBookmark, bookmarkAnnotationsSnapshot) {
            if (openAtBookmark && !hasAppliedOpenBookmarkJump && pages.isNotEmpty()) {
                val bookmark = findReadingBookmarkForZikir(zikirKey, bookmarkAnnotationsSnapshot)
                    ?.takeIf { it.mode == contentMode }
                if (bookmark != null) {
                    val targetIdx = findPageIndexForBookmark(pages, bookmark)
                    if (targetIdx >= 0) {
                        hasAppliedOpenBookmarkJump = true
                        val safeIdx = targetIdx.coerceIn(0, pages.lastIndex)
                        if (pagerState.currentPage != safeIdx) {
                            pagerState.scrollToPage(safeIdx)
                        }
                    }
                }
            }
        }

        var previousMode by remember(zikirKey) { mutableStateOf(contentMode) }
        var anchorVerseId by remember(zikirKey) { mutableStateOf<String?>(null) }
        var anchorOrderIndex by remember(zikirKey) { mutableIntStateOf(0) }
        var lastHandledJumpNonce by remember(zikirKey) { mutableIntStateOf(-1) }

        LaunchedEffect(pagerState.currentPage, pages, hasBeenEdited) {
            if (previousMode != contentMode) return@LaunchedEffect
            val page = pages.getOrNull(pagerState.currentPage)
            val firstBlock = page?.blocks?.firstOrNull()
            if (firstBlock != null) {
                anchorVerseId = firstBlock.baseVerseId
                anchorOrderIndex = firstBlock.sourceOrderIndex
            }
            if (hasBeenEdited && filteredPassages.isNotEmpty()) {
                saveReaderLastPage(context, zikirKey, contentMode, pagerState.currentPage, pages.size)
            }
        }

        LaunchedEffect(contentMode, pages, externalPageJumpRequest) {
            if (previousMode != contentMode) {
                previousMode = contentMode
                val pendingJump = externalPageJumpRequest?.takeIf {
                    it.nonce != lastHandledJumpNonce && (it.targetMode == null || it.targetMode == contentMode)
                }
                if (pendingJump != null && pages.isNotEmpty()) {
                    lastHandledJumpNonce = pendingJump.nonce
                    val targetPage = pendingJump.targetPageIndex.coerceIn(0, pages.lastIndex)
                    pagerState.scrollToPage(targetPage)
                    if (hasBeenEdited && filteredPassages.isNotEmpty()) {
                        saveReaderLastPage(context, zikirKey, contentMode, targetPage, pages.size)
                    }
                } else {
                    val savedModePage = loadReaderLastPage(context, zikirKey, contentMode)
                        .coerceIn(0, (pages.size - 1).coerceAtLeast(0))
                    pagerState.scrollToPage(savedModePage)
                    if (hasBeenEdited && filteredPassages.isNotEmpty()) {
                        saveReaderLastPage(context, zikirKey, contentMode, savedModePage, pages.size)
                    }
                }
            } else if (pagerState.currentPage >= pages.size && pages.isNotEmpty()) {
                pagerState.scrollToPage(pages.lastIndex)
            }
        }

        LaunchedEffect(isNoteEditMode) {
            if (isNoteEditMode) {
                val notesPageIndex = pages.indexOfFirst { it.includeNotesFooter }
                if (notesPageIndex != -1 && pagerState.currentPage != notesPageIndex) {
                    pagerState.animateScrollToPage(notesPageIndex)
                }
            } else {
                keyboardController?.hide()
                focusManager.clearFocus()
            }
        }

        val coroutineScope = rememberCoroutineScope()
        var showGoToPageDialog by remember { mutableStateOf(false) }

        LaunchedEffect(pages, pagerState.currentPage) {
            onPagesUpdated(pages, pagerState.currentPage)
        }

        LaunchedEffect(externalPageJumpRequest, pages, contentMode) {
            val req = externalPageJumpRequest ?: return@LaunchedEffect
            if (req.nonce == lastHandledJumpNonce) return@LaunchedEffect
            if (req.targetMode != null && req.targetMode != contentMode) return@LaunchedEffect
            if (pages.isEmpty()) return@LaunchedEffect
            lastHandledJumpNonce = req.nonce
            val targetPage = req.targetPageIndex.coerceIn(0, pages.lastIndex)
            if (targetPage != pagerState.currentPage) {
                if (abs(targetPage - pagerState.currentPage) > 8) {
                    pagerState.scrollToPage(targetPage)
                } else {
                    pagerState.animateScrollToPage(targetPage)
                }
            }
            if (hasBeenEdited && filteredPassages.isNotEmpty()) {
                saveReaderLastPage(context, zikirKey, contentMode, targetPage, pages.size)
            }
        }

        var activePageVerticallyScrolled by remember { mutableStateOf(false) }
        var activePageVerticalScrollInProgress by remember { mutableStateOf(false) }

        val overallScrollInProgress = pagerState.isScrollInProgress || activePageVerticalScrollInProgress || isActivityScrolling
        LaunchedEffect(activePageVerticallyScrolled, overallScrollInProgress) {
            onScrollSignalsChanged(activePageVerticallyScrolled, overallScrollInProgress)
        }

        val latestOnNextSection by rememberUpdatedState(onNextSection)
        val latestOnPreviousSection by rememberUpdatedState(onPreviousSection)
        val latestNoteEditMode by rememberUpdatedState(isNoteEditMode)
        val latestSelectionActive by rememberUpdatedState(
            selectionState.isSelected || selectionState.editingAnnotationId != null
        )
        val dragTriggerPx = remember(density) { with(density) { 42.dp.toPx() } }
        val flingMinPx = remember(density) { with(density) { 22.dp.toPx() } }
        val backCancelPx = remember(density) { with(density) { 10.dp.toPx() } }
        val touchSlopPx = viewConfig.touchSlop

        val boundarySwipeModifier = Modifier.pointerInput(zikirKey, contentMode, pages.size, isEditMode) {
            awaitEachGesture {
                val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                val lastIdx = (pages.size - 1).coerceAtLeast(0)
                val canInteract = !isEditMode &&
                    !latestNoteEditMode &&
                    !latestSelectionActive &&
                    abs(pagerState.currentPageOffsetFraction) < 0.03f &&
                    !pagerState.isScrollInProgress
                val startedAtEnd = canInteract &&
                    latestOnNextSection != null &&
                    pagerState.currentPage == lastIdx
                val startedAtStart = canInteract &&
                    latestOnPreviousSection != null &&
                    pagerState.currentPage == 0

                if (!startedAtEnd && !startedAtStart) return@awaitEachGesture

                val pointerId = down.id
                val downPos = down.position
                val downTimeMs = System.currentTimeMillis()
                var triggered = false

                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.changes.count { it.pressed } > 1) break
                    val change = event.changes.firstOrNull { it.id == pointerId } ?: break
                    val dx = change.position.x - downPos.x
                    val dy = change.position.y - downPos.y

                    if (!change.pressed) {
                        val elapsedMs = System.currentTimeMillis() - downTimeMs
                        if (!triggered && !latestSelectionActive) {
                            val shouldNext = startedAtEnd &&
                                latestOnNextSection != null &&
                                pagerState.currentPage == lastIdx &&
                                abs(pagerState.currentPageOffsetFraction) < 0.04f &&
                                dx >= flingMinPx &&
                                dx > abs(dy) * 1.25f &&
                                (elapsedMs <= 350L || dx >= dragTriggerPx * 0.7f)
                            val shouldPrev = startedAtStart &&
                                latestOnPreviousSection != null &&
                                pagerState.currentPage == 0 &&
                                abs(pagerState.currentPageOffsetFraction) < 0.04f &&
                                -dx >= flingMinPx &&
                                -dx > abs(dy) * 1.25f &&
                                (elapsedMs <= 350L || -dx >= dragTriggerPx * 0.7f)
                            if (shouldNext) {
                                triggered = true
                                AppHaptics.performClick(view, haptic)
                                latestOnNextSection?.invoke()
                            } else if (shouldPrev) {
                                triggered = true
                                AppHaptics.performClick(view, haptic)
                                latestOnPreviousSection?.invoke()
                            }
                        }
                        break
                    }

                    if (startedAtEnd && !startedAtStart && (dx < -backCancelPx || pagerState.currentPage != lastIdx)) {
                        break
                    }
                    if (startedAtStart && !startedAtEnd && (dx > backCancelPx || pagerState.currentPage != 0)) {
                        break
                    }

                    if (abs(dy) > touchSlopPx && abs(dy) > abs(dx) * 1.2f) {
                        break
                    }

                    if (!triggered && !latestSelectionActive) {
                        if (startedAtEnd &&
                            latestOnNextSection != null &&
                            pagerState.currentPage == lastIdx &&
                            abs(pagerState.currentPageOffsetFraction) < 0.04f &&
                            dx >= dragTriggerPx &&
                            dx > abs(dy) * 1.25f
                        ) {
                            triggered = true
                            AppHaptics.performClick(view, haptic)
                            latestOnNextSection?.invoke()
                            break
                        }
                        if (startedAtStart &&
                            latestOnPreviousSection != null &&
                            pagerState.currentPage == 0 &&
                            abs(pagerState.currentPageOffsetFraction) < 0.04f &&
                            -dx >= dragTriggerPx &&
                            -dx > abs(dy) * 1.25f
                        ) {
                            triggered = true
                            AppHaptics.performClick(view, haptic)
                            latestOnPreviousSection?.invoke()
                            break
                        }
                    }
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .then(boundarySwipeModifier),
            reverseLayout = true,
            beyondViewportPageCount = 1
        ) { pageIndex ->
            val page = pages.getOrElse(pageIndex) {
                BookReaderPage(
                    pageIndex = pageIndex,
                    blocks = emptyList(),
                    includeNotesFooter = true,
                    isNotesOnlyPage = true
                )
            }
            val pageVerticalScrollState = rememberScrollState()
            val isCurrentPage = pageIndex == pagerState.currentPage

            val isPageScrolledAway by remember {
                derivedStateOf {
                    pageVerticalScrollState.value > 0
                }
            }

            LaunchedEffect(isCurrentPage, isPageScrolledAway, pageVerticalScrollState.isScrollInProgress) {
                if (isCurrentPage) {
                    activePageVerticallyScrolled = isPageScrolledAway
                    activePageVerticalScrollInProgress = pageVerticalScrollState.isScrollInProgress
                }
            }

            val lastContentPageIndex = remember(pages) {
                pages.indexOfLast { !it.isNotesOnlyPage }.takeIf { it >= 0 } ?: pages.lastIndex
            }
            val showBottomHizbButton = hasBeenEdited &&
                DailyVirdHatimManager.isDailyHizbCard(dailyHizbCardNumber) &&
                dailyHizbCardNumber != null &&
                pageIndex == lastContentPageIndex &&
                !isImeOpen

            val scrollBottomPaddingDp = if (showBottomHizbButton) 8.dp else bottomReservedDp

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(pageVerticalScrollState)
                        .padding(
                            start = horizontalPaddingDp,
                            end = horizontalPaddingDp,
                            top = topPadding,
                            bottom = scrollBottomPaddingDp
                        ),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                if (hasBeenEdited && page.blocks.isNotEmpty()) {
                    page.blocks.forEach { block ->
                        val isBlockSelected = (selectionState.isSelected || selectionState.editingAnnotationId != null) &&
                            selectionState.verseId == block.verseId
                        val useSeparators = (block.kind == PassageKind.ARABIC1 ||
                            block.kind == PassageKind.VIRTUE_ARABIC ||
                            block.kind == PassageKind.VIRTUE_PARAGRAPH ||
                            block.kind == PassageKind.VIRTUE_BIBLIOGRAPHY) && !block.isArabicHeading && !block.isSectionHeading && !block.isBesmele

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .zIndex(if (isBlockSelected) 50f else 0f)
                                .padding(
                                    top = block.topSpacingDp.dp,
                                    bottom = block.bottomSpacingDp.dp
                                )
                                .offset(y = textVerticalOffsetDp.dp)
                        ) {
                            if (block.isArabicHeading || block.isSectionHeading) {
                                val headingStyle = buildBlockTextStyle(block, styleConfig)
                                val headingAccent = resolveArabicHeadingColor(themeColor, headingStyle.color)
                                val headingTestTag = if (block.isArabicHeading) {
                                    "reader_arabic_heading_${block.id}"
                                } else {
                                    "reader_section_heading_${block.id}"
                                }
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag(headingTestTag),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    SelectableTextReader(
                                        text = block.displayHtml,
                                        selectionState = selectionState,
                                        onSelectionChange = onSelectionChange,
                                        onClearSelection = onClearSelection,
                                        onTap = { if (!isEditMode) onToggleFullScreen() },
                                        verseId = block.verseId,
                                        isScrollInProgress = overallScrollInProgress,
                                        textStyle = headingStyle,
                                        modifier = Modifier.fillMaxWidth(),
                                        overrideStyle = null,
                                        overrideSize = null,
                                        overrideColorId = null,
                                        precomputedAnnotatedString = block.precomputedAnnotatedString
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(0.55f)
                                            .height(1.dp)
                                            .background(
                                                Brush.horizontalGradient(
                                                    listOf(
                                                        Color.Transparent,
                                                        headingAccent.copy(alpha = 0.45f),
                                                        headingAccent.copy(alpha = 0.45f),
                                                        Color.Transparent
                                                    )
                                                )
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                }
                            } else {
                                SelectableTextReader(
                                    text = block.displayHtml,
                                    selectionState = selectionState,
                                    onSelectionChange = onSelectionChange,
                                    onClearSelection = onClearSelection,
                                    onTap = { if (!isEditMode) onToggleFullScreen() },
                                    verseId = block.verseId,
                                    isScrollInProgress = overallScrollInProgress,
                                    textStyle = buildBlockTextStyle(block, styleConfig),
                                    modifier = Modifier.fillMaxWidth(),
                                    overrideStyle = if (useSeparators) styleConfig.separatorStyle else null,
                                    overrideSize = if (useSeparators) styleConfig.separatorSize else null,
                                    overrideColorId = if (useSeparators) styleConfig.separatorColorId else null,
                                    precomputedAnnotatedString = block.precomputedAnnotatedString
                                )
                            }
                        }
                    }
                } else if (hasBeenEdited && allPassages.isNotEmpty() && filteredPassages.isEmpty()) {
                    val availableAlternatives = remember(allPassages, contentMode) {
                        listOf(
                            ReaderContentMode.ARAPCA,
                            ReaderContentMode.OKUNUSU,
                            ReaderContentMode.ANLAM
                        ).filter { candidate ->
                            candidate != contentMode && filterPassagesForMode(allPassages, candidate).isNotEmpty()
                        }
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp, horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Bu bölümde ${contentMode.label.lowercase(java.util.Locale("tr"))} içeriği henüz eklenmemiş.",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 14.sp,
                                color = Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                        )
                        if (availableAlternatives.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                availableAlternatives.forEach { altMode ->
                                    Box(
                                        modifier = Modifier
                                            .background(
                                                color = themeColor.copy(alpha = 0.12f),
                                                shape = RoundedCornerShape(20.dp)
                                            )
                                            .clickable { onSelectMode(altMode) }
                                            .padding(horizontal = 14.dp, vertical = 8.dp)
                                            .testTag("empty_mode_switch_${altMode.storageKey}")
                                    ) {
                                        Text(
                                            text = altMode.label,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = themeColor
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                if (page.includeNotesFooter) {
                    val notesVerticalOffset = if (page.isNotesOnlyPage) noteVerticalOffsetDp.dp else textVerticalOffsetDp.dp
                    val notesTopPad = if (page.isNotesOnlyPage) 10.dp else 20.dp
                    val resolvedNoteFontSizeSp = (noteFontSizePx * 0.375f).coerceIn(10.5f, 26f).sp
                    val resolvedNoteLineHeightSp = ((noteFontSizePx * 0.56f) + noteLineSpacingOffset)
                        .coerceAtLeast(noteFontSizePx * 0.38f)
                        .sp
                    val resolvedNoteLetterSpacing = if (noteLetterSpacingOffset != 0f) {
                        noteLetterSpacingOffset.sp
                    } else {
                        TextUnit.Unspecified
                    }

                    if (visualNoteImageUris.isNotEmpty()) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = notesTopPad)
                                .offset(y = notesVerticalOffset)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(14.dp)
                                        .background(themeColor.copy(alpha = 0.75f), RoundedCornerShape(2.dp))
                                )
                                Text(
                                    text = "GÖRSEL NOTLAR",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        letterSpacing = 1.1.sp,
                                        color = Color(0xFF475569)
                                    )
                                )
                            }
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                visualNoteImageUris.chunked(3).forEach { rowUris ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        for (i in 0 until 3) {
                                            if (i < rowUris.size) {
                                                val uri = rowUris[i]
                                                val idx = visualNoteImageUris.indexOf(uri)
                                                Card(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(1f)
                                                        .clickable {
                                                            onImageClick(if (idx >= 0) idx else 0)
                                                        },
                                                    shape = RoundedCornerShape(12.dp)
                                                ) {
                                                    AsyncImage(
                                                        model = uri,
                                                        contentDescription = "Visual Note",
                                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val resolvedTrackerCardNum = trackerCardNumber ?: run {
                        Regex("""(\d+)$""").find(zikirKey)?.groupValues?.getOrNull(1)?.toIntOrNull()
                    }
                    DayTrackerRecordsSection(
                        cardNumber = resolvedTrackerCardNum,
                        themeColor = themeColor,
                        modifier = Modifier
                            .padding(
                                top = if (visualNoteImageUris.isNotEmpty()) 16.dp else notesTopPad,
                                bottom = 6.dp
                            )
                            .offset(y = notesVerticalOffset)
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                top = if (visualNoteImageUris.isNotEmpty()) 22.dp else notesTopPad,
                                bottom = 18.dp
                            )
                            .offset(y = notesVerticalOffset)
                            .testTag("reader_notes_section")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(if (page.isNotesOnlyPage) 26.dp else 18.dp)
                                        .background(themeColor, RoundedCornerShape(2.dp))
                                )
                                Column {
                                    Text(
                                        text = "BENİM NOTUM",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            letterSpacing = 1.2.sp,
                                            color = Color(0xFF1E293B)
                                        )
                                    )
                                    if (page.isNotesOnlyPage) {
                                        Text(
                                            text = "Kişisel tefekkür ve bölüm notları",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 11.5.sp,
                                                color = Color(0xFF94A3B8)
                                            )
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier
                                    .background(
                                        color = if (isNoteEditMode) themeColor else themeColor.copy(alpha = 0.08f),
                                        shape = RoundedCornerShape(20.dp)
                                    )
                                    .then(
                                        if (!isNoteEditMode) {
                                            Modifier.border(
                                                width = 1.dp,
                                                color = themeColor.copy(alpha = 0.22f),
                                                shape = RoundedCornerShape(20.dp)
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { onNoteEditToggleSave() }
                                    .padding(vertical = 7.dp, horizontal = 13.dp)
                                    .testTag("note_edit_toggle_button")
                            ) {
                                Icon(
                                    imageVector = if (isNoteEditMode) Icons.Filled.Check else Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = if (isNoteEditMode) Color.White else themeColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isNoteEditMode) "KAYDET" else if (userNoteText.isNotBlank()) "DÜZENLE" else "NOT EKLE",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        letterSpacing = 0.5.sp,
                                        color = if (isNoteEditMode) Color.White else themeColor
                                    )
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .height(1.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            themeColor.copy(alpha = 0.28f),
                                            themeColor.copy(alpha = 0.08f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        if (isNoteEditMode) {
                            LaunchedEffect(isCurrentPage) {
                                if (isCurrentPage) {
                                    try {
                                        noteFocusRequester.requestFocus()
                                    } catch (_: Exception) {}
                                    keyboardController?.show()
                                }
                            }
                            LaunchedEffect(isCurrentPage, isImeOpen) {
                                if (isCurrentPage && isImeOpen) {
                                    pageVerticalScrollState.animateScrollTo(pageVerticalScrollState.maxValue)
                                }
                            }
                            ZeroPaddingOutlinedTextField(
                                value = userNoteText,
                                onValueChange = onUserNoteChange,
                                focusRequester = noteFocusRequester,
                                respectCustomTextStyle = true,
                                textStyle = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = resolvedNoteFontSizeSp,
                                    lineHeight = resolvedNoteLineHeightSp,
                                    letterSpacing = resolvedNoteLetterSpacing,
                                    color = Color(0xFF1E293B)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 140.dp)
                                    .testTag("note_edit_field"),
                                placeholder = {
                                    Text(
                                        "Arama sonuçlarında kolay bulmak için kelime veya kişisel notunuzu buraya girebilirsiniz...",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = resolvedNoteFontSizeSp,
                                            lineHeight = resolvedNoteLineHeightSp,
                                            color = Color(0xFF94A3B8)
                                        )
                                    )
                                },
                                minLines = 3,
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp),
                                focusedBorderColor = themeColor.copy(alpha = 0.45f),
                                unfocusedBorderColor = themeColor.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp)
                            )
                        } else if (userNoteText.isNotBlank()) {
                            Text(
                                text = userNoteText,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = resolvedNoteFontSizeSp,
                                    lineHeight = resolvedNoteLineHeightSp,
                                    letterSpacing = resolvedNoteLetterSpacing,
                                    textAlign = TextAlign.Start,
                                    color = Color(0xFF1E293B)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("note_saved_text")
                            )
                        } else {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        color = themeColor.copy(alpha = 0.035f),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .clickable { onNoteEditToggleSave() }
                                    .padding(horizontal = 14.dp, vertical = 18.dp)
                                    .testTag("note_empty_placeholder"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    tint = themeColor.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Bu bölüme özel not veya tefekkür eklemek için dokunun...",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = resolvedNoteFontSizeSp,
                                        lineHeight = resolvedNoteLineHeightSp,
                                        letterSpacing = resolvedNoteLetterSpacing,
                                        color = Color(0xFF64748B)
                                    )
                                )
                            }
                        }
                    }
                }
                }

                if (showBottomHizbButton && dailyHizbCardNumber != null) {
                    val isCompleted = DailyVirdHatimManager.isHizbCompleted(dailyHizbCardNumber)
                    val hizbDayName = DailyVirdHatimManager.weeklyHizbs
                        .firstOrNull { it.cardNumber == dailyHizbCardNumber }?.dayName ?: "Bölüm"
                    val totalHatimSteps = DailyVirdHatimManager.weeklyHizbs.size
                    val buttonBottomPadding = if (pages.size > 1) 46.dp else 16.dp
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = horizontalPaddingDp,
                                end = horizontalPaddingDp,
                                top = 6.dp,
                                bottom = buttonBottomPadding
                            )
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                AppHaptics.performClick(view, haptic)
                                DailyVirdHatimManager.toggleHizbCompleted(context, dailyHizbCardNumber)
                            }
                            .background(
                                color = if (isCompleted) themeColor else themeColor.copy(alpha = 0.08f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .border(
                                border = BorderStroke(1.dp, themeColor.copy(alpha = if (isCompleted) 1f else 0.35f)),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("reader_hizb_complete_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                                contentDescription = null,
                                tint = if (isCompleted) Color.White else themeColor
                            )
                            Text(
                                text = if (isCompleted) {
                                    "$hizbDayName Okundu ✓ (${DailyVirdHatimManager.completedHizbCards.size}/$totalHatimSteps)"
                                } else {
                                    "$hizbDayName Bölümünü Okundu İşaretle"
                                },
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isCompleted) Color.White else themeColor
                                )
                            )
                        }
                    }
                }
            }
        }

        if (pages.size > 1 && !isImeOpen) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.dp)
                    .background(
                        color = themeColor.copy(alpha = 0.10f),
                        shape = RoundedCornerShape(12.dp)
                    )
                    .clickable { showGoToPageDialog = true }
                    .padding(horizontal = 12.dp, vertical = 5.dp)
                    .testTag("reader_page_indicator")
            ) {
                Text(
                    text = "Sayfa ${pagerState.currentPage + 1} / ${pages.size}",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = themeColor
                    )
                )
            }
        }

        if (showGoToPageDialog && pages.size > 1) {
            GoToPageDialog(
                currentPage = pagerState.currentPage,
                totalPages = pages.size,
                themeColor = themeColor,
                onSelectPage = { targetIdx ->
                    coroutineScope.launch {
                        val clamped = targetIdx.coerceIn(0, pages.lastIndex)
                        if (abs(clamped - pagerState.currentPage) > 8) {
                            pagerState.scrollToPage(clamped)
                        } else {
                            pagerState.animateScrollToPage(clamped)
                        }
                    }
                },
                onDismiss = { showGoToPageDialog = false }
            )
        }
    }
}
