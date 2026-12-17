@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.example.ui.screens

import android.content.Context
import android.content.SharedPreferences
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ScrollState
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.AsyncImage
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.components.SectionAlignmentSelector
import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.components.getArabicTextAlign
import com.example.ui.components.getTurkishTextAlign
import com.example.ui.theme.LocalArabicFontFamily
import java.util.Locale

internal fun saveReaderZikirChanges(
    context: Context,
    zikirKey: String,
    cardNumber: Int?,
    currentCustomZikirState: MutableState<CustomZikir?>,
    onEditZikir: ((CustomZikir) -> Unit)?,
    cardTitle: String,
    cardSubtitle: String,
    customNumberText: String,
    arabicReading1: String,
    arabicReading2: String,
    turkishTranslation: String,
    virtuesAndSecrets: String,
    userNoteText: String,
    coverImageUri: String?,
    coverImageUri169: String?,
    visualNoteImageUris: List<String>,
    selectedArabicTextColor: String,
    localSeparatorStyle: String,
    localSeparatorSize: String,
    localSeparatorColorId: String,
    saveSeparators: Boolean
) {
    val finalVirtues = if (virtuesAndSecrets.isBlank() || virtuesAndSecrets.startsWith("<div style=")) {
        virtuesAndSecrets
    } else {
        """<div style="background-color: #ffffff; color: #000000; padding: 25px; font-family: 'Times New Roman', Times, serif; line-height: 1.6;">$virtuesAndSecrets</div>"""
    }

    val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
        context,
        com.example.data.preferences.AppPrefStore.MAIN
    )
    if (saveSeparators) {
        prefs.edit()
            .putString("zikir_sep_style_$zikirKey", localSeparatorStyle)
            .putString("zikir_sep_size_$zikirKey", localSeparatorSize)
            .putString("zikir_sep_color_id_$zikirKey", localSeparatorColorId)
            .apply()
        ArabicSeparatorManager.notifySeparatorUpdated()
    }

    val currentCustom = currentCustomZikirState.value
    if (currentCustom != null) {
        val updated = currentCustom.copy(
            title = cardTitle,
            cardSubtitle = cardSubtitle,
            customNumber = customNumberText.ifBlank { null },
            arabicReading1 = arabicReading1,
            arabicReading2 = arabicReading2,
            turkishTranslation = turkishTranslation,
            virtuesAndSecrets = finalVirtues,
            userNote = userNoteText,
            coverImageUri = coverImageUri,
            coverImageUri169 = coverImageUri169,
            visualNoteImageUris = visualNoteImageUris,
            selectedArabicTextColor = selectedArabicTextColor
        )
        currentCustomZikirState.value = updated
        onEditZikir?.invoke(updated)
    } else if (cardNumber != null) {
        val updatedData = ZikirData(
            title = cardTitle,
            cardSubtitle = cardSubtitle,
            arabicReading1 = arabicReading1,
            arabicReading2 = arabicReading2,
            turkishTranslation = turkishTranslation,
            virtuesAndSecrets = finalVirtues,
            userNote = userNoteText,
            coverImageUri = coverImageUri,
            coverImageUri169 = coverImageUri169,
            visualNoteImageUris = visualNoteImageUris
        )
        prefs.edit().putString("zikir_arabic_color_$cardNumber", selectedArabicTextColor).apply()
        if (customNumberText.trim().isNotEmpty()) {
            prefs.edit().putString("zikir_custom_number_$cardNumber", customNumberText.trim()).apply()
        } else {
            prefs.edit().remove("zikir_custom_number_$cardNumber").apply()
        }
        ZikirDataStore.setAllData(cardNumber, updatedData)
        saveZikirUserData(context, cardNumber, updatedData)
        CategoryDataStore.syncCoreEsmaToAllCategories(cardNumber, updatedData, selectedArabicTextColor)
    }
}

