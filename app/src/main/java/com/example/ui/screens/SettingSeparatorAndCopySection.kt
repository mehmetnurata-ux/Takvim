package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.components.AppSwitch
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.theme.AppThemeColors
import com.example.ui.theme.CoverPalette1Colors
import com.example.ui.theme.CoverPalette2Colors
import com.example.ui.theme.HighlightPalette1Colors
import com.example.ui.theme.HighlightPalette2Colors
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite

@Composable
internal fun ArabicSeparatorStyleSelector(
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color
) {
    val styles = listOf(
        ArabicSeparatorManager.STYLE_DEFAULT to ("Sade" to "،"),
        ArabicSeparatorManager.STYLE_FLOWER to ("Çiçek" to "❁"),
        ArabicSeparatorManager.STYLE_ORNATE to ("Parantez" to "﴾ ١ ﴿")
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        styles.forEach { (styleId, pair) ->
            val (title, symbol) = pair
            val isSelected = selectedStyle == styleId
            val backgroundColor = if (isSelected) primaryColor.copy(alpha = 0.12f) else PureWhite
            val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
            val borderWidth = if (isSelected) 1.5.dp else 1.dp
            val itemShape = RoundedCornerShape(8.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(backgroundColor)
                    .border(BorderStroke(borderWidth, borderColor), itemShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = primaryColor),
                        onClick = { onStyleChange(styleId) }
                    )
                    .padding(vertical = 10.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .height(38.dp)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when (styleId) {
                        ArabicSeparatorManager.STYLE_DEFAULT -> {
                            Text(
                                text = "،",
                                style = TextStyle(
                                    fontFamily = LocalArabicFontFamily.current,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Normal,
                                    textDirection = TextDirection.Rtl,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) primaryColor else Color(0xFF1E293B)
                                )
                            )
                        }
                        ArabicSeparatorManager.STYLE_FLOWER -> {
                            Text(
                                text = "❁",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 21.sp,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) primaryColor else Color(0xFF1E293B)
                                )
                            )
                        }
                        ArabicSeparatorManager.STYLE_ORNATE -> {
                            Text(
                                text = "﴾ ١ ﴿",
                                style = TextStyle(
                                    fontFamily = LocalArabicFontFamily.current,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Normal,
                                    letterSpacing = 0.5.sp,
                                    textDirection = TextDirection.Ltr,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) primaryColor else Color(0xFF1E293B)
                                )
                            )
                        }
                        else -> {
                            Text(
                                text = symbol,
                                style = TextStyle(
                                    fontFamily = LocalArabicFontFamily.current,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Normal,
                                    textAlign = TextAlign.Center,
                                    color = if (isSelected) primaryColor else Color(0xFF1E293B)
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) primaryColor else OnSurfaceLight
                    ),
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
internal fun ArabicSeparatorSizeSelector(
    selectedSize: String,
    onSizeChange: (String) -> Unit,
    primaryColor: Color
) {
    val sizes = listOf(
        ArabicSeparatorManager.SIZE_SMALL to "Küçük",
        ArabicSeparatorManager.SIZE_MEDIUM to "Orta",
        ArabicSeparatorManager.SIZE_LARGE to "Büyük"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        sizes.forEach { (sizeId, title) ->
            val isSelected = selectedSize == sizeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onSizeChange(sizeId) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    )
                )
            }
        }
    }
}

