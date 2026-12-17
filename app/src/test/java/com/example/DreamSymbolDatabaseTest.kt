package com.example

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.dream.DreamSymbolCatalog
import com.example.dream.DreamSymbolCategory
import com.example.dream.DreamSymbolMatchReason
import com.example.dream.DreamSymbolRepository
import com.example.dream.DreamSymbolSearchEngine
import com.example.ui.components.BookReaderPage
import com.example.ui.components.InReaderSearchDialog
import com.example.ui.components.ReaderContentMode
import com.example.ui.screens.DreamSymbolBrowserScreen
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DreamSymbolDatabaseTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var inMemoryDb: AppDatabase
    private lateinit var repository: DreamSymbolRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        inMemoryDb = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = DreamSymbolRepository(inMemoryDb.dreamSymbolDao())
    }

    @After
    fun tearDown() {
        inMemoryDb.close()
    }

    @Test
    fun catalog_hasAtLeast300UniqueSymbols_andIncludesSigara() {
        val symbols = DreamSymbolCatalog.builtInSymbols
        assertTrue("Expected at least 300 symbols, got ${symbols.size}", symbols.size >= 300)

        val uniqueIds = symbols.map { it.id }.toSet()
        assertEquals(symbols.size, uniqueIds.size)

        val sigara = symbols.firstOrNull { it.name.equals("Sigara", ignoreCase = true) }
        assertNotNull("Sigara symbol must exist in built-in catalog", sigara)
        assertTrue(sigara!!.aliases.any { it.contains("tütün", ignoreCase = true) || it.contains("duman", ignoreCase = true) })
        assertTrue(sigara.generalMeaning.isNotBlank())
    }

    @Test
    fun searchEngine_handlesExactInflectedAliasSentenceAndTypoQueries() {
        val symbols = DreamSymbolCatalog.builtInSymbols

        // Exact match
        val exact = DreamSymbolSearchEngine.search("sigara", symbols)
        assertTrue(exact.isNotEmpty())
        assertEquals("Sigara", exact.first().symbol.name)
        assertEquals(DreamSymbolMatchReason.EXACT_NAME, exact.first().reason)

        // Turkish inflection / suffix stripping
        val inflected = DreamSymbolSearchEngine.search("sigarayı", symbols)
        assertTrue(inflected.any { it.symbol.name == "Sigara" })

        val pluralPossessive = DreamSymbolSearchEngine.search("sigaralarımda", symbols)
        assertTrue(pluralPossessive.any { it.symbol.name == "Sigara" })

        val softened = DreamSymbolSearchEngine.search("yolculuğa", symbols)
        assertTrue(softened.any { it.symbol.name.contains("Yolculuk") || it.symbol.aliases.any { a -> a.contains("yolculuk", ignoreCase = true) } })

        // Alias matching
        val alias = DreamSymbolSearchEngine.search("otomobil", symbols)
        assertTrue(alias.any { it.symbol.name.contains("Araba") })

        val tobaccoAlias = DreamSymbolSearchEngine.search("tütün", symbols)
        assertTrue(tobaccoAlias.any { it.symbol.name == "Sigara" })

        // Multi-word natural dream sentence extraction
        val sentence = DreamSymbolSearchEngine.search("rüyamda siyah kedi ve sigara gördüm", symbols)
        val matchedNames = sentence.take(10).map { it.symbol.name }
        assertTrue("Expected Kedi in $matchedNames", matchedNames.contains("Kedi"))
        assertTrue("Expected Sigara in $matchedNames", matchedNames.contains("Sigara"))

        // Single-character typo tolerance
        val typo = DreamSymbolSearchEngine.search("sigra", symbols)
        assertTrue("Expected typo match for sigra -> Sigara", typo.any { it.symbol.name == "Sigara" })
    }

    @Test
    fun repository_persistsPersonalMeaningFavoritesAndCustomSymbols() = runBlocking {
        val sigara = DreamSymbolCatalog.builtInSymbols.first { it.name == "Sigara" }

        repository.savePersonalMeaning(
            symbol = sigara,
            personalMeaning = "Hakkımda dedikodu veya ayrılık işareti."
        )
        repository.toggleFavorite(sigara.copy(personalMeaning = "Hakkımda dedikodu veya ayrılık işareti."))

        val afterOverride = repository.allSymbolsFlow.first()
        val updatedSigara = afterOverride.first { it.id == sigara.id }
        assertEquals("Hakkımda dedikodu veya ayrılık işareti.", updatedSigara.personalMeaning)
        assertTrue(updatedSigara.isFavorite)

        val custom = repository.addCustomSymbol(
            name = "Mavi Bisiklet",
            categoryId = DreamSymbolCategory.OBJECTS.id,
            aliases = listOf("pedal", "iki teker"),
            generalMeaning = "Denge ve kendi hızında ilerleme isteği.",
            personalMeaning = "Yaz tatili planlarını hatırlatıyor."
        )

        val afterAdd = repository.allSymbolsFlow.first()
        assertTrue(afterAdd.any { it.id == custom.id && it.isCustom && it.name == "Mavi Bisiklet" })

        val customSearch = DreamSymbolSearchEngine.search("pedal", afterAdd)
        assertEquals("Mavi Bisiklet", customSearch.first().symbol.name)

        repository.updateCustomSymbol(
            symbol = custom,
            name = "Yeşil Bisiklet",
            categoryId = DreamSymbolCategory.OBJECTS.id,
            aliases = listOf("pedal"),
            generalMeaning = "Güncel anlam",
            personalMeaning = "Yeni kişisel not"
        )
        val afterUpdate = repository.allSymbolsFlow.first().first { it.id == custom.id }
        assertEquals("Yeşil Bisiklet", afterUpdate.name)
        assertEquals("Yeni kişisel not", afterUpdate.personalMeaning)

        repository.deleteCustomSymbol(custom.id)
        val afterDelete = repository.allSymbolsFlow.first()
        assertFalse(afterDelete.any { it.id == custom.id })
    }

    @Test
    fun dreamSymbolBrowserScreen_displaysCatalogAndOpensDetailDialog() {
        composeTestRule.setContent {
            DreamSymbolBrowserScreen(
                themeColor = Color(0xFF0F172A),
                searchQuery = "sigara"
            )
        }

        composeTestRule.onNodeWithTag("dream_symbol_hero_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dream_symbol_category_chips").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sigara").assertIsDisplayed()

        composeTestRule.onNodeWithText("Sigara").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dream_symbol_detail_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dream_symbol_personal_meaning_input").assertIsDisplayed()
    }

    @Test
    fun inReaderSearchDialog_findsDreamSymbolsWhenSectionTextHasNoMatch() {
        composeTestRule.setContent {
            InReaderSearchDialog(
                sectionTitle = "Günlük Okuma",
                pages = listOf(BookReaderPage(pageIndex = 0, blocks = emptyList())),
                contentMode = ReaderContentMode.ANLAM,
                themeColor = Color(0xFF0F172A),
                onDismiss = {},
                zikirKey = "test_dream_reader"
            )
        }

        composeTestRule.onNodeWithTag("in_reader_search_input").performTextInput("sigara")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("in_reader_symbol_results_list").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sigara").assertIsDisplayed()

        composeTestRule.onNodeWithText("Sigara").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dream_symbol_detail_dialog").assertIsDisplayed()
    }
}
