package com.example.util

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CardCounterOrange
import com.example.ui.theme.HighlightPalette2Colors
import com.example.ui.theme.StudioPalette
import com.example.ui.theme.StudioPalettes
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.PI
import kotlin.math.cos

/**
 * Kart Saati, Yatay Masaüstü Saati ve Uyku Barı Renk Paletleri:
 * - Asil Koyu: Beyaz, Siyah, Altın Sarı, Mercan Kor, Safir Mavi, Zümrüt Yeşil (+ Oto)
 * - Neon Paleti: HighlightPalette2Colors (7 neon renk)
 * - 8 Palet Modülü: Palet 1 ("Saat & Uyku") tüm mevcut tanımlı saat + uyku barı renklerini korur,
 *   Palet 2..8 ise StudioPalettes ile tam uyumludur.
 */
object ClockColorPalettes {
    val asilKoyuColors: List<Pair<String, Color>> = listOf(
        "pt_dark_1" to Color(0xFFFFFFFF), // Saf Beyaz
        "pt_dark_2" to Color(0xFF000000), // Saf Siyah
        "pt_dark_3" to Color(0xFFF6CE3E), // Altın Sarı
        "pt_dark_4" to Color(0xFFFF4E36), // Mercan Kor
        "pt_dark_6" to Color(0xFF3B82F6), // Asil Safir Mavi
        "pt_dark_7" to Color(0xFF10B981)  // Asil Zümrüt Yeşil
    )

    val vurgu2Colors: List<Pair<String, Color>> = HighlightPalette2Colors.mapIndexed { idx, color ->
        "pt_vib_${idx + 1}" to color
    }

    val deskAndSleepPalette1 = StudioPalette(
        id = 1,
        name = "Saat & Takip",
        colors = listOf(
            // 1. Satır (10 Renk): Mevcut Asil Koyu saat renkleri + Uyku Barı varsayılanları
            Color(0xFFFFFFFF), // Saf Beyaz (pt_dark_1)
            Color(0xFF000000), // Saf Siyah (pt_dark_2)
            Color(0xFFF6CE3E), // Altın Sarı (pt_dark_3)
            Color(0xFFFF4E36), // Mercan Kor (pt_dark_4)
            Color(0xFF3B82F6), // Safir Mavi (pt_dark_6 / Uyku Barı Mavi)
            Color(0xFF10B981), // Zümrüt Yeşil (pt_dark_7 / Uyku Barı Yeşil)
            CardCounterOrange, // Uyku Turuncu (#FF6B35 - Varsayılan Uyku Barı)
            Color(0xFF8B5CF6), // Mor (Uyku Barı Mor)
            Color(0xFFEF4444), // Mercan Kırmızı (Uyku Barı Mercan)
            Color(0xFFF59E0B), // Kehribar Altın
            // 2. Satır (10 Renk): Mevcut 7 Neon saat rengi + 3 tamamlayıcı renk
            HighlightPalette2Colors[0], // Lemon Glacier (#FDFF00)
            HighlightPalette2Colors[1], // Neon Turuncu (#FF5F00)
            HighlightPalette2Colors[2], // Neon Mor (#B026FF)
            HighlightPalette2Colors[3], // Elektrik Fuşya (#FF3CAC)
            HighlightPalette2Colors[4], // Parlak Pembe (#EC185D)
            HighlightPalette2Colors[5], // Canlı Siyan (#00E5FF)
            HighlightPalette2Colors[6], // Parlak Lime (#A8FF35)
            Color(0xFF0284C7), // Canlı Mavi
            Color(0xFF06B6D4), // Turkuaz
            Color(0xFF64748B)  // Antrasit Gri
        )
    )

    val deskAndSleepPalettes: List<StudioPalette> = listOf(
        deskAndSleepPalette1,
        StudioPalettes.Palette2,
        StudioPalettes.Palette3,
        StudioPalettes.Palette4,
        StudioPalettes.Palette5,
        StudioPalettes.Palette6,
        StudioPalettes.Palette7,
        StudioPalettes.Palette8
    )

