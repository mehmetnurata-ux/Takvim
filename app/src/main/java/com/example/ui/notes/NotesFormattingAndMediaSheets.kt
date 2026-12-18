@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.notes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.CropLandscape
import androidx.compose.material.icons.filled.CropPortrait
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.FormatStrikethrough
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.Title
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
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
    themeColor: Color,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrike: () -> Unit,
    onApplyTextColor: (String?) -> Unit,
    onApplyHighlight: (String?) -> Unit,
    onToggleListStyle: (NoteListStyle) -> Unit,
    onToggleHeading: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = Color(0xFFFAFAFA),
        modifier = modifier
            .fillMaxWidth()
            .testTag("xiaomi_text_format_panel")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFE2E8F0))

            // Satır 1: H (Başlık), B, I, U, S, Liste
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FormatActionChip(
                    icon = Icons.Default.Title,
                    label = "Başlık",
                    isActive = isHeadingFocused,
                    themeColor = themeColor,
                    onClick = onToggleHeading,
                    tag = "format_heading_btn"
                )
                FormatActionChip(
                    icon = Icons.Default.FormatBold,
                    label = null,
                    isActive = focusedTextBlock?.blockBold == true,
                    themeColor = themeColor,
                    onClick = onToggleBold,
                    tag = "format_bold_btn"
                )
                FormatActionChip(
                    icon = Icons.Default.FormatItalic,
                    label = null,
                    isActive = focusedTextBlock?.blockItalic == true,
                    themeColor = themeColor,
                    onClick = onToggleItalic,
                    tag = "format_italic_btn"
                )
                FormatActionChip(
                    icon = Icons.Default.FormatUnderlined,
                    label = null,
                    isActive = focusedTextBlock?.blockUnderline == true,
                    themeColor = themeColor,
                    onClick = onToggleUnderline,
                    tag = "format_underline_btn"
                )
                FormatActionChip(
                    icon = Icons.Default.FormatStrikethrough,
                    label = null,
                    isActive = focusedTextBlock?.blockStrike == true,
                    themeColor = themeColor,
                    onClick = onToggleStrike,
                    tag = "format_strike_btn"
                )
                FormatActionChip(
                    icon = Icons.AutoMirrored.Filled.FormatListBulleted,
                    label = null,
                    isActive = focusedTextBlock?.listStyle == NoteListStyle.BULLET,
                    themeColor = themeColor,
                    onClick = { onToggleListStyle(NoteListStyle.BULLET) },
                    tag = "format_bullet_btn"
                )
                FormatActionChip(
                    icon = Icons.Default.FormatListNumbered,
                    label = null,
                    isActive = focusedTextBlock?.listStyle == NoteListStyle.NUMBERED,
                    themeColor = themeColor,
                    onClick = { onToggleListStyle(NoteListStyle.NUMBERED) },
                    tag = "format_numbered_btn"
                )
            }

            // Satır 2: Yazı rengi ve vurgu (highlight)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Renk:",
                    style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                )
                NoteFormatTextColors.forEach { hex ->
                    val isSelected = focusedTextBlock?.blockTextColorHex == hex
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(parseHexColorOrDefault(hex, Color.Black))
                            .then(
                                if (isSelected) Modifier.border(2.dp, themeColor, CircleShape)
                                else Modifier.border(0.8.dp, Color(0xFFCBD5E1), CircleShape)
                            )
                            .clickable { onApplyTextColor(if (isSelected) null else hex) }
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Vurgu:",
                    style = TextStyle(fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
                )
                NoteFormatHighlightColors.forEach { hex ->
                    val isSelected = focusedTextBlock?.blockHighlightHex == hex
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(parseHexColorOrDefault(hex, Color.Yellow))
                            .then(
                                if (isSelected) Modifier.border(2.dp, themeColor, RoundedCornerShape(6.dp))
                                else Modifier.border(0.8.dp, Color(0xFFCBD5E1), RoundedCornerShape(6.dp))
                            )
                            .clickable { onApplyHighlight(if (isSelected) null else hex) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FormatActionChip(
    icon: ImageVector,
    label: String?,
    isActive: Boolean,
    themeColor: Color,
    onClick: () -> Unit,
    tag: String
) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (isActive) themeColor.copy(alpha = 0.14f) else Color.White,
        border = BorderStroke(0.8.dp, if (isActive) themeColor else Color(0xFFE2E8F0)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label ?: tag,
                tint = if (isActive) themeColor else Color(0xFF334155),
                modifier = Modifier.size(18.dp)
            )
            if (!label.isNullOrBlank()) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isActive) themeColor else Color(0xFF334155)
                    )
                )
            }
        }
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
