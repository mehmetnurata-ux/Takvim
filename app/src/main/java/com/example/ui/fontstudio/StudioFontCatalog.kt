package com.example.ui.fontstudio

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.core.content.res.ResourcesCompat
import com.example.R
import java.util.concurrent.ConcurrentHashMap

enum class StudioTextAlign(val displayName: String) {
    LEFT("Sol"),
    CENTER("Orta"),
    RIGHT("Sağ")
}

enum class StudioFontCategory(val label: String) {
    ALL("Tümü"),
    MODERN("Modern"),
    DISPLAY("Poster"),
    TECH("Tekno"),
    HANDWRITING("El Yazısı"),
    CALLIGRAPHY("Hat & Klasik")
}

data class StudioFontOption(
    val id: String,
    val displayName: String,
    val category: StudioFontCategory,
    val fontResId: Int,
    val fontFamily: FontFamily,
    val sampleText: String = "Örnek Metin"
)

object StudioFontCatalog {
    const val DEFAULT_FONT_ID = "varela"

    val allFonts: List<StudioFontOption> = listOf(
        // Modern
        StudioFontOption("varela", "Varela Round", StudioFontCategory.MODERN, R.font.varela, VarelaFontFamily, "Yumuşak Modern"),
        StudioFontOption("montserrat", "Montserrat", StudioFontCategory.MODERN, R.font.montserrat, MontserratFontFamily, "Keskin & Şık"),
        StudioFontOption("playfair_display", "Playfair Display", StudioFontCategory.MODERN, R.font.playfair_display, PlayfairDisplayFontFamily, "Zarif Dergi"),

        // Kalın & Poster
        StudioFontOption("unbounded", "Unbounded", StudioFontCategory.DISPLAY, R.font.unbounded, UnboundedFontFamily, "GÜÇLÜ BAŞLIK"),
        StudioFontOption("krona_one", "Krona One", StudioFontCategory.DISPLAY, R.font.krona_one, KronaOneFontFamily, "Geniş Poster"),
        StudioFontOption("blackout_midnight", "Blackout Midnight", StudioFontCategory.DISPLAY, R.font.blackout_midnight, BlackoutMidnightFontFamily, "BLOK AFİŞ"),
        StudioFontOption("blackout_2am", "Blackout 2AM", StudioFontCategory.DISPLAY, R.font.blackout_2am, Blackout2AMFontFamily, "KONTRAST"),

        // Tekno & Spor
        StudioFontOption("orbitron", "Orbitron", StudioFontCategory.TECH, R.font.orbitron, OrbitronFontFamily, "FÜTÜRİSTİK"),
        StudioFontOption("audiowide", "Audiowide", StudioFontCategory.TECH, R.font.audiowide, AudiowideFontFamily, "SPOR & HIZ"),
        StudioFontOption("chakra_petch", "Chakra Petch", StudioFontCategory.TECH, R.font.chakra_petch, ChakraPetchFontFamily, "Siber Köşeli"),
        StudioFontOption("michroma", "Michroma", StudioFontCategory.TECH, R.font.michroma, MichromaFontFamily, "TEKNOLOJİ"),
        StudioFontOption("syncopate", "Syncopate", StudioFontCategory.TECH, R.font.syncopate, SyncopateFontFamily, "MİNİMAL"),

        // El Yazısı
        StudioFontOption("dancing_script", "Dancing Script", StudioFontCategory.HANDWRITING, R.font.dancing_script, DancingScriptFontFamily, "Akıcı İmza"),
        StudioFontOption("pacifico", "Pacifico", StudioFontCategory.HANDWRITING, R.font.pacifico, PacificoFontFamily, "Sıcak Fırça"),
        StudioFontOption("caveat", "Caveat", StudioFontCategory.HANDWRITING, R.font.caveat, CaveatFontFamily, "Doğal Not"),
        StudioFontOption("courgette", "Courgette", StudioFontCategory.HANDWRITING, R.font.courgette, CourgetteFontFamily, "Dengeli İtalik"),
        StudioFontOption("satisfy", "Satisfy", StudioFontCategory.HANDWRITING, R.font.satisfy, SatisfyFontFamily, "Klasik Fırça"),
        StudioFontOption("marck_script", "Marck Script", StudioFontCategory.HANDWRITING, R.font.marck_script, MarckScriptFontFamily, "İnce Keçe"),
        StudioFontOption("la_belle_aurore", "La Belle Aurore", StudioFontCategory.HANDWRITING, R.font.la_belle_aurore, LaBelleAuroreFontFamily, "Günlük Notu"),
        StudioFontOption("reenie_beanie", "Reenie Beanie", StudioFontCategory.HANDWRITING, R.font.reenie_beanie, ReenieBeanieFontFamily, "Serbest Kalem"),

        // Hat & Klasik Kaligrafi
        StudioFontOption("great_vibes", "Great Vibes", StudioFontCategory.CALLIGRAPHY, R.font.great_vibes, GreatVibesFontFamily, "Zarif Kaligrafi"),
        StudioFontOption("allura", "Allura", StudioFontCategory.CALLIGRAPHY, R.font.allura, AlluraFontFamily, "Lüks Davetiye"),
        StudioFontOption("parisienne", "Parisienne", StudioFontCategory.CALLIGRAPHY, R.font.parisienne, ParisienneFontFamily, "Klasik Stil"),
        StudioFontOption("sacramento", "Sacramento", StudioFontCategory.CALLIGRAPHY, R.font.sacramento, SacramentoFontFamily, "İnce İmza"),
        StudioFontOption("alex_brush", "Alex Brush", StudioFontCategory.CALLIGRAPHY, R.font.alex_brush, AlexBrushFontFamily, "Sanatsal Fırça"),
        StudioFontOption("mrs_saint_delafield", "Mrs Saint Delafield", StudioFontCategory.CALLIGRAPHY, R.font.mrs_saint_delafield, MrsSaintDelafieldFontFamily, "Klasik İmza"),
        StudioFontOption("herr_von_muellerhoff", "Herr Von", StudioFontCategory.CALLIGRAPHY, R.font.herr_von_muellerhoff, HerrVonMuellerhoffFontFamily, "Kraliyet Hat"),
        StudioFontOption("seyh_hamdullah", "Şeyh Hamdullah", StudioFontCategory.CALLIGRAPHY, R.font.seyhhamdullah, SeyhHamdullahFontFamily, "بِسْمِ اللَّهِ"),
        StudioFontOption("lateef", "Lateef Hat", StudioFontCategory.CALLIGRAPHY, R.font.lateef, ArabicDefaultFontFamily, "بِسْمِ اللَّهِ")
    )

