package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * 8 Palet Seçici + 2x10 Renk Küpleri + Opsiyonel HEX/RGB Giriş Paneli.
 * Widget Stüdyosu ve Kapak Renkleri ayarlarında tek satırda kullanılabilir.
 */
@Composable
fun StudioColorPickerPanel(
    selectedColor: Color,
    onColorSelected: (Color) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    palettes: List<StudioPalette> = StudioPalettes.allPalettes,
    initialPaletteIndex: Int = 0,
    showPaletteName: Boolean = true,
    showHexAndRgbInputs: Boolean = true,
    includeTransparentOptions: Boolean = true,
    paletteCubeSize: Dp = 22.dp,
    colorCubeHeight: Dp = 28.dp,
    labelColor: Color = Color(0xFF64748B),
    inputTextColor: Color = Color(0xFF0F172A),
    inputContainerColor: Color = Color(0xFFF8FAFC),
    neutralBg: Color = Color(0xFFF1F5F9),
    neutralBorder: Color = Color(0xFFCBD5E1),
    neutralText: Color = Color(0xFF334155),
    fontFamily: FontFamily = FontFamily.Default
) {
    val effectivePalettes = palettes.ifEmpty { StudioPalettes.allPalettes }
    var selectedPaletteIndex by remember(effectivePalettes) {
        mutableIntStateOf(initialPaletteIndex.coerceIn(0, effectivePalettes.lastIndex))
    }

    val currentPalette = effectivePalettes.getOrNull(selectedPaletteIndex)
        ?: effectivePalettes.first()

    var hexInputText by remember { mutableStateOf(colorToHex6(selectedColor)) }
    LaunchedEffect(selectedColor) {
        hexInputText = colorToHex6(selectedColor)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Üst Satır: Palet Adı + 1..8 Palet Küpleri
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = if (showPaletteName) Arrangement.SpaceBetween else Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (showPaletteName) {
                Text(
                    text = currentPalette.name,
                    fontFamily = fontFamily,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = labelColor,
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp)
                )
            }
            PaletteSelectorCubes(
                selectedPalette = selectedPaletteIndex,
                onPaletteSelected = { selectedPaletteIndex = it },
                themeColor = themeColor,
                paletteCount = effectivePalettes.size,
                cubeSize = paletteCubeSize,
                fontFamily = fontFamily,
                unselectedBg = neutralBg,
                unselectedBorder = neutralBorder,
                unselectedText = neutralText
            )
        }

        // Orta Alan: Seçili Paletin 20 Rengi (2 Sıra x 10 Sütun)
        StudioColorCubes(
            palette = currentPalette.colors,
            selectedColor = selectedColor,
            onColorSelected = onColorSelected,
            themeColor = themeColor,
            cubeHeight = colorCubeHeight,
            includeTransparentOptions = includeTransparentOptions
        )

        // Alt Satır (İsteğe Bağlı): HEX & R / G / B Kutuları
        if (showHexAndRgbInputs) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactHexInputBox(
                    value = hexInputText,
                    activeColorPreview = selectedColor,
                    themeColor = themeColor,
                    onValueChange = { newHex ->
                        hexInputText = newHex
                        val clean = newHex.trim().removePrefix("#")
                        if (clean.length == 6 || clean.length == 8) {
                            parseHexColorOrNull("#$clean")?.let(onColorSelected)
                        }
                    },
                    onApply = {
                        parseHexColorOrNull(hexInputText)?.let(onColorSelected)
                    },
                    labelColor = labelColor,
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    swatchBorderColor = neutralBorder,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(1.35f)
                )

                CompactRgbChannelBox(
                    channelName = "R",
                    value = (selectedColor.red * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFFEF4444),
                    onValueChange = { r ->
                        onColorSelected(Color(r / 255f, selectedColor.green, selectedColor.blue, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )

                CompactRgbChannelBox(
                    channelName = "G",
                    value = (selectedColor.green * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF22C55E),
                    onValueChange = { g ->
                        onColorSelected(Color(selectedColor.red, g / 255f, selectedColor.blue, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )

                CompactRgbChannelBox(
                    channelName = "B",
                    value = (selectedColor.blue * 255f).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF3B82F6),
                    onValueChange = { b ->
                        onColorSelected(Color(selectedColor.red, selectedColor.green, b / 255f, selectedColor.alpha))
                    },
                    textColor = inputTextColor,
                    containerColor = inputContainerColor,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.85f)
                )
            }
        }
    }
}

@Composable
private fun CompactHexInputBox(
    value: String,
    activeColorPreview: Color,
    themeColor: Color,
    onValueChange: (String) -> Unit,
    onApply: () -> Unit,
    labelColor: Color,
    textColor: Color,
    containerColor: Color,
    swatchBorderColor: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "HEX:",
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = labelColor
            )
            Box(
                modifier = Modifier
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(activeColorPreview)
                    .border(1.dp, swatchBorderColor, CircleShape)
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(containerColor)
                    .border(1.dp, themeColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = onValueChange,
                    singleLine = true,
                    cursorBrush = SolidColor(themeColor),
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = textColor
                    ),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("studio_hex_input")
                )
            }

            Surface(
                onClick = onApply,
                shape = RoundedCornerShape(8.dp),
                color = themeColor,
                shadowElevation = 1.dp,
                modifier = Modifier
                    .height(32.dp)
                    .testTag("studio_hex_apply_btn")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 6.dp)
                ) {
                    Text(
                        text = "Uygula",
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 9.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactRgbChannelBox(
    channelName: String,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
    textColor: Color,
    containerColor: Color,
    fontFamily: FontFamily,
    modifier: Modifier = Modifier
) {
    var textValue by remember(value) { mutableStateOf(value.toString()) }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = channelName,
                fontFamily = fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 10.sp,
                color = accentColor
            )
        }

        Spacer(modifier = Modifier.height(3.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(containerColor)
                .border(1.dp, accentColor.copy(alpha = 0.45f), RoundedCornerShape(8.dp))
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            BasicTextField(
                value = textValue,
                onValueChange = { newStr ->
                    val filtered = newStr.filter { it.isDigit() }.take(3)
                    textValue = filtered
                    val num = filtered.toIntOrNull()
                    if (num != null) {
                        onValueChange(num.coerceIn(0, 255))
                    }
                },
                singleLine = true,
                cursorBrush = SolidColor(accentColor),
                textStyle = TextStyle(
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = textColor
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("studio_rgb_$channelName")
            )
        }
    }
}

fun colorToHex6(color: Color): String {
    val argb = color.toArgb()
    return String.format("#%06X", 0xFFFFFF and argb)
}

fun parseHexColorOrNull(raw: String): Color? {
    val clean = raw.trim().removePrefix("#")
    if (clean.length != 6 && clean.length != 8) return null
    return try {
        Color(android.graphics.Color.parseColor("#$clean"))
    } catch (_: Exception) {
        null
    }
}
