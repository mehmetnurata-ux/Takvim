package com.example.ui.fontstudio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.colorstudio.ColorTargetOption
import com.example.ui.colorstudio.DrawerPalette
import com.example.ui.colorstudio.LocalDrawerBottomPadding
import com.example.ui.colorstudio.StandardResetButton

/**
 * Çekmece içi Font Sekmesi (Başlık / Yazı hedef seçicisi + kategori filtreleri + canlı önizlemeli font kartları).
 */
@Composable
fun FontTabDrawerContent(
    themeColor: Color,
    palette: DrawerPalette,
    selectedFontId: String,
    onFontSelected: (StudioFontOption) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    targetOptions: List<ColorTargetOption> = emptyList(),
    selectedTargetId: String? = targetOptions.firstOrNull()?.id,
    onSelectTarget: (String) -> Unit = {},
    previewText: String = "",
    isBold: Boolean = false,
    uiFontFamily: FontFamily = FontFamily.Default
) {
    var selectedCategory by remember { mutableStateOf(StudioFontCategory.ALL) }
    val filteredFonts = remember(selectedCategory) { StudioFontCatalog.byCategory(selectedCategory) }
    val samplePreviewBase = previewText.trim().lineSequence().firstOrNull()?.take(14).orEmpty()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 4.dp, end = 4.dp, top = 2.dp, bottom = LocalDrawerBottomPadding.current),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // 1. Alt Sekme Hedefleri (Başlık / Yazı) + Kırmızı Sıfırla
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                targetOptions.forEach { target ->
                    val isSel = selectedTargetId == target.id
                    Surface(
                        onClick = { onSelectTarget(target.id) },
                        shape = RoundedCornerShape(7.dp),
                        color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                        border = BorderStroke(
                            1.dp,
                            if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .testTag("font_target_${target.id}")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = target.label,
                                fontFamily = uiFontFamily,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSel) palette.selectedBtnText else palette.neutralBtnText,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            StandardResetButton(
                onClick = onReset,
                contentDescription = "Fontu sıfırla",
                height = 28.dp,
                horizontalPadding = 8.dp,
                fontFamily = uiFontFamily,
                modifier = Modifier.testTag("font_reset_btn")
            )
        }

        // 2. Kategori Filtreleri
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioFontCategory.entries.forEach { category ->
                val isSel = selectedCategory == category
                Surface(
                    onClick = { selectedCategory = category },
                    shape = RoundedCornerShape(7.dp),
                    color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                    border = BorderStroke(
                        1.dp,
                        if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                    ),
                    modifier = Modifier
                        .height(26.dp)
                        .testTag("font_cat_${category.name.lowercase()}")
                ) {
                    Box(
                        modifier = Modifier.padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = category.label,
                            fontFamily = uiFontFamily,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSel) palette.selectedBtnText else palette.neutralBtnText,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Canlı Önizlemeli Yazı Tipi Kartları
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(horizontal = 2.dp)
        ) {
            items(filteredFonts, key = { it.id }) { fontOption ->
                val isSelected = selectedFontId == fontOption.id
                val previewWord = samplePreviewBase.ifBlank { fontOption.sampleText }
                Surface(
                    onClick = { onFontSelected(fontOption) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) {
                        themeColor.copy(alpha = if (palette.isDark) 0.28f else 0.14f)
                    } else {
                        palette.cardBg
                    },
                    border = BorderStroke(
                        width = if (isSelected) 1.6.dp else 1.dp,
                        color = if (isSelected) themeColor else palette.cardBorder
                    ),
                    modifier = Modifier
                        .width(122.dp)
                        .height(78.dp)
                        .testTag("font_card_${fontOption.id}")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = previewWord,
                                fontFamily = fontOption.fontFamily,
                                fontSize = 16.sp,
                                fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
                                color = palette.titleTextColor,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        Text(
                            text = fontOption.displayName,
                            fontFamily = uiFontFamily,
                            fontSize = 9.5.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) palette.accentValueColor else palette.secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}
