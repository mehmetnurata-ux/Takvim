package com.example.ui.components

import com.example.ui.screens.ElementVisibilityManager
import android.content.Context
import android.content.ClipData
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.unit.isSpecified
import androidx.compose.material3.MaterialTheme
import kotlinx.coroutines.delay
import com.example.ui.screens.ReadingFilterManager

private fun isWordSeparator(c: Char): Boolean {
    return c.isWhitespace() || c == '\n' || c == '\r' || c == '\t' ||
           c == '.' || c == ',' || c == ';' || c == '!' || c == '?' || c == ':' ||
           c == '"' || c == '\'' || c == '«' || c == '»' || c == '(' || c == ')' ||
           c == '[' || c == ']' || c == '{' || c == '}' || c == '،' || c == '؛' || c == '؟' ||
           c == '/' || c == '\\' || c == '-' || c == '—' || c == '–'
}

private fun getSmartWordBoundary(text: String, targetOffset: Int, lr: TextLayoutResult?): TextRange {
    if (text.isEmpty()) return TextRange.Zero
    val clampedOffset = targetOffset.coerceIn(0, text.length)
    
    // Check if clicked directly on a separator
    var start = if (clampedOffset >= text.length && clampedOffset > 0) clampedOffset - 1 else clampedOffset
    if (start in text.indices && isWordSeparator(text[start])) {
        if (start > 0 && !isWordSeparator(text[start - 1])) start--
        else if (start + 1 < text.length && !isWordSeparator(text[start + 1])) start++
    }
    
    if (start in text.indices && !isWordSeparator(text[start])) {
        var s = start
        while (s > 0 && !isWordSeparator(text[s - 1])) {
            s--
        }
        var e = start
        while (e < text.length && !isWordSeparator(text[e])) {
            e++
        }
        if (e > s) {
            return TextRange(s, e)
        }
    }
    
    val standardRange = lr?.getWordBoundary(clampedOffset)
    if (standardRange != null && standardRange.length > 0) {
        return standardRange
    }
    return TextRange(clampedOffset)
}

object UnifiedTextFieldStyle {
    val fontSizeNormal = 15.sp
    val fontSizeArabic = 14.sp
    val fontSizeSearch = 14.sp
    val lineHeightNormal = 20.sp
    val lineHeightArabic = 19.sp
    val lineHeightSearch = 15.sp
    val handleSize = 20.dp

