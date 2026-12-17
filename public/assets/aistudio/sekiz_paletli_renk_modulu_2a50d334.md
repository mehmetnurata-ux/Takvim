# 8 Paletli Renk Modülü (Bağımsız Jetpack Compose Paketi)

Bu dosya, projedeki **8 paletli renk sistemini** (`StudioPalettes`, `1..8` palet seçici küpleri, `2×10` standart renk küpleri ve isteğe bağlı kompakt `HEX + R/G/B` motoru) **projeye özel bağımlılıklardan tamamen arındırılmış** şekilde içerir.

Diğer uygulamadaki **Widget Stüdyosu**, **Kapak Renkleri** veya herhangi bir renk seçici alanına doğrudan kopyalayıp entegre edebilirsin.

---

## Özellikler

- **8 Hazır Palet (Toplam 160 Renk):**
  1. `Klasik` (20 renk — son 3 kutu şeffaf/buzlu cam efektleri `✦`)
  2. `Canlı & Vurgu` (20 renk)
  3. `Pastel & Doğa` (20 renk)
  4. `Açık & Zemin` (20 renk)
  5. `Metal & Antrasit` (20 renk)
  6. `Vurgu & Neon` (20 renk)
  7. `Sosyal & Özel` (20 renk)
  8. `Doğa & Mars` (20 renk)
- **`PaletteSelectorCubes`:** `1..8` numaralı palet geçiş küpleri (tema rengi uyumlu, açık/koyu panel renklerine özelleştirilebilir).
- **`StudioColorCubes`:** `2×10` renk küpü ızgarası; cam (`alpha < 0.9f`) renklerde otomatik koyu önizleme + `✦` işareti, seçili renkte kontrastlı `Check` ikonu ve vurgu çerçevesi.
- **Tamamen Bağımsız `HEX + R/G/B` Paneli (İsteğe Bağlı):** `ZeroPaddingOutlinedTextField` veya özel font gerektirmeden, doğrudan `BasicTextField` ile birebir aynı kompakt `32.dp` yüksekliğinde HEX ve R/G/B kutuları.

---

## İçindekiler

1. **`StudioPalettes.kt` — 8 Palet Verisi, `PaletteSelectorCubes` ve `StudioColorCubes`**
2. **`StudioColorPickerPanel.kt` — Hazır Birleşik Palet Seçici & HEX/RGB Motoru**
3. **Widget Stüdyosu ve Kapak Renkleri Entegrasyon Örneği**

---

## 1. `StudioPalettes.kt`

