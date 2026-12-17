package com.example.ui.theme

import androidx.compose.ui.graphics.Color

val BluePrimary = Color(0xFF2264E5)
val BluePrimaryLight = Color(0xFF60A5FA)
val BluePrimaryDark = Color(0xFF1D4ED8)
val CardCounterOrange = Color(0xFFFF6B35)

// Pure White Application Palette
val PureWhite = Color(0xFFFFFFFF)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceContainerLight = Color(0xFFFFFFFF)
val SurfaceContainerHighest = Color(0xFFF1F5F9)
val OnSurfaceLight = Color(0xFF0F172A)
val OnSurfaceVariantLight = Color(0xFF64748B)

// White Navigation Bar
val NavBackgroundWhite = Color(0xFFFFFFFF)
val NavBorderColor = Color(0xFFE2E8F0)
val NavIconInactive = Color(0xFF0F172A)

val SearchBarBg = Color(0xFFF1F5F9)

data class AppThemeColor(
    val id: String,
    val name: String,
    val color: Color
)

// 7 Theme & Card Cover Colors (Varsayılan Uygulama Teması: Koyu Antrasit + 6 canlı renk)
val AppThemeColors = listOf(
    AppThemeColor("slate", "Koyu", Color(0xFF1E293B)),     // 1. En baştaki koyu renk
    AppThemeColor("blue", "Mavi", Color(0xFF2264E5)),       // 2. Canlı Mavi (Uygulama Başlığı)
    AppThemeColor("green", "Yeşil", Color(0xFF00C16C)),     // 3. Canlı Yeşil (Temalar ve Görünüm)
    AppThemeColor("yellow", "Hardal", Color(0xFFF59E0B)),   // 4. Canlı Sarı/Hardal (Yazı Tipleri)
    AppThemeColor("purple", "Mor", Color(0xFF9855F6)),      // 5. Canlı Mor (Sayfa ve Kart Görünümü)
    AppThemeColor("pink", "Pembe", Color(0xFFEB3B5A)),      // 6. Canlı Pembe (Bildirim ve Sesler)
    AppThemeColor("orange", "Sarı", Color(0xFFFFD000))   // 7. Canlı Sarı (#FFD000)
)

// Canlı Renk Uygulama Teması Paleti (Koyudan Açığa Doğru Sıralı 7 Renk)
val VibrantAppThemeColors = listOf(
    AppThemeColor("vibrant_1", "Navy Blue", Color(0xFF0A192F)), // 1. Koyu Navy Blue (#0A192F)
    AppThemeColor("vibrant_2", "Koyu Mor", Color(0xFF59057B)), // 2. Koyu mor (#59057B)
    AppThemeColor("vibrant_3", "Magenta", Color(0xFFAB0E86)),  // 3. Magenta (#AB0E86)
    AppThemeColor("vibrant_4", "Vişne", Color(0xFFBB2253)),    // 4. Koyu vişne (#BB2253)
    AppThemeColor("vibrant_5", "Kızıl", Color(0xFFC70D3A)),    // 5. Kızıl kırmızı (#C70D3A)
    AppThemeColor("vibrant_6", "Fuşya", Color(0xFFE01171)),    // 6. Canlı fuşya (#E01171)
    AppThemeColor("vibrant_7", "Pembe", Color(0xFFEC185D))     // 7. En açık pembe (#EC185D)
)

// 1. Kapak Renk Paleti (Canlı Kapak Paleti - Koyudan Açığa Doğru Sıralı)
val CoverPalette1Colors = listOf(
    Color(0xFF0A192F), // 1. Koyu Navy Blue (#0A192F)
    Color(0xFF59057B), // 2. Koyu mor (#59057B)
    Color(0xFFAB0E86), // 3. Magenta (#AB0E86)
    Color(0xFFBB2253), // 4. Koyu vişne (#BB2253)
    Color(0xFFC70D3A), // 5. Kızıl kırmızı (#C70D3A)
    Color(0xFFE01171), // 6. Canlı fuşya (#E01171)
    Color(0xFFEC185D)  // 7. En açık pembe (#EC185D)
)