    fun resolveColorOrNull(colorId: String): Color? {
        if (colorId == "auto" || colorId.isBlank()) return null
        asilKoyuColors.firstOrNull { it.first == colorId }?.second?.let { return it }
        vurgu2Colors.firstOrNull { it.first == colorId }?.second?.let { return it }
        if (colorId.startsWith("#")) {
            return try {
                Color(android.graphics.Color.parseColor(colorId))
            } catch (_: Exception) {
                null
            }
        }
        return null
    }

    fun colorLabel(colorId: String): String = when (colorId.uppercase(Locale.US)) {
        "PT_DARK_1", "#FFFFFF" -> "Saf Beyaz"
        "PT_DARK_2", "#000000" -> "Saf Siyah"
        "PT_DARK_3", "#F6CE3E" -> "Altın Sarı"
        "PT_DARK_4", "#FF4E36" -> "Mercan Kor"
        "PT_DARK_6", "#3B82F6" -> "Safir Mavi"
        "PT_DARK_7", "#10B981" -> "Zümrüt Yeşil"
        "PT_VIB_1", "#FDFF00" -> "Limon Sarı"
        "PT_VIB_2", "#FF5F00" -> "Neon Turuncu"
        "PT_VIB_3", "#B026FF" -> "Neon Mor"
        "PT_VIB_4", "#FF3CAC" -> "Elektrik Fuşya"
        "PT_VIB_5", "#EC185D" -> "Parlak Pembe"
        "PT_VIB_6", "#00E5FF" -> "Canlı Siyan"
        "PT_VIB_7", "#A8FF35" -> "Parlak Lime"
        "#FF6B35" -> "Takip Turuncu"
        "#8B5CF6" -> "Mor"
        "#EF4444" -> "Mercan"
        else -> if (colorId.startsWith("#")) colorId.uppercase(Locale.US) else "Otomatik"
    }

    fun deskClockPalette(isWhiteBackground: Boolean): List<Pair<String, Color>> {
        val excludedId = if (isWhiteBackground) "pt_dark_1" else "pt_dark_2"
        return (asilKoyuColors + vurgu2Colors).filterNot { it.first == excludedId }
    }

    fun stepDeskClockColor(
        currentId: String,
        step: Int,
        isWhiteBackground: Boolean
    ): String {
        val options = deskClockPalette(isWhiteBackground)
        if (options.isEmpty()) return "auto"
        val currentIdx = options.indexOfFirst { it.first == currentId }.let { idx ->
            if (idx >= 0) idx else 0
        }
        val nextIdx = ((currentIdx + step) % options.size + options.size) % options.size
        return options[nextIdx].first
    }
}

data class LunarPhaseSnapshot(
    val illuminationPercent: Int,
    val isWaxing: Boolean,
    val phaseName: String
)

object LunarPhaseCalculator {
    private val REFERENCE_NEW_MOON = LocalDate.of(2000, 1, 6)
    private const val SYNODIC_MONTH = 29.53058867

    fun forDate(date: LocalDate): LunarPhaseSnapshot {
        val daysSince = ChronoUnit.DAYS.between(REFERENCE_NEW_MOON, date).toDouble()
        val cyclePos = ((daysSince % SYNODIC_MONTH) + SYNODIC_MONTH) % SYNODIC_MONTH
        val phaseFraction = cyclePos / SYNODIC_MONTH // 0.0 = Yeni Ay, 0.5 = Dolunay
        val illumination = ((1.0 - cos(2.0 * PI * phaseFraction)) * 50.0).toInt().coerceIn(0, 100)
        val isWaxing = phaseFraction <= 0.5
        val phaseName = when {
            phaseFraction < 0.04 || phaseFraction >= 0.96 -> "Yeni Ay"
            phaseFraction < 0.22 -> "Hilâl"
            phaseFraction < 0.29 -> "İlk Dördün"
            phaseFraction < 0.46 -> "Büyüyen Ay"
            phaseFraction < 0.54 -> "Dolunay"
            phaseFraction < 0.71 -> "Küçülen Ay"
            phaseFraction < 0.78 -> "Son Dördün"
            else -> "Son Hilâl"
        }
        return LunarPhaseSnapshot(
            illuminationPercent = illumination,
            isWaxing = isWaxing,
            phaseName = phaseName
        )
    }
}
