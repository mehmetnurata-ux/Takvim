@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CropLandscape
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.BaselineShift
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.colorstudio.BottomDrawerShell
import com.example.ui.theme.LocalTurkishFontFamily

private val DefaultHighlightHex = "#FEF08A"

enum class NotesFormatDrawerTab(val key: String, val label: String, val tag: String) {
    HEADING("heading", "Başlık", "format_tab_heading"),
    TEXT("text", "Yazı", "format_tab_text"),
    FON("fon", "Fon", "format_tab_fon"),
    FONT("font", "Font", "format_tab_font"),
    COLOR("color", "Renk", "format_tab_color")
}

data class NotesFormatPanelState(
    val focusedTextBlock: NoteBlock.TextBlock?,
    val targetHeadingBlock: NoteBlock.HeadingBlock?,
    val isHeadingFocused: Boolean,
    val activeHeadingLevel: Int,
    val activeAlign: NoteTextAlign,
    val activeIndentLevel: Int,
    val isQuoteActive: Boolean
)

data class HeadingFonPatch(
    val showBg: Boolean? = null,
    val bgShape: NoteHeadingBgShape? = null,
    val bgCorner: NoteHeadingBgCorner? = null,
    val bgStrength: NoteHeadingBgStrength? = null,
    val showLine: Boolean? = null,
    val lineStyle: NoteHeadingLineStyle? = null,
    val waveSide: NoteHeadingWaveSide? = null,
    val lineThickness: NoteHeadingLineThickness? = null,
    val showLeftBar: Boolean? = null
)

class NotesFormatPanelCallbacks(
    val onToggleBold: () -> Unit,
    val onToggleItalic: () -> Unit,
    val onToggleUnderline: () -> Unit,
    val onToggleStrike: () -> Unit,
    val onApplyTextColor: (String?) -> Unit,
    val onApplyHighlight: (String?) -> Unit,
    val onApplyHeadingAccent: (String?) -> Unit,
    val onApplyHeadingLineColor: (String?) -> Unit,
    val onApplyHeadingTextColor: (String?) -> Unit,
    val onApplyHeadingFont: (String?) -> Unit,
    val onApplyTextFont: (String?) -> Unit,
    val onUpdateHeadingFon: (HeadingFonPatch) -> Unit,
    val onSelectHeadingAlign: (NoteTextAlign) -> Unit,
    val onAddHeading: () -> Unit,
    val onToggleListStyle: (NoteListStyle) -> Unit,
    val onSelectAlign: (NoteTextAlign) -> Unit,
    val onToggleQuote: () -> Unit,
    val onInsertDivider: () -> Unit,
    val onChangeIndent: (Int) -> Unit,
    val onSelectHeadingLevel: (Int) -> Unit,
    val onClose: () -> Unit
)

