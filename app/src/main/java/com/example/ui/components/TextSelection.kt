package com.example.ui.components
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow

import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.zIndex
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import java.util.UUID
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.material.icons.filled.Close
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.screens.ElementVisibilityManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants

import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.material.icons.filled.SelectAll
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.ui.text.TextRange
import androidx.compose.runtime.mutableFloatStateOf

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Typeface
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.text.style.RelativeSizeSpan
import android.text.style.AbsoluteSizeSpan
import android.text.style.SuperscriptSpan
import android.text.style.SubscriptSpan
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.sp
import android.widget.Toast
import androidx.room.withTransaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import com.example.data.database.AppDatabase
import com.example.data.entity.UserAnnotationEntity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.layout.layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatColorReset
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.core.text.HtmlCompat
import kotlin.math.roundToInt





data class UserAnnotation(
    val id: String,
    val verseId: String,
    val start: Int,
    val end: Int,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val highlightColor: Color? = null,
    val note: String? = null
)

val globalUserAnnotations = mutableStateListOf<UserAnnotation>()

object UserAnnotationStore {
    private var isLoaded = false
    @Volatile
    var hasLoadedOnce = false
        private set
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val dbMutex = Mutex()

    fun load(context: Context) {
        if (isLoaded) return
        scope.launch {
            dbMutex.withLock {
                if (isLoaded) return@withLock
                try {
                val db = AppDatabase.getDatabase(context)
                val entities = db.userAnnotationDao().getAll()
                
                if (entities.isEmpty()) {
                    // Try to migrate from SharedPreferences
                    val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
                        context,
                        com.example.data.preferences.AppPrefStore.USER_ANNOTATIONS
                    )
                    val jsonStr = prefs.getString("annotations_json", null)
                    if (jsonStr != null) {
                        val jsonArray = org.json.JSONArray(jsonStr)
                        val list = mutableListOf<UserAnnotation>()
                        val entityList = mutableListOf<UserAnnotationEntity>()
                        for (i in 0 until jsonArray.length()) {
                            val obj = jsonArray.getJSONObject(i)
                            val colorHex = if (obj.has("colorHex") && !obj.isNull("colorHex")) obj.getString("colorHex") else null
                            val color = colorHex?.let {
                                try {
                                    Color(android.graphics.Color.parseColor(it))
                                } catch (e: Exception) {
                                    null
                                }
                            }
                            val id = obj.getString("id")
                            val verseId = obj.getString("verseId")
                            val start = obj.getInt("start")
                            val end = obj.getInt("end")
                            val isBold = obj.optBoolean("isBold", false)
                            val isItalic = obj.optBoolean("isItalic", false)
                            val isUnderline = obj.optBoolean("isUnderline", false)
                            val note = if (obj.has("note") && !obj.isNull("note")) obj.getString("note") else null
                            
                            list.add(
                                UserAnnotation(
                                    id = id,
                                    verseId = verseId,
                                    start = start,
                                    end = end,
                                    isBold = isBold,
                                    isItalic = isItalic,
                                    isUnderline = isUnderline,
                                    highlightColor = color,
                                    note = note
                                )
                            )
                            entityList.add(
                                UserAnnotationEntity(
                                    id = id,
                                    verseId = verseId,
                                    start = start,
                                    end = end,
                                    isBold = isBold,
                                    isItalic = isItalic,
                                    isUnderline = isUnderline,
                                    colorHex = colorHex,
                                    note = note
                                )
                            )
                        }
                        
                        // Save migrated list to Room database
                        db.userAnnotationDao().insertAll(entityList)
                        
                        // Clear SharedPreferences so we don't migrate again
                        prefs.edit().remove("annotations_json").apply()
                        
                        withContext(Dispatchers.Main) {
                            globalUserAnnotations.clear()
                            globalUserAnnotations.addAll(list)
                        }
                    }
                } else {
                    val list = entities.map { entity ->
                        val color = entity.colorHex?.let {
                            try {
                                Color(android.graphics.Color.parseColor(it))
                            } catch (e: Exception) {
                                null
                            }
                        }
                        UserAnnotation(
                            id = entity.id,
                            verseId = entity.verseId,
                            start = entity.start,
                            end = entity.end,
                            isBold = entity.isBold,
                            isItalic = entity.isItalic,
                            isUnderline = entity.isUnderline,
                            highlightColor = color,
                            note = entity.note
                        )
                    }
                    withContext(Dispatchers.Main) {
                        globalUserAnnotations.clear()
                        globalUserAnnotations.addAll(list)
                        hasLoadedOnce = true
                        bumpReaderProgressRevision()
                    }
                }
                if (!hasLoadedOnce) {
                    withContext(Dispatchers.Main) {
                        hasLoadedOnce = true
                        bumpReaderProgressRevision()
                    }
                }
                isLoaded = true
            } catch (e: Exception) {
                e.printStackTrace()
            }
            }
        }
    }

    fun reload(context: Context) {
        isLoaded = false
        load(context)
    }

    fun save(context: Context) {
        val currentAnnotations = globalUserAnnotations.toList()
        scope.launch {
            dbMutex.withLock {
                try {
                    val db = AppDatabase.getDatabase(context)
                    val entities = currentAnnotations.map { ann ->
                        val colorHex = ann.highlightColor?.let {
                            val argb = it.toArgb()
                            String.format("#%08X", argb)
                        }
                        UserAnnotationEntity(
                            id = ann.id,
                            verseId = ann.verseId,
                            start = ann.start,
                            end = ann.end,
                            isBold = ann.isBold,
                            isItalic = ann.isItalic,
                            isUnderline = ann.isUnderline,
                            colorHex = colorHex,
                            note = ann.note
                        )
                    }
                    db.withTransaction {
                        db.userAnnotationDao().deleteAll()
                        db.userAnnotationDao().insertAll(entities)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }
}
data class TextSelectionState(
    val verseId: String? = null,
    val verseTitle: String = "",
    val fullText: String = "",
    val selectionRange: TextRange? = null,
    val startHandleOffset: Offset = Offset.Unspecified,
    val endHandleOffset: Offset = Offset.Unspecified,
    val toolbarPosition: Offset = Offset.Unspecified,
    val isDraggingHandle: Boolean = false,
    val editingAnnotationId: String? = null,
    val activeColorHex: String? = null,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val textGlobalY: Float = 0f,
    val requestSelectAll: (() -> Unit)? = null
) {
    val isSelected: Boolean
        get() = verseId != null && selectionRange != null && !selectionRange.collapsed

    val selectedText: String
        get() = if (isSelected && selectionRange != null) {
            val start = selectionRange.start.coerceIn(0, fullText.length)
            val end = selectionRange.end.coerceIn(0, fullText.length)
            if (start < end) fullText.substring(start, end) else ""
        } else ""
}

@Composable
fun GoldenSelectionHandle(
    position: Offset,
    isStartHandle: Boolean,
    onDragStart: () -> Unit,
    onDragEnd: () -> Unit,
    onDrag: (dragAmount: Offset) -> Unit,
    modifier: Modifier = Modifier,
    usePopup: Boolean = false,
    handleSizeDp: androidx.compose.ui.unit.Dp = 24.dp
) {
    if (position == Offset.Unspecified) return

    val currentOnDragStart by rememberUpdatedState(onDragStart)
    val currentOnDragEnd by rememberUpdatedState(onDragEnd)
    val currentOnDrag by rememberUpdatedState(onDrag)

    val context = LocalContext.current
    val prefs = remember {
        com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
    }
    val selectedHandleThemeId = prefs.getString("selectedHandleThemeId", "handle_0") ?: "handle_0"
    val primaryThemeColor = androidx.compose.material3.MaterialTheme.colorScheme.primary

    val handleBaseColor = when (selectedHandleThemeId) {
        "handle_0" -> Color(0xFFD4AF37)
        "handle_1" -> com.example.ui.theme.AppThemeColors[0].color
        "handle_2" -> com.example.ui.theme.CoverPalette1Colors[1]
        "handle_3" -> com.example.ui.theme.CoverPalette1Colors[2]
        "handle_4" -> com.example.ui.theme.CoverPalette1Colors[5]
        "handle_5" -> com.example.ui.theme.CoverPalette2Colors[6]
        "handle_6" -> com.example.ui.theme.CoverPalette2Colors[0]
        else -> Color(0xFFD4AF37)
    }

    val density = LocalDensity.current
    val touchAreaDp = 48.dp
    val handleSizePx = with(density) { handleSizeDp.toPx() }
    val touchAreaPx = with(density) { touchAreaDp.toPx() }
    val touchPadding = (touchAreaPx - handleSizePx) / 2f

    if (usePopup) {
        val currentPosition by rememberUpdatedState(position)
        val currentIsStartHandle by rememberUpdatedState(isStartHandle)
        val currentHandleSizePx by rememberUpdatedState(handleSizePx)
        val currentTouchPadding by rememberUpdatedState(touchPadding)

        val popupPositionProvider = remember {
            object : androidx.compose.ui.window.PopupPositionProvider {
                override fun calculatePosition(
                    anchorBounds: androidx.compose.ui.unit.IntRect,
                    windowSize: androidx.compose.ui.unit.IntSize,
                    layoutDirection: androidx.compose.ui.unit.LayoutDirection,
                    popupContentSize: androidx.compose.ui.unit.IntSize
                ): androidx.compose.ui.unit.IntOffset {
                    val pos = currentPosition
                    val isStart = currentIsStartHandle
                    val hSize = currentHandleSizePx
                    val tPadding = currentTouchPadding

                    val targetX = anchorBounds.left + pos.x
                    val targetY = anchorBounds.top + pos.y

                    val x = if (isStart) {
                        (targetX - tPadding - hSize).roundToInt()
                    } else {
                        (targetX - tPadding).roundToInt()
                    }
                    val y = (targetY - tPadding).roundToInt()

                    return androidx.compose.ui.unit.IntOffset(x, y)
                }
            }
        }

        androidx.compose.ui.window.Popup(
            popupPositionProvider = popupPositionProvider,
            properties = androidx.compose.ui.window.PopupProperties(
                focusable = false,
                clippingEnabled = false,
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                excludeFromSystemGesture = true
            )
        ) {
            Box(
                modifier = Modifier
                    .size(touchAreaDp)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { currentOnDragStart() },
                            onDragEnd = { currentOnDragEnd() },
                            onDragCancel = { currentOnDragEnd() },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                currentOnDrag(dragAmount)
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                HandleCanvas(
                    isStartHandle = isStartHandle,
                    handleSizeDp = handleSizeDp,
                    selectedHandleThemeId = selectedHandleThemeId,
                    handleBaseColor = handleBaseColor
                )
            }
        }
    } else {
        val xOffset = if (isStartHandle) {
            (position.x.toFloat() - handleSizePx - touchPadding).roundToInt()
        } else {
            (position.x.toFloat() - touchPadding).roundToInt()
        }
        val yOffset = (position.y - touchPadding).roundToInt()

        Box(
            modifier = modifier
                .layout { measurable, constraints ->
                    val placeable = measurable.measure(constraints)
                    layout(0, 0) {
                        placeable.place(0, 0)
                    }
                }
                .offset { androidx.compose.ui.unit.IntOffset(xOffset, yOffset) }
                .size(touchAreaDp)
                .zIndex(500f)
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { currentOnDragStart() },
                        onDragEnd = { currentOnDragEnd() },
                        onDragCancel = { currentOnDragEnd() },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            currentOnDrag(dragAmount)
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            HandleCanvas(
                isStartHandle = isStartHandle,
                handleSizeDp = handleSizeDp,
                selectedHandleThemeId = selectedHandleThemeId,
                handleBaseColor = handleBaseColor
            )
        }
    }
}

@Composable
private fun HandleCanvas(
    isStartHandle: Boolean,
    handleSizeDp: androidx.compose.ui.unit.Dp,
    selectedHandleThemeId: String,
    handleBaseColor: Color
) {
    Canvas(modifier = Modifier.size(handleSizeDp)) {
        val r = size.width / 2f
        val teardropPath = Path().apply {
            if (isStartHandle) {
                // Left (Start) Handle: Sharp corner at top-right (size.width, 0), rounded 3-quadrant body
                moveTo(size.width, 0f)
                lineTo(size.width, r)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                    startAngleDegrees = 0f,
                    sweepAngleDegrees = 270f,
                    forceMoveTo = false
                )
                close()
            } else {
                // Right (End) Handle: Sharp corner at top-left (0, 0), rounded 3-quadrant body
                moveTo(0f, 0f)
                lineTo(r, 0f)
                arcTo(
                    rect = androidx.compose.ui.geometry.Rect(0f, 0f, size.width, size.height),
                    startAngleDegrees = 270f,
                    sweepAngleDegrees = 270f,
                    forceMoveTo = false
                )
                close()
            }
        }

        // 1. Soft drop shadow
        val shadowPath = Path().apply {
            addPath(teardropPath, Offset(0f, 2.5f))
        }
        drawPath(path = shadowPath, color = Color.Black.copy(alpha = 0.28f))

        // 2. Metallic gradient shading: Bright highlight at the sharp tip, shading to deeper color at the rounded base
        val sharpPoint = if (isStartHandle) Offset(size.width, 0f) else Offset(0f, 0f)
        val roundedCenter = if (isStartHandle) Offset(0f, size.height) else Offset(size.width, size.height)

        val handleBrush = if (selectedHandleThemeId == "handle_0") {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFE89E), // Soft bright warm gold at the sharp tip
                    Color(0xFFFFDF78), // Bright gold highlight
                    Color(0xFFD4AF37), // Classic metallic gold
                    Color(0xFFB8860B)  // Rich antique gold at the rounded base
                ),
                start = sharpPoint,
                end = roundedCenter
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    androidx.compose.ui.graphics.lerp(handleBaseColor, Color.White, 0.50f),
                    androidx.compose.ui.graphics.lerp(handleBaseColor, Color.White, 0.25f),
                    handleBaseColor,
                    androidx.compose.ui.graphics.lerp(handleBaseColor, Color.Black, 0.35f)
                ),
                start = sharpPoint,
                end = roundedCenter
            )
        }
        drawPath(path = teardropPath, brush = handleBrush)

        // 3. Subtle metallic rim stroke
        val rimColor = if (selectedHandleThemeId == "handle_0") {
            Color(0xFFFFF2A8).copy(alpha = 0.65f)
        } else {
            androidx.compose.ui.graphics.lerp(handleBaseColor, Color.White, 0.50f)
        }
        drawPath(
            path = teardropPath,
            color = rimColor,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.dp.toPx())
        )
    }
}