@Composable
internal fun CopyModuleSettingContent(
    primaryColor: Color
) {
    val context = LocalContext.current
    val prefs = remember { AppPreferencesManager.prefs(context, AppPrefStore.MAIN) }

    var selectedHighlightPaletteId by remember {
        mutableStateOf(prefs.getString("selectedHighlightPaletteId", "h_palette_1") ?: "h_palette_1")
    }

    fun updateHighlightPalette(newId: String) {
        selectedHighlightPaletteId = newId
        prefs.edit().putString("selectedHighlightPaletteId", newId).apply()
    }

    var selectedHandleThemeId by remember {
        mutableStateOf(prefs.getString("selectedHandleThemeId", "handle_0") ?: "handle_0")
    }

    fun updateHandleTheme(newId: String) {
        selectedHandleThemeId = newId
        prefs.edit().putString("selectedHandleThemeId", newId).apply()
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
    val portraitWidth = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
    val contentWidth = portraitWidth - 8.dp
    val cubeHeight = if (isLandscape) {
        (contentWidth - 42.dp) / 7f
    } else {
        40.dp
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Okuma Ekranı Kopyalama Paneli",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .testTag("subheading_advanced_toolbar_modes")
            )
            AdvancedToolbarModeSelectorRow(
                selectedStyle = ElementVisibilityManager.advancedToolbarStyle,
                onStyleChange = { style ->
                    ElementVisibilityManager.setAdvancedToolbarStyle(context, style)
                },
                primaryColor = primaryColor,
                tagPrefix = "advanced_toolbar_mode"
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Metin Seçim Araç Kutusu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .testTag("subheading_text_toolbar_modes")
            )
            ToolbarModeSelectorRow(
                selectedStyle = ElementVisibilityManager.textToolbarStyle,
                onStyleChange = { style ->
                    ElementVisibilityManager.setTextToolbarStyle(context, style)
                },
                primaryColor = primaryColor,
                tagPrefix = "text_toolbar_mode"
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {
                        ElementVisibilityManager.setHideToolbarOnScroll(context, !ElementVisibilityManager.hideToolbarOnScroll)
                    }
                ),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = "Kaydırma Sırasında Gizle",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Color(0xFF0F172A)
                    )
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Sayfa kaydırılırken seçim panelini otomatik gizler",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }
            AppSwitch(
                checked = ElementVisibilityManager.hideToolbarOnScroll,
                onCheckedChange = { checked ->
                    ElementVisibilityManager.setHideToolbarOnScroll(context, checked)
                },
                activeColor = primaryColor,
                modifier = Modifier.testTag("hide_toolbar_on_scroll_switch")
            )
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Vurgu Renk Paleti 1",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { updateHighlightPalette("h_palette_1") }
                    )
                    .testTag("subheading_vurgu_renk_paleti_1")
            )

            val isHPalette1WholeSelected = selectedHighlightPaletteId == "h_palette_1" || selectedHighlightPaletteId.startsWith("hp1_")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isHPalette1WholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(3.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { updateHighlightPalette("h_palette_1") }
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("highlight_palette_1_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightPalette1Colors.forEachIndexed { idx, colorItem ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorItem)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = { updateHighlightPalette("h_palette_1") }
                                )
                                .testTag("highlight_palette_1_cube_$idx"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Vurgu Renk Paleti 2",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .padding(bottom = 8.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { updateHighlightPalette("h_palette_2") }
                    )
                    .testTag("subheading_vurgu_renk_paleti_2")
            )

            val isHPalette2WholeSelected = selectedHighlightPaletteId == "h_palette_2" || selectedHighlightPaletteId.startsWith("hp2_")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isHPalette2WholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(3.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { updateHighlightPalette("h_palette_2") }
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("highlight_palette_2_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HighlightPalette2Colors.forEachIndexed { idx, colorItem ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .padding(2.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(colorItem)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = { updateHighlightPalette("h_palette_2") }
                                )
                                .testTag("highlight_palette_2_cube_$idx"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }
        }

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Tutamaç Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = Color(0xFF0F172A)
                ),
                modifier = Modifier
                    .padding(bottom = 10.dp)
                    .testTag("subheading_tutamac_renk_temasi")
            )

            val handleCubes = listOf(
                Triple("handle_0", "Varsayılan Altın", Color(0xFFD4AF37)),
                Triple("handle_1", "Sistem Koyu", AppThemeColors[0].color),
                Triple("handle_2", "Canlı Kapak 2", CoverPalette1Colors[1]),
                Triple("handle_3", "Canlı Kapak 3", CoverPalette1Colors[2]),
                Triple("handle_4", "Canlı Kapak 6", CoverPalette1Colors[5]),
                Triple("handle_5", "Koyu Kapak 7", CoverPalette2Colors[6]),
                Triple("handle_6", "Koyu Kapak 1", CoverPalette2Colors[0])
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("handle_theme_color_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                handleCubes.forEachIndexed { idx, cube ->
                    val isSelected = cube.first == selectedHandleThemeId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(6.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(cube.third)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = { updateHandleTheme(cube.first) }
                            )
                            .testTag("handle_theme_cube_$idx"),
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
        }
    }
}

