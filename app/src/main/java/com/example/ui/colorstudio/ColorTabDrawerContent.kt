package com.example.ui.colorstudio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ColorTargetOption(
    val id: String,
    val label: String
)

/**
 * Çekmece içi tam Renk Sekmesi.
 * targetOptions boş bırakılırsa yalnızca Sıfırla butonu görünür.
 */
@Composable
fun ColorTabDrawerContent(
    themeColor: Color,
    palette: DrawerPalette,
    activeColor: Color,
    onColorSelected: (Color) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
    targetOptions: List<ColorTargetOption> = emptyList(),
    selectedTargetId: String? = targetOptions.firstOrNull()?.id,
    onSelectTarget: (String) -> Unit = {},
    includeTransparentOptions: Boolean = true,
    showPaletteName: Boolean = false,
    showHexAndRgbInputs: Boolean = true,
    equalWidthTargets: Boolean = false,
    cubeHeight: Dp = 28.dp,
    infoLabel: String? = null,
    fontFamily: FontFamily = FontFamily.Default
) {
    var selectedPaletteIndex by remember { mutableIntStateOf(0) }
    var hexInputText by remember(activeColor) { mutableStateOf(serbestColorToHex(activeColor)) }

    val currentPalette = StudioPalettes.allPalettes.getOrNull(selectedPaletteIndex)
        ?: StudioPalettes.Palette1

    fun applyColor(newColor: Color) {
        onColorSelected(newColor)
        hexInputText = serbestColorToHex(newColor)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(start = 4.dp, end = 4.dp, bottom = LocalDrawerBottomPadding.current),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            // Satır 1: Hedef Çipleri (veya bilgi etiketi) + Kırmızı Sıfırla Düğmesi
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .then(if (equalWidthTargets) Modifier else Modifier.horizontalScroll(rememberScrollState())),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (targetOptions.isNotEmpty()) {
                        targetOptions.forEach { target ->
                            val isSel = selectedTargetId == target.id
                            Surface(
                                onClick = { onSelectTarget(target.id) },
                                shape = RoundedCornerShape(6.dp),
                                color = if (isSel) palette.selectedBtnBg else palette.neutralBtnBg,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSel) palette.selectedBtnBorder else palette.neutralBtnBorder
                                ),
                                modifier = Modifier
                                    .then(if (equalWidthTargets) Modifier.weight(1f) else Modifier)
                                    .height(28.dp)
                                    .testTag("renk_target_${target.id}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .padding(horizontal = if (equalWidthTargets) 3.dp else 9.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = target.label,
                                        fontFamily = fontFamily,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSel) palette.selectedBtnText else palette.neutralBtnText,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    } else if (!infoLabel.isNullOrBlank()) {
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(activeColor)
                                .border(1.dp, palette.neutralBtnBorder, CircleShape)
                        )
                        Text(
                            text = infoLabel,
                            fontFamily = fontFamily,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = palette.secondaryTextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                StandardResetButton(
                    onClick = onReset,
                    contentDescription = "Renkleri sıfırla",
                    height = 28.dp,
                    horizontalPadding = 8.dp,
                    fontFamily = fontFamily,
                    modifier = Modifier.testTag("renk_reset_button")
                )
            }

            // Satır 2: (İsteğe bağlı palet adı) + 1..8 Palet Küpleri
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (showPaletteName) Arrangement.SpaceBetween else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showPaletteName) {
                    Text(
                        text = currentPalette.name,
                        fontFamily = fontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.secondaryTextColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    )
                }

                PaletteSelectorCubes(
                    selectedPalette = selectedPaletteIndex,
                    onPaletteSelected = { selectedPaletteIndex = it },
                    themeColor = themeColor,
                    cubeSize = 22.dp,
                    fontFamily = fontFamily,
                    unselectedBg = palette.neutralBtnBg,
                    unselectedBorder = palette.neutralBtnBorder,
                    unselectedText = palette.neutralBtnText
                )
            }

            // Satır 3: 2×10 Renk Küpleri Izgarası
            StudioColorCubes(
                palette = currentPalette.colors,
                selectedColor = activeColor,
                onColorSelected = { applyColor(it) },
                themeColor = themeColor,
                cubeHeight = cubeHeight,
                includeTransparentOptions = includeTransparentOptions
            )
        }

        // Satır 4: HEX + R / G / B Kutuları
        if (showHexAndRgbInputs) {
            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                EngineInputBox(
                    label = "HEX:",
                    value = hexInputText,
                    themeColor = themeColor,
                    activeColorPreview = activeColor,
                    onValueChange = { newHex ->
                        hexInputText = newHex
                        val clean = newHex.replace("#", "").trim()
                        if (clean.length == 6 || clean.length == 8) {
                            serbestParseHexToColor(clean)?.let { applyColor(it) }
                        }
                    },
                    onApply = {
                        serbestParseHexToColor(hexInputText)?.let { applyColor(it) }
                    },
                    labelColor = palette.inputLabelColor,
                    textColor = palette.inputTextColor,
                    containerColor = palette.inputContainerBg,
                    swatchBorderColor = palette.neutralBtnBorder,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(1.3f)
                )

                RgbChannelBox(
                    channelName = "R",
                    value = (activeColor.red * 255).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFFEF4444),
                    onValueChange = { rVal ->
                        applyColor(Color(rVal / 255f, activeColor.green, activeColor.blue, activeColor.alpha))
                    },
                    textColor = palette.inputTextColor,
                    containerColor = palette.inputContainerBg,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.9f)
                )

                RgbChannelBox(
                    channelName = "G",
                    value = (activeColor.green * 255).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF22C55E),
                    onValueChange = { gVal ->
                        applyColor(Color(activeColor.red, gVal / 255f, activeColor.blue, activeColor.alpha))
                    },
                    textColor = palette.inputTextColor,
                    containerColor = palette.inputContainerBg,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.9f)
                )

                RgbChannelBox(
                    channelName = "B",
                    value = (activeColor.blue * 255).toInt().coerceIn(0, 255),
                    accentColor = Color(0xFF3B82F6),
                    onValueChange = { bVal ->
                        applyColor(Color(activeColor.red, activeColor.green, bVal / 255f, activeColor.alpha))
                    },
                    textColor = palette.inputTextColor,
                    containerColor = palette.inputContainerBg,
                    fontFamily = fontFamily,
                    modifier = Modifier.weight(0.9f)
                )
            }
        }
    }
}