internal val htmlAnnotatedStringCache = android.util.LruCache<String, AnnotatedString>(400)
private val REGEX_SEPARATOR_BLOCK = Regex("[﴿❨][\\s\\u0660-\\u06690-9]+[﴾❩]|\\([\\s\\u0660-\\u0669]+\\)|[❁❀✿۞۝﴿﴾]")
private val REGEX_INLINE_COUNT_NOTE = Regex("\\u2066\\([^)]+\\)\\u2069")
private val REGEX_INLINE_VERSE_REF = Regex("\\([^()\\n]{3,40}\\bS[ûu]resi\\s*:\\s*\\d+[^()\\n]{0,12}\\)")

fun clearHtmlAnnotatedStringCache() {
    htmlAnnotatedStringCache.evictAll()
}

internal fun parseHtmlToAnnotatedString(
    html: String,
    overrideStyle: String? = null,
    overrideSize: String? = null,
    overrideColorId: String? = null
): AnnotatedString {
    val cacheKey = "$html|$overrideStyle|$overrideSize|$overrideColorId"
    val cached = htmlAnnotatedStringCache.get(cacheKey)
    if (cached != null) return cached

    val processed = AutoBoldEngine.process(html)
    val withSeparators = com.example.ui.components.ArabicSeparatorManager.formatSeparators(
        processed,
        overrideStyle = overrideStyle,
        overrideSize = overrideSize,
        overrideColorId = overrideColorId
    )
    val normalizedHtml = normalizeArabicTypography(withSeparators)
    val spanned = HtmlCompat.fromHtml(normalizedHtml, HtmlCompat.FROM_HTML_MODE_COMPACT)
    val plainString = spanned.toString()
    val result = buildAnnotatedString {
        append(plainString)
        val spans = spanned.getSpans(0, spanned.length, Any::class.java)
        for (span in spans) {
            val start = spanned.getSpanStart(span)
            val end = spanned.getSpanEnd(span)
            when (span) {
                is ForegroundColorSpan -> addStyle(SpanStyle(color = Color(span.foregroundColor)), start, end)
                is RelativeSizeSpan -> addStyle(SpanStyle(fontSize = TextUnit(span.sizeChange, TextUnitType.Em)), start, end)
                is AbsoluteSizeSpan -> addStyle(SpanStyle(fontSize = if (span.dip) span.size.sp else span.size.sp), start, end)
                is SuperscriptSpan -> addStyle(SpanStyle(baselineShift = BaselineShift(0.55f), fontSize = 0.40.em), start, end)
                is SubscriptSpan -> {
                    var effectiveEnd = end
                    while (effectiveEnd < plainString.length && plainString[effectiveEnd] in '\u064B'..'\u065F') {
                        effectiveEnd++
                    }
                    addStyle(SpanStyle(baselineShift = BaselineShift(-0.10f), fontSize = 0.52.em), start, effectiveEnd)
                }
                is StyleSpan -> {
                    if (span.style == Typeface.BOLD) {
                        val spanSub = plainString.substring(start, end).filter { !it.isWhitespace() }
                        val isSpanArabic = spanSub.isNotEmpty() && spanSub.count { it in '\u0600'..'\u06FF' }.toFloat() / spanSub.length > 0.5f
                        if (!isSpanArabic) {
                            addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                        }
                    }
                    if (span.style == Typeface.ITALIC) addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
                }
            }
        }

        // Style Islamic ligatures ﷻ (U+FDFB) and ﷺ (U+FDFA) inline with Arabic text in vivid red
        val honorificStyle = SpanStyle(
            color = Color(0xFFFF3B30),
            fontSize = 0.68.em,
            baselineShift = BaselineShift(0.05f),
            fontFamily = androidx.compose.ui.text.font.FontFamily.Default
        )
        for (i in plainString.indices) {
            val ch = plainString[i]
            if (ch == 'ﷻ' || ch == 'ﷺ') {
                addStyle(honorificStyle, i, i + 1)
            }
        }

        // Style Arabic separators (❁, ❀, ✿, ۞, ۝, ﴿, ﴾) and their inner numbers with user-selected size and color
        val sepColorHex = com.example.ui.components.ArabicSeparatorManager.resolveColorHex(overrideColorId = overrideColorId)
        val sepColor = try { Color(android.graphics.Color.parseColor(sepColorHex)) } catch (_: Exception) { Color(0xFF0284C7) }
        val sepEmSize = com.example.ui.components.ArabicSeparatorManager.getSeparatorEmSize(overrideSize)
        REGEX_SEPARATOR_BLOCK.findAll(plainString).forEach { match ->
            val start = match.range.first
            val end = match.range.last + 1
            addStyle(
                SpanStyle(
                    color = sepColor,
                    fontSize = sepEmSize.em
                ),
                start,
                end
            )
        }

        REGEX_INLINE_COUNT_NOTE.findAll(plainString).forEach { match ->
            addStyle(
                SpanStyle(
                    fontFamily = androidx.compose.ui.text.font.FontFamily.SansSerif,
                    fontSize = 0.48.em,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 0.sp
                ),
                match.range.first,
                match.range.last + 1
            )
        }

        REGEX_INLINE_VERSE_REF.findAll(plainString).forEach { match ->
            addStyle(
                SpanStyle(
                    fontSize = 0.78.em,
                    fontWeight = FontWeight.Normal
                ),
                match.range.first,
                match.range.last + 1
            )
        }
    }
    htmlAnnotatedStringCache.put(cacheKey, result)
    return result
}