@Composable
private fun AdvancedToolbarModeSelectorRow(
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "advanced_toolbar_mode"
) {
    val modes = listOf(
        "style_dark_glass" to "Koyu Cam",
        "style_compact_pill" to "Kompakt"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modes.forEach { (styleId, title) ->
            val isSelected = selectedStyle == styleId
            val backgroundColor = if (isSelected) primaryColor.copy(alpha = 0.12f) else PureWhite
            val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
            val borderWidth = if (isSelected) 1.5.dp else 1.dp
            val labelColor = if (isSelected) primaryColor else OnSurfaceLight
            val itemShape = RoundedCornerShape(6.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(backgroundColor)
                    .border(borderWidth, borderColor, itemShape)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = primaryColor),
                        onClick = { onStyleChange(styleId) }
                    )
                    .padding(vertical = 8.dp, horizontal = 4.dp)
                    .testTag("${tagPrefix}_$styleId"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    when (styleId) {
                        "style_dark_glass" -> {
                            Surface(
                                modifier = Modifier.width(72.dp).height(32.dp),
                                shape = RoundedCornerShape(7.dp),
                                color = Color(0xFF0B1120),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 3.5.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(3.dp))
                                                .background(Color(0xFF060A14))
                                                .padding(horizontal = 2.dp, vertical = 1.5.dp),
                                            horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                                        ) {
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFFDE047)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFFB923C)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFF38BDF8)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFA3E635)))
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                            repeat(3) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(8.dp)
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(Color.White.copy(alpha = 0.22f))
                                        )
                                    }
                                }
                            }
                        }
                        "style_compact_pill" -> {
                            Surface(
                                modifier = Modifier.width(72.dp).height(24.dp),
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFF0B1120),
                                border = BorderStroke(0.6.dp, Color.White.copy(alpha = 0.25f))
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 2.5.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFFDE047)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFFB923C)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFF38BDF8)))
                                            Box(modifier = Modifier.size(4.5.dp).clip(RoundedCornerShape(1.5.dp)).background(Color(0xFFA3E635)))
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(1.5.dp)) {
                                            repeat(3) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(8.dp)
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(2.dp))
                                                        .background(Color.White.copy(alpha = 0.14f))
                                                )
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .width(16.dp)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(Color.White.copy(alpha = 0.22f))
                                        )
                                    }
                                }
                            }
                        }
                        else -> {
                            Surface(
                                modifier = Modifier.width(62.dp).height(28.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF2C3240)
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 3.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        Text("B  I  A", fontSize = 5.sp, fontWeight = FontWeight.Bold, color = Color.White, lineHeight = 6.sp)
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.Yellow))
                                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFF7A00)))
                                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.Magenta))
                                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.Cyan))
                                        Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color.Green))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceEvenly
                                    ) {
                                        Text("Kopya", fontSize = 4.5.sp, color = Color.White, lineHeight = 5.sp)
                                        Text("Tümü", fontSize = 4.5.sp, color = Color.White, lineHeight = 5.sp)
                                        Text("Not", fontSize = 4.5.sp, color = Color.White, lineHeight = 5.sp)
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = title,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = labelColor
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
