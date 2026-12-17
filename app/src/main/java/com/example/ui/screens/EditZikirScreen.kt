@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.components.SectionAlignmentSelector
import com.example.ui.components.SubPageTopBar
import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.components.getArabicTextAlign
import com.example.ui.components.getTurkishTextAlign

/**
 * Edit / Create New Zikir Screen ("YENİ ZİKİR")
 * Exact replica of ReaderScreen's editing form layout with "YENİ ZİKİR" title
 */
@Composable
fun EditZikirScreen(
    themeColor: Color,
    initialZikir: CustomZikir? = null,
    onSaveZikir: (CustomZikir) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val context = LocalContext.current
    BackHandler { onBack() }

    var cardTitle by rememberSaveable { mutableStateOf(initialZikir?.title ?: "") }
    var cardSubtitle by rememberSaveable { mutableStateOf(initialZikir?.cardSubtitle ?: "") }
    var customNumber by rememberSaveable { mutableStateOf(initialZikir?.customNumber ?: "") }
    var arabicReading1 by rememberSaveable {
        val raw = if (initialZikir == null) {
            "بِسْمِ اللّٰهِ الرَّحْمٰنِ الرَّحِيْمِ"
        } else {
            initialZikir.arabicReading1
        }
        mutableStateOf(if (raw.isNotEmpty()) enrichHtmlWithColorTags(raw, "#E53935") else "")
    }
    var arabicReading2 by rememberSaveable {
        val raw = initialZikir?.arabicReading2 ?: ""
        mutableStateOf(if (raw.isNotEmpty()) enrichHtmlWithColorTags(raw, "#E53935") else "")
    }
    var turkishTranslation by rememberSaveable { mutableStateOf(initialZikir?.turkishTranslation ?: "") }
    var virtuesAndSecrets by rememberSaveable {
        val raw = initialZikir?.virtuesAndSecrets ?: ""
        val cleaned = raw.replace(Regex("^<div style=\"[^\"]*\">"), "").removeSuffix("</div>").trim()
        mutableStateOf(enrichHtmlWithColorTags(cleaned, "#E53935"))
    }
    var coverImageUri by rememberSaveable { mutableStateOf(initialZikir?.coverImageUri) }
    var coverImageUri169 by rememberSaveable { mutableStateOf(initialZikir?.coverImageUri169) }
    var visualNoteImageUris by rememberSaveable { mutableStateOf(initialZikir?.visualNoteImageUris ?: emptyList()) }
    var showClearVisualNotesConfirmDialog by remember { mutableStateOf(false) }
    var selectedArabicTextColor by rememberSaveable { mutableStateOf(initialZikir?.selectedArabicTextColor ?: "#334155") }

    val zikirKey = remember(initialZikir) { initialZikir?.id ?: "new_zikir_${System.currentTimeMillis()}" }
    val readerPrefs = remember { AppPreferencesManager.prefs(context, AppPrefStore.MAIN) }

    var titleAlign by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_title_$zikirKey", "CENTER") ?: "CENTER") }
    var arabic1Align by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_arabic1_$zikirKey", "CENTER") ?: "CENTER") }
    var arabic2Align by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_arabic2_$zikirKey", "CENTER") ?: "CENTER") }
    var turkishAlign by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_turkish_$zikirKey", "CENTER") ?: "CENTER") }
    var virtuesTrAlign by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_virtues_tr_$zikirKey", "LEFT") ?: "LEFT") }
    var virtuesArAlign by rememberSaveable(zikirKey) { mutableStateOf(readerPrefs.getString("reader_align_virtues_ar_$zikirKey", "CENTER") ?: "CENTER") }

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
            visualNoteImageUris = uris.mapNotNull { ImageStorageHelper.copyImageToInternalStorage(context, it) }
        }
    }

    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp
    val scrollState = rememberScrollState()
    val isScrolled by remember { derivedStateOf { scrollState.value > 0 } }

    LaunchedEffect(scrollState.isScrollInProgress) {
        com.example.MainActivity.isGlobalScrolling = scrollState.isScrollInProgress
    }

    fun doSave() {
        com.example.util.AppHaptics.performClick(view, haptic)
        val rawEnrichedAr1 = if (arabicReading1.isNotEmpty()) enrichHtmlWithColorTags(arabicReading1, "#E53935") else ""
        val enrichedAr2 = if (arabicReading2.isNotEmpty()) enrichHtmlWithColorTags(arabicReading2, "#E53935") else ""
        val enrichedVirt = enrichHtmlWithColorTags(virtuesAndSecrets, "#E53935")
        val firstArabicVirtueHtml = parseVirtuesAndSecrets(enrichedVirt).firstNotNullOfOrNull { block ->
            when (block) {
                is VirtueBlock.Arabic -> block.html
                is VirtueBlock.Paragraph -> if (isPredominantlyArabic(block.html)) block.html else null
                else -> null
            }
        }
        val virtuesStartsWithBesmele = firstArabicVirtueHtml != null &&
            com.example.ui.components.ArabicSeparatorManager.containsBesmele(firstArabicVirtueHtml)
        val enrichedAr1 = if (virtuesStartsWithBesmele && isStandaloneBesmeleText(rawEnrichedAr1)) {
            ""
        } else {
            rawEnrichedAr1
        }

        val savedZikir = (initialZikir ?: CustomZikir()).copy(
            title = cardTitle,
            cardSubtitle = cardSubtitle,
            customNumber = customNumber.trim().takeIf { it.isNotEmpty() },
            arabicReading1 = enrichedAr1,
            arabicReading2 = enrichedAr2,
            turkishTranslation = turkishTranslation,
            virtuesAndSecrets = enrichedVirt,
            coverImageUri = coverImageUri,
            coverImageUri169 = coverImageUri169,
            visualNoteImageUris = visualNoteImageUris,
            selectedArabicTextColor = selectedArabicTextColor
        )
        readerPrefs.edit()
            .putString("reader_align_title_${savedZikir.id}", titleAlign)
            .putString("reader_align_arabic1_${savedZikir.id}", arabic1Align)
            .putString("reader_align_arabic2_${savedZikir.id}", arabic2Align)
            .putString("reader_align_turkish_${savedZikir.id}", turkishAlign)
            .putString("reader_align_virtues_tr_${savedZikir.id}", virtuesTrAlign)
            .putString("reader_align_virtues_ar_${savedZikir.id}", virtuesArAlign)
            .apply()
        onSaveZikir(savedZikir)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .filterBackground()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = topBarEstimatedHeight + 8.dp,
                    bottom = 120.dp
                ),
            verticalArrangement = Arrangement.spacedBy(26.dp)
        ) {
            val titleInteraction = remember { MutableInteractionSource() }
            val isTitleFocused by titleInteraction.collectIsFocusedAsState()

            val cardSubtitleInteraction = remember { MutableInteractionSource() }
            val isCardSubtitleFocused by cardSubtitleInteraction.collectIsFocusedAsState()

            val arabic1Interaction = remember { MutableInteractionSource() }
            val isArabic1Focused by arabic1Interaction.collectIsFocusedAsState()

            val arabic2Interaction = remember { MutableInteractionSource() }
            val isArabic2Focused by arabic2Interaction.collectIsFocusedAsState()

            val turkishInteraction = remember { MutableInteractionSource() }
            val isTurkishFocused by turkishInteraction.collectIsFocusedAsState()

            val virtuesInteraction = remember { MutableInteractionSource() }
            val isVirtuesFocused by virtuesInteraction.collectIsFocusedAsState()

            // 1. Başlık Input Label & Field
            Column(
                modifier = Modifier.zIndex(if (isTitleFocused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Başlık",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                    SectionAlignmentSelector(
                        selectedAlign = titleAlign,
                        onAlignSelected = {
                            titleAlign = it
                            readerPrefs.edit().putString("reader_align_title_$zikirKey", it).apply()
                        },
                        themeColor = themeColor,
                        modifier = Modifier.zIndex(0f)
                    )
                }
                ZeroPaddingOutlinedTextField(
                    value = cardTitle,
                    onValueChange = { cardTitle = it },
                    interactionSource = titleInteraction,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getTurkishTextAlign(titleAlign)
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).zIndex(2f).testTag("edit_zikir_title"),
                    singleLine = true,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // Kart Üstü Başlığı Input Label & Field
            Column(
                modifier = Modifier.zIndex(if (isCardSubtitleFocused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Kart Üstü Başlığı",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                }
                ZeroPaddingOutlinedTextField(
                    value = cardSubtitle,
                    onValueChange = { cardSubtitle = it },
                    interactionSource = cardSubtitleInteraction,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getTurkishTextAlign(titleAlign)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .zIndex(2f)
                        .testTag("edit_zikir_card_subtitle"),
                    singleLine = true,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // Numara Input Label & Field (Sayaç Numarası)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Numara",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF334155)
                    )
                )
                ZeroPaddingOutlinedTextField(
                    value = customNumber,
                    onValueChange = { customNumber = it },
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B)
                    ),
                    modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("edit_zikir_number"),
                    singleLine = true,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // 2. Arapça Okunuşu Input Label & Field
            Column(
                modifier = Modifier.zIndex(if (isArabic1Focused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Arapça Okunuşu",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                    SectionAlignmentSelector(
                        selectedAlign = arabic1Align,
                        onAlignSelected = {
                            arabic1Align = it
                            readerPrefs.edit().putString("reader_align_arabic1_$zikirKey", it).apply()
                        },
                        themeColor = themeColor,
                        modifier = Modifier.zIndex(0f)
                    )
                }
                ZeroPaddingOutlinedTextField(
                    value = arabicReading1,
                    onValueChange = { arabicReading1 = it },
                    interactionSource = arabic1Interaction,
                    isArabicField = true,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getArabicTextAlign(arabic1Align)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .zIndex(2f)
                        .testTag("edit_zikir_arabic_1"),
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // 3. Arapça Okunuşu Input Label & Field (Transliteration)
            Column(
                modifier = Modifier.zIndex(if (isArabic2Focused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Arapça Okunuşu (Transkripsiyon)",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                    SectionAlignmentSelector(
                        selectedAlign = arabic2Align,
                        onAlignSelected = {
                            arabic2Align = it
                            readerPrefs.edit().putString("reader_align_arabic2_$zikirKey", it).apply()
                        },
                        themeColor = themeColor,
                        modifier = Modifier.zIndex(0f)
                    )
                }
                ZeroPaddingOutlinedTextField(
                    value = arabicReading2,
                    onValueChange = { arabicReading2 = it },
                    interactionSource = arabic2Interaction,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getTurkishTextAlign(arabic2Align)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .zIndex(2f)
                        .testTag("edit_zikir_arabic_2"),
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // 4. Türkçe Anlamı Input Label & Field
            Column(
                modifier = Modifier.zIndex(if (isTurkishFocused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Türkçe Anlamı",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                    SectionAlignmentSelector(
                        selectedAlign = turkishAlign,
                        onAlignSelected = {
                            turkishAlign = it
                            readerPrefs.edit().putString("reader_align_turkish_$zikirKey", it).apply()
                        },
                        themeColor = themeColor,
                        modifier = Modifier.zIndex(0f)
                    )
                }
                ZeroPaddingOutlinedTextField(
                    value = turkishTranslation,
                    onValueChange = { turkishTranslation = it },
                    interactionSource = turkishInteraction,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getTurkishTextAlign(turkishAlign)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 50.dp)
                        .zIndex(2f)
                        .testTag("edit_zikir_turkish"),
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // 5. Box-shaped Multi-line "Fazileti ve Sırları"
            Column(
                modifier = Modifier.zIndex(if (isVirtuesFocused) 100f else 1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Fazileti ve Sırları",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFF334155)
                        )
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "TR",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B)
                                )
                            )
                            SectionAlignmentSelector(
                                selectedAlign = virtuesTrAlign,
                                onAlignSelected = {
                                    virtuesTrAlign = it
                                    readerPrefs.edit().putString("reader_align_virtues_tr_$zikirKey", it).apply()
                                },
                                themeColor = themeColor,
                                modifier = Modifier.zIndex(0f)
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "AR",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF64748B)
                                )
                            )
                            SectionAlignmentSelector(
                                selectedAlign = virtuesArAlign,
                                onAlignSelected = {
                                    virtuesArAlign = it
                                    readerPrefs.edit().putString("reader_align_virtues_ar_$zikirKey", it).apply()
                                },
                                themeColor = themeColor,
                                modifier = Modifier.zIndex(0f)
                            )
                        }
                    }
                }
                ZeroPaddingOutlinedTextField(
                    value = virtuesAndSecrets,
                    onValueChange = { virtuesAndSecrets = it },
                    interactionSource = virtuesInteraction,
                    textStyle = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 15.sp,
                        color = Color(0xFF1E293B),
                        textAlign = getTurkishTextAlign(virtuesTrAlign)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 100.dp)
                        .zIndex(2f)
                        .testTag("edit_zikir_virtues"),
                    minLines = 3,
                    maxLines = 8,
                    focusedBorderColor = themeColor,
                    unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    forceTopLeftOnSelectAll = true
                )
            }

            // Dual Cover Image (Full Mode & 16:9 Mode) & Visual Notes
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Transparent)
                        .background(Color.Black.copy(alpha = 0.03f))
                        .border(0.6.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable { coverImagePickerLauncher.launch("image/*") }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverImageUri != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = coverImageUri,
                                    contentDescription = "Full Mod Kapak",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text("Full Kapak", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFDC2626))
                                    .clickable { coverImageUri = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Kapağı Kaldır",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload Full Cover",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Full Mod Kapak\nSeç / Değiştir",
                                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, color = Color(0xFF64748B)),
                                fontFamily = FontFamily.Default
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Transparent)
                        .background(Color.Black.copy(alpha = 0.03f))
                        .border(0.6.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .clickable { coverImage169PickerLauncher.launch("image/*") }
                        .padding(8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (coverImageUri169 != null) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                AsyncImage(
                                    model = coverImageUri169,
                                    contentDescription = "16:9 Mod Kapak",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.size(46.dp).clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text("16:9 Kapak", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(22.dp)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(Color(0xFFDC2626))
                                    .clickable { coverImageUri169 = null },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "16:9 Kapağı Kaldır",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    } else {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Upload 16:9 Cover",
                                tint = Color(0xFF64748B),
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "16:9 Mod Kapak\nSeç / Değiştir",
                                style = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center, color = Color(0xFF64748B)),
                                fontFamily = FontFamily.Default
                            )
                        }
                    }
                }
            }

            // Row 2: Multiple Image Notes / Gallery Picker
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.Transparent)
                    .background(Color.Black.copy(alpha = 0.03f))
                    .border(0.6.dp, Color.Black.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                    .clickable { multipleImagePickerLauncher.launch("image/*") }
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                if (visualNoteImageUris.isNotEmpty()) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.align(Alignment.Center),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Collections,
                                contentDescription = "Collections",
                                tint = Color(0xFF16A34A),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("${visualNoteImageUris.size} Görsel Not Eklendi", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF16A34A))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(22.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(Color(0xFFDC2626))
                                .clickable { showClearVisualNotesConfirmDialog = true },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tümünü Kaldır",
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Collections,
                            contentDescription = "Collections",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(26.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Görsel Not / Çoklu Görsel Ekle",
                            style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color(0xFF64748B)),
                            fontFamily = FontFamily.Default
                        )
                    }
                }
            }

            if (visualNoteImageUris.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ekli Görsel Notlar (${visualNoteImageUris.size})",
                            style = TextStyle(fontFamily = FontFamily.Default, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
                        )
                        Text(
                            text = "Tümünü Temizle",
                            style = TextStyle(fontFamily = FontFamily.Default, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)),
                            modifier = Modifier.clickable { showClearVisualNotesConfirmDialog = true }
                        )
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        visualNoteImageUris.chunked(5).forEach { rowUris ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                for (i in 0 until 5) {
                                    if (i < rowUris.size) {
                                        val uri = rowUris[i]
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f)
                                        ) {
                                            AsyncImage(
                                                model = uri,
                                                contentDescription = "Görsel Not",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .fillMaxSize()
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .border(0.6.dp, Color(0xFFE2E8F0), RoundedCornerShape(8.dp))
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(2.dp)
                                                    .size(20.dp)
                                                    .clip(RoundedCornerShape(5.dp))
                                                    .background(Color(0xFFDC2626))
                                                    .clickable { visualNoteImageUris = visualNoteImageUris.filter { it != uri } },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Sil",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Arabic Text Color Selectors
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Arapça Yazı Rengi",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF334155)
                    )
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val themeHexColors = listOf(
                        "#334155" to "Koyu",
                        "#2264E5" to "Mavi",
                        "#00C16C" to "Yeşil",
                        "#F59E0B" to "Hardal",
                        "#9855F6" to "Mor",
                        "#EB3B5A" to "Pembe",
                        "#FFD000" to "Sarı"
                    )
                    themeHexColors.forEach { (hex, _) ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedArabicTextColor == hex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(42.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) themeColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { selectedArabicTextColor = hex },
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val vibrantHexColors = listOf(
                        "#0A192F" to "Navy Blue",
                        "#59057B" to "Koyu Mor",
                        "#AB0E86" to "Magenta",
                        "#BB2253" to "Vişne",
                        "#C70D3A" to "Kızıl",
                        "#E01171" to "Fuşya",
                        "#EC185D" to "Pembe"
                    )
                    vibrantHexColors.forEach { (hex, _) ->
                        val color = Color(android.graphics.Color.parseColor(hex))
                        val isSelected = selectedArabicTextColor == hex
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(42.dp)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) themeColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) { selectedArabicTextColor = hex },
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { doSave() },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("edit_zikir_save_button"),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "KAYDET",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                )
            }
        }

        SubPageTopBar(
            title = if (initialZikir != null) "NOTU DÜZENLE" else "YENİ NOT",
            onBack = onBack,
            showBackArrow = false,
            isScrolling = isScrolled,
            themeColor = themeColor,
            transparentBackground = true,
            titleFontSize = 15.sp,
            actions = {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Kaydet",
                    tint = Color(0xFF16A34A),
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { doSave() }
                        )
                        .padding(8.dp)
                        .size(18.dp)
                        .testTag("new_zikir_header_save_tick")
                )
            }
        )

        if (showClearVisualNotesConfirmDialog) {
            com.example.ui.components.AppConfirmationDialog(
                title = "Görsel Notları Temizle",
                message = "Ekli tüm görsel notlar (${visualNoteImageUris.size} adet) kaldırılsın mı?",
                confirmText = "TEMİZLE",
                dismissText = "İPTAL",
                isDestructive = true,
                themeColor = themeColor,
                onConfirm = {
                    showClearVisualNotesConfirmDialog = false
                    visualNoteImageUris = emptyList()
                },
                onDismiss = { showClearVisualNotesConfirmDialog = false }
            )
        }
    }
}