```kotlin
package com.example.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class StudioPalette(
    val id: Int,
    val name: String,
    val colors: List<Color>
)

object StudioPalettes {
    // Palet 1: Klasik Stüdyo Seti (20 Ayırt Edilebilir Net Renk)
    val Palette1 = StudioPalette(
        id = 1,
        name = "Klasik",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFFFFFFF), // Saf Beyaz
            Color(0xFF000000), // Saf Siyah
            Color(0xFF008751), // Zümrüt Yeşil
            Color(0xFFD32F2F), // Bayrak Kırmızısı
            Color(0xFFFFD700), // Sarı
            Color(0xFF0F172A), // Lacivert
            Color(0xFF1E293B), // Antrasit
            Color(0xFF64748B), // Koyu Gri
            Color(0xFFD2D6D7), // Açık Gri
            Color(0xFF0284C7), // Mavi
            // Row 2 (10 Colors - Son 3'ü Şeffaf/Buzlu Cam Seçenekleri)
            Color(0xFF38BDF8), // Açık Mavi
            Color(0xFF06B6D4), // Siyan
            Color(0xFF10B981), // Zümrüt
            Color(0xFF84CC16), // Limon
            Color(0xFFEAB308), // Altın Sarı
            Color(0xFFF97316), // Turuncu
            Color(0xFFEF4444), // Kırmızı
            Color(0x00FFFFFF), // Tam Cam (%100 Şeffaf)
            Color(0x0DFFFFFF), // Ultra İnce Cam (%95 Şeffaf)
            Color(0x40FFFFFF)  // Buzlu Cam (%75 Şeffaf)
        )
    )

    // Palet 2: Canlı Kapak & Lazer Vurgu Serisi (20 Renk)
    val Palette2 = StudioPalette(
        id = 2,
        name = "Canlı & Vurgu",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF0A192F), // Koyu Okyanus Lacivert
            Color(0xFF59057B), // Derin Mor
            Color(0xFFAB0E86), // Orkide Magenta
            Color(0xFFBB2253), // Koyu Vişne
            Color(0xFFE63946), // Parlak Kırmızı
            Color(0xFFE01171), // Canlı Fuşya
            Color(0xFFFF007F), // Sıcak Elektrik Pembe
            Color(0xFF008751), // Zümrüt Yeşili
            Color(0xFFD32F2F), // Canlı Kırmızı
            Color(0xFFFFD500), // Canlı Güneş Sarı
            // Row 2 (10 Colors)
            Color(0xFFD4AF37), // Şampanya Altın
            Color(0xFFFFB300), // Kehribar Sarı
            Color(0xFFE5B869), // Varak Altın
            Color(0xFFC4F226), // Lazer Tenis Yeşili
            Color(0xFF00E5FF), // Elektrik Siyan
            Color(0xFF0077B6), // Safir Mavi
            Color(0xFF8B5CF6), // Elektrik Mor
            Color(0xFFFF2A85), // Neon Fuşya
            Color(0xFFFF4E36), // Mercan Kor
            Color(0xFFFF6D00)  // Enerjik Neon Turuncu
        )
    )

    // Palet 3: Sıcak Tonlar, Doğa, Pastel & Gül Kurusu (20 Renk)
    val Palette3 = StudioPalette(
        id = 3,
        name = "Pastel & Doğa",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFE65100), // Sıcak Yanık Turuncu
            Color(0xFFE9C46A), // Pastel Hardal
            Color(0xFFB85042), // Sıcak Terracotta
            Color(0xFF7986CB), // Yumuşak Lavanta İndigo
            Color(0xFFBA68C8), // Pastel Lavanta Mor
            Color(0xFFFF8A80), // Pastel Mercan Pembe
            Color(0xFFFFD180), // Pastel Şeftali
            Color(0xFF6D597A), // Mürdüm Lavanta
            Color(0xFF8B9D83), // Adaçayı Yeşili
            Color(0xFFB5C99A), // Açık Zeytin Yeşili
            // Row 2 (10 Colors)
            Color(0xFF8B3A6C), // Gül Kurusu
            Color(0xFFC77D9E), // Pembe Kuvars
            Color(0xFF5D7A9E), // Dumanlı Mavi
            Color(0xFF8BA4BE), // Açık Gökyüzü Mavi
            Color(0xFF78909C), // Nötr Mineral Gri
            Color(0xFFC86432), // Kiremit Turuncu
            Color(0xFFE8985E), // Çöl Kumu
            Color(0xFF795548), // Sıcak Karamel
            Color(0xFFA1887F), // Sütlü Kahve
            Color(0xFFD7CCC8)  // Latte
        )
    )

    // Palet 4: Açık Zemin, Krem, Nötr & Pastel Tonları (20 Renk)
    val Palette4 = StudioPalette(
        id = 4,
        name = "Açık & Zemin",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFFFFFFF), // Saf Beyaz
            Color(0xFFF5E6CA), // Sıcak Krem Bej
            Color(0xFFBAE6FD), // Açık Buzul Mavisi
            Color(0xFFA7F3D0), // Taze Nane Yeşili
            Color(0xFFFECDD3), // Tatlı Şeftali Pembesi
            Color(0xFFFDE68A), // Pastel Sıcak Sarı
            Color(0xFFDDD6FE), // Pastel Lavanta Mor
            Color(0xFFC7D2FE), // Soft İndigo Mavisi
            Color(0xFFCBD5E1), // Platin Duman Grisi
            Color(0xFFD9F99D), // Açık Fıstık Yeşili
            // Row 2 (10 Colors)
            Color(0xFF14B8A6), // Canlı Deniz Yeşili
            Color(0xFF0284C7), // Canlı Gök Mavi
            Color(0xFFEAB308), // Parlak Güneş Sarı
            Color(0xFFF43F5E), // Canlı Gül Kırmızı
            Color(0xFFA855F7), // Parlak Mor Vurgu
            Color(0xFFFB923C), // Canlı Mercan Turuncu
            Color(0xFF22C55E), // Taze Bahar Yeşili
            Color(0xFFD6DFE8), // Buzul Beyazı
            Color(0xFFE0FAFF), // Kutup Beyazı
            Color(0xFFF3E5F5)  // Pastel Krem
        )
    )

    // Palet 5: Metal, Antrasit & Bordo Serisi (20 Renk)
    val Palette5 = StudioPalette(
        id = 5,
        name = "Metal & Antrasit",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF121212), // Karbon Siyah
            Color(0xFF1E293B), // Koyu Antrasit Lacivert
            Color(0xFF334155), // Titanyum Gri
            Color(0xFF475569), // Çelik Metali
            Color(0xFF64748B), // Dumanlı Antrasit
            Color(0xFF94A3B8), // Gümüş Platin
            Color(0xFF1E1B4B), // Gece İndigosu
            Color(0xFF311B92), // Derin Safir Mor
            Color(0xFF0F172A), // Gece Mavisi Siyah
            Color(0xFF1E3A8A), // Klasik Navy Mavi
            // Row 2 (10 Colors)
            Color(0xFF4C0519), // Koyu Vişne Bordo
            Color(0xFF881337), // Derin Bordo
            Color(0xFFBE123C), // Canlı Bordo Kırmızı
            Color(0xFF064E3B), // Koyu Zümrüt Petrol
            Color(0xFF047857), // Oksit Petrol Yeşili
            Color(0xFF155E75), // Derin Prusya Mavi
            Color(0xFF0E7490), // Okyanus Çeliği
            Color(0xFF232B32), // Titanyum Çelik
            Color(0xFF343B42), // Gunmetal Tabanca Metali
            Color(0xFF1B1D22)  // Derin Karbon Platin
        )
    )

    // Palet 6: Vurgu & Neon Serisi (20 Renk)
    val Palette6 = StudioPalette(
        id = 6,
        name = "Vurgu & Neon",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFFDFF00), // Lemon Glacier Lazer Sarı
            Color(0xFFFF5F00), // Neon Turuncu
            Color(0xFFB026FF), // Neon Mor
            Color(0xFFFF3CAC), // Elektrik Fuşya
            Color(0xFFFF0055), // Hot Magenta Pembe
            Color(0xFF00E5FF), // Canlı Siyan
            Color(0xFFA8FF35), // Parlak Lime Yeşili
            Color(0xFFF44336), // Canlı Kırmızı
            Color(0xFFFFC107), // Vivid Kehribar
            Color(0xFF00897B), // Derin Turkuaz Yeşili
            // Row 2 (10 Colors)
            Color(0xFFFF9800), // Canlı Sıcak Turuncu
            Color(0xFF4CAF50), // Canlı Çim Yeşili
            Color(0xFF6574C4), // İndigo Mavi
            Color(0xFFE91E63), // Canlı Pembe
            Color(0xFFFFE500), // Elektrik Sarı
            Color(0xFF00E676), // Parlak Neon Yeşil
            Color(0xFF7C4DFF), // Derin Mor
            Color(0xFFFF1744), // Lazer Kırmızı
            Color(0xFF18FFFF), // Lazer Siyan
            Color(0xFFFFC400)  // Kehribar Sarı
        )
    )

    // Palet 7: Sosyal & Özel Tonlar (20 Renk)
    val Palette7 = StudioPalette(
        id = 7,
        name = "Sosyal & Özel",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF075E55), // Koyu Zümrüt
            Color(0xFF26D367), // Canlı Yeşil
            Color(0xFF128C7F), // Teal Yeşil
            Color(0xFFECE5DD), // İpek Krem Zemin
            Color(0xFF742092), // Derin Viola Mor
            Color(0xFFCA58BA), // Canlı Orkide Fuşya
            Color(0xFFFFB703), // Canlı Kehribar Sarı
            Color(0xFF1878F3), // Canlı Mavi
            Color(0xFF0088CC), // Gökyüzü Mavi
            Color(0xFFE1306C), // Fuşya Kırmızı
            // Row 2 (10 Colors)
            Color(0xFF833AB4), // Canlı Mor
            Color(0xFFFF7C4F), // Sıcak Mercan Turuncu
            Color(0xFF9D1242), // Koyu Vişne Çürüğü
            Color(0xFFC74459), // Gül Pembesi
            Color(0xFF00F2FE), // Parlak Siyan
            Color(0xFFFF0050), // Kırmızı Pembe
            Color(0xFF79CE67), // Elma Yeşili
            Color(0xFF4167B2), // Koyu Mavi
            Color(0xFF5890FF), // Açık Gökyüzü Mavisi
            Color(0xFFC2DD6C)  // Fıstık Yeşili
        )
    )

    // Palet 8: Doğa, Kahve, Mars & Gece Tonları (20 Renk)
    val Palette8 = StudioPalette(
        id = 8,
        name = "Doğa & Mars",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF2E1C14), // Espresso Kahve
            Color(0xFF5C3D2E), // Kakao Kahve
            Color(0xFF8D5B4C), // Toprak Tarçın
            Color(0xFFD4A373), // Çöl Kumu Bej
            Color(0xFF051923), // Derin Kutup Gecesi
            Color(0xFF005F73), // Okyanus Turkuazı
            Color(0xFF0A9396), // Deniz Yeşili
            Color(0xFF94D2BD), // Köpük Yeşili
            Color(0xFF2D6A4F), // Orman Yeşili
            Color(0xFF52B788), // Canlı Çam Yeşili
            // Row 2 (10 Colors)
            Color(0xFF370617), // Mars Koyu Bordo
            Color(0xFF9D0208), // Mars Alev Kırmızı
            Color(0xFFD00000), // Mars Kor Kırmızı
            Color(0xFFDC2F02), // Mars Ateş Turuncu
            Color(0xFFE85D04), // Güneş Turuncu
            Color(0xFFF48C06), // Kehribar Turuncu
            Color(0xFF591C49), // Derin Şarap Mürdüm
            Color(0xFF6A040F), // Mars Yakut Kırmızısı
            Color(0xFF2B0927), // Koyu Mürdüm
            Color(0xFF3D1308)  // Koyu Kahve Terracotta
        )
    )

    val allPalettes = listOf(
        Palette1, Palette2, Palette3, Palette4,
        Palette5, Palette6, Palette7, Palette8
    )
}

/**
 * 1..8 numaralı palet değiştirici küpleri.
 */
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
                    .clickable { onPaletteSelected(index) },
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

/**
 * Standart 2x10 Renk Küpleri Grid'i.
 */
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
    val displayColors = if (includeTransparentOptions) {
        palette
    } else {
        // Kapak rengi gibi şeffaf renk istenmeyen yerlerde alpha < 0.9f olanları filtrele
        palette.filter { it.alpha >= 0.9f }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        displayColors.take(20).chunked(10).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowColors.forEach { col ->
                    val isGlass = col.alpha < 0.9f
                    val isSel = (selectedColor == col)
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
            }
        }
    }
}
```

