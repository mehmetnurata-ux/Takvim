@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.ui.theme.LocalTurkishFontFamily

private val NoteFormatTextColors = listOf(
    "#0F172A",
    "#DC2626",
    "#D97706",
    "#16A34A",
    "#2563EB",
    "#7C3AED",
    "#64748B"
)

private val NoteFormatHighlightColors = listOf(
    "#FEF08A",
    "#BBF7D0",
    "#BAE6FD",
    "#FBCFE8",
    "#FED7AA"
)

@Composable
fun XiaomiTextFormatPanel(
    focusedTextBlock: NoteBlock.TextBlock?,
    isHeadingFocused: Boolean,
    activeHeadingLevel: Int = 0,
    activeAlign: NoteTextAlign = focusedTextBlock?.align ?: NoteTextAlign.LEFT,
    activeIndentLevel: Int = focusedTextBlock?.indentLevel ?: 0,
    isQuoteActive: Boolean = focusedTextBlock?.isQuote == true,
    themeColor: Color,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrike: () -> Unit,
    onApplyTextColor: (String?) -> Unit,
    onApplyHighlight: (String?) -> Unit,
    onToggleListStyle: (NoteListStyle) -> Unit,
    onSelectAlign: (NoteTextAlign) -> Unit = {},
    onToggleQuote: () -> Unit = {},
    onInsertDivider: () -> Unit = {},
    onChangeIndent: (Int) -> Unit = {},
    onToggleHeading: () -> Unit,
    onSelectHeadingLevel: (Int) -> Unit = { onToggleHeading() },
    onClose: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val activeInk = themeColor
    val idleInk = Color(0xFF2C2C2C)
    val disabledInk = Color(0xFFBBBBBB)
    val hasHighlight = !focusedTextBlock?.blockHighlightHex.isNullOrBlank()

    Surface(
        shape = RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp),
        color = Color(0xFFFAFAFA),
        shadowElevation = 2.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("xiaomi_text_format_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, top = 6.dp, bottom = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Çekmece üst tutamaç + sağda ayırıcılı kapatma (×)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(3.5.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color(0xFFCBD5E1))
                )
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterEnd
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .width(0.8.dp)
                                .height(16.dp)
                                .background(Color(0xFFE2E8F0))
                        )
                        Box(
                            modifier = Modifier
                                .padding(start = 4.dp)
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable(onClick = onClose)
                                .testTag("format_close_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Biçim Çekmecesini Kapat",
                                tint = idleInk,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE5E7EB))

            // Satır 1: Fosforlu Kalem, H1, H2, H3, B, I, U, S (Xiaomi sırasıyla, kaydırmasız)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                XiaomiFormatIconButton(
                    isActive = hasHighlight,
                    themeColor = themeColor,
                    onClick = {
                        val next = if (hasHighlight) null else NoteFormatHighlightColors.first()
                        onApplyHighlight(next)
                    },
                    tag = "format_highlighter_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (hasHighlight) activeInk else idleInk
                    Canvas(modifier = Modifier.size(20.dp)) {
                        val w = size.width
                        val h = size.height
                        rotate(degrees = 14f, pivot = Offset(w * 0.5f, h * 0.5f)) {
                            val st = Stroke(width = 1.75.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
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
                                strokeWidth = 1.6.dp.toPx(),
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

                XiaomiHeadingLevelButton(
                    level = 1,
                    isActive = isHeadingFocused && (activeHeadingLevel == 1 || activeHeadingLevel == 0),
                    themeColor = themeColor,
                    onClick = { onSelectHeadingLevel(1) },
                    tag = "format_heading_btn",
                    modifier = Modifier.weight(1f)
                )
                XiaomiHeadingLevelButton(
                    level = 2,
                    isActive = isHeadingFocused && activeHeadingLevel == 2,
                    themeColor = themeColor,
                    onClick = { onSelectHeadingLevel(2) },
                    tag = "format_h2_btn",
                    modifier = Modifier.weight(1f)
                )
                XiaomiHeadingLevelButton(
                    level = 3,
                    isActive = isHeadingFocused && activeHeadingLevel == 3,
                    themeColor = themeColor,
                    onClick = { onSelectHeadingLevel(3) },
                    tag = "format_h3_btn",
                    modifier = Modifier.weight(1f)
                )

                XiaomiFormatIconButton(
                    isActive = focusedTextBlock?.blockBold == true,
                    themeColor = themeColor,
                    onClick = onToggleBold,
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
                    onClick = onToggleItalic,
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
                    onClick = onToggleUnderline,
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
                    onClick = onToggleStrike,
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
            }

            // Satır 2: Madde İmi, Numara, Ayırıcı, Alıntı, Sola, Orta, Sağa, Girinti Artır, Girinti Azalt (kaydırmasız)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                XiaomiFormatIconButton(
                    isActive = focusedTextBlock?.listStyle == NoteListStyle.BULLET,
                    themeColor = themeColor,
                    onClick = { onToggleListStyle(NoteListStyle.BULLET) },
                    tag = "format_bullet_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (focusedTextBlock?.listStyle == NoteListStyle.BULLET) activeInk else idleInk
                    Canvas(modifier = Modifier.size(19.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
                        listOf(0.24f, 0.50f, 0.76f).forEach { y ->
                            drawCircle(c, radius = 1.3.dp.toPx(), center = Offset(w * 0.16f, h * y))
                            drawLine(c, Offset(w * 0.34f, h * y), Offset(w * 0.90f, h * y), sw, StrokeCap.Round)
                        }
                    }
                }

                XiaomiFormatIconButton(
                    isActive = focusedTextBlock?.listStyle == NoteListStyle.NUMBERED,
                    themeColor = themeColor,
                    onClick = { onToggleListStyle(NoteListStyle.NUMBERED) },
                    tag = "format_numbered_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (focusedTextBlock?.listStyle == NoteListStyle.NUMBERED) activeInk else idleInk
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(0.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("1", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                            Text("2", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                            Text("3", style = TextStyle(fontSize = 6.5.sp, lineHeight = 6.5.sp, fontWeight = FontWeight.Bold, color = c))
                        }
                        Canvas(modifier = Modifier.padding(start = 2.dp).size(width = 11.dp, height = 16.dp)) {
                            val sw = 1.6.dp.toPx()
                            listOf(0.22f, 0.50f, 0.78f).forEach { y ->
                                drawLine(c, Offset(0f, size.height * y), Offset(size.width, size.height * y), sw, StrokeCap.Round)
                            }
                        }
                    }
                }

                XiaomiFormatIconButton(
                    isActive = false,
                    themeColor = themeColor,
                    onClick = onInsertDivider,
                    tag = "format_divider_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    Canvas(modifier = Modifier.size(19.dp)) {
                        val w = size.width
                        val h = size.height
                        val dash = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 2.2.dp.toPx()), 0f)
                        drawLine(idleInk, Offset(w * 0.12f, h * 0.24f), Offset(w * 0.88f, h * 0.24f), 1.6.dp.toPx(), StrokeCap.Round, pathEffect = dash)
                        drawLine(idleInk, Offset(w * 0.12f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), 1.7.dp.toPx(), StrokeCap.Round)
                        drawLine(idleInk, Offset(w * 0.12f, h * 0.76f), Offset(w * 0.88f, h * 0.76f), 1.6.dp.toPx(), StrokeCap.Round, pathEffect = dash)
                    }
                }

                XiaomiFormatIconButton(
                    isActive = isQuoteActive,
                    themeColor = themeColor,
                    onClick = onToggleQuote,
                    tag = "format_quote_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (isQuoteActive) activeInk else idleInk
                    Text(
                        text = "“",
                        style = TextStyle(
                            fontSize = 26.sp,
                            lineHeight = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = c
                        ),
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                XiaomiFormatIconButton(
                    isActive = activeAlign == NoteTextAlign.LEFT,
                    themeColor = themeColor,
                    onClick = { onSelectAlign(NoteTextAlign.LEFT) },
                    tag = "format_align_left_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (activeAlign == NoteTextAlign.LEFT) activeInk else idleInk
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
                        drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.10f, h * 0.50f), Offset(w * 0.72f, h * 0.50f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.10f, h * 0.76f), Offset(w * 0.52f, h * 0.76f), sw, StrokeCap.Round)
                    }
                }

                XiaomiFormatIconButton(
                    isActive = activeAlign == NoteTextAlign.CENTER,
                    themeColor = themeColor,
                    onClick = { onSelectAlign(NoteTextAlign.CENTER) },
                    tag = "format_align_center_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (activeAlign == NoteTextAlign.CENTER) activeInk else idleInk
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
                        drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.22f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.34f, h * 0.76f), Offset(w * 0.66f, h * 0.76f), sw, StrokeCap.Round)
                    }
                }

                XiaomiFormatIconButton(
                    isActive = activeAlign == NoteTextAlign.RIGHT,
                    themeColor = themeColor,
                    onClick = { onSelectAlign(NoteTextAlign.RIGHT) },
                    tag = "format_align_right_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (activeAlign == NoteTextAlign.RIGHT) activeInk else idleInk
                    Canvas(modifier = Modifier.size(18.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
                        drawLine(c, Offset(w * 0.10f, h * 0.24f), Offset(w * 0.90f, h * 0.24f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.28f, h * 0.50f), Offset(w * 0.90f, h * 0.50f), sw, StrokeCap.Round)
                        drawLine(c, Offset(w * 0.48f, h * 0.76f), Offset(w * 0.90f, h * 0.76f), sw, StrokeCap.Round)
                    }
                }

                XiaomiFormatIconButton(
                    isActive = false,
                    enabled = activeIndentLevel < 4,
                    themeColor = themeColor,
                    onClick = { onChangeIndent(+1) },
                    tag = "format_indent_inc_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (activeIndentLevel < 4) idleInk else disabledInk
                    Canvas(modifier = Modifier.size(19.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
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
                    enabled = activeIndentLevel > 0,
                    themeColor = themeColor,
                    onClick = { onChangeIndent(-1) },
                    tag = "format_indent_dec_btn",
                    modifier = Modifier.weight(1f)
                ) {
                    val c = if (activeIndentLevel > 0) idleInk else disabledInk
                    Canvas(modifier = Modifier.size(19.dp)) {
                        val w = size.width
                        val h = size.height
                        val sw = 1.65.dp.toPx()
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

            // Satır 3: Yazı Rengi (vurgudaki gibi yuvarlatılmış kareler, hizalı 7'li ızgara)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Renk",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    ),
                    modifier = Modifier.width(42.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NoteFormatTextColors.forEach { hex ->
                        val isSelected = focusedTextBlock?.blockTextColorHex == hex
                        val swatchColor = parseHexColorOrDefault(hex, Color.Black)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (isSelected) Modifier.border(2.dp, themeColor, RoundedCornerShape(6.dp)).padding(3.dp)
                                    else Modifier.padding(1.dp)
                                )
                                .clip(RoundedCornerShape(5.dp))
                                .background(swatchColor)
                                .border(0.6.dp, Color(0xFFCBD5E1), RoundedCornerShape(5.dp))
                                .clickable { onApplyTextColor(if (isSelected) null else hex) }
                        )
                    }
                }
            }

            // Satır 4: Vurgu (Renk satırıyla aynı 7'li ızgarada hizalı yuvarlatılmış kareler + temizle)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Vurgu",
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF64748B)
                    ),
                    modifier = Modifier.width(42.dp)
                )
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    NoteFormatHighlightColors.forEach { hex ->
                        val isSelected = focusedTextBlock?.blockHighlightHex == hex
                        val swatchColor = parseHexColorOrDefault(hex, Color.Yellow)
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .then(
                                    if (isSelected) Modifier.border(2.dp, themeColor, RoundedCornerShape(6.dp)).padding(3.dp)
                                    else Modifier.padding(1.dp)
                                )
                                .clip(RoundedCornerShape(5.dp))
                                .background(swatchColor)
                                .border(0.6.dp, Color(0xFFCBD5E1), RoundedCornerShape(5.dp))
                                .clickable { onApplyHighlight(if (isSelected) null else hex) }
                        )
                    }
                    // Vurgu temizleme karesi (6. sütun)
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .padding(1.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White)
                            .border(0.8.dp, Color(0xFFCBD5E1), RoundedCornerShape(5.dp))
                            .clickable(enabled = hasHighlight) { onApplyHighlight(null) }
                            .testTag("format_clear_highlight_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Vurguyu Temizle",
                            tint = if (hasHighlight) Color(0xFF64748B) else Color(0xFFCBD5E1),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    // 7. sütun hizalama boşluğu
                    Spacer(modifier = Modifier.size(28.dp))
                }
            }
        }
    }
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