@Composable
fun StandardResetButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "Sıfırla",
    contentDescription: String = text,
    height: Dp = 26.dp,
    horizontalPadding: Dp = 7.dp,
    iconSize: Dp = 12.dp,
    fontSize: TextUnit = 10.sp,
    shapeRadius: Dp = 8.dp,
    fontFamily: FontFamily = FontFamily.Default
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(shapeRadius),
        color = Color(0xFFDC2626),
        border = BorderStroke(1.dp, Color(0xFFB91C1C)),
        modifier = modifier.height(height)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = contentDescription,
                modifier = Modifier.size(iconSize),
                tint = Color.White
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
                text = text,
                fontFamily = fontFamily,
                fontSize = fontSize,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
fun EngineInputBox(
    label: String,
    value: String,
    themeColor: Color,
    activeColorPreview: Color,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onApply: (() -> Unit)? = null,
    labelColor: Color = Color(0xFF334155),
    textColor: Color = Color(0xFF0F172A),
    containerColor: Color = Color(0xFFF8FAFC),
    swatchBorderColor: Color = Color(0xFFCBD5E1),
    fontFamily: FontFamily = FontFamily.Default
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = labelColor
                )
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
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (onApply != null) {
                Surface(
                    onClick = onApply,
                    shape = RoundedCornerShape(8.dp),
                    color = themeColor,
                    shadowElevation = 1.dp,
                    modifier = Modifier.height(32.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 6.dp)
                    ) {
                        Text(
                            text = "Uygula",
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RgbChannelBox(
    channelName: String,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    textColor: Color = Color(0xFF0F172A),
    containerColor: Color = Color(0xFFF8FAFC),
    fontFamily: FontFamily = FontFamily.Default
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
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    color = accentColor
                )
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
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

fun serbestParseHexToColor(input: String): Color? {
    val clean = input.replace("#", "").trim()
    return try {
        when (clean.length) {
            6, 8 -> Color(android.graphics.Color.parseColor("#$clean"))
            3 -> {
                val expanded = clean.map { "$it$it" }.joinToString("")
                Color(android.graphics.Color.parseColor("#$expanded"))
            }
            else -> null
        }
    } catch (_: Exception) {
        null
    }
}

fun serbestColorToHex(color: Color): String {
    val r = (color.red * 255).toInt().coerceIn(0, 255)
    val g = (color.green * 255).toInt().coerceIn(0, 255)
    val b = (color.blue * 255).toInt().coerceIn(0, 255)
    return String.format("#%02X%02X%02X", r, g, b)
}

fun serbestIsColorDark(color: Color): Boolean {
    return color.luminance() < 0.197f
}
