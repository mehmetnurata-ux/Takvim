package com.example.ui.screens

import androidx.compose.runtime.mutableStateMapOf

data class ZikirData(
    val title: String? = null,
    val cardSubtitle: String? = null,
    val arabicReading1: String = "",
    val arabicReading2: String = "",
    val turkishTranslation: String = "",
    val virtuesAndSecrets: String = "",
    val userNote: String = "",
    val coverImageUri: String? = null,
    val coverImageUri169: String? = null,
    val visualNoteImageUris: List<String> = emptyList()
)

object ZikirDataStore {
    const val CORE_CARD_COUNT = 0

    val zikirDataMap = mutableStateMapOf<Int, ZikirData>()

    private val defaultSectionTitles: Map<Int, String> = emptyMap()

    private fun defaultDataFor(cardNumber: Int): ZikirData {
        val sectionTitle = defaultSectionTitles[cardNumber]
        return if (sectionTitle != null) {
            ZikirData(title = sectionTitle)
        } else {
            ZikirData()
        }
    }

    fun getDefaultTitle(cardNumber: Int): String? = defaultSectionTitles[cardNumber]

    fun getData(cardNumber: Int): ZikirData {
        return zikirDataMap[cardNumber] ?: defaultDataFor(cardNumber)
    }

    fun getTitle(cardNumber: Int): String? {
        return zikirDataMap[cardNumber]?.title ?: defaultSectionTitles[cardNumber]
    }

    fun setTitle(cardNumber: Int, title: String) {
        val current = getData(cardNumber)
        zikirDataMap[cardNumber] = current.copy(title = title)
    }

    fun setAllData(cardNumber: Int, data: ZikirData) {
        zikirDataMap[cardNumber] = data
    }

    fun getAllCardNumbers(): List<Int> {
        return zikirDataMap.keys.sorted()
    }

    fun getMaxCardNumber(): Int {
        return zikirDataMap.keys.maxOrNull() ?: 0
    }

    fun getTurkishOrdinal(number: Int): String {
        val ordinals = listOf(
            "Birinci", "İkinci", "Üçüncü", "Dördüncü", "Beşinci", "Altıncı", "Yedinci", "Sekizinci", "Dokuzuncu", "Onuncu",
            "On Birinci", "On İkinci", "On Üçüncü", "On Dördüncü", "On Beşinci", "On Altıncı", "On Yedinci", "On Sekizinci", "On Dokuzuncu", "Yirminci",
            "Yirmi Birinci", "Yirmi İkinci", "Yirmi Üçüncü", "Yirmi Dördüncü", "Yirmi Beşinci", "Yirmi Altıncı", "Yirmi Yedinci", "Yirmi Sekizinci", "Yirmi Dokuzuncu", "Otuzuncu",
            "Otuz Birinci", "Otuz İkinci", "Otuz Üçüncü", "Otuz Dördüncü", "Otuz Beşinci", "Otuz Altıncı", "Otuz Yedinci", "Otuz Sekizinci", "Otuz Dokuzuncu", "Kırkıncı",
            "Kırk Birinci", "Kırk İkinci", "Kırk Üçüncü", "Kırk Dördüncü", "Kırk Beşinci", "Kırk Altıncı", "Kırk Yedinci", "Kırk Sekizinci", "Kırk Dokuzuncu", "Ellinci",
            "Elli Birinci", "Elli İkinci", "Elli Üçüncü", "Elli Dördüncü", "Elli Beşinci", "Elli Altıncı", "Elli Yedinci", "Elli Sekizinci", "Elli Dokuzuncu", "Altmışıncı",
            "Altmış Birinci", "Altmış İkinci", "Altmış Üçüncü", "Altmış Dördüncü", "Altmış Beşinci", "Altmış Altıncı", "Altmış Yedinci", "Altmış Sekizinci", "Altmış Dokuzuncu", "Yetmişinci",
            "Yetmiş Birinci", "Yetmiş İkinci", "Yetmiş Üçüncü", "Yetmiş Dördüncü", "Yetmiş Beşinci", "Yetmiş Altıncı", "Yetmiş Yedinci", "Yetmiş Sekizinci", "Yetmiş Dokuzuncu", "Sekseninci",
            "Seksen Birinci", "Seksen İkinci", "Seksen Üçüncü", "Seksen Dördüncü", "Seksen Beşinci", "Seksen Altıncı", "Seksen Yedinci", "Seksen Sekizinci", "Seksen Dokuzuncu", "Doksanıncı",
            "Doksan Birinci", "Doksan İkinci", "Doksan Üçüncü", "Doksan Dördüncü", "Doksan Beşinci", "Doksan Altıncı", "Doksan Yedinci", "Doksan Sekizinci", "Doksan Dokuzuncu", "Yüzüncü"
        )
        return ordinals.getOrNull(number - 1) ?: "${number}."
    }
}
