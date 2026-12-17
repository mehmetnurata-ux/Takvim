package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
import com.example.ui.theme.CoverPaletteMetalColors
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VibrantAppThemeColors
import com.example.ui.theme.getAppThemeColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ThemesAndAppearanceContent(
    selectedThemeColorId: String,
    onThemeColorSelected: (String) -> Unit,
    selectedCardColorId: String,
    onCardColorSelected: (String) -> Unit,
    isMixedColors: Boolean,
    onMixedColorsChange: (Boolean) -> Unit,
    homeCardViewMode: String,
    onHomeCardViewModeChange: (String) -> Unit,
    recordsCardViewMode: String,
    onRecordsCardViewModeChange: (String) -> Unit,
    memorizationCardViewMode: String,
    onMemorizationCardViewModeChange: (String) -> Unit,
    fullCardStyle: String = "style_1",
    onFullCardStyleChange: (String) -> Unit = {}
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val context = LocalContext.current
    val prefs = remember { AppPreferencesManager.prefs(context, AppPrefStore.MAIN) }

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    val initialThemeHex = remember(selectedThemeColorId) {
        if (selectedThemeColorId.startsWith("custom_")) {
            val raw = selectedThemeColorId.removePrefix("custom_")
            if (raw.startsWith("#")) raw else "#$raw"
        } else {
            val color = getAppThemeColor(selectedThemeColorId).color
            try {
                String.format("#%06X", (0xFFFFFF and color.toArgb()))
            } catch (e: Exception) {
                "#00C16C"
            }
        }
    }

    val initialCoverHex = remember(selectedCardColorId) {
        if (selectedCardColorId.startsWith("custom_")) {
            val raw = selectedCardColorId.removePrefix("custom_")
            if (raw.startsWith("#")) raw else "#$raw"
        } else {
            val color = getCardBackgroundColor(0, isMixedColors, selectedCardColorId)
            try {
                String.format("#%06X", (0xFFFFFF and color.toArgb()))
            } catch (e: Exception) {
                "#00C16C"
            }
        }
    }

    var themeHexInput by remember(initialThemeHex) { mutableStateOf(initialThemeHex) }
    var coverHexInput by remember(initialCoverHex) { mutableStateOf(initialCoverHex) }

    var isThemeFocused by remember { mutableStateOf(false) }
    var isCoverFocused by remember { mutableStateOf(false) }

    BackHandler(enabled = isThemeFocused || isCoverFocused) {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    fun parseHexColor(input: String): Color? {
        val trimmed = input.trim()
        val hex = if (trimmed.startsWith("#")) trimmed else "#$trimmed"
        return try {
            if (hex.length == 7 || hex.length == 9) {
                Color(android.graphics.Color.parseColor(hex))
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        val configuration = LocalConfiguration.current
        val isLandscape = configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
        val portraitWidth = minOf(configuration.screenWidthDp, configuration.screenHeightDp).dp
        val contentWidth = portraitWidth - 8.dp
        val cubeHeight = if (isLandscape) {
            (contentWidth - 42.dp) / 7f
        } else {
            42.dp
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // --- VARSAYILAN UYGULAMA TEMASI PALETİ ---
            Text(
                text = "Varsayılan Uygulama Teması Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .testTag("subheading_varsayilan_uygulama_temasi_paleti")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("theme_color_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppThemeColors.forEach { themeColor ->
                    val isSelected = themeColor.id == selectedThemeColorId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(themeColor.color)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = { onThemeColorSelected(themeColor.id) }
                            )
                            .testTag("theme_color_box_${themeColor.id}"),
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }

            // --- CANLI RENK UYGULAMA TEMASI PALETİ ---
            Text(
                text = "Canlı Renk Uygulama Teması Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .testTag("subheading_canli_renk_uygulama_temasi_paleti")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("vibrant_theme_color_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                VibrantAppThemeColors.forEach { themeColor ->
                    val isSelected = themeColor.id == selectedThemeColorId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(themeColor.color)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = { onThemeColorSelected(themeColor.id) }
                            )
                            .testTag("vibrant_theme_color_box_${themeColor.id}"),
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }

            // --- ÖZEL KAPAK RESİMLERİ ANAHTARI ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Özel Kapak Resimleri",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                }
                AppSwitch(
                    checked = ElementVisibilityManager.showCustomCoverImages,
                    onCheckedChange = { checked ->
                        ElementVisibilityManager.setCustomCoverImagesVisible(context, checked)
                    },
                    activeColor = primaryColor
                )
            }

            // --- CANLI KAPAK RENGİ PALETİ ---
            Text(
                text = "Canlı Kapak Rengi Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (isMixedColors) {
                                onMixedColorsChange(false)
                            }
                            onCardColorSelected("palette_1")
                        }
                    )
                    .testTag("subheading_canli_kapak_renk_paleti"),
            )

            val isPalette1WholeSelected = !isMixedColors && selectedCardColorId == "palette_1"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isPalette1WholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cover_palette_1_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverPalette1Colors.forEachIndexed { idx, colorItem ->
                        val isCubeSelected = !isMixedColors && !isPalette1WholeSelected && selectedCardColorId == "p1_$idx"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isCubeSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(colorItem)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = {
                                        if (isMixedColors) {
                                            onMixedColorsChange(false)
                                        }
                                        onCardColorSelected("p1_$idx")
                                    }
                                )
                                .testTag("palette_1_cube_$idx"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }

            // --- SİSTEM KAPAK RENKLERİ PALETİ ---
            Text(
                text = "Sistem Kapak Renkleri Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (isMixedColors) {
                                onMixedColorsChange(false)
                            }
                            onCardColorSelected("palette_system")
                        }
                    )
                    .testTag("subheading_sistem_kapak_renkleri_paleti")
            )

            val isPaletteSystemWholeSelected = !isMixedColors && selectedCardColorId == "palette_system"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isPaletteSystemWholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_color_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    AppThemeColors.forEach { cardThemeColor ->
                        val isSelected = !isMixedColors && !isPaletteSystemWholeSelected && cardThemeColor.id == selectedCardColorId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(cardThemeColor.color)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = {
                                        if (isMixedColors) {
                                            onMixedColorsChange(false)
                                        }
                                        onCardColorSelected(cardThemeColor.id)
                                    }
                                )
                                .testTag("card_color_box_${cardThemeColor.id}"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }

            // --- KOYU KAPAK RENK PALETİ ---
            Text(
                text = "Koyu Kapak Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (isMixedColors) {
                                onMixedColorsChange(false)
                            }
                            onCardColorSelected("palette_2")
                        }
                    )
                    .testTag("subheading_koyu_kapak_renk_paleti"),
            )

            val isPalette2WholeSelected = !isMixedColors && selectedCardColorId == "palette_2"

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isPalette2WholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cover_palette_2_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverPalette2Colors.forEachIndexed { idx, colorItem ->
                        val isCubeSelected = !isMixedColors && !isPalette2WholeSelected && selectedCardColorId == "p2_$idx"
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isCubeSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(colorItem)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = {
                                        if (isMixedColors) {
                                            onMixedColorsChange(false)
                                        }
                                        onCardColorSelected("p2_$idx")
                                    }
                                )
                                .testTag("palette_2_cube_$idx"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }

            // --- METAL KAPAK RENK PALETİ ---
            Text(
                text = "Metal Kapak Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            if (isMixedColors) {
                                onMixedColorsChange(false)
                            }
                            onCardColorSelected("palette_metal")
                        }
                    )
                    .testTag("subheading_kapak_renk_paleti_metal"),
            )

            val isPaletteMetalWholeSelected = !isMixedColors && (selectedCardColorId == "palette_metal" || selectedCardColorId == "palette_3")

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isPaletteMetalWholeSelected) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(8.dp)
                    )
                    .padding(2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cover_palette_metal_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CoverPaletteMetalColors.forEachIndexed { idx, colorItem ->
                        val isCubeSelected = !isMixedColors && !isPaletteMetalWholeSelected && (selectedCardColorId == "pmetal_$idx" || selectedCardColorId == "p3_$idx")
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isCubeSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(colorItem)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = {
                                        if (isMixedColors) {
                                            onMixedColorsChange(false)
                                        }
                                        onCardColorSelected("pmetal_$idx")
                                    }
                                )
                                .testTag("palette_metal_cube_$idx"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }

            // --- KARIŞIK RENK GÖRÜNÜMÜ ---
            Text(
                text = "Karışık Renk Görünümü",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onMixedColorsChange(!isMixedColors) }
                    )
                    .testTag("subheading_karisik_renk")
            )

            val mixedGradient = Brush.horizontalGradient(
                colors = listOf(
                    Color(0xFF0F172A),
                    Color(0xFF1E88E5)
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp)
                    .height(cubeHeight)
                    .border(
                        width = 1.dp,
                        color = if (isMixedColors) primaryColor else Color.Transparent,
                        shape = RoundedCornerShape(5.dp)
                    )
                    .padding(3.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(mixedGradient)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = Color.White),
                        onClick = { onMixedColorsChange(!isMixedColors) }
                    )
                    .testTag("mixed_color_card_toggle"),
                contentAlignment = Alignment.Center
            ) {}

            // --- ARAPÇA METİN AYIRICI RENK PALETLERİ ---
            Text(
                text = "Asil Koyu Ayırıcı Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .testTag("subheading_arabic_separator_dark_palette")
            )

            val separatorDarkColorsList = listOf(
                ArabicSeparatorManager.COLOR_DARK_1 to Color(0xFF334155),
                ArabicSeparatorManager.COLOR_DARK_2 to Color(0xFF0A192F),
                ArabicSeparatorManager.COLOR_DARK_3 to Color(0xFF232B32),
                ArabicSeparatorManager.COLOR_DARK_4 to CoverPalette2Colors[1],
                ArabicSeparatorManager.COLOR_DARK_5 to CoverPalette2Colors[2],
                ArabicSeparatorManager.COLOR_DARK_6 to Color(0xFF0D2342),
                ArabicSeparatorManager.COLOR_DARK_7 to Color(0xFF0A4225)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arabic_separator_dark_color_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                separatorDarkColorsList.forEach { (colorId, color) ->
                    val isSelected = ArabicSeparatorManager.separatorColorId == colorId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(color)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = {
                                    ArabicSeparatorManager.setColorId(context, colorId)
                                }
                            )
                            .testTag("arabic_separator_dark_color_box_$colorId"),
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }

            Text(
                text = "Canlı Ayırıcı Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 2.dp)
                    .testTag("subheading_arabic_separator_vibrant_palette")
            )

            val separatorColorsList = listOf(
                ArabicSeparatorManager.COLOR_GOLD to Color(0xFFD97706),
                ArabicSeparatorManager.COLOR_RUBY to Color(0xFFDC2626),
                ArabicSeparatorManager.COLOR_HANDLE_4 to CoverPalette1Colors[2],
                ArabicSeparatorManager.COLOR_HANDLE_5 to CoverPalette1Colors[5],
                ArabicSeparatorManager.COLOR_ORANGE to Color(0xFFFF6D00),
                ArabicSeparatorManager.COLOR_CORAL to Color(0xFFFF4E36),
                ArabicSeparatorManager.COLOR_GREEN_3 to Color(0xFF00C16C)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("arabic_separator_color_row"),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                separatorColorsList.forEach { (colorId, color) ->
                    val isSelected = ArabicSeparatorManager.separatorColorId == colorId
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(color)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = Color.White),
                                onClick = {
                                    ArabicSeparatorManager.setColorId(context, colorId)
                                }
                            )
                            .testTag("arabic_separator_color_box_$colorId"),
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
        }
    }
}