    private val byId = allFonts.associateBy { it.id }
    private val baseTypefaceCache = ConcurrentHashMap<String, Typeface>()

    fun findById(fontId: String?): StudioFontOption {
        return fontId?.let { byId[it] } ?: byId.getValue(DEFAULT_FONT_ID)
    }

    fun byCategory(category: StudioFontCategory): List<StudioFontOption> {
        return if (category == StudioFontCategory.ALL) allFonts else allFonts.filter { it.category == category }
    }

    fun resolveFontFamily(fontId: String?): FontFamily {
        return findById(fontId).fontFamily
    }

    fun resolveTypeface(context: Context, fontId: String?, isBold: Boolean): Typeface {
        val option = findById(fontId)
        val base = baseTypefaceCache[option.id] ?: try {
            ResourcesCompat.getFont(context, option.fontResId)?.also {
                baseTypefaceCache[option.id] = it
            } ?: Typeface.SANS_SERIF
        } catch (_: Exception) {
            Typeface.SANS_SERIF
        }
        return Typeface.create(base, if (isBold) Typeface.BOLD else Typeface.NORMAL)
    }

    fun toComposeTextAlign(align: StudioTextAlign): TextAlign = when (align) {
        StudioTextAlign.LEFT -> TextAlign.Left
        StudioTextAlign.CENTER -> TextAlign.Center
        StudioTextAlign.RIGHT -> TextAlign.Right
    }

    fun toPaintAlign(align: StudioTextAlign): Paint.Align = when (align) {
        StudioTextAlign.LEFT -> Paint.Align.LEFT
        StudioTextAlign.CENTER -> Paint.Align.CENTER
        StudioTextAlign.RIGHT -> Paint.Align.RIGHT
    }
}
