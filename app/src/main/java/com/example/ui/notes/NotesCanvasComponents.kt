package com.example.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.quickaccess.OverlaySurfaceStyle
import com.example.ui.theme.LocalTurkishFontFamily

/**
 * Okuma sayfası .filterBackground(...) katmanının üzerine şeffaf olarak
 * Xiaomi Notlar #E2E2E2 nokta dokusunu çizer (göz koruma filtresi uyumlu).
 */
fun Modifier.notesDotGridOverlay(
    dotSpacingDp: Dp = 22.dp,
    dotColor: Color = Color(0xFFE2E2E2)
): Modifier = this.drawBehind {
    val spacing = dotSpacingDp.toPx()
    if (spacing <= 1f) return@drawBehind
    val radius = 0.68.dp.toPx()
    var y = spacing * 0.65f
    while (y < size.height) {
        var x = spacing * 0.55f
        while (x < size.width) {
            drawCircle(
                color = dotColor,
                radius = radius,
                center = Offset(x, y)
            )
            x += spacing
        }
        y += spacing
    }
}

internal data class SideMenuNotesPalette(
    val surfaceBg: Color,
    val surfaceBorder: BorderStroke?,
    val contentColor: Color,
    val dividerColor: Color,
    val useGlassSheen: Boolean
)

internal fun resolveSideMenuNotesPalette(style: OverlaySurfaceStyle): SideMenuNotesPalette = when (style) {
    OverlaySurfaceStyle.MATTE_DARK -> SideMenuNotesPalette(
        surfaceBg = Color(0xFF121214),
        surfaceBorder = null,
        contentColor = Color(0xFFF4F4F5),
        dividerColor = Color.White.copy(alpha = 0.14f),
        useGlassSheen = false
    )
    OverlaySurfaceStyle.MATTE_LIGHT -> SideMenuNotesPalette(
        surfaceBg = Color.White,
        surfaceBorder = BorderStroke(0.8.dp, Color(0xFFE2E8F0)),
        contentColor = Color(0xFF0F172A),
        dividerColor = Color(0xFFE2E8F0),
        useGlassSheen = false
    )
    OverlaySurfaceStyle.FROSTED_LIGHT -> SideMenuNotesPalette(
        surfaceBg = Color(0xFFF8FAFC).copy(alpha = 0.85f),
        surfaceBorder = BorderStroke(0.8.dp, Color(0xFFCBD5E1).copy(alpha = 0.70f)),
        contentColor = Color(0xFF0F172A),
        dividerColor = Color(0xFF0F172A).copy(alpha = 0.12f),
        useGlassSheen = false
    )
    OverlaySurfaceStyle.FULL_GLASS -> SideMenuNotesPalette(
        surfaceBg = Color(0xFF0F172A).copy(alpha = 0.30f),
        surfaceBorder = BorderStroke(1.dp, Color.White.copy(alpha = 0.52f)),
        contentColor = Color.White,
        dividerColor = Color.White.copy(alpha = 0.28f),
        useGlassSheen = true
    )
    OverlaySurfaceStyle.FROSTED_DARK -> SideMenuNotesPalette(
        surfaceBg = Color(0xFF0F172A).copy(alpha = 0.82f),
        surfaceBorder = null,
        contentColor = Color.White,
        dividerColor = Color.White.copy(alpha = 0.18f),
        useGlassSheen = false
    )
}

