package com.example.ui.screens
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.components.ArabicSeparatorManager
import androidx.compose.ui.text.font.FontFamily

import com.example.ui.components.AppConfirmationDialog
import com.example.ui.components.AppSwitch
import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.quickaccess.QuickAccessItem
import com.example.ui.quickaccess.QuickAccessPreferencesManager
import com.example.ui.quickaccess.QuickAccessSettingsSection
import com.example.ui.quickaccess.SideMenuItem
import com.example.ui.quickaccess.SideMenuSettingsSection

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SubPageTopBar
import com.example.ui.theme.*

@Composable
fun SettingDetailScreen(
    category: SettingCategory,
    selectedThemeColorId: String = "slate",
    onThemeColorSelected: (String) -> Unit = {},
    selectedCardColorId: String = "slate",
    onCardColorSelected: (String) -> Unit = {},
    isMixedColors: Boolean = false,
    onMixedColorsChange: (Boolean) -> Unit = {},
    selectedArabicFontId: String = "arabic_default",
    onArabicFontSelected: (String) -> Unit = {},
    selectedTurkishFontId: String = "turkish_default",
    onTurkishFontSelected: (String) -> Unit = {},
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
    quickAccessPrefs: QuickAccessPreferencesManager? = null,
    allSideMenuItems: List<SideMenuItem> = emptyList(),
    allQuickActions: List<QuickAccessItem> = emptyList(),
    onOpenActionPicker: (Int?) -> Unit = {},
    onBack: () -> Unit,
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    var aboutSubPage by remember(category.id) { mutableStateOf(AboutSubPage.MAIN) }

    val handleNavigateBack: () -> Unit = {
        focusManager.clearFocus()
        keyboardController?.hide()
        if (category.id == "about" && aboutSubPage != AboutSubPage.MAIN) {
            aboutSubPage = when (aboutSubPage) {
                AboutSubPage.LEGAL_PRIVACY,
                AboutSubPage.LEGAL_COPYRIGHT,
                AboutSubPage.LEGAL_THANKS,
                AboutSubPage.LEGAL_LICENSES -> AboutSubPage.LEGAL
                else -> AboutSubPage.MAIN
            }
        } else {
            onBack()
        }
    }

    BackHandler(onBack = handleNavigateBack)

    val listState = rememberLazyListState()
    LaunchedEffect(aboutSubPage) {
        if (category.id == "about") {
            listState.scrollToItem(0)
        }
    }
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp
    val primaryColor = MaterialTheme.colorScheme.primary

    // Non-full-card pages: keep the scroll effect active while scrolled away from top,
    // only return to normal when back at the very top (index 0, offset 0).
    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 0
        }
    }

    LaunchedEffect(isScrolledAwayFromTop) {
        onScrollStateChange(isScrolledAwayFromTop)
    }

    val headerCardColor = getCardBackgroundColor(
        index = defaultSettingCategories.indexOfFirst { it.id == category.id }.coerceAtLeast(0),
        isMixedColors = isMixedColors,
        cardColorId = selectedCardColorId
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
            .pointerInput(Unit) {
                detectTapGestures(onTap = {
                    focusManager.clearFocus()
                    keyboardController?.hide()
                })
            }
    ) {
        val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .testTag("setting_detail_${category.id}"),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = topBarEstimatedHeight + 8.dp,
                bottom = 24.dp + bottomNavInset
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            val showHeaderCard = !(category.id == "about" && aboutSubPage != AboutSubPage.MAIN)
            if (showHeaderCard) {
                // Single header card (130dp, 20dp corner radius, without arrow)
                item {
                    SettingItemCard(
                        category = category,
                        backgroundColor = headerCardColor,
                        showArrow = false,
                        onClick = null,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Category-specific contents
            when (category.id) {
                "themes_appearance" -> {
                    item {
                        ThemesAndAppearanceContent(
                            selectedThemeColorId = selectedThemeColorId,
                            onThemeColorSelected = onThemeColorSelected,
                            selectedCardColorId = selectedCardColorId,
                            onCardColorSelected = onCardColorSelected,
                            isMixedColors = isMixedColors,
                            onMixedColorsChange = onMixedColorsChange,
                            homeCardViewMode = homeCardViewMode,
                            onHomeCardViewModeChange = onHomeCardViewModeChange,
                            recordsCardViewMode = recordsCardViewMode,
                            onRecordsCardViewModeChange = onRecordsCardViewModeChange,
                            memorizationCardViewMode = memorizationCardViewMode,
                            onMemorizationCardViewModeChange = onMemorizationCardViewModeChange,
                            fullCardStyle = fullCardStyle,
                            onFullCardStyleChange = onFullCardStyleChange
                        )
                    }
                }
                "fonts" -> {
                    item {
                        FontsContent(
                            selectedArabicFontId = selectedArabicFontId,
                            onArabicFontSelected = onArabicFontSelected,
                            selectedTurkishFontId = selectedTurkishFontId,
                            onTurkishFontSelected = onTurkishFontSelected
                        )
                    }
                }
                "page_card_appearance" -> {
                    item {
                        PageCardAppearanceContent(
                            primaryColor = primaryColor,
                            selectedHomeMode = homeCardViewMode,
                            onHomeModeSelected = onHomeCardViewModeChange,
                            selectedCustomMode = recordsCardViewMode,
                            onCustomModeSelected = onRecordsCardViewModeChange,
                            selectedMemorizationMode = memorizationCardViewMode,
                            onMemorizationModeSelected = onMemorizationCardViewModeChange,
                            selectedFullCardStyle = fullCardStyle,
                            onFullCardStyleChange = onFullCardStyleChange,
                            isMixedColors = isMixedColors,
                            selectedCardColorId = selectedCardColorId
                        )
                    }
                }
                "desk_clock" -> {
                    item {
                        DeskClockSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "weather" -> {
                    item {
                        WeatherSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "widgets" -> {
                    item {
                        WidgetSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "side_menu" -> {
                    item {
                        if (quickAccessPrefs != null) {
                            SideMenuSettingsSection(
                                allSideMenuItems = allSideMenuItems,
                                prefsManager = quickAccessPrefs,
                                primaryColor = primaryColor
                            )
                        }
                    }
                }
                "quick_access" -> {
                    item {
                        if (quickAccessPrefs != null) {
                            QuickAccessSettingsSection(
                                allQuickActions = allQuickActions,
                                prefsManager = quickAccessPrefs,
                                primaryColor = primaryColor,
                                onOpenActionPicker = onOpenActionPicker
                            )
                        }
                    }
                }
                "nav_bar" -> {
                    item {
                        NavBarSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "counter_settings" -> {
                    item {
                        ZikirCounterSettingsContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "copy_module" -> {
                    item {
                        CopyModuleSettingContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "about" -> {
                    item {
                        AboutSettingContent(
                            subPage = aboutSubPage,
                            onNavigate = { aboutSubPage = it },
                            primaryColor = primaryColor
                        )
                    }
                }
                "reminders" -> {
                    item {
                        RemindersSettingContent(
                            primaryColor = primaryColor
                        )
                    }
                }
                "backup" -> {
                    item {
                        BackupSettingContent(
                            primaryColor = primaryColor,
                            onThemeColorSelected = onThemeColorSelected,
                            onCardColorSelected = onCardColorSelected,
                            onMixedColorsChange = onMixedColorsChange,
                            onArabicFontSelected = onArabicFontSelected,
                            onTurkishFontSelected = onTurkishFontSelected,
                            onHomeCardViewModeChange = onHomeCardViewModeChange,
                            onRecordsCardViewModeChange = onRecordsCardViewModeChange,
                            onMemorizationCardViewModeChange = onMemorizationCardViewModeChange,
                            onFullCardStyleChange = onFullCardStyleChange,
                            onAppTitleChange = onAppTitleChange
                        )
                    }
                }
            }
        }

        // SubPage Top Bar overlaid on top with scroll shadow effect and light/dark status bar synchronization
        SubPageTopBar(
            title = if (category.id == "about") aboutSubPage.topBarTitle else category.title,
            onBack = handleNavigateBack,
            isScrolling = isScrolledAwayFromTop,
            themeColor = primaryColor,
            showBackArrow = category.id == "about" && aboutSubPage != AboutSubPage.MAIN
        )
    }
}


@Composable
fun ExpandableSettingCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    initiallyExpanded: Boolean = false,
    backgroundColor: androidx.compose.ui.graphics.Color? = null,
    content: @Composable () -> Unit
) {
    var expanded by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(initiallyExpanded) }
    val primaryColor = backgroundColor ?: androidx.compose.material3.MaterialTheme.colorScheme.primary
    
    Column(modifier = androidx.compose.ui.Modifier.fillMaxWidth()) {
        androidx.compose.material3.Card(
            modifier = androidx.compose.ui.Modifier
                .fillMaxWidth()
                .height(70.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(10.dp))
                .clickable(
                    interactionSource = androidx.compose.runtime.remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                    indication = androidx.compose.material3.ripple(color = androidx.compose.ui.graphics.Color.White),
                    onClick = { expanded = !expanded }
                ),
            colors = androidx.compose.material3.CardDefaults.cardColors(containerColor = primaryColor),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(0.dp),
            shape = androidx.compose.foundation.shape.RoundedCornerShape(10.dp)
        ) {
            Row(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
            ) {
                if (icon != null) {
                    androidx.compose.foundation.layout.Box(
                        modifier = androidx.compose.ui.Modifier
                            .size(18.dp)
                            .clip(androidx.compose.foundation.shape.RoundedCornerShape(6.dp))
                            .background(androidx.compose.ui.graphics.Color.White.copy(alpha = 0.22f)),
                        contentAlignment = androidx.compose.ui.Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = androidx.compose.ui.graphics.Color.White,
                            modifier = androidx.compose.ui.Modifier.size(9.dp)
                        )
                    }
                    Spacer(modifier = androidx.compose.ui.Modifier.width(18.dp))
                }
                androidx.compose.material3.Text(
                    text = title,
                    style = androidx.compose.ui.text.TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                        fontSize = 15.sp,
                        color = androidx.compose.ui.graphics.Color.White
                    ),
                    modifier = androidx.compose.ui.Modifier.weight(1f)
                )
            }
        }
        
        if (expanded) {
            Column(
                modifier = androidx.compose.ui.Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, start = 8.dp, end = 8.dp, bottom = 8.dp)
            ) {
                content()
            }
        }
    }
}




@Composable
fun RemindersSettingContent(
    primaryColor: Color
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        com.example.ui.components.GlobalNotificationCard(primaryColor = primaryColor)
    }
}