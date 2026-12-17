package com.example.dream

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class DreamSymbolCategory(
    val id: String,
    val title: String,
    val shortTitle: String,
    val icon: ImageVector,
    val accentColor: Color
) {
    OBJECTS(
        id = "objects",
        title = "Nesneler & Eşyalar",
        shortTitle = "Nesneler",
        icon = Icons.Filled.Category,
        accentColor = Color(0xFF0F766E)
    ),
    NATURE(
        id = "nature",
        title = "Doğa & Hava Olayları",
        shortTitle = "Doğa",
        icon = Icons.Filled.WbSunny,
        accentColor = Color(0xFF0284C7)
    ),
    ANIMALS(
        id = "animals",
        title = "Hayvanlar & Canlılar",
        shortTitle = "Hayvanlar",
        icon = Icons.Filled.Pets,
        accentColor = Color(0xFFD97706)
    ),
    PEOPLE(
        id = "people",
        title = "İnsanlar & İlişkiler",
        shortTitle = "İnsanlar",
        icon = Icons.Filled.People,
        accentColor = Color(0xFFDB2777)
    ),
    PLACES(
        id = "places",
        title = "Mekanlar & Yolculuk",
        shortTitle = "Mekanlar",
        icon = Icons.Filled.Explore,
        accentColor = Color(0xFF4F46E5)
    ),
    FOOD(
        id = "food",
        title = "Yiyecek & İçecekler",
        shortTitle = "Yiyecekler",
        icon = Icons.Filled.Restaurant,
        accentColor = Color(0xFF16A34A)
    ),
    ACTIONS(
        id = "actions",
        title = "Eylemler & Durumlar",
        shortTitle = "Eylemler",
        icon = Icons.Filled.DirectionsRun,
        accentColor = Color(0xFFEA580C)
    ),
    COLORS_BODY(
        id = "colors_body",
        title = "Renkler, Beden & Sayılar",
        shortTitle = "Renk & Beden",
        icon = Icons.Filled.Palette,
        accentColor = Color(0xFF7C3AED)
    );

    companion object {
        fun fromId(id: String?): DreamSymbolCategory {
            return entries.firstOrNull { it.id == id } ?: OBJECTS
        }
    }
}

data class DreamSymbol(
    val id: String,
    val name: String,
    val categoryId: String,
    val aliases: List<String> = emptyList(),
    val generalMeaning: String,
    val reflectionQuestion: String = "Bu kayıt senin için neyi ifade ediyor?",
    val personalMeaning: String = "",
    val isCustom: Boolean = false,
    val isFavorite: Boolean = false,
    val updatedAt: Long = 0L
) {
    val category: DreamSymbolCategory
        get() = DreamSymbolCategory.fromId(categoryId)
}

enum class DreamSymbolMatchReason(val label: String) {
    EXACT_NAME("Tam Eşleşme"),
    PREFIX_OR_ROOT("Kök Eşleşme"),
    ALIAS("Eş Anlamlı"),
    SENTENCE_TOKEN("İfade Eşleşmesi"),
    FUZZY("Benzer Yazım"),
    PERSONAL_MEANING("Kişisel Anlamın"),
    GENERAL_MEANING("Açıklamada Geçiyor")
}

data class DreamSymbolMatch(
    val symbol: DreamSymbol,
    val score: Double,
    val reason: DreamSymbolMatchReason,
    val matchedTokens: List<String> = emptyList()
)
