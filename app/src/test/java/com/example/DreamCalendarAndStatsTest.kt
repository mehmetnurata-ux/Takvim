package com.example

import android.content.Context
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.dream.DreamCalendarManager
import com.example.dream.DreamStatsEngine
import com.example.dream.DreamSymbolCatalog
import com.example.dream.TrendDirection
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.CategoryItem
import com.example.ui.screens.CustomZikir
import com.example.ui.screens.DreamStatsAndSymbolsScreen
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ZikirData
import com.example.ui.screens.ZikirDataStore
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class DreamCalendarAndStatsTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var context: Context
    private val originalZikirMap = LinkedHashMap<Int, ZikirData>()
    private val originalRecords = mutableListOf<CategoryItem>()
    private val originalMemorization = mutableListOf<CategoryItem>()

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        originalZikirMap.clear()
        originalZikirMap.putAll(ZikirDataStore.zikirDataMap)
        originalRecords.clear()
        originalRecords.addAll(CategoryDataStore.recordsCategories)
        originalMemorization.clear()
        originalMemorization.addAll(CategoryDataStore.memorizationCategories)

        ZikirDataStore.zikirDataMap.clear()
        CategoryDataStore.recordsCategories.clear()
        CategoryDataStore.memorizationCategories.clear()
        context.getSharedPreferences("ruya_rehberim_seed_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        ZikirDataStore.zikirDataMap.clear()
        ZikirDataStore.zikirDataMap.putAll(originalZikirMap)
        CategoryDataStore.recordsCategories.clear()
        CategoryDataStore.recordsCategories.addAll(originalRecords)
        CategoryDataStore.memorizationCategories.clear()
        CategoryDataStore.memorizationCategories.addAll(originalMemorization)
    }

    @Test
    fun calendarManager_seedsFullYear_handlesLeapYears_andPreservesDreamNotesAcrossYearRollover() {
        DreamCalendarManager.ensureYearCardsInitialized(2025)
        assertEquals(365, ZikirDataStore.zikirDataMap.size)
        val dec14 = DreamCalendarManager.getCardMeta(348, 2025, LocalDate.of(2025, 12, 14))
        assertNotNull(dec14)
        assertEquals("14 Aralık · Pazar", dec14!!.displayTitle)

        // User writes a dream note on day 10
        ZikirDataStore.zikirDataMap[10] = ZikirData(
            title = "10 Ocak · Cuma",
            userNote = "Rüyamda sigara ve beyaz güvercin gördüm."
        )

        // Rollover into next year preserves user note while updating blank cards
        DreamCalendarManager.ensureYearCardsInitialized(2026)
        assertEquals(365, ZikirDataStore.zikirDataMap.size)
        assertEquals("Rüyamda sigara ve beyaz güvercin gördüm.", ZikirDataStore.zikirDataMap[10]?.userNote)
        assertEquals("1 Ocak · Perşembe", ZikirDataStore.zikirDataMap[1]?.title)
    }

    @Test
    fun defaultCategories_seed12MonthsWithDayCardsAndOzelGunler_andAllowTransferToEzberler() {
        DreamCalendarManager.ensureYearCardsInitialized(2026)
        val recordsList = mutableListOf<CategoryItem>()
        val memList = mutableListOf<CategoryItem>()

        val seeded = DreamCalendarManager.seedDefaultCategoriesInto(context, recordsList, memList, 2026)
        assertTrue(seeded)
        assertEquals(12, recordsList.size)
        assertEquals(listOf("Ocak", "Şubat", "Mart"), recordsList.take(3).map { it.name })
        assertEquals("Aralık", recordsList.last().name)
        assertEquals(31, recordsList[0].zikirs.size) // Ocak
        assertEquals(28, recordsList[1].zikirs.size) // Şubat 2026
        assertEquals(31, recordsList[11].zikirs.size) // Aralık
        assertEquals(365, recordsList.sumOf { it.zikirs.size })
        assertEquals("01", recordsList[1].zikirs.first().customNumber)
        assertTrue(recordsList[11].zikirs.any { it.id == "core_esma_348" })

        assertEquals(1, memList.size)
        assertEquals("Özel Günler", memList.first().name)

        CategoryDataStore.recordsCategories.addAll(recordsList)
        CategoryDataStore.memorizationCategories.addAll(memList)

        val specialDay = CustomZikir(
            id = "core_esma_348",
            title = "14 Aralık · Pazar",
            userNote = "Özel rüya kaydı: sigara"
        )
        val ozelGunlerCat = CategoryDataStore.memorizationCategories.first()
        val added = CategoryDataStore.toggleZikirInCategory("memorization", ozelGunlerCat.id, specialDay)
        assertTrue(added)

        val containing = CategoryDataStore.getContainingCategoryIds(specialDay.id, specialDay.title)
        assertTrue(containing.contains(ozelGunlerCat.id))
    }

    @Test
    fun statsEngine_computesRisingTrendAndSeriesFromDreamEntries() {
        val refDate = LocalDate.of(2026, 12, 14)
        DreamCalendarManager.ensureYearCardsInitialized(2026)

        // Add two recent dreams mentioning Sigara, and one earlier dream mentioning Kedi
        val todayCard = refDate.dayOfYear
        val twoDaysAgoCard = refDate.minusDays(2).dayOfYear
        val tenDaysAgoCard = refDate.minusDays(10).dayOfYear

        ZikirDataStore.zikirDataMap[todayCard] = ZikirData(
            title = DreamCalendarManager.getCardMeta(todayCard, 2026, refDate)?.displayTitle,
            userNote = "Rüyamda sigarayı yaktığımı gördüm."
        )
        ZikirDataStore.zikirDataMap[twoDaysAgoCard] = ZikirData(
            title = DreamCalendarManager.getCardMeta(twoDaysAgoCard, 2026, refDate)?.displayTitle,
            turkishTranslation = "Masada sigara paketi duruyordu."
        )
        ZikirDataStore.zikirDataMap[tenDaysAgoCard] = ZikirData(
            title = DreamCalendarManager.getCardMeta(tenDaysAgoCard, 2026, refDate)?.displayTitle,
            userNote = "Bahçede siyah kedi vardı."
        )

        val snapshot = DreamStatsEngine.computeStats(
            symbols = DreamSymbolCatalog.builtInSymbols,
            referenceDate = refDate
        )

        assertEquals(3, snapshot.totalDreamEntries)
        val sigaraSummary = snapshot.allTrackedSymbols.firstOrNull { it.symbol.name == "Sigara" }
        assertNotNull("Sigara must be detected in dream entries", sigaraSummary)
        assertEquals(2, sigaraSummary!!.totalCount)
        assertEquals(2, sigaraSummary.recent7DaysCount)
        assertEquals(0, sigaraSummary.previous7DaysCount)
        assertEquals(TrendDirection.RISING, sigaraSummary.direction)

        assertEquals(7, snapshot.weeklySeries.size)
        assertEquals(12, snapshot.monthlySeries.size)
        assertTrue(snapshot.weeklySeries.last().count >= 1)
        assertTrue(snapshot.weeklySeries.sumOf { it.count } >= 2)
    }

    @Test
    fun bottomNav_displaysEzberlerAndStatsAlongsideHomeRecordsSearchSettings() {
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)

        val selected = mutableStateOf(AppDestination.HOME)
        composeTestRule.setContent {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f))
                AppBottomNavigationBar(
                    currentDestination = selected.value,
                    onDestinationSelected = { selected.value = it }
                )
            }
        }

        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_records").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_memorization").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_stats").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_settings").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_hatim").assertDoesNotExist()
    }

    @Test
    fun dreamStatsAndSymbolsScreen_rendersChartAndSwitchesToSymbolDatabase() {
        DreamCalendarManager.ensureYearCardsInitialized(2026)

        composeTestRule.setContent {
            DreamStatsAndSymbolsScreen(
                themeColor = Color(0xFF0F172A)
            )
        }

        composeTestRule.onNodeWithTag("dream_stats_screen").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dream_stats_screen")
            .performScrollToNode(hasTestTag("dream_stats_chart_card"))
        composeTestRule.onNodeWithTag("dream_stats_chart_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dream_stats_screen")
            .performScrollToNode(hasTestTag("dream_stats_chart"))
        composeTestRule.onNodeWithTag("dream_stats_chart").assertIsDisplayed()

        composeTestRule.onNodeWithTag("dream_stats_screen")
            .performScrollToNode(hasTestTag("stats_tab_symbols"))
        composeTestRule.onNodeWithTag("stats_tab_symbols").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dream_symbol_browser_list").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dream_symbol_hero_card").assertIsDisplayed()
    }
}