@Composable
fun androidx.compose.foundation.layout.BoxScope.XiaomiTextFormatPanel(
    isOpen: Boolean,
    state: NotesFormatPanelState,
    themeColor: Color,
    isNavBarVisible: Boolean,
    navBarHeightDp: androidx.compose.ui.unit.Dp = 54.dp,
    callbacks: NotesFormatPanelCallbacks,
    modifier: Modifier = Modifier
) {
    var activeTabId by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf<String?>(NotesFormatDrawerTab.HEADING.key)
    }
    var colorTargetId by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf("baslik")
    }
    var fontTargetId by androidx.compose.runtime.remember {
        androidx.compose.runtime.mutableStateOf("baslik")
    }

    val fontFamily = LocalTurkishFontFamily.current
    val drawerTabs = androidx.compose.runtime.remember {
        listOf(
            com.example.ui.colorstudio.DrawerTabItem(id = NotesFormatDrawerTab.HEADING.key, label = "Başlık", weight = 1f),
            com.example.ui.colorstudio.DrawerTabItem(id = NotesFormatDrawerTab.TEXT.key, label = "Yazı", weight = 1f),
            com.example.ui.colorstudio.DrawerTabItem(id = NotesFormatDrawerTab.FON.key, label = "Fon", weight = 1f),
            com.example.ui.colorstudio.DrawerTabItem(id = NotesFormatDrawerTab.FONT.key, label = "Font", weight = 1f),
            com.example.ui.colorstudio.DrawerTabItem(id = NotesFormatDrawerTab.COLOR.key, label = "Renk", weight = 1f)
        )
    }

    BottomDrawerShell(
        activeTabId = if (isOpen) (activeTabId ?: NotesFormatDrawerTab.HEADING.key) else null,
        tabs = drawerTabs,
        onSelectTab = { activeTabId = it },
        onClose = callbacks.onClose,
        themeColor = themeColor,
        drawerStyle = "mat_acik",
        isNavBarVisible = isNavBarVisible,
        navBarHeightDp = navBarHeightDp,
        minContentHeight = 186.dp,
        maxContentHeight = 186.dp,
        fontFamily = fontFamily,
        modifier = modifier.testTag("xiaomi_text_format_panel")
    ) { renderedTabId, palette ->
        when (renderedTabId) {
            NotesFormatDrawerTab.HEADING.key -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = 2.dp,
                            bottom = com.example.ui.colorstudio.LocalDrawerBottomPadding.current
                        )
                ) {
                    FormatHeadingTabContent(
                        state = state,
                        themeColor = themeColor,
                        palette = palette,
                        callbacks = callbacks
                    )
                }
            }

            NotesFormatDrawerTab.TEXT.key -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = 2.dp,
                            bottom = com.example.ui.colorstudio.LocalDrawerBottomPadding.current
                        )
                ) {
                    FormatTextTabContent(
                        state = state,
                        themeColor = themeColor,
                        palette = palette,
                        callbacks = callbacks
                    )
                }
            }

            NotesFormatDrawerTab.FON.key -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            top = 2.dp,
                            bottom = com.example.ui.colorstudio.LocalDrawerBottomPadding.current
                        )
                ) {
                    FormatFonTabContent(
                        targetHeading = state.targetHeadingBlock,
                        themeColor = themeColor,
                        palette = palette,
                        onUpdateFon = callbacks.onUpdateHeadingFon
                    )
                }
            }

            NotesFormatDrawerTab.FONT.key -> {
                val activeFontId = if (fontTargetId == "baslik") {
                    state.targetHeadingBlock?.fontId ?: com.example.ui.fontstudio.StudioFontCatalog.DEFAULT_FONT_ID
                } else {
                    state.focusedTextBlock?.fontId ?: com.example.ui.fontstudio.StudioFontCatalog.DEFAULT_FONT_ID
                }
                val previewSample = if (fontTargetId == "baslik") {
                    state.targetHeadingBlock?.text.orEmpty()
                } else {
                    state.focusedTextBlock?.text.orEmpty()
                }
                val previewBold = if (fontTargetId == "baslik") true else (state.focusedTextBlock?.blockBold == true)

                com.example.ui.fontstudio.FontTabDrawerContent(
                    themeColor = themeColor,
                    palette = palette,
                    selectedFontId = activeFontId,
                    targetOptions = listOf(
                        com.example.ui.colorstudio.ColorTargetOption("baslik", "Başlık"),
                        com.example.ui.colorstudio.ColorTargetOption("yazi", "Yazı")
                    ),
                    selectedTargetId = fontTargetId,
                    onSelectTarget = { fontTargetId = it },
                    previewText = previewSample,
                    isBold = previewBold,
                    uiFontFamily = fontFamily,
                    onFontSelected = { option ->
                        val nextId = if (option.id == com.example.ui.fontstudio.StudioFontCatalog.DEFAULT_FONT_ID) null else option.id
                        if (fontTargetId == "baslik") {
                            callbacks.onApplyHeadingFont(nextId)
                        } else {
                            callbacks.onApplyTextFont(nextId)
                        }
                    },
                    onReset = {
                        if (fontTargetId == "baslik") {
                            callbacks.onApplyHeadingFont(null)
                        } else {
                            callbacks.onApplyTextFont(null)
                        }
                    }
                )
            }

            NotesFormatDrawerTab.COLOR.key -> {
                val activeColor = when (colorTargetId) {
                    "baslik" -> parseHexColorOrDefault(state.targetHeadingBlock?.textColorHex, Color(0xFF0F172A))
                    "yazi" -> parseHexColorOrDefault(state.focusedTextBlock?.blockTextColorHex, Color(0xFF1E293B))
                    "fon" -> parseHexColorOrDefault(state.targetHeadingBlock?.accentColorHex, themeColor)
                    "cizgi" -> parseHexColorOrDefault(
                        state.targetHeadingBlock?.lineColorHex ?: state.targetHeadingBlock?.accentColorHex,
                        themeColor
                    )
                    else -> parseHexColorOrDefault(
                        state.focusedTextBlock?.blockHighlightHex,
                        parseHexColorOrDefault(DefaultHighlightHex, Color.Yellow)
                    )
                }

                com.example.ui.colorstudio.ColorTabDrawerContent(
                    themeColor = themeColor,
                    palette = palette,
                    activeColor = activeColor,
                    targetOptions = listOf(
                        com.example.ui.colorstudio.ColorTargetOption("baslik", "Başlık"),
                        com.example.ui.colorstudio.ColorTargetOption("yazi", "Yazı"),
                        com.example.ui.colorstudio.ColorTargetOption("fon", "Fon"),
                        com.example.ui.colorstudio.ColorTargetOption("cizgi", "Çizgi"),
                        com.example.ui.colorstudio.ColorTargetOption("vurgu", "Vurgu")
                    ),
                    selectedTargetId = colorTargetId,
                    onSelectTarget = { colorTargetId = it },
                    equalWidthTargets = false,
                    cubeHeight = 28.dp,
                    includeTransparentOptions = false,
                    showPaletteName = true,
                    showHexAndRgbInputs = true,
                    fontFamily = fontFamily,
                    onColorSelected = { col ->
                        val hex = com.example.ui.colorstudio.serbestColorToHex(col)
                        when (colorTargetId) {
                            "baslik" -> callbacks.onApplyHeadingTextColor(hex)
                            "yazi" -> callbacks.onApplyTextColor(hex)
                            "fon" -> callbacks.onApplyHeadingAccent(hex)
                            "cizgi" -> callbacks.onApplyHeadingLineColor(hex)
                            "vurgu" -> callbacks.onApplyHighlight(hex)
                        }
                    },
                    onReset = {
                        when (colorTargetId) {
                            "baslik" -> callbacks.onApplyHeadingTextColor(null)
                            "yazi" -> callbacks.onApplyTextColor(null)
                            "fon" -> callbacks.onApplyHeadingAccent(null)
                            "cizgi" -> callbacks.onApplyHeadingLineColor(null)
                            "vurgu" -> callbacks.onApplyHighlight(null)
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun FormatHeadingTabContent(
    state: NotesFormatPanelState,
    themeColor: Color,
    palette: com.example.ui.colorstudio.DrawerPalette,
    callbacks: NotesFormatPanelCallbacks
) {
    val fontFamily = LocalTurkishFontFamily.current
    val targetHeading = state.targetHeadingBlock
    val currentLevel = targetHeading?.level ?: state.activeHeadingLevel
    val currentAlign = targetHeading?.align ?: state.activeAlign

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Başlık Seviyesi",
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.secondaryTextColor
                        )
                    )
                    Surface(
                        onClick = callbacks.onAddHeading,
                        shape = RoundedCornerShape(6.dp),
                        color = themeColor,
                        modifier = Modifier.testTag("format_quick_add_heading_btn")
                    ) {
                        Text(
                            text = "+ Başlık Ekle",
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    listOf(1 to "H1 Büyük", 2 to "H2 Orta", 3 to "H3 Küçük").forEach { (level, label) ->
                        val isActive = targetHeading != null && currentLevel == level
                        val tag = when (level) {
                            1 -> "format_heading_btn"
                            2 -> "format_h2_btn"
                            else -> "format_h3_btn"
                        }
                        Surface(
                            onClick = { callbacks.onSelectHeadingLevel(level) },
                            shape = RoundedCornerShape(7.dp),
                            color = if (isActive) palette.selectedBtnBg else palette.neutralBtnBg,
                            border = BorderStroke(
                                1.dp,
                                if (isActive) palette.selectedBtnBorder else palette.neutralBtnBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag(tag)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) palette.selectedBtnText else palette.neutralBtnText
                                    ),
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Başlık Hizalama",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.secondaryTextColor
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NoteTextAlign.entries.forEach { align ->
                        val isActive = currentAlign == align
                        Surface(
                            onClick = { callbacks.onSelectHeadingAlign(align) },
                            shape = RoundedCornerShape(7.dp),
                            color = if (isActive) palette.selectedBtnBg else palette.neutralBtnBg,
                            border = BorderStroke(
                                1.dp,
                                if (isActive) palette.selectedBtnBorder else palette.neutralBtnBorder
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .testTag("format_heading_align_${align.key}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = align.label,
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) palette.selectedBtnText else palette.neutralBtnText
                                    ),
                                    maxLines = 1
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
private fun FormatTextTabContent(
    state: NotesFormatPanelState,
    themeColor: Color,
    palette: com.example.ui.colorstudio.DrawerPalette,
    callbacks: NotesFormatPanelCallbacks
) {
    val activeInk = themeColor
    val idleInk = Color(0xFF2C2C2C)
    val disabledInk = Color(0xFFBBBBBB)
    val focusedTextBlock = state.focusedTextBlock
    val hasHighlight = !focusedTextBlock?.blockHighlightHex.isNullOrBlank()
    val fontFamily = LocalTurkishFontFamily.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Grup 1: Yazı Biçimleri
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Yazı Stili",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.secondaryTextColor
                    ),
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.blockBold == true,
                        themeColor = themeColor,
                        onClick = callbacks.onToggleBold,
                        tag = "format_bold_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "B",
                            style = TextStyle(
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (focusedTextBlock?.blockBold == true) activeInk else idleInk
                            )
                        )
                    }

                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.blockItalic == true,
                        themeColor = themeColor,
                        onClick = callbacks.onToggleItalic,
                        tag = "format_italic_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (focusedTextBlock?.blockItalic == true) activeInk else idleInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.75.dp.toPx()
                            drawLine(c, Offset(w * 0.36f, h * 0.16f), Offset(w * 0.78f, h * 0.16f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.58f, h * 0.16f), Offset(w * 0.42f, h * 0.84f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.22f, h * 0.84f), Offset(w * 0.64f, h * 0.84f), sw, StrokeCap.Round)
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.blockUnderline == true,
                        themeColor = themeColor,
                        onClick = callbacks.onToggleUnderline,
                        tag = "format_underline_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "U",
                            style = TextStyle(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.Underline,
                                color = if (focusedTextBlock?.blockUnderline == true) activeInk else idleInk
                            )
                        )
                    }

                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.blockStrike == true,
                        themeColor = themeColor,
                        onClick = callbacks.onToggleStrike,
                        tag = "format_strike_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "S",
                            style = TextStyle(
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Medium,
                                textDecoration = TextDecoration.LineThrough,
                                color = if (focusedTextBlock?.blockStrike == true) activeInk else idleInk
                            )
                        )
                    }

                    XiaomiFormatIconButton(
                        isActive = hasHighlight,
                        themeColor = themeColor,
                        onClick = {
                            callbacks.onApplyHighlight(if (hasHighlight) null else DefaultHighlightHex)
                        },
                        tag = "format_highlighter_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (hasHighlight) activeInk else idleInk
                        Canvas(modifier = Modifier.size(19.dp)) {
                            val w = size.width
                            val h = size.height
                            rotate(degrees = 14f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                                val st = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.25f, h * 0.14f)
                                        lineTo(w * 0.25f, h * 0.50f)
                                        quadraticTo(w * 0.25f, h * 0.58f, w * 0.34f, h * 0.58f)
                                        lineTo(w * 0.66f, h * 0.58f)
                                        quadraticTo(w * 0.75f, h * 0.58f, w * 0.75f, h * 0.50f)
                                        lineTo(w * 0.75f, h * 0.14f)
                                    },
                                    color = c,
                                    style = st
                                )
                                drawLine(
                                    color = c,
                                    start = Offset(w * 0.38f, h * 0.36f),
                                    end = Offset(w * 0.62f, h * 0.36f),
                                    strokeWidth = 1.5.dp.toPx(),
                                    cap = StrokeCap.Round
                                )
                                drawPath(
                                    path = Path().apply {
                                        moveTo(w * 0.36f, h * 0.58f)
                                        lineTo(w * 0.64f, h * 0.58f)
                                        lineTo(w * 0.58f, h * 0.84f)
                                        lineTo(w * 0.36f, h * 0.80f)
                                        close()
                                    },
                                    color = if (hasHighlight) parseHexColorOrDefault(focusedTextBlock?.blockHighlightHex, c) else c,
                                    style = Fill
                                )
                            }
                        }
                    }
                }
            }
        }

        // Grup 2: Liste, Alıntı, Ayırıcı, Hizalama ve Girinti
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Paragraf, Liste & Hizalama",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.secondaryTextColor
                    ),
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.listStyle == NoteListStyle.BULLET,
                        themeColor = themeColor,
                        onClick = { callbacks.onToggleListStyle(NoteListStyle.BULLET) },
                        tag = "format_bullet_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (focusedTextBlock?.listStyle == NoteListStyle.BULLET) activeInk else idleInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            listOf(0.24f, 0.50f, 0.76f).forEach { y ->
                                drawCircle(c, radius = 1.3.dp.toPx(), center = Offset(w * 0.16f, h * y))
                                drawLine(c, Offset(w * 0.34f, h * y), Offset(w * 0.90f, h * y), sw, StrokeCap.Round)
                            }
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = focusedTextBlock?.listStyle == NoteListStyle.NUMBERED,
                        themeColor = themeColor,
                        onClick = { callbacks.onToggleListStyle(NoteListStyle.NUMBERED) },
                        tag = "format_numbered_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (focusedTextBlock?.listStyle == NoteListStyle.NUMBERED) activeInk else idleInk
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("1", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                                Text("2", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                                Text("3", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                            }
                            Canvas(modifier = Modifier.padding(start = 2.dp).size(width = 10.dp, height = 15.dp)) {
                                val sw = 1.55.dp.toPx()
                                listOf(0.22f, 0.50f, 0.78f).forEach { y ->
                                    drawLine(c, Offset(0f, size.height * y), Offset(size.width, size.height * y), sw, StrokeCap.Round)
                                }
                            }
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = false,
                        themeColor = themeColor,
                        onClick = callbacks.onInsertDivider,
                        tag = "format_divider_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val dash = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.2.dp.toPx()), 0f)
                            drawLine(idleInk, Offset(w * 0.12f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), 1.55.dp.toPx(), StrokeCap.Round, pathEffect = dash)
                            drawLine(idleInk, Offset(w * 0.12f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), 1.7.dp.toPx(), StrokeCap.Round)
                            drawLine(idleInk, Offset(w * 0.12f, h * 0.76f), Offset(w * 0.88f, h * 0.76f), 1.55.dp.toPx(), StrokeCap.Round, pathEffect = dash)
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = state.isQuoteActive,
                        themeColor = themeColor,
                        onClick = callbacks.onToggleQuote,
                        tag = "format_quote_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.isQuoteActive) activeInk else idleInk
                        Text(
                            text = "“",
                            style = TextStyle(
                                fontSize = 25.sp,
                                lineHeight = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = c
                            ),
                            modifier = Modifier.padding(top = 5.dp)
                        )
                    }

                    FormatGroupDivider()

                    XiaomiFormatIconButton(
                        isActive = state.activeAlign == NoteTextAlign.LEFT,
                        themeColor = themeColor,
                        onClick = { callbacks.onSelectAlign(NoteTextAlign.LEFT) },
                        tag = "format_align_left_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.activeAlign == NoteTextAlign.LEFT) activeInk else idleInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.10f, h * 0.76f), Offset(w * 0.52f, h * 0.76f), sw, StrokeCap.Round)
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = state.activeAlign == NoteTextAlign.CENTER,
                        themeColor = themeColor,
                        onClick = { callbacks.onSelectAlign(NoteTextAlign.CENTER) },
                        tag = "format_align_center_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.activeAlign == NoteTextAlign.CENTER) activeInk else idleInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.34f, h * 0.76f), Offset(w * 0.66f, h * 0.76f), sw, StrokeCap.Round)
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = state.activeAlign == NoteTextAlign.RIGHT,
                        themeColor = themeColor,
                        onClick = { callbacks.onSelectAlign(NoteTextAlign.RIGHT) },
                        tag = "format_align_right_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.activeAlign == NoteTextAlign.RIGHT) activeInk else idleInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), sw, StrokeCap.Round)
                            drawLine(c, Offset(w * 0.48f, h * 0.76f), Offset(w * 0.90f, h * 0.76f), sw, StrokeCap.Round)
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = false,
                        enabled = state.activeIndentLevel < 4,
                        themeColor = themeColor,
                        onClick = { callbacks.onChangeIndent(+1) },
                        tag = "format_indent_inc_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.activeIndentLevel < 4) idleInk else disabledInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.08f, h * 0.34f)
                                    lineTo(w * 0.28f, h * 0.50f)
                                    lineTo(w * 0.08f, h * 0.66f)
                                    close()
                                },
                                color = c,
                                style = Fill
                            )
                            listOf(0.24f, 0.50f, 0.76f).forEach { y ->
                                drawLine(c, Offset(w * 0.38f, h * y), Offset(w * 0.92f, h * y), sw, StrokeCap.Round)
                            }
                        }
                    }

                    XiaomiFormatIconButton(
                        isActive = false,
                        enabled = state.activeIndentLevel > 0,
                        themeColor = themeColor,
                        onClick = { callbacks.onChangeIndent(-1) },
                        tag = "format_indent_dec_btn",
                        modifier = Modifier.weight(1f)
                    ) {
                        val c = if (state.activeIndentLevel > 0) idleInk else disabledInk
                        Canvas(modifier = Modifier.size(18.dp)) {
                            val w = size.width
                            val h = size.height
                            val sw = 1.6.dp.toPx()
                            listOf(0.24f, 0.50f, 0.76f).forEach { y ->
                                drawLine(c, Offset(w * 0.08f, h * y), Offset(w * 0.62f, h * y), sw, StrokeCap.Round)
                            }
                            drawPath(
                                path = Path().apply {
                                    moveTo(w * 0.92f, h * 0.34f)
                                    lineTo(w * 0.72f, h * 0.50f)
                                    lineTo(w * 0.92f, h * 0.66f)
                                    close()
                                },
                                color = c,
                                style = Fill
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatFonTabContent(
    targetHeading: NoteBlock.HeadingBlock?,
    themeColor: Color,
    palette: com.example.ui.colorstudio.DrawerPalette,
    onUpdateFon: (HeadingFonPatch) -> Unit
) {
    val fontFamily = LocalTurkishFontFamily.current
    var subMode by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf("fon") }

    val showBg = targetHeading?.showBg ?: true
    val currentShape = (targetHeading?.bgShape ?: NoteHeadingBgShape.GRADIENT).let {
        if (it == NoteHeadingBgShape.UNDERLINE || it == NoteHeadingBgShape.NONE) NoteHeadingBgShape.GRADIENT else it
    }
    val currentCorner = targetHeading?.bgCorner ?: NoteHeadingBgCorner.SOFT
    val currentStrength = targetHeading?.bgStrength ?: NoteHeadingBgStrength.MEDIUM
    val showLine = targetHeading?.showLine ?: false
    val currentLineStyle = targetHeading?.lineStyle ?: NoteHeadingLineStyle.SOLID
    val currentWaveSide = targetHeading?.waveSide ?: NoteHeadingWaveSide.RIGHT
    val currentThickness = targetHeading?.lineThickness ?: NoteHeadingLineThickness.MEDIUM
    val currentLeftBar = targetHeading?.showLeftBar ?: true
    val isCurrentActive = if (subMode == "fon") showBg else showLine

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Üst Satır: [Açık/Kapalı] + [Fon] [Çizgi] + [Yan Çizgi]
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = {
                    if (subMode == "fon") {
                        onUpdateFon(HeadingFonPatch(showBg = !showBg))
                    } else {
                        onUpdateFon(HeadingFonPatch(showLine = !showLine))
                    }
                },
                shape = RoundedCornerShape(7.dp),
                color = if (isCurrentActive) Color(0xFF16A34A) else palette.neutralBtnBg,
                border = BorderStroke(
                    1.dp,
                    if (isCurrentActive) Color(0xFF15803D) else palette.neutralBtnBorder
                ),
                modifier = Modifier
                    .weight(0.95f)
                    .height(32.dp)
                    .testTag("fon_master_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(if (isCurrentActive) Color.White else Color(0xFF94A3B8))
                    )
                    Text(
                        text = if (isCurrentActive) "Açık" else "Kapalı",
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCurrentActive) Color.White else palette.neutralBtnText
                        ),
                        maxLines = 1
                    )
                }
            }

            listOf("fon" to "Fon", "cizgi" to "Çizgi").forEach { (id, label) ->
                val isSel = subMode == id
                Surface(
                    onClick = { subMode = id },
                    shape = RoundedCornerShape(7.dp),
                    color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                    ),
                    modifier = Modifier
                        .weight(0.9f)
                        .height(32.dp)
                        .testTag("fon_submode_$id")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = label,
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                            ),
                            maxLines = 1
                        )
                    }
                }
            }

            Surface(
                onClick = { onUpdateFon(HeadingFonPatch(showLeftBar = !currentLeftBar)) },
                shape = RoundedCornerShape(7.dp),
                color = if (currentLeftBar) palette.selectedBtnBg else palette.neutralBtnBg,
                border = BorderStroke(
                    1.dp,
                    if (currentLeftBar) palette.selectedBtnBorder else palette.neutralBtnBorder
                ),
                modifier = Modifier
                    .weight(1.05f)
                    .height(32.dp)
                    .testTag("fon_leftbar_toggle")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                    modifier = Modifier.padding(horizontal = 4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(if (currentLeftBar) themeColor else Color(0xFF94A3B8))
                    )
                    Text(
                        text = "Yan Çizgi",
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (currentLeftBar) palette.selectedBtnText else palette.neutralBtnText
                        ),
                        maxLines = 1
                    )
                }
            }
        }

        // Alt Kart: Başlık & Yazı sekmeleriyle aynı kart çerçevesinde simetrik 2 satır
        Surface(
            shape = RoundedCornerShape(9.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 9.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (subMode == "fon") {
                    val bgShapes = listOf(
                        NoteHeadingBgShape.GRADIENT,
                        NoteHeadingBgShape.SOLID,
                        NoteHeadingBgShape.CAPSULE
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Fon Şekli",
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.secondaryTextColor
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            bgShapes.forEach { shape ->
                                val isSel = showBg && currentShape == shape
                                Surface(
                                    onClick = { onUpdateFon(HeadingFonPatch(showBg = true, bgShape = shape)) },
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp)
                                        .testTag("fon_shape_${shape.key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = shape.label,
                                            style = TextStyle(
                                                fontFamily = fontFamily,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Köşe",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.secondaryTextColor
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "Yoğunluk",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.secondaryTextColor
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NoteHeadingBgCorner.entries.forEach { corner ->
                                    val isSel = showBg && currentCorner == corner
                                    Surface(
                                        onClick = { onUpdateFon(HeadingFonPatch(showBg = true, bgCorner = corner)) },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .testTag("fon_corner_${corner.key}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = corner.label,
                                                style = TextStyle(
                                                    fontFamily = fontFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NoteHeadingBgStrength.entries.forEach { strength ->
                                    val isSel = showBg && currentStrength == strength
                                    Surface(
                                        onClick = { onUpdateFon(HeadingFonPatch(showBg = true, bgStrength = strength)) },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .testTag("fon_strength_${strength.key}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = strength.label,
                                                style = TextStyle(
                                                    fontFamily = fontFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Çizgi Şekli",
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = palette.secondaryTextColor
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            NoteHeadingLineStyle.entries.forEach { style ->
                                val isSel = showLine && currentLineStyle == style
                                Surface(
                                    onClick = { onUpdateFon(HeadingFonPatch(showLine = true, lineStyle = style)) },
                                    shape = RoundedCornerShape(7.dp),
                                    color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(32.dp)
                                        .testTag("fon_line_style_${style.key}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = style.label,
                                            style = TextStyle(
                                                fontFamily = fontFamily,
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    val isWaveActive = currentLineStyle == NoteHeadingLineStyle.WAVE
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Kalınlık",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.secondaryTextColor
                                ),
                                modifier = Modifier.weight(1.25f)
                            )
                            Text(
                                text = "Dalga Yönü",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = palette.secondaryTextColor.copy(alpha = if (isWaveActive) 1f else 0.4f)
                                ),
                                modifier = Modifier.weight(0.85f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.weight(1.25f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NoteHeadingLineThickness.entries.forEach { th ->
                                    val isSel = showLine && currentThickness == th
                                    Surface(
                                        onClick = { onUpdateFon(HeadingFonPatch(showLine = true, lineThickness = th)) },
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .testTag("fon_line_thickness_${th.key}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = th.label,
                                                style = TextStyle(
                                                    fontFamily = fontFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isSel) palette.selectedBtnText else palette.neutralBtnText
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.weight(0.85f),
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                NoteHeadingWaveSide.entries.forEach { side ->
                                    val isSel = isWaveActive && showLine && currentWaveSide == side
                                    Surface(
                                        onClick = {
                                            onUpdateFon(
                                                HeadingFonPatch(
                                                    showLine = true,
                                                    lineStyle = NoteHeadingLineStyle.WAVE,
                                                    waveSide = side
                                                )
                                            )
                                        },
                                        enabled = isWaveActive,
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg.copy(
                                            alpha = if (isWaveActive) 1f else 0.45f
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder.copy(
                                                alpha = if (isWaveActive) 1f else 0.4f
                                            )
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(30.dp)
                                            .testTag("fon_wave_side_${side.key}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = side.label,
                                                style = TextStyle(
                                                    fontFamily = fontFamily,
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = (if (isSel) palette.selectedBtnText else palette.neutralBtnText)
                                                        .copy(alpha = if (isWaveActive) 1f else 0.4f)
                                                ),
                                                maxLines = 1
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



@Composable
private fun FormatGroupDivider() {
    Box(
        modifier = Modifier
            .padding(horizontal = 2.dp)
            .width(0.8.dp)
            .height(20.dp)
            .background(Color(0xFFE2E8F0))
    )
}

@Composable
private fun XiaomiHeadingLevelButton(
    level: Int,
    isActive: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    val c = if (isActive) themeColor else Color(0xFF2C2C2C)
    XiaomiFormatIconButton(
        isActive = isActive,
        themeColor = themeColor,
        onClick = onClick,
        tag = tag,
        modifier = modifier
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontSize = 15.5.sp, fontWeight = FontWeight.Medium, color = c)) {
                    append("H")
                }
                withStyle(
                    SpanStyle(
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        baselineShift = BaselineShift(-0.18f),
                        color = c
                    )
                ) {
                    append(level.toString())
                }
            }
        )
    }
}

@Composable
private fun XiaomiFormatIconButton(
    isActive: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .height(38.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(if (isActive) themeColor.copy(alpha = 0.14f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}

/**
 * Görsel & Kapak Ekleme Seçenekleri (Play uyumlu Android Photo Picker üzerinden çalışır):
 * 1) Not İçi Görsel Ekle (Çoklu)
 * 2) Full Kart Kapağı Seç / Kaldır
 * 3) 16:9 Kart Kapağı Seç / Kaldır
 */
@Composable
fun MediaAndCoverActionSheet(
    hasFullCover: Boolean,
    has169Cover: Boolean,
    themeColor: Color,
    onDismiss: () -> Unit,
    onPickInlineImages: () -> Unit,
    onPickFullCover: () -> Unit,
    onClearFullCover: () -> Unit,
    onPick169Cover: () -> Unit,
    onClear169Cover: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Görsel ve Kapak Ekle",
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A)
                )
            )

            MediaSheetRow(
                icon = Icons.Default.AddPhotoAlternate,
                title = "Not İçi Görsel Ekle (Çoklu)",
                subtitle = "Seçilen fotoğrafları not akışının içine ekler",
                themeColor = themeColor,
                hasDelete = false,
                onClick = {
                    onDismiss()
                    onPickInlineImages()
                },
                onDelete = null,
                tag = "sheet_pick_inline_images"
            )

            MediaSheetRow(
                icon = Icons.Default.CropPortrait,
                title = if (hasFullCover) "Full Kart Kapağını Değiştir" else "Full Kart Kapağı Seç",
                subtitle = "Ana sayfada Full Kart arka planında görünür",
                themeColor = themeColor,
                hasDelete = hasFullCover,
                onClick = {
                    onDismiss()
                    onPickFullCover()
                },
                onDelete = if (hasFullCover) {
                    {
                        onDismiss()
                        onClearFullCover()
                    }
                } else null,
                tag = "sheet_pick_full_cover"
            )

            MediaSheetRow(
                icon = Icons.Default.CropLandscape,
                title = if (has169Cover) "16:9 Kart Kapağını Değiştir" else "16:9 Kart Kapağı Seç",
                subtitle = "Yatay kart listesi görünümünde kullanılır",
                themeColor = themeColor,
                hasDelete = has169Cover,
                onClick = {
                    onDismiss()
                    onPick169Cover()
                },
                onDelete = if (has169Cover) {
                    {
                        onDismiss()
                        onClear169Cover()
                    }
                } else null,
                tag = "sheet_pick_169_cover"
            )
        }
    }
}

@Composable
private fun MediaSheetRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    themeColor: Color,
    hasDelete: Boolean,
    onClick: () -> Unit,
    onDelete: (() -> Unit)?,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(themeColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = themeColor, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0F172A)
                    )
                )
                Text(
                    text = subtitle,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }
            if (hasDelete && onDelete != null) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable(onClick = onDelete),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Kapağı Kaldır",
                        tint = Color(0xFFEF4444),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