@Composable
fun NotesTitleAndMetaHeader(
    title: String,
    metaLine: String,
    themeColor: Color,
    sideMenuStyle: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    showAddPills: Boolean = true,
    cornerRadius: Dp = 5.dp,
    onTitleChange: (String) -> Unit,
    onAddHeadingBlock: () -> Unit,
    onAddTextBlock: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        BasicTextField(
            value = title,
            onValueChange = onTitleChange,
            textStyle = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A)
            ),
            cursorBrush = SolidColor(themeColor),
            singleLine = false,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("notes_header_title_input"),
            decorationBox = { innerTextField ->
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (title.isEmpty()) {
                        Text(
                            text = "Başlık",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFCBD5E1)
                            )
                        )
                    }
                    innerTextField()
                }
            }
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = metaLine,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 12.sp,
                    color = Color(0xFF94A3B8)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = if (showAddPills) 8.dp else 0.dp)
                    .testTag("notes_header_meta_line")
            )
            if (showAddPills) {
                val palette = resolveSideMenuNotesPalette(sideMenuStyle)
                Surface(
                    shape = RoundedCornerShape(cornerRadius),
                    color = palette.surfaceBg,
                    border = palette.surfaceBorder,
                    shadowElevation = 0.dp
                ) {
                Row(
                    modifier = Modifier.then(
                        if (palette.useGlassSheen) {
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
                    ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    SideMenuBarTextAction(
                        label = "+ Başlık",
                        themeColor = themeColor,
                        textColor = palette.contentColor,
                        onClick = onAddHeadingBlock,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("notes_add_heading_pill")
                    )
                    Box(
                        modifier = Modifier
                            .width(0.75.dp)
                            .height(14.dp)
                            .background(palette.dividerColor)
                    )
                    SideMenuBarTextAction(
                        label = "+ Not",
                        themeColor = themeColor,
                        textColor = palette.contentColor,
                        onClick = onAddTextBlock,
                        modifier = Modifier
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("notes_add_text_pill")
                    )
                    }
                }
            }
        }
    }
}

@Composable
private fun SideMenuBarTextAction(
    label: String,
    themeColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = themeColor),
                onClick = onClick
            )
            .then(modifier),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun NotesRichTextVisualTransformation(block: NoteBlock.TextBlock): VisualTransformation {
    return remember(
        block.spans,
        block.blockBold,
        block.blockItalic,
        block.blockUnderline,
        block.blockStrike,
        block.blockTextColorHex,
        block.blockHighlightHex
    ) {
        VisualTransformation { text ->
            val annotated = buildRichAnnotatedString(text.text, block)
            TransformedText(annotated, OffsetMapping.Identity)
        }
    }
}

internal fun buildRichAnnotatedString(rawText: String, block: NoteBlock.TextBlock): AnnotatedString {
    return buildAnnotatedString {
        append(rawText)
        val deco = buildList {
            if (block.blockUnderline) add(TextDecoration.Underline)
            if (block.blockStrike) add(TextDecoration.LineThrough)
        }
        if (block.blockBold || block.blockItalic || deco.isNotEmpty() || block.blockTextColorHex != null || block.blockHighlightHex != null) {
            addStyle(
                SpanStyle(
                    fontWeight = if (block.blockBold) FontWeight.Bold else null,
                    fontStyle = if (block.blockItalic) FontStyle.Italic else null,
                    textDecoration = if (deco.isNotEmpty()) TextDecoration.combine(deco) else null,
                    color = block.blockTextColorHex?.let { parseHexColorOrDefault(it, Color(0xFF1E293B)) } ?: Color.Unspecified,
                    background = block.blockHighlightHex?.let { parseHexColorOrDefault(it, Color.Transparent) } ?: Color.Unspecified
                ),
                0,
                rawText.length
            )
        }
        block.spans.forEach { span ->
            val s = span.start.coerceIn(0, rawText.length)
            val e = span.end.coerceIn(s, rawText.length)
            if (s < e) {
                val style = when (span.type) {
                    NoteSpanType.BOLD -> SpanStyle(fontWeight = FontWeight.Bold)
                    NoteSpanType.ITALIC -> SpanStyle(fontStyle = FontStyle.Italic)
                    NoteSpanType.UNDERLINE -> SpanStyle(textDecoration = TextDecoration.Underline)
                    NoteSpanType.STRIKE -> SpanStyle(textDecoration = TextDecoration.LineThrough)
                    NoteSpanType.COLOR -> SpanStyle(color = parseHexColorOrDefault(span.colorHex, Color(0xFF1E293B)))
                    NoteSpanType.HIGHLIGHT -> SpanStyle(background = parseHexColorOrDefault(span.colorHex, Color(0xFFFEF08A)))
                }
                addStyle(style, s, e)
            }
        }
    }
}