fun computeSelectionCoordinates(
    lr: TextLayoutResult,
    plainText: String,
    start: Int,
    end: Int
): Triple<Offset, Offset, Offset> {
    if (plainText.isEmpty() || start >= end) {
        return Triple(Offset.Zero, Offset.Zero, Offset.Zero)
    }
    val safeStart = start.coerceIn(0, (plainText.length - 1).coerceAtLeast(0))
    val safeEndLast = (end - 1).coerceIn(0, (plainText.length - 1).coerceAtLeast(0))

    val isStartRtl = try {
        lr.getParagraphDirection(safeStart) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
    } catch (_: Exception) {
        val ch = plainText.getOrNull(safeStart) ?: ' '
        ch in '\u0600'..'\u06FF' || ch in '\u0750'..'\u077F' || ch in '\u08A0'..'\u08FF' || ch in '\uFB50'..'\uFDFF' || ch in '\uFE70'..'\uFEFF'
    }

    val isEndRtl = try {
        lr.getParagraphDirection(safeEndLast) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
    } catch (_: Exception) {
        val ch = plainText.getOrNull(safeEndLast) ?: ' '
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

    val startHandleOffset = Offset(startX, startY)
    val endHandleOffset = Offset(endX, endY)

    val minX = kotlin.math.min(startX, endX)
    val maxX = kotlin.math.max(startX, endX)
    val minY = kotlin.math.min(startBox.top, endBox.top)
    val toolbarPosition = Offset((minX + maxX) / 2f, minY)

    return Triple(startHandleOffset, endHandleOffset, toolbarPosition)
}

@Composable
fun SelectableTextReader(
    text: String,
    selectionState: TextSelectionState,
    onSelectionChange: (TextSelectionState) -> Unit,
    onClearSelection: () -> Unit,
    modifier: Modifier = Modifier,
    textStyle: TextStyle = TextStyle.Default,
    verseId: String = "1",
    isScrollInProgress: Boolean = false,
    onTap: (() -> Unit)? = null,
    overrideStyle: String? = null,
    overrideSize: String? = null,
    overrideColorId: String? = null,
    precomputedAnnotatedString: AnnotatedString? = null
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    var layoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }
    val textCoordsHolder = remember { FloatArray(1) }
    
    var showNoteDialog by remember { mutableStateOf(false) }
    var currentNoteText by remember { mutableStateOf("") }
    
    var startDragAccumulator by remember { mutableStateOf<Offset?>(null) }
    var endDragAccumulator by remember { mutableStateOf<Offset?>(null) }
        
    val isMySelection = (selectionState.isSelected || selectionState.editingAnnotationId != null) && selectionState.verseId == verseId
    val baseAnnotatedString = remember(precomputedAnnotatedString, text, overrideStyle, overrideSize, overrideColorId) {
        precomputedAnnotatedString ?: parseHtmlToAnnotatedString(text, overrideStyle, overrideSize, overrideColorId)
    }
    val plainText = baseAnnotatedString.text
    
    val annotationsSnapshot = if (globalUserAnnotations.isEmpty()) emptyList() else globalUserAnnotations.toList()
    val annotationsForVerse = remember(annotationsSnapshot, verseId) {
        if (annotationsSnapshot.isEmpty()) emptyList()
        else annotationsSnapshot.filter { it.verseId == verseId }
    }
    
    val annotatedString = remember(baseAnnotatedString, selectionState.selectionRange, isMySelection, annotationsForVerse) {
        buildAnnotatedString {
            append(baseAnnotatedString)
            
            annotationsForVerse.forEach { ann ->
                val start = ann.start.coerceIn(0, plainText.length)
                val end = ann.end.coerceIn(0, plainText.length)
                if (start < end) {
                    val isBookmark = isReadingBookmarkAnnotationId(ann.id)
                    val resolvedBg = ann.highlightColor ?: if (isBookmark) READING_BOOKMARK_HIGHLIGHT_COLOR else null
                    if (resolvedBg != null) {
                        addStyle(SpanStyle(background = resolvedBg), start, end)
                    }
                    if (ann.isBold) addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
                    if (ann.isItalic) addStyle(SpanStyle(fontStyle = FontStyle.Italic), start, end)
                    if (ann.isUnderline || isBookmark) {
                        addStyle(SpanStyle(textDecoration = TextDecoration.Underline), start, end)
                    }
                }
            }
            
            if (isMySelection && selectionState.selectionRange != null) {
                val start = selectionState.selectionRange.start.coerceIn(0, plainText.length)
                val end = selectionState.selectionRange.end.coerceIn(0, plainText.length)
                
                val currentEditingAnn = selectionState.editingAnnotationId?.let { id -> 
                    annotationsForVerse.find { it.id == id } 
                }
                val hasHighlightColor = currentEditingAnn?.highlightColor != null
                
                if (start < end && !hasHighlightColor) {
                    addStyle(
                        style = SpanStyle(background = Color(0xFFA0A0A0).copy(alpha = 0.5f)),
                        start = start,
                        end = end
                    )
                }
            }
        }
    }
    
    val context = LocalContext.current

    fun getOrCreateAnnotation(): UserAnnotation {
        val existing = selectionState.editingAnnotationId?.let { id -> globalUserAnnotations.find { it.id == id } }
        if (existing != null) return existing
        val newAnn = UserAnnotation(
            id = java.util.UUID.randomUUID().toString(),
            verseId = verseId,
            start = selectionState.selectionRange?.start ?: 0,
            end = selectionState.selectionRange?.end ?: 0
        )
        globalUserAnnotations.add(newAnn)
        UserAnnotationStore.save(context)
        onSelectionChange(selectionState.copy(editingAnnotationId = newAnn.id))
        return newAnn
    }

    fun updateAnnotation(update: (UserAnnotation) -> UserAnnotation) {
        val ann = getOrCreateAnnotation()
        val index = globalUserAnnotations.indexOfFirst { it.id == ann.id }
        if (index != -1) {
            val updated = update(globalUserAnnotations[index])
            val isEmpty = !updated.isBold && !updated.isItalic && !updated.isUnderline && updated.highlightColor == null && updated.note.isNullOrBlank()
            if (isEmpty) {
                globalUserAnnotations.removeAt(index)
            } else {
                globalUserAnnotations[index] = updated
            }
            UserAnnotationStore.save(context)
        }
    }

    val currentEditingAnn = selectionState.editingAnnotationId?.let { id -> annotationsForVerse.find { it.id == id } }
    val hasNote = !currentEditingAnn?.note.isNullOrBlank()

    fun doSelectAll() {
        val lr = layoutResult ?: return
        if (plainText.isEmpty()) return
        val newRange = TextRange(0, plainText.length)
        val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, 0, plainText.length)
        onSelectionChange(
            TextSelectionState(
                verseId = verseId,
                fullText = plainText,
                selectionRange = newRange,
                startHandleOffset = sOffset,
                endHandleOffset = eOffset,
                toolbarPosition = tbPos,
                editingAnnotationId = null,
                textGlobalY = textCoordsHolder[0],
                requestSelectAll = { doSelectAll() }
            )
        )
    }

    // Auto-recalculate selection handle & toolbar positions whenever layout changes (e.g. font size, line spacing, letter spacing +/-)
    LaunchedEffect(layoutResult, selectionState.selectionRange, isMySelection) {
        val lr = layoutResult ?: return@LaunchedEffect
        if (isMySelection && selectionState.selectionRange != null && !selectionState.isDraggingHandle) {
            val range = selectionState.selectionRange ?: return@LaunchedEffect
            val start = range.start.coerceIn(0, plainText.length)
            val end = range.end.coerceIn(0, plainText.length)
            if (start < end) {
                val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, start, end)
                if (sOffset != selectionState.startHandleOffset || eOffset != selectionState.endHandleOffset || tbPos != selectionState.toolbarPosition) {
                    onSelectionChange(
                        selectionState.copy(
                            startHandleOffset = sOffset,
                            endHandleOffset = eOffset,
                            toolbarPosition = tbPos,
                            requestSelectAll = { doSelectAll() }
                        )
                    )
                }
            }
        }
    }

    val currentOnClearSelection by rememberUpdatedState(onClearSelection)
    val currentOnSelectionChange by rememberUpdatedState(onSelectionChange)
    val currentSelectionState by rememberUpdatedState(selectionState)
    val currentAnnotations by rememberUpdatedState(annotationsForVerse)
    val currentOnTap by rememberUpdatedState(onTap)

    val resolvedTextStyle = remember(textStyle, plainText) {
        if (textStyle.textDirection == androidx.compose.ui.text.style.TextDirection.Unspecified) {
            val isArabicText = com.example.ui.components.ArabicSeparatorManager.isPredominantlyArabic(plainText)
            if (isArabicText) textStyle.copy(textDirection = androidx.compose.ui.text.style.TextDirection.Rtl)
            else textStyle
        } else {
            textStyle
        }
    }

    Box(
        modifier = modifier.zIndex(if (isMySelection) 50f else 0f)
    ) {
        Text(
            text = annotatedString,
            style = resolvedTextStyle,
            onTextLayout = { layoutResult = it },
            modifier = Modifier
                .fillMaxWidth()
                .onGloballyPositioned { coords -> 
                    val newY = coords.positionInWindow().y
                    textCoordsHolder[0] = newY
                    if (isMySelection && !isScrollInProgress && selectionState.textGlobalY != newY) {
                        onSelectionChange(selectionState.copy(textGlobalY = newY))
                    }
                }
                .drawWithContent {
                    drawContent()
                    val lr = layoutResult ?: return@drawWithContent
                    currentAnnotations.forEach { ann ->
                        val isBookmark = isReadingBookmarkAnnotationId(ann.id)
                        if (isBookmark || !ann.note.isNullOrBlank()) {
                            val startIdx = ann.start.coerceIn(0, plainText.length)
                            val endIdx = ann.end.coerceIn(0, plainText.length)
                            if (startIdx < endIdx) {
                                val endRect = lr.getBoundingBox((endIdx - 1).coerceAtLeast(0))
                                if (isBookmark) {
                                    val bmColor = Color(0xFFDC2626)
                                    val markerR = 3.2f.dp.toPx()
                                    drawCircle(
                                        color = bmColor,
                                        radius = markerR,
                                        center = Offset(endRect.right + 1.5f.dp.toPx(), endRect.top + 2.dp.toPx())
                                    )
                                } else {
                                    drawCircle(
                                        color = Color(0xFFEF4444),
                                        radius = 2.5f.dp.toPx(),
                                        center = Offset(endRect.right + 1.5f.dp.toPx(), endRect.top + 1.5f.dp.toPx())
                                    )
                                }
                            }
                        }
                    }
                }
                .pointerInput(plainText) {
                    detectTapGestures(
                        onLongPress = { pos ->
                            com.example.util.AppHaptics.performClick(view, haptic)
                            val lr = layoutResult ?: return@detectTapGestures
                            val offset = lr.getOffsetForPosition(pos).coerceIn(0, plainText.length)
                            val initialRange = lr.getWordBoundary(offset)
                            
                            var wordStart = initialRange.start
                            var wordEnd = initialRange.end
                            
                            // Expand to include full word by finding surrounding whitespace
                            while (wordStart > 0 && !plainText[wordStart - 1].isWhitespace()) {
                                wordStart--
                            }
                            while (wordEnd < plainText.length && !plainText[wordEnd].isWhitespace()) {
                                wordEnd++
                            }
                            
                            if (wordStart < wordEnd) {
                                val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, wordStart, wordEnd)
                                currentOnSelectionChange(
                                    TextSelectionState(
                                        verseId = verseId,
                                        fullText = plainText,
                                        selectionRange = TextRange(wordStart, wordEnd),
                                        startHandleOffset = sOffset,
                                        endHandleOffset = eOffset,
                                        toolbarPosition = tbPos,
                                        editingAnnotationId = null,
                                        textGlobalY = textCoordsHolder[0],
                                        requestSelectAll = { doSelectAll() }
                                    )
                                )
                            }
                        },
                        onTap = { pos ->
                            val lr = layoutResult ?: return@detectTapGestures
                            val offset = lr.getOffsetForPosition(pos).coerceIn(0, plainText.length)
                            val tappedAnn = currentAnnotations.find { offset in it.start until it.end }
                            
                            if (tappedAnn != null) {
                                com.example.util.AppHaptics.performClick(view, haptic)
                                val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, tappedAnn.start, tappedAnn.end)
                                currentOnSelectionChange(
                                    TextSelectionState(
                                        verseId = verseId,
                                        fullText = plainText,
                                        selectionRange = TextRange(tappedAnn.start, tappedAnn.end),
                                        startHandleOffset = sOffset,
                                        endHandleOffset = eOffset,
                                        toolbarPosition = tbPos,
                                        editingAnnotationId = tappedAnn.id,
                                        textGlobalY = textCoordsHolder[0],
                                        requestSelectAll = { doSelectAll() }
                                    )
                                )
                            } else {
                                if (currentSelectionState.isSelected || currentSelectionState.editingAnnotationId != null) {
                                    currentOnClearSelection()
                                } else {
                                    currentOnTap?.invoke() ?: currentOnClearSelection()
                                }
                            }
                        }
                    )
                }
        )
        if (isMySelection) {
            if (selectionState.selectionRange != null) {
                val density = LocalDensity.current
                val isSameLine = kotlin.math.abs(selectionState.startHandleOffset.y - selectionState.endHandleOffset.y) < with(density) { 10.dp.toPx() }
                val isStartRtl = try {
                    val sampleIdx = (selectionState.selectionRange?.start ?: 0).coerceIn(0, (plainText.length - 1).coerceAtLeast(0))
                    layoutResult?.getParagraphDirection(sampleIdx) == androidx.compose.ui.text.style.ResolvedTextDirection.Rtl
                } catch (_: Exception) {
                    plainText.any { it in '\u0600'..'\u06FF' || it in '\u0750'..'\u077F' || it in '\u08A0'..'\u08FF' || it in '\uFB50'..'\uFDFF' || it in '\uFE70'..'\uFEFF' }
                }

                // If handle is at the left boundary (smaller x), it should hang to the left (isStartHandle = true).
                // If handle is at the right boundary (larger x), it should hang to the right (isStartHandle = false).
                val isStartHandleOnLeft = if (isSameLine) {
                    selectionState.startHandleOffset.x <= selectionState.endHandleOffset.x
                } else {
                    !isStartRtl
                }

                val isEndHandleOnLeft = if (isSameLine) {
                    selectionState.endHandleOffset.x <= selectionState.startHandleOffset.x
                } else {
                    isStartRtl
                }

                GoldenSelectionHandle(
                    position = selectionState.startHandleOffset,
                    isStartHandle = isStartHandleOnLeft,
                    modifier = Modifier.align(Alignment.TopStart),
                    onDragStart = { 
                        startDragAccumulator = selectionState.startHandleOffset
                        onSelectionChange(selectionState.copy(isDraggingHandle = true)) 
                    },
                    onDragEnd = { 
                        startDragAccumulator = null
                        onSelectionChange(selectionState.copy(isDraggingHandle = false, requestSelectAll = { doSelectAll() }))
                        if (selectionState.editingAnnotationId != null) {
                            selectionState.selectionRange?.let { range ->
                                updateAnnotation { it.copy(start = range.start, end = range.end) }
                            }
                        }
                    },
                    onDrag = { dragAmount ->
                        val lr = layoutResult ?: return@GoldenSelectionHandle
                        val currentAcc = (startDragAccumulator ?: selectionState.startHandleOffset) + dragAmount
                        startDragAccumulator = currentAcc
                        
                        val targetIndex = when {
                            currentAcc.y < 0f -> 0
                            currentAcc.y > lr.size.height -> plainText.length
                            else -> lr.getOffsetForPosition(currentAcc)
                        }
                        val currentEnd = selectionState.selectionRange?.end ?: 0
                        val newIndex = targetIndex.coerceIn(0, (currentEnd - 1).coerceAtLeast(0))
                        if (newIndex < currentEnd) {
                            val newRange = TextRange(newIndex, currentEnd)
                            val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, newIndex, currentEnd)
                            onSelectionChange(
                                selectionState.copy(
                                    selectionRange = newRange,
                                    startHandleOffset = sOffset,
                                    endHandleOffset = eOffset,
                                    toolbarPosition = tbPos,
                                    isDraggingHandle = true,
                                    requestSelectAll = { doSelectAll() }
                                )
                            )
                        }
                    }
                )
                GoldenSelectionHandle(
                    position = selectionState.endHandleOffset,
                    isStartHandle = isEndHandleOnLeft,
                    modifier = Modifier.align(Alignment.TopStart),
                    onDragStart = { 
                        endDragAccumulator = selectionState.endHandleOffset
                        onSelectionChange(selectionState.copy(isDraggingHandle = true)) 
                    },
                    onDragEnd = { 
                        endDragAccumulator = null
                        onSelectionChange(selectionState.copy(isDraggingHandle = false, requestSelectAll = { doSelectAll() })) 
                        if (selectionState.editingAnnotationId != null) {
                            selectionState.selectionRange?.let { range ->
                                updateAnnotation { it.copy(start = range.start, end = range.end) }
                            }
                        }
                    },
                    onDrag = { dragAmount ->
                        val lr = layoutResult ?: return@GoldenSelectionHandle
                        val currentAcc = (endDragAccumulator ?: selectionState.endHandleOffset) + dragAmount
                        endDragAccumulator = currentAcc
                        
                        val targetIndex = when {
                            currentAcc.y < 0f -> 0
                            currentAcc.y > lr.size.height -> plainText.length
                            else -> lr.getOffsetForPosition(currentAcc)
                        }
                        val currentStart = selectionState.selectionRange?.start ?: 0
                        val newIndex = targetIndex.coerceIn((currentStart + 1).coerceAtMost(plainText.length), plainText.length)
                        if (newIndex > currentStart) {
                            val newRange = TextRange(currentStart, newIndex)
                            val (sOffset, eOffset, tbPos) = computeSelectionCoordinates(lr, plainText, currentStart, newIndex)
                            onSelectionChange(
                                selectionState.copy(
                                    selectionRange = newRange,
                                    startHandleOffset = sOffset,
                                    endHandleOffset = eOffset,
                                    toolbarPosition = tbPos,
                                    isDraggingHandle = true,
                                    requestSelectAll = { doSelectAll() }
                                )
                            )
                        }
                    }
                )
            }
        }
        

    }
}

