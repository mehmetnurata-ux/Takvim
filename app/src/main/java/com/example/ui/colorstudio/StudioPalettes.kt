package com.example.ui.colorstudio

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs

data class StudioPalette(
    val id: Int,
    val name: String,
    val colors: List<Color>
)

object StudioPalettes {
    val Palette1 = StudioPalette(
        id = 1,
        name = "Klasik",
        colors = listOf(
            Color(0xFFFFFFFF), Color(0xFF000000), Color(0xFF008751), Color(0xFFD32F2F), Color(0xFFFFD700),
            Color(0xFF0F172A), Color(0xFF1E293B), Color(0xFF64748B), Color(0xFFD2D6D7), Color(0xFF0284C7),
            Color(0xFF38BDF8), Color(0xFF06B6D4), Color(0xFF10B981), Color(0xFF84CC16), Color(0xFFEAB308),
            Color(0xFFF97316), Color(0xFFEF4444), Color(0x00FFFFFF), Color(0x0DFFFFFF), Color(0x40FFFFFF)
        )
    )

    val Palette2 = StudioPalette(
        id = 2,
        name = "Canlı & Vurgu",
        colors = listOf(
            Color(0xFF0A192F), Color(0xFF59057B), Color(0xFFAB0E86), Color(0xFFBB2253), Color(0xFFE63946),
            Color(0xFFE01171), Color(0xFFFF007F), Color(0xFF008751), Color(0xFFD32F2F), Color(0xFFFFD500),
            Color(0xFFD4AF37), Color(0xFFFFB300), Color(0xFFE5B869), Color(0xFFC4F226), Color(0xFF00E5FF),
            Color(0xFF0077B6), Color(0xFF8B5CF6), Color(0xFFFF2A85), Color(0xFFFF4E36), Color(0xFFFF6D00)
        )
    )

    val Palette3 = StudioPalette(
        id = 3,
        name = "Pastel & Doğa",
        colors = listOf(
            Color(0xFFE65100), Color(0xFFE9C46A), Color(0xFFB85042), Color(0xFF7986CB), Color(0xFFBA68C8),
            Color(0xFFFF8A80), Color(0xFFFFD180), Color(0xFF6D597A), Color(0xFF8B9D83), Color(0xFFB5C99A),
            Color(0xFF8B3A6C), Color(0xFFC77D9E), Color(0xFF5D7A9E), Color(0xFF8BA4BE), Color(0xFF78909C),
            Color(0xFFC86432), Color(0xFFE8985E), Color(0xFF795548), Color(0xFFA1887F), Color(0xFFD7CCC8)
        )
    )

    val Palette4 = StudioPalette(
        id = 4,
        name = "Açık & Zemin",
        colors = listOf(
            Color(0xFFFFFFFF), Color(0xFFF5E6CA), Color(0xFFBAE6FD), Color(0xFFA7F3D0), Color(0xFFFECDD3),
            Color(0xFFFDE68A), Color(0xFFDDD6FE), Color(0xFFC7D2FE), Color(0xFFCBD5E1), Color(0xFFD9F99D),
            Color(0xFF14B8A6), Color(0xFF0284C7), Color(0xFFEAB308), Color(0xFFF43F5E), Color(0xFFA855F7),
            Color(0xFFFB923C), Color(0xFF22C55E), Color(0xFFD6DFE8), Color(0xFFE0FAFF), Color(0xFFF3E5F5)
        )
    )

    val Palette5 = StudioPalette(
        id = 5,
        name = "Metal & Antrasit",
        colors = listOf(
            Color(0xFF121212), Color(0xFF1E293B), Color(0xFF334155), Color(0xFF475569), Color(0xFF64748B),
            Color(0xFF94A3B8), Color(0xFF1E1B4B), Color(0xFF311B92), Color(0xFF0F172A), Color(0xFF1E3A8A),
            Color(0xFF4C0519), Color(0xFF881337), Color(0xFFBE123C), Color(0xFF064E3B), Color(0xFF047857),
            Color(0xFF155E75), Color(0xFF0E7490), Color(0xFF232B32), Color(0xFF343B42), Color(0xFF1B1D22)
        )
    )

    val Palette6 = StudioPalette(
        id = 6,
        name = "Vurgu & Neon",
        colors = listOf(
            Color(0xFFFDFF00), Color(0xFFFF5F00), Color(0xFFB026FF), Color(0xFFFF3CAC), Color(0xFFFF0055),
            Color(0xFF00E5FF), Color(0xFFA8FF35), Color(0xFFF44336), Color(0xFFFFC107), Color(0xFF00897B),
            Color(0xFFFF9800), Color(0xFF4CAF50), Color(0xFF6574C4), Color(0xFFE91E63), Color(0xFFFFE500),
            Color(0xFF00E676), Color(0xFF7C4DFF), Color(0xFFFF1744), Color(0xFF18FFFF), Color(0xFFFFC400)
        )
    )

