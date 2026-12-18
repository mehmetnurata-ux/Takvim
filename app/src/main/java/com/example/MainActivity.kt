@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example

import android.content.Context
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.zIndex
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.CheckCircle
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.example.ui.components.AppBottomNavigationBar
import com.example.ui.components.AppTopBar
import com.example.ui.navigation.AppDestination
import com.example.ui.screens.AddCategoryScreen
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.CategoryItem
import com.example.ui.screens.CategoryListScreen
import com.example.ui.screens.CategoryDataStore
import com.example.ui.screens.CategoryNavigationStore
import com.example.ui.screens.CustomZikir
import com.example.ui.screens.EditZikirScreen
import com.example.ui.screens.EmptyScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ReaderScreen
import com.example.ui.screens.ZikirDataStore
import com.example.ui.screens.UnifiedSearchResult
import com.example.ui.screens.UnifiedSearchResultsScreen
import com.example.util.SearchEngine
import com.example.ui.components.ActiveReaderToolsController
import com.example.ui.notes.ActiveNotesToolsController
import com.example.ui.notes.NotesToolKind
import com.example.ui.quickaccess.DelailulQuickAccessCatalog
import com.example.ui.quickaccess.FloatingQuickAccessBar
import com.example.ui.quickaccess.FloatingSideMenu
import com.example.ui.quickaccess.PinnedSideMenuEntry
import com.example.ui.quickaccess.QUICK_ACTION_NOTES_TOOLS_SET_ID
import com.example.ui.quickaccess.QUICK_ACTION_READER_TOOLS_SET_ID
import com.example.ui.quickaccess.QuickAccessPreferencesManager
import com.example.ui.quickaccess.QuickActionPickerOverlay
import com.example.ui.quickaccess.SideMenuPinPickerOverlay
import com.example.ui.quickaccess.rememberInvariantNavigationBarBottomDp
import com.example.ui.quickaccess.rememberInvariantStatusBarTopDp
import com.example.ui.screens.ElementVisibilityManager
import com.example.ui.screens.ReadingFilterManager
import com.example.ui.screens.SettingCategory
import com.example.ui.screens.SettingDetailScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.defaultSettingCategories
import com.example.ui.screens.filterBackground
import androidx.compose.ui.graphics.Color
import android.app.Activity
import android.content.Intent
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.ui.screens.getCardBackgroundColor
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.PureWhite
import com.example.ui.theme.getAppThemeColor
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.dream.DreamCalendarManager
import com.example.ui.components.DeskClockStyle
import com.example.ui.screens.LandscapeDeskClockScreen
import com.example.util.ClockColorPalettes
import com.example.util.LunarPhaseCalculator
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class MainActivity : ComponentActivity() {
    private var currentIntentState by mutableStateOf<Intent?>(null)
    private val scrollResetRunnable = Runnable { isGlobalScrolling = false }
    private val scrollHandler = android.os.Handler(android.os.Looper.getMainLooper())

    private var scrollChangedListener: android.view.ViewTreeObserver.OnScrollChangedListener? = null

    companion object {
        var isGlobalScrolling by mutableStateOf(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        // Build Trigger comment: Force refresh emulator on restore
        installSplashScreen()
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = androidx.activity.SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        try {
            com.example.util.MagnifierDisabler.disableMagnifier()
            com.example.util.MagnifierDisabler.attachToActivity(this)
        } catch (e: Throwable) {
            e.printStackTrace()
        }

        currentIntentState = intent

        com.example.dream.DreamCalendarManager.ensureYearCardsInitialized()
        com.example.ui.screens.loadZikirUserData(this)
        com.example.util.DayTrackerStorage.ensureLoaded(this)
        com.example.util.SleepSessionManager.ensureLoaded(this)
        com.example.util.SilentModeManager.ensureLoaded(this)
        if (com.example.util.VoiceNoteRecorderManager.state == com.example.util.VoiceRecorderState.IDLE &&
            com.example.util.SleepSessionManager.sessionState == com.example.util.SleepSessionState.IDLE
        ) {
            com.example.util.SilentModeManager.restorePreviousModeIfActive(this)
        }
        com.example.ui.screens.CategoryDataStore.init(this)
        com.example.ui.screens.ElementVisibilityManager.load(this)
        com.example.ui.components.ArabicSeparatorManager.load(this)
        com.example.ui.screens.ReadingFilterManager.init(this)
        com.example.ui.screens.DailyVirdHatimManager.load(this)
        com.example.widget.ClockWidgetPreferencesManager.load(this)
        com.example.widget.GregorianWidgetPreferencesManager.load(this)
        com.example.widget.WidgetLiveUpdater.ensureRegistered(this)
        com.example.notification.ZikirReminderManager.rescheduleAll(this)

        val contentView = findViewById<android.view.View>(android.R.id.content)
        val listener = android.view.ViewTreeObserver.OnScrollChangedListener {
            if (!isGlobalScrolling) {
                isGlobalScrolling = true
            }
            scrollHandler.removeCallbacks(scrollResetRunnable)
            scrollHandler.postDelayed(scrollResetRunnable, 150)
        }
        scrollChangedListener = listener
        contentView.viewTreeObserver.addOnScrollChangedListener(listener)

        setContent {
            val isActivityScrolling = isGlobalScrolling
            val context = LocalContext.current
            val prefs = remember {
                com.example.data.preferences.AppPreferencesManager.prefs(
                    context,
                    com.example.data.preferences.AppPrefStore.MAIN
                )
            }

            var selectedThemeColorId by rememberSaveable { mutableStateOf(prefs.getString("selectedThemeColorId", "slate") ?: "slate") }
            var selectedCardColorId by rememberSaveable { mutableStateOf(prefs.getString("selectedCardColorId", "slate") ?: "slate") }
            var isMixedColors by rememberSaveable { mutableStateOf(prefs.getBoolean("isMixedColors", false)) }
            var selectedArabicFontId by rememberSaveable { mutableStateOf(prefs.getString("selectedArabicFontId", "arabic_default") ?: "arabic_default") }
            var selectedTurkishFontId by rememberSaveable { mutableStateOf(prefs.getString("selectedTurkishFontId", "turkish_default") ?: "turkish_default") }
            var homeCardViewMode by rememberSaveable { mutableStateOf(prefs.getString("homeCardViewMode", "full") ?: "full") }
            var recordsCardViewMode by rememberSaveable { mutableStateOf(prefs.getString("recordsCardViewMode", "full") ?: "full") }
            var memorizationCardViewMode by rememberSaveable { mutableStateOf(prefs.getString("memorizationCardViewMode", "full") ?: "full") }
            var fullCardStyle by rememberSaveable { mutableStateOf("style_1") }
            var appTitle by rememberSaveable {
                val savedTitle = prefs.getString("appTitle", "Takvim & Not")
                val resolvedTitle = if (savedTitle.isNullOrBlank() || savedTitle == "Şablon" || savedTitle == "Rüya Rehberim") "Takvim & Not" else savedTitle
                mutableStateOf(resolvedTitle)
            }

            val currentAppThemeColor = getAppThemeColor(selectedThemeColorId)

            MyApplicationTheme(themeColor = currentAppThemeColor.color) {
                val currentArabicFont = remember(selectedArabicFontId) {
                    com.example.ui.theme.defaultArabicFontOptions.find { it.id == selectedArabicFontId }?.fontFamily ?: androidx.compose.ui.text.font.FontFamily.Default
                }
                val currentTurkishFont = remember(selectedTurkishFontId) {
                    com.example.ui.theme.defaultTurkishFontOptions.find { it.id == selectedTurkishFontId }?.fontFamily ?: androidx.compose.ui.text.font.FontFamily.Default
                }
                val baseTurkishFont = remember(selectedTurkishFontId, currentTurkishFont) {
                    if (selectedTurkishFontId == "turkish_valera") {
                        androidx.compose.ui.text.font.FontFamily.Default
                    } else {
                        currentTurkishFont
                    }
                }
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.theme.LocalArabicFontFamily provides currentArabicFont,
                    com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont,
                    com.example.ui.theme.LocalActualTurkishFontFamily provides currentTurkishFont
                ) {
                    androidx.compose.foundation.layout.Box(modifier = Modifier.fillMaxSize()) {
                        MainApp(
                            isActivityScrolling = isActivityScrolling,
                            selectedThemeColorId = selectedThemeColorId,
                            onThemeColorChange = {
                                selectedThemeColorId = it
                                prefs.edit().putString("selectedThemeColorId", it).apply()
                                com.example.widget.ClockDeskWidgetProvider.updateAllWidgets(this@MainActivity)
                                com.example.widget.GregorianCalendarWidgetProvider.updateAllWidgets(this@MainActivity)
                            },
                            selectedCardColorId = selectedCardColorId,
                            onCardColorChange = {
                                selectedCardColorId = it
                                prefs.edit().putString("selectedCardColorId", it).apply()
                            },
                            isMixedColors = isMixedColors,
                            onMixedColorsChange = {
                                isMixedColors = it
                                prefs.edit().putBoolean("isMixedColors", it).apply()
                            },
                            selectedArabicFontId = selectedArabicFontId,
                            onArabicFontChange = {
                                selectedArabicFontId = it
                                prefs.edit().putString("selectedArabicFontId", it).apply()
                            },
                            selectedTurkishFontId = selectedTurkishFontId,
                            onTurkishFontChange = {
                                selectedTurkishFontId = it
                                prefs.edit().putString("selectedTurkishFontId", it).apply()
                            },
                            homeCardViewMode = homeCardViewMode,
                            onHomeCardViewModeChange = {
                                homeCardViewMode = it
                                prefs.edit().putString("homeCardViewMode", it).apply()
                            },
                            recordsCardViewMode = recordsCardViewMode,
                            onRecordsCardViewModeChange = {
                                recordsCardViewMode = it
                                prefs.edit().putString("recordsCardViewMode", it).apply()
                            },
                            memorizationCardViewMode = memorizationCardViewMode,
                            onMemorizationCardViewModeChange = {
                                memorizationCardViewMode = it
                                prefs.edit().putString("memorizationCardViewMode", it).apply()
                            },
                            fullCardStyle = fullCardStyle,
                            onFullCardStyleChange = {
                                fullCardStyle = it
                                prefs.edit().putString("fullCardStyle", it).apply()
                            },
                            appTitle = appTitle,
                            onAppTitleChange = {
                                appTitle = it
                                prefs.edit().putString("appTitle", it).apply()
                            },
                            currentIntent = currentIntentState,
                            onIntentHandled = { currentIntentState = null }
                        )
                    }
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        currentIntentState = intent
    }

    override fun onDestroy() {
        scrollHandler.removeCallbacks(scrollResetRunnable)
        scrollChangedListener?.let { listener ->
            findViewById<android.view.View>(android.R.id.content)
                ?.viewTreeObserver
                ?.takeIf { it.isAlive }
                ?.removeOnScrollChangedListener(listener)
        }
        scrollChangedListener = null
        super.onDestroy()
    }
}

private val cardNumberTitleRegex = Regex("""(?:\b|^)(\d{1,2})(?:\.|\s|_|$)""")

private fun parseCardNumberFromZikirTitle(title: String, zikirId: String? = null): Int? {
    if (zikirId == "DAILY_HATIM_REMINDER") {
        return null
    }
    if (title.isBlank() && zikirId.isNullOrBlank()) return null

    val titleMatch = cardNumberTitleRegex.find(title)
    if (titleMatch != null) {
        val num = titleMatch.groupValues[1].toIntOrNull()
        if (num != null && num in 1..com.example.ui.screens.ZikirDataStore.getMaxCardNumber()) {
            return num
        }
    }

    if (zikirId != null) {
        val idMatch = cardNumberTitleRegex.find(zikirId)
        if (idMatch != null) {
            val num = idMatch.groupValues[1].toIntOrNull()
            if (num != null && num in 1..com.example.ui.screens.ZikirDataStore.getMaxCardNumber()) {
                return num
            }
        }
    }

    val titleLower = title.lowercase()
    val allNumbers = com.example.ui.screens.ZikirDataStore.getAllCardNumbers()
    for (i in allNumbers) {
        val ordinal = com.example.ui.screens.ZikirDataStore.getTurkishOrdinal(i).lowercase()
        if (titleLower.contains(ordinal)) {
            return i
        }
    }

    for (i in allNumbers) {
        val data = com.example.ui.screens.ZikirDataStore.getData(i)
        val customTitle = com.example.ui.screens.ZikirDataStore.getTitle(i) ?: ""
        if (customTitle.isNotBlank() && titleLower.contains(customTitle.lowercase())) {
            return i
        }
        if (data.title != null && titleLower.contains(data.title.lowercase())) {
            return i
        }
        if (data.arabicReading2.isNotBlank()) {
            val words = data.arabicReading2.lowercase().split(" ").take(2).joinToString(" ")
            if (words.length >= 3 && titleLower.contains(words)) {
                return i
            }
        }
    }

    return null
}

private data class CustomZikirNavTarget(
    val categoryType: String,
    val category: CategoryItem,
    val zikir: CustomZikir
)

private fun findCustomZikirByTitle(title: String): CustomZikirNavTarget? {
    if (title.isBlank()) return null
    val query = title.lowercase().trim()

    fun searchCategory(type: String, cat: CategoryItem): CustomZikirNavTarget? {
        for (zikir in cat.zikirs) {
            val zName = zikir.title.lowercase().trim()
            if (zName.isNotBlank() && (query.contains(zName) || zName.contains(query))) {
                return CustomZikirNavTarget(type, cat, zikir)
            }
        }
        for (sub in cat.subCategories) {
            val found = searchCategory(type, sub)
            if (found != null) return found
        }
        return null
    }

    for (cat in CategoryDataStore.recordsCategories) {
        val found = searchCategory("records", cat)
        if (found != null) return found
    }

    for (cat in CategoryDataStore.memorizationCategories) {
        val found = searchCategory("memorization", cat)
        if (found != null) return found
    }

    return null
}

private fun findCustomZikirById(zikirId: String): CustomZikirNavTarget? {
    if (zikirId.isBlank()) return null

    fun searchCategory(type: String, cat: CategoryItem): CustomZikirNavTarget? {
        cat.zikirs.firstOrNull { it.id == zikirId }?.let {
            return CustomZikirNavTarget(type, cat, it)
        }
        for (sub in cat.subCategories) {
            val found = searchCategory(type, sub)
            if (found != null) return found
        }
        return null
    }

    for (cat in CategoryDataStore.recordsCategories) {
        searchCategory("records", cat)?.let { return it }
    }
    for (cat in CategoryDataStore.memorizationCategories) {
        searchCategory("memorization", cat)?.let { return it }
    }
    return null
}

@Composable
fun MainApp(
    isActivityScrolling: Boolean = false,
    selectedThemeColorId: String = "slate",
    onThemeColorChange: (String) -> Unit = {},
    selectedCardColorId: String = "slate",
    onCardColorChange: (String) -> Unit = {},
    isMixedColors: Boolean = false,
    onMixedColorsChange: (Boolean) -> Unit = {},
    selectedArabicFontId: String = "arabic_default",
    onArabicFontChange: (String) -> Unit = {},
    selectedTurkishFontId: String = "turkish_default",
    onTurkishFontChange: (String) -> Unit = {},
    homeCardViewMode: String = "full",
    onHomeCardViewModeChange: (String) -> Unit = {},
    recordsCardViewMode: String = "full",
    onRecordsCardViewModeChange: (String) -> Unit = {},
    memorizationCardViewMode: String = "full",
    onMemorizationCardViewModeChange: (String) -> Unit = {},
    fullCardStyle: String = "style_1",
    onFullCardStyleChange: (String) -> Unit = {},
    appTitle: String = "Takvim & Not",
    onAppTitleChange: (String) -> Unit = {},
    currentIntent: Intent? = null,
    onIntentHandled: () -> Unit = {}
) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.HOME) }
    LaunchedEffect(currentDestination) {
        if (currentDestination == AppDestination.MEMORIZATION) {
            currentDestination = AppDestination.RECORDS
        }
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var debouncedSearchQuery by rememberSaveable { mutableStateOf("") }
    var filteredHomeCards by remember { mutableStateOf(ZikirDataStore.getAllCardNumbers()) }
    var unifiedSearchResults by remember { mutableStateOf(emptyList<UnifiedSearchResult>()) }
    var isSearchCalculating by remember { mutableStateOf(false) }

    LaunchedEffect(searchQuery, CategoryDataStore.recordsCategories.size, CategoryDataStore.memorizationCategories.size) {
        if (searchQuery.isBlank()) {
            debouncedSearchQuery = ""
            val defaultCards = ZikirDataStore.getAllCardNumbers()
            if (filteredHomeCards != defaultCards) {
                filteredHomeCards = defaultCards
            }
            if (unifiedSearchResults.isNotEmpty()) {
                unifiedSearchResults = emptyList()
            }
            isSearchCalculating = false
        } else {
            delay(40)
            isSearchCalculating = true
            val queryToRun = searchQuery
            val (cards, results) = withContext(Dispatchers.Default) {
                val c = SearchEngine.searchCoreEsmas(queryToRun)
                val r = SearchEngine.searchAll(queryToRun)
                Pair(c, r)
            }
            filteredHomeCards = cards
            unifiedSearchResults = results
            debouncedSearchQuery = queryToRun
            isSearchCalculating = false
        }
    }

    val activeHomeCalendarMode = ElementVisibilityManager.homeCalendarMode
    val zikirMapCount = ZikirDataStore.zikirDataMap.size
    val allWeeklyCards = remember(
        com.example.dream.DreamCalendarManager.seededYear,
        zikirMapCount,
        filteredHomeCards.size
    ) {
        if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
            com.example.dream.DreamCalendarManager.buildWeeklyCards()
        } else emptyList()
    }
    val allMonthlyCards = remember(
        com.example.dream.DreamCalendarManager.seededYear,
        zikirMapCount,
        filteredHomeCards.size
    ) {
        if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
            com.example.dream.DreamCalendarManager.buildMonthlyCards()
        } else emptyList()
    }
    val baseYearlyCard = remember(
        com.example.dream.DreamCalendarManager.seededYear,
        zikirMapCount,
        filteredHomeCards.size
    ) {
        if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
            com.example.dream.DreamCalendarManager.buildYearlyCard()
        } else null
    }
    val matchedHomeCardSet = remember(filteredHomeCards) { filteredHomeCards.toSet() }
    val filteredWeeklyCards = remember(allWeeklyCards, debouncedSearchQuery, matchedHomeCardSet) {
        if (debouncedSearchQuery.isBlank()) {
            allWeeklyCards
        } else {
            allWeeklyCards.filter { week ->
                week.days.any { it.cardNumber != null && matchedHomeCardSet.contains(it.cardNumber) }
            }
        }
    }
    val filteredMonthlyCards = remember(allMonthlyCards, debouncedSearchQuery, matchedHomeCardSet) {
        if (debouncedSearchQuery.isBlank()) {
            allMonthlyCards
        } else {
            allMonthlyCards.filter { month ->
                month.days.any { matchedHomeCardSet.contains(it.cardNumber) }
            }
        }
    }
    val filteredYearlyCard = remember(baseYearlyCard, debouncedSearchQuery, filteredHomeCards.size) {
        if (debouncedSearchQuery.isBlank() || filteredHomeCards.isNotEmpty()) baseYearlyCard else null
    }
    val homePageCount = when (activeHomeCalendarMode) {
        com.example.dream.HomeCalendarMode.DAILY -> filteredHomeCards.size
        com.example.dream.HomeCalendarMode.WEEKLY -> filteredWeeklyCards.size
        com.example.dream.HomeCalendarMode.MONTHLY -> filteredMonthlyCards.size
        com.example.dream.HomeCalendarMode.YEARLY -> if (filteredYearlyCard != null) 1 else 0
    }

    val homePagerState = rememberPagerState(pageCount = { homePageCount })
    var isOtherScreenScrolling by remember { mutableStateOf(false) }

    LaunchedEffect(debouncedSearchQuery) {
        isOtherScreenScrolling = false
        if (homePageCount > 0 && homePagerState.currentPage != 0) {
            try {
                homePagerState.scrollToPage(0)
            } catch (_: Exception) {
                // Ignore gracefully if unattached
            }
        }
    }
    val home169ListState = rememberLazyListState()
    val recordsCategoryListState = rememberLazyListState()
    val statsListState = rememberLazyListState()
    val hatimListState = rememberLazyListState()
    val settingsListState = rememberLazyListState()
    var recordsDetailScrollToTopTrigger by remember { mutableIntStateOf(0) }
    var selectedSettingCategory by remember { mutableStateOf<SettingCategory?>(null) }
    var selectedCardForReader by rememberSaveable { mutableIntStateOf(-1) }
    var isAddingCategoryForType by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedCategoryItem by remember { mutableStateOf<CategoryItem?>(null) }
    var isAddingZikir by rememberSaveable { mutableStateOf(false) }
    var selectedCustomZikir by remember { mutableStateOf<CustomZikir?>(null) }
    var selectedSearchCustomZikir by remember { mutableStateOf<Triple<String, String, CustomZikir>?>(null) }
    val currentThemeColor = getAppThemeColor(selectedThemeColorId).color
    val currentTurkishFont = remember(selectedTurkishFontId) {
        com.example.ui.theme.defaultTurkishFontOptions.find { it.id == selectedTurkishFontId }?.fontFamily ?: androidx.compose.ui.text.font.FontFamily.Default
    }
    val baseTurkishFont = remember(selectedTurkishFontId, currentTurkishFont) {
        if (selectedTurkishFontId == "turkish_valera") {
            androidx.compose.ui.text.font.FontFamily.Default
        } else {
            currentTurkishFont
        }
    }
    val searchFocusRequester = remember { FocusRequester() }
    var shouldFocusSearch by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var isSideMenuExpanded by rememberSaveable { mutableStateOf(false) }
    var isActionPickerOpen by rememberSaveable { mutableStateOf(false) }
    var isSideMenuPinPickerOpen by rememberSaveable { mutableStateOf(false) }
    var pickerSlotIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var readerTransitionLanding by rememberSaveable { mutableIntStateOf(0) } // 0=saved, 1=first page, 2=last page
    var readerOpenModeOverrideKey by rememberSaveable { mutableStateOf<String?>(null) }
    var readerOpenPageOverride by rememberSaveable { mutableIntStateOf(-1) }
    var readerOpenBookmark by rememberSaveable { mutableStateOf(false) }
    var readerOpenNonce by rememberSaveable { mutableIntStateOf(0) }

    LaunchedEffect(selectedCardForReader, selectedCustomZikir, selectedSearchCustomZikir) {
        if (selectedCardForReader == -1 && selectedCustomZikir == null && selectedSearchCustomZikir == null) {
            readerTransitionLanding = 0
            readerOpenModeOverrideKey = null
            readerOpenPageOverride = -1
            readerOpenBookmark = false
        }
    }

    LaunchedEffect(currentIntent) {
        val intent = currentIntent ?: return@LaunchedEffect
        val zikirTitle = intent.getStringExtra("notification_zikir_title")
            ?: intent.getStringExtra("zikir_title")
        val zikirId = intent.getStringExtra("notification_zikir_id")
            ?: intent.getStringExtra("zikir_id")

        if (!zikirTitle.isNullOrBlank() || intent.getBooleanExtra("open_notification_target", false)) {
            val titleToMatch = zikirTitle ?: ""
            val cardNumber = parseCardNumberFromZikirTitle(titleToMatch, zikirId)
            if (cardNumber != null && cardNumber in com.example.ui.screens.ZikirDataStore.getAllCardNumbers()) {
                selectedCardForReader = cardNumber
                coroutineScope.launch {
                    val pageIndex = filteredHomeCards.indexOf(cardNumber).let { if (it >= 0) it else (cardNumber - 1).coerceIn(0, (filteredHomeCards.size - 1).coerceAtLeast(0)) }
                    homePagerState.scrollToPage(pageIndex)
                }
            } else {
                val customTarget = findCustomZikirByTitle(titleToMatch)
                if (customTarget != null) {
                    currentDestination = AppDestination.RECORDS
                    selectedCategoryItem = customTarget.category
                    selectedCustomZikir = customTarget.zikir
                }
            }
            onIntentHandled()
        } else if (intent.getBooleanExtra("open_today_card", false)) {
            currentDestination = AppDestination.HOME
            selectedSettingCategory = null
            selectedCategoryItem = null
            selectedCustomZikir = null
            selectedSearchCustomZikir = null
            selectedCardForReader = -1
            searchQuery = ""
            val todayCard = com.example.dream.DreamCalendarManager.todayCardNumber()
            val todayIdx = when (activeHomeCalendarMode) {
                com.example.dream.HomeCalendarMode.DAILY -> filteredHomeCards.indexOf(todayCard)
                com.example.dream.HomeCalendarMode.WEEKLY -> filteredWeeklyCards.indexOfFirst { w -> w.days.any { it.cardNumber == todayCard } }
                com.example.dream.HomeCalendarMode.MONTHLY -> filteredMonthlyCards.indexOfFirst { m -> m.days.any { it.cardNumber == todayCard } }
                com.example.dream.HomeCalendarMode.YEARLY -> if (filteredYearlyCard != null) 0 else -1
            }
            if (todayIdx >= 0) {
                coroutineScope.launch {
                    try {
                        homePagerState.scrollToPage(todayIdx)
                    } catch (_: Exception) {
                    }
                    try {
                        home169ListState.scrollToItem(todayIdx)
                    } catch (_: Exception) {
                    }
                }
            }
            onIntentHandled()
        }
    }

    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val effectiveHomeCardViewMode = if (isLandscape && homeCardViewMode == "16_9") "full" else homeCardViewMode
    var hasScrolledToToday by rememberSaveable { mutableStateOf(false) }
    var pendingModeScrollTarget by remember {
        mutableStateOf<Pair<com.example.dream.HomeCalendarMode, Int>?>(null)
    }

    fun targetPageForCardInActiveMode(cardNum: Int): Int = when (activeHomeCalendarMode) {
        com.example.dream.HomeCalendarMode.DAILY -> {
            filteredHomeCards.indexOf(cardNum)
                .let { if (it >= 0) it else (cardNum - 1).coerceIn(0, (filteredHomeCards.size - 1).coerceAtLeast(0)) }
        }
        com.example.dream.HomeCalendarMode.WEEKLY -> {
            filteredWeeklyCards.indexOfFirst { w -> w.days.any { it.cardNumber == cardNum } }
                .coerceAtLeast(0)
        }
        com.example.dream.HomeCalendarMode.MONTHLY -> {
            filteredMonthlyCards.indexOfFirst { m -> m.days.any { it.cardNumber == cardNum } }
                .coerceAtLeast(0)
        }
        com.example.dream.HomeCalendarMode.YEARLY -> 0
    }

    fun targetFocusPageForMode(
        mode: com.example.dream.HomeCalendarMode,
        focusMonthIndex: Int? = null
    ): Int = when (mode) {
        com.example.dream.HomeCalendarMode.DAILY -> {
            filteredHomeCards.indexOf(com.example.dream.DreamCalendarManager.todayCardNumber())
                .coerceAtLeast(0)
        }
        com.example.dream.HomeCalendarMode.WEEKLY -> {
            if (filteredWeeklyCards.isNotEmpty()) {
                com.example.dream.DreamCalendarManager.currentWeekPageIndex(filteredWeeklyCards)
            } else 0
        }
        com.example.dream.HomeCalendarMode.MONTHLY -> {
            if (focusMonthIndex != null) {
                filteredMonthlyCards.indexOfFirst { it.monthIndex == focusMonthIndex }.coerceAtLeast(0)
            } else if (filteredMonthlyCards.isNotEmpty()) {
                com.example.dream.DreamCalendarManager.currentMonthPageIndex(filteredMonthlyCards)
            } else 0
        }
        com.example.dream.HomeCalendarMode.YEARLY -> 0
    }

    val switchCalendarMode: (com.example.dream.HomeCalendarMode, Int?) -> Unit = { nextMode, focusMonthIndex ->
        keyboardController?.hide()
        focusManager.clearFocus()
        selectedSettingCategory = null
        selectedCategoryItem = null
        selectedCustomZikir = null
        selectedSearchCustomZikir = null
        selectedCardForReader = -1
        isAddingCategoryForType = null
        isAddingZikir = false
        currentDestination = AppDestination.HOME
        isOtherScreenScrolling = false
        ElementVisibilityManager.setHomeCalendarMode(context, nextMode)
        val targetIdx = targetFocusPageForMode(nextMode, focusMonthIndex)
        pendingModeScrollTarget = nextMode to targetIdx
    }

    LaunchedEffect(pendingModeScrollTarget, homePageCount, effectiveHomeCardViewMode) {
        val pending = pendingModeScrollTarget ?: return@LaunchedEffect
        val (targetMode, targetIdx) = pending
        if (targetMode != activeHomeCalendarMode) return@LaunchedEffect
        val expectedCount = when (targetMode) {
            com.example.dream.HomeCalendarMode.DAILY -> filteredHomeCards.size
            com.example.dream.HomeCalendarMode.WEEKLY -> filteredWeeklyCards.size
            com.example.dream.HomeCalendarMode.MONTHLY -> filteredMonthlyCards.size
            com.example.dream.HomeCalendarMode.YEARLY -> if (filteredYearlyCard != null) 1 else 0
        }
        if (expectedCount <= 0) {
            pendingModeScrollTarget = null
            return@LaunchedEffect
        }
        val safeIdx = targetIdx.coerceIn(0, (expectedCount - 1).coerceAtLeast(0))
        if (effectiveHomeCardViewMode != "16_9") {
            try { homePagerState.scrollToPage(safeIdx) } catch (_: Exception) {}
        } else {
            try { home169ListState.scrollToItem(safeIdx) } catch (_: Exception) {}
        }
        pendingModeScrollTarget = null
    }

    LaunchedEffect(homePageCount, activeHomeCalendarMode, effectiveHomeCardViewMode) {
        if (!hasScrolledToToday &&
            com.example.dream.DreamCalendarManager.isCalendarSeeded &&
            homePageCount > 0 &&
            searchQuery.isBlank()
        ) {
            val todayIdx = targetFocusPageForMode(activeHomeCalendarMode)
            if (todayIdx > 0 && todayIdx < homePageCount) {
                if (effectiveHomeCardViewMode != "16_9") {
                    try {
                        homePagerState.scrollToPage(todayIdx)
                    } catch (_: Exception) {}
                } else {
                    try {
                        home169ListState.scrollToItem(todayIdx)
                    } catch (_: Exception) {}
                }
            }
            hasScrolledToToday = true
        }
    }

    val isSubPageOpen = selectedCardForReader != -1 ||
            selectedSettingCategory != null ||
            isAddingCategoryForType != null ||
            selectedCategoryItem != null ||
            isAddingZikir ||
            selectedCustomZikir != null ||
            selectedSearchCustomZikir != null

    var isCanvasSearchBarOpen by rememberSaveable { mutableStateOf(false) }
    val isHomeCanvasMode = effectiveHomeCardViewMode == "canvas"

    LaunchedEffect(isHomeCanvasMode, currentDestination) {
        if ((!isHomeCanvasMode || currentDestination != AppDestination.HOME) && isCanvasSearchBarOpen) {
            isCanvasSearchBarOpen = false
        }
    }

    LaunchedEffect(shouldFocusSearch, currentDestination, isSubPageOpen, isCanvasSearchBarOpen, isHomeCanvasMode) {
        if (shouldFocusSearch &&
            !isSubPageOpen &&
            currentDestination != AppDestination.SETTINGS &&
            (!isHomeCanvasMode || currentDestination != AppDestination.HOME || isCanvasSearchBarOpen)
        ) {
            try {
                searchFocusRequester.requestFocus()
                keyboardController?.show()
            } catch (e: Exception) {
                // Ignore gracefully if focus requester is not yet attached
            }
            shouldFocusSearch = false
        }
    }

    val isBottomBarVisible = selectedCardForReader == -1 &&
            isAddingCategoryForType == null &&
            !isAddingZikir &&
            selectedCustomZikir == null &&
            selectedSearchCustomZikir == null

    val isCurrentScreenScrolling by remember(effectiveHomeCardViewMode, selectedCardForReader, isSubPageOpen, searchQuery, currentDestination, isOtherScreenScrolling) {
        derivedStateOf {
            if (isSubPageOpen) {
                false
            } else if (currentDestination == AppDestination.HOME && searchQuery.isBlank()) {
                if (effectiveHomeCardViewMode != "16_9") {
                    try {
                        homePagerState.isScrollInProgress || abs(homePagerState.currentPageOffsetFraction) > 0.005f
                    } catch (e: Exception) {
                        false
                    }
                } else {
                    isOtherScreenScrolling
                }
            } else {
                isOtherScreenScrolling
            }
        }
    }

    val shouldInterceptBack = !isSubPageOpen && (currentDestination != AppDestination.HOME || searchQuery.isNotEmpty() || isCanvasSearchBarOpen)
    BackHandler(enabled = shouldInterceptBack) {
        if (searchQuery.isNotEmpty()) {
            searchQuery = ""
            isCanvasSearchBarOpen = false
        } else if (isCanvasSearchBarOpen) {
            isCanvasSearchBarOpen = false
            keyboardController?.hide()
            focusManager.clearFocus()
        } else if (currentDestination != AppDestination.HOME) {
            currentDestination = AppDestination.HOME
        }
    }

    val activeCardNumber = when {
        selectedCardForReader != -1 -> selectedCardForReader
        currentDestination == AppDestination.HOME &&
            activeHomeCalendarMode == com.example.dream.HomeCalendarMode.DAILY &&
            searchQuery.isBlank() -> {
            if (effectiveHomeCardViewMode != "16_9") {
                filteredHomeCards.getOrNull(homePagerState.currentPage)
            } else {
                filteredHomeCards.getOrNull(home169ListState.firstVisibleItemIndex)
            }
        }
        else -> null
    }
    val isReaderToolsOpenState = ActiveReaderToolsController.isReaderOpen
    val isReaderToolsActiveState = isReaderToolsOpenState &&
        (ActiveReaderToolsController.isToolsFlyoutOpen || ActiveReaderToolsController.activeAdjustmentTool != null)
    val isKeepScreenOnState = ElementVisibilityManager.keepScreenOnDuringReading
    val isEyeFilterActiveState = ReadingFilterManager.isFilterActiveState.value
    val is169ViewModeState = homeCardViewMode == "16_9"

    val activeSideMenuSectionId = when {
        selectedSettingCategory != null && currentDestination == AppDestination.SETTINGS ->
            "set_${selectedSettingCategory!!.id}"
        selectedCategoryItem != null && currentDestination == AppDestination.RECORDS ->
            "pin_cat_${selectedCategoryItem!!.id}"
        selectedCustomZikir != null ->
            "pin_note_${selectedCustomZikir!!.id}"
        selectedSearchCustomZikir != null ->
            "pin_note_${selectedSearchCustomZikir!!.third.id}"
        selectedCardForReader != -1 ->
            "pin_day_$selectedCardForReader"
        currentDestination == AppDestination.HOME ->
            DelailulQuickAccessCatalog.SIDE_TOP_HOME_ID
        currentDestination == AppDestination.RECORDS ->
            DelailulQuickAccessCatalog.SIDE_TOP_RECORDS_ID
        currentDestination == AppDestination.STATS -> "sec_stats"
        currentDestination == AppDestination.HATIM -> "sec_hatim"
        currentDestination == AppDestination.SETTINGS -> "sec_settings"
        else -> null
    }

    val lastReadRev = com.example.ui.components.readerProgressRevision
    val lastReadSession = remember(lastReadRev) {
        com.example.ui.components.loadLastReadSession(context)
    }
    val sideMenuResumeTitle = remember(lastReadSession) {
        if (lastReadSession != null) {
            val pageTag = if (lastReadSession.totalPages > 1) "s.${lastReadSession.currentPage + 1}" else ""
            if (pageTag.isNotEmpty()) {
                "Devam: ${lastReadSession.title} ($pageTag)"
            } else {
                "Devam: ${lastReadSession.title}"
            }
        } else {
            "Kaldığın Yerden Devam Et"
        }
    }

    val quickAccessPrefs = remember(context) { QuickAccessPreferencesManager() }
    val pinnedSideMenuEntries = quickAccessPrefs.pinnedSideMenuItems
    val pinnedSideMenuSectionItems = remember(pinnedSideMenuEntries, activeSideMenuSectionId) {
        pinnedSideMenuEntries.map { it.toSideMenuItem(activeSectionId = activeSideMenuSectionId) }
    }

    val sideMenuTopActions = remember(activeSideMenuSectionId, sideMenuResumeTitle) {
        DelailulQuickAccessCatalog.buildSideMenuTopActionItems(
            activeSectionId = activeSideMenuSectionId,
            resumeTitle = sideMenuResumeTitle
        )
    }
    val catalogSideMenuItems = remember(
        activeCardNumber,
        activeHomeCalendarMode,
        activeSideMenuSectionId,
        isEyeFilterActiveState,
        is169ViewModeState,
        isKeepScreenOnState,
        ZikirDataStore.zikirDataMap.size
    ) {
        DelailulQuickAccessCatalog.buildSideMenuItems(
            activeCardNumber = activeCardNumber,
            activeCalendarMode = activeHomeCalendarMode,
            activeSectionId = activeSideMenuSectionId,
            isEyeFilterActive = isEyeFilterActiveState,
            is169ViewMode = is169ViewModeState,
            isKeepScreenOn = isKeepScreenOnState
        )
    }
    val sideMenuItems = remember(pinnedSideMenuSectionItems, catalogSideMenuItems) {
        pinnedSideMenuSectionItems + catalogSideMenuItems
    }
    val allSideMenuToggleItems = remember(sideMenuTopActions, sideMenuItems) {
        sideMenuTopActions + sideMenuItems
    }
    val catalogSideMenuIds = remember(sideMenuTopActions, catalogSideMenuItems) {
        (sideMenuTopActions + catalogSideMenuItems).map { it.id }
    }

    val quickActions = remember(
        currentDestination,
        isSubPageOpen,
        debouncedSearchQuery,
        isSideMenuExpanded,
        isEyeFilterActiveState,
        is169ViewModeState,
        isReaderToolsOpenState,
        isReaderToolsActiveState,
        isKeepScreenOnState,
        activeCardNumber,
        selectedSettingCategory?.id
    ) {
        DelailulQuickAccessCatalog.buildQuickActions(
            isHomeActive = currentDestination == AppDestination.HOME && !isSubPageOpen && debouncedSearchQuery.isBlank(),
            isRecordsActive = currentDestination == AppDestination.RECORDS && !isSubPageOpen,
            isHatimActive = currentDestination == AppDestination.HATIM && !isSubPageOpen,
            isSearchActive = debouncedSearchQuery.isNotBlank(),
            isSettingsActive = currentDestination == AppDestination.SETTINGS && selectedSettingCategory == null,
            isSideMenuExpanded = isSideMenuExpanded,
            isEyeFilterActive = isEyeFilterActiveState,
            is169ViewMode = is169ViewModeState,
            isReaderOpen = isReaderToolsOpenState,
            isReaderToolsActive = isReaderToolsActiveState,
            isKeepScreenOn = isKeepScreenOnState,
            activeCardNumber = activeCardNumber,
            activeSettingCategoryId = selectedSettingCategory?.id
        )
    }

    remember(quickAccessPrefs, catalogSideMenuIds, quickActions) {
        quickAccessPrefs.load(
            context = context,
            allSideMenuIds = catalogSideMenuIds,
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds,
            defaultHiddenSideMenu = DelailulQuickAccessCatalog.defaultHiddenSideMenuIds
        )
        true
    }

    LaunchedEffect(catalogSideMenuIds, quickActions.size) {
        quickAccessPrefs.load(
            context = context,
            allSideMenuIds = catalogSideMenuIds,
            allQuickActionIds = quickActions.map { it.id },
            defaultQuickSlots = DelailulQuickAccessCatalog.defaultQuickSlotIds,
            defaultHiddenSideMenu = DelailulQuickAccessCatalog.defaultHiddenSideMenuIds
        )
    }

    val navBottomPadding = rememberInvariantNavigationBarBottomDp()
    var isCategoryDetailFullTuval by remember { mutableStateOf(false) }
    var categoryDetailBackdropColor by remember { mutableStateOf<Color?>(null) }
    val isSearchActive = (debouncedSearchQuery.isNotBlank() || (searchQuery.isNotBlank() && unifiedSearchResults.isNotEmpty())) && currentDestination != AppDestination.SETTINGS
    val isInCategoryDetail = (currentDestination == AppDestination.RECORDS || currentDestination == AppDestination.MEMORIZATION) &&
        selectedCategoryItem != null &&
        !isAddingZikir &&
        selectedCustomZikir == null &&
        !isSearchActive

    LaunchedEffect(isInCategoryDetail) {
        if (!isInCategoryDetail) {
            isCategoryDetailFullTuval = false
            categoryDetailBackdropColor = null
        }
    }

    val isHomeFullTuval = currentDestination == AppDestination.HOME &&
        isHomeCanvasMode &&
        homePageCount > 0 &&
        !isSubPageOpen &&
        !isSearchActive &&
        !isCanvasSearchBarOpen
    val isHomeEdgeToEdge = currentDestination == AppDestination.HOME &&
        isHomeCanvasMode &&
        homePageCount > 0 &&
        !isSubPageOpen &&
        !isSearchActive
    val isCanvasEdgeToEdge = isHomeEdgeToEdge || (isInCategoryDetail && isCategoryDetailFullTuval)
    val isLandscapeDeskClock = isLandscape &&
        ElementVisibilityManager.enableLandscapeDeskClock &&
        currentDestination == AppDestination.HOME &&
        !isSubPageOpen &&
        !isSearchActive &&
        !isCanvasSearchBarOpen &&
        homePageCount > 0
    val effectiveBottomBarVisible = isBottomBarVisible && !isLandscapeDeskClock
    val showTopBar = !isSubPageOpen && !isHomeFullTuval && !isLandscapeDeskClock
    val bottomNavOverlayHeight = if (effectiveBottomBarVisible) {
        ElementVisibilityManager.navBarHeightDp.dp +
            if (ElementVisibilityManager.navBarShape == "floating") 8.dp else 0.dp
    } else {
        0.dp
    }

    val homeActivityView = LocalView.current
    val currentHomePageIdx = homePagerState.currentPage.coerceIn(0, (homePageCount - 1).coerceAtLeast(0))
    val currentHomeCardColor = getCardBackgroundColor(
        index = currentHomePageIdx,
        isMixedColors = isMixedColors,
        cardColorId = selectedCardColorId
    )
    val currentHomeCardNum = if (activeHomeCalendarMode == com.example.dream.HomeCalendarMode.DAILY) {
        filteredHomeCards.getOrNull(currentHomePageIdx)
    } else null
    val currentHomeHasCover = ElementVisibilityManager.showCustomCoverImages &&
        currentHomeCardNum != null &&
        ZikirDataStore.getData(currentHomeCardNum).coverImageUri != null
    val effectiveHomePageColor = if (currentHomeHasCover) Color(0xFF18202C) else currentHomeCardColor
    val homePageOffset = homePagerState.currentPageOffsetFraction
    val neighborHomeIdx = if (homePageOffset >= 0f) {
        (currentHomePageIdx + 1).coerceAtMost((homePageCount - 1).coerceAtLeast(0))
    } else {
        (currentHomePageIdx - 1).coerceAtLeast(0)
    }
    val neighborHomeCardNum = if (activeHomeCalendarMode == com.example.dream.HomeCalendarMode.DAILY) {
        filteredHomeCards.getOrNull(neighborHomeIdx)
    } else null
    val neighborHomeHasCover = ElementVisibilityManager.showCustomCoverImages &&
        neighborHomeCardNum != null &&
        ZikirDataStore.getData(neighborHomeCardNum).coverImageUri != null
    val neighborHomeColor = if (neighborHomeHasCover) {
        Color(0xFF18202C)
    } else {
        getCardBackgroundColor(
            index = neighborHomeIdx,
            isMixedColors = isMixedColors,
            cardColorId = selectedCardColorId
        )
    }
    val interpolatedHomeBackdropColor = androidx.compose.ui.graphics.lerp(
        effectiveHomePageColor,
        neighborHomeColor,
        abs(homePageOffset).coerceIn(0f, 1f)
    )
    val bottomNavBackdropColor = when {
        isHomeEdgeToEdge -> interpolatedHomeBackdropColor
        isInCategoryDetail && isCategoryDetailFullTuval && categoryDetailBackdropColor != null ->
            categoryDetailBackdropColor!!
        else -> com.example.ui.theme.PureWhite
    }
    DisposableEffect(isHomeFullTuval, isLandscapeDeskClock, currentHomeCardColor) {
        if (isHomeFullTuval && !isLandscapeDeskClock) {
            val window = (context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, homeActivityView)
                controller.isAppearanceLightStatusBars = currentHomeCardColor.luminance() > 0.60f
            }
        }
        onDispose {}
    }

    val deskClockBgColor = if (ElementVisibilityManager.deskClockBackgroundTheme == "beyaz") {
        Color.White
    } else {
        Color.Black
    }

    // Kök Box: Scaffold yerine tam ekran katmanlı yerleşim
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isLandscapeDeskClock) deskClockBgColor else MaterialTheme.colorScheme.background)
    ) {
        androidx.compose.runtime.CompositionLocalProvider(
            com.example.ui.components.LocalBottomNavOverlayHeight provides bottomNavOverlayHeight
        ) {
            Box(
                modifier = Modifier.fillMaxSize()
            ) {
            if (selectedCardForReader != -1) {
                val prevCoreCard = if (selectedCardForReader > 1) selectedCardForReader - 1 else null
                val maxCoreCard = maxOf(ZikirDataStore.CORE_CARD_COUNT, filteredHomeCards.maxOrNull() ?: 0)
                val nextCoreCard = if (selectedCardForReader in 1 until maxCoreCard) {
                    selectedCardForReader + 1
                } else null
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.theme.LocalTurkishFontFamily provides currentTurkishFont
                ) {
                    androidx.compose.runtime.key(selectedCardForReader, readerOpenNonce) {
                        ReaderScreen(
                            cardNumber = selectedCardForReader,
                            themeColor = currentThemeColor,
                            isActivityScrolling = isActivityScrolling,
                            openAtFirstPage = readerTransitionLanding == 1,
                            openAtLastPage = readerTransitionLanding == 2,
                            openAtMode = readerOpenModeOverrideKey?.let { com.example.ui.components.ReaderContentMode.fromKey(it) },
                            openAtPage = readerOpenPageOverride.takeIf { it >= 0 },
                            openAtBookmark = readerOpenBookmark,
                            onNextSection = nextCoreCard?.let { nextCard ->
                                {
                                    readerTransitionLanding = 1
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    selectedCardForReader = nextCard
                                    coroutineScope.launch {
                                        val targetIdx = targetPageForCardInActiveMode(nextCard)
                                        if (effectiveHomeCardViewMode != "16_9") {
                                            try { homePagerState.scrollToPage(targetIdx) } catch (_: Exception) {}
                                        } else {
                                            try { home169ListState.scrollToItem(targetIdx) } catch (_: Exception) {}
                                        }
                                    }
                                }
                            },
                            onPreviousSection = prevCoreCard?.let { prevCard ->
                                {
                                    readerTransitionLanding = 2
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    selectedCardForReader = prevCard
                                    coroutineScope.launch {
                                        val targetIdx = targetPageForCardInActiveMode(prevCard)
                                        if (effectiveHomeCardViewMode != "16_9") {
                                            try { homePagerState.scrollToPage(targetIdx) } catch (_: Exception) {}
                                        } else {
                                            try { home169ListState.scrollToItem(targetIdx) } catch (_: Exception) {}
                                        }
                                    }
                                }
                            },
                            onBack = {
                                readerTransitionLanding = 0
                                readerOpenModeOverrideKey = null
                                readerOpenPageOverride = -1
                                readerOpenBookmark = false
                                selectedCardForReader = -1
                            }
                        )
                    }
                }
            } else if (selectedSearchCustomZikir != null) {
                val (catType, catId, zikirItem) = selectedSearchCustomZikir!!
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.theme.LocalTurkishFontFamily provides currentTurkishFont
                ) {
                    androidx.compose.runtime.key(zikirItem.id, readerOpenNonce) {
                        ReaderScreen(
                            zikir = zikirItem,
                            themeColor = currentThemeColor,
                            isActivityScrolling = isActivityScrolling,
                            openAtMode = readerOpenModeOverrideKey?.let { com.example.ui.components.ReaderContentMode.fromKey(it) },
                            openAtPage = readerOpenPageOverride.takeIf { it >= 0 },
                            openAtBookmark = readerOpenBookmark,
                            onEditZikir = { updated ->
                                CategoryDataStore.updateZikirAcrossAllCategories(updated)
                                selectedSearchCustomZikir = Triple(catType, catId, updated)
                            },
                            onDeleteZikir = { id ->
                                CategoryDataStore.deleteZikirFromCategory(catType, catId, id)
                                readerOpenModeOverrideKey = null
                                readerOpenPageOverride = -1
                                readerOpenBookmark = false
                                selectedSearchCustomZikir = null
                            },
                            onBack = {
                                readerOpenModeOverrideKey = null
                                readerOpenPageOverride = -1
                                readerOpenBookmark = false
                                selectedSearchCustomZikir = null
                            }
                        )
                    }
                }
            } else if (selectedCustomZikir != null) {
                val catType = if (currentDestination == AppDestination.MEMORIZATION) "memorization" else "records"
                val categoryZikirs = selectedCategoryItem?.zikirs.orEmpty()
                val currentZikirIndex = categoryZikirs.indexOfFirst { it.id == selectedCustomZikir?.id }
                val prevCategoryZikir = if (currentZikirIndex > 0) {
                    categoryZikirs[currentZikirIndex - 1]
                } else null
                val nextCategoryZikir = if (currentZikirIndex in 0 until categoryZikirs.lastIndex) {
                    categoryZikirs[currentZikirIndex + 1]
                } else null
                androidx.compose.runtime.CompositionLocalProvider(
                    com.example.ui.theme.LocalTurkishFontFamily provides currentTurkishFont
                ) {
                    androidx.compose.runtime.key(selectedCustomZikir!!.id, readerOpenNonce) {
                        ReaderScreen(
                            zikir = selectedCustomZikir!!,
                            themeColor = currentThemeColor,
                            isActivityScrolling = isActivityScrolling,
                            openAtFirstPage = readerTransitionLanding == 1,
                            openAtLastPage = readerTransitionLanding == 2,
                            openAtMode = readerOpenModeOverrideKey?.let { com.example.ui.components.ReaderContentMode.fromKey(it) },
                            openAtPage = readerOpenPageOverride.takeIf { it >= 0 },
                            openAtBookmark = readerOpenBookmark,
                            onEditZikir = { updated ->
                                CategoryDataStore.updateZikirAcrossAllCategories(updated)
                                selectedCategoryItem?.let { cat ->
                                    selectedCategoryItem = CategoryDataStore.findCategoryById(catType, cat.id)
                                }
                                selectedCustomZikir = updated
                            },
                            onDeleteZikir = { id ->
                                selectedCategoryItem?.let { cat ->
                                    CategoryDataStore.deleteZikirFromCategory(catType, cat.id, id)
                                    selectedCategoryItem = CategoryDataStore.findCategoryById(catType, cat.id)
                                }
                                readerTransitionLanding = 0
                                readerOpenModeOverrideKey = null
                                readerOpenPageOverride = -1
                                readerOpenBookmark = false
                                selectedCustomZikir = null
                            },
                            onNextSection = nextCategoryZikir?.let { nextZikir ->
                                {
                                    readerTransitionLanding = 1
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    selectedCustomZikir = nextZikir
                                }
                            },
                            onPreviousSection = prevCategoryZikir?.let { prevZikir ->
                                {
                                    readerTransitionLanding = 2
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    selectedCustomZikir = prevZikir
                                }
                            },
                            onBack = {
                                readerTransitionLanding = 0
                                readerOpenModeOverrideKey = null
                                readerOpenPageOverride = -1
                                readerOpenBookmark = false
                                selectedCustomZikir = null
                            }
                        )
                    }
                }
            } else {
                // Main content area
                Box(modifier = Modifier.fillMaxSize()) {
                    if (isSearchActive) {
                        val activeCardViewMode = when (currentDestination) {
                            AppDestination.HOME -> homeCardViewMode
                            AppDestination.RECORDS -> recordsCardViewMode
                            AppDestination.MEMORIZATION -> memorizationCardViewMode
                            else -> "full"
                        }
                        androidx.compose.runtime.CompositionLocalProvider(
                            com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont
                        ) {
                            UnifiedSearchResultsScreen(
                                searchResults = unifiedSearchResults,
                                searchQuery = debouncedSearchQuery.ifBlank { searchQuery },
                                cardViewMode = activeCardViewMode,
                                fullCardStyle = fullCardStyle,
                                cardColorId = selectedCardColorId,
                                isMixedColors = isMixedColors,
                                themeColor = currentThemeColor,
                                isLoading = isSearchCalculating || (searchQuery.isNotBlank() && debouncedSearchQuery != searchQuery),
                                onCoreEsmaClick = { cardNumber ->
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    readerTransitionLanding = 0
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    readerOpenNonce++
                                    selectedCardForReader = cardNumber
                                },
                                onCustomZikirClick = { categoryType, category, zikir ->
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    readerTransitionLanding = 0
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    readerOpenNonce++
                                    selectedSearchCustomZikir = Triple(categoryType, category.id, zikir)
                                },
                                onCoreEsmaResumeClick = { cardNumber, progress ->
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    readerTransitionLanding = 0
                                    readerOpenModeOverrideKey = progress.mode.storageKey
                                    readerOpenPageOverride = progress.currentPage
                                    readerOpenBookmark = true
                                    readerOpenNonce++
                                    selectedCardForReader = cardNumber
                                },
                                onCustomZikirResumeClick = { categoryType, category, zikir, progress ->
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    readerTransitionLanding = 0
                                    readerOpenModeOverrideKey = progress.mode.storageKey
                                    readerOpenPageOverride = progress.currentPage
                                    readerOpenBookmark = true
                                    readerOpenNonce++
                                    selectedSearchCustomZikir = Triple(categoryType, category.id, zikir)
                                },
                                onSuggestionClick = { suggestion ->
                                    searchQuery = suggestion
                                },
                                onClearSearch = {
                                    searchQuery = ""
                                    isCanvasSearchBarOpen = false
                                    focusManager.clearFocus()
                                    keyboardController?.hide()
                                },
                                onScrollStateChange = { isOtherScreenScrolling = it }
                            )
                        }
                    } else {
                        when (currentDestination) {
                            AppDestination.HOME -> {
                                androidx.compose.runtime.CompositionLocalProvider(
                                    com.example.ui.theme.LocalTurkishFontFamily provides currentTurkishFont
                                ) {
                                    if (isLandscapeDeskClock) {
                                        val deskDensity = LocalDensity.current
                                        val deskHaptic = LocalHapticFeedback.current
                                        var clockSwipeDirection by remember { mutableIntStateOf(1) }
                                        var clockModeBadgeTrigger by remember { mutableIntStateOf(0) }
                                        var clockColorBadgeTrigger by remember { mutableIntStateOf(0) }
                                        var showClockModeBadge by remember { mutableStateOf(false) }
                                        var showClockColorBadge by remember { mutableStateOf(false) }

                                        LaunchedEffect(clockModeBadgeTrigger) {
                                            if (clockModeBadgeTrigger > 0) {
                                                showClockModeBadge = true
                                                delay(1600)
                                                showClockModeBadge = false
                                            }
                                        }
                                        LaunchedEffect(clockColorBadgeTrigger) {
                                            if (clockColorBadgeTrigger > 0) {
                                                showClockColorBadge = true
                                                delay(1600)
                                                showClockColorBadge = false
                                            }
                                        }

                                        val showSeconds = ElementVisibilityManager.showDeskClockSeconds
                                        var deskNowTime by remember { mutableStateOf(LocalTime.now()) }
                                        var deskTodayDate by remember { mutableStateOf(LocalDate.now()) }
                                        LaunchedEffect(showSeconds) {
                                            while (true) {
                                                val now = LocalTime.now()
                                                deskNowTime = now
                                                val today = LocalDate.now()
                                                if (today != deskTodayDate) {
                                                    deskTodayDate = today
                                                }
                                                val waitMs = if (showSeconds) {
                                                    (1000L - (now.nano / 1_000_000L)).coerceIn(100L, 1000L)
                                                } else {
                                                    ((60 - now.second) * 1000L - (now.nano / 1_000_000L)).coerceIn(500L, 60_000L)
                                                }
                                                delay(waitMs)
                                            }
                                        }

                                        val timeFormatter = remember(showSeconds) {
                                            DateTimeFormatter.ofPattern(
                                                if (showSeconds) "HH:mm:ss" else "HH:mm",
                                                Locale.US
                                            )
                                        }
                                        val formattedDeskTime = remember(deskNowTime, timeFormatter) {
                                            deskNowTime.format(timeFormatter)
                                        }
                                        val todayCardNum = remember(deskTodayDate) {
                                            DreamCalendarManager.todayCardNumber(deskTodayDate)
                                        }
                                        val todayMeta = remember(todayCardNum, deskTodayDate) {
                                            DreamCalendarManager.getCardMeta(
                                                cardNumber = todayCardNum,
                                                year = deskTodayDate.year,
                                                today = deskTodayDate
                                            )
                                        }
                                        val totalDaysInYear = remember(deskTodayDate) {
                                            DreamCalendarManager.daysInYear(deskTodayDate.year)
                                        }
                                        val lunarSnapshot = remember(deskTodayDate) {
                                            LunarPhaseCalculator.forDate(deskTodayDate)
                                        }
                                        val formattedGregDate = if (todayMeta != null) {
                                            "${todayMeta.dayOfMonth} ${todayMeta.monthName} ${todayMeta.date.year}"
                                        } else {
                                            deskTodayDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy", Locale("tr")))
                                        }
                                        val weekdayAndYearDay = if (todayMeta != null) {
                                            "${todayMeta.weekdayName} • Yılın ${todayMeta.cardNumber} / $totalDaysInYear. Günü"
                                        } else {
                                            "${todayCardNum} / $totalDaysInYear. Gün"
                                        }
                                        val hasTodayDream = remember(todayCardNum, ZikirDataStore.zikirDataMap.size) {
                                            val todayData = ZikirDataStore.zikirDataMap[todayCardNum]
                                            todayData != null && DreamCalendarManager.hasRecordedDream(todayData)
                                        }
                                        val dayProgress = remember(deskNowTime) {
                                            (deskNowTime.toSecondOfDay() / 86400f).coerceIn(0f, 1f)
                                        }

                                        val deskClockSwipeModifier = Modifier
                                            .fillMaxSize()
                                            .pointerInput(Unit) {
                                                val thresholdPx = with(deskDensity) { 22.dp.toPx() }
                                                var totalDragX = 0f
                                                var totalDragY = 0f
                                                var switchedInGesture = false
                                                detectDragGestures(
                                                    onDragStart = {
                                                        totalDragX = 0f
                                                        totalDragY = 0f
                                                        switchedInGesture = false
                                                    },
                                                    onDragEnd = {
                                                        totalDragX = 0f
                                                        totalDragY = 0f
                                                        switchedInGesture = false
                                                    },
                                                    onDragCancel = {
                                                        totalDragX = 0f
                                                        totalDragY = 0f
                                                        switchedInGesture = false
                                                    },
                                                    onDrag = { change, dragAmount ->
                                                        change.consume()
                                                        totalDragX += dragAmount.x
                                                        totalDragY += dragAmount.y
                                                        if (!switchedInGesture) {
                                                            val absX = abs(totalDragX)
                                                            val absY = abs(totalDragY)
                                                            if (absY >= thresholdPx && absY >= absX) {
                                                                switchedInGesture = true
                                                                if (totalDragY < 0f) {
                                                                    clockSwipeDirection = 1
                                                                    val next = DeskClockStyle.next(ElementVisibilityManager.deskClockStyle)
                                                                    ElementVisibilityManager.setDeskClockStyle(context, next.id)
                                                                } else {
                                                                    clockSwipeDirection = -1
                                                                    val prev = DeskClockStyle.previous(ElementVisibilityManager.deskClockStyle)
                                                                    ElementVisibilityManager.setDeskClockStyle(context, prev.id)
                                                                }
                                                                deskHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                clockModeBadgeTrigger++
                                                            } else if (absX >= thresholdPx && absX > absY) {
                                                                switchedInGesture = true
                                                                val isWhiteBg = ElementVisibilityManager.deskClockBackgroundTheme == "beyaz"
                                                                val step = if (totalDragX < 0f) 1 else -1
                                                                val nextColorId = ClockColorPalettes.stepDeskClockColor(
                                                                    currentId = ElementVisibilityManager.deskClockTextColorId,
                                                                    step = step,
                                                                    isWhiteBackground = isWhiteBg
                                                                )
                                                                ElementVisibilityManager.setDeskClockTextColorId(context, nextColorId)
                                                                deskHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                                clockColorBadgeTrigger++
                                                            }
                                                        }
                                                    }
                                                )
                                            }
                                            .testTag("landscape_desk_clock_swipe_area")

                                        LandscapeDeskClockScreen(
                                            appTitle = appTitle,
                                            formattedCurrentTime = formattedDeskTime,
                                            formattedGregorianDate = formattedGregDate,
                                            weekdayAndYearDay = weekdayAndYearDay,
                                            lunarPhaseLabel = "${lunarSnapshot.phaseName} • %${lunarSnapshot.illuminationPercent}",
                                            hasTodayDream = hasTodayDream,
                                            dayProgress = dayProgress,
                                            activeClockStyle = DeskClockStyle.fromId(ElementVisibilityManager.deskClockStyle),
                                            showSeconds = showSeconds,
                                            clockSwipeDirection = clockSwipeDirection,
                                            showClockModeBadge = showClockModeBadge,
                                            showClockColorBadge = showClockColorBadge,
                                            clockSwipeModifier = deskClockSwipeModifier,
                                            isImmersiveActive = true,
                                            onToggleSeconds = {
                                                ElementVisibilityManager.setDeskClockSecondsVisible(context, !showSeconds)
                                                deskHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            onToggleBackgroundTheme = {
                                                val nextTheme = if (ElementVisibilityManager.deskClockBackgroundTheme == "beyaz") "siyah" else "beyaz"
                                                ElementVisibilityManager.setDeskClockBackgroundTheme(context, nextTheme)
                                                deskHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            },
                                            onOpenTodayCard = {
                                                if (todayCardNum in filteredHomeCards) {
                                                    readerTransitionLanding = 0
                                                    readerOpenModeOverrideKey = null
                                                    readerOpenPageOverride = -1
                                                    readerOpenBookmark = false
                                                    readerOpenNonce++
                                                    selectedCardForReader = todayCardNum
                                                }
                                            }
                                        )
                                    } else {
                                        HomeScreen(
                                            pagerState = homePagerState,
                                            listState = home169ListState,
                                            filteredHomeCards = filteredHomeCards,
                                            cardColorId = selectedCardColorId,
                                            isMixedColors = isMixedColors,
                                            cardViewMode = effectiveHomeCardViewMode,
                                            fullCardStyle = fullCardStyle,
                                            themeColor = currentThemeColor,
                                            searchQuery = searchQuery,
                                            bottomOverlayPadding = bottomNavOverlayHeight,
                                            calendarMode = activeHomeCalendarMode,
                                            weeklyCards = filteredWeeklyCards,
                                            monthlyCards = filteredMonthlyCards,
                                            yearlyCard = filteredYearlyCard,
                                            onSwitchCalendarMode = switchCalendarMode,
                                            onQuickSearchExample = { searchQuery = it },
                                            onScrollStateChange = { isOtherScreenScrolling = it },
                                            onCardClick = { cardId ->
                                                isCanvasSearchBarOpen = false
                                                if (isSideMenuExpanded) {
                                                    isSideMenuExpanded = false
                                                } else {
                                                    readerTransitionLanding = 0
                                                    readerOpenModeOverrideKey = null
                                                    readerOpenPageOverride = -1
                                                    readerOpenBookmark = false
                                                    readerOpenNonce++
                                                    selectedCardForReader = cardId
                                                }
                                            },
                                            onResumeBadgeClick = { cardId, progress ->
                                                isCanvasSearchBarOpen = false
                                                if (isSideMenuExpanded) {
                                                    isSideMenuExpanded = false
                                                } else {
                                                    readerTransitionLanding = 0
                                                    readerOpenModeOverrideKey = progress.mode.storageKey
                                                    readerOpenPageOverride = progress.currentPage
                                                    readerOpenBookmark = true
                                                    readerOpenNonce++
                                                    selectedCardForReader = cardId
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                    AppDestination.RECORDS -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            when {
                                isAddingZikir && selectedCategoryItem != null -> {
                                    androidx.compose.runtime.CompositionLocalProvider(
                                        com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont
                                    ) {
                                        EditZikirScreen(
                                            themeColor = currentThemeColor,
                                            onSaveZikir = { zikir ->
                                                val catId = selectedCategoryItem!!.id
                                                CategoryDataStore.addZikirToCategory("records", catId, zikir)
                                                selectedCategoryItem = CategoryDataStore.findCategoryById("records", catId)
                                                isAddingZikir = false
                                            },
                                            onBack = { isAddingZikir = false }
                                        )
                                    }
                                }
                                selectedCategoryItem != null -> {
                                    androidx.compose.runtime.CompositionLocalProvider(
                                        com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont
                                    ) {
                                        CategoryDetailScreen(
                                            category = selectedCategoryItem!!,
                                            categoryType = "records",
                                            themeColor = currentThemeColor,
                                            cardColorId = selectedCardColorId,
                                            isMixedColors = isMixedColors,
                                            cardViewMode = recordsCardViewMode,
                                            fullCardStyle = fullCardStyle,
                                            searchQuery = searchQuery,
                                            bottomOverlayPadding = bottomNavOverlayHeight,
                                            scrollToTopTrigger = recordsDetailScrollToTopTrigger,
                                            shouldFocusSearch = shouldFocusSearch,
                                            onSearchFocused = { shouldFocusSearch = false },
                                            onAddZikirClick = { isAddingZikir = true },
                                            onZikirClick = { zikir ->
                                                readerTransitionLanding = 0
                                                readerOpenModeOverrideKey = null
                                                readerOpenPageOverride = -1
                                                readerOpenBookmark = false
                                                readerOpenNonce++
                                                selectedCustomZikir = zikir
                                            },
                                            onZikirResumeClick = { zikir, progress ->
                                                readerTransitionLanding = 0
                                                readerOpenModeOverrideKey = progress.mode.storageKey
                                                readerOpenPageOverride = progress.currentPage
                                                readerOpenBookmark = true
                                                readerOpenNonce++
                                                selectedCustomZikir = zikir
                                            },
                                            onCoreEsmaClick = { cardNumber ->
                                                readerTransitionLanding = 0
                                                readerOpenModeOverrideKey = null
                                                readerOpenPageOverride = -1
                                                readerOpenBookmark = false
                                                readerOpenNonce++
                                                selectedCardForReader = cardNumber
                                            },
                                            onCategoryUpdated = { updated -> selectedCategoryItem = updated },
                                            onCategoryDeleted = {
                                                selectedCategoryItem?.let { CategoryNavigationStore.clearSelectedSubCategory(it.id) }
                                                selectedCategoryItem = null
                                            },
                                            onBack = {
                                                selectedCategoryItem?.let { CategoryNavigationStore.clearSelectedSubCategory(it.id) }
                                                selectedCategoryItem = null
                                            },
                                            onScrollStateChange = { isOtherScreenScrolling = it },
                                            onFullTuvalActiveChange = { isCategoryDetailFullTuval = it },
                                            onFullTuvalBackdropColorChange = { categoryDetailBackdropColor = it }
                                        )
                                    }
                                }
                                isAddingCategoryForType == "records" -> {
                                    androidx.compose.runtime.CompositionLocalProvider(
                                        com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont
                                    ) {
                                        AddCategoryScreen(
                                            categoryType = "records",
                                            themeColor = currentThemeColor,
                                            onCategorySaved = { isAddingCategoryForType = null },
                                            onBack = { isAddingCategoryForType = null }
                                        )
                                    }
                                }
                                else -> {
                                    CategoryListScreen(
                                        categoryType = "records",
                                        headingTitle = "Özel Notlar kategorileri",
                                        themeColor = currentThemeColor,
                                        cardColorId = selectedCardColorId,
                                        isMixedColors = isMixedColors,
                                        cardViewMode = recordsCardViewMode,
                                        searchQuery = searchQuery,
                                        listState = recordsCategoryListState,
                                        onCategoryClick = { category ->
                                            CategoryNavigationStore.clearSelectedSubCategory(category.id)
                                            selectedCategoryItem = category
                                        },
                                        onAddCategoryClick = { isAddingCategoryForType = "records" },
                                        onScrollStateChange = { isOtherScreenScrolling = it }
                                    )
                                }
                            }
                        }
                    }
                    AppDestination.STATS -> {
                        androidx.compose.runtime.CompositionLocalProvider(
                            com.example.ui.theme.LocalTurkishFontFamily provides baseTurkishFont
                        ) {
                            com.example.ui.screens.DreamStatsAndSymbolsScreen(
                                themeColor = currentThemeColor,
                                searchQuery = searchQuery,
                                listState = statsListState,
                                onScrollStateChange = { isOtherScreenScrolling = it },
                                onQuickSearchExample = { searchQuery = it }
                            )
                        }
                    }
                    AppDestination.HATIM -> {
                        androidx.compose.runtime.CompositionLocalProvider(
                            com.example.ui.theme.LocalTurkishFontFamily provides currentTurkishFont
                        ) {
                            com.example.ui.screens.HatimTrackerScreen(
                                themeColor = currentThemeColor,
                                embeddedInMainNav = true,
                                listState = hatimListState,
                                onScrollStateChange = { isOtherScreenScrolling = it },
                                onOpenCard = { cardNum ->
                                    readerTransitionLanding = 0
                                    readerOpenModeOverrideKey = null
                                    readerOpenPageOverride = -1
                                    readerOpenBookmark = false
                                    readerOpenNonce++
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                    selectedSettingCategory = null
                                    isAddingCategoryForType = null
                                    isAddingZikir = false
                                    selectedCustomZikir = null
                                    selectedSearchCustomZikir = null
                                    selectedCardForReader = cardNum
                                    coroutineScope.launch {
                                        val targetIdx = targetPageForCardInActiveMode(cardNum)
                                        if (effectiveHomeCardViewMode != "16_9") {
                                            try { homePagerState.scrollToPage(targetIdx) } catch (_: Exception) {}
                                        } else {
                                            try { home169ListState.scrollToItem(targetIdx) } catch (_: Exception) {}
                                        }
                                    }
                                }
                            )
                        }
                    }
                    AppDestination.SETTINGS -> {
                        if (selectedSettingCategory != null) {
                            SettingDetailScreen(
                                category = selectedSettingCategory!!,
                                selectedThemeColorId = selectedThemeColorId,
                                onThemeColorSelected = onThemeColorChange,
                                selectedCardColorId = selectedCardColorId,
                                onCardColorSelected = onCardColorChange,
                                isMixedColors = isMixedColors,
                                onMixedColorsChange = onMixedColorsChange,
                                selectedArabicFontId = selectedArabicFontId,
                                onArabicFontSelected = onArabicFontChange,
                                selectedTurkishFontId = selectedTurkishFontId,
                                onTurkishFontSelected = onTurkishFontChange,
                                homeCardViewMode = homeCardViewMode,
                                onHomeCardViewModeChange = onHomeCardViewModeChange,
                                recordsCardViewMode = recordsCardViewMode,
                                onRecordsCardViewModeChange = onRecordsCardViewModeChange,
                                memorizationCardViewMode = memorizationCardViewMode,
                                onMemorizationCardViewModeChange = onMemorizationCardViewModeChange,
                                fullCardStyle = fullCardStyle,
                                onFullCardStyleChange = onFullCardStyleChange,
                                appTitle = appTitle,
                                onAppTitleChange = onAppTitleChange,
                                quickAccessPrefs = quickAccessPrefs,
                                allSideMenuItems = allSideMenuToggleItems,
                                allQuickActions = quickActions,
                                onOpenActionPicker = { slotIdx ->
                                    pickerSlotIndex = slotIdx
                                    isActionPickerOpen = true
                                },
                                onOpenSideMenuPinPicker = {
                                    isSideMenuPinPickerOpen = true
                                },
                                onBack = {
                                    selectedSettingCategory = null
                                },
                                onScrollStateChange = { isOtherScreenScrolling = it }
                            )
                        } else {
                            SettingsScreen(
                                onCategoryClick = { category ->
                                    selectedSettingCategory = category
                                },
                                cardColorId = selectedCardColorId,
                                isMixedColors = isMixedColors,
                                listState = settingsListState,
                                onScrollStateChange = { isOtherScreenScrolling = it }
                            )
                        }
                    }
                    else -> {
                        EmptyScreen(
                            screenName = currentDestination.title,
                            onScrollStateChange = { isOtherScreenScrolling = it }
                        )
                    }
                }
            }
        }
    }

                // Top Bar overlaid on top so cards/screens flow underneath smoothly
                // and trigger the dynamic top shadow gradient + white text/search effect on scroll.
                // Keep AppTopBar mounted in Box to prevent tearing down the view hierarchy while IME hide animation runs.
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(100f)
                        .then(
                            if (!showTopBar) {
                                Modifier
                                    .height(0.dp)
                                    .clipToBounds()
                                    .graphicsLayer { alpha = 0f }
                            } else {
                                Modifier.wrapContentHeight()
                            }
                        )
                ) {
                    val currentTopBarTitle = if (currentDestination == AppDestination.HOME) {
                        if (appTitle.isNotBlank()) appTitle else AppDestination.HOME.title
                    } else {
                        currentDestination.title
                    }
                    AppTopBar(
                        title = currentTopBarTitle,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        isScrolling = isCurrentScreenScrolling,
                        themeColor = currentThemeColor,
                        focusRequester = searchFocusRequester,
                        showSearch = currentDestination != AppDestination.SETTINGS,
                        manageStatusBar = showTopBar,
                        screenKey = Pair(currentDestination, debouncedSearchQuery.isNotBlank())
                    )
                }
        }
        }

        // Alt Navigasyon Barı: En altta, tuvalin üzerine biner; gizlendiğinde tuval hiç oynamaz
        AnimatedVisibility(
            visible = effectiveBottomBarVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .zIndex(150f)
        ) {
            AppBottomNavigationBar(
                currentDestination = currentDestination,
                activeColor = currentThemeColor,
                backdropColor = bottomNavBackdropColor,
                onDestinationSelected = { destination ->
                    if (destination == currentDestination) {
                        when (destination) {
                            AppDestination.HOME -> {
                                isCanvasSearchBarOpen = false
                                if (searchQuery.isNotBlank()) {
                                    searchQuery = ""
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                                val homeTargetIdx = if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
                                    filteredHomeCards.indexOf(com.example.dream.DreamCalendarManager.todayCardNumber()).coerceAtLeast(0)
                                } else 0
                                coroutineScope.launch {
                                    if (effectiveHomeCardViewMode != "16_9") {
                                        try {
                                            homePagerState.animateScrollToPage(homeTargetIdx)
                                        } catch (e: Exception) {
                                            homePagerState.scrollToPage(homeTargetIdx)
                                        }
                                    } else {
                                        try {
                                            home169ListState.animateScrollToItem(homeTargetIdx)
                                        } catch (e: Exception) {
                                            home169ListState.scrollToItem(homeTargetIdx)
                                        }
                                    }
                                    isOtherScreenScrolling = false
                                }
                            }
                            AppDestination.RECORDS -> {
                                if (searchQuery.isNotBlank()) {
                                    searchQuery = ""
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                                val wasInsideSubPage = selectedCategoryItem != null || selectedCustomZikir != null || isAddingZikir || isAddingCategoryForType != null
                                CategoryNavigationStore.clearAllSelectedSubCategories()
                                selectedCategoryItem = null
                                selectedCustomZikir = null
                                isAddingZikir = false
                                isAddingCategoryForType = null
                                coroutineScope.launch {
                                    try {
                                        if (!wasInsideSubPage && recordsCategoryListState.firstVisibleItemIndex > 6) {
                                            recordsCategoryListState.scrollToItem(3)
                                        }
                                        recordsCategoryListState.animateScrollToItem(0)
                                    } catch (e: Exception) {
                                        recordsCategoryListState.scrollToItem(0)
                                    }
                                    isOtherScreenScrolling = false
                                }
                            }
                            AppDestination.STATS -> {
                                if (searchQuery.isNotBlank()) {
                                    searchQuery = ""
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                                coroutineScope.launch {
                                    try {
                                        if (statsListState.firstVisibleItemIndex > 6) {
                                            statsListState.scrollToItem(3)
                                        }
                                        statsListState.animateScrollToItem(0)
                                    } catch (e: Exception) {
                                        statsListState.scrollToItem(0)
                                    }
                                    isOtherScreenScrolling = false
                                }
                            }
                            AppDestination.HATIM -> {
                                if (searchQuery.isNotBlank()) {
                                    searchQuery = ""
                                    keyboardController?.hide()
                                    focusManager.clearFocus()
                                }
                                coroutineScope.launch {
                                    try {
                                        if (hatimListState.firstVisibleItemIndex > 6) {
                                            hatimListState.scrollToItem(3)
                                        }
                                        hatimListState.animateScrollToItem(0)
                                    } catch (e: Exception) {
                                        hatimListState.scrollToItem(0)
                                    }
                                    isOtherScreenScrolling = false
                                }
                            }
                            AppDestination.SETTINGS -> {
                                if (selectedSettingCategory != null) {
                                    selectedSettingCategory = null
                                    isOtherScreenScrolling = false
                                } else {
                                    coroutineScope.launch {
                                        try {
                                            if (settingsListState.firstVisibleItemIndex > 6) {
                                                settingsListState.scrollToItem(3)
                                            }
                                            settingsListState.animateScrollToItem(0)
                                        } catch (e: Exception) {
                                            settingsListState.scrollToItem(0)
                                        }
                                        isOtherScreenScrolling = false
                                    }
                                }
                            }
                            else -> {}
                        }
                    } else {
                        currentDestination = destination
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        CategoryNavigationStore.clearAllSelectedSubCategories()
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        selectedCategoryItem = null
                        isAddingZikir = false
                        selectedCustomZikir = null
                        isOtherScreenScrolling = false
                    }
                },
                onSearchClick = {
                    if (currentDestination == AppDestination.SETTINGS) {
                        currentDestination = AppDestination.HOME
                    }
                    if (isHomeCanvasMode && currentDestination == AppDestination.HOME) {
                        isCanvasSearchBarOpen = true
                    }
                    selectedSettingCategory = null
                    isAddingCategoryForType = null
                    isAddingZikir = false
                    selectedCustomZikir = null
                    selectedCardForReader = -1
                    isOtherScreenScrolling = false
                    shouldFocusSearch = true
                }
            )
        }

        // Yüzen Yan Menü ve Yüzen Hızlı Erişim Çubuğu
        if (!isActionPickerOpen && !isSideMenuPinPickerOpen && isAddingCategoryForType == null && !isAddingZikir && !isLandscapeDeskClock) {
            val statusTopPadding = rememberInvariantStatusBarTopDp()
            val activeBottomBarDp = bottomNavOverlayHeight
            val sideMenuSymmetricPadding = maxOf(
                bottomNavOverlayHeight,
                statusTopPadding,
                navBottomPadding
            )

            val openCoreCard: (Int) -> Unit = { cardNum ->
                readerTransitionLanding = 0
                readerOpenModeOverrideKey = null
                readerOpenPageOverride = -1
                readerOpenBookmark = false
                readerOpenNonce++
                keyboardController?.hide()
                focusManager.clearFocus()
                selectedSettingCategory = null
                isAddingCategoryForType = null
                isAddingZikir = false
                selectedCustomZikir = null
                selectedSearchCustomZikir = null
                selectedCardForReader = cardNum
                coroutineScope.launch {
                    val targetIdx = targetPageForCardInActiveMode(cardNum)
                    if (effectiveHomeCardViewMode != "16_9") {
                        try { homePagerState.scrollToPage(targetIdx) } catch (_: Exception) {}
                    } else {
                        try { home169ListState.scrollToItem(targetIdx) } catch (_: Exception) {}
                    }
                }
            }

            val resumeLastRead: () -> Unit = {
                val session = com.example.ui.components.loadLastReadSession(context)
                if (session == null) {
                    android.widget.Toast.makeText(
                        context,
                        "Kayıtlı okuma oturumu bulunamadı.",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val snapshot = com.example.ui.components.loadReaderProgressSnapshot(context, session.zikirKey)
                    if (session.cardNumber != null && ZikirDataStore.getAllCardNumbers().contains(session.cardNumber)) {
                        openCoreCard(session.cardNumber)
                        readerOpenModeOverrideKey = snapshot.mode.storageKey
                        readerOpenPageOverride = snapshot.currentPage
                        readerOpenBookmark = true
                        readerOpenNonce++
                    } else if (session.customZikirId != null) {
                        val target = findCustomZikirById(session.customZikirId)
                        if (target != null) {
                            readerTransitionLanding = 0
                            readerOpenModeOverrideKey = snapshot.mode.storageKey
                            readerOpenPageOverride = snapshot.currentPage
                            readerOpenBookmark = true
                            readerOpenNonce++
                            keyboardController?.hide()
                            focusManager.clearFocus()
                            selectedCardForReader = -1
                            selectedSettingCategory = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = Triple(target.categoryType, target.category.id, target.zikir)
                        } else {
                            android.widget.Toast.makeText(
                                context,
                                "Kayıtlı okuma oturumu bulunamadı.",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            "Kayıtlı okuma oturumu bulunamadı.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }

            val handleSideMenuAction: (com.example.ui.quickaccess.SideMenuItem) -> Unit = { item ->
                keyboardController?.hide()
                focusManager.clearFocus()
                val selectedMode = DelailulQuickAccessCatalog.parseCalendarModeFromSideMenuId(item.id)
                when {
                    item.id == DelailulQuickAccessCatalog.SIDE_TOP_RESUME_ID -> {
                        resumeLastRead()
                    }
                    item.id == DelailulQuickAccessCatalog.SIDE_TOP_TODAY_ID -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        switchCalendarMode(activeHomeCalendarMode, null)
                    }
                    item.id == DelailulQuickAccessCatalog.SIDE_TOP_HOME_ID -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        selectedCategoryItem = null
                        CategoryNavigationStore.clearAllSelectedSubCategories()
                        currentDestination = AppDestination.HOME
                        isOtherScreenScrolling = false
                    }
                    item.id == DelailulQuickAccessCatalog.SIDE_TOP_RECORDS_ID -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        selectedCategoryItem = null
                        CategoryNavigationStore.clearAllSelectedSubCategories()
                        currentDestination = AppDestination.RECORDS
                        isOtherScreenScrolling = false
                    }
                    item.id == DelailulQuickAccessCatalog.SIDE_TOP_NEW_CATEGORY_ID -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        selectedCategoryItem = null
                        isAddingZikir = false
                        CategoryNavigationStore.clearAllSelectedSubCategories()
                        currentDestination = AppDestination.RECORDS
                        isAddingCategoryForType = "records"
                        isOtherScreenScrolling = false
                    }
                    selectedMode != null -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        switchCalendarMode(selectedMode, null)
                    }
                    item.id == "sec_stats" -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        selectedCategoryItem = null
                        currentDestination = AppDestination.STATS
                        isOtherScreenScrolling = false
                    }
                    item.id == "sec_hatim" -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        selectedCategoryItem = null
                        currentDestination = AppDestination.HATIM
                        isOtherScreenScrolling = false
                    }
                    item.id == "sec_settings" -> {
                        searchQuery = ""
                        isCanvasSearchBarOpen = false
                        selectedCardForReader = -1
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        currentDestination = AppDestination.SETTINGS
                        isOtherScreenScrolling = false
                    }
                    item.id == "tool_search" -> {
                        if (currentDestination == AppDestination.SETTINGS) {
                            currentDestination = AppDestination.HOME
                        }
                        if (isHomeCanvasMode && currentDestination == AppDestination.HOME) {
                            isCanvasSearchBarOpen = true
                        }
                        selectedSettingCategory = null
                        isAddingCategoryForType = null
                        isAddingZikir = false
                        selectedCustomZikir = null
                        selectedSearchCustomZikir = null
                        selectedCardForReader = -1
                        isOtherScreenScrolling = false
                        shouldFocusSearch = true
                    }
                    item.id == "tool_eye_filter" -> {
                        ReadingFilterManager.setFilterActive(
                            context,
                            !ReadingFilterManager.isFilterActiveState.value
                        )
                    }
                    item.id == "tool_view_mode" -> {
                        val nextMode = when (homeCardViewMode) {
                            "full" -> "16_9"
                            "16_9" -> "canvas"
                            else -> "full"
                        }
                        onHomeCardViewModeChange(nextMode)
                    }
                    item.id == "tool_keep_screen_on" -> {
                        val next = !ElementVisibilityManager.keepScreenOnDuringReading
                        ElementVisibilityManager.updateKeepScreenOnDuringReading(context, next)
                        android.widget.Toast.makeText(
                            context,
                            if (next) "Okuma sırasında ekran açık tutulacak" else "Ekran açık tutma kapatıldı",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                    item.id.startsWith("tool_note_") -> {
                        val kind = when (item.id) {
                            "tool_note_voice" -> NotesToolKind.VOICE
                            "tool_note_image" -> NotesToolKind.IMAGE
                            "tool_note_draw" -> NotesToolKind.DRAWING
                            "tool_note_checklist" -> NotesToolKind.CHECKLIST
                            "tool_note_format" -> NotesToolKind.TEXT_FORMAT
                            "tool_note_add_heading" -> NotesToolKind.ADD_HEADING
                            "tool_note_add_text" -> NotesToolKind.ADD_NOTE
                            else -> null
                        }
                        if (kind != null) {
                            if (!ActiveNotesToolsController.isNotesOpen) {
                                ActiveNotesToolsController.triggerTool(kind)
                                openCoreCard(com.example.dream.DreamCalendarManager.todayCardNumber())
                            } else {
                                ActiveNotesToolsController.triggerTool(kind)
                            }
                        }
                    }
                    item.id.startsWith("set_") -> {
                        val settingId = item.id.removePrefix("set_")
                        val targetCategory = defaultSettingCategories.firstOrNull { it.id == settingId }
                        if (targetCategory != null) {
                            searchQuery = ""
                            isCanvasSearchBarOpen = false
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            selectedSettingCategory = targetCategory
                            isOtherScreenScrolling = false
                        }
                    }
                    item.id.startsWith("pin_") -> {
                        val entry = quickAccessPrefs.pinnedSideMenuItems.find { it.id == item.id }
                        if (entry != null) {
                            when (entry.kind) {
                                "category" -> {
                                    val targetCat = CategoryDataStore.findCategoryById("records", entry.targetId)
                                    if (targetCat != null) {
                                        searchQuery = ""
                                        isCanvasSearchBarOpen = false
                                        selectedCardForReader = -1
                                        selectedCustomZikir = null
                                        selectedSearchCustomZikir = null
                                        selectedSettingCategory = null
                                        isAddingCategoryForType = null
                                        isAddingZikir = false
                                        CategoryNavigationStore.clearSelectedSubCategory(targetCat.id)
                                        currentDestination = AppDestination.RECORDS
                                        selectedCategoryItem = targetCat
                                        isOtherScreenScrolling = false
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            "Sabitlenen kategori bulunamadı.",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                "note" -> {
                                    val target = findCustomZikirById(entry.targetId)
                                    if (target != null) {
                                        readerTransitionLanding = 0
                                        readerOpenModeOverrideKey = null
                                        readerOpenPageOverride = -1
                                        readerOpenBookmark = false
                                        readerOpenNonce++
                                        selectedCardForReader = -1
                                        selectedSettingCategory = null
                                        isAddingCategoryForType = null
                                        isAddingZikir = false
                                        selectedCustomZikir = null
                                        selectedSearchCustomZikir = Triple(target.categoryType, target.category.id, target.zikir)
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            "Sabitlenen özel not bulunamadı.",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                                "day" -> {
                                    val cardNum = entry.targetId.toIntOrNull()
                                    if (cardNum != null && ZikirDataStore.getAllCardNumbers().contains(cardNum)) {
                                        openCoreCard(cardNum)
                                    } else {
                                        android.widget.Toast.makeText(
                                            context,
                                            "Sabitlenen takvim günü bulunamadı.",
                                            android.widget.Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            }
                        }
                    }
                    else -> {
                        val cardNum = DelailulQuickAccessCatalog.parseCardNumberFromSideMenuId(item.id)
                        if (cardNum != null) {
                            openCoreCard(cardNum)
                        }
                    }
                }
            }

            if (quickAccessPrefs.isSideMenuVisible) {
                FloatingSideMenu(
                    items = sideMenuItems,
                    hiddenItemIds = quickAccessPrefs.hiddenSideMenuIds,
                    isExpanded = isSideMenuExpanded,
                    onExpandChange = { isSideMenuExpanded = it },
                    onItemClick = handleSideMenuAction,
                    topActions = sideMenuTopActions,
                    onTopActionClick = handleSideMenuAction,
                    customOrderIds = quickAccessPrefs.sideMenuOrder,
                    themeColor = currentThemeColor,
                    size = quickAccessPrefs.sideMenuSize,
                    style = quickAccessPrefs.sideMenuStyle,
                    fontFamily = baseTurkishFont,
                    expandedSafePadding = PaddingValues(
                        top = sideMenuSymmetricPadding,
                        bottom = sideMenuSymmetricPadding
                    ),
                    isOnLeftSide = quickAccessPrefs.isSideMenuOnLeft,
                    onSideChange = { quickAccessPrefs.setSideMenuOnLeft(context, it) },
                    showHandle = quickAccessPrefs.isSideMenuHandleVisible,
                    autoHideOnEdge = quickAccessPrefs.isSideMenuAutoHide,
                    preferEdgeStrip = ActiveNotesToolsController.isNotesOpen,
                    pauseAutoHide = selectedSettingCategory?.id == "side_menu" || selectedSettingCategory?.id == "quick_access",
                    modifier = Modifier.zIndex(210f)
                )
            }

            FloatingQuickAccessBar(
                allActions = quickActions,
                prefsManager = quickAccessPrefs,
                themeColor = currentThemeColor,
                bottomBarHeightDp = activeBottomBarDp,
                pauseAutoHide = isSideMenuExpanded || selectedSettingCategory?.id == "quick_access" || selectedSettingCategory?.id == "side_menu",
                onItemClick = { action ->
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    when (action.id) {
                        "qa_home" -> {
                            searchQuery = ""
                            isCanvasSearchBarOpen = false
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            selectedSettingCategory = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            selectedCategoryItem = null
                            CategoryNavigationStore.clearAllSelectedSubCategories()
                            currentDestination = AppDestination.HOME
                            isOtherScreenScrolling = false
                        }
                        "qa_resume_reading" -> {
                            resumeLastRead()
                        }
                        "qa_records" -> {
                            searchQuery = ""
                            isCanvasSearchBarOpen = false
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            selectedSettingCategory = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            selectedCategoryItem = null
                            CategoryNavigationStore.clearAllSelectedSubCategories()
                            currentDestination = AppDestination.RECORDS
                            isOtherScreenScrolling = false
                        }
                        "qa_search" -> {
                            if (currentDestination == AppDestination.SETTINGS) {
                                currentDestination = AppDestination.HOME
                            }
                            if (isHomeCanvasMode && currentDestination == AppDestination.HOME) {
                                isCanvasSearchBarOpen = true
                            }
                            selectedSettingCategory = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            selectedCardForReader = -1
                            isOtherScreenScrolling = false
                            shouldFocusSearch = true
                        }
                        "qa_settings" -> {
                            searchQuery = ""
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            selectedSettingCategory = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            isOtherScreenScrolling = false
                        }
                        "qa_side_menu" -> {
                            if (!quickAccessPrefs.isSideMenuVisible) {
                                quickAccessPrefs.setSideMenuVisible(context, true)
                                isSideMenuExpanded = true
                            } else {
                                isSideMenuExpanded = !isSideMenuExpanded
                            }
                        }
                        "qa_eye_filter" -> {
                            ReadingFilterManager.setFilterActive(
                                context,
                                !ReadingFilterManager.isFilterActiveState.value
                            )
                        }
                        "qa_keep_screen_on" -> {
                            val next = !ElementVisibilityManager.keepScreenOnDuringReading
                            ElementVisibilityManager.updateKeepScreenOnDuringReading(context, next)
                            android.widget.Toast.makeText(
                                context,
                                if (next) "Okuma sırasında ekran açık tutulacak" else "Ekran açık tutma kapatıldı",
                                android.widget.Toast.LENGTH_SHORT
                            ).show()
                        }
                        "qa_view_mode" -> {
                            val nextMode = when (homeCardViewMode) {
                                "full" -> "16_9"
                                "16_9" -> "canvas"
                                else -> "full"
                            }
                            onHomeCardViewModeChange(nextMode)
                        }
                        QUICK_ACTION_READER_TOOLS_SET_ID -> {
                            isSideMenuExpanded = false
                        }
                        QUICK_ACTION_NOTES_TOOLS_SET_ID -> {
                            isSideMenuExpanded = false
                        }
                        "qa_note_voice",
                        "qa_note_image",
                        "qa_note_draw",
                        "qa_note_checklist",
                        "qa_note_format",
                        "qa_note_heading",
                        "qa_note_note" -> {
                            val kind = when (action.id) {
                                "qa_note_voice" -> NotesToolKind.VOICE
                                "qa_note_image" -> NotesToolKind.IMAGE
                                "qa_note_draw" -> NotesToolKind.DRAWING
                                "qa_note_checklist" -> NotesToolKind.CHECKLIST
                                "qa_note_format" -> NotesToolKind.TEXT_FORMAT
                                "qa_note_heading" -> NotesToolKind.ADD_HEADING
                                "qa_note_note" -> NotesToolKind.ADD_NOTE
                                else -> null
                            }
                            if (kind != null) {
                                if (!ActiveNotesToolsController.isNotesOpen) {
                                    ActiveNotesToolsController.triggerTool(kind)
                                    openCoreCard(com.example.dream.DreamCalendarManager.todayCardNumber())
                                } else {
                                    ActiveNotesToolsController.triggerTool(kind)
                                }
                            }
                        }
                        "qa_side_menu_settings" -> {
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            selectedSettingCategory = defaultSettingCategories.firstOrNull { it.id == "side_menu" }
                            isOtherScreenScrolling = false
                        }
                        "qa_quick_settings" -> {
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            selectedSettingCategory = defaultSettingCategories.firstOrNull { it.id == "quick_access" }
                            isOtherScreenScrolling = false
                        }
                        "qa_reminders" -> {
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            selectedSettingCategory = defaultSettingCategories.firstOrNull { it.id == "reminders" }
                            isOtherScreenScrolling = false
                        }
                        "qa_backup" -> {
                            selectedCardForReader = -1
                            selectedCustomZikir = null
                            selectedSearchCustomZikir = null
                            isAddingCategoryForType = null
                            isAddingZikir = false
                            currentDestination = AppDestination.SETTINGS
                            selectedSettingCategory = defaultSettingCategories.firstOrNull { it.id == "backup" }
                            isOtherScreenScrolling = false
                        }
                    }
                },
                modifier = Modifier.zIndex(205f)
            )
        }

        // Tam Ekran Hızlı Eylem Seçici (Picker)
        if (isActionPickerOpen) {
            val currentIdx = pickerSlotIndex
            val currentActionId = currentIdx?.let { quickAccessPrefs.quickActionSlotIds.getOrNull(it) }
            QuickActionPickerOverlay(
                allQuickActions = quickActions,
                isAddMode = currentIdx == null,
                currentActionId = currentActionId,
                alreadyAddedIds = quickAccessPrefs.quickActionSlotIds,
                onSelectAction = { selectedId ->
                    if (currentIdx == null) {
                        quickAccessPrefs.addQuickActionSlot(context, selectedId)
                    } else {
                        quickAccessPrefs.updateQuickActionSlot(context, currentIdx, selectedId)
                    }
                    isActionPickerOpen = false
                },
                onBack = { isActionPickerOpen = false },
                themeColor = currentThemeColor,
                modifier = Modifier.zIndex(300f)
            )
        }

        // Tam Ekran Yan Menü Öğe Sabitleme Seçicisi
        if (isSideMenuPinPickerOpen) {
            val pinCandidates = remember(
                CategoryDataStore.recordsCategories.size,
                ZikirDataStore.zikirDataMap.size,
                com.example.dream.DreamCalendarManager.seededYear,
                isSideMenuPinPickerOpen
            ) {
                buildSideMenuPinCandidates()
            }
            SideMenuPinPickerOverlay(
                candidates = pinCandidates,
                pinnedEntries = quickAccessPrefs.pinnedSideMenuItems,
                onPinEntry = { entry -> quickAccessPrefs.pinSideMenuEntry(context, entry) },
                onUnpinEntry = { entryId -> quickAccessPrefs.unpinSideMenuEntry(context, entryId) },
                onBack = { isSideMenuPinPickerOpen = false },
                themeColor = currentThemeColor,
                modifier = Modifier.zIndex(300f)
            )
        }
    }
}

private fun buildSideMenuPinCandidates(): List<PinnedSideMenuEntry> {
    val entries = mutableListOf<PinnedSideMenuEntry>()

    fun collectCategoryEntries(categories: List<CategoryItem>, parentPath: String) {
        categories.forEach { cat ->
            val currentPath = if (parentPath.isBlank()) cat.name else "$parentPath › ${cat.name}"
            entries.add(
                PinnedSideMenuEntry(
                    id = "pin_cat_${cat.id}",
                    kind = "category",
                    title = cat.name,
                    subtitle = if (parentPath.isBlank()) {
                        "Kategori (${cat.zikirs.size} not)"
                    } else {
                        "Alt Kategori • $parentPath"
                    },
                    targetId = cat.id,
                    secondaryId = "records"
                )
            )
            cat.zikirs.forEach { zikir ->
                entries.add(
                    PinnedSideMenuEntry(
                        id = "pin_note_${zikir.id}",
                        kind = "note",
                        title = zikir.title.ifBlank { "İsimsiz Not" },
                        subtitle = "Özel Not • $currentPath",
                        targetId = zikir.id,
                        secondaryId = cat.id
                    )
                )
            }
            if (cat.subCategories.isNotEmpty()) {
                collectCategoryEntries(cat.subCategories, currentPath)
            }
        }
    }

    collectCategoryEntries(CategoryDataStore.recordsCategories, "")

    if (com.example.dream.DreamCalendarManager.isCalendarSeeded) {
        ZikirDataStore.getAllCardNumbers().forEach { cardNum ->
            val data = ZikirDataStore.zikirDataMap[cardNum]
            if (data != null && com.example.dream.DreamCalendarManager.hasRecordedDream(data)) {
                val dayMeta = com.example.dream.DreamCalendarManager.getCardMeta(cardNum)
                val dayTitle = dayMeta?.let { "${it.dayOfMonth} ${it.monthName}" }
                    ?: (ZikirDataStore.getTitle(cardNum) ?: data.title ?: "$cardNum. Gün")
                val subtitle = dayMeta?.weekdayName?.let { "Takvim Notu • $it" } ?: "Takvim Notu"
                entries.add(
                    PinnedSideMenuEntry(
                        id = "pin_day_$cardNum",
                        kind = "day",
                        title = dayTitle,
                        subtitle = subtitle,
                        targetId = cardNum.toString(),
                        secondaryId = ""
                    )
                )
            }
        }
    }

    return entries
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun MainAppPreview() {
    MyApplicationTheme {
        MainApp()
    }
}