@Composable
internal fun ReaderEditModeContent(
    editScrollState: ScrollState,
    topBarEstimatedHeight: Dp,
    themeColor: Color,
    filterActive: Boolean,
    context: Context,
    readerPrefs: SharedPreferences,
    cardNumber: Int?,
    zikirKey: String,
    zikirId: String,
    onEditZikir: ((CustomZikir) -> Unit)?,
    isEditModeState: MutableState<Boolean>,
    hasBeenEditedState: MutableState<Boolean>,
    currentCustomZikirState: MutableState<CustomZikir?>,
    cardTitleState: MutableState<String>,
    cardSubtitle: String,
    customNumberTextState: MutableState<String>,
    arabicReading1State: MutableState<String>,
    arabicReading2State: MutableState<String>,
    turkishTranslationState: MutableState<String>,
    virtuesAndSecretsState: MutableState<String>,
    userNoteText: String,
    coverImageUriState: MutableState<String?>,
    coverImageUri169State: MutableState<String?>,
    visualNoteImageUrisState: MutableState<List<String>>,
    selectedArabicTextColorState: MutableState<String>,
    localSeparatorStyleState: MutableState<String>,
    localSeparatorSizeState: MutableState<String>,
    localSeparatorColorIdState: MutableState<String>,
    titleAlignState: MutableState<String>,
    arabic1AlignState: MutableState<String>,
    arabic2AlignState: MutableState<String>,
    turkishAlignState: MutableState<String>,
    virtuesTrAlignState: MutableState<String>,
    virtuesArAlignState: MutableState<String>,
    titleAlignKey: String,
    arabic1AlignKey: String,
    arabic2AlignKey: String,
    turkishAlignKey: String,
    virtuesTrAlignKey: String,
    virtuesArAlignKey: String,
    coverImagePickerLauncher: ActivityResultLauncher<String>,
    coverImage169PickerLauncher: ActivityResultLauncher<String>,
    multipleImagePickerLauncher: ActivityResultLauncher<String>
) {
    var isEditMode by isEditModeState
    var hasBeenEdited by hasBeenEditedState
    var currentCustomZikir by currentCustomZikirState
    var cardTitle by cardTitleState
    var customNumberText by customNumberTextState
    var arabicReading1 by arabicReading1State
    var arabicReading2 by arabicReading2State
    var turkishTranslation by turkishTranslationState
    var virtuesAndSecrets by virtuesAndSecretsState
    var coverImageUri by coverImageUriState
    var coverImageUri169 by coverImageUri169State
    var visualNoteImageUris by visualNoteImageUrisState
    var showClearVisualNotesConfirmDialog by remember { androidx.compose.runtime.mutableStateOf(false) }
    var selectedArabicTextColor by selectedArabicTextColorState
    var localSeparatorStyle by localSeparatorStyleState
    var localSeparatorSize by localSeparatorSizeState
    var localSeparatorColorId by localSeparatorColorIdState
    var titleAlign by titleAlignState
    var arabic1Align by arabic1AlignState
    var arabic2Align by arabic2AlignState
    var turkishAlign by turkishAlignState
    var virtuesTrAlign by virtuesTrAlignState
    var virtuesArAlign by virtuesArAlignState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(editScrollState)
            .padding(
                start = 11.dp,
                end = 11.dp,
                top = topBarEstimatedHeight + 8.dp,
                bottom = 60.dp
            ),
        verticalArrangement = Arrangement.spacedBy(26.dp)
    ) {
        val titleInteraction = remember { MutableInteractionSource() }
        val isTitleFocused by titleInteraction.collectIsFocusedAsState()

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
                        readerPrefs.edit().putString(titleAlignKey, it).apply()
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
                    fontSize = 17.sp,
                    lineHeight = 22.sp,
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both
                    ),
                    platformStyle = PlatformTextStyle(
                        includeFontPadding = false
                    ),
                    color = Color(0xFF1E293B),
                    textAlign = getTurkishTextAlign(titleAlign)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .zIndex(2f)
                    .testTag("edit_title"),
                singleLine = true,
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Numara Input Label & Field (Sayaç Numarası / Kart Numarası)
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
                value = customNumberText,
                onValueChange = { customNumberText = it },
                modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 50.dp).testTag("edit_number"),
                singleLine = true,
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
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
                        readerPrefs.edit().putString(arabic1AlignKey, it).apply()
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
                    .testTag("edit_arabic_1"),
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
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
                        readerPrefs.edit().putString(arabic2AlignKey, it).apply()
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
                    .testTag("edit_arabic_2"),
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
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
                        readerPrefs.edit().putString(turkishAlignKey, it).apply()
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
                    .testTag("edit_turkish"),
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // 5. Box-shaped Multi-line "FAZİLETİ VE SIRLARI"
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
                    text = "FAZİLETİ VE SIRLARI",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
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
                                readerPrefs.edit().putString(virtuesTrAlignKey, it).apply()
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
                                readerPrefs.edit().putString(virtuesArAlignKey, it).apply()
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
                    .testTag("edit_virtues"),
                minLines = 3,
                maxLines = 8,
                focusedBorderColor = themeColor,
                unfocusedBorderColor = Color.Black.copy(alpha = 0.15f),
                shape = RoundedCornerShape(12.dp)
            )
        }

        // Dual Cover Image (Full Mode & 16:9 Mode) & Visual Notes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Left Box: Full Mod Kapak Resmi Picker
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
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDC2626))
                                .clickable { coverImageUri = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Kapağı Kaldır",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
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

            // Right Box: 16:9 Mod Kapak Resmi Picker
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
                                .size(24.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFFDC2626))
                                .clickable { coverImageUri169 = null },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "16:9 Kapağı Kaldır",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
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
                            .size(24.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFDC2626))
                            .clickable { showClearVisualNotesConfirmDialog = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tümünü Kaldır",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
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
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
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
            val selectArabicColor: (String) -> Unit = { hex ->
                selectedArabicTextColor = hex
                if (currentCustomZikir != null) {
                    val updated = currentCustomZikir!!.copy(selectedArabicTextColor = hex)
                    currentCustomZikir = updated
                    onEditZikir?.invoke(updated)
                } else if (cardNumber != null) {
                    val currentData = ZikirDataStore.getData(cardNumber)
                    com.example.data.preferences.AppPreferencesManager.putString(
                        context,
                        "zikir_arabic_color_$cardNumber",
                        hex,
                        com.example.data.preferences.AppPrefStore.MAIN
                    )
                    CategoryDataStore.syncCoreEsmaToAllCategories(cardNumber, currentData, hex)
                }
            }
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
                            ) { selectArabicColor(hex) },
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
                            ) { selectArabicColor(hex) },
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
        }

        // --- ARAPÇA METİN AYIRICI AYARLARI ---
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ayırıcı Renk Paleti",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF334155)
                )
            )
            val selectSeparatorColor: (String) -> Unit = { colorId ->
                localSeparatorColorId = colorId
                if (localSeparatorStyle == "default_val") {
                    localSeparatorStyle = "default"
                }
                if (localSeparatorSize == "default_val") {
                    localSeparatorSize = "small"
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val row1Colors = listOf(
                    "dark_1" to Color(0xFF334155),
                    "dark_2" to Color(0xFF0A192F),
                    "dark_3" to Color(0xFF232B32),
                    "dark_4" to Color(0xFF1A365D),
                    "dark_5" to Color(0xFF2D3748),
                    "dark_6" to Color(0xFF0D2342),
                    "dark_7" to Color(0xFF0A4225)
                )
                row1Colors.forEach { (colorId, color) ->
                    val isSelected = localSeparatorColorId == colorId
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
                            .clickable { selectSeparatorColor(colorId) },
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                val row2Colors = listOf(
                    "gold" to Color(0xFFD97706),
                    "ruby" to Color(0xFFDC2626),
                    "handle_4" to Color(0xFFAB0E86),
                    "handle_5" to Color(0xFFE01171),
                    "orange" to Color(0xFFFF6D00),
                    "coral" to Color(0xFFFF4E36),
                    "green_3" to Color(0xFF00C16C)
                )
                row2Colors.forEach { (colorId, color) ->
                    val isSelected = localSeparatorColorId == colorId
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
                            .clickable { selectSeparatorColor(colorId) },
                        contentAlignment = Alignment.Center
                    ) {}
                }
            }
        }

        // 2. Arapça Ayırıcı Stili Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Arapça Ayırıcı Stili",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF334155)
                )
            )
            val styleOptions = listOf(
                "default" to ("Sade" to "،"),
                "flower" to ("Çiçek" to "❁"),
                "ornate" to ("Parantez" to "﴾ ١ ﴿")
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                styleOptions.forEach { (styleId, pair) ->
                    val (title, _) = pair
                    val isSelected = localSeparatorStyle == styleId
                    val backgroundColor = if (isSelected) themeColor.copy(alpha = 0.12f) else if (filterActive) Color.Transparent else Color.White
                    val borderColor = if (isSelected) themeColor else if (filterActive) Color.Black.copy(alpha = 0.15f) else Color(0xFFE2E8F0)
                    val borderWidth = if (isSelected) 1.5.dp else 0.6.dp
                    val itemShape = RoundedCornerShape(8.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .background(backgroundColor)
                            .border(BorderStroke(borderWidth, borderColor), itemShape)
                            .clickable {
                                localSeparatorStyle = styleId
                                if (localSeparatorColorId == "default_val") {
                                    localSeparatorColorId = "dark_1"
                                }
                                if (localSeparatorSize == "default_val") {
                                    localSeparatorSize = "small"
                                }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(38.dp)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            when (styleId) {
                                "default" -> Text(
                                    text = "،",
                                    style = TextStyle(
                                        fontFamily = LocalArabicFontFamily.current,
                                        fontSize = 24.sp,
                                        fontWeight = FontWeight.Normal,
                                        textDirection = TextDirection.Rtl,
                                        textAlign = TextAlign.Center,
                                        color = if (isSelected) themeColor else Color(0xFF1E293B)
                                    )
                                )
                                "flower" -> Text(
                                    text = "❁",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 21.sp,
                                        fontWeight = FontWeight.Normal,
                                        textAlign = TextAlign.Center,
                                        color = if (isSelected) themeColor else Color(0xFF1E293B)
                                    )
                                )
                                "ornate" -> Text(
                                    text = "﴾ ١ ﴿",
                                    style = TextStyle(
                                        fontFamily = LocalArabicFontFamily.current,
                                        fontSize = 19.sp,
                                        fontWeight = FontWeight.Normal,
                                        letterSpacing = 0.5.sp,
                                        textDirection = TextDirection.Ltr,
                                        textAlign = TextAlign.Center,
                                        color = if (isSelected) themeColor else Color(0xFF1E293B)
                                    )
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) themeColor else Color(0xFF475569)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        // 3. Ayırıcı Stili Boyutu Selector
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Ayırıcı Stili Boyutu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color(0xFF334155)
                )
            )
            val sizeOptions = listOf(
                "small" to "Küçük",
                "medium" to "Orta",
                "large" to "Büyük"
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                sizeOptions.forEach { (sizeId, title) ->
                    val isSelected = localSeparatorSize == sizeId
                    val backgroundColor = if (isSelected) themeColor else if (filterActive) Color.Transparent else Color.White
                    val borderColor = if (isSelected) themeColor else if (filterActive) Color.Black.copy(alpha = 0.15f) else Color(0xFFE2E8F0)
                    val borderWidth = if (isSelected) 1.dp else 0.6.dp
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .background(backgroundColor)
                            .border(
                                border = BorderStroke(borderWidth, borderColor),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable {
                                localSeparatorSize = sizeId
                                if (localSeparatorColorId == "default_val") {
                                    localSeparatorColorId = "dark_1"
                                }
                                if (localSeparatorStyle == "default_val") {
                                    localSeparatorStyle = "default"
                                }
                            }
                            .padding(vertical = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = title,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF475569)
                            )
                        )
                    }
                }
            }
        }

        // Grouped Action Buttons
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Button(
                onClick = {
                    localSeparatorStyle = "default_val"
                    localSeparatorSize = "default_val"
                    localSeparatorColorId = "default_val"
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("edit_reset_button"),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "VARSAYILANA DÖN",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color.White
                    )
                )
            }

            Button(
                onClick = {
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
                        saveSeparators = true
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("edit_save_button"),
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
    }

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