    val Palette7 = StudioPalette(
        id = 7,
        name = "Sosyal & Özel",
        colors = listOf(
            Color(0xFF075E55), Color(0xFF26D367), Color(0xFF128C7F), Color(0xFFECE5DD), Color(0xFF742092),
            Color(0xFFCA58BA), Color(0xFFFFB703), Color(0xFF1878F3), Color(0xFF0088CC), Color(0xFFE1306C),
            Color(0xFF833AB4), Color(0xFFFF7C4F), Color(0xFF9D1242), Color(0xFFC74459), Color(0xFF00F2FE),
            Color(0xFFFF0050), Color(0xFF79CE67), Color(0xFF4167B2), Color(0xFF5890FF), Color(0xFFC2DD6C)
        )
    )

    val Palette8 = StudioPalette(
        id = 8,
        name = "Doğa & Mars",
        colors = listOf(
            Color(0xFF2E1C14), Color(0xFF5C3D2E), Color(0xFF8D5B4C), Color(0xFFD4A373), Color(0xFF051923),
            Color(0xFF005F73), Color(0xFF0A9396), Color(0xFF94D2BD), Color(0xFF2D6A4F), Color(0xFF52B788),
            Color(0xFF370617), Color(0xFF9D0208), Color(0xFFD00000), Color(0xFFDC2F02), Color(0xFFE85D04),
            Color(0xFFF48C06), Color(0xFF591C49), Color(0xFF6A040F), Color(0xFF2B0927), Color(0xFF3D1308)
        )
    )

    val allPalettes = listOf(
        Palette1, Palette2, Palette3, Palette4,
        Palette5, Palette6, Palette7, Palette8
    )
}

@Composable
fun PaletteSelectorCubes(
    selectedPalette: Int,
    onPaletteSelected: (Int) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    cubeSize: Dp = 26.dp,
    fontFamily: FontFamily = FontFamily.Default,
    unselectedBg: Color = Color(0xFFF1F5F9),
    unselectedBorder: Color = Color(0xFFCBD5E1),
    unselectedText: Color = Color(0xFF334155)
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioPalettes.allPalettes.forEachIndexed { index, _ ->
            val isSelected = selectedPalette == index
            Box(
                modifier = Modifier
                    .size(cubeSize)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) themeColor else unselectedBg)
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) themeColor else unselectedBorder,
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onPaletteSelected(index) }
                    .testTag("colorstudio_palette_cube_$index"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (cubeSize < 22.dp) 9.sp else 12.sp,
                    color = if (isSelected) Color.White else unselectedText
                )
            }
        }
    }
}

@Composable
fun StudioColorCubes(
    palette: List<Color>,
    selectedColor: Color?,
    onColorSelected: (Color) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    cubeHeight: Dp = 28.dp,
    shapeRadius: Dp = 6.dp,
    includeTransparentOptions: Boolean = true
) {
    val displayColors = if (includeTransparentOptions) palette else palette.filter { it.alpha >= 0.9f }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        displayColors.take(20).chunked(10).forEachIndexed { rowIdx, rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowColors.forEachIndexed { colIdx, col ->
                    val globalIdx = rowIdx * 10 + colIdx
                    val isGlass = col.alpha < 0.9f
                    val isSel = selectedColor != null &&
                        abs(col.red - selectedColor.red) < 0.02f &&
                        abs(col.green - selectedColor.green) < 0.02f &&
                        abs(col.blue - selectedColor.blue) < 0.02f &&
                        abs(col.alpha - selectedColor.alpha) < 0.04f
                    val darkness = 1 - (0.299 * col.red + 0.587 * col.green + 0.114 * col.blue)
                    val isDark = darkness >= 0.5

                    Surface(
                        onClick = { onColorSelected(col) },
                        shape = RoundedCornerShape(shapeRadius),
                        color = if (isGlass) Color(0xFF1E293B) else col,
                        border = BorderStroke(
                            width = if (isSel) 2.5.dp else 1.dp,
                            color = if (isSel) themeColor else if (isGlass) Color(0xFF38BDF8) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(cubeHeight)
                            .shadow(if (isSel) 2.dp else 0.dp, RoundedCornerShape(shapeRadius))
                            .testTag("colorstudio_cube_$globalIdx")
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(col),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGlass) {
                                Text(
                                    text = "✦",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Seçili",
                                    tint = if (!isGlass && !isDark) Color(0xFF0F172A) else Color.White,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
                repeat((10 - rowColors.size).coerceAtLeast(0)) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}