@Composable
internal fun FullCardStyleSelectorRow(
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        val isStyle1Selected = selectedStyle == "style_1"
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isStyle1Selected) primaryColor else PureWhite)
                .border(
                    border = BorderStroke(1.dp, if (isStyle1Selected) primaryColor else Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(6.dp)
                )
                .clickable { onStyleChange("style_1") }
                .padding(vertical = 12.dp)
                .testTag("${tagPrefix}_style_1"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Görünüm 1",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isStyle1Selected) Color.White else OnSurfaceLight
                )
            )
        }

        val isStyle2Selected = selectedStyle == "style_2"
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isStyle2Selected) primaryColor else PureWhite)
                .border(
                    border = BorderStroke(1.dp, if (isStyle2Selected) primaryColor else Color(0xFFE2E8F0)),
                    shape = RoundedCornerShape(6.dp)
                )
                .clickable { onStyleChange("style_2") }
                .padding(vertical = 12.dp)
                .testTag("${tagPrefix}_style_2"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Görünüm 2",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isStyle2Selected) Color.White else OnSurfaceLight
                )
            )
        }
    }
}

@Composable
internal fun CardModeSelectorRow(
    selectedMode: String,
    onModeChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String
) {
    val modes = listOf(
        Triple("16_9", "16:9 Modu", "${tagPrefix}_mode_16_9"),
        Triple("full", "Full Mod", "${tagPrefix}_mode_full"),
        Triple("canvas", "Full Tuval", "${tagPrefix}_mode_canvas")
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        modes.forEach { (modeId, label, tag) ->
            val isSelected = selectedMode == modeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onModeChange(modeId) }
                    .padding(vertical = 12.dp, horizontal = 4.dp)
                    .testTag(tag),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
internal fun NavBarModeSelectorRow(
    selectedHeightDp: Int,
    onHeightChange: (Int) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "nav_bar_mode"
) {
    val modes = listOf(
        56 to "56 dp",
        50 to "50 dp",
        46 to "46 dp"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        modes.forEach { (heightDp, label) ->
            val isSelected = selectedHeightDp == heightDp
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onHeightChange(heightDp) }
                    .padding(vertical = 12.dp)
                    .testTag("${tagPrefix}_$heightDp"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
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
internal fun ToolbarModeSelectorRow(
    selectedStyle: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "toolbar_mode"
) {
    val modes = listOf(
        "style_default" to "Varsayılan",
        "style_light" to "Açık",
        "style_icons" to "Simgesel",
        "style_pill" to "Sade"
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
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
                    .padding(vertical = 8.dp, horizontal = 3.dp)
                    .testTag("${tagPrefix}_$styleId"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(26.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    when (styleId) {
                        "style_icons" -> {
                            Surface(
                                modifier = Modifier.width(52.dp).height(16.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color(0xFF1E293B),
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.3f))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color.White.copy(alpha = 0.3f)))
                                    Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color.White.copy(alpha = 0.3f)))
                                    Icon(Icons.Default.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(9.dp))
                                }
                            }
                        }
                        "style_light" -> {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Color(0xFFCBD5E1))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Kopya", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCut, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Kes", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, tint = primaryColor, modifier = Modifier.size(8.5.dp))
                                        Text("Yapış", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = primaryColor)
                                    }
                                }
                            }
                        }
                        "style_pill" -> {
                            Surface(
                                modifier = Modifier.width(52.dp).height(16.dp),
                                shape = RoundedCornerShape(4.dp),
                                color = Color.White,
                                border = BorderStroke(0.5.dp, Color(0xFFCBD5E1))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceEvenly,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Kes",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color(0xFFCBD5E1)))
                                    Text(
                                        text = "Kopya",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                    Box(modifier = Modifier.width(0.5.dp).height(8.dp).background(Color(0xFFCBD5E1)))
                                    Text(
                                        text = "Yapış",
                                        style = TextStyle(
                                            fontSize = 5.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            lineHeight = 6.sp,
                                            platformStyle = @Suppress("DEPRECATION") androidx.compose.ui.text.PlatformTextStyle(includeFontPadding = false)
                                        ),
                                        color = primaryColor
                                    )
                                }
                            }
                        }
                        else -> {
                            Surface(
                                shape = RoundedCornerShape(4.dp),
                                color = Color.Black,
                                border = BorderStroke(0.5.dp, Color.White.copy(alpha = 0.35f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 3.dp, vertical = 2.dp),
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCopy, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Kopya", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentCut, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Kes", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
                                    }
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(Icons.Default.ContentPaste, contentDescription = null, tint = Color.White, modifier = Modifier.size(8.5.dp))
                                        Text("Yapış", fontSize = 5.sp, fontWeight = FontWeight.Bold, lineHeight = 6.sp, color = Color.White)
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
