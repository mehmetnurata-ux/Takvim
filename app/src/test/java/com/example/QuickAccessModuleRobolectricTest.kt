package com.example

import android.content.Context
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.core.app.ApplicationProvider
import com.example.ui.components.ActiveReaderModeController
import com.example.ui.components.ActiveReaderToolsController
import com.example.ui.components.ReaderContentMode
import com.example.ui.components.ReaderToolKind
import com.example.ui.quickaccess.DelailulQuickAccessCatalog
import com.example.ui.quickaccess.FloatingQuickAccessBar
import com.example.ui.quickaccess.FloatingSideMenu
import com.example.ui.quickaccess.OverlaySurfaceStyle
import com.example.ui.quickaccess.QUICK_ACTION_READER_MODE_SET_ID
import com.example.ui.quickaccess.QUICK_ACTION_READER_TOOLS_SET_ID
import com.example.ui.quickaccess.QuickAccessCornerStyle
import com.example.ui.quickaccess.QuickAccessOrientation
import com.example.ui.quickaccess.QuickAccessPreferencesManager
import com.example.ui.quickaccess.QuickAccessSettingsSection
import com.example.ui.quickaccess.ReaderEnlargedCornerStyle
import com.example.ui.quickaccess.ReaderToolsPanelStyle
import com.example.ui.quickaccess.SideMenuSettingsSection
import com.example.ui.quickaccess.SideMenuSize
import com.example.ui.quickaccess.rememberInvariantNavigationBarBottomDp
import com.example.ui.quickaccess.rememberInvariantStatusBarTopDp
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ZikirDataStore
import com.example.ui.screens.defaultSettingCategories
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.math.roundToInt

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class QuickAccessModuleRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun testPrefsName(suffix: String): String = "test_quick_access_prefs_$suffix"

    private fun sampleSideMenuItems(activeCardNumber: Int = 1, count: Int = 5): List<com.example.ui.quickaccess.SideMenuItem> =
        (1..count).map { num ->
            com.example.ui.quickaccess.SideMenuItem(
                id = "card_$num",
                title = "$num. Örnek Bölüm $num",
                icon = androidx.compose.material.icons.Icons.Filled.Info,
                isSelected = num == activeCardNumber
            )
        }

    private fun seedSampleCoreCards() {
        val sampleHtml1 = """
            <h2>ÖRNEK BÖLÜM 1</h2>
            <div style="direction: rtl; text-align: right;">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>
            <div style="direction: rtl; text-align: right;">اَلْحَمْدُ لِلّٰهِ رَبِّ الْعَالَم۪ينَ</div>
            <h3>OKUNUŞU</h3>
            <p class="transliteration">Bismillâhi'r-Rahmâni'r-Rahîm. Elhamdü lillâhi Rabbi'l-âlemîn.</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Rahmân ve Rahîm olan Allah'ın adıyla. Hamd âlemlerin Rabbi Allah'a mahsustur.</p>
        """.trimIndent()
        val sampleHtml2 = """
            <h2>ÖRNEK BÖLÜM 2</h2>
            <div style="direction: rtl; text-align: right;">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ</div>
            <h3>OKUNUŞU</h3>
            <p class="transliteration">Allâhümme salli alâ Seyyidinâ Muhammed.</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Allah'ım, Efendimiz Muhammed'e salât eyle.</p>
        """.trimIndent()
        val sampleAnlamOnlyHtml = """
            <h3>TÜRKÇE ANLAMI</h3>
            <p>Sadece anlam sekmesi içeren örnek rehber bölümü.</p>
        """.trimIndent()
        val multiPageHtml5 = buildString {
            appendLine("<h2>BEŞİNCİ ÖRNEK BÖLÜM</h2>")
            appendLine("<div style=\"direction: rtl; text-align: right;\">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>")
            repeat(30) { idx ->
                appendLine("<div style=\"direction: rtl; text-align: right;\">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ وَعَلٰى آلِهِ (${idx + 1})</div>")
            }
            appendLine("<h3>OKUNUŞU</h3>")
            appendLine("<p class=\"transliteration\">Allâhümme salli alâ Seyyidinâ Muhammed.</p>")
            appendLine("<h3>TÜRKÇE ANLAMI</h3>")
            appendLine("<p>Örnek beşinci bölüm Türkçe açıklamasıdır.</p>")
        }
        ZikirDataStore.setAllData(1, com.example.ui.screens.ZikirData(title = "Örnek Bölüm 1", virtuesAndSecrets = sampleHtml1))
        ZikirDataStore.setAllData(2, com.example.ui.screens.ZikirData(title = "Örnek Bölüm 2", virtuesAndSecrets = sampleHtml2))
        ZikirDataStore.setAllData(3, com.example.ui.screens.ZikirData(title = "Örnek Bölüm 3", virtuesAndSecrets = sampleHtml2))
        ZikirDataStore.setAllData(5, com.example.ui.screens.ZikirData(title = "Beşinci Bölüm", turkishTranslation = "Örnek beşinci bölüm Türkçe özeti", virtuesAndSecrets = multiPageHtml5))
        ZikirDataStore.setAllData(14, com.example.ui.screens.ZikirData(title = "Rehber Bölümü", virtuesAndSecrets = sampleAnlamOnlyHtml))
    }

    private fun clearSampleCoreCards() {
        ZikirDataStore.zikirDataMap.clear()
    }

    @Test
    fun catalogStartsEmptyInTemplateMode_andProvidesTopActionShortcutsAndCalendarModes() {
        assertEquals(0, ZikirDataStore.CORE_CARD_COUNT)
        val items = DelailulQuickAccessCatalog.buildSideMenuItems()
        assertEquals(4, items.size)
        assertTrue(items.any { it.id == DelailulQuickAccessCatalog.SIDE_MODE_DAILY_ID })
        assertTrue(items.any { it.id == DelailulQuickAccessCatalog.SIDE_MODE_WEEKLY_ID })
        assertTrue(items.any { it.id == DelailulQuickAccessCatalog.SIDE_MODE_MONTHLY_ID })
        assertTrue(items.any { it.id == DelailulQuickAccessCatalog.SIDE_MODE_YEARLY_ID })
        val topActions = DelailulQuickAccessCatalog.buildSideMenuTopActionItems()
        assertTrue(topActions.any { it.id == DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID })
        assertTrue(topActions.any { it.id == DelailulQuickAccessCatalog.SIDE_TOP_AMOLED_ID })
    }

    @Test
    fun calendarPeriodBuilders_produceExpectedWeeklyMonthlyYearlyCounts() {
        val weekly = com.example.dream.DreamCalendarManager.buildWeeklyCards(year = 2026)
        assertTrue(weekly.size in 52..53)
        assertEquals(1, weekly.first().weekIndex)
        assertEquals(weekly.size, weekly.last().weekIndex)
        val monthly = com.example.dream.DreamCalendarManager.buildMonthlyCards(year = 2026)
        assertEquals(12, monthly.size)
        assertEquals("Ocak", monthly.first().monthName)
        assertEquals("Aralık", monthly.last().monthName)
        val yearly = com.example.dream.DreamCalendarManager.buildYearlyCard(year = 2026)
        assertEquals(2026, yearly.year)
        assertEquals(12, yearly.months.size)
    }

    @Test
    fun prefsManager_persistsSideMenuVisibility_andEnforcesMinimumOneVisible() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("visibility")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems(count = 5)
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName)
        manager.load(
            context = context,
            allSideMenuIds = sideItems.map { it.id },
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
        )

        // Hide first 4 cards — each should succeed
        for (i in 1..4) {
            assertTrue(manager.toggleSideMenuButtonVisibility(context, "card_$i"))
        }
        assertEquals(4, manager.hiddenSideMenuIds.size)
        // Hiding the 5th (last visible) button must fail
        assertFalse(manager.toggleSideMenuButtonVisibility(context, "card_5"))

        // Reload in a fresh manager instance and verify persistence
        val reloaded = QuickAccessPreferencesManager(prefsName = prefsName)
        reloaded.load(
            context = context,
            allSideMenuIds = sideItems.map { it.id },
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
        )
        assertEquals(4, reloaded.hiddenSideMenuIds.size)
        assertFalse(reloaded.hiddenSideMenuIds.contains("card_5"))

        reloaded.showAllSideMenuButtons(context)
        assertTrue(reloaded.hiddenSideMenuIds.isEmpty())
    }

    @Test
    fun prefsManager_managesQuickSlotsStylesAndPositions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("slots")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems()
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName)
        manager.load(
            context = context,
            allSideMenuIds = sideItems.map { it.id },
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = listOf("qa_home", "qa_search")
        )

        assertEquals(listOf("qa_home", "qa_search"), manager.quickActionSlotIds)

        manager.addQuickActionSlot(context, "qa_eye_filter")
        assertEquals(listOf("qa_home", "qa_search", "qa_eye_filter"), manager.quickActionSlotIds)

        manager.moveQuickActionSlot(context, 2, 0)
        assertEquals(listOf("qa_eye_filter", "qa_home", "qa_search"), manager.quickActionSlotIds)

        manager.updateQuickActionSlot(context, 1, "qa_backup")
        assertEquals(listOf("qa_eye_filter", "qa_backup", "qa_search"), manager.quickActionSlotIds)

        manager.removeQuickActionSlot(context, 2)
        assertEquals(listOf("qa_eye_filter", "qa_backup"), manager.quickActionSlotIds)

        manager.setSideMenuSize(context, SideMenuSize.LARGE)
        manager.setSideMenuStyle(context, OverlaySurfaceStyle.FULL_GLASS)
        manager.setQuickBarStyle(context, OverlaySurfaceStyle.MATTE_LIGHT)
        manager.setQuickBarCornerStyle(context, QuickAccessCornerStyle.ROUNDED)
        manager.setQuickBarOrientation(context, QuickAccessOrientation.HORIZONTAL)
        manager.setQuickBarPosition(context, xFraction = 1.0f, yFraction = 0.72f, bottomDocked = true)

        val reloaded = QuickAccessPreferencesManager(prefsName = prefsName)
        reloaded.load(
            context = context,
            allSideMenuIds = sideItems.map { it.id },
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = listOf("qa_home", "qa_search")
        )
        assertEquals(listOf("qa_eye_filter", "qa_backup"), reloaded.quickActionSlotIds)
        assertEquals(SideMenuSize.LARGE, reloaded.sideMenuSize)
        assertEquals(OverlaySurfaceStyle.FULL_GLASS, reloaded.sideMenuStyle)
        assertEquals(OverlaySurfaceStyle.MATTE_LIGHT, reloaded.quickBarStyle)
        assertEquals(QuickAccessCornerStyle.ROUNDED, reloaded.quickBarCornerStyle)
        assertEquals(QuickAccessOrientation.HORIZONTAL, reloaded.quickBarOrientation)
        assertTrue(reloaded.quickBarBottomDocked)
        assertEquals(0.72f, reloaded.quickBarPosYFraction, 0.001f)
    }

    @Test
    fun floatingSideMenu_expandsCards_andInvokesCallbackOnTap() {
        val sideItems = sampleSideMenuItems(activeCardNumber = 1, count = 5)
        var isExpanded = false
        var clickedCardId: String? = null

        composeTestRule.setContent {
            val expandedState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
            isExpanded = expandedState.value
            FloatingSideMenu(
                items = sideItems,
                hiddenItemIds = emptySet(),
                isExpanded = expandedState.value,
                onExpandChange = {
                    expandedState.value = it
                    isExpanded = it
                },
                onItemClick = { clickedCardId = it.id },
                themeColor = Color(0xFF006494)
            )
        }

        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(isExpanded)

        composeTestRule.onNodeWithTag("floating_side_menu_panel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_item_card_1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_item_card_5").performScrollTo()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("side_menu_item_card_5").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()

        assertEquals("card_5", clickedCardId)
        assertFalse(isExpanded)
    }

    @Test
    fun sideMenuSettingsSection_displaysButtonsAndCountBadge() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("settings_ui")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems(count = 5)
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }

        composeTestRule.setContent {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                SideMenuSettingsSection(
                    allSideMenuItems = sideItems,
                    prefsManager = manager,
                    primaryColor = Color(0xFF006494)
                )
            }
        }

        composeTestRule.onNodeWithTag("side_menu_visible_switch").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(manager.isSideMenuVisible)

        assertTrue(manager.isSideMenuHandleVisible)
        composeTestRule.onNodeWithTag("side_menu_handle_visible_switch").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(manager.isSideMenuHandleVisible)

        composeTestRule.onNodeWithTag("side_menu_side_left").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(manager.isSideMenuOnLeft)

        composeTestRule.onNodeWithTag("side_menu_side_right").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(manager.isSideMenuOnLeft)

        assertTrue(manager.isSideMenuAutoHide)
        composeTestRule.onNodeWithTag("side_menu_autohide_switch").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(manager.isSideMenuAutoHide)

        composeTestRule.onNodeWithTag("side_menu_visible_count_badge").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_toggle_card_1").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertTrue(manager.hiddenSideMenuIds.contains("card_1"))
    }

    @Test
    fun floatingSideMenu_bottomHideButton_collapsesMenu() {
        val sideItems = sampleSideMenuItems(activeCardNumber = 1)
        var isExpanded = true

        composeTestRule.setContent {
            val expandedState = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(true) }
            isExpanded = expandedState.value
            FloatingSideMenu(
                items = sideItems,
                hiddenItemIds = emptySet(),
                isExpanded = expandedState.value,
                onExpandChange = {
                    expandedState.value = it
                    isExpanded = it
                },
                onItemClick = {},
                themeColor = Color(0xFF006494)
            )
        }

        composeTestRule.onNodeWithTag("floating_side_menu_hide_button").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertFalse(isExpanded)
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertIsDisplayed()
    }

    @Test
    fun settingsCategories_separateSideMenuAndQuickAccess_andCatalogIncludesReaderModeSet() {
        val sideMenuCategory = defaultSettingCategories.firstOrNull { it.id == "side_menu" }
        val quickAccessCategory = defaultSettingCategories.firstOrNull { it.id == "quick_access" }
        assertTrue(sideMenuCategory != null)
        assertTrue(quickAccessCategory != null)
        assertEquals("Yan Menü", sideMenuCategory?.title)
        assertEquals("Hızlı Eylem Seti", quickAccessCategory?.title)

        val actions = DelailulQuickAccessCatalog.buildQuickActions()
        assertTrue(actions.any { it.id == QUICK_ACTION_READER_MODE_SET_ID })
        assertTrue(actions.any { it.id == QUICK_ACTION_READER_TOOLS_SET_ID })
        assertTrue(actions.any { it.id == "qa_side_menu_settings" })
        assertTrue(actions.any { it.id == "qa_quick_settings" })

        assertEquals(QUICK_ACTION_READER_TOOLS_SET_ID, DelailulQuickAccessCatalog.defaultQuickSlotIds[0])
        assertEquals(QUICK_ACTION_READER_MODE_SET_ID, DelailulQuickAccessCatalog.defaultQuickSlotIds[1])
    }

    @Test
    fun floatingQuickAccessBar_readerModeSetSlot_displaysArTrAnAndSwitchesMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("reader_mode_set")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", QUICK_ACTION_READER_MODE_SET_ID)
            )
            setQuickBarOrientation(context, QuickAccessOrientation.HORIZONTAL)
        }

        var currentMode = ReaderContentMode.ARAPCA
        ActiveReaderModeController.attach(
            zikirKey = "test_reader_1",
            mode = currentMode,
            available = listOf(
                ReaderContentMode.ARAPCA,
                ReaderContentMode.OKUNUSU,
                ReaderContentMode.ANLAM
            ),
            onSelectMode = { target ->
                currentMode = target
                ActiveReaderModeController.attach(
                    zikirKey = "test_reader_1",
                    mode = target,
                    available = listOf(
                        ReaderContentMode.ARAPCA,
                        ReaderContentMode.OKUNUSU,
                        ReaderContentMode.ANLAM
                    ),
                    onSelectMode = { }
                )
            }
        )

        try {
            composeTestRule.setContent {
                FloatingQuickAccessBar(
                    allActions = quickActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    pauseAutoHide = true
                )
            }

            composeTestRule.onNodeWithTag("qa_bar_slot_${QUICK_ACTION_READER_MODE_SET_ID}").assertIsDisplayed()
            composeTestRule.onNodeWithTag("qa_reader_mode_arapca").assertIsDisplayed()
            composeTestRule.onNodeWithTag("qa_reader_mode_okunusu").assertIsDisplayed()
            composeTestRule.onNodeWithTag("qa_reader_mode_anlam").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()

            assertEquals(ReaderContentMode.ANLAM, currentMode)
        } finally {
            ActiveReaderModeController.detach("test_reader_1")
        }
    }

    @Test
    fun floatingQuickAccessBar_readerToolsSet_opensFlyoutAndLiveAdjustmentPanel() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("reader_tools_set")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val closedActions = DelailulQuickAccessCatalog.buildQuickActions(isReaderOpen = false)
        assertFalse(closedActions.first { it.id == QUICK_ACTION_READER_TOOLS_SET_ID }.isEnabled)

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val openActions = DelailulQuickAccessCatalog.buildQuickActions(isReaderOpen = true)
        assertTrue(openActions.first { it.id == QUICK_ACTION_READER_TOOLS_SET_ID }.isEnabled)

        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = openActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", QUICK_ACTION_READER_TOOLS_SET_ID)
            )
            setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            setQuickBarPosition(context, xFraction = 1.0f, yFraction = 0.5f, bottomDocked = false)
            setReaderToolsPanelStyle(context, ReaderToolsPanelStyle.DETAILED_CARD)
        }

        var categoryOpened = false
        var fontSizePx = 44
        var letterSpacing = 0f
        var lineSpacing = 0
        var verticalOffset = 0

        fun reattach() {
            ActiveReaderToolsController.attach(
                zikirKey = "test_tools_reader",
                fontSizePx = fontSizePx,
                letterSpacingOffset = letterSpacing,
                lineSpacingOffset = lineSpacing,
                verticalOffsetDp = verticalOffset,
                onOpenCategory = { categoryOpened = true },
                onChangeFontSize = { delta ->
                    fontSizePx = (fontSizePx + delta).coerceIn(28, 68)
                    reattach()
                },
                onResetFontSize = {
                    fontSizePx = 44
                    reattach()
                },
                onChangeLetterSpacing = { delta ->
                    letterSpacing = (letterSpacing + delta).coerceIn(-5f, 25f)
                    reattach()
                },
                onResetLetterSpacing = {
                    letterSpacing = 0f
                    reattach()
                },
                onChangeLineSpacing = { delta ->
                    lineSpacing += delta
                    reattach()
                },
                onResetLineSpacing = {
                    lineSpacing = 0
                    reattach()
                },
                onChangeVerticalOffset = { delta ->
                    verticalOffset += delta
                    reattach()
                },
                onResetVerticalOffset = {
                    verticalOffset = 0
                    reattach()
                }
            )
        }

        reattach()

        try {
            composeTestRule.setContent {
                FloatingQuickAccessBar(
                    allActions = openActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    pauseAutoHide = true
                )
            }

            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID")
                .assertIsDisplayed()
                .performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("qa_reader_tools_flyout").assertIsDisplayed()
            ReaderToolKind.entries.forEach { tool ->
                composeTestRule.onNodeWithTag("qa_reader_tool_${tool.key}")
                    .assertIsDisplayed()
                    .assertTextEquals(tool.label)
            }

            // Open Font Size live adjustment panel
            composeTestRule.onNodeWithTag("qa_reader_tool_font_size").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("reader_live_adjustment_panel").assertIsDisplayed()
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("44px")

            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(48, fontSizePx)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("48px")

            composeTestRule.onNodeWithTag("reader_live_reset_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(44, fontSizePx)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("44px")

            // Switch to Vertical Offset tab and verify live shift
            composeTestRule.onNodeWithTag("reader_live_tab_vertical_offset").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(3, verticalOffset)

            // Close panel and re-open flyout to trigger Category
            composeTestRule.onNodeWithTag("reader_live_panel_close").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("qa_reader_tool_category").performClick()
            composeTestRule.waitForIdle()
            assertTrue(categoryOpened)
        } finally {
            ActiveReaderToolsController.detach("test_tools_reader")
        }
    }

    @Test
    fun floatingQuickAccessBar_readerToolsSet_enlargedButtonStyle_rendersAndAdjusts() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("reader_tools_enlarged")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val openActions = DelailulQuickAccessCatalog.buildQuickActions(isReaderOpen = true)

        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = openActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", QUICK_ACTION_READER_TOOLS_SET_ID)
            )
            setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            setQuickBarCornerStyle(context, QuickAccessCornerStyle.ROUNDED)
            setQuickBarPosition(context, xFraction = 1.0f, yFraction = 0.5f, bottomDocked = false)
        }

        // Default style is ENLARGED_BUTTON
        assertEquals(ReaderToolsPanelStyle.ENLARGED_BUTTON, manager.readerToolsPanelStyle)

        var fontSizePx = 44
        var letterSpacing = 0f
        var lineSpacing = 0
        var verticalOffset = 0

        fun reattach() {
            ActiveReaderToolsController.attach(
                zikirKey = "test_tools_enlarged_reader",
                fontSizePx = fontSizePx,
                letterSpacingOffset = letterSpacing,
                lineSpacingOffset = lineSpacing,
                verticalOffsetDp = verticalOffset,
                onOpenCategory = {},
                onChangeFontSize = { delta ->
                    fontSizePx = (fontSizePx + delta).coerceIn(28, 68)
                    reattach()
                },
                onResetFontSize = {
                    fontSizePx = 44
                    reattach()
                },
                onChangeLetterSpacing = { delta ->
                    letterSpacing = (letterSpacing + delta).coerceIn(-5f, 25f)
                    reattach()
                },
                onResetLetterSpacing = {
                    letterSpacing = 0f
                    reattach()
                },
                onChangeLineSpacing = { delta ->
                    lineSpacing += delta
                    reattach()
                },
                onResetLineSpacing = {
                    lineSpacing = 0
                    reattach()
                },
                onChangeVerticalOffset = { delta ->
                    verticalOffset += delta
                    reattach()
                },
                onResetVerticalOffset = {
                    verticalOffset = 0
                    reattach()
                }
            )
        }

        reattach()

        try {
            composeTestRule.setContent {
                FloatingQuickAccessBar(
                    allActions = openActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    pauseAutoHide = true
                )
            }

            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID")
                .assertIsDisplayed()
                .performClick()
            composeTestRule.waitForIdle()

            // Horizontal pill for FONT_SIZE
            composeTestRule.onNodeWithTag("qa_reader_tool_font_size").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("reader_enlarged_pill").assertIsDisplayed()
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("44px")

            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(48, fontSizePx)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("48px")

            composeTestRule.onNodeWithTag("reader_live_minus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(44, fontSizePx)

            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(48, fontSizePx)

            // Tapping center value resets to default
            composeTestRule.onNodeWithTag("reader_live_value_text").performClick()
            composeTestRule.waitForIdle()
            assertEquals(44, fontSizePx)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("44px")

            // Dismiss enlarged pill via outside tap, then open flyout for vertical pill (VERTICAL_OFFSET)
            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("reader_enlarged_pill").assertDoesNotExist()

            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("qa_reader_tool_vertical_offset").performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("reader_enlarged_pill").assertIsDisplayed()
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("0dp")

            // Up arrow (minus_btn) shifts -3dp
            composeTestRule.onNodeWithTag("reader_live_minus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(-3, verticalOffset)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("-3dp")

            // Down arrow (plus_btn) shifts +3dp back to 0dp, then +3dp
            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.onNodeWithTag("reader_live_plus_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(3, verticalOffset)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("+3dp")

            // Reset via center value tap
            composeTestRule.onNodeWithTag("reader_live_value_text").performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, verticalOffset)
            composeTestRule.onNodeWithTag("reader_live_value_text").assertTextEquals("0dp")
        } finally {
            ActiveReaderToolsController.detach("test_tools_enlarged_reader")
        }
    }

    @Test
    fun quickAccessSettingsSection_persistsReaderToolsPanelStyleToggle() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("tools_panel_style_settings")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }

        assertEquals(ReaderToolsPanelStyle.ENLARGED_BUTTON, manager.readerToolsPanelStyle)
        assertEquals(ReaderEnlargedCornerStyle.DP_20, manager.readerEnlargedCornerStyle)

        composeTestRule.setContent {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                QuickAccessSettingsSection(
                    allQuickActions = quickActions,
                    prefsManager = manager,
                    primaryColor = Color(0xFF006494),
                    onOpenActionPicker = {}
                )
            }
        }

        // Enlarged button corner style selector must be visible when ENLARGED_BUTTON is selected
        composeTestRule.onNodeWithTag("qa_enlarged_corner_5dp").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ReaderEnlargedCornerStyle.DP_5, manager.readerEnlargedCornerStyle)
        assertEquals(QuickAccessCornerStyle.OVAL, manager.quickBarCornerStyle)

        composeTestRule.onNodeWithTag("qa_enlarged_corner_10dp").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ReaderEnlargedCornerStyle.DP_10, manager.readerEnlargedCornerStyle)

        // Switching to DETAILED_CARD hides the enlarged button corner selector
        composeTestRule.onNodeWithTag("qa_tools_panel_style_kart").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ReaderToolsPanelStyle.DETAILED_CARD, manager.readerToolsPanelStyle)
        composeTestRule.onNodeWithTag("qa_enlarged_corner_10dp").assertDoesNotExist()

        val reloaded = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }
        assertEquals(ReaderToolsPanelStyle.DETAILED_CARD, reloaded.readerToolsPanelStyle)
        assertEquals(ReaderEnlargedCornerStyle.DP_10, reloaded.readerEnlargedCornerStyle)

        composeTestRule.onNodeWithTag("qa_tools_panel_style_buton").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ReaderToolsPanelStyle.ENLARGED_BUTTON, manager.readerToolsPanelStyle)
        composeTestRule.onNodeWithTag("qa_enlarged_corner_20dp").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals(ReaderEnlargedCornerStyle.DP_20, manager.readerEnlargedCornerStyle)
    }

    @Test
    fun floatingQuickAccessBar_readerToolsFlyout_adaptsToHorizontalAndBottomDockedModes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("reader_tools_flyout_orientation")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val openActions = DelailulQuickAccessCatalog.buildQuickActions(isReaderOpen = true)

        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = openActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", QUICK_ACTION_READER_TOOLS_SET_ID)
            )
            setQuickBarOrientation(context, QuickAccessOrientation.HORIZONTAL)
            setQuickBarPosition(context, xFraction = 0.5f, yFraction = 0.5f, bottomDocked = true)
        }

        ActiveReaderToolsController.attach(
            zikirKey = "test_tools_orient",
            fontSizePx = 44,
            letterSpacingOffset = 0f,
            lineSpacingOffset = 0,
            verticalOffsetDp = 0,
            onOpenCategory = {},
            onChangeFontSize = {},
            onResetFontSize = {},
            onChangeLetterSpacing = {},
            onResetLetterSpacing = {},
            onChangeLineSpacing = {},
            onResetLineSpacing = {},
            onChangeVerticalOffset = {},
            onResetVerticalOffset = {}
        )

        try {
            composeTestRule.setContent {
                FloatingQuickAccessBar(
                    allActions = openActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    pauseAutoHide = true
                )
            }

            // Bottom-docked mode -> flyout must open horizontally (width > height)
            composeTestRule.onNodeWithTag("qa_bar_slot_$QUICK_ACTION_READER_TOOLS_SET_ID").performClick()
            composeTestRule.waitForIdle()

            val horizontalBounds = composeTestRule.onNodeWithTag("qa_reader_tools_flyout")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            assertTrue(horizontalBounds.width > horizontalBounds.height)
            ReaderToolKind.entries.forEach { tool ->
                composeTestRule.onNodeWithTag("qa_reader_tool_${tool.key}")
                    .assertIsDisplayed()
                    .assertTextEquals(tool.label)
            }

            // Switch to vertical edge bar -> flyout switches to vertical labeled menu aligned at top
            manager.setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            manager.setQuickBarPosition(context, xFraction = 0.0f, yFraction = 0.5f, bottomDocked = false)
            composeTestRule.waitForIdle()

            val verticalBounds = composeTestRule.onNodeWithTag("qa_reader_tools_flyout")
                .assertIsDisplayed()
                .getUnclippedBoundsInRoot()
            assertTrue(verticalBounds.height > verticalBounds.width)
            composeTestRule.onNodeWithTag("qa_reader_tool_category").assertTextEquals("Kategoriye Ekle")
        } finally {
            ActiveReaderToolsController.detach("test_tools_orient")
        }
    }

    @Test
    fun floatingQuickAccessBar_bottomDockedFlushAndSideEdgeYInvariantAcrossBottomBarChanges() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("position_stability")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", "qa_search")
            )
            setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            setQuickBarPosition(context, xFraction = 0.0f, yFraction = 0.45f, bottomDocked = false)
        }

        val bottomBarHeightState = mutableStateOf(56.dp)

        composeTestRule.setContent {
            Box(
                modifier = Modifier
                    .size(width = 360.dp, height = 720.dp)
                    .testTag("test_bar_root")
            ) {
                FloatingQuickAccessBar(
                    allActions = quickActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    bottomBarHeightDp = bottomBarHeightState.value,
                    pauseAutoHide = true
                )
            }
        }

        composeTestRule.waitForIdle()
        val sideTopWithNav = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot().top

        // Entering ReaderScreen hides the app bottom navigation bar (56.dp -> 0.dp);
        // side-docked vertical bar must not jump downwards or shift Y.
        bottomBarHeightState.value = 0.dp
        composeTestRule.waitForIdle()
        val sideTopReader = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot().top
        assertEquals(sideTopWithNav.value, sideTopReader.value, 0.5f)

        // Bottom-docked mode on ReaderScreen must sit flush against screen bottom (0.dp gap)
        manager.setQuickBarPosition(context, xFraction = 0.5f, yFraction = 0.45f, bottomDocked = true)
        composeTestRule.waitForIdle()
        val rootBounds = composeTestRule.onNodeWithTag("test_bar_root").getUnclippedBoundsInRoot()
        val barBoundsReaderBottom = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.bottom.value, barBoundsReaderBottom.bottom.value, 0.5f)

        // With 56.dp bottom navigation bar visible, bottom-docked bar sits flush on top of it
        bottomBarHeightState.value = 56.dp
        composeTestRule.waitForIdle()
        val barBoundsNavBottom = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.bottom.value - 56f, barBoundsNavBottom.bottom.value, 0.5f)
    }

    @Test
    fun quickAccessBarAndSideMenu_keepPositionAndPanelSizeAcrossFullScreenAndPageTransitions() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("fullscreen_invariance")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems()
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", "qa_search")
            )
            setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            setQuickBarPosition(context, xFraction = 0.0f, yFraction = 0.25f, bottomDocked = false)
        }

        val isExpandedState = mutableStateOf(true)
        val isBottomBarVisibleState = mutableStateOf(true)
        var capturedView: View? = null
        var statusTop36Px = 0
        var navBottom24Px = 0

        composeTestRule.setContent {
            capturedView = LocalView.current
            val density = LocalDensity.current
            statusTop36Px = with(density) { 36.dp.toPx().roundToInt() }
            navBottom24Px = with(density) { 24.dp.toPx().roundToInt() }

            val statusTopPadding = rememberInvariantStatusBarTopDp()
            val navBottomPadding = rememberInvariantNavigationBarBottomDp()
            val activeBottomBarDp = if (isBottomBarVisibleState.value) ElementVisibilityManager.navBarHeightDp.dp else 0.dp
            val sideMenuSafeBottom = maxOf(navBottomPadding, ElementVisibilityManager.navBarHeightDp.dp) + 8.dp

            Box(
                modifier = Modifier
                    .size(width = 360.dp, height = 720.dp)
                    .testTag("invariance_test_root")
            ) {
                FloatingSideMenu(
                    items = sideItems,
                    hiddenItemIds = emptySet(),
                    isExpanded = isExpandedState.value,
                    onExpandChange = { isExpandedState.value = it },
                    onItemClick = {},
                    themeColor = Color(0xFF006494),
                    size = SideMenuSize.LARGE,
                    expandedSafePadding = PaddingValues(
                        top = statusTopPadding + 60.dp,
                        bottom = sideMenuSafeBottom
                    ),
                    modifier = Modifier.align(Alignment.CenterEnd)
                )

                FloatingQuickAccessBar(
                    allActions = quickActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    bottomBarHeightDp = activeBottomBarDp,
                    pauseAutoHide = true
                )
            }
        }

        val hostView = requireNotNull(capturedView)

        fun dispatchSystemBars(statusVisible: Boolean) {
            composeTestRule.runOnUiThread {
                val statusInsets = if (statusVisible) Insets.of(0, statusTop36Px, 0, 0) else Insets.NONE
                val navInsets = Insets.of(0, 0, 0, navBottom24Px)
                val compat = WindowInsetsCompat.Builder()
                    .setInsets(WindowInsetsCompat.Type.statusBars(), statusInsets)
                    .setInsetsIgnoringVisibility(WindowInsetsCompat.Type.statusBars(), Insets.of(0, statusTop36Px, 0, 0))
                    .setVisible(WindowInsetsCompat.Type.statusBars(), statusVisible)
                    .setInsets(WindowInsetsCompat.Type.navigationBars(), navInsets)
                    .setInsetsIgnoringVisibility(WindowInsetsCompat.Type.navigationBars(), navInsets)
                    .setVisible(WindowInsetsCompat.Type.navigationBars(), true)
                    .build()
                ViewCompat.dispatchApplyWindowInsets(hostView.rootView, compat)
            }
            composeTestRule.waitForIdle()
        }

        // 1. Home / Normal mode (bottom bar visible, status bar visible)
        dispatchSystemBars(statusVisible = true)
        val homeBarBounds = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()
        val homeMenuBounds = composeTestRule.onNodeWithTag("floating_side_menu_panel").getUnclippedBoundsInRoot()

        // 2. Enter ReaderScreen Normal mode (bottom bar hidden, status bar visible)
        isBottomBarVisibleState.value = false
        composeTestRule.waitForIdle()
        val readerNormalBarBounds = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()
        val readerNormalMenuBounds = composeTestRule.onNodeWithTag("floating_side_menu_panel").getUnclippedBoundsInRoot()

        assertEquals(homeBarBounds.top.value, readerNormalBarBounds.top.value, 0.5f)
        assertEquals(homeMenuBounds.top.value, readerNormalMenuBounds.top.value, 0.5f)
        assertEquals(homeMenuBounds.height.value, readerNormalMenuBounds.height.value, 0.5f)

        // 3. Toggle ReaderScreen to Full-Screen mode (status bar hidden)
        dispatchSystemBars(statusVisible = false)
        val readerFullBarBounds = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()
        val readerFullMenuBounds = composeTestRule.onNodeWithTag("floating_side_menu_panel").getUnclippedBoundsInRoot()

        assertEquals(readerNormalBarBounds.top.value, readerFullBarBounds.top.value, 0.5f)
        assertEquals(readerNormalMenuBounds.top.value, readerFullMenuBounds.top.value, 0.5f)
        assertEquals(readerNormalMenuBounds.height.value, readerFullMenuBounds.height.value, 0.5f)

        // 4. Collapsed handle must also stay vertically fixed across Full-Screen <-> Normal and page changes
        isExpandedState.value = false
        composeTestRule.waitForIdle()
        val fullHandleBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle").getUnclippedBoundsInRoot()

        dispatchSystemBars(statusVisible = true)
        isBottomBarVisibleState.value = true
        composeTestRule.waitForIdle()
        val homeHandleBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle").getUnclippedBoundsInRoot()

        assertEquals(fullHandleBounds.top.value, homeHandleBounds.top.value, 0.5f)

        // 5. Bottom-docked bar on ReaderScreen stays flush at bottom and invariant across Full-Screen <-> Normal
        isBottomBarVisibleState.value = false
        manager.setQuickBarPosition(context, xFraction = 0.5f, yFraction = 0.25f, bottomDocked = true)
        dispatchSystemBars(statusVisible = true)
        val dockNormalBounds = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()

        dispatchSystemBars(statusVisible = false)
        val dockFullBounds = composeTestRule.onNodeWithTag("floating_quick_access_bar").getUnclippedBoundsInRoot()

        val rootBounds = composeTestRule.onNodeWithTag("invariance_test_root").getUnclippedBoundsInRoot()
        assertEquals(dockNormalBounds.top.value, dockFullBounds.top.value, 0.5f)
        assertEquals(rootBounds.bottom.value, dockFullBounds.bottom.value, 0.5f)
    }

    @Test
    fun floatingSideMenu_dragHandleToLeftAndBackRight_docksExpandsAndPersists() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("side_menu_left_right")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems(activeCardNumber = 2)
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }
        assertFalse(manager.isSideMenuOnLeft)

        val isExpandedState = mutableStateOf(false)
        var dragPxDistance = 0f

        composeTestRule.setContent {
            dragPxDistance = with(LocalDensity.current) { 260.dp.toPx() }
            Box(
                modifier = Modifier
                    .size(width = 360.dp, height = 720.dp)
                    .testTag("side_drag_root")
            ) {
                FloatingSideMenu(
                    items = sideItems,
                    hiddenItemIds = emptySet(),
                    isExpanded = isExpandedState.value,
                    onExpandChange = { isExpandedState.value = it },
                    onItemClick = {},
                    themeColor = Color(0xFF006494),
                    isOnLeftSide = manager.isSideMenuOnLeft,
                    onSideChange = { manager.setSideMenuOnLeft(context, it) }
                )
            }
        }

        val rootBounds = composeTestRule.onNodeWithTag("side_drag_root").getUnclippedBoundsInRoot()

        // Initially docked at right edge
        val rightHandleBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.right.value, rightHandleBounds.right.value, 1f)

        // Drag handle across centerline to the left edge
        composeTestRule.onNodeWithTag("floating_side_menu_handle").performTouchInput {
            down(center)
            moveBy(Offset(-dragPxDistance, 0f))
            up()
        }
        composeTestRule.waitForIdle()

        assertTrue(manager.isSideMenuOnLeft)
        val leftHandleBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.left.value, leftHandleBounds.left.value, 1f)

        // Verify persistence across reload
        val reloaded = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }
        assertTrue(reloaded.isSideMenuOnLeft)

        // Expanding while docked on left aligns panel to left edge and hide collapses back to left handle
        composeTestRule.onNodeWithTag("floating_side_menu_handle").performClick()
        composeTestRule.waitForIdle()
        val leftPanelBounds = composeTestRule.onNodeWithTag("floating_side_menu_panel")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertEquals(rootBounds.left.value, leftPanelBounds.left.value, 1f)

        composeTestRule.onNodeWithTag("floating_side_menu_hide_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        val collapsedLeftBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertEquals(rootBounds.left.value, collapsedLeftBounds.left.value, 1f)

        // Drag handle back to the right edge
        composeTestRule.onNodeWithTag("floating_side_menu_handle").performTouchInput {
            down(center)
            moveBy(Offset(dragPxDistance, 0f))
            up()
        }
        composeTestRule.waitForIdle()

        assertFalse(manager.isSideMenuOnLeft)
        val returnedRightBounds = composeTestRule.onNodeWithTag("floating_side_menu_handle").getUnclippedBoundsInRoot()
        assertEquals(rootBounds.right.value, returnedRightBounds.right.value, 1f)
    }

    @Test
    fun sideMenuAndQuickAccessBar_autoHideToEdgeHandlesAfter5Seconds() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("autohide_5s")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val sideItems = sampleSideMenuItems(activeCardNumber = 1)
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = sideItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = listOf("qa_home", "qa_search")
            )
            setQuickBarOrientation(context, QuickAccessOrientation.VERTICAL)
            setQuickBarPosition(context, xFraction = 0.0f, yFraction = 0.25f, bottomDocked = false)
        }

        val isExpandedState = mutableStateOf(false)
        var dragPxDistance = 0f

        composeTestRule.setContent {
            dragPxDistance = with(LocalDensity.current) { 260.dp.toPx() }
            Box(
                modifier = Modifier
                    .size(width = 360.dp, height = 720.dp)
                    .testTag("autohide_root")
            ) {
                FloatingSideMenu(
                    items = sideItems,
                    hiddenItemIds = emptySet(),
                    isExpanded = isExpandedState.value,
                    onExpandChange = { isExpandedState.value = it },
                    onItemClick = {},
                    themeColor = Color(0xFF006494),
                    isOnLeftSide = manager.isSideMenuOnLeft,
                    onSideChange = { manager.setSideMenuOnLeft(context, it) },
                    autoHideOnEdge = manager.isSideMenuAutoHide
                )

                FloatingQuickAccessBar(
                    allActions = quickActions,
                    prefsManager = manager,
                    themeColor = Color(0xFF006494),
                    onItemClick = {},
                    pauseAutoHide = false
                )
            }
        }

        // At 0s and 4.0s both handles/bars remain visible
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_quick_access_bar").assertIsDisplayed()

        composeTestRule.mainClock.advanceTimeBy(4_000L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_quick_access_bar").assertIsDisplayed()

        // Crossing 5s threshold collapses both into slim curved edge handles
        composeTestRule.mainClock.advanceTimeBy(1_200L)
        composeTestRule.waitForIdle()

        val sideEdgeBounds = composeTestRule.onNodeWithTag("floating_side_menu_edge_handle")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        composeTestRule.onNodeWithTag("floating_quick_access_edge_handle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("floating_quick_access_bar").assertDoesNotExist()

        // Accessible edge handle touch box stays >= 48dp (visual pill inside is 12dp)
        assertTrue(sideEdgeBounds.width in 48.dp..56.dp)

        // Dragging slim edge handle to the left switches side cleanly
        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").performTouchInput {
            down(center)
            moveBy(Offset(-dragPxDistance, 0f))
            up()
        }
        composeTestRule.waitForIdle()
        assertTrue(manager.isSideMenuOnLeft)

        // Waiting 5s again tucks into left slim edge handle, and tapping it opens the panel
        composeTestRule.mainClock.advanceTimeBy(5_200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(isExpandedState.value)
        composeTestRule.onNodeWithTag("floating_side_menu_panel").assertIsDisplayed()
    }

    @Test
    fun floatingSideMenu_hiddenHandleStillAllowsProgrammaticPanelExpand() {
        val sideItems = sampleSideMenuItems(activeCardNumber = 1)
        val isExpandedState = mutableStateOf(false)

        composeTestRule.setContent {
            FloatingSideMenu(
                items = sideItems,
                hiddenItemIds = emptySet(),
                isExpanded = isExpandedState.value,
                onExpandChange = { isExpandedState.value = it },
                onItemClick = {},
                themeColor = Color(0xFF006494),
                showHandle = false
            )
        }

        // Handle is hidden both immediately and after 5s
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").assertDoesNotExist()
        composeTestRule.mainClock.advanceTimeBy(5_200L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").assertDoesNotExist()

        // Programmatic / QuickAccess toggle still opens the panel cleanly
        isExpandedState.value = true
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("floating_side_menu_panel").assertIsDisplayed()

        // Collapsing hides panel without showing handle
        composeTestRule.onNodeWithTag("floating_side_menu_hide_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        assertFalse(isExpandedState.value)
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertDoesNotExist()
        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").assertDoesNotExist()
    }

    @Test
    fun mainApp_coldComposesCleanlyWithoutExcessiveInsetRecompositions() {
        var invariantCompositionCount = 0
        val topObserved = mutableStateOf(0.dp)
        val bottomObserved = mutableStateOf(0.dp)

        composeTestRule.setContent {
            invariantCompositionCount++
            topObserved.value = rememberInvariantStatusBarTopDp()
            bottomObserved.value = rememberInvariantNavigationBarBottomDp()
            MainApp()
        }

        composeTestRule.waitForIdle()
        assertTrue(
            "Expected bounded initial compositions without snapshot mutation loop, got $invariantCompositionCount",
            invariantCompositionCount <= 3
        )
        assertEquals(0, ZikirDataStore.CORE_CARD_COUNT)
        assertEquals(0, ZikirDataStore.getAllCardNumbers().size)
        composeTestRule.onNodeWithTag("home_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_side_menu_handle").assertIsDisplayed()
        composeTestRule.onNodeWithTag("floating_quick_access_bar").assertIsDisplayed()
    }

    @Test
    fun cardModeSelectorRow_displaysThreeModesIncludingFullTuval_andSelectsCanvas() {
        val selectedMode = mutableStateOf("full")
        composeTestRule.setContent {
            com.example.ui.screens.CardModeSelectorRow(
                selectedMode = selectedMode.value,
                onModeChange = { selectedMode.value = it },
                primaryColor = Color(0xFF006494),
                tagPrefix = "test_card"
            )
        }

        composeTestRule.onNodeWithTag("test_card_mode_16_9").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_card_mode_full").assertIsDisplayed()
        composeTestRule.onNodeWithTag("test_card_mode_canvas").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals("canvas", selectedMode.value)
    }

    @Test
    fun floatingSideMenu_edgeHandleTapWidthIsAtLeast48dp_andTapNearInnerEdgeOpensPanel() {
        val sideItems = sampleSideMenuItems(activeCardNumber = 1)
        val isExpandedState = mutableStateOf(false)

        composeTestRule.setContent {
            Box(modifier = Modifier.fillMaxSize()) {
                FloatingSideMenu(
                    items = sideItems,
                    hiddenItemIds = emptySet(),
                    isExpanded = isExpandedState.value,
                    onExpandChange = { isExpandedState.value = it },
                    onItemClick = {},
                    themeColor = Color(0xFF006494),
                    autoHideOnEdge = true,
                    autoHideDelayMs = 100L
                )
            }
        }

        composeTestRule.mainClock.advanceTimeBy(300L)
        composeTestRule.waitForIdle()

        val bounds = composeTestRule.onNodeWithTag("floating_side_menu_edge_handle")
            .assertIsDisplayed()
            .getUnclippedBoundsInRoot()
        assertTrue("Expected edge handle touch width >= 48.dp, got ${bounds.width}", bounds.width >= 48.dp)
        assertTrue("Expected edge handle touch height >= 48.dp, got ${bounds.height}", bounds.height >= 48.dp)

        composeTestRule.onNodeWithTag("floating_side_menu_edge_handle").performTouchInput {
            down(Offset(width * 0.25f, height * 0.5f))
            up()
        }
        composeTestRule.waitForIdle()
        assertTrue(isExpandedState.value)
        composeTestRule.onNodeWithTag("floating_side_menu_panel").assertIsDisplayed()
    }

    @Test
    fun homeScreen_redResumeButtonTriggersDirectResumeCallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.components.globalUserAnnotations.clear()
        seedSampleCoreCards()
        try {
            com.example.ui.components.saveReaderContentMode(context, "1", ReaderContentMode.ANLAM)
            com.example.ui.components.saveReaderLastPage(context, "1", ReaderContentMode.ANLAM, pageIndex = 3, totalPages = 9)

            var normalClickCard = -1
            var resumeClickCard = -1
            var resumeSnapshot: com.example.ui.components.ReaderProgressSnapshot? = null
            val cards = listOf(1)

            composeTestRule.setContent {
                val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { cards.size })
                com.example.ui.screens.HomeScreen(
                    pagerState = pagerState,
                    filteredHomeCards = cards,
                    cardViewMode = "full",
                    onCardClick = { normalClickCard = it },
                    onResumeBadgeClick = { cardNum, snap ->
                        resumeClickCard = cardNum
                        resumeSnapshot = snap
                    }
                )
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("full_kart_resume_1").assertDoesNotExist()

            val page1Block = com.example.ui.components.ReaderPassageBlock(
                id = "b_1",
                verseId = "esma_1_anlam_1",
                baseVerseId = "esma_1_anlam_1",
                kind = com.example.ui.components.PassageKind.VIRTUE_TRANSLATION,
                displayHtml = "Örnek anlam metni",
                sourceOrderIndex = 0,
                isArabic = false
            )
            val dummyPages = List(9) { idx ->
                com.example.ui.components.BookReaderPage(
                    pageIndex = idx,
                    blocks = if (idx == 3) listOf(page1Block) else emptyList()
                )
            }
            composeTestRule.runOnUiThread {
                com.example.ui.components.toggleReadingBookmarkForSelection(
                    context = context,
                    zikirKey = "1",
                    mode = ReaderContentMode.ANLAM,
                    verseId = "esma_1_anlam_1",
                    start = 0,
                    end = 5,
                    editingAnnotationId = null,
                    currentPages = dummyPages,
                    currentPageIndex = 3
                )
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("full_kart_resume_1").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()

            assertEquals(-1, normalClickCard)
            assertEquals(1, resumeClickCard)
            assertEquals(ReaderContentMode.ANLAM, resumeSnapshot?.mode)
            assertEquals(3, resumeSnapshot?.currentPage)
            assertEquals(9, resumeSnapshot?.totalPages)

            composeTestRule.runOnUiThread {
                val activeId = com.example.ui.components.findReadingBookmarkForZikir("1")!!.id
                com.example.ui.components.toggleReadingBookmarkForSelection(
                    context = context,
                    zikirKey = "1",
                    mode = ReaderContentMode.ANLAM,
                    verseId = "esma_1_anlam_1",
                    start = 0,
                    end = 5,
                    editingAnnotationId = activeId,
                    currentPages = dummyPages,
                    currentPageIndex = 3
                )
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("full_kart_resume_1").assertDoesNotExist()
        } finally {
            clearSampleCoreCards()
            com.example.ui.components.globalUserAnnotations.clear()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test
    fun home169AndCategoryCards_hideResumeBadgeUntilReadingBookmarkIsMarked() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.components.globalUserAnnotations.clear()
        seedSampleCoreCards()
        try {
            val customZikir = com.example.ui.screens.CustomZikir(
                id = "custom_zikir_test_1",
                title = "Özel Kayıt",
                arabicReading1 = "بِسْمِ اللّٰهِ",
                turkishTranslation = "Bismillah"
            )
            val category = com.example.ui.screens.CategoryItem(
                id = "cat_test_1",
                name = "Test Kategori",
                type = "records",
                zikirs = mutableListOf(customZikir)
            )

            com.example.ui.components.saveReaderContentMode(context, "1", ReaderContentMode.ARAPCA)
            com.example.ui.components.saveReaderLastPage(context, "1", ReaderContentMode.ARAPCA, pageIndex = 2, totalPages = 5)
            com.example.ui.components.saveReaderContentMode(context, customZikir.id, ReaderContentMode.OKUNUSU)
            com.example.ui.components.saveReaderLastPage(context, customZikir.id, ReaderContentMode.OKUNUSU, pageIndex = 1, totalPages = 4)

            val homeModeState = mutableStateOf("16_9")
            val showCategoryScreen = mutableStateOf(false)
            val catModeState = mutableStateOf("16_9")
            val cards = listOf(1)

            composeTestRule.setContent {
                if (!showCategoryScreen.value) {
                    val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { cards.size })
                    com.example.ui.screens.HomeScreen(
                        pagerState = pagerState,
                        filteredHomeCards = cards,
                        cardViewMode = homeModeState.value,
                        onCardClick = {},
                        onResumeBadgeClick = { _, _ -> }
                    )
                } else {
                    com.example.ui.screens.CategoryDetailScreen(
                        category = category,
                        categoryType = "records",
                        themeColor = Color(0xFF006494),
                        cardColorId = "blue",
                        isMixedColors = false,
                        cardViewMode = catModeState.value,
                        fullCardStyle = "style_1",
                        searchQuery = "",
                        onAddZikirClick = {},
                        onZikirClick = {},
                        onCategoryUpdated = {},
                        onCategoryDeleted = {},
                        onBack = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("home_16_9_resume_1").assertDoesNotExist()

            val homePages = List(5) { idx ->
                com.example.ui.components.BookReaderPage(
                    pageIndex = idx,
                    blocks = if (idx == 2) listOf(
                        com.example.ui.components.ReaderPassageBlock(
                            id = "h_2",
                            verseId = "esma_1_arapca_2",
                            baseVerseId = "esma_1_arapca_2",
                            kind = com.example.ui.components.PassageKind.ARABIC1,
                            displayHtml = "بِسْمِ اللّٰهِ",
                            sourceOrderIndex = 0,
                            isArabic = true
                        )
                    ) else emptyList()
                )
            }
            composeTestRule.runOnUiThread {
                com.example.ui.components.toggleReadingBookmarkForSelection(
                    context = context,
                    zikirKey = "1",
                    mode = ReaderContentMode.ARAPCA,
                    verseId = "esma_1_arapca_2",
                    start = 0,
                    end = 5,
                    editingAnnotationId = null,
                    currentPages = homePages,
                    currentPageIndex = 2
                )
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("home_16_9_resume_1").assertIsDisplayed()

            composeTestRule.runOnUiThread { showCategoryScreen.value = true }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("zikir_16_9_resume_${customZikir.id}").assertDoesNotExist()

            composeTestRule.runOnUiThread { catModeState.value = "full" }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("zikir_full_resume_${customZikir.id}").assertDoesNotExist()

            val catPages = List(4) { idx ->
                com.example.ui.components.BookReaderPage(
                    pageIndex = idx,
                    blocks = if (idx == 1) listOf(
                        com.example.ui.components.ReaderPassageBlock(
                            id = "c_1",
                            verseId = "custom_${customZikir.id}_okunusu_1",
                            baseVerseId = "custom_${customZikir.id}_okunusu_1",
                            kind = com.example.ui.components.PassageKind.VIRTUE_TRANSLIT,
                            displayHtml = "Bismillah",
                            sourceOrderIndex = 0,
                            isArabic = false
                        )
                    ) else emptyList()
                )
            }
            composeTestRule.runOnUiThread {
                com.example.ui.components.toggleReadingBookmarkForSelection(
                    context = context,
                    zikirKey = customZikir.id,
                    mode = ReaderContentMode.OKUNUSU,
                    verseId = "custom_${customZikir.id}_okunusu_1",
                    start = 0,
                    end = 4,
                    editingAnnotationId = null,
                    currentPages = catPages,
                    currentPageIndex = 1
                )
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("zikir_full_resume_${customZikir.id}").assertIsDisplayed()

            composeTestRule.runOnUiThread { catModeState.value = "16_9" }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("zikir_16_9_resume_${customZikir.id}").assertIsDisplayed()
        } finally {
            clearSampleCoreCards()
            com.example.ui.components.globalUserAnnotations.clear()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun reader_stickyContentMode_preservedAcrossSectionTransitionsAndNonDestructiveFallback() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)
        seedSampleCoreCards()
        try {
            val currentCard = mutableStateOf(1)
            composeTestRule.setContent {
                androidx.compose.runtime.key(currentCard.value) {
                    com.example.ui.screens.ReaderScreen(
                        cardNumber = currentCard.value,
                        themeColor = Color(0xFF006494),
                        onBack = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.ARAPCA, ActiveReaderModeController.currentMode)

            composeTestRule.runOnUiThread {
                ActiveReaderModeController.requestModeChange(ReaderContentMode.OKUNUSU)
            }
            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.OKUNUSU, ActiveReaderModeController.currentMode)
            assertEquals(ReaderContentMode.OKUNUSU, com.example.ui.components.loadPreferredReaderContentMode(context))

            composeTestRule.runOnUiThread { currentCard.value = 2 }
            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.OKUNUSU, ActiveReaderModeController.currentMode)

            composeTestRule.runOnUiThread { currentCard.value = 14 }
            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.ANLAM, ActiveReaderModeController.currentMode)
            assertEquals(ReaderContentMode.OKUNUSU, com.example.ui.components.loadPreferredReaderContentMode(context))

            composeTestRule.runOnUiThread { currentCard.value = 3 }
            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.OKUNUSU, ActiveReaderModeController.currentMode)
        } finally {
            clearSampleCoreCards()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun reader_readingTools_areIsolatedPerContentModeAndApplyToAllModes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)
        seedSampleCoreCards()
        try {
            val currentCard = mutableStateOf(1)
            composeTestRule.setContent {
                androidx.compose.runtime.key(currentCard.value) {
                    com.example.ui.screens.ReaderScreen(
                        cardNumber = currentCard.value,
                        themeColor = Color(0xFF006494),
                        onBack = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.ARAPCA, ActiveReaderModeController.currentMode)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(4)
                ActiveReaderToolsController.changeLetterSpacing(2.0f)
                ActiveReaderToolsController.changeLineSpacing(6)
                ActiveReaderToolsController.changeVerticalOffset(5)
            }
            composeTestRule.waitForIdle()
            assertEquals(48, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(6, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(5, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.OKUNUSU) }
            composeTestRule.waitForIdle()
            assertEquals(44, ActiveReaderToolsController.fontSizePx)
            assertEquals(0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(0, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(0, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(8)
                ActiveReaderToolsController.changeLetterSpacing(1.5f)
                ActiveReaderToolsController.changeLineSpacing(4)
                ActiveReaderToolsController.changeVerticalOffset(-3)
            }
            composeTestRule.waitForIdle()
            assertEquals(52, ActiveReaderToolsController.fontSizePx)
            assertEquals(1.5f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(4, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(-3, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.ANLAM) }
            composeTestRule.waitForIdle()
            assertEquals(44, ActiveReaderToolsController.fontSizePx)
            assertEquals(0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(0, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(0, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(-4)
                ActiveReaderToolsController.changeLetterSpacing(3.0f)
                ActiveReaderToolsController.changeLineSpacing(10)
                ActiveReaderToolsController.changeVerticalOffset(9)
            }
            composeTestRule.waitForIdle()
            assertEquals(40, ActiveReaderToolsController.fontSizePx)
            assertEquals(3.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(10, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(9, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.ARAPCA) }
            composeTestRule.waitForIdle()
            assertEquals(48, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(6, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(5, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.OKUNUSU) }
            composeTestRule.waitForIdle()
            assertEquals(52, ActiveReaderToolsController.fontSizePx)
            assertEquals(1.5f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(4, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(-3, ActiveReaderToolsController.verticalOffsetDp)

            val baseConfig = com.example.ui.components.ReaderStyleConfig(
                arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                fontSizePx = 52,
                effectiveArabicLineSpacingOffset = 10,
                effectiveArabicLetterSpacingOffset = 3.0f,
                arabicTextColor = Color.Black,
                transliterationTextColor = Color.DarkGray,
                translationTextColor = Color.DarkGray,
                paragraphTextColor = Color.DarkGray,
                arabic1Align = "CENTER",
                arabic2Align = "CENTER",
                turkishAlign = "CENTER",
                virtuesTrAlign = "LEFT",
                virtuesArAlign = "CENTER",
                separatorStyle = null,
                separatorSize = null,
                separatorColorId = null
            )
            val okunusuStyle = com.example.ui.components.buildBlockTextStyle(
                com.example.ui.components.ReaderPassageBlock(
                    id = "b1",
                    verseId = "v1",
                    kind = com.example.ui.components.PassageKind.ARABIC2,
                    displayHtml = "Bismillahirrahmanirrahim"
                ),
                baseConfig
            )
            val anlamStyle = com.example.ui.components.buildBlockTextStyle(
                com.example.ui.components.ReaderPassageBlock(
                    id = "b2",
                    verseId = "v2",
                    kind = com.example.ui.components.PassageKind.TURKISH,
                    displayHtml = "Rahman ve Rahim olan Allah'ın adıyla"
                ),
                baseConfig
            )
            assertEquals(3.0f, okunusuStyle.letterSpacing.value, 0.01f)
            assertEquals(52f * 0.63f + 10f, okunusuStyle.lineHeight.value, 0.05f)
            assertEquals(3.0f, anlamStyle.letterSpacing.value, 0.01f)
            assertEquals(52f * 0.6174f + 10f, anlamStyle.lineHeight.value, 0.05f)
        } finally {
            clearSampleCoreCards()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun reader_globalTextLayout_sharesAllToolsBetweenOkunusuAndAnlam_whileKeepingArapcaIndependent() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)
        ElementVisibilityManager.setApplyTextSpacingGlobally(context, true)
        seedSampleCoreCards()
        try {
            val currentCard = mutableStateOf(1)
            composeTestRule.setContent {
                androidx.compose.runtime.key(currentCard.value) {
                    com.example.ui.screens.ReaderScreen(
                        cardNumber = currentCard.value,
                        themeColor = Color(0xFF006494),
                        onBack = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.ARAPCA, ActiveReaderModeController.currentMode)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(10)
                ActiveReaderToolsController.changeLetterSpacing(4.0f)
                ActiveReaderToolsController.changeLineSpacing(12)
                ActiveReaderToolsController.changeVerticalOffset(9)
            }
            composeTestRule.waitForIdle()

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.OKUNUSU) }
            composeTestRule.waitForIdle()
            assertEquals(44, ActiveReaderToolsController.fontSizePx)
            assertEquals(0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(0, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(0, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(6)
                ActiveReaderToolsController.changeLetterSpacing(2.5f)
                ActiveReaderToolsController.changeLineSpacing(8)
                ActiveReaderToolsController.changeVerticalOffset(7)
            }
            composeTestRule.waitForIdle()
            assertEquals(50, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.5f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(8, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(7, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.ANLAM) }
            composeTestRule.waitForIdle()
            assertEquals(50, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.5f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(8, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(7, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { currentCard.value = 2 }
            composeTestRule.waitForIdle()
            assertEquals(ReaderContentMode.ANLAM, ActiveReaderModeController.currentMode)
            assertEquals(50, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.5f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(8, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(7, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(-2)
                ActiveReaderToolsController.changeLetterSpacing(-0.5f)
                ActiveReaderToolsController.changeLineSpacing(-2)
                ActiveReaderToolsController.changeVerticalOffset(-3)
            }
            composeTestRule.waitForIdle()
            assertEquals(48, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(6, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(4, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.OKUNUSU) }
            composeTestRule.waitForIdle()
            assertEquals(48, ActiveReaderToolsController.fontSizePx)
            assertEquals(2.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(6, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(4, ActiveReaderToolsController.verticalOffsetDp)

            composeTestRule.runOnUiThread { ActiveReaderModeController.requestModeChange(ReaderContentMode.ARAPCA) }
            composeTestRule.waitForIdle()
            assertEquals(54, ActiveReaderToolsController.fontSizePx)
            assertEquals(4.0f, ActiveReaderToolsController.letterSpacingOffset, 0.001f)
            assertEquals(12, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(9, ActiveReaderToolsController.verticalOffsetDp)

            ElementVisibilityManager.load(context)
            assertEquals(48, ElementVisibilityManager.getGlobalFontSizePx(ReaderContentMode.OKUNUSU))
            assertEquals(48, ElementVisibilityManager.getGlobalFontSizePx(ReaderContentMode.ANLAM))
            assertEquals(2.0f, ElementVisibilityManager.getGlobalLetterSpacing(ReaderContentMode.ANLAM), 0.001f)
            assertEquals(6, ElementVisibilityManager.getGlobalLineSpacing(ReaderContentMode.ANLAM))
            assertEquals(4, ElementVisibilityManager.getGlobalNormalOffset(ReaderContentMode.ANLAM))
        } finally {
            clearSampleCoreCards()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
            ElementVisibilityManager.load(context)
        }
    }

    @Test
    fun customZikirReader_and_numberedHeadingParser_extractAndStyleSectionsCleanly() {
        val sampleHtml = """
            <h2>ÖRNEK BÖLÜM</h2>
            <div style="direction: rtl; text-align: right;">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ</div>
            <h3>OKUNUŞU</h3>
            <p class="transliteration">1. Örnek satır (C.C.)<br/>2. İkinci satır (C.C.)</p>
            <h3>TÜRKÇE ANLAMI</h3>
            <p>1. Örnek anlam satırı.<br/>2. İkinci anlam satırı.</p>
        """.trimIndent()
        val passages = com.example.ui.components.extractReaderPassages(
            zikirKey = "sample_numbered",
            arabicReading1 = "",
            arabicReading2 = "",
            turkishTranslation = "",
            virtuesAndSecrets = sampleHtml
        )
        val okunusuMode = com.example.ui.components.filterPassagesForMode(passages, ReaderContentMode.OKUNUSU)
        val anlamMode = com.example.ui.components.filterPassagesForMode(passages, ReaderContentMode.ANLAM)
        assertTrue(okunusuMode.any { it.displayHtml.contains("1. Örnek satır") })
        assertTrue(
            anlamMode.any {
                com.example.ui.components.parseHtmlToAnnotatedString(it.displayHtml).text.contains("1. Örnek anlam satırı.")
            }
        )
    }

    @Test
    fun sideMenuSettingsSection_includesTopShortcutsAndFiltersSideMenu() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val prefsName = testPrefsName("top_actions_visibility")
        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()

        val allSettingItems = DelailulQuickAccessCatalog.buildAllSideMenuSettingItems()
        val topActions = DelailulQuickAccessCatalog.buildSideMenuTopActionItems()
        val modeItems = DelailulQuickAccessCatalog.buildSideMenuItems()
        val sideItems = sampleSideMenuItems(activeCardNumber = 1)
        val quickActions = DelailulQuickAccessCatalog.buildQuickActions()
        assertEquals(topActions.size + modeItems.size, allSettingItems.size)
        val totalCount = allSettingItems.size

        val manager = QuickAccessPreferencesManager(prefsName = prefsName).apply {
            load(
                context = context,
                allSideMenuIds = allSettingItems.map { it.id },
                allQuickActionIds = quickActions.map { it.id },
                defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
            )
        }

        val expandedState = mutableStateOf(true)
        composeTestRule.setContent {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                ) {
                    SideMenuSettingsSection(
                        allSideMenuItems = allSettingItems,
                        prefsManager = manager,
                        primaryColor = Color(0xFF006494)
                    )
                }
                Box(modifier = Modifier.weight(1f)) {
                    FloatingSideMenu(
                        items = sideItems,
                        hiddenItemIds = manager.hiddenSideMenuIds,
                        isExpanded = expandedState.value,
                        onExpandChange = { expandedState.value = it },
                        onItemClick = {},
                        topActions = topActions,
                        onTopActionClick = {},
                        themeColor = Color(0xFF006494)
                    )
                }
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("side_menu_visible_count_badge").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("$totalCount/$totalCount").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_toggle_${DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID}")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()

        assertTrue(manager.hiddenSideMenuIds.contains(DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID))
        composeTestRule.onNodeWithText("${totalCount - 1}/$totalCount").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("side_menu_item_${DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID}")
            .assertDoesNotExist()
        composeTestRule.onNodeWithTag("side_menu_item_${DelailulQuickAccessCatalog.SIDE_TOP_AMOLED_ID}")
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("side_menu_show_all_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("side_menu_item_${DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID}")
            .assertIsDisplayed()

        context.getSharedPreferences(prefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun hatimTrackerScreen_disablesDirectCompletionAndShowsIndependentSectionProgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
        com.example.ui.screens.DailyVirdHatimManager.resetCurrentWeek(context)

        com.example.ui.components.saveReaderContentMode(context, "5", ReaderContentMode.ARAPCA)
        com.example.ui.components.saveReaderLastPage(
            context = context,
            zikirKey = "5",
            mode = ReaderContentMode.ARAPCA,
            pageIndex = 3,
            totalPages = 10
        )

        var openedCard = -1
        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = { openedCard = it },
                onDismiss = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Hatim İlerlemesi: 0 / 13").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_section_card_5"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Okunuyor • %40 (4/10)").assertIsDisplayed()

        composeTestRule.onNodeWithTag("hatim_section_card_5").performClick()
        composeTestRule.waitForIdle()

        assertFalse(com.example.ui.screens.DailyVirdHatimManager.isHizbCompleted(5))
        assertEquals(5, openedCard)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
    }

    @Test
    fun reader_alwaysEndsWithStandaloneNotesPage_acrossSeededSampleSections() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val density = androidx.compose.ui.unit.Density(3f, 1f)
        val fontFamilyResolver = androidx.compose.ui.text.font.createFontFamilyResolver(context)
        val textMeasurer = androidx.compose.ui.text.TextMeasurer(
            defaultFontFamilyResolver = fontFamilyResolver,
            defaultDensity = density,
            defaultLayoutDirection = androidx.compose.ui.unit.LayoutDirection.Ltr
        )
        val baseStyle = com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            fontSizePx = 44,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f,
            arabicTextColor = Color.Black,
            transliterationTextColor = Color.DarkGray,
            translationTextColor = Color.DarkGray,
            paragraphTextColor = Color.DarkGray,
            arabic1Align = "CENTER",
            arabic2Align = "CENTER",
            turkishAlign = "CENTER",
            virtuesTrAlign = "LEFT",
            virtuesArAlign = "CENTER",
            separatorStyle = null,
            separatorSize = null,
            separatorColorId = null
        )

        seedSampleCoreCards()
        try {
            for (cardNum in listOf(1, 2, 5, 14)) {
                val data = ZikirDataStore.getData(cardNum)
                val allPassages = com.example.ui.components.extractReaderPassages(
                    zikirKey = cardNum.toString(),
                    arabicReading1 = data.arabicReading1,
                    arabicReading2 = data.arabicReading2,
                    turkishTranslation = data.turkishTranslation,
                    virtuesAndSecrets = com.example.ui.screens.normalizeVirtuesHtml(data.virtuesAndSecrets)
                )
                ReaderContentMode.entries.forEach { mode ->
                    val filtered = com.example.ui.components.filterPassagesForMode(allPassages, mode)
                    val pages = com.example.ui.components.paginateReaderPassages(
                        passages = filtered,
                        textMeasurer = textMeasurer,
                        maxWidthPx = 960,
                        maxHeightPx = 1800,
                        density = density,
                        styleConfig = baseStyle,
                        estimatedNotesFooterHeightPx = 0,
                        includeNotes = true,
                        allowTrailingNotesPage = true,
                        alwaysTrailingNotesPage = true
                    )
                    assertTrue("Card $cardNum mode $mode should have at least 1 page", pages.isNotEmpty())
                    val lastPage = pages.last()
                    assertTrue("Card $cardNum mode $mode last page must include notes", lastPage.includeNotesFooter)
                    assertTrue("Card $cardNum mode $mode last page must be standalone notes page", lastPage.isNotesOnlyPage)
                    assertTrue("Card $cardNum mode $mode standalone notes page must have no text blocks", lastPage.blocks.isEmpty())
                    if (filtered.isNotEmpty()) {
                        assertTrue("Card $cardNum mode $mode with content must have >= 2 pages", pages.size >= 2)
                        assertFalse("Non-notes pages must not inline notes footer", pages.dropLast(1).any { it.includeNotesFooter })
                    }
                }
            }
        } finally {
            clearSampleCoreCards()
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun reader_noteEditMode_retainsFocusAndTextWithoutRepagination() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)
        seedSampleCoreCards()
        try {
            composeTestRule.setContent {
                com.example.ui.screens.ReaderScreen(
                    cardNumber = 5,
                    themeColor = Color(0xFF006494),
                    openAtLastPage = true,
                    onBack = {}
                )
            }

            composeTestRule.waitForIdle()
            val initialSnapshot = com.example.ui.components.loadReaderProgressSnapshot(context, "5")
            val initialTotalPages = initialSnapshot.totalPages
            assertTrue(initialTotalPages >= 2)
            assertEquals(initialTotalPages - 1, initialSnapshot.currentPage)

            composeTestRule.onNodeWithTag("reader_notes_section").assertIsDisplayed()
            composeTestRule.onNodeWithTag("note_edit_toggle_button").assertIsDisplayed().performClick()
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("note_edit_field").assertIsDisplayed()
            composeTestRule.onNode(hasSetTextAction()).assertIsFocused()

            val afterFocusSnapshot = com.example.ui.components.loadReaderProgressSnapshot(context, "5")
            assertEquals(initialTotalPages, afterFocusSnapshot.totalPages)
            assertEquals(initialSnapshot.currentPage, afterFocusSnapshot.currentPage)

            val longNote = "Birinci satır not\n".repeat(12) + "Son kelime"
            composeTestRule.onNode(hasSetTextAction())
                .performTextInput(longNote)
            composeTestRule.waitForIdle()

            composeTestRule.onNodeWithTag("note_edit_field").assertIsDisplayed()
            composeTestRule.onNode(hasSetTextAction()).assertIsFocused()
            val afterTypingSnapshot = com.example.ui.components.loadReaderProgressSnapshot(context, "5")
            assertEquals(initialTotalPages, afterTypingSnapshot.totalPages)
            assertEquals(initialSnapshot.currentPage, afterTypingSnapshot.currentPage)

            composeTestRule.onNodeWithTag("note_edit_toggle_button").performClick()
            composeTestRule.waitForIdle()
            assertEquals(longNote, ZikirDataStore.getData(5).userNote)
            composeTestRule.onNodeWithText(longNote).assertIsDisplayed()
        } finally {
            clearSampleCoreCards()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
    @Test
    fun reader_independentNoteToolsOnNotesPage_stayIsolatedFromReadingMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        ElementVisibilityManager.load(context)
        seedSampleCoreCards()
        try {
            val openLastState = mutableStateOf(true)
            val openPageState = mutableStateOf<Int?>(null)
            val nonceState = mutableStateOf(0)

            composeTestRule.setContent {
                androidx.compose.runtime.key(nonceState.value) {
                    com.example.ui.screens.ReaderScreen(
                        cardNumber = 5,
                        themeColor = Color(0xFF006494),
                        openAtLastPage = openLastState.value,
                        openAtPage = openPageState.value,
                        onBack = {}
                    )
                }
            }

            composeTestRule.waitForIdle()
            val notesSnap = com.example.ui.components.loadReaderProgressSnapshot(context, "5")
            val totalPages = notesSnap.totalPages
            assertTrue(totalPages >= 2)
            assertEquals(totalPages - 1, notesSnap.currentPage)

            composeTestRule.onNodeWithTag("reader_notes_section").assertIsDisplayed()
            composeTestRule.onNodeWithTag("reader_hizb_complete_button").assertIsNotDisplayed()

            assertEquals(com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX, ActiveReaderToolsController.fontSizePx)
            composeTestRule.runOnUiThread {
                ActiveReaderToolsController.changeFontSize(8)
                ActiveReaderToolsController.changeLineSpacing(6)
                ActiveReaderToolsController.changeLetterSpacing(1.5f)
                ActiveReaderToolsController.changeVerticalOffset(9)
            }
            composeTestRule.waitForIdle()

            assertEquals(52, ActiveReaderToolsController.fontSizePx)
            assertEquals(6, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(1.5f, ActiveReaderToolsController.letterSpacingOffset)
            assertEquals(9, ActiveReaderToolsController.verticalOffsetDp)

            assertEquals(52, com.example.ui.components.loadNotePageFontSizePx(context))
            assertEquals(6, com.example.ui.components.loadNotePageLineSpacingOffset(context, "5"))
            assertEquals(1.5f, com.example.ui.components.loadNotePageLetterSpacingOffset(context, "5"))
            assertEquals(9, com.example.ui.components.loadNotePageNormalVerticalOffsetDp(context, "5"))

            composeTestRule.onNodeWithTag("note_edit_toggle_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNode(hasSetTextAction()).performTextInput("Kişisel not denemesi")
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("note_edit_toggle_button").performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("note_saved_text").assertIsDisplayed()
            composeTestRule.onNodeWithText("Kişisel not denemesi").assertIsDisplayed()

            assertEquals(
                com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX,
                com.example.ui.components.loadReaderFontSizePx(context, ReaderContentMode.ARAPCA)
            )
            assertEquals(0, com.example.ui.components.loadReaderLineSpacingOffset(context, "5", ReaderContentMode.ARAPCA))
            assertEquals(0f, com.example.ui.components.loadReaderLetterSpacingOffset(context, "5", ReaderContentMode.ARAPCA))
            assertEquals(0, com.example.ui.components.loadReaderNormalVerticalOffsetDp(context, "5", ReaderContentMode.ARAPCA))

            val lastContentPageIdx = totalPages - 2
            composeTestRule.runOnUiThread {
                openLastState.value = false
                openPageState.value = lastContentPageIdx
                nonceState.value++
            }
            composeTestRule.waitForIdle()

            // In empty template mode (CORE_CARD_COUNT == 0), Hatim completion button stays hidden
            composeTestRule.onNodeWithTag("reader_hizb_complete_button").assertIsNotDisplayed()
            assertEquals(com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX, ActiveReaderToolsController.fontSizePx)
            assertEquals(0, ActiveReaderToolsController.lineSpacingOffset)
            assertEquals(0f, ActiveReaderToolsController.letterSpacingOffset)
            assertEquals(0, ActiveReaderToolsController.verticalOffsetDp)
        } finally {
            clearSampleCoreCards()
            context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        }
    }

    @Test
    fun zikirmatikReaderCounter_and_keepScreenOn_controlsWorkEndToEnd() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("zikir_reader_counter_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.ElementVisibilityManager.load(context)
        com.example.ui.components.ZikirCounterPreferences.resetSettingsToDefault(context)

        var keepScreenToggled = 0
        var counterToggled = 0
        ActiveReaderToolsController.attach(
            zikirKey = "test_counter_reader",
            fontSizePx = 44,
            letterSpacingOffset = 0f,
            lineSpacingOffset = 0,
            verticalOffsetDp = 0,
            onOpenCategory = {},
            onChangeFontSize = {},
            onResetFontSize = {},
            onChangeLetterSpacing = {},
            onResetLetterSpacing = {},
            onChangeLineSpacing = {},
            onResetLineSpacing = {},
            onChangeVerticalOffset = {},
            onResetVerticalOffset = {},
            keepScreenOn = true,
            showMiniCounter = true,
            onToggleKeepScreenOn = { keepScreenToggled++ },
            onToggleMiniCounter = { counterToggled++ }
        )

        try {
            ActiveReaderToolsController.selectTool(ReaderToolKind.KEEP_SCREEN_ON)
            ActiveReaderToolsController.selectTool(ReaderToolKind.MINI_COUNTER)
            assertEquals(1, keepScreenToggled)
            assertEquals(1, counterToggled)
            assertEquals(null, ActiveReaderToolsController.activeAdjustmentTool)

            var dismissed = false
            composeTestRule.setContent {
                com.example.ui.components.ZikirmatikReaderCounter(
                    title = "Tekrar Sayacı",
                    counterKey = "test_counter_reader",
                    onDismiss = { dismissed = true }
                )
            }

            composeTestRule.onNodeWithTag("zikirmatik_reader_counter").assertIsDisplayed()

            repeat(3) {
                composeTestRule.onNodeWithTag("reader_counter_increment_btn").performClick()
            }
            composeTestRule.waitForIdle()
            assertEquals(3, com.example.ui.components.ZikirCounterPreferences.loadCount(context, "test_counter_reader"))

            composeTestRule.onNodeWithTag("reader_counter_mode_${com.example.ui.components.ZikirCounterPreferences.FEEDBACK_SOUND}")
                .performClick()
            composeTestRule.waitForIdle()
            assertEquals(
                com.example.ui.components.ZikirCounterPreferences.FEEDBACK_SOUND,
                com.example.ui.components.ZikirCounterPreferences.config.feedbackMode
            )

            composeTestRule.onNodeWithTag("reader_counter_reset_btn").performClick()
            composeTestRule.waitForIdle()
            assertEquals(0, com.example.ui.components.ZikirCounterPreferences.loadCount(context, "test_counter_reader"))

            // Sola/sağa kaydırma ile hazır tema renkleri arasında geçiş
            assertEquals("dark", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)
            composeTestRule.onNodeWithTag("reader_counter_digit_area").performTouchInput { swipeLeft() }
            composeTestRule.waitForIdle()
            assertEquals("theme", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)

            composeTestRule.onNodeWithTag("reader_counter_digit_area").performTouchInput { swipeRight() }
            composeTestRule.waitForIdle()
            assertEquals("dark", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)

            // Yukarı/aşağı kaydırma ile sayaç modları arasında geçiş
            assertEquals(
                com.example.ui.components.ZikirCounterStyle.LED_7_SEGMENT.id,
                com.example.ui.components.ZikirCounterPreferences.config.counterStyleId
            )
            composeTestRule.onNodeWithTag("reader_counter_digit_area").performTouchInput {
                swipeUp(startY = (bottom - 2f).coerceAtLeast(top), endY = top - 60f)
            }
            composeTestRule.waitForIdle()
            assertEquals(
                com.example.ui.components.ZikirCounterStyle.STANDART.id,
                com.example.ui.components.ZikirCounterPreferences.config.counterStyleId
            )

            composeTestRule.onNodeWithTag("reader_counter_digit_area").performTouchInput {
                swipeDown(startY = (top + 2f).coerceAtMost(bottom), endY = bottom + 60f)
            }
            composeTestRule.waitForIdle()
            assertEquals(
                com.example.ui.components.ZikirCounterStyle.LED_7_SEGMENT.id,
                com.example.ui.components.ZikirCounterPreferences.config.counterStyleId
            )

            composeTestRule.onNodeWithTag("reader_counter_close_btn").performClick()
            composeTestRule.waitForIdle()
            assertTrue(dismissed)
        } finally {
            ActiveReaderToolsController.detach("test_counter_reader")
        }
    }

    @Test
    fun hatimTrackerScreen_dailyReminderCard_savesAndTogglesDailyReminder() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        org.robolectric.Shadows.shadowOf(context as android.app.Application)
            .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)

        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = {},
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_daily_reminder_toggle_btn"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_daily_reminder_card").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_daily_reminder_toggle_btn").performClick()
        composeTestRule.waitForIdle()

        val saved = com.example.notification.ZikirReminderManager.getNotifications(context)
            .find { it.id == "DAILY_HATIM_REMINDER" }
        assertTrue(
            "Expected DAILY_HATIM_REMINDER to be saved & enabled, but was: $saved (perm=${
                androidx.core.content.ContextCompat.checkSelfPermission(
                    context,
                    android.Manifest.permission.POST_NOTIFICATIONS
                )
            })",
            saved != null && saved.isEnabled
        )

        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun hatimTrackerScreen_digitalTimePicker_adjustsAndSavesTime() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        org.robolectric.Shadows.shadowOf(context as android.app.Application)
            .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)

        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = {},
                onDismiss = {}
            )
        }

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_daily_reminder_toggle_btn"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_daily_reminder_toggle_btn").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hatim_daily_reminder_time_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_digital_time_picker_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_time_picker_preview", useUnmergedTree = true).assertTextEquals("09:00")

        composeTestRule.onNodeWithTag("hatim_time_preset_21_00").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_time_picker_preview", useUnmergedTree = true).assertTextEquals("21:00")

        composeTestRule.onNodeWithTag("hatim_time_hour_up").performClick()
        composeTestRule.onNodeWithTag("hatim_time_minute_up").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_time_picker_preview", useUnmergedTree = true).assertTextEquals("22:01")

        composeTestRule.onNodeWithTag("hatim_time_picker_confirm").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_digital_time_picker_dialog").assertDoesNotExist()

        val saved = com.example.notification.ZikirReminderManager.getNotifications(context)
            .find { it.id == "DAILY_HATIM_REMINDER" }
        assertTrue(saved != null && saved.isEnabled && saved.hour == 22 && saved.minute == 1)

        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun hatimTrackerScreen_resetRequiresConfirmation_andClearsSectionReadingProgress() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
        com.example.ui.screens.DailyVirdHatimManager.resetCurrentWeek(context)

        com.example.ui.components.saveReaderContentMode(context, "5", ReaderContentMode.ARAPCA)
        com.example.ui.components.saveReaderLastPage(
            context = context,
            zikirKey = "5",
            mode = ReaderContentMode.ARAPCA,
            pageIndex = 3,
            totalPages = 10
        )

        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = {},
                onDismiss = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_reset_week_button"))
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hatim_reset_week_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        assertTrue(com.example.ui.components.loadReaderProgressSnapshot(context, "5").hasVisited)

        composeTestRule.onNodeWithTag("dialog_dismiss_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertDoesNotExist()
        assertTrue(com.example.ui.components.loadReaderProgressSnapshot(context, "5").hasVisited)

        composeTestRule.onNodeWithTag("hatim_reset_week_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        val afterResetSnapshot = com.example.ui.components.loadReaderProgressSnapshot(context, "5")
        assertFalse(afterResetSnapshot.hasVisited)
        assertEquals(0, com.example.ui.screens.DailyVirdHatimManager.completedHizbCards.size)
        assertEquals(0L, com.example.ui.screens.DailyVirdHatimManager.readingDurationSeconds)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
    }

    @Test
    fun hatimTrackerScreen_circleToggle_nextButton_soundMode_andCompleteConfirmation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        org.robolectric.Shadows.shadowOf(context as android.app.Application)
            .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
        com.example.ui.screens.DailyVirdHatimManager.resetCurrentWeek(context)

        var openedCard = -1
        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = { openedCard = it },
                onDismiss = {}
            )
        }

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("hatim_total_count_badge", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_reset_count_button").assertDoesNotExist()

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_continue_next_button"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_continue_next_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(1, openedCard)

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_section_toggle_5"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_section_toggle_5").performClick()
        composeTestRule.waitForIdle()
        assertTrue(com.example.ui.screens.DailyVirdHatimManager.isHizbCompleted(5))

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_daily_reminder_toggle_btn"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_daily_reminder_toggle_btn").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_reminder_sound_vibrate").performClick()
        composeTestRule.waitForIdle()

        val combinedReminder = com.example.notification.ZikirReminderManager.getNotifications(context)
            .find { it.id == "DAILY_HATIM_REMINDER" }
        assertEquals("sound_vibrate", combinedReminder?.soundMode)

        composeTestRule.onNodeWithTag("hatim_reminder_sound_sound").performClick()
        composeTestRule.waitForIdle()

        val savedReminder = com.example.notification.ZikirReminderManager.getNotifications(context)
            .find { it.id == "DAILY_HATIM_REMINDER" }
        assertEquals("vibrate", savedReminder?.soundMode)

        (1..13).forEach { com.example.ui.screens.DailyVirdHatimManager.markHizbCompleted(context, it) }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_complete_and_open_duasi"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_complete_and_open_duasi").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(1, com.example.ui.screens.DailyVirdHatimManager.totalHatimCount)
        assertEquals(0, com.example.ui.screens.DailyVirdHatimManager.completedHizbCards.size)
        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_last_completed_date"))
        composeTestRule.onNodeWithTag("hatim_last_completed_date").assertIsDisplayed()

        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToIndex(0)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_reset_count_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(0, com.example.ui.screens.DailyVirdHatimManager.totalHatimCount)
        assertEquals(null, com.example.ui.screens.DailyVirdHatimManager.lastHatimDateStr)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
    }

    @Test
    fun homeScreen_showsEmptyState_andHidesHatimStatusBadgesInTemplateMode() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)

        val emptyCards = emptyList<Int>()
        composeTestRule.setContent {
            val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { 0 })
            com.example.ui.screens.HomeScreen(
                pagerState = pagerState,
                filteredHomeCards = emptyCards,
                cardViewMode = "full",
                onCardClick = {},
                onResumeBadgeClick = { _, _ -> }
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithText("Bugünün Hizbi", useUnmergedTree = true).assertDoesNotExist()
    }

    @Test
    fun unifiedSearchResultsScreen_emptyStateAndSourceBadgesWork() {
        val sampleCategory = com.example.ui.screens.CategoryItem(
            id = "cat_search_1",
            name = "Özel Kategori",
            type = "records",
            zikirs = mutableListOf()
        )
        val sampleZikir = com.example.ui.screens.CustomZikir(
            id = "zikir_search_1",
            title = "Örnek Kayıt",
            arabicReading1 = "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ",
            turkishTranslation = "Örnek açıklama"
        )
        val resultsState = mutableStateOf<List<com.example.ui.screens.UnifiedSearchResult>>(emptyList())
        val queryState = mutableStateOf("xyz_nonexistent")
        var cleared = false

        composeTestRule.setContent {
            com.example.ui.screens.UnifiedSearchResultsScreen(
                searchResults = resultsState.value,
                searchQuery = queryState.value,
                cardViewMode = "16_9",
                fullCardStyle = "style_1",
                cardColorId = "blue",
                isMixedColors = false,
                themeColor = Color(0xFF006494),
                onCoreEsmaClick = {},
                onCustomZikirClick = { _, _, _ -> },
                onSuggestionClick = {},
                onClearSearch = { cleared = true }
            )
        }

        composeTestRule.onNodeWithTag("unified_search_empty_state").assertIsDisplayed()
        composeTestRule.onNodeWithTag("unified_search_clear_btn").performClick()
        assertTrue(cleared)

        composeTestRule.runOnUiThread {
            resultsState.value = listOf(
                com.example.ui.screens.UnifiedSearchResult.CustomZikirResult(
                    categoryType = "records",
                    category = sampleCategory,
                    zikir = sampleZikir
                )
            )
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("unified_search_count_pill", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("1 sonuç bulundu", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("unified_search_source_${sampleZikir.id}", useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun paginatedBookReader_hidesProgressBarAndNextSectionButton() {
        val passages = List(12) { idx ->
            com.example.ui.components.ReaderPassageBlock(
                id = "next_test_$idx",
                verseId = "esma_5_turkish_$idx",
                baseVerseId = "esma_5_turkish_$idx",
                kind = com.example.ui.components.PassageKind.VIRTUE_TRANSLATION,
                displayHtml = "Bu uzun okuma pasajı sayfalama görünümünü doğrulamak için eklendi ($idx). " +
                    "Her satır okuma ekranındaki akışı gerçekçi biçimde doldurur.",
                sourceOrderIndex = idx,
                isArabic = false
            )
        }

        composeTestRule.setContent {
            com.example.ui.components.PaginatedBookReader(
                zikirKey = "next_sec_test",
                hasBeenEdited = true,
                allPassages = passages,
                contentMode = ReaderContentMode.ANLAM,
                styleConfig = com.example.ui.components.ReaderStyleConfig(
                    arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    fontSizePx = 42,
                    effectiveArabicLineSpacingOffset = 0,
                    effectiveArabicLetterSpacingOffset = 0f,
                    arabicTextColor = Color.Black,
                    transliterationTextColor = Color.DarkGray,
                    translationTextColor = Color.Black,
                    paragraphTextColor = Color.Black,
                    arabic1Align = "CENTER",
                    arabic2Align = "CENTER",
                    turkishAlign = "LEFT",
                    virtuesTrAlign = "LEFT",
                    virtuesArAlign = "RIGHT",
                    separatorStyle = "none",
                    separatorSize = "medium",
                    separatorColorId = "theme"
                ),
                selectionState = com.example.ui.components.TextSelectionState(),
                onSelectionChange = {},
                onClearSelection = {},
                isEditMode = false,
                isFullScreenMode = false,
                onToggleFullScreen = {},
                isActivityScrolling = false,
                topPadding = 0.dp,
                textVerticalOffsetDp = 0,
                themeColor = Color(0xFF006494),
                visualNoteImageUris = emptyList(),
                onImageClick = {},
                userNoteText = "",
                isNoteEditMode = false,
                onUserNoteChange = {},
                onNoteEditToggleSave = {},
                onScrollSignalsChanged = { _, _ -> },
                openAtFirstPage = true,
                onNextSection = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reader_progress_bar").assertDoesNotExist()
        composeTestRule.onNodeWithTag("reader_next_section_button").assertDoesNotExist()
        composeTestRule.onNodeWithTag("reader_page_indicator").assertIsDisplayed()
    }

    @Test
    fun zikirCounterSettings_modesAndThemes_persistAndSyncWithCounter() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("zikir_reader_counter_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.components.ZikirCounterPreferences.resetSettingsToDefault(context)

        composeTestRule.setContent {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                com.example.ui.screens.ZikirCounterSettingsContent(
                    primaryColor = Color(0xFF006494)
                )
            }
        }

        com.example.ui.components.ZikirCounterStyle.entries.forEach { style ->
            composeTestRule.onNodeWithTag("counter_style_${style.id}")
                .performScrollTo()
                .assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("counter_style_${com.example.ui.components.ZikirCounterStyle.KALIN_DIJITAL.id}")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.ZikirCounterStyle.KALIN_DIJITAL.id,
            com.example.ui.components.ZikirCounterPreferences.config.counterStyleId
        )

        composeTestRule.onNodeWithTag("counter_settings_preview_container")
            .performScrollTo()
            .assertIsDisplayed()

        com.example.ui.components.ZikirCounterSizePreset.entries.forEach { preset ->
            composeTestRule.onNodeWithTag("counter_size_${preset.id}")
                .performScrollTo()
                .assertIsDisplayed()
        }

        composeTestRule.onNodeWithTag("counter_size_${com.example.ui.components.ZikirCounterSizePreset.KUCUK.id}")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.ZikirCounterSizePreset.KUCUK.id,
            com.example.ui.components.ZikirCounterPreferences.config.sizePresetId
        )
        assertEquals(86f, com.example.ui.components.ZikirCounterPreferences.config.heightDp)

        composeTestRule.onNodeWithTag("counter_size_${com.example.ui.components.ZikirCounterSizePreset.ORTA.id}")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.ZikirCounterSizePreset.ORTA.id,
            com.example.ui.components.ZikirCounterPreferences.config.sizePresetId
        )
        assertEquals(98f, com.example.ui.components.ZikirCounterPreferences.config.heightDp)

        composeTestRule.onNodeWithTag("counter_theme_glass")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("glass", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)
        assertEquals("#0F172A", com.example.ui.components.ZikirCounterPreferences.config.bgColorHex)
        assertEquals(0.30f, com.example.ui.components.ZikirCounterPreferences.config.bgAlpha)
        assertEquals(0.52f, com.example.ui.components.ZikirCounterPreferences.config.borderAlpha)

        composeTestRule.onNodeWithTag("counter_theme_frosted_dark")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("frosted_dark", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)
        assertEquals("#0F172A", com.example.ui.components.ZikirCounterPreferences.config.bgColorHex)
        assertEquals(0.82f, com.example.ui.components.ZikirCounterPreferences.config.bgAlpha)
        assertEquals(0f, com.example.ui.components.ZikirCounterPreferences.config.borderWidthDp)

        composeTestRule.onNodeWithTag("counter_theme_emerald")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals("emerald", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)
        assertEquals("#064E3B", com.example.ui.components.ZikirCounterPreferences.config.bgColorHex)

        com.example.ui.components.ZikirCounterPreferences.setPosition(context, 0.25f, 0.40f)
        composeTestRule.onNodeWithTag("counter_lock_position_switch")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()

        val reloaded = com.example.ui.components.ZikirCounterPreferences.load(context)
        assertEquals(com.example.ui.components.ZikirCounterStyle.KALIN_DIJITAL.id, reloaded.counterStyleId)
        assertEquals(com.example.ui.components.ZikirCounterSizePreset.ORTA.id, reloaded.sizePresetId)
        assertEquals("emerald", reloaded.themePresetId)
        assertTrue(reloaded.isPositionLocked)
        assertEquals(0.5f, reloaded.posXFraction)
        assertEquals(-1f, reloaded.posYFraction)

        composeTestRule.onNodeWithTag("counter_settings_reset_btn")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        assertEquals(
            com.example.ui.components.ZikirCounterStyle.LED_7_SEGMENT.id,
            com.example.ui.components.ZikirCounterPreferences.config.counterStyleId
        )
        assertEquals(
            com.example.ui.components.ZikirCounterSizePreset.BUYUK.id,
            com.example.ui.components.ZikirCounterPreferences.config.sizePresetId
        )
        assertEquals(110f, com.example.ui.components.ZikirCounterPreferences.config.heightDp)
        assertEquals("dark", com.example.ui.components.ZikirCounterPreferences.config.themePresetId)
        assertEquals(-1f, com.example.ui.components.ZikirCounterPreferences.config.posYFraction)
    }

    @Test
    fun zikirReminderManager_schedulesDozeSafeAlarm_andReschedulesNextCycleOnReceive() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        assertFalse(com.example.notification.ZikirReminderManager.isGlobalNotificationsEnabled(context))
        com.example.notification.ZikirReminderManager.setGlobalNotificationsEnabled(context, true)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val shadowNotificationManager = org.robolectric.Shadows.shadowOf(notificationManager)
        notificationManager.cancelAll()

        val dailyHatim = com.example.notification.ZikirNotification(
            id = "DAILY_HATIM_REMINDER",
            title = "Günlük Hizib Vakti",
            hour = 9,
            minute = 0,
            isEnabled = true,
            soundMode = "sound"
        )
        com.example.notification.ZikirReminderManager.saveNotification(context, dailyHatim)

        val scheduled = shadowAlarmManager.peekNextScheduledAlarm()
        org.junit.Assert.assertNotNull("Alarm should be scheduled", scheduled)
        assertTrue("Scheduled alarm must be Doze-safe (allowWhileIdle)", scheduled!!.allowWhileIdle)
        assertEquals("Should use one-shot Doze-safe alarm instead of repeating", 0L, scheduled.interval)

        val opIntent = org.robolectric.Shadows.shadowOf(scheduled.operation).savedIntent
        assertEquals("DAILY_HATIM_REMINDER", opIntent.getStringExtra("notification_id"))

        // Verify forceNextCycle pushes daily trigger forward even if triggered slightly early
        val cal = java.util.Calendar.getInstance().apply {
            set(java.util.Calendar.HOUR_OF_DAY, 9)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val earlyTriggerNow = cal.timeInMillis - 2_000L // 08:59:58
        val nextDayTrigger = com.example.notification.ZikirReminderManager.computeNextDailyTriggerMillis(
            hour = 9,
            minute = 0,
            days = dailyHatim.days,
            nowMillis = earlyTriggerNow,
            forceNextCycle = true
        )
        assertTrue(
            "Next cycle trigger must be at least ~24h ahead when fired slightly early",
            nextDayTrigger - earlyTriggerNow > 23 * 60 * 60 * 1000L
        )

        // Simulate OS delivering the broadcast
        shadowAlarmManager.getScheduledAlarms().clear()
        com.example.notification.ZikirNotificationReceiver().onReceive(context, opIntent)

        val posted = shadowNotificationManager.allNotifications
        assertTrue("Notification should be posted on receive", posted.isNotEmpty())
        val nextAlarm = shadowAlarmManager.peekNextScheduledAlarm()
        org.junit.Assert.assertNotNull("Receiver must reschedule next occurrence after firing", nextAlarm)
        assertTrue("Rescheduled alarm must also be Doze-safe", nextAlarm!!.allowWhileIdle)
    }

    @Test
    fun templateBaseline_hasZeroCoreCards_noSeededExtraVirds_andDefaultQuickSlots() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)

        assertEquals(0, ZikirDataStore.CORE_CARD_COUNT)
        assertEquals(0, ZikirDataStore.getMaxCardNumber())

        val recordsList = mutableListOf<com.example.ui.screens.CategoryItem>()
        val seeded = com.example.ui.screens.CategoryDataStore.seedExtraVirdsIfNeeded(context, recordsList)
        assertFalse(seeded)
        assertTrue(recordsList.isEmpty())

        val qaPrefsName = testPrefsName("template_qa_defaults")
        context.getSharedPreferences(qaPrefsName, Context.MODE_PRIVATE).edit().clear().commit()
        val qaManager = QuickAccessPreferencesManager(prefsName = qaPrefsName)
        qaManager.load(
            context = context,
            allSideMenuIds = DelailulQuickAccessCatalog.buildSideMenuItems().map { it.id },
            allQuickActionIds = DelailulQuickAccessCatalog.buildQuickActions().map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
        )
        assertEquals(DelailulQuickAccessCatalog.defaultQuickSlotIds, qaManager.quickActionSlotIds)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(qaPrefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun bottomNav_hidesHatimInTemplateMode_andMigratesLegacyQaSlotToRecords() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.ElementVisibilityManager.load(context)
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)

        assertFalse(com.example.ui.screens.ElementVisibilityManager.showNavHatim)

        val selectedDest = mutableStateOf(com.example.ui.navigation.AppDestination.HOME)

        composeTestRule.setContent {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(modifier = Modifier.weight(1f))
                com.example.ui.components.AppBottomNavigationBar(
                    currentDestination = selectedDest.value,
                    onDestinationSelected = { selectedDest.value = it }
                )
            }
        }

        composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_records").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_hatim").assertDoesNotExist()
        composeTestRule.onNodeWithTag("nav_search").assertIsDisplayed()
        composeTestRule.onNodeWithTag("nav_settings").assertIsDisplayed()

        // Legacy qa_memorization quick action slot migrates cleanly to qa_records in template mode
        val qaPrefsName = testPrefsName("legacy_memorization_qa")
        context.getSharedPreferences(qaPrefsName, Context.MODE_PRIVATE).edit()
            .clear()
            .putString("qa_slot_ids", "qa_home,qa_memorization")
            .commit()
        val qaManager = QuickAccessPreferencesManager(prefsName = qaPrefsName)
        qaManager.load(
            context = context,
            allSideMenuIds = DelailulQuickAccessCatalog.buildSideMenuItems().map { it.id },
            allQuickActionIds = DelailulQuickAccessCatalog.buildQuickActions().map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds
        )
        assertEquals(listOf("qa_home", "qa_records"), qaManager.quickActionSlotIds)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        context.getSharedPreferences(qaPrefsName, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun unifiedNotificationCenter_syncsMasterSwitch_soundMode_andPageReminders() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        org.robolectric.Shadows.shadowOf(context as android.app.Application)
            .grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        assertFalse(
            "Global notifications should default to disabled on fresh state",
            com.example.notification.ZikirReminderManager.isGlobalNotificationsEnabled(context)
        )
        com.example.notification.ZikirReminderManager.setGlobalNotificationsEnabled(context, true)

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as android.app.AlarmManager
        val shadowAlarmManager = org.robolectric.Shadows.shadowOf(alarmManager)
        shadowAlarmManager.getScheduledAlarms().clear()

        // 1. Legacy GLOBAL_REMINDER should be ignored & stripped; page reminder supports daily schedule
        val legacyGlobal = com.example.notification.ZikirNotification(
            id = com.example.notification.ZikirReminderManager.LEGACY_GLOBAL_REMINDER_ID,
            title = "Legacy",
            hour = 9,
            minute = 0,
            isEnabled = true
        )
        val hatim = com.example.notification.ZikirNotification(
            id = com.example.notification.ZikirReminderManager.DAILY_HATIM_REMINDER_ID,
            title = "Günlük Hatırlatma",
            hour = 8,
            minute = 30,
            isEnabled = true,
            soundMode = "sound",
            scheduleType = com.example.notification.ZikirReminderManager.SCHEDULE_DAILY
        )
        val pageDaily = com.example.notification.ZikirNotification(
            id = "3",
            title = "3. Bölüm",
            hour = 21,
            minute = 15,
            isEnabled = true,
            soundMode = "sound",
            scheduleType = com.example.notification.ZikirReminderManager.SCHEDULE_DAILY
        )
        com.example.notification.ZikirReminderManager.setAllNotifications(context, listOf(legacyGlobal, hatim, pageDaily))
        assertEquals(2, com.example.notification.ZikirReminderManager.getNotifications(context).size)
        assertEquals(1, com.example.notification.ZikirReminderManager.getPageReminders(context).size)
        assertEquals(2, shadowAlarmManager.getScheduledAlarms().size)

        // 2. Global sound mode syncs across Hatim and page reminders
        com.example.notification.ZikirReminderManager.setGlobalSoundMode(context, "vibrate")
        assertEquals("vibrate", com.example.notification.ZikirReminderManager.getGlobalSoundMode(context))
        assertEquals("vibrate", com.example.notification.ZikirReminderManager.getDailyHatimReminder(context).soundMode)
        assertEquals("vibrate", com.example.notification.ZikirReminderManager.getPageReminders(context).first().soundMode)

        // 3. Turning global master switch OFF cancels scheduled alarms & blocks Receiver, while preserving saved items
        com.example.notification.ZikirReminderManager.setGlobalNotificationsEnabled(context, false)
        assertFalse(com.example.notification.ZikirReminderManager.isGlobalNotificationsEnabled(context))
        assertEquals(0, shadowAlarmManager.getScheduledAlarms().size)
        assertEquals(2, com.example.notification.ZikirReminderManager.getNotifications(context).size)

        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as android.app.NotificationManager
        val shadowNotificationManager = org.robolectric.Shadows.shadowOf(notificationManager)
        notificationManager.cancelAll()
        val blockedIntent = android.content.Intent(context, com.example.notification.ZikirNotificationReceiver::class.java).apply {
            putExtra("notification_id", com.example.notification.ZikirReminderManager.DAILY_HATIM_REMINDER_ID)
            putExtra("title", "Günlük Hatırlatma")
        }
        com.example.notification.ZikirNotificationReceiver().onReceive(context, blockedIntent)
        assertTrue("Receiver must not post when master switch is OFF", shadowNotificationManager.allNotifications.isEmpty())

        // Turning master switch back ON restores alarms
        com.example.notification.ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
        assertEquals(2, shadowAlarmManager.getScheduledAlarms().size)

        // 4. Verify unified GlobalNotificationCard UI shows page reminder (hatim summary hidden when CORE_CARD_COUNT == 0)
        composeTestRule.setContent {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                com.example.ui.components.GlobalNotificationCard(primaryColor = Color(0xFF006494))
            }
        }
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notifications_master_switch").assertIsDisplayed()
        // Multi-toggle from "vibrate": tap Ses -> "sound_vibrate", tap Titreşim -> "sound", tap Sessiz -> "silent"
        composeTestRule.onNodeWithTag("notifications_sound_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals("sound_vibrate", com.example.notification.ZikirReminderManager.getGlobalSoundMode(context))
        composeTestRule.onNodeWithTag("notifications_vibrate_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals("sound", com.example.notification.ZikirReminderManager.getGlobalSoundMode(context))
        composeTestRule.onNodeWithTag("notifications_silent_btn").performClick()
        composeTestRule.waitForIdle()
        assertEquals("silent", com.example.notification.ZikirReminderManager.getGlobalSoundMode(context))

        composeTestRule.onNodeWithTag("notifications_hatim_summary_card").assertDoesNotExist()
        composeTestRule.onNodeWithTag("page_reminder_row_3")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("page_reminder_delete_3")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_dismiss_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertDoesNotExist()
        assertEquals(1, com.example.notification.ZikirReminderManager.getPageReminders(context).size)

        composeTestRule.onNodeWithTag("page_reminder_delete_3")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("notifications_page_reminders_empty")
            .performScrollTo()
            .assertIsDisplayed()
        assertTrue(com.example.notification.ZikirReminderManager.getPageReminders(context).isEmpty())

        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun aboutSettings_replacesAppTitle_rendersGroupsLanguageFeedback_andLegalDistinction() {
        assertFalse(defaultSettingCategories.any { it.id == "app_title" })
        val aboutCategory = defaultSettingCategories.firstOrNull { it.id == "about" }
        assertTrue(aboutCategory != null)
        assertEquals("Hakkında", aboutCategory?.title)

        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        composeTestRule.setContent {
            com.example.ui.screens.SettingDetailScreen(
                category = aboutCategory!!,
                onBack = {}
            )
        }
        composeTestRule.waitForIdle()

        // Main Hakkında page displays highlight summary, Genel & Diğer groups
        composeTestRule.onNodeWithTag("about_main_page").assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_hero_share_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Genel").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_work_info").assertDoesNotExist()
        composeTestRule.onNodeWithTag("about_row_language").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_faq").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_feedback").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_share").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Diğer").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_legal").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("about_row_version").performScrollTo().assertIsDisplayed()

        // Dil sub-page opens with Türkçe selected and persists selection
        composeTestRule.onNodeWithTag("about_row_language").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_language_page").assertIsDisplayed()
        composeTestRule.onNodeWithTag("language_option_tr").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertEquals("tr", com.example.ui.screens.AppLanguageStore.getSelectedLanguageCode(context))

        // Navigate back via SubPageTopBar back arrow to main Hakkında page
        composeTestRule.onNodeWithTag("subpage_top_bar_back_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_main_page").assertIsDisplayed()

        // Geribildirim sub-page is ready for developer info & email when configured
        composeTestRule.onNodeWithTag("about_row_feedback").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_feedback_page").assertIsDisplayed()
        composeTestRule.onNodeWithText("Geliştirici Bilgileri").assertIsDisplayed()
        composeTestRule.onNodeWithTag("subpage_top_bar_back_button").performClick()
        composeTestRule.waitForIdle()

        // Yasal sub-page shows legal menu and copyright distinction page
        composeTestRule.onNodeWithTag("about_row_legal").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_legal_menu_page").assertIsDisplayed()
        composeTestRule.onNodeWithTag("legal_row_privacy").assertIsDisplayed()
        composeTestRule.onNodeWithTag("legal_row_copyright").assertIsDisplayed()
        composeTestRule.onNodeWithTag("legal_row_thanks").assertIsDisplayed()
        composeTestRule.onNodeWithTag("legal_row_licenses").assertIsDisplayed()

        composeTestRule.onNodeWithTag("legal_row_copyright").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_document_page").assertIsDisplayed()
        composeTestRule.onNodeWithText("1. Özgün Tasarım ve Yazılım Modülleri", substring = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("2. Geliştirici ve İletişim", substring = true)
            .performScrollTo()
            .assertIsDisplayed()

        // Back button inside legal document returns to Yasal menu (not exiting Settings)
        composeTestRule.onNodeWithTag("subpage_top_bar_back_button").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("about_legal_menu_page").assertIsDisplayed()

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun searchEngine_query5_ranks05CardsFirstThenReadingImportanceOrder() {
        val originalRecords = com.example.ui.screens.CategoryDataStore.recordsCategories.toList()
        val originalMemorization = com.example.ui.screens.CategoryDataStore.memorizationCategories.toList()
        seedSampleCoreCards()

        try {
            com.example.ui.screens.CategoryDataStore.recordsCategories.clear()
            com.example.ui.screens.CategoryDataStore.memorizationCategories.clear()

            val custom05 = com.example.ui.screens.CustomZikir(
                id = "test_search_custom_05",
                title = "Özel Vird",
                customNumber = "05",
                arabicReading1 = "اَللّٰهُمَّ صَلِّ عَلٰى مُحَمَّدٍ"
            )
            val customTitleMatch = com.example.ui.screens.CustomZikir(
                id = "test_search_title_5",
                title = "5. Salavât-ı Şerîfe"
            )
            val customArabicMatch = com.example.ui.screens.CustomZikir(
                id = "test_search_arabic_5",
                title = "Arapça Sıralı Salavat",
                arabicReading1 = "اَللّٰهُمَّ صَلِّ ﴿٥﴾"
            )
            val customOkunusuMatch = com.example.ui.screens.CustomZikir(
                id = "test_search_okunusu_5",
                title = "Okunuş Sıralı Salavat",
                arabicReading2 = "5. Allâhümme salli alâ Seyyidinâ Muhammed"
            )
            val customAnlamMatch = com.example.ui.screens.CustomZikir(
                id = "test_search_anlam_5",
                title = "Anlam Sıralı Salavat",
                turkishTranslation = "Bu duânın 5. bölüm açıklamasıdır"
            )
            val customNoteMatch = com.example.ui.screens.CustomZikir(
                id = "test_search_note_5",
                title = "Not Sıralı Salavat",
                userNote = "5 defa okunacak özel not"
            )
            val customFalse15 = com.example.ui.screens.CustomZikir(
                id = "test_search_false_15",
                title = "On Beşinci Salavat",
                turkishTranslation = "15 defa okunur"
            )

            com.example.ui.screens.CategoryDataStore.recordsCategories.add(
                com.example.ui.screens.CategoryItem(
                    id = "cat_search_prio",
                    name = "Öncelik Testi",
                    type = "records",
                    zikirs = mutableListOf(
                        customNoteMatch,
                        customAnlamMatch,
                        customOkunusuMatch,
                        customArabicMatch,
                        customTitleMatch,
                        customFalse15,
                        custom05
                    )
                )
            )

            val results = com.example.util.SearchEngine.searchAll("5")
            assertTrue(results.size >= 7)

            // İlk sırada 05 numaralı kartlar (önce çekirdek 05, ardından özel 05 kartı)
            val first = results[0] as com.example.ui.screens.UnifiedSearchResult.CoreEsma
            assertEquals(5, first.cardNumber)

            val second = results[1] as com.example.ui.screens.UnifiedSearchResult.CustomZikirResult
            assertEquals("test_search_custom_05", second.zikir.id)

            val matchedCustomIds = results
                .filterIsInstance<com.example.ui.screens.UnifiedSearchResult.CustomZikirResult>()
                .map { it.zikir.id }
            assertFalse(
                "Tek haneli '5' aramasında '15' içeren kart yanlış eşleşmemeli",
                matchedCustomIds.contains("test_search_false_15")
            )

            val idxTitle = matchedCustomIds.indexOf("test_search_title_5")
            val idxArabic = matchedCustomIds.indexOf("test_search_arabic_5")
            val idxOkunusu = matchedCustomIds.indexOf("test_search_okunusu_5")
            val idxAnlam = matchedCustomIds.indexOf("test_search_anlam_5")
            val idxNote = matchedCustomIds.indexOf("test_search_note_5")

            assertTrue(idxTitle >= 0 && idxArabic > idxTitle)
            assertTrue(idxOkunusu > idxArabic)
            assertTrue(idxAnlam > idxOkunusu)
            assertTrue(idxNote > idxAnlam)
        } finally {
            clearSampleCoreCards()
            com.example.ui.screens.CategoryDataStore.recordsCategories.clear()
            com.example.ui.screens.CategoryDataStore.recordsCategories.addAll(originalRecords)
            com.example.ui.screens.CategoryDataStore.memorizationCategories.clear()
            com.example.ui.screens.CategoryDataStore.memorizationCategories.addAll(originalMemorization)
        }
    }

    @Test
    fun unifiedSearchResultsScreen_matchesHomeCardTopLayoutAcrossStyle1Style2And169() {
        seedSampleCoreCards()
        try {
            val sampleCategory = com.example.ui.screens.CategoryItem(
                id = "cat_search_layout",
                name = "Örnek Kategori",
                type = "records",
                zikirs = mutableListOf()
            )
            val sampleCustom = com.example.ui.screens.CustomZikir(
                id = "custom_05_card",
                title = "Özel Beşinci Kart",
                cardSubtitle = "Özel kart alt başlığı",
                customNumber = "05"
            )
            val results = listOf(
                com.example.ui.screens.UnifiedSearchResult.CoreEsma(5),
                com.example.ui.screens.UnifiedSearchResult.CustomZikirResult("records", sampleCategory, sampleCustom)
            )
            val viewModeState = mutableStateOf("full")
            val fullStyleState = mutableStateOf("style_1")

            composeTestRule.setContent {
                com.example.ui.screens.UnifiedSearchResultsScreen(
                    searchResults = results,
                    searchQuery = "5",
                    cardViewMode = viewModeState.value,
                    fullCardStyle = fullStyleState.value,
                    cardColorId = "blue",
                    isMixedColors = false,
                    themeColor = Color(0xFF006494),
                    onCoreEsmaClick = {},
                    onCustomZikirClick = { _, _, _ -> }
                )
            }

            // Düzen 1: Üstte Besmele, kapak başlığı ve kısa özet; altta 05 ve büyük harf başlık
            composeTestRule.onNodeWithTag("unified_search_core_full_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_arabic_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_cover_title_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_turkish_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_number_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_title_5", useUnmergedTree = true).assertIsDisplayed()

            // Düzen 2: Üstte 05 & başlık, ortada Besmele, altta sol çizgili Türkçe özet
            composeTestRule.runOnUiThread {
                fullStyleState.value = "style_2"
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unified_search_core_full_number_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_title_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_arabic_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_core_full_turkish_5", useUnmergedTree = true).assertIsDisplayed()

            // 16:9 modu: her iki sonuç kartı ve kaynak rozeti görünür
            composeTestRule.runOnUiThread {
                viewModeState.value = "16_9"
            }
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("unified_search_core_16_9_5", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_custom_16_9_${sampleCustom.id}", useUnmergedTree = true).assertIsDisplayed()
            composeTestRule.onNodeWithTag("unified_search_source_${sampleCustom.id}", useUnmergedTree = true).assertIsDisplayed()
        } finally {
            clearSampleCoreCards()
        }
    }

    @Test
    fun inReaderSearch_crossTabAndUserNotes_worksFromArabicMode() {
        com.example.ui.components.globalUserAnnotations.clear()
        try {
            val zikirKey = "99"
            val arabicBlock = com.example.ui.components.ReaderPassageBlock(
                id = "arabic1_0",
                verseId = "esma_${zikirKey}_arabic1_0",
                baseVerseId = "esma_${zikirKey}_arabic1_0",
                kind = com.example.ui.components.PassageKind.ARABIC1,
                displayHtml = "بِسْمِ اللَّهِ الرَّحْمَٰنِ الرَّحِيمِ ﴿٥﴾",
                isArabic = true
            )
            val okunusuBlock = com.example.ui.components.ReaderPassageBlock(
                id = "arabic2_0",
                verseId = "esma_${zikirKey}_arabic2_0",
                baseVerseId = "esma_${zikirKey}_arabic2_0",
                kind = com.example.ui.components.PassageKind.ARABIC2,
                displayHtml = "Bismillâhirrahmânirrahîm. Allâhümme salli alâ Seyyidinâ Muhammed.",
                isArabic = false
            )
            val anlamBlock = com.example.ui.components.ReaderPassageBlock(
                id = "turkish_0",
                verseId = "esma_${zikirKey}_turkish_0",
                baseVerseId = "esma_${zikirKey}_turkish_0",
                kind = com.example.ui.components.PassageKind.TURKISH,
                displayHtml = "Rahmân ve Rahîm olan Allah'ın adıyla. Salât ve selâm olsun.",
                isArabic = false
            )
            val allPassages = listOf(arabicBlock, okunusuBlock, anlamBlock)
            val pagesByMode = mapOf(
                ReaderContentMode.ARAPCA to listOf(
                    com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = listOf(arabicBlock)),
                    com.example.ui.components.BookReaderPage(pageIndex = 1, blocks = emptyList(), includeNotesFooter = true, isNotesOnlyPage = true)
                ),
                ReaderContentMode.OKUNUSU to listOf(
                    com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = listOf(okunusuBlock)),
                    com.example.ui.components.BookReaderPage(pageIndex = 1, blocks = emptyList(), includeNotesFooter = true, isNotesOnlyPage = true)
                ),
                ReaderContentMode.ANLAM to listOf(
                    com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = emptyList()),
                    com.example.ui.components.BookReaderPage(pageIndex = 1, blocks = listOf(anlamBlock)),
                    com.example.ui.components.BookReaderPage(pageIndex = 2, blocks = emptyList(), includeNotesFooter = true, isNotesOnlyPage = true)
                )
            )
            val annotations = listOf(
                com.example.ui.components.UserAnnotation(
                    id = "ann_ar_1",
                    verseId = "esma_${zikirKey}_arabic1_0",
                    start = 0,
                    end = 6,
                    note = "Arapça kısımdaki rahman tefekkür notum"
                ),
                com.example.ui.components.UserAnnotation(
                    id = "ann_tr_1",
                    verseId = "esma_${zikirKey}_turkish_0",
                    start = 0,
                    end = 6,
                    note = "Anlam kısmındaki rahman açıklamam"
                )
            )

            // 1. Arapça modunda Latin harfleri ile arama -> Okunuşu, Anlam, Bölüm Notu ve Kısım Notları gelir
            val latinMatches = com.example.ui.components.buildInReaderSearchMatches(
                query = "rahman",
                zikirKey = zikirKey,
                activeMode = ReaderContentMode.ARAPCA,
                pagesByMode = pagesByMode,
                allPassages = allPassages,
                userNoteText = "Bu bölümde Rahman ismi üzerinde çokça tefekkür edilir.",
                annotations = annotations
            )
            assertTrue(
                "Okunuşu sonucu bulunmalı",
                latinMatches.any { it.targetMode == ReaderContentMode.OKUNUSU && it.category == com.example.ui.components.InReaderSearchCategory.OKUNUSU }
            )
            assertTrue(
                "Anlam sonucu doğru sayfa (index 1) ile bulunmalı",
                latinMatches.any { it.targetMode == ReaderContentMode.ANLAM && it.pageIndex == 1 && it.category == com.example.ui.components.InReaderSearchCategory.ANLAM }
            )
            assertTrue(
                "Bölüm sonu Benim Notum sonucu bulunmalı",
                latinMatches.any { it.badgeText.startsWith("Benim Notum") && it.pageIndex == 1 }
            )
            assertTrue(
                "Arapça kısım içindeki not bulunmalı",
                latinMatches.any { it.targetMode == ReaderContentMode.ARAPCA && it.badgeText.startsWith("Notum · Arapça") }
            )
            assertTrue(
                "Anlam kısım içindeki not bulunmalı",
                latinMatches.any { it.targetMode == ReaderContentMode.ANLAM && it.pageIndex == 1 && it.badgeText.startsWith("Notum · Anlam") }
            )

            // 2. Anlam modundayken Arapça metin / rakam (﴿٥﴾ -> "5") araması da Arapça sonucunu getirir
            val numericMatches = com.example.ui.components.buildInReaderSearchMatches(
                query = "5",
                zikirKey = zikirKey,
                activeMode = ReaderContentMode.ANLAM,
                pagesByMode = pagesByMode,
                allPassages = allPassages,
                userNoteText = "",
                annotations = emptyList()
            )
            assertTrue(
                "Arapça ﴿٥﴾ rakamı '5' ile bulunmalı",
                numericMatches.any { it.targetMode == ReaderContentMode.ARAPCA && it.isArabic }
            )
        } finally {
            com.example.ui.components.globalUserAnnotations.clear()
        }
    }

    @Test
    fun inReaderSearchDialog_searchesAllTabsAndNotesAndJumpsToTargetMode() {
        com.example.ui.components.globalUserAnnotations.clear()
        try {
            val zikirKey = "105"
            val arabicBlock = com.example.ui.components.ReaderPassageBlock(
                id = "arabic1_0",
                verseId = "esma_${zikirKey}_arabic1_0",
                baseVerseId = "esma_${zikirKey}_arabic1_0",
                kind = com.example.ui.components.PassageKind.ARABIC1,
                displayHtml = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
                isArabic = true
            )
            val okunusuBlock = com.example.ui.components.ReaderPassageBlock(
                id = "arabic2_0",
                verseId = "esma_${zikirKey}_arabic2_0",
                baseVerseId = "esma_${zikirKey}_arabic2_0",
                kind = com.example.ui.components.PassageKind.ARABIC2,
                displayHtml = "Allâhümme salli alâ Muhammedin ve âlihî.",
                isArabic = false
            )
            val anlamBlock = com.example.ui.components.ReaderPassageBlock(
                id = "turkish_0",
                verseId = "esma_${zikirKey}_turkish_0",
                baseVerseId = "esma_${zikirKey}_turkish_0",
                kind = com.example.ui.components.PassageKind.TURKISH,
                displayHtml = "Allah'ım Muhammed'e ve âline rahmet eyle.",
                isArabic = false
            )
            com.example.ui.components.globalUserAnnotations.add(
                com.example.ui.components.UserAnnotation(
                    id = "ann_ok_note",
                    verseId = "esma_${zikirKey}_arabic2_0",
                    start = 0,
                    end = 9,
                    note = "Sabah okunacak salli notum"
                )
            )

            var selectedTarget: Pair<ReaderContentMode, Int>? = null
            composeTestRule.setContent {
                com.example.ui.components.InReaderSearchDialog(
                    sectionTitle = "Test Bölümü",
                    pages = listOf(
                        com.example.ui.components.BookReaderPage(pageIndex = 0, blocks = listOf(arabicBlock)),
                        com.example.ui.components.BookReaderPage(pageIndex = 1, blocks = emptyList(), includeNotesFooter = true, isNotesOnlyPage = true)
                    ),
                    contentMode = ReaderContentMode.ARAPCA,
                    themeColor = Color(0xFF006494),
                    onDismiss = {},
                    zikirKey = zikirKey,
                    allPassages = listOf(arabicBlock, okunusuBlock, anlamBlock),
                    hasBeenEdited = true,
                    userNoteText = "Bölüm sonu kişisel tefekkür notu: salli.",
                    onSelectSearchResult = { mode, pageIdx ->
                        selectedTarget = mode to pageIdx
                    }
                )
            }

            composeTestRule.onNodeWithTag("in_reader_search_input").performTextInput("salli")
            composeTestRule.waitForIdle()

            // Arapça modundayken Latin harfleri ile Okunuşu ve Benim Notum sonuçları listelenir
            composeTestRule.onNodeWithTag("in_reader_search_filter_okunusu").assertIsDisplayed()
            composeTestRule.onNodeWithTag("in_reader_search_filter_benim_notum").assertIsDisplayed()

            composeTestRule.onNodeWithTag("in_reader_search_result_okunusu_0", useUnmergedTree = true).performClick()
            assertEquals(ReaderContentMode.OKUNUSU to 0, selectedTarget)
        } finally {
            com.example.ui.components.globalUserAnnotations.clear()
        }
    }

    @Test
    fun hatimTrackerScreen_singleSectionResetButton_opensConfirmAndResetsOnlyTargetSection() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
        com.example.ui.screens.DailyVirdHatimManager.markHizbCompleted(context, 5)
        com.example.ui.screens.DailyVirdHatimManager.markHizbCompleted(context, 6)
        com.example.ui.components.saveReaderLastPage(context, "5", ReaderContentMode.ARAPCA, 2, 8)
        com.example.ui.components.saveReaderLastPage(context, "6", ReaderContentMode.ARAPCA, 3, 9)

        composeTestRule.setContent {
            com.example.ui.screens.HatimTrackerScreen(
                themeColor = Color(0xFF006494),
                onOpenCard = {},
                onDismiss = {}
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("hatim_tracker_list")
            .performScrollToNode(hasTestTag("hatim_section_reset_5"))
        composeTestRule.waitForIdle()

        // Reset button exists next to Aç for section with progress, not for unread section 7
        composeTestRule.onNodeWithTag("hatim_section_reset_5").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_open_5").assertIsDisplayed()
        composeTestRule.onNodeWithTag("hatim_section_reset_7").assertDoesNotExist()

        // Dismiss preserves section 5
        composeTestRule.onNodeWithTag("hatim_section_reset_5").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_dismiss_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(com.example.ui.screens.DailyVirdHatimManager.isHizbCompleted(5))
        assertTrue(com.example.ui.components.loadReaderProgressSnapshot(context, "5").hasVisited)

        // Confirm resets only section 5, keeping section 6 intact
        composeTestRule.onNodeWithTag("hatim_section_reset_5").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()
        assertFalse(com.example.ui.screens.DailyVirdHatimManager.isHizbCompleted(5))
        assertFalse(com.example.ui.components.loadReaderProgressSnapshot(context, "5").hasVisited)
        assertTrue(com.example.ui.screens.DailyVirdHatimManager.isHizbCompleted(6))
        assertTrue(com.example.ui.components.loadReaderProgressSnapshot(context, "6").hasVisited)

        context.getSharedPreferences("app_main_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        com.example.ui.screens.DailyVirdHatimManager.load(context, force = true)
    }

    @Test
    fun notificationCenter_clearAllPageReminders_andConfigDisable_requireConfirmation() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()

        com.example.notification.ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
        com.example.notification.ZikirReminderManager.saveNotification(
            context,
            com.example.notification.ZikirNotification(
                id = "1",
                title = "Pazartesi Hizbi",
                hour = 8,
                minute = 0,
                isEnabled = true,
                scheduleType = com.example.notification.ZikirReminderManager.SCHEDULE_DAILY
            )
        )
        com.example.notification.ZikirReminderManager.saveNotification(
            context,
            com.example.notification.ZikirNotification(
                id = "2",
                title = "Salı Hizbi",
                hour = 10,
                minute = 30,
                isEnabled = true,
                scheduleType = com.example.notification.ZikirReminderManager.SCHEDULE_EVERY_3H
            )
        )

        composeTestRule.setContent {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                com.example.ui.components.GlobalNotificationCard(primaryColor = Color(0xFF006494))
            }
        }
        composeTestRule.waitForIdle()

        // Bulk delete requires confirmation
        composeTestRule.onNodeWithTag("notifications_clear_page_reminders_btn")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("app_confirmation_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("dialog_dismiss_button").performClick()
        composeTestRule.waitForIdle()
        assertEquals(2, com.example.notification.ZikirReminderManager.getPageReminders(context).size)

        composeTestRule.onNodeWithTag("notifications_clear_page_reminders_btn")
            .performScrollTo()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_confirm_button").performClick()
        composeTestRule.waitForIdle()
        assertTrue(com.example.notification.ZikirReminderManager.getPageReminders(context).isEmpty())

        context.getSharedPreferences("zikir_notifications_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun sampleStructuredReaderHtml(
        arabicHeading: String = "اِفْتِتَاحُ دَلَائِلِ الْخَيْرَاتِ",
        okunusuHeading: String = "Örnek Okunuş Başlığı",
        anlamHeading: String = "Örnek Anlam Başlığı"
    ): String = """
        <div style="direction: rtl; text-align: center;">$arabicHeading</div>
        <div style="direction: rtl; text-align: center;">بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيمِ</div>
        <div style="direction: rtl; text-align: right;">اَللّٰهُمَّ صَلِّ عَلٰى سَيِّدِنَا مُحَمَّدٍ</div>
        <h3>OKUNUŞU</h3>
        <p class="transliteration"><b>$okunusuHeading</b><br>Bismillâhi'r-Rahmâni'r-Rahîm. Allâhümme salli alâ Seyyidinâ Muhammed.</p>
        <h3>TÜRKÇE ANLAMI</h3>
        <p><b>$anlamHeading</b><br>Rahmân ve Rahîm olan Allah'ın adıyla. Allah'ım salât eyle.</p>
    """.trimIndent()

    @Test
    fun allArabicSectionHeadings_haveNoSeparators_andStayCenteredAcrossSampleSections() {
        val sectionHtmls = listOf(
            "1" to sampleStructuredReaderHtml(arabicHeading = "اِفْتِتَاحُ دَلَائِلِ الْخَيْرَاتِ"),
            "2" to sampleStructuredReaderHtml(arabicHeading = "اَسْمَاءُ اللّٰهِ الْحُسْنٰى"),
            "3" to sampleStructuredReaderHtml(arabicHeading = "اَسْمَاءُ النَّبِيِّ عَلَيْهِ الصَّلَاةُ وَالسَّلَامُ"),
            "4" to sampleStructuredReaderHtml(arabicHeading = "دُعَاءُ بَدْءِ دَلَائِلِ الْخَيْرَاتِ")
        )

        val stylesToCheck = listOf(
            com.example.ui.components.ArabicSeparatorManager.STYLE_ORNATE,
            com.example.ui.components.ArabicSeparatorManager.STYLE_FLOWER,
            com.example.ui.components.ArabicSeparatorManager.STYLE_DEFAULT
        )

        val styleConfigRightAligned = com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            fontSizePx = 44,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f,
            arabicTextColor = Color.Black,
            transliterationTextColor = Color.DarkGray,
            translationTextColor = Color.Black,
            paragraphTextColor = Color.Black,
            arabic1Align = "RIGHT",
            arabic2Align = "CENTER",
            turkishAlign = "LEFT",
            virtuesTrAlign = "LEFT",
            virtuesArAlign = "RIGHT",
            separatorStyle = com.example.ui.components.ArabicSeparatorManager.STYLE_ORNATE,
            separatorSize = com.example.ui.components.ArabicSeparatorManager.SIZE_MEDIUM,
            separatorColorId = com.example.ui.components.ArabicSeparatorManager.COLOR_GOLD,
            themeColor = Color(0xFF2264E5)
        )

        for ((key, html) in sectionHtmls) {
            val allPassages = com.example.ui.components.extractReaderPassages(
                zikirKey = key,
                arabicReading1 = "",
                arabicReading2 = "",
                turkishTranslation = "",
                virtuesAndSecrets = html
            )
            val arabicMode = com.example.ui.components.filterPassagesForMode(allPassages, ReaderContentMode.ARAPCA)
            val headingBlocks = arabicMode.filter { it.isArabicHeading }
            assertEquals("Expected exactly 1 Arabic section heading for section $key", 1, headingBlocks.size)
            val heading = headingBlocks.first()
            assertFalse("Heading should not be flagged as Besmele for section $key", heading.isBesmele)
            assertEquals(
                "Heading should always center regardless of virtuesArAlign for section $key",
                androidx.compose.ui.text.style.TextAlign.Center,
                com.example.ui.components.buildBlockTextStyle(heading, styleConfigRightAligned).textAlign
            )

            for (sepStyle in stylesToCheck) {
                val rendered = com.example.ui.components.parseHtmlToAnnotatedString(
                    html = heading.displayHtml,
                    overrideStyle = sepStyle,
                    overrideSize = com.example.ui.components.ArabicSeparatorManager.SIZE_MEDIUM,
                    overrideColorId = com.example.ui.components.ArabicSeparatorManager.COLOR_GOLD
                ).text
                assertFalse("Heading in $key ($sepStyle) must not contain ﴿: $rendered", rendered.contains('﴿'))
                assertFalse("Heading in $key ($sepStyle) must not contain ﴾: $rendered", rendered.contains('﴾'))
                assertFalse("Heading in $key ($sepStyle) must not contain ❁: $rendered", rendered.contains('❁'))
            }
        }

        // Verify Arabic heading + Besmele spacing contract remains intact
        val sampleArabic = com.example.ui.components.filterPassagesForMode(
            com.example.ui.components.extractReaderPassages(
                "1", "", "", "", sampleStructuredReaderHtml()
            ),
            ReaderContentMode.ARAPCA
        )
        assertTrue(sampleArabic[0].isArabicHeading)
        assertTrue(sampleArabic[1].isBesmele)
        assertEquals(6, sampleArabic[0].bottomSpacingDp)
        assertEquals(8, sampleArabic[1].topSpacingDp)

        // Verify yellow theme contrast safety for heading text
        val yellowContrast = com.example.ui.components.ColorContrastHelper.calculateContrastRatio(
            com.example.ui.components.resolveArabicHeadingColor(Color(0xFFFFD000), Color.Black),
            Color.White
        )
        assertTrue("Darkened bright theme color must maintain readable contrast >= 4.0f (was $yellowContrast)", yellowContrast >= 4.0f)

        // Verify normal body Arabic still receives ornate separators
        val bodySample = com.example.ui.components.parseHtmlToAnnotatedString(
            html = "اَللّٰهُمَّ صَلِّ عَلَى سَيِّدِنَا مُحَمَّدٍ",
            overrideStyle = com.example.ui.components.ArabicSeparatorManager.STYLE_ORNATE,
            overrideSize = com.example.ui.components.ArabicSeparatorManager.SIZE_MEDIUM,
            overrideColorId = com.example.ui.components.ArabicSeparatorManager.COLOR_GOLD
        ).text
        assertTrue("Body Arabic text should still receive ornate separator", bodySample.contains("﴿ ١ ﴾"))
    }

    @Test
    fun paginatedBookReader_rendersCenteredArabicHeadingWithoutSeparatorOrOrnaments() {
        val passages = com.example.ui.components.extractReaderPassages(
            zikirKey = "1",
            arabicReading1 = "",
            arabicReading2 = "",
            turkishTranslation = "",
            virtuesAndSecrets = sampleStructuredReaderHtml()
        )
        val firstArabicHeading = com.example.ui.components.filterPassagesForMode(passages, ReaderContentMode.ARAPCA)
            .first { it.isArabicHeading }

        composeTestRule.setContent {
            com.example.ui.components.PaginatedBookReader(
                zikirKey = "heading_ui_test",
                hasBeenEdited = true,
                allPassages = passages,
                contentMode = ReaderContentMode.ARAPCA,
                styleConfig = com.example.ui.components.ReaderStyleConfig(
                    arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    fontSizePx = 44,
                    effectiveArabicLineSpacingOffset = 0,
                    effectiveArabicLetterSpacingOffset = 0f,
                    arabicTextColor = Color.Black,
                    transliterationTextColor = Color.DarkGray,
                    translationTextColor = Color.Black,
                    paragraphTextColor = Color.Black,
                    arabic1Align = "RIGHT",
                    arabic2Align = "CENTER",
                    turkishAlign = "LEFT",
                    virtuesTrAlign = "LEFT",
                    virtuesArAlign = "RIGHT",
                    separatorStyle = com.example.ui.components.ArabicSeparatorManager.STYLE_ORNATE,
                    separatorSize = com.example.ui.components.ArabicSeparatorManager.SIZE_MEDIUM,
                    separatorColorId = com.example.ui.components.ArabicSeparatorManager.COLOR_GOLD,
                    themeColor = Color(0xFF2264E5)
                ),
                selectionState = com.example.ui.components.TextSelectionState(),
                onSelectionChange = {},
                onClearSelection = {},
                isEditMode = false,
                isFullScreenMode = false,
                onToggleFullScreen = {},
                isActivityScrolling = false,
                topPadding = 0.dp,
                textVerticalOffsetDp = 0,
                themeColor = Color(0xFF2264E5),
                visualNoteImageUris = emptyList(),
                onImageClick = {},
                userNoteText = "",
                isNoteEditMode = false,
                onUserNoteChange = {},
                onNoteEditToggleSave = {},
                onScrollSignalsChanged = { _, _ -> },
                openAtFirstPage = true
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reader_arabic_heading_${firstArabicHeading.id}", useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("اِفْتِتَاحُ دَلَائِلِ الْخَيْرَاتِ", substring = false, useUnmergedTree = true)
            .assertIsDisplayed()
    }

    @Test
    fun allOkunusuAndAnlamHeadings_areExtractedCenteredAndContrastSafeAcrossSampleSections() {
        val sectionHtmls = listOf(
            "1" to sampleStructuredReaderHtml(okunusuHeading = "Birinci Okunuş Başlığı", anlamHeading = "Birinci Anlam Başlığı"),
            "2" to sampleStructuredReaderHtml(okunusuHeading = "İkinci Okunuş Başlığı", anlamHeading = "İkinci Anlam Başlığı")
        )

        val styleConfigLeftAligned = com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
            fontSizePx = 44,
            effectiveArabicLineSpacingOffset = 0,
            effectiveArabicLetterSpacingOffset = 0f,
            arabicTextColor = Color.Black,
            transliterationTextColor = Color.DarkGray,
            translationTextColor = Color.Black,
            paragraphTextColor = Color.Black,
            arabic1Align = "RIGHT",
            arabic2Align = "LEFT",
            turkishAlign = "LEFT",
            virtuesTrAlign = "LEFT",
            virtuesArAlign = "RIGHT",
            separatorStyle = null,
            separatorSize = null,
            separatorColorId = null,
            themeColor = Color(0xFF2264E5)
        )

        for ((key, html) in sectionHtmls) {
            val allPassages = com.example.ui.components.extractReaderPassages(
                zikirKey = key,
                arabicReading1 = "",
                arabicReading2 = "",
                turkishTranslation = "",
                virtuesAndSecrets = html
            )
            listOf(ReaderContentMode.OKUNUSU, ReaderContentMode.ANLAM).forEach { mode ->
                val modeBlocks = com.example.ui.components.filterPassagesForMode(allPassages, mode)
                val headings = modeBlocks.filter { it.isSectionHeading }
                assertTrue("Expected at least 1 section heading for $key in $mode", headings.isNotEmpty())
                assertTrue("First block of $key in $mode should be its opening heading", modeBlocks.first().isSectionHeading)

                headings.forEach { heading ->
                    val plain = com.example.ui.components.parseHtmlToAnnotatedString(heading.displayHtml).text.trim()
                    assertFalse("Bullet number should not be flagged as heading ($plain)", plain.matches(Regex("^\\d+(?:[–-]\\d+)?[.)].*")))
                    assertFalse("Parenthetical repeat cue should not be flagged as heading ($plain)", plain.startsWith("(") && plain.endsWith(")"))
                    assertFalse("Inline colon label should not be flagged as heading ($plain)", plain.endsWith(":"))

                    val style = com.example.ui.components.buildBlockTextStyle(heading, styleConfigLeftAligned)
                    assertEquals(
                        "Section heading '$plain' in $key ($mode) must stay centered",
                        androidx.compose.ui.text.style.TextAlign.Center,
                        style.textAlign
                    )
                    assertEquals(
                        androidx.compose.ui.text.font.FontWeight.Bold,
                        style.fontWeight
                    )
                    assertEquals(
                        com.example.ui.components.resolveArabicHeadingColor(Color(0xFF2264E5), Color.Black),
                        style.color
                    )
                }
            }
        }

        // Verify custom zikir ARABIC2 / TURKISH leading bold headings are also extracted and centered
        val customPassages = com.example.ui.components.extractReaderPassages(
            zikirKey = "custom_99",
            arabicReading1 = "",
            arabicReading2 = "<b>Sabah Salavâtı</b>\nAllâhümme salli alâ Seyyidinâ Muhammed.",
            turkishTranslation = "<b>Sabah Salavâtı Anlamı</b>\nAllah'ım! Efendimiz Muhammed'e salât eyle.",
            virtuesAndSecrets = ""
        )
        val customOkunusu = com.example.ui.components.filterPassagesForMode(customPassages, ReaderContentMode.OKUNUSU)
        val customAnlam = com.example.ui.components.filterPassagesForMode(customPassages, ReaderContentMode.ANLAM)
        assertEquals(2, customOkunusu.size)
        assertTrue(customOkunusu[0].isSectionHeading)
        assertEquals(
            androidx.compose.ui.text.style.TextAlign.Center,
            com.example.ui.components.buildBlockTextStyle(customOkunusu[0], styleConfigLeftAligned).textAlign
        )
        assertFalse(customOkunusu[1].isSectionHeading)
        assertEquals(2, customAnlam.size)
        assertTrue(customAnlam[0].isSectionHeading)
        assertEquals(
            androidx.compose.ui.text.style.TextAlign.Center,
            com.example.ui.components.buildBlockTextStyle(customAnlam[0], styleConfigLeftAligned).textAlign
        )
        assertFalse(customAnlam[1].isSectionHeading)
    }

    @Test
    fun paginatedBookReader_rendersCenteredOkunusuAndAnlamHeadingsWithDivider() {
        val passages = com.example.ui.components.extractReaderPassages(
            zikirKey = "1",
            arabicReading1 = "",
            arabicReading2 = "",
            turkishTranslation = "",
            virtuesAndSecrets = sampleStructuredReaderHtml(
                okunusuHeading = "Örnek Okunuş Başlığı",
                anlamHeading = "Örnek Anlam Başlığı"
            )
        )
        val okunusuHeadings = com.example.ui.components.filterPassagesForMode(passages, ReaderContentMode.OKUNUSU)
            .filter { it.isSectionHeading }
        val anlamHeadings = com.example.ui.components.filterPassagesForMode(passages, ReaderContentMode.ANLAM)
            .filter { it.isSectionHeading }
        val modeState = mutableStateOf(ReaderContentMode.OKUNUSU)

        composeTestRule.setContent {
            com.example.ui.components.PaginatedBookReader(
                zikirKey = "section_heading_ui_test",
                hasBeenEdited = true,
                allPassages = passages,
                contentMode = modeState.value,
                styleConfig = com.example.ui.components.ReaderStyleConfig(
                    arabicFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    turkishFontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                    fontSizePx = 44,
                    effectiveArabicLineSpacingOffset = 0,
                    effectiveArabicLetterSpacingOffset = 0f,
                    arabicTextColor = Color.Black,
                    transliterationTextColor = Color.DarkGray,
                    translationTextColor = Color.Black,
                    paragraphTextColor = Color.Black,
                    arabic1Align = "RIGHT",
                    arabic2Align = "LEFT",
                    turkishAlign = "LEFT",
                    virtuesTrAlign = "LEFT",
                    virtuesArAlign = "RIGHT",
                    separatorStyle = null,
                    separatorSize = null,
                    separatorColorId = null,
                    themeColor = Color(0xFF2264E5)
                ),
                selectionState = com.example.ui.components.TextSelectionState(),
                onSelectionChange = {},
                onClearSelection = {},
                isEditMode = false,
                isFullScreenMode = false,
                onToggleFullScreen = {},
                isActivityScrolling = false,
                topPadding = 0.dp,
                textVerticalOffsetDp = 0,
                themeColor = Color(0xFF2264E5),
                visualNoteImageUris = emptyList(),
                onImageClick = {},
                userNoteText = "",
                isNoteEditMode = false,
                onUserNoteChange = {},
                onNoteEditToggleSave = {},
                onScrollSignalsChanged = { _, _ -> },
                openAtFirstPage = true
            )
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reader_section_heading_${okunusuHeadings.first().id}", useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Örnek Okunuş Başlığı", substring = false, useUnmergedTree = true)
            .assertIsDisplayed()

        modeState.value = ReaderContentMode.ANLAM
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("reader_section_heading_${anlamHeadings.first().id}", useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Örnek Anlam Başlığı", substring = false, useUnmergedTree = true)
            .assertIsDisplayed()
    }
}