    fun getUnifiedStyle(isArabic: Boolean, isSearchBox: Boolean, originalStyle: TextStyle): TextStyle {
        val targetSize = if (isArabic) {
            fontSizeArabic
        } else if (isSearchBox) {
            fontSizeSearch
        } else {
            fontSizeNormal
        }
        val targetLineHeight = if (isArabic) {
            lineHeightArabic
        } else if (isSearchBox) {
            lineHeightSearch
        } else {
            lineHeightNormal
        }
        return originalStyle.copy(
            fontSize = targetSize,
            fontFamily = originalStyle.fontFamily,
            lineHeight = targetLineHeight,
            lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
            ),
            platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                includeFontPadding = false
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ZeroPaddingOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = false,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    minLines: Int = 1,
    textStyle: TextStyle = TextStyle(
        fontSize = 15.sp,
        color = Color(0xFF1E293B)
    ),
    focusedBorderColor: Color = Color(0xFF0F172A),
    unfocusedBorderColor: Color = Color(0xFFCBD5E1),
    containerColor: Color = Color.Transparent,
    shape: Shape = RoundedCornerShape(12.dp),
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = if (singleLine) 6.dp else 10.dp),
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    testTag: String? = null,
    alignWithTextAlign: Boolean = true,
    handleVerticalOffset: Dp = 0.dp,
    forceTopLeftOnSelectAll: Boolean = true,
    cursorColor: Color? = null,
    focusRequester: FocusRequester? = null,
    forceAboveToolbar: Boolean = false,
    forceBelowToolbar: Boolean = false,
    isSearchBox: Boolean = false,
    usePopupForHandles: Boolean = false,
    isArabicField: Boolean = false,
    respectCustomTextStyle: Boolean = false
) {
    com.example.util.MagnifierDisabler.disableMagnifier()
    val isFocused by interactionSource.collectIsFocusedAsState()

    val isFilterActive = ReadingFilterManager.isFilterActiveState.value
    
    val effectiveUnfocusedBorderColor = if (unfocusedBorderColor == Color.Transparent) {
        Color.Transparent
    } else if (isFilterActive) {
        Color.Black.copy(alpha = 0.18f)
    } else {
        if (unfocusedBorderColor == Color(0xFFCBD5E1) || unfocusedBorderColor == Color(0xFFE2E8F0)) {
            Color.Black.copy(alpha = 0.15f)
        } else {
            unfocusedBorderColor
        }
    }

    val currentBorderColor = if (isFocused) focusedBorderColor else effectiveUnfocusedBorderColor
    val currentBorderThickness = if (isFocused) 1.dp else 0.6.dp
    val actualContainerColor = if (containerColor == Color.Transparent || isFilterActive) Color.Transparent else containerColor

    val n2 = textStyle.textAlign ?: TextAlign.Start
    val isMultiLineField = minLines > 1 || !singleLine
    val verticalAlignToTop = minLines > 1
    val targetAlignment = if (n2 == TextAlign.Center) {
        if (verticalAlignToTop) Alignment.TopCenter else Alignment.Center
    } else if (n2 == TextAlign.Right || n2 == TextAlign.End) {
        if (verticalAlignToTop) Alignment.TopEnd else Alignment.CenterEnd
    } else {
        if (verticalAlignToTop) Alignment.TopStart else Alignment.CenterStart
    }

    val textContainerAlignment = targetAlignment

    val isEffectivelyArabic = isArabicField

    val mergedTextStyle = if (respectCustomTextStyle) {
        textStyle.copy(
            lineHeightStyle = androidx.compose.ui.text.style.LineHeightStyle(
                alignment = androidx.compose.ui.text.style.LineHeightStyle.Alignment.Center,
                trim = androidx.compose.ui.text.style.LineHeightStyle.Trim.Both
            ),
            platformStyle = androidx.compose.ui.text.PlatformTextStyle(
                includeFontPadding = false
            )
        )
    } else {
        UnifiedTextFieldStyle.getUnifiedStyle(isArabicField, isSearchBox, textStyle)
    }

    var textFieldValueState by remember { mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length))) }
    LaunchedEffect(value) {
        if (value != textFieldValueState.text) {
            textFieldValueState = TextFieldValue(
                text = value,
                selection = TextRange(value.length)
            )
        }
    }

    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    var visibleBoxWidthPx by remember { mutableFloatStateOf(0f) }
    var visibleBoxHeightPx by remember { mutableFloatStateOf(0f) }
    var showToolbarExplicitly by remember { mutableStateOf(false) }
    var actionTriggeredTopLeft by remember { mutableStateOf(false) }

    LaunchedEffect(isFocused) {
        if (!isFocused) {
            textFieldValueState = textFieldValueState.copy(selection = TextRange.Zero)
            showToolbarExplicitly = false
            actionTriggeredTopLeft = false
        }
    }

    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    val density = LocalDensity.current
    val layoutDirection = LocalLayoutDirection.current
    val startPaddingPx = with(density) { contentPadding.calculateStartPadding(layoutDirection).toPx() }
    val topPaddingPx = with(density) { contentPadding.calculateTopPadding().toPx() }
    val haptic = LocalHapticFeedback.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val internalFocusRequester = remember { FocusRequester() }
    val actualFocusRequester = focusRequester ?: internalFocusRequester

    val isScrollable = !singleLine && maxLines < Int.MAX_VALUE && maxLines > 1
    val scrollState = rememberScrollState()

    val primaryColor = MaterialTheme.colorScheme.primary
    val effectiveCursorColor = cursorColor ?: mergedTextStyle.color
    val finalCursorColor = if (effectiveCursorColor.isSpecified && effectiveCursorColor != Color.Transparent) effectiveCursorColor else primaryColor
    val cursorBrushToUse = remember(finalCursorColor) { androidx.compose.ui.graphics.SolidColor(finalCursorColor) }

    val minHeightDp: Dp = if (minLines > 1) (minLines * 22).dp + 20.dp else Dp.Unspecified
    val maxHeightDp: Dp = if (isScrollable) (maxLines * 22).dp + 20.dp else Dp.Unspecified

    val hasSelection = textFieldValueState.selection.length > 0
    val selStart = textFieldValueState.selection.min
    val selEnd = textFieldValueState.selection.max

    val emptyTextToolbar = remember {
        object : TextToolbar {
            override val status: TextToolbarStatus = TextToolbarStatus.Hidden
            override fun showMenu(
                rect: androidx.compose.ui.geometry.Rect,
                onCopyRequested: (() -> Unit)?,
                onPasteRequested: (() -> Unit)?,
                onCutRequested: (() -> Unit)?,
                onSelectAllRequested: (() -> Unit)?
            ) {}
            override fun hide() {}
        }
    }

    val customTextToolbar = remember {
        object : TextToolbar {
            override val status: TextToolbarStatus
                get() = if (showToolbarExplicitly || textFieldValueState.selection.length > 0) TextToolbarStatus.Shown else TextToolbarStatus.Hidden
            override fun showMenu(
                rect: androidx.compose.ui.geometry.Rect,
                onCopyRequested: (() -> Unit)?,
                onPasteRequested: (() -> Unit)?,
                onCutRequested: (() -> Unit)?,
                onSelectAllRequested: (() -> Unit)?
            ) {
                showToolbarExplicitly = true
            }
            override fun hide() {
                // Jetpack Compose odaka girdiğinde veya tıklamada otomatik hide() çağırır.
                // Manuel açılan araç çubuğunun kapanmaması için burada showToolbarExplicitly sıfırlanmaz.
            }
        }
    }

    val invisibleSelectionColors = TextSelectionColors(
        handleColor = Color.Transparent,
        backgroundColor = Color(0xFFA0A0A0).copy(alpha = 0.45f)
    )

    var startDragAccumulator by remember { mutableStateOf<Offset?>(null) }
    var endDragAccumulator by remember { mutableStateOf<Offset?>(null) }
    var fixedPivotIndex by remember { mutableStateOf<Int?>(null) }
    var isDraggingHandle by remember { mutableStateOf(false) }
    var lastSearchTextCenterX by remember { mutableStateOf<Float?>(null) }

    LaunchedEffect(textLayoutResult, isSearchBox) {
        if (isSearchBox) {
            textLayoutResult?.let { lr ->
                if (lr.lineCount > 0) {
                    val textLeft = lr.getLineLeft(0)
                    val textRight = lr.getLineRight(0)
                    if (textRight > textLeft) {
                        lastSearchTextCenterX = (textLeft + textRight) / 2f
                    }
                }
            }
        }
    }

    val deltaX = remember(targetAlignment, visibleBoxWidthPx, textLayoutResult) {
        val lr = textLayoutResult
        val textW = lr?.size?.width?.toFloat() ?: 0f
        if (visibleBoxWidthPx > textW) {
            when (targetAlignment) {
                Alignment.Center, Alignment.TopCenter -> (visibleBoxWidthPx - textW) / 2f
                Alignment.CenterEnd, Alignment.TopEnd -> (visibleBoxWidthPx - textW)
                else -> 0f
            }
        } else {
            0f
        }
    }
    val deltaY = remember(verticalAlignToTop, visibleBoxHeightPx, textLayoutResult) {
        if (verticalAlignToTop) {
            0f
        } else {
            val lr = textLayoutResult
            val textH = lr?.size?.height?.toFloat() ?: 0f
            if (visibleBoxHeightPx > textH) {
                (visibleBoxHeightPx - textH) / 2f
            } else {
                0f
            }
        }
    }

    val (startHandleOffset, endHandleOffset, toolbarPos) = remember(
        hasSelection, selStart, selEnd, textLayoutResult, showToolbarExplicitly, actionTriggeredTopLeft, isSearchBox, textFieldValueState.selection.start, lastSearchTextCenterX, deltaX, deltaY
    ) {
        val lr = textLayoutResult
        val textLen = lr?.layoutInput?.text?.length ?: 0
        if (hasSelection && lr != null && textLen > 0) {
            val isAllSelected = (selStart == 0 && (selEnd >= textLen || selEnd >= textFieldValueState.text.length || selEnd >= textFieldValueState.text.trimEnd().length)) || actionTriggeredTopLeft

            val safeStart = selStart.coerceIn(0, (textLen - 1).coerceAtLeast(0))
            val safeEndLast = (selEnd - 1).coerceIn(0, (textLen - 1).coerceAtLeast(0))

            val isStartRtl = try {
                lr.getParagraphDirection(safeStart) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl ||
                lr.getBidiRunDirection(safeStart) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
            } catch (_: Exception) {
                val ch = textFieldValueState.text.getOrNull(safeStart) ?: ' '
                ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
            }

            val isEndRtl = try {
                lr.getParagraphDirection(safeEndLast) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl ||
                lr.getBidiRunDirection(safeEndLast) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
            } catch (_: Exception) {
                val ch = textFieldValueState.text.getOrNull(safeEndLast) ?: ' '
                ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
            }

            val startBox = lr.getBoundingBox(safeStart)
            val endBox = lr.getBoundingBox(safeEndLast)

            // In RTL, the first character of the selection starts at its RIGHT edge.
            // In LTR, the first character starts at its LEFT edge.
            val startX = if (isStartRtl) startBox.right else startBox.left
            val startY = startBox.bottom

            // In RTL, the last character of the selection ends at its LEFT edge.
            // In LTR, the last character ends at its RIGHT edge.
            val endX = if (isEndRtl) endBox.left else endBox.right
            val endY = endBox.bottom

            val startOff = Offset(startX + deltaX, startY + deltaY)
            val endOff = Offset(endX + deltaX, endY + deltaY)
            val minX = minOf(startOff.x, endOff.x)
            val maxX = maxOf(startOff.x, endOff.x)
            val minY = minOf(startBox.top + deltaY, endBox.top + deltaY)

            val tbPos = if (isSearchBox) {
                val textLeft = (if (lr.lineCount > 0) lr.getLineLeft(0) else 0f) + deltaX
                val textRight = (if (lr.lineCount > 0) lr.getLineRight(0) else lr.size.width.toFloat()) + deltaX
                val textCenterX = if (textRight > textLeft) (textLeft + textRight) / 2f else (minX + maxX) / 2f
                Offset(textCenterX, minY)
            } else if ((isAllSelected || actionTriggeredTopLeft) && forceTopLeftOnSelectAll) {
                Offset(0f, 0f)
            } else {
                Offset((minX + maxX) / 2f, minY)
            }

            Triple(startOff, endOff, tbPos)
        } else if (showToolbarExplicitly) {
            if (isSearchBox) {
                val lr = textLayoutResult
                val textLeft = (if (lr != null && lr.lineCount > 0) lr.getLineLeft(0) else 0f) + deltaX
                val textRight = (if (lr != null && lr.lineCount > 0) lr.getLineRight(0) else 0f) + deltaX
                val textCenterX = if (textRight > textLeft) {
                    (textLeft + textRight) / 2f
                } else {
                    lastSearchTextCenterX ?: with(density) { 14.dp.toPx() }
                }
                val minY = if (lr != null && textLen > 0) (lr.getBoundingBox(0).top + deltaY) else 0f
                Triple(Offset.Unspecified, Offset.Unspecified, Offset(textCenterX, minY))
            } else if (actionTriggeredTopLeft && forceTopLeftOnSelectAll) {
                Triple(Offset.Unspecified, Offset.Unspecified, Offset(0f, 0f))
            } else if (lr != null && textLen > 0) {
                val cIndex = textFieldValueState.selection.start.coerceIn(0, textLen)
                val safeCIndex = cIndex.coerceIn(0, (textLen - 1).coerceAtLeast(0))
                val isRtl = try {
                    lr.getParagraphDirection(safeCIndex) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl ||
                    lr.getBidiRunDirection(safeCIndex) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
                } catch (_: Exception) {
                    val ch = textFieldValueState.text.getOrNull(safeCIndex) ?: ' '
                    ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
                }
                val box = lr.getBoundingBox(safeCIndex)
                val cursorX = if (cIndex >= textLen) {
                    if (isRtl) box.left else box.right
                } else {
                    if (isRtl) box.right else box.left
                }
                Triple(Offset.Unspecified, Offset.Unspecified, Offset(cursorX + deltaX, box.top + deltaY))
            } else {
                Triple(Offset.Unspecified, Offset.Unspecified, Offset(0f, 0f))
            }
        } else {
            Triple(Offset.Unspecified, Offset.Unspecified, Offset.Unspecified)
        }
    }

    LaunchedEffect(textFieldValueState.selection, textLayoutResult) {
        val lr = textLayoutResult
        if (isScrollable && lr != null && textFieldValueState.selection.length > 0 && !isDraggingHandle) {
            val sIndex = textFieldValueState.selection.min.coerceIn(0, (lr.layoutInput.text.length - 1).coerceAtLeast(0))
            val eIndex = (textFieldValueState.selection.max - 1).coerceIn(0, (lr.layoutInput.text.length - 1).coerceAtLeast(0))
            val sRect = lr.getBoundingBox(sIndex)
            val eRect = lr.getBoundingBox(eIndex)
            val topTarget = minOf(sRect.top, eRect.top)
            val bottomTarget = maxOf(sRect.bottom, eRect.bottom)
            val currentScroll = scrollState.value
            val visibleH = if (visibleBoxHeightPx > 0f) visibleBoxHeightPx else with(density) { maxHeightDp.toPx() }

            if (bottomTarget > currentScroll + visibleH) {
                scrollState.animateScrollTo((bottomTarget - visibleH + 40f).toInt().coerceAtLeast(0))
            } else if (topTarget < currentScroll) {
                scrollState.animateScrollTo(topTarget.toInt().coerceAtLeast(0))
            }
        }
    }

    var fieldScreenX by remember { mutableFloatStateOf(0f) }
    var fieldScreenY by remember { mutableFloatStateOf(0f) }
    var textFieldBoundsOnScreen by remember { mutableStateOf<Rect?>(null) }
    var toolbarBoundsOnScreen by remember { mutableStateOf<Rect?>(null) }
    var lastDismissTime by remember { mutableLongStateOf(0L) }
    val view = LocalView.current

    Box(
        modifier = (if (testTag != null) modifier.testTag(testTag) else modifier)
            .fillMaxWidth()
            .zIndex(if (isFocused || hasSelection) 100f else 0f)
            .onGloballyPositioned { layoutCoordinates ->
                val newX = layoutCoordinates.positionInWindow().x
                val newY = layoutCoordinates.positionInWindow().y
                if (kotlin.math.abs(fieldScreenX - newX) > 1f) {
                    fieldScreenX = newX
                }
                if (kotlin.math.abs(fieldScreenY - newY) > 1f) {
                    fieldScreenY = newY
                }
                textFieldBoundsOnScreen = layoutCoordinates.boundsInWindow()
            },
        contentAlignment = Alignment.TopStart
    ) {
        // 1. Zemin ve Kenarlık Çizgisi (En altta render edilir)
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(actualContainerColor, shape)
                .border(currentBorderThickness, currentBorderColor, shape)
        )

        // 2. Metin alanı ve içerikler
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(if (verticalAlignToTop) Alignment.TopStart else Alignment.CenterStart)
                .padding(contentPadding),
            verticalAlignment = if (verticalAlignToTop) Alignment.Top else Alignment.CenterVertically
        ) {
            CompositionLocalProvider(
                LocalTextToolbar provides (if (isSearchBox) emptyTextToolbar else customTextToolbar),
                LocalTextSelectionColors provides invisibleSelectionColors
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .then(
                            if (isScrollable) {
                                Modifier
                                    .heightIn(min = minHeightDp, max = maxHeightDp)
                                    .verticalScroll(scrollState)
                                    .clipToBounds()
                            } else if (minLines > 1) {
                                Modifier.defaultMinSize(minHeight = minHeightDp)
                            } else {
                                Modifier
                            }
                        )
                        .onSizeChanged { size ->
                            visibleBoxWidthPx = size.width.toFloat()
                            visibleBoxHeightPx = size.height.toFloat()
                        }
                ) {
                    androidx.compose.foundation.text.BasicTextField(
                        value = textFieldValueState,
                        onValueChange = { 
                            if (it.text != textFieldValueState.text) {
                                showToolbarExplicitly = false
                                actionTriggeredTopLeft = false
                            }
                            textFieldValueState = it
                            if (it.text != value) {
                                onValueChange(it.text)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(actualFocusRequester),
                        onTextLayout = { textLayoutResult = it },
                        textStyle = mergedTextStyle,
                        singleLine = singleLine,
                        maxLines = if (isScrollable) Int.MAX_VALUE else maxLines,
                        minLines = minLines,
                        keyboardOptions = keyboardOptions,
                        keyboardActions = keyboardActions,
                        interactionSource = interactionSource,
                        cursorBrush = cursorBrushToUse,
                        decorationBox = { innerTextField ->
                            val effectiveAlignment = if (alignWithTextAlign) targetAlignment else (if (verticalAlignToTop) Alignment.TopStart else Alignment.CenterStart)
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = effectiveAlignment
                            ) {
                                if (textFieldValueState.text.isEmpty() && placeholder != null) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth(),
                                        contentAlignment = targetAlignment
                                    ) {
                                        placeholder()
                                    }
                                }
                                innerTextField()
                            }
                        }
                    )

                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .zIndex(100f)
                            .pointerInput(textFieldValueState.text, textLayoutResult, showToolbarExplicitly, hasSelection, deltaX, deltaY) {
                                detectTapGestures(
                                    onTap = { offset ->
                                        if (android.os.SystemClock.uptimeMillis() - lastDismissTime < 300L) {
                                            return@detectTapGestures
                                        }
                                        try { actualFocusRequester.requestFocus() } catch (_: Exception) {}
                                        keyboardController?.show()
                                        val text = textFieldValueState.text

                                        if (isSearchBox) {
                                            if (hasSelection) {
                                                // Metin seçiliyken dokunulursa seçimi kaldır
                                                val endPos = textFieldValueState.selection.end.coerceIn(0, text.length)
                                                val newTfv = textFieldValueState.copy(selection = TextRange(endPos, endPos))
                                                textFieldValueState = newTfv
                                                onValueChange(newTfv.text)
                                            } else {
                                                val targetOffset = textLayoutResult?.let { layoutRes ->
                                                    val adjX = (offset.x - deltaX).coerceIn(0f, layoutRes.size.width.toFloat())
                                                    val adjY = (offset.y - deltaY).coerceIn(0f, layoutRes.size.height.toFloat())
                                                    val lineIdx = if (layoutRes.lineCount > 0) layoutRes.getLineForVerticalPosition(adjY) else 0
                                                    val lineCenterY = (layoutRes.getLineTop(lineIdx) + layoutRes.getLineBottom(lineIdx)) / 2f
                                                    layoutRes.getOffsetForPosition(Offset(adjX, lineCenterY))
                                                } ?: text.length
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange(targetOffset))
                                            }
                                            showToolbarExplicitly = false
                                            actionTriggeredTopLeft = false
                                            return@detectTapGestures
                                        }

                                        // Eğer araç kutusu zaten açıksa (ana araç kutusu veya tümünü seç/yapıştır kutusu)
                                        // ve kullanıcı metin satırları dışında boş bir alana dokunursa kutuları kapat
                                        val isToolbarActive = showToolbarExplicitly || hasSelection
                                        val lr = textLayoutResult

                                        if (isToolbarActive && lr != null && text.isNotEmpty()) {
                                            val localX = offset.x - deltaX
                                            val localY = offset.y - deltaY
                                            val lineCount = lr.lineCount
                                            val totalTextHeight = if (lineCount > 0) lr.getLineBottom(lineCount - 1) else 0f
                                            val isBelowAllLines = localY > totalTextHeight + 4f
                                            val isAboveAllLines = localY < 0f

                                            val isOutsideCurrentLine = if (!isBelowAllLines && !isAboveAllLines && lineCount > 0) {
                                                val lineIdx = lr.getLineForVerticalPosition(localY)
                                                val lineLeft = lr.getLineLeft(lineIdx)
                                                val lineRight = lr.getLineRight(lineIdx)
                                                // Satırın metin sınırları dışında mı (boşlukta mı)?
                                                localX < (lineLeft - 6f) || localX > (lineRight + 6f)
                                            } else false

                                            if (isBelowAllLines || isAboveAllLines || isOutsideCurrentLine) {
                                                // Satır dışında boş bir yere tıklandı: Kutuları kapat ve seçimi kaldır
                                                lastDismissTime = android.os.SystemClock.uptimeMillis()
                                                showToolbarExplicitly = false
                                                actionTriggeredTopLeft = false
                                                if (hasSelection) {
                                                    val endPos = textFieldValueState.selection.end.coerceIn(0, text.length)
                                                    val newTfv = textFieldValueState.copy(selection = TextRange(endPos, endPos))
                                                    textFieldValueState = newTfv
                                                    onValueChange(newTfv.text)
                                                }
                                                return@detectTapGestures
                                            } else if (hasSelection) {
                                                // Metin seçiliyken metin karakterine dokunulursa seçimi kaldır ve imleci koy
                                                lastDismissTime = android.os.SystemClock.uptimeMillis()
                                                val adjX = (offset.x - deltaX).coerceIn(0f, lr.size.width.toFloat())
                                                val adjY = (offset.y - deltaY).coerceIn(0f, lr.size.height.toFloat())
                                                val lineIdx = if (lr.lineCount > 0) lr.getLineForVerticalPosition(adjY) else 0
                                                val lineCenterY = (lr.getLineTop(lineIdx) + lr.getLineBottom(lineIdx)) / 2f
                                                val targetOffset = lr.getOffsetForPosition(Offset(adjX, lineCenterY))
                                                val newTfv = textFieldValueState.copy(selection = TextRange(targetOffset))
                                                textFieldValueState = newTfv
                                                onValueChange(newTfv.text)
                                                showToolbarExplicitly = false
                                                actionTriggeredTopLeft = false
                                                return@detectTapGestures
                                            }
                                        }

                                        if (text.isEmpty()) {
                                            if (showToolbarExplicitly) {
                                                // Boş kutuda zaten araç kutusu açıkken tekrar boş yere dokunulduğunda kapat
                                                lastDismissTime = android.os.SystemClock.uptimeMillis()
                                                showToolbarExplicitly = false
                                                actionTriggeredTopLeft = false
                                            } else {
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange.Zero)
                                                showToolbarExplicitly = true
                                                actionTriggeredTopLeft = true
                                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                            }
                                        } else {
                                            lr?.let { layoutRes ->
                                                val adjX = (offset.x - deltaX).coerceIn(0f, layoutRes.size.width.toFloat())
                                                val adjY = (offset.y - deltaY).coerceIn(0f, layoutRes.size.height.toFloat())
                                                val lineIdx = if (layoutRes.lineCount > 0) layoutRes.getLineForVerticalPosition(adjY) else 0
                                                val lineCenterY = (layoutRes.getLineTop(lineIdx) + layoutRes.getLineBottom(lineIdx)) / 2f
                                                val targetOffset = layoutRes.getOffsetForPosition(Offset(adjX, lineCenterY))
                                                
                                                // Anında Yapıştır (0ms gecikme): Dokunulduğu anda imleç konur ve araç kutusu açılır
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange(targetOffset))
                                                showToolbarExplicitly = true
                                                actionTriggeredTopLeft = false
                                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                            } ?: run {
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange(text.length))
                                                showToolbarExplicitly = true
                                                actionTriggeredTopLeft = true
                                                try { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove) } catch (_: Exception) {}
                                            }
                                        }
                                    },
                                    onLongPress = { offset ->
                                        try { actualFocusRequester.requestFocus() } catch (_: Exception) {}
                                        keyboardController?.show()
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        val text = textFieldValueState.text

                                        if (isSearchBox) {
                                            if (text.isEmpty()) {
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange.Zero)
                                                showToolbarExplicitly = false
                                                actionTriggeredTopLeft = false
                                                return@detectTapGestures
                                            } else {
                                                textLayoutResult?.let { lr ->
                                                    val adjX = (offset.x - deltaX).coerceIn(0f, lr.size.width.toFloat())
                                                    val adjY = (offset.y - deltaY).coerceIn(0f, lr.size.height.toFloat())
                                                    val lineIdx = if (lr.lineCount > 0) lr.getLineForVerticalPosition(adjY) else 0
                                                    val lineCenterY = (lr.getLineTop(lineIdx) + lr.getLineBottom(lineIdx)) / 2f
                                                    val targetOffset = lr.getOffsetForPosition(Offset(adjX, lineCenterY))
                                                    val wordRange = getSmartWordBoundary(text, targetOffset, lr)
                                                    if (wordRange.length > 0) {
                                                        textFieldValueState = textFieldValueState.copy(selection = wordRange)
                                                    } else {
                                                        textFieldValueState = textFieldValueState.copy(selection = TextRange(0, text.length))
                                                    }
                                                } ?: run {
                                                    textFieldValueState = textFieldValueState.copy(selection = TextRange(0, text.length))
                                                }
                                                showToolbarExplicitly = true
                                                actionTriggeredTopLeft = false
                                                return@detectTapGestures
                                            }
                                        }

                                        if (text.isEmpty()) {
                                            textFieldValueState = textFieldValueState.copy(selection = TextRange.Zero)
                                            actionTriggeredTopLeft = true
                                        } else {
                                            if (!text.contains(" ") || text.startsWith("#")) {
                                                textFieldValueState = textFieldValueState.copy(selection = TextRange(0, text.length))
                                                actionTriggeredTopLeft = true
                                            } else {
                                                textLayoutResult?.let { lr ->
                                                    val adjX = (offset.x - deltaX).coerceIn(0f, lr.size.width.toFloat())
                                                    val adjY = (offset.y - deltaY).coerceIn(0f, lr.size.height.toFloat())
                                                    val lineIdx = if (lr.lineCount > 0) lr.getLineForVerticalPosition(adjY) else 0
                                                    val lineCenterY = (lr.getLineTop(lineIdx) + lr.getLineBottom(lineIdx)) / 2f
                                                    val targetOffset = lr.getOffsetForPosition(Offset(adjX, lineCenterY))
                                                    val wordRange = getSmartWordBoundary(text, targetOffset, lr)
                                                    if (wordRange.length > 0) {
                                                        textFieldValueState = textFieldValueState.copy(selection = wordRange)
                                                    } else {
                                                        textFieldValueState = textFieldValueState.copy(selection = TextRange(targetOffset))
                                                    }
                                                }
                                                actionTriggeredTopLeft = false
                                            }
                                        }
                                        showToolbarExplicitly = true
                                    }
                                )
                            }
                    )

                    if (hasSelection && startHandleOffset != Offset.Unspecified && endHandleOffset != Offset.Unspecified) {
                        val handleOffsetPx = with(density) { handleVerticalOffset.toPx() }
                        val displayStartOffset = Offset(startHandleOffset.x, startHandleOffset.y + handleOffsetPx)
                        val displayEndOffset = Offset(endHandleOffset.x, endHandleOffset.y + handleOffsetPx)
                        val isSameLine = kotlin.math.abs(startHandleOffset.y - endHandleOffset.y) < with(density) { 10.dp.toPx() }
                        val isStartRtl = try {
                            val sampleIdx = selStart.coerceIn(0, (textFieldValueState.text.length - 1).coerceAtLeast(0))
                            textLayoutResult?.getParagraphDirection(sampleIdx) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl ||
                            textLayoutResult?.getBidiRunDirection(sampleIdx) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
                        } catch (_: Exception) {
                            val sampleIdx = selStart.coerceIn(0, (textFieldValueState.text.length - 1).coerceAtLeast(0))
                            val ch = textFieldValueState.text.getOrNull(sampleIdx) ?: ' '
                            ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
                        }
                        val isStartOnLeft = if (isSameLine) {
                            startHandleOffset.x <= endHandleOffset.x
                        } else {
                            !isStartRtl
                        }

                        GoldenSelectionHandle(
                            position = displayStartOffset,
                            isStartHandle = isStartOnLeft,
                            usePopup = isSearchBox || usePopupForHandles,
                            handleSizeDp = UnifiedTextFieldStyle.handleSize,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .zIndex(200f),
                            onDragStart = {
                                startDragAccumulator = displayStartOffset
                                fixedPivotIndex = selEnd
                                isDraggingHandle = true
                                actionTriggeredTopLeft = false
                            },
                            onDragEnd = {
                                startDragAccumulator = null
                                fixedPivotIndex = null
                                isDraggingHandle = false
                            },
                            onDrag = { dragAmount ->
                                val lr = textLayoutResult ?: return@GoldenSelectionHandle
                                val currentAcc = (startDragAccumulator ?: displayStartOffset) + dragAmount
                                startDragAccumulator = currentAcc

                                if (isScrollable) {
                                    val visibleY = currentAcc.y - scrollState.value.toFloat()
                                    val edgeZone = with(density) { 24.dp.toPx() }
                                    if (visibleY < edgeZone && scrollState.value > 0) {
                                        val scrollAmount = (edgeZone - visibleY).coerceAtMost(30f)
                                        scrollState.dispatchRawDelta(-scrollAmount)
                                    } else if (visibleY > visibleBoxHeightPx - edgeZone && scrollState.value < scrollState.maxValue) {
                                        val scrollAmount = (visibleY - (visibleBoxHeightPx - edgeZone)).coerceAtMost(30f)
                                        scrollState.dispatchRawDelta(scrollAmount)
                                    }
                                }

                                val adjustedX = (currentAcc.x - deltaX).coerceIn(0f, (lr.size.width - 1f).coerceAtLeast(0f))
                                val adjustedY = currentAcc.y - handleOffsetPx - deltaY
                                val clampedY = (adjustedY - with(density) { 8.dp.toPx() }).coerceIn(0f, (lr.size.height - 1f).coerceAtLeast(0f))
                                val lineIndex = lr.getLineForVerticalPosition(clampedY)
                                val lineTop = lr.getLineTop(lineIndex)
                                val lineBottom = lr.getLineBottom(lineIndex)
                                val centerY = (lineTop + lineBottom) / 2f
                                val targetIndex = lr.getOffsetForPosition(Offset(adjustedX, centerY)).coerceIn(0, textFieldValueState.text.length)
                                val pivot = fixedPivotIndex ?: selEnd
                                if (targetIndex <= pivot) {
                                    textFieldValueState = textFieldValueState.copy(selection = TextRange(targetIndex, pivot))
                                } else {
                                    textFieldValueState = textFieldValueState.copy(selection = TextRange(pivot, targetIndex))
                                }
                            }
                        )

                        GoldenSelectionHandle(
                            position = displayEndOffset,
                            isStartHandle = !isStartOnLeft,
                            usePopup = isSearchBox || usePopupForHandles,
                            handleSizeDp = UnifiedTextFieldStyle.handleSize,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .zIndex(200f),
                            onDragStart = {
                                endDragAccumulator = displayEndOffset
                                fixedPivotIndex = selStart
                                isDraggingHandle = true
                                actionTriggeredTopLeft = false
                            },
                            onDragEnd = {
                                endDragAccumulator = null
                                fixedPivotIndex = null
                                isDraggingHandle = false
                            },
                            onDrag = { dragAmount ->
                                val lr = textLayoutResult ?: return@GoldenSelectionHandle
                                val currentAcc = (endDragAccumulator ?: displayEndOffset) + dragAmount
                                endDragAccumulator = currentAcc

                                if (isScrollable) {
                                    val visibleY = currentAcc.y - scrollState.value.toFloat()
                                    val edgeZone = with(density) { 24.dp.toPx() }
                                    if (visibleY < edgeZone && scrollState.value > 0) {
                                        val scrollAmount = (edgeZone - visibleY).coerceAtMost(30f)
                                        scrollState.dispatchRawDelta(-scrollAmount)
                                    } else if (visibleY > visibleBoxHeightPx - edgeZone && scrollState.value < scrollState.maxValue) {
                                        val scrollAmount = (visibleY - (visibleBoxHeightPx - edgeZone)).coerceAtMost(30f)
                                        scrollState.dispatchRawDelta(scrollAmount)
                                    }
                                }

                                val adjustedX = (currentAcc.x - deltaX).coerceIn(0f, (lr.size.width - 1f).coerceAtLeast(0f))
                                val adjustedY = currentAcc.y - handleOffsetPx - deltaY
                                val clampedY = (adjustedY - with(density) { 8.dp.toPx() }).coerceIn(0f, (lr.size.height - 1f).coerceAtLeast(0f))
                                val lineIndex = lr.getLineForVerticalPosition(clampedY)
                                val lineTop = lr.getLineTop(lineIndex)
                                val lineBottom = lr.getLineBottom(lineIndex)
                                val centerY = (lineTop + lineBottom) / 2f
                                val targetIndex = lr.getOffsetForPosition(Offset(adjustedX, centerY)).coerceIn(0, textFieldValueState.text.length)
                                val pivot = fixedPivotIndex ?: selStart
                                if (targetIndex >= pivot) {
                                    textFieldValueState = textFieldValueState.copy(selection = TextRange(pivot, targetIndex))
                                } else {
                                    textFieldValueState = textFieldValueState.copy(selection = TextRange(targetIndex, pivot))
                                }
                            }
                        )
                    }
                }
            }
            
            if (trailingIcon != null) {
                Box(
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .defaultMinSize(minWidth = 24.dp, minHeight = 24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    trailingIcon()
                }
            }
        }

        // 3. Araç Kutusu (Seçim konumuna ve kutunun görünür sınırlarına göre hizalanır)
        val rawVisibleY = if (isScrollable) (toolbarPos.y - scrollState.value.toFloat()) else toolbarPos.y

        val toolbarSelectionActive = ((hasSelection) || (!isSearchBox && showToolbarExplicitly)) &&
            !isDraggingHandle &&
            toolbarPos != Offset.Unspecified
        val shouldShowToolbar = toolbarSelectionActive &&
            (!ElementVisibilityManager.hideToolbarOnScroll ||
                !(scrollState.isScrollInProgress || com.example.MainActivity.isGlobalScrolling))

        val currentHasSelection by rememberUpdatedState(hasSelection)
        val currentStartHandleOffset by rememberUpdatedState(startHandleOffset)
        val currentEndHandleOffset by rememberUpdatedState(endHandleOffset)
        val currentOnValueChange by rememberUpdatedState(onValueChange)
        val currentIsDraggingHandle by rememberUpdatedState(isDraggingHandle)

        DisposableEffect(shouldShowToolbar) {
            if (!shouldShowToolbar) {
                toolbarBoundsOnScreen = null
                return@DisposableEffect onDispose {}
            }

            val window = (view.parent as? androidx.compose.ui.window.DialogWindowProvider)?.window
                ?: run {
                    var act: android.app.Activity? = null
                    var ctx = view.context
                    while (ctx is android.content.ContextWrapper) {
                        if (ctx is android.app.Activity) {
                            act = ctx
                            break
                        }
                        ctx = ctx.baseContext
                    }
                    act?.window
                } ?: return@DisposableEffect onDispose {}

            val originalCallback = window.callback ?: return@DisposableEffect onDispose {}

            val customCallback = object : android.view.Window.Callback by originalCallback {
                private var downX = 0f
                private var downY = 0f
                private var isOutsideDown = false
                private var hasMoved = false
                private val touchSlopPx = with(density) { 15.dp.toPx() }

                override fun dispatchTouchEvent(ev: android.view.MotionEvent?): Boolean {
                    when (ev?.actionMasked) {
                        android.view.MotionEvent.ACTION_DOWN -> {
                            val touchX = ev.rawX
                            val touchY = ev.rawY
                            downX = touchX
                            downY = touchY
                            hasMoved = false

                            val onToolbar = toolbarBoundsOnScreen?.contains(Offset(touchX, touchY)) == true
                            val tfBounds = textFieldBoundsOnScreen
                            val currentScrollOffset = if (isScrollable) scrollState.value.toFloat() else 0f
                            val currentHandleOffsetY = with(density) { handleVerticalOffset.toPx() }

                            val isNearStartHandle = if (currentHasSelection && tfBounds != null && currentStartHandleOffset != Offset.Unspecified) {
                                val hx = tfBounds.left + startPaddingPx + currentStartHandleOffset.x
                                val hy = tfBounds.top + topPaddingPx + currentStartHandleOffset.y + currentHandleOffsetY - currentScrollOffset
                                kotlin.math.hypot(touchX - hx, touchY - hy) < with(density) { 56.dp.toPx() }
                            } else false

                            val isNearEndHandle = if (currentHasSelection && tfBounds != null && currentEndHandleOffset != Offset.Unspecified) {
                                val hx = tfBounds.left + startPaddingPx + currentEndHandleOffset.x
                                val hy = tfBounds.top + topPaddingPx + currentEndHandleOffset.y + currentHandleOffsetY - currentScrollOffset
                                kotlin.math.hypot(touchX - hx, touchY - hy) < with(density) { 56.dp.toPx() }
                            } else false

                            if (!onToolbar && !isNearStartHandle && !isNearEndHandle && !currentIsDraggingHandle) {
                                val lr = textLayoutResult
                                val text = textFieldValueState.text
                                var isOnTextGlyph = false

                                if (lr != null && tfBounds != null && text.isNotEmpty()) {
                                    val localX = touchX - tfBounds.left - startPaddingPx
                                    val localY = touchY - tfBounds.top - topPaddingPx + currentScrollOffset
                                    if (localY >= 0f && localY <= lr.size.height.toFloat()) {
                                        val line = lr.getLineForVerticalPosition(localY)
                                        val lineLeft = lr.getLineLeft(line)
                                        val lineRight = lr.getLineRight(line)
                                        val lineTop = lr.getLineTop(line)
                                        val lineBottom = lr.getLineBottom(line)
                                        if (localX >= (lineLeft - 6f) && localX <= (lineRight + 6f) &&
                                            localY >= lineTop && localY <= lineBottom) {
                                            isOnTextGlyph = true
                                        }
                                    }
                                }

                                isOutsideDown = !isOnTextGlyph
                            } else {
                                isOutsideDown = false
                            }
                        }
                        android.view.MotionEvent.ACTION_MOVE -> {
                            if (isOutsideDown && !hasMoved) {
                                val dist = kotlin.math.hypot(ev.rawX - downX, ev.rawY - downY)
                                if (dist > touchSlopPx) {
                                    hasMoved = true // Kaydırma (scroll) yapılıyor, kutuları kapatma işlemini iptal et
                                }
                            }
                        }
                        android.view.MotionEvent.ACTION_UP -> {
                            if (isOutsideDown && !hasMoved && !currentIsDraggingHandle) {
                                val dist = kotlin.math.hypot(ev.rawX - downX, ev.rawY - downY)
                                if (dist <= touchSlopPx) {
                                    // Kullanıcı kaydırmadı, boş bir yere net bir dokunma (tap) yaptı
                                    lastDismissTime = android.os.SystemClock.uptimeMillis()
                                    showToolbarExplicitly = false
                                    actionTriggeredTopLeft = false
                                    if (currentHasSelection) {
                                        val cur = textFieldValueState.selection.end.coerceIn(0, textFieldValueState.text.length)
                                        val newTfv = textFieldValueState.copy(selection = TextRange(cur, cur))
                                        textFieldValueState = newTfv
                                        currentOnValueChange(newTfv.text)
                                    }
                                }
                            }
                            isOutsideDown = false
                            hasMoved = false
                        }
                        android.view.MotionEvent.ACTION_CANCEL -> {
                            isOutsideDown = false
                            hasMoved = false
                        }
                    }
                    return originalCallback.dispatchTouchEvent(ev)
                }
            }
            window.callback = customCallback

            onDispose {
                if (window.callback === customCallback) {
                    window.callback = originalCallback
                }
            }
        }

        if (shouldShowToolbar) {
            val lrLen = textLayoutResult?.layoutInput?.text?.length ?: 0
            val isAllSelected = (selStart == 0 && (selEnd >= textFieldValueState.text.length || (lrLen > 0 && selEnd >= lrLen) || selEnd >= textFieldValueState.text.trimEnd().length) && textFieldValueState.text.isNotEmpty())
            val shouldUseTopLeft = !isSearchBox && (isAllSelected || actionTriggeredTopLeft) && forceTopLeftOnSelectAll

            val adjustedToolbarPos = remember(selStart, selEnd, isDraggingHandle, shouldUseTopLeft, startPaddingPx, rawVisibleY, visibleBoxHeightPx, toolbarPos) {
                if (shouldUseTopLeft) {
                    Offset(0f, 0f)
                } else {
                    val visibleH = if (visibleBoxHeightPx > 0f) visibleBoxHeightPx else with(density) { maxHeightDp.toPx() }
                    val visibleY = if (isScrollable) {
                        rawVisibleY.coerceIn(0f, visibleH)
                    } else {
                        toolbarPos.y
                    }
                    Offset(toolbarPos.x + startPaddingPx, visibleY + topPaddingPx)
                }
            }

            EditableTextSelectionToolbar(
                visible = true,
                position = adjustedToolbarPos,
                modifier = Modifier.align(Alignment.TopStart),
                isTopLeftAlign = shouldUseTopLeft,
                fieldScreenX = fieldScreenX,
                fieldScreenY = fieldScreenY,
                fieldScreenXProvider = { fieldScreenX },
                fieldScreenYProvider = { fieldScreenY },
                forceAbove = forceAboveToolbar,
                forceBelow = forceBelowToolbar,
                isScrollInProgress = scrollState.isScrollInProgress || com.example.MainActivity.isGlobalScrolling,
                isSearchBox = isSearchBox,
                hasSelection = hasSelection,
                onCut = {
                    val selectedText = if (hasSelection) {
                        textFieldValueState.text.substring(selStart, selEnd)
                    } else {
                        textFieldValueState.text
                    }
                    if (selectedText.isNotEmpty()) {
                        val enrichedText = com.example.ui.screens.enrichHtmlWithColorTags(selectedText, "#E53935")
                        clipboardManager.setText(AnnotatedString(enrichedText))
                        try {
                            val systemClipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            systemClipboard?.setPrimaryClip(android.content.ClipData.newHtmlText("text", selectedText, enrichedText))
                        } catch (_: Exception) {}
                        val newText = if (hasSelection) {
                            textFieldValueState.text.removeRange(selStart, selEnd)
                        } else {
                            ""
                        }
                        val newCursor = if (hasSelection) selStart else 0
                        textFieldValueState = TextFieldValue(text = newText, selection = TextRange(newCursor, newCursor))
                        onValueChange(newText)
                    }
                    showToolbarExplicitly = false
                    actionTriggeredTopLeft = false
                },
                onCopy = {
                    val selectedText = if (hasSelection) {
                        textFieldValueState.text.substring(selStart, selEnd)
                    } else {
                        textFieldValueState.text
                    }
                    if (selectedText.isNotEmpty()) {
                        val enrichedText = com.example.ui.screens.enrichHtmlWithColorTags(selectedText, "#E53935")
                        clipboardManager.setText(AnnotatedString(enrichedText))
                        try {
                            val systemClipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            systemClipboard?.setPrimaryClip(android.content.ClipData.newHtmlText("text", selectedText, enrichedText))
                        } catch (_: Exception) {}
                    }
                    showToolbarExplicitly = false
                    actionTriggeredTopLeft = false
                    if (hasSelection) {
                        textFieldValueState = textFieldValueState.copy(selection = TextRange(selEnd, selEnd))
                    }
                },
                onSelectAll = {
                    textFieldValueState = textFieldValueState.copy(selection = TextRange(0, textFieldValueState.text.length))
                    actionTriggeredTopLeft = true
                    showToolbarExplicitly = true
                },
                onPaste = {
                    var clipText = clipboardManager.getText()?.text ?: ""
                    if (clipText.isEmpty()) {
                        try {
                            val systemClipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                            val item = systemClipboard?.primaryClip?.getItemAt(0)
                            clipText = item?.coerceToText(context)?.toString() ?: ""
                        } catch (_: Exception) {}
                    }
                    if (clipText.isNotEmpty()) {
                        val newText = if (hasSelection) {
                            textFieldValueState.text.replaceRange(selStart, selEnd, clipText)
                        } else {
                            val cursor = textFieldValueState.selection.start.coerceIn(0, textFieldValueState.text.length)
                            textFieldValueState.text.substring(0, cursor) + clipText + textFieldValueState.text.substring(cursor)
                        }
                        val newCursor = (if (hasSelection) selStart else textFieldValueState.selection.start) + clipText.length
                        textFieldValueState = TextFieldValue(text = newText, selection = TextRange(newCursor, newCursor))
                        onValueChange(newText)
                    }
                    showToolbarExplicitly = false
                    actionTriggeredTopLeft = false
                },
                onDismiss = {
                    showToolbarExplicitly = false
                    actionTriggeredTopLeft = false
                    if (hasSelection) {
                        textFieldValueState = textFieldValueState.copy(selection = TextRange(selEnd, selEnd))
                    }
                },
                onToolbarBoundsChanged = { bounds ->
                    toolbarBoundsOnScreen = bounds
                }
            )
        }
    }
}