/**
 * Blok arası ekleme çubuğu: Kullanıcı iki blok arasına istediği medya/başlık/notu ekleyebilir.
 */
@Composable
fun NotesInsertBetweenBar(
    themeColor: Color,
    sideMenuStyle: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    cornerRadius: Dp = 5.dp,
    onInsertHeading: () -> Unit,
    onInsertText: () -> Unit,
    onInsertChecklist: () -> Unit,
    onInsertVoice: () -> Unit,
    onInsertImage: () -> Unit,
    onInsertDrawing: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = resolveSideMenuNotesPalette(sideMenuStyle)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = palette.surfaceBg,
        border = palette.surfaceBorder,
        shadowElevation = 0.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (palette.useGlassSheen) {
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
                .padding(horizontal = 2.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            InsertBarActionChip("Başlık", themeColor, palette.contentColor, onInsertHeading, Modifier.weight(1f))
            InsertBarActionChip("Not", themeColor, palette.contentColor, onInsertText, Modifier.weight(1f))
            InsertBarActionChip("Liste", themeColor, palette.contentColor, onInsertChecklist, Modifier.weight(1f))
            InsertBarActionChip("Ses", themeColor, palette.contentColor, onInsertVoice, Modifier.weight(1f))
            InsertBarActionChip("Görsel", themeColor, palette.contentColor, onInsertImage, Modifier.weight(1f))
            InsertBarActionChip("Çizim", themeColor, palette.contentColor, onInsertDrawing, Modifier.weight(1f))
        }
    }
}

