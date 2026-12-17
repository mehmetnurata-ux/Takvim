package com.example.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

/**
 * Zemin ve Metin Renkleri Arasında Otomatik Akıllı Kontrast ve Uyumluluk Motoru.
 * Kapak veya okuma zemini kırmızı, bordo, sarı vb. tonlarda seçildiğinde;
 * Lafzatullâh ve Ayırıcı simgelerinin zemin rengiyle kaybolmasını (kamufle olmasını) önler.
 */
object ColorContrastHelper {

    /**
     * WCAG 2.1 Bağıl Parlaklık (Relative Luminance) Hesabı.
     */
    fun calculateLuminance(color: Color): Float {
        fun channel(c: Float): Float {
            return if (c <= 0.03928f) c / 12.92f else Math.pow(((c + 0.055) / 1.055), 2.4).toFloat()
        }
        return 0.2126f * channel(color.red) + 0.7152f * channel(color.green) + 0.0722f * channel(color.blue)
    }

    /**
     * WCAG Kontrast Oranı (1.0 - 21.0).
     */
    fun calculateContrastRatio(foreground: Color, background: Color): Float {
        val lum1 = calculateLuminance(foreground)
        val lum2 = calculateLuminance(background)
        val brightest = maxOf(lum1, lum2)
        val darkest = minOf(lum1, lum2)
        return (brightest + 0.05f) / (darkest + 0.05f)
    }

    /**
     * İki rengin renk tekerleğindeki ton (Hue) ve doygunluk yakınlığını tespit eder.
     */
    fun isSimilarHueOrLowContrast(foreground: Color, background: Color): Boolean {
        val hsv1 = FloatArray(3)
        val hsv2 = FloatArray(3)
        android.graphics.Color.colorToHSV(foreground.toArgb(), hsv1)
        android.graphics.Color.colorToHSV(background.toArgb(), hsv2)

        val hueDiff = Math.abs(hsv1[0] - hsv2[0])
        val circularHueDiff = minOf(hueDiff, 360f - hueDiff)
        val contrast = calculateContrastRatio(foreground, background)

        // Eğer renk tonları birbirine çok yakınsa (45 derece altı) ve ikisi de belirgin doygunluktaysa
        val isSameHueFamily = circularHueDiff < 45f && hsv1[1] > 0.25f && hsv2[1] > 0.20f

        return isSameHueFamily || contrast < 2.5f
    }

    /**
     * Arka plan rengine göre en mükemmel, yüksek kontrastlı Lafzatullâh rengini döndürür.
     * Kırmızı/Bordo/Turuncu zeminlerde kaybolmamak için kart üzerindeki beyaz metinle aynı Saf Beyaz (#FFFFFF) olur.
     */
    fun getAdaptiveAllahColorHex(backgroundColor: Color?, baseTextColor: Color = Color.White): String {
        if (backgroundColor == null) return "#FF3B30"

        val defaultRed = Color(0xFFFF3B30)
        if (isSimilarHueOrLowContrast(defaultRed, backgroundColor)) {
            return if (baseTextColor == Color.White) {
                "#FFFFFF" // Kart üstündeki beyaz yazıyla aynı net saf beyaz
            } else {
                val bgLum = calculateLuminance(backgroundColor)
                if (bgLum < 0.40f) "#FBBF24" else "#FFFFFF"
            }
        }
        return "#FF3B30"
    }

    /**
     * Arka plan rengine göre ayırıcı simge ve içindeki rakamın rengini adapte eder.
     * Sarı/Altın zemin üstüne altın simge veya kırmızı zemin üstüne kırmızı simge seçildiğinde
     * koyu renge dönmek yerine doğrudan karttaki yazı ile aynı renk (Saf Beyaz) olur.
     */
    fun getAdaptiveSeparatorColor(
        chosenColor: Color,
        backgroundColor: Color?,
        baseTextColor: Color = Color.White
    ): Color {
        if (backgroundColor == null) return chosenColor

        if (isSimilarHueOrLowContrast(chosenColor, backgroundColor)) {
            // Kartın ana metni beyaz ise (tüm kartlarda olduğu gibi),
            // zeminle çakışan ayırıcılar ve içindeki sayılar doğrudan yazı ile aynı renk (Saf Beyaz) olur!
            if (baseTextColor == Color.White) {
                return Color.White
            }
            val bgLum = calculateLuminance(backgroundColor)
            return if (bgLum < 0.50f) Color.White else Color(0xFF0F172A)
        }
        return chosenColor
    }
}