@Composable
fun AdvancedSelectionToolbar(
    visible: Boolean,
    position: Offset,
    selectionState: TextSelectionState,
    onSelectionChange: (TextSelectionState) -> Unit,
    onCopy: () -> Unit,
    onSelectAll: () -> Unit,
    onPaste: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onApplyColor: (Color) -> Unit,
    onClearHighlight: () -> Unit = {},
    onRemoveFormatting: () -> Unit,
    onAddNote: () -> Unit,
    hasNote: Boolean,
    textGlobalY: Float,
    isBoldActive: Boolean = false,
    isItalicActive: Boolean = false,
    isUnderlineActive: Boolean = false,
    activeHighlightColor: Color? = null,
    onBookmarkHere: (() -> Unit)? = null,
    isBookmarkActive: Boolean = false,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    if (!visible || position == Offset.Unspecified) return

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val context = LocalContext.current
    val advancedStyle = ElementVisibilityManager.advancedToolbarStyle
    val primaryColor = MaterialTheme.colorScheme.primary

    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val doHaptic = {
        com.example.util.AppHaptics.performClick(view, haptic)
    }

    if (advancedStyle == "style_default") {
        // VARSAYILAN TASARIM (Mevcut tasarım birebir korundu)
        val toolbarWidthDp = configuration.screenWidthDp.dp - 30.dp
        val toolbarHeightDp = 170.dp
        val toolbarHeightPx = with(density) { toolbarHeightDp.toPx() }

        val calculatedY = remember(selectionState.verseId, selectionState.selectionRange, selectionState.isDraggingHandle) {
            val baseWindowY = if (textGlobalY > 0f) textGlobalY else 300f
            val currentWindowY = baseWindowY + position.y

            if (currentWindowY > toolbarHeightPx + 150) {
                currentWindowY - toolbarHeightPx - with(density) { 10.dp.toPx() }
            } else {
                baseWindowY + selectionState.endHandleOffset.y + with(density) { 20.dp.toPx() }
            }
        }

        val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
        val minSafeY = (statusBarTopPx + with(density) { 12.dp.toPx() }).coerceAtLeast(50f)
        val safeY = calculatedY.coerceIn(minSafeY, with(density) { (configuration.screenHeightDp.dp - toolbarHeightDp - 50.dp).toPx() }.coerceAtLeast(minSafeY))

        val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
        val toolbarWidthPx = with(density) { toolbarWidthDp.toPx() }
        val xOffsetPx = (screenWidthPx - toolbarWidthPx) / 2f

        Box(
            modifier = modifier
                .fillMaxSize()
                .zIndex(40f)
        ) {
            Surface(
                shape = RoundedCornerShape(6.dp),
                color = Color(0xFF2C3240),
                shadowElevation = 8.dp,
                modifier = Modifier
                    .offset {
                        IntOffset(
                            xOffsetPx.toInt(),
                            safeY.toInt()
                        )
                    }
                    .width(toolbarWidthDp)
                    .height(toolbarHeightDp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 10.dp, start = 14.dp, end = 14.dp, bottom = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "B", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { doHaptic(); onToggleBold() })
                            Spacer(modifier = Modifier.width(32.dp))
                            Text(text = "I", color = Color.White, fontSize = 18.sp, fontStyle = FontStyle.Italic, modifier = Modifier.clickable { doHaptic(); onToggleItalic() })
                            Spacer(modifier = Modifier.width(32.dp))
                            Text(text = "A", color = Color.White, fontSize = 18.sp, textDecoration = TextDecoration.Underline, modifier = Modifier.clickable { doHaptic(); onToggleUnderline() })
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val prefs = remember {
                                com.example.data.preferences.AppPreferencesManager.prefs(
                                    context,
                                    com.example.data.preferences.AppPrefStore.MAIN
                                )
                            }
                            val selectedHighlightPaletteId = prefs.getString("selectedHighlightPaletteId", "h_palette_1") ?: "h_palette_1"
                            val colors = if (selectedHighlightPaletteId == "h_palette_2" || selectedHighlightPaletteId.startsWith("hp2_")) {
                                com.example.ui.theme.HighlightPalette2Colors
                            } else {
                                com.example.ui.theme.HighlightPalette1Colors
                            }
                            colors.forEach { color ->
                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(color)
                                        .clickable { doHaptic(); onApplyColor(color) }
                                ) {
                                    Box(modifier = Modifier.fillMaxSize().padding(2.dp).clip(CircleShape).background(color))
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Start,
                            verticalAlignment = Alignment.Bottom
                        ) {
                            ActionIconBtn(
                                icon = Icons.Default.ContentCopy,
                                label = "KOPYALA",
                                onClick = {
                                    doHaptic()
                                    onCopy()
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            ActionIconBtn(
                                icon = Icons.Default.SelectAll,
                                label = "TÜMÜNÜ SEÇ",
                                onClick = {
                                    doHaptic()
                                    onSelectAll()
                                }
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            val clipboardManager = LocalClipboardManager.current
                            val hasClipboardText = clipboardManager.hasText()

                            ActionIconBtn(
                                icon = Icons.Default.ContentPaste,
                                label = "YAPIŞTIR",
                                onClick = if (hasClipboardText) { { doHaptic(); onPaste() } } else { {} },
                                alpha = if (hasClipboardText) 1f else 0.5f
                            )
                            Spacer(modifier = Modifier.width(6.dp))

                            ActionIconBtn(icon = Icons.Default.Create, label = "NOT EKLE", onClick = { doHaptic(); onAddNote() }, hasBadge = hasNote)

                            if (onBookmarkHere != null) {
                                Spacer(modifier = Modifier.width(6.dp))
                                ActionIconBtn(
                                    icon = if (isBookmarkActive) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    label = "KALDIĞIM YER",
                                    onClick = { doHaptic(); onBookmarkHere() },
                                    hasBadge = isBookmarkActive
                                )
                            }
                        }
                    }

                    if (selectionState.editingAnnotationId != null) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 12.dp, top = 8.dp)
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.Red)
                                .clickable { doHaptic(); onRemoveFormatting() },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Geri Al", tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }
        return
    }

    // YENİ PREMİUM TASARIMLAR (Koyu Cam / Kompakt)
    val maxAllowedWidth = (configuration.screenWidthDp.dp - 28.dp).coerceAtMost(420.dp)
    val defaultEstimatedHeightPx = with(density) {
        when (advancedStyle) {
            "style_compact_pill" -> 88.dp
            else -> 120.dp
        }.roundToPx()
    }
    var measuredHeightPx by remember(advancedStyle) { mutableIntStateOf(defaultEstimatedHeightPx) }

    val calculatedY = remember(
        selectionState.verseId,
        selectionState.selectionRange,
        selectionState.isDraggingHandle,
        measuredHeightPx
    ) {
        val baseWindowY = if (textGlobalY > 0f) textGlobalY else 300f
        val currentWindowY = baseWindowY + position.y
        val topClearance = with(density) { 12.dp.toPx() }
        if (currentWindowY > measuredHeightPx + 140) {
            currentWindowY - measuredHeightPx - topClearance
        } else {
            baseWindowY + selectionState.endHandleOffset.y + with(density) { 18.dp.toPx() }
        }
    }
    val screenHeightPx = with(density) { configuration.screenHeightDp.dp.toPx() }
    val bottomClearancePx = with(density) { 36.dp.toPx() }
    val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
    val minSafeYPx = (statusBarTopPx + with(density) { 12.dp.toPx() }).coerceAtLeast(with(density) { 42.dp.toPx() })
    val safeY = calculatedY.coerceIn(
        minSafeYPx,
        (screenHeightPx - measuredHeightPx - bottomClearancePx).coerceAtLeast(minSafeYPx)
    )

    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val toolbarWidthPx = with(density) { maxAllowedWidth.toPx() }
    val xOffsetPx = (screenWidthPx - toolbarWidthPx) / 2f

    val prefs = remember {
        com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
    }
    val selectedHighlightPaletteId = prefs.getString("selectedHighlightPaletteId", "h_palette_1") ?: "h_palette_1"
    val highlightColors = if (selectedHighlightPaletteId == "h_palette_2" || selectedHighlightPaletteId.startsWith("hp2_")) {
        com.example.ui.theme.HighlightPalette2Colors
    } else {
        com.example.ui.theme.HighlightPalette1Colors
    }

    val isCompact = advancedStyle == "style_compact_pill"
    val hasActiveFormatting = activeHighlightColor != null || isBoldActive || isItalicActive || isUnderlineActive

    val surfaceBg = Color(0xFF0B1120).copy(alpha = 0.97f)
    val surfaceBorderBrush = Brush.verticalGradient(
        listOf(Color.White.copy(alpha = 0.26f), Color.White.copy(alpha = 0.06f))
    )
    val cornerRadius = if (isCompact) 16.dp else 20.dp

    Box(
        modifier = modifier
            .fillMaxSize()
            .zIndex(40f)
    ) {
        Surface(
            shape = RoundedCornerShape(cornerRadius),
            color = surfaceBg,
            border = BorderStroke(1.dp, surfaceBorderBrush),
            shadowElevation = 18.dp,
            modifier = Modifier
                .offset { IntOffset(xOffsetPx.toInt(), safeY.toInt()) }
                .width(maxAllowedWidth)
                .onSizeChanged { measuredHeightPx = it.height }
                .testTag("advanced_selection_toolbar_$advancedStyle")
        ) {
            if (isCompact) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF172136).copy(alpha = 0.98f),
                                    Color(0xFF0B1120).copy(alpha = 0.98f)
                                )
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 9.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasActiveFormatting || isBookmarkActive) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFDC2626))
                                        .clickable { doHaptic(); onClearHighlight() }
                                        .testTag("compact_clear_highlight_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Biçim ve Rengi Sıfırla",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            if (onBookmarkHere != null) {
                                SelectionBookmarkChip(
                                    isActive = isBookmarkActive,
                                    onClick = { doHaptic(); onBookmarkHere() }
                                )
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            highlightColors.forEach { color ->
                                val isColorSelected = activeHighlightColor == color
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(color)
                                        .border(
                                            width = if (isColorSelected) 1.8.dp else 1.dp,
                                            color = if (isColorSelected) Color.White else Color.White.copy(alpha = 0.24f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .clickable { doHaptic(); onApplyColor(color) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isColorSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Seçili Renk",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactActionChip(
                                icon = Icons.Default.ContentCopy,
                                label = "Kopyala",
                                primaryColor = primaryColor,
                                onClick = { doHaptic(); onCopy() }
                            )
                            CompactActionChip(
                                icon = Icons.Default.SelectAll,
                                label = "Tümü",
                                primaryColor = primaryColor,
                                onClick = { doHaptic(); onSelectAll() }
                            )
                            CompactActionChip(
                                icon = Icons.Default.Create,
                                label = if (hasNote) "Not*" else "Not",
                                primaryColor = primaryColor,
                                hasBadge = hasNote,
                                onClick = { doHaptic(); onAddNote() }
                            )
                        }

                        SegmentedFormatStrip(
                            isBoldActive = isBoldActive,
                            isItalicActive = isItalicActive,
                            isUnderlineActive = isUnderlineActive,
                            isLight = false,
                            primaryColor = primaryColor,
                            segmentWidth = 26.dp,
                            segmentHeight = 26.dp,
                            onToggleBold = { doHaptic(); onToggleBold() },
                            onToggleItalic = { doHaptic(); onToggleItalic() },
                            onToggleUnderline = { doHaptic(); onToggleUnderline() }
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color(0xFF172136).copy(alpha = 0.98f),
                                    Color(0xFF0B1120).copy(alpha = 0.98f)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (hasActiveFormatting || isBookmarkActive) {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0xFFDC2626))
                                        .clickable { doHaptic(); onClearHighlight() }
                                        .testTag("dark_glass_clear_highlight_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Biçim ve Rengi Sıfırla",
                                        tint = Color.White,
                                        modifier = Modifier.size(13.dp)
                                    )
                                }
                            }
                            if (onBookmarkHere != null) {
                                SelectionBookmarkChip(
                                    isActive = isBookmarkActive,
                                    onClick = { doHaptic(); onBookmarkHere() }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF060A14).copy(alpha = 0.72f))
                                .border(1.dp, Color.White.copy(alpha = 0.09f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 6.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            highlightColors.forEach { color ->
                                val isColorSelected = activeHighlightColor == color
                                Box(
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                        .border(
                                            width = if (isColorSelected) 1.8.dp else 1.dp,
                                            color = if (isColorSelected) Color.White else Color.White.copy(alpha = 0.22f),
                                            shape = RoundedCornerShape(6.dp)
                                        )
                                        .padding(if (isColorSelected) 1.5.dp else 0.dp)
                                        .clip(RoundedCornerShape(if (isColorSelected) 4.5.dp else 6.dp))
                                        .background(color)
                                        .clickable { doHaptic(); onApplyColor(color) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isColorSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = "Seçili Renk",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(11.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactActionChip(
                                icon = Icons.Default.ContentCopy,
                                label = "Kopyala",
                                primaryColor = primaryColor,
                                onClick = { doHaptic(); onCopy() }
                            )
                            CompactActionChip(
                                icon = Icons.Default.SelectAll,
                                label = "Tümü",
                                primaryColor = primaryColor,
                                onClick = { doHaptic(); onSelectAll() }
                            )
                            CompactActionChip(
                                icon = Icons.Default.Create,
                                label = if (hasNote) "Not*" else "Not",
                                primaryColor = primaryColor,
                                hasBadge = hasNote,
                                onClick = { doHaptic(); onAddNote() }
                            )
                        }

                        SegmentedFormatStrip(
                            isBoldActive = isBoldActive,
                            isItalicActive = isItalicActive,
                            isUnderlineActive = isUnderlineActive,
                            isLight = false,
                            primaryColor = primaryColor,
                            segmentWidth = 26.dp,
                            segmentHeight = 26.dp,
                            onToggleBold = { doHaptic(); onToggleBold() },
                            onToggleItalic = { doHaptic(); onToggleItalic() },
                            onToggleUnderline = { doHaptic(); onToggleUnderline() }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SegmentedFormatStrip(
    isBoldActive: Boolean,
    isItalicActive: Boolean,
    isUnderlineActive: Boolean,
    isLight: Boolean,
    primaryColor: Color,
    segmentWidth: androidx.compose.ui.unit.Dp,
    segmentHeight: androidx.compose.ui.unit.Dp,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit
) {
    val trackBg = if (isLight) Color(0xFFF1F5F9) else Color.White.copy(alpha = 0.06f)
    val trackBorder = if (isLight) Color(0xFFE2E8F0) else Color.White.copy(alpha = 0.10f)
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(trackBg)
            .border(1.dp, trackBorder, RoundedCornerShape(10.dp))
            .padding(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        SegmentedFormatCell(
            label = "B",
            isActive = isBoldActive,
            isLight = isLight,
            primaryColor = primaryColor,
            width = segmentWidth,
            height = segmentHeight,
            fontWeight = FontWeight.Bold,
            onClick = onToggleBold
        )
        SegmentedFormatCell(
            label = "I",
            isActive = isItalicActive,
            isLight = isLight,
            primaryColor = primaryColor,
            width = segmentWidth,
            height = segmentHeight,
            fontStyle = FontStyle.Italic,
            onClick = onToggleItalic
        )
        SegmentedFormatCell(
            label = "A",
            isActive = isUnderlineActive,
            isLight = isLight,
            primaryColor = primaryColor,
            width = segmentWidth,
            height = segmentHeight,
            textDecoration = TextDecoration.Underline,
            onClick = onToggleUnderline
        )
    }
}

@Composable
private fun SegmentedFormatCell(
    label: String,
    isActive: Boolean,
    isLight: Boolean,
    primaryColor: Color,
    width: androidx.compose.ui.unit.Dp,
    height: androidx.compose.ui.unit.Dp,
    fontWeight: FontWeight = FontWeight.SemiBold,
    fontStyle: FontStyle = FontStyle.Normal,
    textDecoration: TextDecoration = TextDecoration.None,
    onClick: () -> Unit
) {
    val bg = when {
        isActive -> primaryColor
        isLight -> Color.White
        else -> Color.Transparent
    }
    val fg = when {
        isActive -> Color.White
        isLight -> Color(0xFF0F172A)
        else -> Color.White.copy(alpha = 0.90f)
    }
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .clip(RoundedCornerShape(8.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = fg,
            fontSize = 14.sp,
            fontWeight = fontWeight,
            fontStyle = fontStyle,
            textDecoration = textDecoration
        )
    }
}

@Composable
private fun CompactActionChip(
    icon: ImageVector,
    label: String,
    primaryColor: Color,
    hasBadge: Boolean = false,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = Color.White,
                modifier = Modifier.size(13.dp)
            )
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(5.dp)
                        .clip(CircleShape)
                        .background(primaryColor)
                )
            }
        }
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = label,
            color = Color.White,
            fontSize = 10.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SelectionBookmarkChip(
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isActive) Color(0xFFDC2626) else Color(0xFFDC2626).copy(alpha = 0.24f)
    val borderColor = if (isActive) Color.White.copy(alpha = 0.72f) else Color(0xFFDC2626).copy(alpha = 0.78f)
    Row(
        modifier = modifier
            .height(24.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 7.dp)
            .testTag("selection_bookmark_here_btn"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (isActive) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = "Kaldığım Yer",
            tint = Color.White,
            modifier = Modifier.size(12.dp)
        )
        Spacer(modifier = Modifier.width(3.dp))
        Text(
            text = if (isActive) "Kaldığım Yer ✓" else "Kaldığım Yer",
            color = Color.White,
            fontSize = 9.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ActionIconBtn(icon: ImageVector, label: String, onClick: () -> Unit, alpha: Float = 1f, hasBadge: Boolean = false) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Box {
            Icon(imageVector = icon, contentDescription = label, tint = Color.White.copy(alpha = alpha), modifier = Modifier.size(20.dp))
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Color.Red)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color.White.copy(alpha = alpha),
            fontSize = 7.5.sp,
            lineHeight = 9.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ActionIconBtnLight(
    icon: ImageVector, 
    label: String, 
    onClick: () -> Unit, 
    primaryColor: Color, 
    alpha: Float = 1f
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = label, 
            tint = primaryColor.copy(alpha = alpha), 
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = Color(0xFF1E293B).copy(alpha = alpha),
            fontSize = 7.5.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 9.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun ActionTextOnlyBtn(
    label: String,
    onClick: () -> Unit,
    alpha: Float = 1f,
    textColor: Color = Color(0xFF1E293B)
) {
    Box(
        modifier = Modifier
            .height(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() }
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor.copy(alpha = alpha),
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 16.sp,
            maxLines = 1
        )
    }
}

@Composable
fun ActionIconOnlyBtn(
    icon: ImageVector, 
    contentDescription: String, 
    onClick: () -> Unit, 
    alpha: Float = 1f, 
    tint: Color = Color.White
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable { onClick() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon, 
            contentDescription = contentDescription, 
            tint = tint.copy(alpha = alpha), 
            modifier = Modifier.size(19.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditableTextSelectionToolbar(
    visible: Boolean,
    position: Offset,
    modifier: Modifier = Modifier,
    isTopLeftAlign: Boolean = false,
    fieldScreenX: Float = 0f,
    fieldScreenY: Float = 0f,
    fieldScreenXProvider: (() -> Float)? = null,
    fieldScreenYProvider: (() -> Float)? = null,
    forceAbove: Boolean = false,
    forceBelow: Boolean = false,
    isScrollInProgress: Boolean = false,
    isSearchBox: Boolean = false,
    onCut: (() -> Unit)? = null,
    hasSelection: Boolean = (onCut != null),
    onCopy: () -> Unit,
    onSelectAll: () -> Unit,
    onPaste: () -> Unit,
    onDismiss: () -> Unit = {},
    onToolbarBoundsChanged: ((androidx.compose.ui.geometry.Rect) -> Unit)? = null
) {
    if (!visible || position == Offset.Unspecified) return

    val density = LocalDensity.current
    val configuration = LocalConfiguration.current
    val screenWidthPx = with(density) { configuration.screenWidthDp.dp.toPx() }
    val style = ElementVisibilityManager.textToolbarStyle

    val gapPx = with(density) { (if (isSearchBox || forceBelow) 34.dp else 8.dp).toPx() }
    val marginPx = with(density) { 8.dp.toPx() }
    val lineHeightPx = with(density) { 26.dp.toPx() }
    val searchBoxShiftXPx = with(density) { (if (isSearchBox) 30.dp else 0.dp).toPx() }

    val statusBarHeightPx = WindowInsets.statusBars.getTop(density).toFloat()
    val safeTopBoundaryPx = statusBarHeightPx + with(density) { 4.dp.toPx() }

    val primaryColor = MaterialTheme.colorScheme.primary

    Box(
        modifier = modifier
            .zIndex(1000f)
            .onGloballyPositioned { coords ->
                onToolbarBoundsChanged?.invoke(coords.boundsInWindow())
            }
            .layout { measurable, _ ->
                val currentFieldScreenX = fieldScreenXProvider?.invoke() ?: fieldScreenX
                val currentFieldScreenY = fieldScreenYProvider?.invoke() ?: fieldScreenY

                val placeable = measurable.measure(
                    androidx.compose.ui.unit.Constraints(
                        minWidth = 0,
                        maxWidth = screenWidthPx.roundToInt(),
                        minHeight = 0,
                        maxHeight = androidx.compose.ui.unit.Constraints.Infinity
                    )
                )
                val width = placeable.width
                val height = placeable.height

                // Ekran koordinatlarına dayalı yerel X hesabı (Asla ekrandan taşmaz)
                val desiredLocalX = if (isTopLeftAlign && !isSearchBox) {
                    0f // Tümünü Seç: Çerçeve sol kenarı
                } else {
                    position.x - (width / 2f) // Parçalı Seçim veya Arama Kutusu: Seçim/yazı ortası
                }

                val minAllowedScreenX = marginPx
                val maxAllowedScreenX = (screenWidthPx - width - marginPx).coerceAtLeast(minAllowedScreenX)
                val effectiveFieldScreenX = if (currentFieldScreenX > 0f) currentFieldScreenX else marginPx
                val targetScreenX = effectiveFieldScreenX + desiredLocalX
                val clampedScreenX = targetScreenX.coerceIn(minAllowedScreenX, maxAllowedScreenX)
                val baseClampedX = if (isTopLeftAlign && !isSearchBox && (currentFieldScreenX <= 0f || currentFieldScreenX >= minAllowedScreenX)) {
                    0
                } else {
                    (clampedScreenX - effectiveFieldScreenX).roundToInt()
                }

                val clampedX = if (isSearchBox) {
                    baseClampedX + searchBoxShiftXPx.roundToInt()
                } else {
                    baseClampedX
                }

                // Ekran koordinatlarında hedef Y hesabı
                val selectionScreenY = currentFieldScreenY + position.y
                val aboveScreenY = selectionScreenY - height - gapPx

                val willClipAtTop = (currentFieldScreenY > 0f) && (aboveScreenY < safeTopBoundaryPx)
                val shouldPlaceBelow = forceBelow || isSearchBox || (willClipAtTop && !forceAbove)

                val desiredY = if (shouldPlaceBelow) {
                    (position.y + lineHeightPx + gapPx).roundToInt()
                } else {
                    (position.y - height - gapPx).roundToInt()
                }

                layout(width, height) {
                    placeable.placeWithLayer(clampedX, desiredY)
                }
            }
    ) {
        val clipboardManager = LocalClipboardManager.current
        val context = LocalContext.current
        val hasClipboardText = remember(visible) {
            try {
                val sc = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboardManager.hasText() || (sc?.hasPrimaryClip() == true)
            } catch (_: Exception) {
                clipboardManager.hasText()
            }
        }
        val haptic = LocalHapticFeedback.current
        val view = LocalView.current
        val doHaptic = {
            com.example.util.AppHaptics.performClick(view, haptic)
        }
        val handleCopy = {
            doHaptic()
            onCopy()
        }
        val handleCut: (() -> Unit)? = if (onCut != null) {
            {
                doHaptic()
                onCut()
            }
        } else null
        val handleSelectAll = {
            doHaptic()
            onSelectAll()
        }

        when (style) {
            "style_icons" -> {
                // MOD 2: Simgesel / İkon Modu (Kompakt Bar)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color(0xFF1E293B),
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.20f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasSelection) {
                            ActionIconOnlyBtn(
                                icon = Icons.Default.ContentCopy,
                                contentDescription = "KOPYALA",
                                onClick = handleCopy
                            )

                            if (handleCut != null) {
                                Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color.White.copy(alpha = 0.20f)))
                                ActionIconOnlyBtn(
                                    icon = Icons.Default.ContentCut,
                                    contentDescription = "KES",
                                    onClick = handleCut
                                )
                            }
                            Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color.White.copy(alpha = 0.20f)))
                        }

                        ActionIconOnlyBtn(
                            icon = Icons.Default.SelectAll,
                            contentDescription = "TÜMÜNÜ SEÇ",
                            onClick = handleSelectAll
                        )

                        Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color.White.copy(alpha = 0.20f)))
                        ActionIconOnlyBtn(
                            icon = Icons.Default.ContentPaste,
                            contentDescription = "YAPIŞTIR",
                            onClick = onPaste,
                            alpha = if (hasClipboardText) 1f else 0.45f
                        )
                    }
                }
            }
            "style_light" -> {
                // MOD 3: Modern Açık (Saf Beyaz Zemin, Tema Renkli İkonlar)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasSelection) {
                            ActionIconBtnLight(
                                icon = Icons.Default.ContentCopy,
                                label = "KOPYALA",
                                primaryColor = primaryColor,
                                onClick = handleCopy
                            )

                            if (handleCut != null) {
                                ActionIconBtnLight(
                                    icon = Icons.Default.ContentCut,
                                    label = "KES",
                                    primaryColor = primaryColor,
                                    onClick = handleCut
                                )
                            }
                        }

                        ActionIconBtnLight(
                            icon = Icons.Default.SelectAll,
                            label = "TÜMÜNÜ SEÇ",
                            primaryColor = primaryColor,
                            onClick = handleSelectAll
                        )

                        ActionIconBtnLight(
                            icon = Icons.Default.ContentPaste,
                            label = "YAPIŞTIR",
                            primaryColor = primaryColor,
                            onClick = onPaste,
                            alpha = if (hasClipboardText) 1f else 0.45f
                        )
                    }
                }
            }
            "style_pill" -> {
                // MOD 4: Sade / Metin Modu (Kompakt Bar)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White,
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFCBD5E1))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasSelection) {
                            ActionTextOnlyBtn(
                                label = "Kopyala",
                                onClick = handleCopy
                            )

                            if (handleCut != null) {
                                Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color(0xFFCBD5E1)))
                                ActionTextOnlyBtn(
                                    label = "Kes",
                                    onClick = handleCut
                                )
                            }
                            Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color(0xFFCBD5E1)))
                        }

                        ActionTextOnlyBtn(
                            label = "Tümünü seç",
                            onClick = handleSelectAll
                        )

                        Box(modifier = Modifier.width(1.dp).height(16.dp).background(Color(0xFFCBD5E1)))
                        ActionTextOnlyBtn(
                            label = "Yapıştır",
                            onClick = onPaste,
                            alpha = if (hasClipboardText) 1f else 0.45f
                        )
                    }
                }
            }
            else -> {
                // MOD 1: Varsayılan (Klasik Koyu)
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black,
                    shadowElevation = 8.dp,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasSelection) {
                            ActionIconBtn(
                                icon = Icons.Default.ContentCopy,
                                label = "KOPYALA",
                                onClick = handleCopy
                            )

                            if (handleCut != null) {
                                ActionIconBtn(
                                    icon = Icons.Default.ContentCut,
                                    label = "KES",
                                    onClick = handleCut
                                )
                            }
                        }

                        ActionIconBtn(
                            icon = Icons.Default.SelectAll,
                            label = "TÜMÜNÜ SEÇ",
                            onClick = handleSelectAll
                        )

                        ActionIconBtn(
                            icon = Icons.Default.ContentPaste,
                            label = "YAPIŞTIR",
                            onClick = onPaste,
                            alpha = if (hasClipboardText) 1f else 0.5f
                        )
                    }
                }
            }
        }
    }
}

