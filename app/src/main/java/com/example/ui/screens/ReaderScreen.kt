@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.util.AppHaptics
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.ui.zIndex
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Visibility
import com.example.ui.components.ReadingFilterDialog
import com.example.ui.components.SectionAlignmentSelector
import com.example.ui.components.getTurkishTextAlign
import com.example.ui.components.getArabicTextAlign
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Search
import com.example.ui.components.InReaderSearchDialog
import androidx.compose.ui.draw.shadow
import androidx.compose.material3.*

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.notification.ZikirNotification
import com.example.notification.ZikirReminderManager

import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import android.app.Activity
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.PureWhite
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.LocalArabicFontFamily
import com.example.ui.components.HtmlText
import com.example.ui.components.SelectableTextReader
import com.example.ui.components.TextSelectionState
import android.Manifest
import android.content.ClipboardManager
import android.content.ClipData
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import android.content.Intent
import androidx.core.content.ContextCompat
import kotlin.math.max
import kotlin.math.min



@OptIn(ExperimentalFoundationApi::class)
@Composable
@androidx.compose.material3.ExperimentalMaterial3Api
fun ReaderScreen(
    cardNumber: Int,
    themeColor: Color,
    onBack: () -> Unit,
    isActivityScrolling: Boolean = false,
    onNextSection: (() -> Unit)? = null,
    onPreviousSection: (() -> Unit)? = null,
    openAtFirstPage: Boolean = false,
    openAtLastPage: Boolean = false,
    openAtMode: com.example.ui.components.ReaderContentMode? = null,
    openAtPage: Int? = null,
    openAtBookmark: Boolean = false,
    modifier: Modifier = Modifier
) {
    ReaderScreenCore(
        cardNumber = cardNumber,
        zikir = null,
        onEditZikir = null,
        onDeleteZikir = null,
        themeColor = themeColor,
        onBack = onBack,
        isActivityScrolling = isActivityScrolling,
        onNextSection = onNextSection,
        onPreviousSection = onPreviousSection,
        openAtFirstPage = openAtFirstPage,
        openAtLastPage = openAtLastPage,
        openAtMode = openAtMode,
        openAtPage = openAtPage,
        openAtBookmark = openAtBookmark,
        modifier = modifier
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
@androidx.compose.material3.ExperimentalMaterial3Api
fun ReaderScreen(
    zikir: CustomZikir,
    themeColor: Color,
    onEditZikir: ((CustomZikir) -> Unit)? = null,
    onDeleteZikir: ((String) -> Unit)? = null,
    onBack: () -> Unit,
    isActivityScrolling: Boolean = false,
    onNextSection: (() -> Unit)? = null,
    onPreviousSection: (() -> Unit)? = null,
    openAtFirstPage: Boolean = false,
    openAtLastPage: Boolean = false,
    openAtMode: com.example.ui.components.ReaderContentMode? = null,
    openAtPage: Int? = null,
    openAtBookmark: Boolean = false,
    modifier: Modifier = Modifier
) {
    ReaderScreenCore(
        cardNumber = null,
        zikir = zikir,
        onEditZikir = onEditZikir,
        onDeleteZikir = onDeleteZikir,
        themeColor = themeColor,
        onBack = onBack,
        isActivityScrolling = isActivityScrolling,
        onNextSection = onNextSection,
        onPreviousSection = onPreviousSection,
        openAtFirstPage = openAtFirstPage,
        openAtLastPage = openAtLastPage,
        openAtMode = openAtMode,
        openAtPage = openAtPage,
        openAtBookmark = openAtBookmark,
        modifier = modifier
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
@androidx.compose.material3.ExperimentalMaterial3Api
fun ReaderScreenCore(
    cardNumber: Int?,
    zikir: CustomZikir?,
    onEditZikir: ((CustomZikir) -> Unit)?,
    onDeleteZikir: ((String) -> Unit)?,
    themeColor: Color,
    onBack: () -> Unit,
    isActivityScrolling: Boolean = false,
    onNextSection: (() -> Unit)? = null,
    onPreviousSection: (() -> Unit)? = null,
    openAtFirstPage: Boolean = false,
    openAtLastPage: Boolean = false,
    openAtMode: com.example.ui.components.ReaderContentMode? = null,
    openAtPage: Int? = null,
    openAtBookmark: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Edit mode state
    val isEditModeState = rememberSaveable { mutableStateOf(false) }
    var isEditMode by isEditModeState
    var showCategoryPlacementScreen by rememberSaveable { mutableStateOf(false) }

    BackHandler {
        if (showCategoryPlacementScreen) {
            showCategoryPlacementScreen = false
        } else if (isEditMode) {
            isEditMode = false
        } else {
            onBack()
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current
    ReadingFilterManager.init(context)
    DailyVirdHatimManager.load(context)

    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    var isLifecycleResumed by remember {
        mutableStateOf(
            lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
        )
    }

    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            isLifecycleResumed = when (event) {
                androidx.lifecycle.Lifecycle.Event.ON_RESUME -> true
                androidx.lifecycle.Lifecycle.Event.ON_PAUSE -> {
                    DailyVirdHatimManager.persistReadingDuration(context)
                    false
                }
                else -> lifecycleOwner.lifecycle.currentState.isAtLeast(androidx.lifecycle.Lifecycle.State.RESUMED)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            DailyVirdHatimManager.persistReadingDuration(context)
        }
    }

    LaunchedEffect(isEditMode, isLifecycleResumed) {
        if (!isEditMode && isLifecycleResumed) {
            var tickCount = 0
            while (true) {
                kotlinx.coroutines.delay(1_000L)
                tickCount += 1
                DailyVirdHatimManager.incrementReadingSecond(
                    context = context,
                    persistNow = (tickCount % 5 == 0)
                )
            }
        }
    }

    DisposableEffect(Unit) {
        ReadingFilterManager.init(context)
        ReadingFilterManager.isReadingScreenActiveState.value = true
        onDispose {
            ReadingFilterManager.isReadingScreenActiveState.value = false
            DailyVirdHatimManager.persistReadingDuration(context)
        }
    }
    var selectionState by remember { mutableStateOf(TextSelectionState()) }
    val currentCustomZikirState = remember(zikir) { mutableStateOf(zikir) }
    var currentCustomZikir by currentCustomZikirState
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    val liveStoreData = if (cardNumber != null) ZikirDataStore.zikirDataMap[cardNumber] else null
    val initialData = remember(cardNumber, liveStoreData) {
        liveStoreData ?: if (cardNumber != null) ZikirDataStore.getData(cardNumber) else null
    }

    val initialTitle = remember(cardNumber, zikir, currentCustomZikir, initialData) {
        currentCustomZikir?.title ?: initialData?.title ?: if (cardNumber != null && cardNumber <= ZikirDataStore.CORE_CARD_COUNT) {
            "${ZikirDataStore.getTurkishOrdinal(cardNumber)} Bölüm"
        } else {
            ""
        }
    }

    val initialHasBeenEdited = remember(cardNumber, zikir, currentCustomZikir, initialData) {
        if (currentCustomZikir != null) true
        else if (initialData != null) {
            initialData.arabicReading1.isNotEmpty() ||
            initialData.arabicReading2.isNotEmpty() ||
            initialData.turkishTranslation.isNotEmpty() ||
            initialData.virtuesAndSecrets.isNotEmpty() ||
            initialData.title != null
        } else false
    }

    val hasBeenEditedState = remember(cardNumber, currentCustomZikir, initialHasBeenEdited) { mutableStateOf(initialHasBeenEdited) }
    var hasBeenEdited by hasBeenEditedState

    // State values for edited inputs
    val cardTitleState = remember(cardNumber, currentCustomZikir, initialTitle) { mutableStateOf(initialTitle) }
    var cardTitle by cardTitleState
    var cardSubtitle by remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.cardSubtitle ?: initialData?.cardSubtitle ?: "") }
    val customNumberTextState = remember(cardNumber, currentCustomZikir) {
        val initialNum = currentCustomZikir?.customNumber
            ?: if (cardNumber != null) AppPreferencesManager.getString(context, "zikir_custom_number_$cardNumber", "") ?: "" else ""
        mutableStateOf(initialNum)
    }
    var customNumberText by customNumberTextState
    val arabicReading1State = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.arabicReading1 ?: initialData?.arabicReading1 ?: "") }
    var arabicReading1 by arabicReading1State
    val arabicReading2State = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.arabicReading2 ?: initialData?.arabicReading2 ?: "") }
    var arabicReading2 by arabicReading2State
    val turkishTranslationState = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.turkishTranslation ?: initialData?.turkishTranslation ?: "") }
    var turkishTranslation by turkishTranslationState
    val virtuesAndSecretsState = remember(cardNumber, currentCustomZikir, initialData) {
        val raw = currentCustomZikir?.virtuesAndSecrets ?: initialData?.virtuesAndSecrets ?: ""
        mutableStateOf(normalizeVirtuesHtml(raw))
    }
    var virtuesAndSecrets by virtuesAndSecretsState
    var userNoteText by remember(cardNumber, zikir?.id, initialData) { mutableStateOf(currentCustomZikir?.userNote ?: initialData?.userNote ?: "") }
    var isNoteEditMode by remember(cardNumber, zikir?.id) { mutableStateOf(false) }
    val coverImageUriState = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.coverImageUri ?: initialData?.coverImageUri) }
    var coverImageUri by coverImageUriState
    val coverImageUri169State = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.coverImageUri169 ?: initialData?.coverImageUri169) }
    var coverImageUri169 by coverImageUri169State
    var showImageViewer by remember { mutableStateOf(false) }
    var selectedImageIndex by remember { mutableIntStateOf(0) }
    val visualNoteImageUrisState = remember(cardNumber, currentCustomZikir, initialData) { mutableStateOf(currentCustomZikir?.visualNoteImageUris ?: initialData?.visualNoteImageUris ?: emptyList()) }
    var visualNoteImageUris by visualNoteImageUrisState
    val selectedArabicTextColorState = remember(cardNumber, currentCustomZikir) {
        val initialColor = currentCustomZikir?.selectedArabicTextColor
            ?: (if (cardNumber != null) {
                AppPreferencesManager.getString(context, "zikir_arabic_color_$cardNumber", "#334155") ?: "#334155"
            } else "#334155")
        mutableStateOf(initialColor)
    }
    var selectedArabicTextColor by selectedArabicTextColorState

    LaunchedEffect(themeColor) {
        com.example.ui.components.ArabicSeparatorManager.activeThemeColor = themeColor
    }
    val canonicalEsmaCardNumber = remember(cardNumber, currentCustomZikir) {
        val localZikir = currentCustomZikir
        if (cardNumber != null && cardNumber in 1..ZikirDataStore.CORE_CARD_COUNT) {
            cardNumber
        } else if (localZikir != null) {
            if (localZikir.id.startsWith("core_esma_")) {
                localZikir.id.removePrefix("core_esma_").toIntOrNull()
            } else {
                (1..ZikirDataStore.CORE_CARD_COUNT).find { num ->
                    val data = ZikirDataStore.getData(num)
                    !data.title.isNullOrBlank() && data.title.equals(localZikir.title, ignoreCase = true)
                }
            }
        } else null
    }

    val zikirKey = remember(cardNumber, currentCustomZikir, canonicalEsmaCardNumber) {
        if (canonicalEsmaCardNumber != null) {
            canonicalEsmaCardNumber.toString()
        } else {
            currentCustomZikir?.id ?: cardNumber?.toString() ?: "0"
        }
    }

    val zikirId = remember(cardNumber, currentCustomZikir, canonicalEsmaCardNumber) {
        if (canonicalEsmaCardNumber != null) {
            "Zikir_$canonicalEsmaCardNumber"
        } else {
            currentCustomZikir?.id ?: if (cardNumber != null) "Zikir_$cardNumber" else ""
        }
    }

    val localSeparatorStyleState = remember(zikirKey) {
        val saved = AppPreferencesManager.getString(context, "zikir_sep_style_$zikirKey", "default_val") ?: "default_val"
        mutableStateOf(saved)
    }
    var localSeparatorStyle by localSeparatorStyleState

    val localSeparatorSizeState = remember(zikirKey) {
        val saved = AppPreferencesManager.getString(context, "zikir_sep_size_$zikirKey", "default_val") ?: "default_val"
        mutableStateOf(saved)
    }
    var localSeparatorSize by localSeparatorSizeState

    val localSeparatorColorIdState = remember(zikirKey) {
        val saved = AppPreferencesManager.getString(context, "zikir_sep_color_id_$zikirKey", "default_val") ?: "default_val"
        mutableStateOf(saved)
    }
    var localSeparatorColorId by localSeparatorColorIdState
    var currentNotification by remember(zikirId) {
        mutableStateOf(
            if (zikirId.isNotEmpty()) ZikirReminderManager.getNotifications(context).find { it.id == zikirId } else null
        )
    }
    var globalNotificationsEnabled by remember {
        mutableStateOf(ZikirReminderManager.isGlobalNotificationsEnabled(context))
    }
    var showPageReminderDialog by remember { mutableStateOf(false) }
    var pendingSaveSchedule by remember { mutableStateOf<Triple<String, Int, Int>?>(null) }

    val readerLifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(readerLifecycleOwner, zikirId) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                globalNotificationsEnabled = ZikirReminderManager.isGlobalNotificationsEnabled(context)
                currentNotification = if (zikirId.isNotEmpty()) {
                    ZikirReminderManager.getNotifications(context).find { it.id == zikirId }
                } else null
            }
        }
        readerLifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            readerLifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    fun applyPageReminderSave(scheduleType: String, hour: Int, minute: Int) {
        if (zikirId.isEmpty()) return
        val newNotif = (currentNotification ?: ZikirNotification(
            id = zikirId,
            title = cardTitle,
            hour = hour,
            minute = minute
        )).copy(
            title = cardTitle,
            hour = hour,
            minute = minute,
            isEnabled = true,
            soundMode = ZikirReminderManager.getGlobalSoundMode(context),
            scheduleType = scheduleType
        )
        ZikirReminderManager.saveNotification(context, newNotif)
        currentNotification = newNotif
        showPageReminderDialog = false
        val msg = if (scheduleType == ZikirReminderManager.SCHEDULE_DAILY) {
            String.format(
                java.util.Locale.getDefault(),
                "Bu bölüm için her gün %02d:%02d hatırlatıcısı kuruldu",
                hour,
                minute
            )
        } else {
            "Bu bölüm için 3 saatte bir hatırlatıcı açıldı"
        }
        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        val pending = pendingSaveSchedule
        pendingSaveSchedule = null
        if (isGranted) {
            if (pending != null) {
                applyPageReminderSave(pending.first, pending.second, pending.third)
            }
        } else {
            Toast.makeText(context, "Bildirim izni verilmediği için hatırlatıcı açılamadı.", Toast.LENGTH_SHORT).show()
        }
    }

    // Reading Filter State
    var showFilterDialog by remember { mutableStateOf(false) }
    val filterActive = ReadingFilterManager.isFilterActiveState.value
    val filterIntensity = ReadingFilterManager.filterIntensityState.floatValue
    val filterColorIndex = ReadingFilterManager.filterColorIndexState.intValue

    val animatedFilterIntensity by animateFloatAsState(
        targetValue = if (filterActive) filterIntensity else 0f,
        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
        label = "filterIntensityAnimation"
    )

    // Image Upload launch actions
    val coverImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedUri = ImageStorageHelper.copyImageToInternalStorage(context, it) ?: it.toString()
            coverImageUri = savedUri
        }
    }

    val coverImage169PickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            val savedUri = ImageStorageHelper.copyImageToInternalStorage(context, it) ?: it.toString()
            coverImageUri169 = savedUri
        }
    }

    val multipleImagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            val copiedUris = uris.mapNotNull { ImageStorageHelper.copyImageToInternalStorage(context, it) }
            val merged = (visualNoteImageUris + copiedUris).distinct()
            visualNoteImageUris = merged
        }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarHeight = 56.dp
    val topBarEstimatedHeight = statusBarHeight + topBarHeight
    val readModeTopBarHeight = topBarEstimatedHeight

    LaunchedEffect(Unit) {
        com.example.ui.components.UserAnnotationStore.load(context)
    }

    val readerPrefs = remember { AppPreferencesManager.prefs(context, AppPrefStore.MAIN) }
    val allPassages = remember(zikirKey, arabicReading1, arabicReading2, turkishTranslation, virtuesAndSecrets) {
        com.example.ui.components.extractReaderPassages(
            zikirKey = zikirKey,
            arabicReading1 = arabicReading1,
            arabicReading2 = arabicReading2,
            turkishTranslation = turkishTranslation,
            virtuesAndSecrets = virtuesAndSecrets
        )
    }
    val initialResolvedMode = remember(zikirKey, openAtMode?.storageKey, allPassages) {
        val preferredMode = openAtMode ?: com.example.ui.components.loadPreferredReaderContentMode(context, zikirKey)
        if (allPassages.isNotEmpty() &&
            com.example.ui.components.filterPassagesForMode(allPassages, preferredMode).isEmpty()
        ) {
            listOf(
                com.example.ui.components.ReaderContentMode.ARAPCA,
                com.example.ui.components.ReaderContentMode.ANLAM,
                com.example.ui.components.ReaderContentMode.OKUNUSU
            ).firstOrNull { candidate ->
                com.example.ui.components.filterPassagesForMode(allPassages, candidate).isNotEmpty()
            } ?: preferredMode
        } else {
            preferredMode
        }
    }
    var contentMode by rememberSaveable(zikirKey, openAtMode?.storageKey) {
        mutableStateOf(initialResolvedMode)
    }
    LaunchedEffect(zikirKey, openAtMode?.storageKey, initialResolvedMode) {
        val preferredBefore = openAtMode ?: com.example.ui.components.loadPreferredReaderContentMode(context, zikirKey)
        val shouldPersistGlobal = (openAtMode != null && initialResolvedMode == openAtMode) ||
            (!com.example.ui.components.hasPreferredReaderContentMode(context) && initialResolvedMode == preferredBefore)
        com.example.ui.components.saveReaderContentMode(
            context = context,
            zikirKey = zikirKey,
            mode = initialResolvedMode,
            updateGlobalPreference = shouldPersistGlobal
        )
    }

    var currentPaginatedPages by remember(zikirKey, contentMode) {
        mutableStateOf<List<com.example.ui.components.BookReaderPage>>(emptyList())
    }
    var currentPaginatedPageIndex by remember(zikirKey, contentMode) { mutableIntStateOf(0) }
    var paginationWidthPx by remember(zikirKey) { mutableIntStateOf(0) }
    var paginationHeightPx by remember(zikirKey) { mutableIntStateOf(0) }
    var pageJumpNonce by remember { mutableIntStateOf(0) }
    var pageJumpRequest by remember(zikirKey) { mutableStateOf<com.example.ui.components.ExternalPageJumpRequest?>(null) }
    var showInReaderSearchDialog by remember(zikirKey) { mutableStateOf(false) }

    LaunchedEffect(
        zikirKey,
        cardTitle,
        cardNumber,
        currentCustomZikir?.id,
        contentMode,
        currentPaginatedPageIndex,
        currentPaginatedPages.size,
        hasBeenEdited
    ) {
        if (hasBeenEdited) {
            com.example.ui.components.saveLastReadSession(
                context = context,
                zikirKey = zikirKey,
                title = cardTitle.ifBlank { if (cardNumber != null) "$cardNumber. Bölüm" else "Not" },
                cardNumber = canonicalEsmaCardNumber ?: cardNumber,
                customZikirId = currentCustomZikir?.id,
                mode = contentMode,
                currentPage = currentPaginatedPageIndex,
                totalPages = currentPaginatedPages.size.coerceAtLeast(1)
            )
        }
    }
    LaunchedEffect(zikirKey, allPassages, isEditMode) {
        if (!isEditMode && allPassages.isNotEmpty() &&
            com.example.ui.components.filterPassagesForMode(allPassages, contentMode).isEmpty()
        ) {
            val fallbackMode = listOf(
                com.example.ui.components.ReaderContentMode.ARAPCA,
                com.example.ui.components.ReaderContentMode.ANLAM,
                com.example.ui.components.ReaderContentMode.OKUNUSU
            ).firstOrNull { candidate ->
                com.example.ui.components.filterPassagesForMode(allPassages, candidate).isNotEmpty()
            }
            if (fallbackMode != null && fallbackMode != contentMode) {
                contentMode = fallbackMode
                com.example.ui.components.saveReaderContentMode(
                    context = context,
                    zikirKey = zikirKey,
                    mode = fallbackMode,
                    updateGlobalPreference = false
                )
            }
        }
    }
    val readerModes = remember {
        listOf(
            com.example.ui.components.ReaderContentMode.ARAPCA,
            com.example.ui.components.ReaderContentMode.OKUNUSU,
            com.example.ui.components.ReaderContentMode.ANLAM
        )
    }
    val availableReaderModes = remember(allPassages) {
        if (allPassages.isEmpty()) {
            readerModes
        } else {
            val nonEmpty = readerModes.filter { mode ->
                com.example.ui.components.filterPassagesForMode(allPassages, mode).isNotEmpty()
            }
            if (nonEmpty.isNotEmpty()) nonEmpty else readerModes
        }
    }
    var isPaginatedScrolledAway by remember(zikirKey, contentMode) { mutableStateOf(false) }
    var isPaginatedScrollInProgress by remember(zikirKey, contentMode) { mutableStateOf(false) }

    val activeModeKey = contentMode.storageKey
    val titleAlignKey = remember(zikirKey) { "reader_align_title_$zikirKey" }
    val arabic1AlignKey = remember(zikirKey) { "reader_align_arabic1_$zikirKey" }
    val arabic2AlignKey = remember(zikirKey) { "reader_align_arabic2_$zikirKey" }
    val turkishAlignKey = remember(zikirKey) { "reader_align_turkish_$zikirKey" }
    val virtuesTrAlignKey = remember(zikirKey) { "reader_align_virtues_tr_$zikirKey" }
    val virtuesArAlignKey = remember(zikirKey) { "reader_align_virtues_ar_$zikirKey" }

    val isGlobalSpacing = ElementVisibilityManager.applyTextSpacingGlobally

    // Yazı boyutu, dikey kaydırma, satır ve harf aralığı her okuma modu (Arapça / Okunuşu / Anlam) için ayrı yönetilir
    var fontSizePx by rememberSaveable(activeModeKey) {
        mutableIntStateOf(com.example.ui.components.loadReaderFontSizePx(context, contentMode))
    }
    var normalTextVerticalOffsetDp by rememberSaveable(zikirKey, activeModeKey) {
        mutableIntStateOf(com.example.ui.components.loadReaderNormalVerticalOffsetDp(context, zikirKey, contentMode))
    }
    var fullTextVerticalOffsetDp by rememberSaveable(zikirKey, activeModeKey) {
        mutableIntStateOf(com.example.ui.components.loadReaderFullVerticalOffsetDp(context, zikirKey, contentMode))
    }
    var arabicLineSpacingOffset by rememberSaveable(zikirKey, activeModeKey) {
        mutableIntStateOf(com.example.ui.components.loadReaderLineSpacingOffset(context, zikirKey, contentMode))
    }
    var arabicLetterSpacingOffset by rememberSaveable(zikirKey, activeModeKey) {
        mutableFloatStateOf(com.example.ui.components.loadReaderLetterSpacingOffset(context, zikirKey, contentMode))
    }
    var noteFontSizePx by rememberSaveable {
        mutableIntStateOf(com.example.ui.components.loadNotePageFontSizePx(context))
    }
    var noteNormalTextVerticalOffsetDp by rememberSaveable(zikirKey) {
        mutableIntStateOf(com.example.ui.components.loadNotePageNormalVerticalOffsetDp(context, zikirKey))
    }
    var noteFullTextVerticalOffsetDp by rememberSaveable(zikirKey) {
        mutableIntStateOf(com.example.ui.components.loadNotePageFullVerticalOffsetDp(context, zikirKey))
    }
    var noteLineSpacingOffset by rememberSaveable(zikirKey) {
        mutableIntStateOf(com.example.ui.components.loadNotePageLineSpacingOffset(context, zikirKey))
    }
    var noteLetterSpacingOffset by rememberSaveable(zikirKey) {
        mutableFloatStateOf(com.example.ui.components.loadNotePageLetterSpacingOffset(context, zikirKey))
    }
    var isArabicThin by rememberSaveable { mutableStateOf(readerPrefs.getBoolean("arabic_font_weight_thin", false)) }
    var isFullScreenMode by rememberSaveable { mutableStateOf(false) }

    val effectiveFontSizePx = if (isGlobalSpacing) {
        ElementVisibilityManager.getGlobalFontSizePx(contentMode)
    } else {
        fontSizePx
    }
    val effectiveNormalTextVerticalOffsetDp = if (isGlobalSpacing) {
        ElementVisibilityManager.getGlobalNormalOffset(contentMode)
    } else {
        normalTextVerticalOffsetDp
    }
    val effectiveFullTextVerticalOffsetDp = if (isGlobalSpacing) {
        ElementVisibilityManager.getGlobalFullOffset(contentMode)
    } else {
        fullTextVerticalOffsetDp
    }
    val effectiveArabicLineSpacingOffset = if (isGlobalSpacing) {
        ElementVisibilityManager.getGlobalLineSpacing(contentMode)
    } else {
        arabicLineSpacingOffset
    }
    val effectiveArabicLetterSpacingOffset = if (isGlobalSpacing) {
        ElementVisibilityManager.getGlobalLetterSpacing(contentMode)
    } else {
        arabicLetterSpacingOffset
    }
    val effectiveNoteNormalTextVerticalOffsetDp = if (isGlobalSpacing) {
        ElementVisibilityManager.globalNotesNormalOffsetDp
    } else {
        noteNormalTextVerticalOffsetDp
    }
    val effectiveNoteFullTextVerticalOffsetDp = if (isGlobalSpacing) {
        ElementVisibilityManager.globalNotesFullOffsetDp
    } else {
        noteFullTextVerticalOffsetDp
    }
    val effectiveNoteLineSpacingOffset = if (isGlobalSpacing) {
        ElementVisibilityManager.globalNotesLineSpacingOffset
    } else {
        noteLineSpacingOffset
    }
    val effectiveNoteLetterSpacingOffset = if (isGlobalSpacing) {
        ElementVisibilityManager.globalNotesLetterSpacingOffset
    } else {
        noteLetterSpacingOffset
    }

    // Section specific text alignments (LEFT, CENTER, RIGHT)
    val titleAlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(titleAlignKey, "CENTER") ?: "CENTER") }
    var titleAlign by titleAlignState
    val arabic1AlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(arabic1AlignKey, "CENTER") ?: "CENTER") }
    var arabic1Align by arabic1AlignState
    val arabic2AlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(arabic2AlignKey, "CENTER") ?: "CENTER") }
    var arabic2Align by arabic2AlignState
    val turkishAlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(turkishAlignKey, "CENTER") ?: "CENTER") }
    var turkishAlign by turkishAlignState
    val virtuesTrAlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(virtuesTrAlignKey, "LEFT") ?: "LEFT") }
    var virtuesTrAlign by virtuesTrAlignState
    val virtuesArAlignState = rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString(virtuesArAlignKey, "CENTER") ?: "CENTER") }
    var virtuesArAlign by virtuesArAlignState

    val textVerticalOffsetDp = if (isFullScreenMode) effectiveFullTextVerticalOffsetDp else effectiveNormalTextVerticalOffsetDp
    val noteVerticalOffsetDp = if (isFullScreenMode) effectiveNoteFullTextVerticalOffsetDp else effectiveNoteNormalTextVerticalOffsetDp
    val isOnNotesPage by remember {
        derivedStateOf {
            currentPaginatedPages.getOrNull(currentPaginatedPageIndex)?.isNotesOnlyPage == true
        }
    }

    val animatedTopPadding by animateDpAsState(
        targetValue = if (isFullScreenMode) 16.dp else readModeTopBarHeight,
        label = "reader_top_padding"
    )

    // Page Paper Background Theme State is now drawn dynamically on-demand using
    // our highly optimized .filterBackground() modifier which bypasses recomposition entirely.
    
    val transliterationTextColor = Color(0xFF475569)
    val translationTextColor = Color(0xFF334155)
    val paragraphTextColor = Color(0xFF334155)
    val arabicTextColor = try {
        Color(android.graphics.Color.parseColor(selectedArabicTextColor))
    } catch (e: Exception) {
        Color(0xFF0F172A)
    }

    val themeColorHex = remember(themeColor) {
        String.format("#%02X%02X%02X", (themeColor.red * 255).toInt(), (themeColor.green * 255).toInt(), (themeColor.blue * 255).toInt())
    }

    val editScrollState = rememberScrollState()

    // Scroll state trigger
    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            if (isEditMode) {
                editScrollState.value > 0
            } else {
                isPaginatedScrolledAway
            }
        }
    }

    val isReaderScrollInProgress = isPaginatedScrollInProgress || editScrollState.isScrollInProgress || isActivityScrolling

    LaunchedEffect(isReaderScrollInProgress) {
        com.example.MainActivity.isGlobalScrolling = isReaderScrollInProgress
    }

    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val doHaptic = { AppHaptics.performClick(view, haptic) }

    val keepScreenOnDuringReading = ElementVisibilityManager.keepScreenOnDuringReading
    DisposableEffect(keepScreenOnDuringReading, view) {
        view.keepScreenOn = keepScreenOnDuringReading
        onDispose {
            view.keepScreenOn = false
        }
    }

    LaunchedEffect(isFullScreenMode, isScrolledAwayFromTop, showCategoryPlacementScreen, showImageViewer, isEditMode) {
        if (showCategoryPlacementScreen || showImageViewer) return@LaunchedEffect
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        val targetLightStatusBars = !isScrolledAwayFromTop
        insetsController.isAppearanceLightStatusBars = targetLightStatusBars
        if (isFullScreenMode && !isEditMode) {
            insetsController.hide(WindowInsetsCompat.Type.statusBars())
            insetsController.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        } else {
            insetsController.show(WindowInsetsCompat.Type.statusBars())
        }
    }

    LaunchedEffect(isEditMode, showCategoryPlacementScreen, showImageViewer, showDeleteDialog, zikirId) {
        if (isEditMode || showCategoryPlacementScreen || showImageViewer || showDeleteDialog) {
            selectionState = com.example.ui.components.TextSelectionState()
        }
    }

    LaunchedEffect(zikirId) {
        selectionState = com.example.ui.components.TextSelectionState()
    }

    DisposableEffect(Unit) {
        onDispose {
            val window = (context as? Activity)?.window
            if (window != null) {
                val insetsController = WindowCompat.getInsetsController(window, view)
                insetsController.show(WindowInsetsCompat.Type.statusBars())
                insetsController.isAppearanceLightStatusBars = true
            }
        }
    }

    // Keskin ve hızlı geçişler
    val topBarBgColor = Color.Transparent
    val shadowAlpha = if (isScrolledAwayFromTop) 1f else 0f
    val topBarContentColor = if (isScrolledAwayFromTop) Color.White else Color(0xFF0F172A)
    val iconColorByScroll = if (isScrolledAwayFromTop) Color.White else Color(0xFF0F172A)
    val currentSelectionState by rememberUpdatedState(selectionState)
    val currentIsNoteEditMode by rememberUpdatedState(isNoteEditMode)

    val currentArabicFontFamily = LocalArabicFontFamily.current
    val currentTurkishFontFamily = LocalTurkishFontFamily.current
    val readerStyleConfig = remember(
        currentArabicFontFamily,
        currentTurkishFontFamily,
        effectiveFontSizePx,
        effectiveArabicLineSpacingOffset,
        effectiveArabicLetterSpacingOffset,
        arabicTextColor,
        transliterationTextColor,
        translationTextColor,
        paragraphTextColor,
        arabic1Align,
        arabic2Align,
        turkishAlign,
        virtuesTrAlign,
        virtuesArAlign,
        localSeparatorStyle,
        localSeparatorSize,
        localSeparatorColorId,
        themeColor
    ) {
        com.example.ui.components.ReaderStyleConfig(
            arabicFontFamily = currentArabicFontFamily,
            turkishFontFamily = currentTurkishFontFamily,
            fontSizePx = effectiveFontSizePx,
            effectiveArabicLineSpacingOffset = effectiveArabicLineSpacingOffset,
            effectiveArabicLetterSpacingOffset = effectiveArabicLetterSpacingOffset,
            arabicTextColor = arabicTextColor,
            transliterationTextColor = transliterationTextColor,
            translationTextColor = translationTextColor,
            paragraphTextColor = paragraphTextColor,
            arabic1Align = arabic1Align,
            arabic2Align = arabic2Align,
            turkishAlign = turkishAlign,
            virtuesTrAlign = virtuesTrAlign,
            virtuesArAlign = virtuesArAlign,
            separatorStyle = localSeparatorStyle,
            separatorSize = localSeparatorSize,
            separatorColorId = localSeparatorColorId,
            themeColor = themeColor
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(if (isEditMode) Modifier.imePadding() else Modifier)
            .pointerInput(Unit) {
                detectTapGestures {
                    if (currentSelectionState.isSelected || currentSelectionState.editingAnnotationId != null) {
                        selectionState = TextSelectionState()
                    } else if (!isEditMode && !currentIsNoteEditMode) {
                        isFullScreenMode = !isFullScreenMode
                    }
                }
            }
            .filterBackground(
                filterActiveProvider = { animatedFilterIntensity > 0.001f },
                filterColorIndexProvider = { filterColorIndex },
                filterIntensityProvider = { animatedFilterIntensity }
            )
    ) {
        if (isEditMode) {
            ReaderEditModeContent(
                editScrollState = editScrollState,
                topBarEstimatedHeight = topBarEstimatedHeight,
                themeColor = themeColor,
                filterActive = filterActive,
                context = context,
                readerPrefs = readerPrefs,
                cardNumber = cardNumber,
                zikirKey = zikirKey,
                zikirId = zikirId,
                onEditZikir = onEditZikir,
                isEditModeState = isEditModeState,
                hasBeenEditedState = hasBeenEditedState,
                currentCustomZikirState = currentCustomZikirState,
                cardTitleState = cardTitleState,
                cardSubtitle = cardSubtitle,
                customNumberTextState = customNumberTextState,
                arabicReading1State = arabicReading1State,
                arabicReading2State = arabicReading2State,
                turkishTranslationState = turkishTranslationState,
                virtuesAndSecretsState = virtuesAndSecretsState,
                userNoteText = userNoteText,
                coverImageUriState = coverImageUriState,
                coverImageUri169State = coverImageUri169State,
                visualNoteImageUrisState = visualNoteImageUrisState,
                selectedArabicTextColorState = selectedArabicTextColorState,
                localSeparatorStyleState = localSeparatorStyleState,
                localSeparatorSizeState = localSeparatorSizeState,
                localSeparatorColorIdState = localSeparatorColorIdState,
                titleAlignState = titleAlignState,
                arabic1AlignState = arabic1AlignState,
                arabic2AlignState = arabic2AlignState,
                turkishAlignState = turkishAlignState,
                virtuesTrAlignState = virtuesTrAlignState,
                virtuesArAlignState = virtuesArAlignState,
                titleAlignKey = titleAlignKey,
                arabic1AlignKey = arabic1AlignKey,
                arabic2AlignKey = arabic2AlignKey,
                turkishAlignKey = turkishAlignKey,
                virtuesTrAlignKey = virtuesTrAlignKey,
                virtuesArAlignKey = virtuesArAlignKey,
                coverImagePickerLauncher = coverImagePickerLauncher,
                coverImage169PickerLauncher = coverImage169PickerLauncher,
                multipleImagePickerLauncher = multipleImagePickerLauncher
            )


        } else {
            val virtuesBlocks = remember(virtuesAndSecrets) { parseVirtuesAndSecrets(virtuesAndSecrets) }

            LaunchedEffect(arabicReading1, virtuesAndSecrets, localSeparatorStyle, localSeparatorSize, localSeparatorColorId) {
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Default) {
                    prewarmReaderContentCache(
                        arabicReading1 = arabicReading1,
                        virtuesAndSecrets = virtuesAndSecrets,
                        overrideStyle = localSeparatorStyle,
                        overrideSize = localSeparatorSize,
                        overrideColorId = localSeparatorColorId,
                        isVirtuesCleaned = true
                    )
                }
            }

        // --- MAIN PAGINATED BOOK READ MODE LAYOUT ---
            key(zikirKey) {
                com.example.ui.components.PaginatedBookReader(
                    zikirKey = zikirKey,
                    hasBeenEdited = hasBeenEdited,
                    allPassages = allPassages,
                    contentMode = contentMode,
                    styleConfig = readerStyleConfig,
                    selectionState = selectionState,
                    onSelectionChange = { selectionState = it },
                    onClearSelection = { selectionState = TextSelectionState() },
                    isEditMode = isEditMode,
                    isFullScreenMode = isFullScreenMode,
                    onToggleFullScreen = { isFullScreenMode = !isFullScreenMode },
                    isActivityScrolling = isActivityScrolling,
                    topPadding = animatedTopPadding,
                    textVerticalOffsetDp = textVerticalOffsetDp,
                    themeColor = themeColor,
                    visualNoteImageUris = visualNoteImageUris,
                    onImageClick = { idx ->
                        selectedImageIndex = idx
                        showImageViewer = true
                    },
                    userNoteText = userNoteText,
                    isNoteEditMode = isNoteEditMode,
                    onUserNoteChange = { userNoteText = it },
                    onNoteEditToggleSave = {
                        doHaptic()
                        if (isNoteEditMode) {
                            if (currentCustomZikir != null) {
                                val updated = currentCustomZikir!!.copy(userNote = userNoteText)
                                currentCustomZikir = updated
                                onEditZikir?.invoke(updated)
                            } else if (cardNumber != null) {
                                val current = ZikirDataStore.getData(cardNumber)
                                val updated = current.copy(userNote = userNoteText)
                                ZikirDataStore.setAllData(cardNumber, updated)
                                saveZikirUserData(context, cardNumber, updated)
                                CategoryDataStore.syncCoreEsmaToAllCategories(cardNumber, updated, selectedArabicTextColor)
                            }
                        }
                        isNoteEditMode = !isNoteEditMode
                    },
                    onScrollSignalsChanged = { scrolledAway, inProgress ->
                        isPaginatedScrolledAway = scrolledAway
                        isPaginatedScrollInProgress = inProgress
                    },
                    onSelectMode = { newMode ->
                        if (contentMode != newMode) {
                            doHaptic()
                            selectionState = TextSelectionState()
                            contentMode = newMode
                            com.example.ui.components.saveReaderContentMode(context, zikirKey, newMode)
                        }
                    },
                    externalPageJumpRequest = pageJumpRequest,
                    onPagesUpdated = { pgs, idx ->
                        currentPaginatedPages = pgs
                        currentPaginatedPageIndex = idx
                    },
                    onPaginationMetricsChanged = { wPx, hPx ->
                        paginationWidthPx = wPx
                        paginationHeightPx = hPx
                    },
                    dailyHizbCardNumber = if (ZikirDataStore.CORE_CARD_COUNT > 0) {
                        canonicalEsmaCardNumber ?: cardNumber
                    } else {
                        null
                    },
                    onNextSection = onNextSection,
                    onPreviousSection = onPreviousSection,
                    openAtFirstPage = openAtFirstPage,
                    openAtLastPage = openAtLastPage,
                    openAtPage = openAtPage,
                    openAtBookmark = openAtBookmark,
                    noteFontSizePx = noteFontSizePx,
                    noteLineSpacingOffset = effectiveNoteLineSpacingOffset,
                    noteLetterSpacingOffset = effectiveNoteLetterSpacingOffset,
                    noteVerticalOffsetDp = noteVerticalOffsetDp,
                    trackerCardNumber = canonicalEsmaCardNumber ?: cardNumber
                )
            }
        }

        val onSelectReaderMode: (com.example.ui.components.ReaderContentMode) -> Unit = { newMode ->
            if (contentMode != newMode) {
                doHaptic()
                selectionState = TextSelectionState()
                contentMode = newMode
                com.example.ui.components.saveReaderContentMode(context, zikirKey, newMode)
            }
        }
        val onOpenReaderCategory: () -> Unit = {
            doHaptic()
            selectionState = TextSelectionState()
            showCategoryPlacementScreen = true
        }
        val onChangeReaderFontSize: (Int) -> Unit = { delta ->
            doHaptic()
            if (isOnNotesPage) {
                val updated = (noteFontSizePx + delta).coerceIn(28, 68)
                noteFontSizePx = updated
                com.example.ui.components.saveNotePageFontSizePx(context, updated)
            } else {
                val updated = (effectiveFontSizePx + delta).coerceIn(28, 68)
                fontSizePx = updated
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalFontSizePx(context, contentMode, updated)
                }
                com.example.ui.components.saveReaderFontSizePx(context, contentMode, updated)
            }
        }
        val onResetReaderFontSize: () -> Unit = {
            doHaptic()
            val reset = com.example.ui.components.REFERENCE_PAGINATION_FONT_SIZE_PX
            if (isOnNotesPage) {
                noteFontSizePx = reset
                com.example.ui.components.saveNotePageFontSizePx(context, reset)
            } else {
                fontSizePx = reset
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalFontSizePx(context, contentMode, reset)
                }
                com.example.ui.components.saveReaderFontSizePx(context, contentMode, reset)
            }
        }
        val onChangeReaderLetterSpacing: (Float) -> Unit = { delta ->
            doHaptic()
            if (isOnNotesPage) {
                val newOffset = (effectiveNoteLetterSpacingOffset + delta).coerceIn(-5.0f, 25.0f)
                noteLetterSpacingOffset = newOffset
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNotesLetterSpacing(context, newOffset)
                }
                com.example.ui.components.saveNotePageLetterSpacingOffset(context, zikirKey, newOffset)
            } else {
                val newOffset = (effectiveArabicLetterSpacingOffset + delta).coerceIn(-5.0f, 25.0f)
                arabicLetterSpacingOffset = newOffset
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalLetterSpacing(context, contentMode, newOffset)
                }
                com.example.ui.components.saveReaderLetterSpacingOffset(context, zikirKey, contentMode, newOffset)
            }
        }
        val onResetReaderLetterSpacing: () -> Unit = {
            doHaptic()
            if (isOnNotesPage) {
                noteLetterSpacingOffset = 0f
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNotesLetterSpacing(context, 0f)
                }
                com.example.ui.components.saveNotePageLetterSpacingOffset(context, zikirKey, 0f)
            } else {
                arabicLetterSpacingOffset = 0f
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalLetterSpacing(context, contentMode, 0f)
                }
                com.example.ui.components.saveReaderLetterSpacingOffset(context, zikirKey, contentMode, 0f)
            }
        }
        val onChangeReaderLineSpacing: (Int) -> Unit = { delta ->
            doHaptic()
            if (isOnNotesPage) {
                val newSpacing = (effectiveNoteLineSpacingOffset + delta).coerceIn(-24, 60)
                noteLineSpacingOffset = newSpacing
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNotesLineSpacing(context, newSpacing)
                }
                com.example.ui.components.saveNotePageLineSpacingOffset(context, zikirKey, newSpacing)
            } else {
                val newSpacing = (effectiveArabicLineSpacingOffset + delta).coerceIn(-24, 60)
                arabicLineSpacingOffset = newSpacing
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalLineSpacing(context, contentMode, newSpacing)
                }
                com.example.ui.components.saveReaderLineSpacingOffset(context, zikirKey, contentMode, newSpacing)
            }
        }
        val onResetReaderLineSpacing: () -> Unit = {
            doHaptic()
            if (isOnNotesPage) {
                noteLineSpacingOffset = 0
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNotesLineSpacing(context, 0)
                }
                com.example.ui.components.saveNotePageLineSpacingOffset(context, zikirKey, 0)
            } else {
                arabicLineSpacingOffset = 0
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalLineSpacing(context, contentMode, 0)
                }
                com.example.ui.components.saveReaderLineSpacingOffset(context, zikirKey, contentMode, 0)
            }
        }
        val onChangeReaderVerticalOffset: (Int) -> Unit = { delta ->
            doHaptic()
            if (isOnNotesPage) {
                if (isFullScreenMode) {
                    val newOffset = effectiveNoteFullTextVerticalOffsetDp + delta
                    noteFullTextVerticalOffsetDp = newOffset
                    if (isGlobalSpacing) {
                        ElementVisibilityManager.updateGlobalNotesFullOffset(context, newOffset)
                    }
                    com.example.ui.components.saveNotePageFullVerticalOffsetDp(context, zikirKey, newOffset)
                } else {
                    val newOffset = effectiveNoteNormalTextVerticalOffsetDp + delta
                    noteNormalTextVerticalOffsetDp = newOffset
                    if (isGlobalSpacing) {
                        ElementVisibilityManager.updateGlobalNotesNormalOffset(context, newOffset)
                    }
                    com.example.ui.components.saveNotePageNormalVerticalOffsetDp(context, zikirKey, newOffset)
                }
            } else if (isFullScreenMode) {
                val newOffset = effectiveFullTextVerticalOffsetDp + delta
                fullTextVerticalOffsetDp = newOffset
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalFullOffset(context, contentMode, newOffset)
                }
                com.example.ui.components.saveReaderFullVerticalOffsetDp(context, zikirKey, contentMode, newOffset)
            } else {
                val newOffset = effectiveNormalTextVerticalOffsetDp + delta
                normalTextVerticalOffsetDp = newOffset
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNormalOffset(context, contentMode, newOffset)
                }
                com.example.ui.components.saveReaderNormalVerticalOffsetDp(context, zikirKey, contentMode, newOffset)
            }
        }
        val onResetReaderVerticalOffset: () -> Unit = {
            doHaptic()
            if (isOnNotesPage) {
                if (isFullScreenMode) {
                    noteFullTextVerticalOffsetDp = 0
                    if (isGlobalSpacing) {
                        ElementVisibilityManager.updateGlobalNotesFullOffset(context, 0)
                    }
                    com.example.ui.components.saveNotePageFullVerticalOffsetDp(context, zikirKey, 0)
                } else {
                    noteNormalTextVerticalOffsetDp = 0
                    if (isGlobalSpacing) {
                        ElementVisibilityManager.updateGlobalNotesNormalOffset(context, 0)
                    }
                    com.example.ui.components.saveNotePageNormalVerticalOffsetDp(context, zikirKey, 0)
                }
            } else if (isFullScreenMode) {
                fullTextVerticalOffsetDp = 0
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalFullOffset(context, contentMode, 0)
                }
                com.example.ui.components.saveReaderFullVerticalOffsetDp(context, zikirKey, contentMode, 0)
            } else {
                normalTextVerticalOffsetDp = 0
                if (isGlobalSpacing) {
                    ElementVisibilityManager.updateGlobalNormalOffset(context, contentMode, 0)
                }
                com.example.ui.components.saveReaderNormalVerticalOffsetDp(context, zikirKey, contentMode, 0)
            }
        }


        val activeToolsScopeKey = if (isOnNotesPage) "notes" else contentMode.storageKey
        val activeToolsFontSizePx = if (isOnNotesPage) noteFontSizePx else effectiveFontSizePx
        val activeToolsLetterSpacingOffset = if (isOnNotesPage) effectiveNoteLetterSpacingOffset else effectiveArabicLetterSpacingOffset
        val activeToolsLineSpacingOffset = if (isOnNotesPage) effectiveNoteLineSpacingOffset else effectiveArabicLineSpacingOffset
        val activeToolsVerticalOffsetDp = if (isOnNotesPage) noteVerticalOffsetDp else textVerticalOffsetDp

        AttachReaderControllersBridge(
            zikirKey = zikirKey,
            isEditMode = isEditMode,
            isModalOverlayOpen = showCategoryPlacementScreen || showImageViewer || showDeleteDialog || showInReaderSearchDialog,
            contentMode = contentMode,
            activeToolsScopeKey = activeToolsScopeKey,
            availableReaderModes = availableReaderModes,
            fontSizePx = activeToolsFontSizePx,
            effectiveArabicLetterSpacingOffset = activeToolsLetterSpacingOffset,
            effectiveArabicLineSpacingOffset = activeToolsLineSpacingOffset,
            textVerticalOffsetDp = activeToolsVerticalOffsetDp,
            keepScreenOn = ElementVisibilityManager.keepScreenOnDuringReading,
            showMiniCounter = ElementVisibilityManager.showMiniCounter,
            onToggleKeepScreenOn = {
                doHaptic()
                val next = !ElementVisibilityManager.keepScreenOnDuringReading
                ElementVisibilityManager.updateKeepScreenOnDuringReading(context, next)
                Toast.makeText(
                    context,
                    if (next) "Okuma sırasında ekran açık tutulacak" else "Ekran açık tutma kapatıldı",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onToggleMiniCounter = {
                doHaptic()
                val next = !ElementVisibilityManager.showMiniCounter
                ElementVisibilityManager.updateShowMiniCounter(context, next)
            },
            onSelectMode = onSelectReaderMode,
            onOpenCategory = onOpenReaderCategory,
            onOpenSearch = {
                doHaptic()
                selectionState = TextSelectionState()
                showInReaderSearchDialog = true
            },
            onChangeFontSize = onChangeReaderFontSize,
            onResetFontSize = onResetReaderFontSize,
            onChangeLetterSpacing = onChangeReaderLetterSpacing,
            onResetLetterSpacing = onResetReaderLetterSpacing,
            onChangeLineSpacing = onChangeReaderLineSpacing,
            onResetLineSpacing = onResetReaderLineSpacing,
            onChangeVerticalOffset = onChangeReaderVerticalOffset,
            onResetVerticalOffset = onResetReaderVerticalOffset
        )

        ReaderTopOverlayBar(
            isFullScreenMode = isFullScreenMode,
            isEditMode = isEditMode,
            isScrolledAwayFromTop = isScrolledAwayFromTop,
            topBarEstimatedHeight = topBarEstimatedHeight,
            readModeTopBarHeight = readModeTopBarHeight,
            topBarHeight = topBarHeight,
            shadowAlpha = shadowAlpha,
            topBarContentColor = topBarContentColor,
            iconColorByScroll = iconColorByScroll,
            themeColor = themeColor,
            hasNotificationEnabled = currentNotification?.isEnabled == true,
            showDeleteAction = ElementVisibilityManager.showDeleteButton && onDeleteZikir != null,
            filterActive = filterActive,
            filterColor = ReadingFilterManager.filterColors[filterColorIndex],
            onSaveEdit = {
                isEditMode = false
                hasBeenEdited = true
                saveReaderZikirChanges(
                    context = context,
                    zikirKey = zikirKey,
                    cardNumber = cardNumber,
                    currentCustomZikirState = currentCustomZikirState,
                    onEditZikir = onEditZikir,
                    cardTitle = cardTitle,
                    cardSubtitle = cardSubtitle,
                    customNumberText = customNumberText,
                    arabicReading1 = arabicReading1,
                    arabicReading2 = arabicReading2,
                    turkishTranslation = turkishTranslation,
                    virtuesAndSecrets = virtuesAndSecrets,
                    userNoteText = userNoteText,
                    coverImageUri = coverImageUri,
                    coverImageUri169 = coverImageUri169,
                    visualNoteImageUris = visualNoteImageUris,
                    selectedArabicTextColor = selectedArabicTextColor,
                    localSeparatorStyle = localSeparatorStyle,
                    localSeparatorSize = localSeparatorSize,
                    localSeparatorColorId = localSeparatorColorId,
                    saveSeparators = false
                )
            },
            onEnterEditMode = {
                isEditMode = true
                selectionState = TextSelectionState()
            },
            onDeleteClick = { showDeleteDialog = true },
            onNotificationClick = {
                doHaptic()
                globalNotificationsEnabled = ZikirReminderManager.isGlobalNotificationsEnabled(context)
                currentNotification = if (zikirId.isNotEmpty()) {
                    ZikirReminderManager.getNotifications(context).find { it.id == zikirId }
                } else null
                showPageReminderDialog = true
            },
            onSearchClick = {
                doHaptic()
                selectionState = TextSelectionState()
                showInReaderSearchDialog = true
            },
            onFilterClick = { showFilterDialog = true },
            onCloseClick = {
                if (isEditMode) {
                    isEditMode = false
                } else {
                    onBack()
                }
            }
        )

        val isCounterVisible = ElementVisibilityManager.showMiniCounter &&
            !isEditMode &&
            !isNoteEditMode &&
            !showCategoryPlacementScreen &&
            !showImageViewer &&
            !showDeleteDialog &&
            !showInReaderSearchDialog &&
            !showFilterDialog

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(25f)
        ) {
            val density = LocalDensity.current
            val counterConfig = com.example.ui.components.ZikirCounterPreferences.config
            val containerWidthPx = constraints.maxWidth.toFloat()
            val containerHeightPx = constraints.maxHeight.toFloat()
            val statusBarTopPx = WindowInsets.statusBars.getTop(density).toFloat()
            val navBarBottomPx = WindowInsets.navigationBars.getBottom(density).toFloat()
            val cardWidthPx = containerWidthPx * counterConfig.widthFraction.coerceIn(0.60f, 1.0f)
            val cardHeightPx = with(density) { counterConfig.heightDp.coerceIn(82f, 196f).dp.toPx() }
            val defaultBottomMarginPx = with(density) { 52.dp.toPx() }
            val safeMarginPx = with(density) { 4.dp.toPx() }

            val availX = (containerWidthPx - cardWidthPx).coerceAtLeast(0f)
            val minY = statusBarTopPx + safeMarginPx
            val maxY = (containerHeightPx - navBarBottomPx - cardHeightPx - safeMarginPx).coerceAtLeast(minY)
            val availY = (maxY - minY).coerceAtLeast(0f)

            val isLocked = counterConfig.isPositionLocked
            val savedX = if (isLocked) {
                availX * 0.5f
            } else {
                availX * counterConfig.posXFraction.coerceIn(0f, 1f)
            }
            val savedY = if (isLocked || counterConfig.posYFraction < 0f) {
                (maxY - defaultBottomMarginPx).coerceIn(minY, maxY)
            } else {
                (minY + availY * counterConfig.posYFraction.coerceIn(0f, 1f)).coerceIn(minY, maxY)
            }

            var isDragging by remember { mutableStateOf(false) }
            var dragX by remember { mutableFloatStateOf(savedX) }
            var dragY by remember { mutableFloatStateOf(savedY) }

            LaunchedEffect(savedX, savedY, isDragging, isLocked) {
                if (!isDragging || isLocked) {
                    isDragging = false
                    dragX = savedX
                    dragY = savedY
                }
            }

            val displayX = if (!isLocked && isDragging) dragX else savedX
            val displayY = if (!isLocked && isDragging) dragY else savedY

            AnimatedVisibility(
                visible = isCounterVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .offset { IntOffset(displayX.roundToInt(), displayY.roundToInt()) }
            ) {
                com.example.ui.components.ZikirmatikReaderCounter(
                    title = "Tekrar Sayacı",
                    counterKey = zikirKey,
                    centerInParent = false,
                    maxAvailableWidth = maxWidth,
                    onDragDelta = if (isLocked) null else { delta ->
                        if (!isDragging) {
                            dragX = savedX
                            dragY = savedY
                            isDragging = true
                        }
                        dragX = (dragX + delta.x).coerceIn(0f, availX)
                        dragY = (dragY + delta.y).coerceIn(minY, maxY)
                    },
                    onDragEnd = if (isLocked) null else {
                        {
                            val nextXFrac = if (availX > 0f) (dragX / availX).coerceIn(0f, 1f) else 0.5f
                            val nextYFrac = if (availY > 0f) ((dragY - minY) / availY).coerceIn(0f, 1f) else 1f
                            isDragging = false
                            com.example.ui.components.ZikirCounterPreferences.setPosition(
                                context,
                                nextXFrac,
                                nextYFrac
                            )
                        }
                    },
                    onDismiss = {
                        ElementVisibilityManager.updateShowMiniCounter(context, false)
                    }
                )
            }
        }

        com.example.ui.components.GlobalAdvancedSelectionToolbar(
            selectionState = selectionState,
            onSelectionChange = { selectionState = it },
            onClearSelection = { selectionState = com.example.ui.components.TextSelectionState() },
            isScrollInProgress = isReaderScrollInProgress,
            visible = !isEditMode && !showCategoryPlacementScreen && !showImageViewer && !showDeleteDialog && !showFilterDialog && !showInReaderSearchDialog,
            zikirKey = zikirKey,
            contentMode = contentMode,
            currentPages = currentPaginatedPages,
            currentPageIndex = currentPaginatedPageIndex
        )

        ReaderModalOverlays(
            showInReaderSearchDialog = showInReaderSearchDialog,
            isEditMode = isEditMode,
            zikirKey = zikirKey,
            cardTitle = cardTitle,
            allPassages = allPassages,
            hasBeenEdited = hasBeenEdited,
            styleConfig = readerStyleConfig,
            paginationWidthPx = paginationWidthPx,
            paginationHeightPx = paginationHeightPx,
            userNoteText = userNoteText,
            currentPaginatedPages = currentPaginatedPages,
            contentMode = contentMode,
            themeColor = themeColor,
            onSelectSearchResult = { targetMode, targetIdx ->
                if (contentMode != targetMode) {
                    selectionState = TextSelectionState()
                    contentMode = targetMode
                    com.example.ui.components.saveReaderContentMode(context, zikirKey, targetMode)
                }
                pageJumpNonce++
                pageJumpRequest = com.example.ui.components.ExternalPageJumpRequest(
                    targetMode = targetMode,
                    targetPageIndex = targetIdx,
                    nonce = pageJumpNonce
                )
            },
            onDismissSearch = { showInReaderSearchDialog = false },
            showFilterDialog = showFilterDialog,
            topBarEstimatedHeight = topBarEstimatedHeight,
            filterActive = filterActive,
            filterIntensity = filterIntensity,
            filterColorIndex = filterColorIndex,
            onFilterActiveChange = { ReadingFilterManager.setFilterActive(context, it) },
            onFilterIntensityChange = { ReadingFilterManager.setIntensity(context, it) },
            onFilterColorIndexChange = { ReadingFilterManager.setColorIndex(context, it) },
            onDismissFilter = { showFilterDialog = false },
            showImageViewer = showImageViewer,
            visualNoteImageUris = visualNoteImageUris,
            selectedImageIndex = selectedImageIndex,
            onDismissImageViewer = { showImageViewer = false },
            showDeleteDialog = showDeleteDialog,
            onConfirmDelete = {
                showDeleteDialog = false
                onDeleteZikir?.invoke(zikirId)
                onBack()
            },
            onDismissDelete = { showDeleteDialog = false },
            showCategoryPlacementScreen = showCategoryPlacementScreen,
            categoryPlacementData = CategoryPlacementData(
                cardNumber = cardNumber,
                customZikir = currentCustomZikir,
                currentTitle = cardTitle,
                currentCardSubtitle = cardSubtitle,
                currentArabic1 = arabicReading1,
                currentArabic2 = arabicReading2,
                currentTurkish = turkishTranslation,
                currentVirtues = virtuesAndSecrets,
                currentUserNote = userNoteText,
                currentCoverImageUri = coverImageUri,
                currentCoverImageUri169 = coverImageUri169,
                currentVisualNotes = visualNoteImageUris
            ),
            onDismissCategoryPlacement = { showCategoryPlacementScreen = false }
        )

        if (showPageReminderDialog) {
            com.example.ui.components.PageReminderConfigDialog(
                title = cardTitle,
                existingNotification = currentNotification,
                themeColor = themeColor,
                globalNotificationsEnabled = globalNotificationsEnabled,
                onEnableGlobalNotifications = {
                    ZikirReminderManager.setGlobalNotificationsEnabled(context, true)
                    globalNotificationsEnabled = true
                },
                onSave = { scheduleType, hour, minute ->
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                    ) {
                        pendingSaveSchedule = Triple(scheduleType, hour, minute)
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        applyPageReminderSave(scheduleType, hour, minute)
                    }
                },
                onDisable = {
                    if (zikirId.isNotEmpty()) {
                        ZikirReminderManager.deleteNotification(context, zikirId)
                    }
                    currentNotification = null
                    showPageReminderDialog = false
                    Toast.makeText(context, "Bu bölüm için hatırlatıcı kapatıldı", Toast.LENGTH_SHORT).show()
                },
                onDismiss = { showPageReminderDialog = false }
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CustomZikirReaderScreen(
    zikir: CustomZikir,
    themeColor: Color,
    onEditZikir: (CustomZikir) -> Unit,
    onDeleteZikir: (String) -> Unit,
    onBack: () -> Unit,
    isActivityScrolling: Boolean = false,
    onNextSection: (() -> Unit)? = null,
    onPreviousSection: (() -> Unit)? = null,
    openAtFirstPage: Boolean = false,
    openAtLastPage: Boolean = false,
    openAtMode: com.example.ui.components.ReaderContentMode? = null,
    openAtPage: Int? = null,
    openAtBookmark: Boolean = false,
    modifier: Modifier = Modifier
) {
    ReaderScreen(
        zikir = zikir,
        themeColor = themeColor,
        onEditZikir = onEditZikir,
        onDeleteZikir = onDeleteZikir,
        onBack = onBack,
        isActivityScrolling = isActivityScrolling,
        onNextSection = onNextSection,
        onPreviousSection = onPreviousSection,
        openAtFirstPage = openAtFirstPage,
        openAtLastPage = openAtLastPage,
        openAtMode = openAtMode,
        openAtPage = openAtPage,
        openAtBookmark = openAtBookmark,
        modifier = modifier
    )
}