// 2. Kapak Renk Paleti (Koyu Kapak Paleti - Navy Blue, Antrasit & Bordo Tonları)
val CoverPalette2Colors = listOf(
    Color(0xFF0A192F), // 1. Koyu Navy Blue (#0A192F)
    Color(0xFF1A365D), // 2. Klasik Navy Blue (#1A365D)
    Color(0xFF2D3748), // 3. Koyu Antrasit (#2D3748)
    Color(0xFF3F4E5A), // 4. Antrasit Çelik (#3F4E5A)
    Color(0xFF540D18), // 5. Koyu Bordo (#540D18)
    Color(0xFF781826), // 6. Klasik Bordo (#781826)
    Color(0xFF8C253B)  // 7. Canlı Bordo (#8C253B)
)

// 3. Kapak Renk Paleti (Metal Kapak Paleti - Koyu & Zengin Metal Tonları)
val CoverPaletteMetalColors = listOf(
    Color(0xFF232B32), // 1. Koyu Titanyum Çelik (#232B32)
    Color(0xFF343B42), // 2. Koyu Gunmetal Tabanca Metali (#343B42)
    Color(0xFF4A525A), // 3. Koyu Antrasit Çelik (#4A525A)
    Color(0xFF3A424A), // 4. Koyu Çelik Duman (#3A424A)
    Color(0xFF2E353D), // 5. Koyu Volkanik Metal (#2E353D)
    Color(0xFF2A3A4A), // 6. Koyu Oksit Kobalt Metal (#2A3A4A)
    Color(0xFF1B1D22)  // 7. Derin Karbon Platin (#1B1D22)
)

// 28 Colors from all 4 Cover Palettes for Mixed Mode
val MixedCardColors = CoverPalette1Colors + AppThemeColors.map { it.color } + CoverPalette2Colors + CoverPaletteMetalColors

// 1. Vurgu Renk Paleti (Basılı tut seç ve kopyala modülünün orijinal 7 rengi)
val HighlightPalette1Colors = listOf(
    Color(0xFFF44336), // Kırmızı
    Color(0xFFFFEB3B), // Sarı
    Color(0xFF00BCD4), // Siyan
    Color(0xFFFF9800), // Turuncu
    Color(0xFF4CAF50), // Yeşil
    Color(0xFF6574C4), // Mavi
    Color(0xFFE91E63)  // Pembe
)

// 2. Vurgu Renk Paleti (Neon Paleti)
val HighlightPalette2Colors = listOf(
    Color(0xFFFDFF00), // 1. Lemon Glacier (#FDFF00)
    Color(0xFFFF5F00), // 2. Neon Turuncu (#FF5F00)
    Color(0xFFB026FF), // 3. Neon Mor (#B026FF)
    Color(0xFFFF3CAC), // 4. Elektrik Fuşya (#FF3CAC)
    Color(0xFFEC185D), // 5. Parlak Pembe (#EC185D)
    Color(0xFF00E5FF), // 6. Canlı Siyan (#00E5FF)
    Color(0xFFA8FF35)  // 7. Parlak Lime (#A8FF35)
)

fun getAppThemeColor(id: String): AppThemeColor {
    if (id.startsWith("custom_")) {
        val hex = id.removePrefix("custom_")
        val cleanHex = if (hex.startsWith("#")) hex else "#$hex"
        try {
            val parsedColor = Color(android.graphics.Color.parseColor(cleanHex))
            return AppThemeColor(id, "Özel", parsedColor)
        } catch (e: Exception) {
            // fallback
        }
    }
    return AppThemeColors.find { it.id == id }
        ?: VibrantAppThemeColors.find { it.id == id }
        ?: AppThemeColors[0] // Default: Slate (Koyu)
}