fun toggleReadingBookmarkForSelection(
    context: Context,
    zikirKey: String,
    mode: ReaderContentMode,
    verseId: String,
    start: Int,
    end: Int,
    editingAnnotationId: String?,
    currentPages: List<BookReaderPage>,
    currentPageIndex: Int
): Boolean {
    if (zikirKey.isBlank() || verseId.isBlank()) return false
    val safeStart = start.coerceAtLeast(0)
    val safeEnd = end.coerceAtLeast(safeStart)
    if (isReadingBookmarkAnnotationId(editingAnnotationId)) {
        globalUserAnnotations.removeAll { it.id == editingAnnotationId }
        UserAnnotationStore.save(context)
        clearReadingBookmarkMeta(context, zikirKey)
        return false
    }

    globalUserAnnotations.removeAll { it.id.startsWith("$READING_BOOKMARK_ID_PREFIX$zikirKey|") }
    val newId = buildReadingBookmarkId(zikirKey, mode)
    val newAnnotation = UserAnnotation(
        id = newId,
        verseId = verseId,
        start = safeStart,
        end = safeEnd,
        isUnderline = true,
        highlightColor = READING_BOOKMARK_HIGHLIGHT_COLOR
    )
    globalUserAnnotations.add(newAnnotation)
    UserAnnotationStore.save(context)

    val info = ReadingBookmarkInfo(
        id = newId,
        zikirKey = zikirKey,
        mode = mode,
        verseId = verseId,
        start = safeStart,
        end = safeEnd
    )
    val resolvedPageIdx = findPageIndexForBookmark(currentPages, info)
        .let { if (it >= 0) it else currentPageIndex }
        .coerceAtLeast(0)
    val totalPages = currentPages.size.coerceAtLeast(1)
    saveReaderContentMode(context, zikirKey, mode)
    saveReaderLastPage(context, zikirKey, mode, resolvedPageIdx, totalPages)
    saveReadingBookmarkMeta(context, zikirKey, mode, resolvedPageIdx, totalPages)
    return true
}