---

## 2. `StudioColorPickerPanel.kt` — Hazır Birleşik Palet Seçici & HEX/RGB Motoru

Hem üstünde palet adı + `1..8` küpleri bulunan hazır modülü, hem de opsiyonel kompakt `HEX` ve `R / G / B` giriş kutularını içerir.

```kotlin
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
    var selectedPaletteIndex by remember {
        mutableIntStateOf(initialPaletteIndex.coerceIn(0, StudioPalettes.allPalettes.lastIndex))
    }

    val currentPalette = StudioPalettes.allPalettes.getOrNull(selectedPaletteIndex)
        ?: StudioPalettes.Palette1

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
                    color = labelColor
                )
            }
            PaletteSelectorCubes(
                selectedPalette = selectedPaletteIndex,
                onPaletteSelected = { selectedPaletteIndex = it },
                themeColor = themeColor,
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
                    modifier = Modifier.fillMaxWidth()
                )
            }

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
                modifier = Modifier.fillMaxWidth()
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
```

---

## 3. Widget Stüdyosu ve Kapak Renkleri Entegrasyon Örneği

### A) Widget Stüdyosu İçin (Cam/Şeffaf Seçenekler + HEX/RGB Açık)
```kotlin
StudioColorPickerPanel(
    selectedColor = widgetColor,
    onColorSelected = { selected ->
        widgetColor = selected
        // Widget arka plan/metin/çerçeve rengini güncelle
    },
    themeColor = MaterialTheme.colorScheme.primary,
    showHexAndRgbInputs = true,
    includeTransparentOptions = true
)
```

### B) Kapak Renkleri İçin (Yalnızca Opak Kapak Renkleri, İsteğe Bağlı Sade Mod)
```kotlin
StudioColorPickerPanel(
    selectedColor = coverColor,
    onColorSelected = { selected ->
        coverColor = selected
        // Kapak rengini kaydet (ör. selected.toArgb())
    },
    themeColor = MaterialTheme.colorScheme.primary,
    showHexAndRgbInputs = false, // İstersen true yapıp HEX/RGB kutularını da açabilirsin
    includeTransparentOptions = false // Kapaklarda şeffaf cam tonlarını gizler
)
```