@Composable
private fun InsertBarActionChip(
    label: String,
    themeColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = themeColor),
                onClick = onClick
            )
            .padding(vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = TextStyle(
                fontFamily = LocalTurkishFontFamily.current,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
                color = textColor
            ),
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
fun NotesBlockControlsRow(
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    canDelete: Boolean,
    isInsertMenuOpen: Boolean,
    themeColor: Color,
    sideMenuStyle: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    cornerRadius: Dp = 5.dp,
    onToggleInsertMenu: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = resolveSideMenuNotesPalette(sideMenuStyle)
    val isDarkSurface = sideMenuStyle == OverlaySurfaceStyle.MATTE_DARK ||
        sideMenuStyle == OverlaySurfaceStyle.FROSTED_DARK ||
        sideMenuStyle == OverlaySurfaceStyle.FULL_GLASS
    val iconColor = palette.contentColor.copy(alpha = 0.92f)
    val activePlusTint = if (isDarkSurface) {
        if (themeColor.luminance() < 0.35f) Color.White else themeColor
    } else {
        themeColor
    }
    val activePlusBg = if (isInsertMenuOpen) {
        if (isDarkSurface) Color.White.copy(alpha = 0.16f) else themeColor.copy(alpha = 0.12f)
    } else {
        Color.Transparent
    }
    val deleteColor = if (isDarkSurface) Color(0xFFF87171) else Color(0xFFEF4444)

    Surface(
        shape = RoundedCornerShape(cornerRadius),
        color = palette.surfaceBg,
        border = palette.surfaceBorder,
        shadowElevation = 0.dp,
        modifier = modifier.testTag("notes_block_floating_actions")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .height(28.dp)
                .then(
                    if (palette.useGlassSheen) {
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
        ) {
            SmallControlIcon(
                onClick = onToggleInsertMenu,
                contentDescription = "Araya Blok Ekle",
                backgroundColor = activePlusBg
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = null,
                    tint = if (isInsertMenuOpen) activePlusTint else iconColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            if (canMoveUp) {
                Box(
                    modifier = Modifier
                        .width(0.75.dp)
                        .height(13.dp)
                        .background(palette.dividerColor)
                )
                SmallControlIcon(onClick = onMoveUp, contentDescription = "Yukarı Taşı") {
                    Icon(Icons.Default.ArrowUpward, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
                }
            }
            if (canMoveDown) {
                Box(
                    modifier = Modifier
                        .width(0.75.dp)
                        .height(13.dp)
                        .background(palette.dividerColor)
                )
                SmallControlIcon(onClick = onMoveDown, contentDescription = "Aşağı Taşı") {
                    Icon(Icons.Default.ArrowDownward, contentDescription = null, tint = iconColor, modifier = Modifier.size(14.dp))
                }
            }
            if (canDelete) {
                Box(
                    modifier = Modifier
                        .width(0.75.dp)
                        .height(13.dp)
                        .background(palette.dividerColor)
                )
                SmallControlIcon(onClick = onDelete, contentDescription = "Bloğu Sil") {
                    Icon(Icons.Default.DeleteOutline, contentDescription = null, tint = deleteColor, modifier = Modifier.size(14.dp))
                }
            }
        }
    }
}

@Composable
private fun SmallControlIcon(
    onClick: () -> Unit,
    contentDescription: String,
    backgroundColor: Color = Color.Transparent,
    icon: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .width(30.dp)
            .height(28.dp)
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .semantics { this.contentDescription = contentDescription },
        contentAlignment = Alignment.Center
    ) {
        icon()
    }
}

/**
 * Xiaomi Notes Alt Araç Çubuğu:
 * #FFFFFF yüzey + 0.5.dp #F2F2F2 üst çizgi + 5 Xiaomi Stroke ikonu (Ses, Görsel, Çizim, Liste, T).
 */
@Composable
fun XiaomiNotesBottomToolbar(
    isRecordingAudio: Boolean,
    isFormatBarOpen: Boolean,
    themeColor: Color,
    surfaceStyle: OverlaySurfaceStyle = OverlaySurfaceStyle.FROSTED_DARK,
    cornerRadius: Dp = 5.dp,
    onToolClick: (NotesToolKind) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = resolveSideMenuNotesPalette(surfaceStyle)
    val isDarkSurface = surfaceStyle == OverlaySurfaceStyle.MATTE_DARK ||
        surfaceStyle == OverlaySurfaceStyle.FROSTED_DARK ||
        surfaceStyle == OverlaySurfaceStyle.FULL_GLASS
    val activeTint = if (isDarkSurface) {
        if (themeColor.luminance() < 0.35f) Color.White else themeColor
    } else {
        themeColor
    }
    val activeBg = if (isDarkSurface) {
        if (themeColor.luminance() < 0.35f) Color.White.copy(alpha = 0.18f) else themeColor.copy(alpha = 0.22f)
    } else {
        themeColor.copy(alpha = 0.12f)
    }
    val idleTint = if (isDarkSurface) palette.contentColor.copy(alpha = 0.92f) else Color(0xFF333333)
    val barShape = RoundedCornerShape(topStart = cornerRadius, topEnd = cornerRadius)

    Surface(
        shape = barShape,
        color = palette.surfaceBg,
        border = palette.surfaceBorder,
        shadowElevation = 0.dp,
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .imePadding()
            .testTag("xiaomi_notes_bottom_toolbar")
    ) {
        Column(
            modifier = Modifier.then(
                if (palette.useGlassSheen) {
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
        ) {
            if (palette.surfaceBorder == null) {
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = if (isDarkSurface) palette.dividerColor else Color(0xFFF2F2F2)
                )
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                NotesToolKind.toolbarTools.forEach { tool ->
                    val isSelected = (tool == NotesToolKind.VOICE && isRecordingAudio) ||
                        (tool == NotesToolKind.TEXT_FORMAT && isFormatBarOpen)
                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                when {
                                    tool == NotesToolKind.VOICE && isRecordingAudio ->
                                        if (isDarkSurface) XiaomiVoiceAmber.copy(alpha = 0.24f) else Color(0xFFFEF3C7)
                                    isSelected -> activeBg
                                    else -> Color.Transparent
                                }
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = activeTint),
                                onClick = { onToolClick(tool) }
                            )
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("notes_toolbar_${tool.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        XiaomiToolVectorIcon(
                            tool = tool,
                            isRecording = isRecordingAudio,
                            tint = when {
                                tool == NotesToolKind.VOICE && isRecordingAudio -> XiaomiVoiceAmber
                                isSelected -> activeTint
                                else -> idleTint
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun XiaomiToolVectorIcon(
    tool: NotesToolKind,
    isRecording: Boolean,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val strokeW = 1.9.dp.toPx()
        when (tool) {
            NotesToolKind.VOICE -> {
                if (isRecording) {
                    val s = w * 0.42f
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset((w - s) / 2f, (h - s) / 2f),
                        size = Size(s, s),
                        cornerRadius = CornerRadius(2.5.dp.toPx(), 2.5.dp.toPx())
                    )
                } else {
                    val heights = listOf(0.32f, 0.56f, 0.86f, 0.56f, 0.32f)
                    val xs = listOf(0.14f, 0.32f, 0.50f, 0.68f, 0.86f)
                    heights.forEachIndexed { idx, frac ->
                        val half = (h * frac) / 2f
                        val x = w * xs[idx]
                        drawLine(
                            color = tint,
                            start = Offset(x, h / 2f - half),
                            end = Offset(x, h / 2f + half),
                            strokeWidth = strokeW,
                            cap = StrokeCap.Round
                        )
                    }
                }
            }
            NotesToolKind.IMAGE -> {
                val pad = w * 0.12f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2f, h - pad * 2f),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    style = Stroke(width = strokeW)
                )
                drawCircle(
                    color = tint,
                    radius = 1.6.dp.toPx(),
                    center = Offset(w * 0.34f, h * 0.36f)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.15f, h * 0.78f)
                        quadraticTo(w * 0.36f, h * 0.48f, w * 0.62f, h * 0.84f)
                        moveTo(w * 0.54f, h * 0.72f)
                        quadraticTo(w * 0.72f, h * 0.48f, w * 0.86f, h * 0.74f)
                    },
                    color = tint,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            NotesToolKind.DRAWING -> {
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.14f, h * 0.74f)
                        cubicTo(w * 0.28f, h * 0.36f, w * 0.56f, h * 0.14f, w * 0.52f, h * 0.40f)
                        cubicTo(w * 0.48f, h * 0.64f, w * 0.34f, h * 0.74f, w * 0.58f, h * 0.60f)
                        cubicTo(w * 0.78f, h * 0.48f, w * 0.76f, h * 0.66f, w * 0.68f, h * 0.78f)
                        cubicTo(w * 0.62f, h * 0.88f, w * 0.80f, h * 0.84f, w * 0.88f, h * 0.80f)
                    },
                    color = tint,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            NotesToolKind.CHECKLIST -> {
                val pad = w * 0.14f
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(pad, pad),
                    size = Size(w - pad * 2f, h - pad * 2f),
                    cornerRadius = CornerRadius(4.5.dp.toPx(), 4.5.dp.toPx()),
                    style = Stroke(width = strokeW)
                )
                drawPath(
                    path = Path().apply {
                        moveTo(w * 0.34f, h * 0.52f)
                        lineTo(w * 0.46f, h * 0.65f)
                        lineTo(w * 0.68f, h * 0.38f)
                    },
                    color = tint,
                    style = Stroke(width = strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            NotesToolKind.TEXT_FORMAT,
            NotesToolKind.ADD_HEADING,
            NotesToolKind.ADD_NOTE -> {
                drawLine(
                    color = tint,
                    start = Offset(w * 0.18f, h * 0.22f),
                    end = Offset(w * 0.82f, h * 0.22f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.22f),
                    end = Offset(w * 0.50f, h * 0.82f),
                    strokeWidth = strokeW,
                    cap = StrokeCap.Round
                )
            }
        }
    }
}
