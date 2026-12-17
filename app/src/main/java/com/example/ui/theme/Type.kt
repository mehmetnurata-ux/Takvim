package com.example.ui.theme

import androidx.compose.ui.text.font.Font
import com.example.R
import androidx.compose.material3.Typography
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp

val VarelaFontFamily = FontFamily(Font(R.font.varela))
val SeyhHamdullahFontFamily = FontFamily.Default

val SeyhHamdullahMushafFontFamily = FontFamily(Font(R.font.seyhhamdullahmushaf))

val LocalArabicFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }
val LocalTurkishFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }
val LocalActualTurkishFontFamily = compositionLocalOf<FontFamily> { FontFamily.Default }

data class FontOption(
    val id: String,
    val name: String,
    val fontFamily: FontFamily,
    val previewText: String,
    val previewFontSize: Int = 18
)

val defaultArabicFontOptions = listOf(
    FontOption(
        id = "arabic_default",
        name = "Arapça (Varsayılan)",
        fontFamily = FontFamily.Default,
        previewText = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
        previewFontSize = 18
    ),
    FontOption(
        id = "arabic_seyh_mushaf",
        name = "Şeyh Hamdullah",
        fontFamily = SeyhHamdullahMushafFontFamily,
        previewText = "بِسْمِ اللَّهِ الرَّحْمَنِ الرَّحِيمِ",
        previewFontSize = 18
    )
)

val defaultTurkishFontOptions = listOf(
    FontOption(
        id = "turkish_default",
        name = "Türkçe (Varsayılan)",
        fontFamily = FontFamily.Default,
        previewText = "Örnek Başlık ve Metin",
        previewFontSize = 14
    ),
    FontOption(
        id = "turkish_valera",
        name = "Valera",
        fontFamily = VarelaFontFamily,
        previewText = "Örnek Başlık ve Metin",
        previewFontSize = 14
    )
)

val Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Light,
        fontSize = 68.sp,
        lineHeight = 74.sp
    ),
    displayMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 45.sp,
        lineHeight = 52.sp
    ),
    displaySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 36.sp,
        lineHeight = 44.sp
    ),
    headlineLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.5.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