@Composable
fun GlobalAdvancedSelectionToolbar(
    selectionState: TextSelectionState,
    onSelectionChange: (TextSelectionState) -> Unit,
    onClearSelection: () -> Unit,
    isScrollInProgress: Boolean = false,
    visible: Boolean = true,
    zikirKey: String? = null,
    contentMode: ReaderContentMode? = null,
    currentPages: List<BookReaderPage> = emptyList(),
    currentPageIndex: Int = 0,
    modifier: Modifier = Modifier
) {
    var showNoteDialog by remember { mutableStateOf(false) }
    var showDeleteNoteConfirmDialog by remember { mutableStateOf(false) }
    var currentNoteText by remember { mutableStateOf("") }
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        UserAnnotationStore.load(context)
    }

    LaunchedEffect(visible) {
        if (!visible) {
            showNoteDialog = false
            showDeleteNoteConfirmDialog = false
        }
    }

    val currentEditingAnn = selectionState.editingAnnotationId?.let { id -> 
        globalUserAnnotations.find { it.id == id } 
    }
    val hasNote = !currentEditingAnn?.note.isNullOrBlank()
    val isBookmarkActive = isReadingBookmarkAnnotationId(selectionState.editingAnnotationId)
    val resolvedZikirKey = zikirKey ?: extractZikirKeyFromVerseId(selectionState.verseId)

    fun updateAnnotation(update: (UserAnnotation) -> UserAnnotation) {
        val annId = selectionState.editingAnnotationId
        if (annId != null) {
            val index = globalUserAnnotations.indexOfFirst { it.id == annId }
            if (index != -1) {
                val updated = update(globalUserAnnotations[index])
                val isEmpty = !updated.isBold && !updated.isItalic && !updated.isUnderline && updated.highlightColor == null && updated.note.isNullOrBlank()
                if (isEmpty) {
                    globalUserAnnotations.removeAt(index)
                    onSelectionChange(selectionState.copy(editingAnnotationId = null))
                    if (isReadingBookmarkAnnotationId(annId) && !resolvedZikirKey.isNullOrBlank()) {
                        clearReadingBookmarkMeta(context, resolvedZikirKey)
                    }
                } else {
                    globalUserAnnotations[index] = updated
                }
                UserAnnotationStore.save(context)
            }
        } else {
            val selStart = selectionState.selectionRange?.start ?: 0
            val selEnd = selectionState.selectionRange?.end ?: 0
            val baseAnn = UserAnnotation(
                id = java.util.UUID.randomUUID().toString(),
                verseId = selectionState.verseId ?: "1",
                start = selStart,
                end = selEnd
            )
            val updatedAnn = update(baseAnn)
            val isEmpty = !updatedAnn.isBold && !updatedAnn.isItalic && !updatedAnn.isUnderline && updatedAnn.highlightColor == null && updatedAnn.note.isNullOrBlank()
            if (!isEmpty) {
                globalUserAnnotations.add(updatedAnn)
                UserAnnotationStore.save(context)
                onSelectionChange(selectionState.copy(editingAnnotationId = updatedAnn.id))
            }
        }
    }
    
    if (visible && (selectionState.isSelected || selectionState.editingAnnotationId != null)) {
        val shouldHideOnScroll = isScrollInProgress && ElementVisibilityManager.hideToolbarOnScroll
        AdvancedSelectionToolbar(
            visible = visible && !selectionState.isDraggingHandle && !showNoteDialog && !shouldHideOnScroll,
            position = selectionState.toolbarPosition,
            selectionState = selectionState,
            onSelectionChange = onSelectionChange,
            onCopy = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val rawText = selectionState.selectedText
                val enrichedText = com.example.ui.screens.enrichHtmlWithColorTags(rawText, "#E53935")
                try {
                    clipboard.setPrimaryClip(android.content.ClipData.newHtmlText("Seçilen Metin", rawText, enrichedText))
                } catch (_: Exception) {
                    clipboard.setPrimaryClip(android.content.ClipData.newPlainText("Seçilen Metin", enrichedText))
                }
                onClearSelection()
            },
            onSelectAll = {
                selectionState.requestSelectAll?.invoke()
            },
            onPaste = {
                val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val text = clipboard.primaryClip?.getItemAt(0)?.text
                if (!text.isNullOrEmpty()) {
                    Toast.makeText(context, "Yapıştırıldı (Okuma modu: Değişiklik uygulanmaz)", Toast.LENGTH_SHORT).show()
                }
                onClearSelection()
            },
            onToggleBold = { updateAnnotation { it.copy(isBold = !it.isBold) } },
            onToggleItalic = { updateAnnotation { it.copy(isItalic = !it.isItalic) } },
            onToggleUnderline = { updateAnnotation { it.copy(isUnderline = !it.isUnderline) } },
            onApplyColor = { color -> updateAnnotation { it.copy(highlightColor = color) } },
            onClearHighlight = {
                if (isBookmarkActive && !resolvedZikirKey.isNullOrBlank()) {
                    globalUserAnnotations.removeAll { it.id == selectionState.editingAnnotationId }
                    UserAnnotationStore.save(context)
                    clearReadingBookmarkMeta(context, resolvedZikirKey)
                    onClearSelection()
                } else {
                    updateAnnotation {
                        it.copy(
                            highlightColor = null,
                            isBold = false,
                            isItalic = false,
                            isUnderline = false
                        )
                    }
                }
            },
            onRemoveFormatting = {
                val removedId = selectionState.editingAnnotationId
                globalUserAnnotations.removeAll { it.id == removedId }
                UserAnnotationStore.save(context)
                if (isReadingBookmarkAnnotationId(removedId) && !resolvedZikirKey.isNullOrBlank()) {
                    clearReadingBookmarkMeta(context, resolvedZikirKey)
                }
                onClearSelection()
            },
            onAddNote = {
                currentNoteText = currentEditingAnn?.note ?: ""
                coroutineScope.launch {
                    kotlinx.coroutines.delay(50)
                    showNoteDialog = true
                }
            },
            hasNote = hasNote,
            textGlobalY = selectionState.textGlobalY,
            isBoldActive = currentEditingAnn?.isBold == true,
            isItalicActive = currentEditingAnn?.isItalic == true,
            isUnderlineActive = currentEditingAnn?.isUnderline == true,
            activeHighlightColor = currentEditingAnn?.highlightColor,
            onBookmarkHere = if (!resolvedZikirKey.isNullOrBlank() && !selectionState.verseId.isNullOrBlank()) {
                {
                    val activeVerseId = selectionState.verseId
                    if (!activeVerseId.isNullOrBlank()) {
                        val activeMode = contentMode ?: ReaderContentMode.ARAPCA
                        val saved = toggleReadingBookmarkForSelection(
                            context = context,
                            zikirKey = resolvedZikirKey,
                            mode = activeMode,
                            verseId = activeVerseId,
                            start = selectionState.selectionRange?.start ?: 0,
                            end = selectionState.selectionRange?.end ?: 0,
                        editingAnnotationId = selectionState.editingAnnotationId,
                            currentPages = currentPages,
                            currentPageIndex = currentPageIndex
                        )
                        val msg = if (saved) {
                            val snapshot = loadReaderProgressSnapshot(context, resolvedZikirKey)
                            "Kaldığım yer işaretlendi (s. ${snapshot.currentPage + 1})"
                        } else {
                            "Kaldığım yer işareti kaldırıldı"
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                    onClearSelection()
                }
            } else null,
            isBookmarkActive = isBookmarkActive,
            onDismiss = onClearSelection,
            modifier = modifier
        )
    }

    if (visible && showNoteDialog) {
        val keyboardController = LocalSoftwareKeyboardController.current
        val advancedStyle = ElementVisibilityManager.advancedToolbarStyle
        val isDefaultNoteDialog = advancedStyle == "style_default"
        val hasTypedNote = currentNoteText.isNotBlank()

        val noteDialogBg = if (isDefaultNoteDialog) Color(0xFF2C3240) else Color(0xFF0F172A)
        val noteDialogBorder = if (isDefaultNoteDialog) null else BorderStroke(1.dp, Color.White.copy(alpha = 0.14f))
        val noteTitleColor = Color.White
        val noteBodyColor = Color.White
        val noteHintColor = Color.White.copy(alpha = 0.5f)
        val noteCancelColor = Color.White.copy(alpha = 0.7f)
        val noteSaveColor by androidx.compose.animation.animateColorAsState(
            targetValue = if (hasTypedNote) Color(0xFFEF4444) else Color.White.copy(alpha = 0.45f),
            label = "noteSaveColor"
        )

        androidx.compose.ui.window.Dialog(
            onDismissRequest = {
                try { keyboardController?.hide() } catch (_: Exception) {}
                showNoteDialog = false
            },
            properties = androidx.compose.ui.window.DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = true,
                usePlatformDefaultWidth = false
            )
        ) {
            val configuration = LocalConfiguration.current
            val dialogWidth = (configuration.screenWidthDp.dp - 30.dp).coerceAtMost(460.dp)
            
            Surface(
                shape = RoundedCornerShape(if (isDefaultNoteDialog) 6.dp else 16.dp),
                color = noteDialogBg,
                border = noteDialogBorder,
                shadowElevation = if (isDefaultNoteDialog) 8.dp else 14.dp,
                modifier = Modifier
                    .width(dialogWidth)
                    .height(165.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (hasNote) "NOTU DÜZENLE" else "NOT EKLE",
                        color = noteTitleColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        letterSpacing = 0.8.sp
                    )
                    
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    androidx.compose.foundation.text.BasicTextField(
                        value = currentNoteText,
                        onValueChange = { currentNoteText = it },
                        textStyle = TextStyle(color = noteBodyColor, fontSize = 15.sp),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(Color.White),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        decorationBox = { innerTextField ->
                            Box {
                                if (currentNoteText.isEmpty()) {
                                    Text(
                                        text = "Notunuzu buraya yazın...",
                                        color = noteHintColor,
                                        fontSize = 15.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val haptic = LocalHapticFeedback.current
                        val view = LocalView.current

                        if (hasNote) {
                            TextButton(
                                onClick = {
                                    com.example.util.AppHaptics.performClick(view, haptic)
                                    try { keyboardController?.hide() } catch (_: Exception) {}
                                    showDeleteNoteConfirmDialog = true
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                modifier = Modifier.testTag("selection_note_delete_btn")
                            ) {
                                Text("SİL", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else {
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        
                        Row(
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = {
                                    com.example.util.AppHaptics.performClick(view, haptic)
                                    try { keyboardController?.hide() } catch (_: Exception) {}
                                    showNoteDialog = false
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("İPTAL", color = noteCancelColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            TextButton(
                                onClick = {
                                    com.example.util.AppHaptics.performClick(view, haptic)
                                    try { keyboardController?.hide() } catch (_: Exception) {}
                                    val noteVal = currentNoteText.trim()
                                    updateAnnotation { it.copy(note = if (noteVal.isNotBlank()) noteVal else null) }
                                    showNoteDialog = false
                                    onClearSelection()
                                },
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("KAYDET", color = noteSaveColor, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    if (visible && showDeleteNoteConfirmDialog) {
        AppConfirmationDialog(
            title = "Notu Sil",
            message = "Bu seçime eklediğiniz kişisel not silinsin mi?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            isDestructive = true,
            themeColor = MaterialTheme.colorScheme.primary,
            onConfirm = {
                showDeleteNoteConfirmDialog = false
                updateAnnotation { it.copy(note = null) }
                showNoteDialog = false
                onClearSelection()
            },
            onDismiss = { showDeleteNoteConfirmDialog = false }
        )
    }
}