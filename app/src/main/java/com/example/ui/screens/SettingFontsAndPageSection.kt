package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AppSwitch
import com.example.ui.components.ArabicSeparatorManager
import com.example.ui.components.CalendarHeaderMiniPreview
import com.example.ui.components.CalendarHeaderStyle
import com.example.ui.components.ZeroPaddingOutlinedTextField
import com.example.ui.theme.FontOption
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.defaultArabicFontOptions
import com.example.ui.theme.defaultTurkishFontOptions

@Composable
internal fun FontsContent(
    selectedArabicFontId: String,
    onArabicFontSelected: (String) -> Unit,
    selectedTurkishFontId: String,
    onTurkishFontSelected: (String) -> Unit
) {
    val primaryColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Arapça Yazı Tipi Seçimi",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("subheading_arapca_yazi_tipi")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            defaultArabicFontOptions.forEach { fontOption ->
                FontSelectionCard(
                    fontOption = fontOption,
                    isSelected = fontOption.id == selectedArabicFontId,
                    onSelect = { onArabicFontSelected(fontOption.id) },
                    primaryColor = primaryColor
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        HorizontalDivider(
            thickness = 1.dp,
            color = Color(0xFFE2E8F0)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Türkçe Yazı Tipi Seçimi",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("subheading_turkce_yazi_tipi")
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            defaultTurkishFontOptions.forEach { fontOption ->
                FontSelectionCard(
                    fontOption = fontOption,
                    isSelected = fontOption.id == selectedTurkishFontId,
                    onSelect = { onTurkishFontSelected(fontOption.id) },
                    primaryColor = primaryColor
                )
            }
        }
    }
}

@Composable
private fun FontSelectionCard(
    fontOption: FontOption,
    isSelected: Boolean,
    onSelect: () -> Unit,
    primaryColor: Color
) {
    val cardShape = RoundedCornerShape(6.dp)
    val backgroundColor = if (isSelected) primaryColor.copy(alpha = 0.08f) else PureWhite
    val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
    val borderWidth = 1.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(cardShape)
            .background(backgroundColor)
            .border(
                border = BorderStroke(borderWidth, borderColor),
                shape = cardShape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = primaryColor),
                onClick = onSelect
            )
            .padding(horizontal = 14.dp)
            .testTag("font_card_${fontOption.id}"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = fontOption.name,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 14.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) primaryColor else OnSurfaceLight
                )
            )

            if (isSelected) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "${fontOption.name} seçili",
                    tint = primaryColor,
                    modifier = Modifier
                        .size(18.dp)
                        .testTag("font_check_${fontOption.id}")
                )
            }
        }

        Text(
            text = fontOption.previewText,
            style = TextStyle(
                fontFamily = fontOption.fontFamily,
                fontSize = fontOption.previewFontSize.sp,
                fontWeight = FontWeight.Normal,
                color = if (isSelected) primaryColor else Color(0xFF64748B)
            ),
            modifier = Modifier.testTag("font_preview_${fontOption.id}")
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PageCardAppearanceContent(
    primaryColor: Color,
    selectedHomeMode: String,
    onHomeModeSelected: (String) -> Unit,
    selectedCustomMode: String,
    onCustomModeSelected: (String) -> Unit,
    selectedMemorizationMode: String = selectedCustomMode,
    onMemorizationModeSelected: (String) -> Unit = onCustomModeSelected,
    selectedFullCardStyle: String,
    onFullCardStyleChange: (String) -> Unit,
    isMixedColors: Boolean,
    selectedCardColorId: String
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp)
    ) {
        Text(
            text = "Okuma Sayfası",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("subheading_okuma_sayfasi_ogeleri")
        )

        val readingItems = listOf<@Composable (Modifier) -> Unit>(
            { modifier ->
                VisibilityToggleCard(
                    title = "Düzenle",
                    icon = Icons.Default.Edit,
                    isSelected = ElementVisibilityManager.showEditButton,
                    onToggle = { ElementVisibilityManager.setEditButtonVisible(context, !ElementVisibilityManager.showEditButton) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Sil",
                    icon = Icons.Default.Delete,
                    isSelected = ElementVisibilityManager.showDeleteButton,
                    onToggle = { ElementVisibilityManager.setDeleteButtonVisible(context, !ElementVisibilityManager.showDeleteButton) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Filtre",
                    icon = Icons.Default.Visibility,
                    isSelected = ElementVisibilityManager.showFilterButton,
                    onToggle = { ElementVisibilityManager.setFilterButtonVisible(context, !ElementVisibilityManager.showFilterButton) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Kapat",
                    icon = Icons.Default.Close,
                    isSelected = ElementVisibilityManager.showCloseButton,
                    onToggle = { ElementVisibilityManager.setCloseButtonVisible(context, !ElementVisibilityManager.showCloseButton) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            val spacing = 6.dp
            val minItemWidth = 65.dp
            val columns = maxOf(5, ((maxWidth + spacing) / (minItemWidth + spacing)).toInt())
            val actualItemWidth = (maxWidth - (spacing * (columns - 1))) / columns

            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                val chunkedItems = readingItems.chunked(columns)
                for (rowItems in chunkedItems) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        for (item in rowItems) {
                            item(Modifier.width(actualItemWidth).height(actualItemWidth))
                        }
                        if (rowItems.size < columns) {
                            val emptyCount = columns - rowItems.size
                            for (i in 0 until emptyCount) {
                                Spacer(modifier = Modifier.width(actualItemWidth))
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "Full Kart Görünümü",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("subheading_full_kart_gorunumu_ogeleri")
        )

        val fullCardItems = listOf<@Composable (Modifier) -> Unit>(
            { modifier ->
                VisibilityToggleCard(
                    title = "Kapak",
                    icon = Icons.Default.Image,
                    isSelected = ElementVisibilityManager.showCustomCoverImages,
                    onToggle = { ElementVisibilityManager.setCustomCoverImagesVisible(context, !ElementVisibilityManager.showCustomCoverImages) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Başlık",
                    icon = "T",
                    isSelected = ElementVisibilityManager.showCardTitle,
                    onToggle = { ElementVisibilityManager.setCardTitleVisible(context, !ElementVisibilityManager.showCardTitle) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Sayaç",
                    icon = "05",
                    isSelected = ElementVisibilityManager.showCardCounter,
                    onToggle = { ElementVisibilityManager.setCardCounterVisible(context, !ElementVisibilityManager.showCardCounter) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Arapça Yazı",
                    icon = Icons.Default.Language,
                    isSelected = ElementVisibilityManager.showFullArabicText,
                    onToggle = { ElementVisibilityManager.setFullArabicTextVisible(context, !ElementVisibilityManager.showFullArabicText) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Tr Anlamı",
                    icon = Icons.Default.Translate,
                    isSelected = ElementVisibilityManager.showFullTurkishMeaning,
                    onToggle = { ElementVisibilityManager.setFullTurkishMeaningVisible(context, !ElementVisibilityManager.showFullTurkishMeaning) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            val spacing = 6.dp
            val minItemWidth = 65.dp
            val columns = maxOf(5, ((maxWidth + spacing) / (minItemWidth + spacing)).toInt())
            val actualItemWidth = (maxWidth - (spacing * (columns - 1))) / columns

            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                val chunkedItems = fullCardItems.chunked(columns)
                for (rowItems in chunkedItems) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        for (item in rowItems) {
                            item(Modifier.width(actualItemWidth).height(actualItemWidth))
                        }
                        if (rowItems.size < columns) {
                            val emptyCount = columns - rowItems.size
                            for (i in 0 until emptyCount) {
                                Spacer(modifier = Modifier.width(actualItemWidth))
                            }
                        }
                    }
                }
            }
        }

        Text(
            text = "16:9 Kart Görünümü",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier
                .padding(bottom = 12.dp)
                .testTag("subheading_169_kart_gorunumu_ogeleri")
        )

        val oneSixNineCardItems = listOf<@Composable (Modifier) -> Unit>(
            { modifier ->
                VisibilityToggleCard(
                    title = "Kapak",
                    icon = Icons.Default.Image,
                    isSelected = ElementVisibilityManager.showCustomCoverImages,
                    onToggle = { ElementVisibilityManager.setCustomCoverImagesVisible(context, !ElementVisibilityManager.showCustomCoverImages) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Başlık",
                    icon = "T",
                    isSelected = ElementVisibilityManager.show169Text,
                    onToggle = { ElementVisibilityManager.set169TextVisible(context, !ElementVisibilityManager.show169Text) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            },
            { modifier ->
                VisibilityToggleCard(
                    title = "Sayaç",
                    icon = "05",
                    isSelected = ElementVisibilityManager.show169Counter,
                    onToggle = { ElementVisibilityManager.set169CounterVisible(context, !ElementVisibilityManager.show169Counter) },
                    primaryColor = primaryColor,
                    modifier = modifier
                )
            }
        )

        BoxWithConstraints(modifier = Modifier.fillMaxWidth().padding(bottom = 24.dp)) {
            val spacing = 6.dp
            val minItemWidth = 65.dp
            val columns = maxOf(5, ((maxWidth + spacing) / (minItemWidth + spacing)).toInt())
            val actualItemWidth = (maxWidth - (spacing * (columns - 1))) / columns

            Column(verticalArrangement = Arrangement.spacedBy(spacing)) {
                val chunkedItems = oneSixNineCardItems.chunked(columns)
                for (rowItems in chunkedItems) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(spacing)
                    ) {
                        for (item in rowItems) {
                            item(Modifier.width(actualItemWidth).height(actualItemWidth))
                        }
                        if (rowItems.size < columns) {
                            val emptyCount = columns - rowItems.size
                            for (i in 0 until emptyCount) {
                                Spacer(modifier = Modifier.width(actualItemWidth))
                            }
                        }
                    }
                }
            }
        }

        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = "Arapça Metin Ayırıcı Stili",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("subheading_arabic_separator_style")
            )
            ArabicSeparatorStyleSelector(
                selectedStyle = ArabicSeparatorManager.separatorStyle,
                onStyleChange = { style ->
                    ArabicSeparatorManager.setStyle(context, style)
                },
                primaryColor = primaryColor
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Ayırıcı Boyutu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("subheading_arabic_separator_size")
            )
            ArabicSeparatorSizeSelector(
                selectedSize = ArabicSeparatorManager.separatorSize,
                onSizeChange = { size ->
                    ArabicSeparatorManager.setSize(context, size)
                },
                primaryColor = primaryColor
            )
        }

        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            ElementVisibilityManager.setApplyTextSpacingGlobally(
                                context,
                                !ElementVisibilityManager.applyTextSpacingGlobally
                            )
                        }
                    )
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Ortak Yazı Düzeni",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                }
                AppSwitch(
                    checked = ElementVisibilityManager.applyTextSpacingGlobally,
                    onCheckedChange = { checked ->
                        ElementVisibilityManager.setApplyTextSpacingGlobally(context, checked)
                    },
                    activeColor = primaryColor,
                    modifier = Modifier.testTag("apply_text_spacing_globally_switch")
                )
            }
        }

        Column(modifier = Modifier.padding(bottom = 24.dp)) {
            Text(
                text = "Kategori Sıralama Ayarı",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 12.dp)
                    .testTag("subheading_category_drag_and_drop")
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            ElementVisibilityManager.setDragAndDropEnabled(context, !ElementVisibilityManager.enableDragAndDrop)
                        }
                    )
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                    Text(
                        text = "Sürükle ve Bırak ile Sıralama",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                }
                AppSwitch(
                    checked = ElementVisibilityManager.enableDragAndDrop,
                    onCheckedChange = { checked ->
                        ElementVisibilityManager.setDragAndDropEnabled(context, checked)
                    },
                    activeColor = primaryColor,
                    modifier = Modifier.testTag("category_drag_and_drop_switch")
                )
            }
        }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Sayfa Kart Görünüm Modları",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier
                    .padding(bottom = 4.dp)
                    .testTag("subheading_sayfa_kart_gorunum_modlari")
            )

            Column {
                Text(
                    text = "Ana Sayfa",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("subheading_home_card_view_mode")
                )
                CardModeSelectorRow(
                    selectedMode = selectedHomeMode,
                    onModeChange = onHomeModeSelected,
                    primaryColor = primaryColor,
                    tagPrefix = "home_card"
                )
            }

            Column {
                Text(
                    text = "Aylık Notlar",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("subheading_custom_card_view_mode")
                )
                CardModeSelectorRow(
                    selectedMode = selectedCustomMode,
                    onModeChange = onCustomModeSelected,
                    primaryColor = primaryColor,
                    tagPrefix = "custom_card"
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                ElementVisibilityManager.setRecordsFabVisible(context, !ElementVisibilityManager.showRecordsFab)
                            }
                        )
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Not Ekleme Düğmesini Göster",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                    AppSwitch(
                        checked = ElementVisibilityManager.showRecordsFab,
                        onCheckedChange = { checked ->
                            ElementVisibilityManager.setRecordsFabVisible(context, checked)
                        },
                        activeColor = primaryColor,
                        modifier = Modifier.testTag("records_fab_visibility_switch")
                    )
                }
            }

            Column {
                Text(
                    text = "Özel Notlarım",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("subheading_memorization_card_view_mode")
                )
                CardModeSelectorRow(
                    selectedMode = selectedMemorizationMode,
                    onModeChange = onMemorizationModeSelected,
                    primaryColor = primaryColor,
                    tagPrefix = "memorization_card"
                )
            }

            Column {
                Text(
                    text = "Tam Kart Görünüm Stili",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("subheading_full_card_style")
                )
                FullCardStyleSelectorRow(
                    selectedStyle = selectedFullCardStyle,
                    onStyleChange = onFullCardStyleChange,
                    primaryColor = primaryColor,
                    tagPrefix = "full_card_style"
                )
            }

            Column {
                Text(
                    text = "Ana Sayfa Takvim Modu",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 8.dp)
                        .testTag("subheading_calendar_header_style")
                )
                CalendarHeaderStyleSelectorGrid(
                    selectedStyleId = ElementVisibilityManager.calendarHeaderStyle,
                    onStyleChange = { styleId ->
                        ElementVisibilityManager.setCalendarHeaderStyle(context, styleId)
                    },
                    primaryColor = primaryColor
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            ElementVisibilityManager.setCardDepthEffectVisible(
                                context,
                                !ElementVisibilityManager.showCardDepthEffect
                            )
                        }
                    )
                    .padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kart Derinlik Görünümü",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
                AppSwitch(
                    checked = ElementVisibilityManager.showCardDepthEffect,
                    onCheckedChange = { checked ->
                        ElementVisibilityManager.setCardDepthEffectVisible(context, checked)
                    },
                    activeColor = primaryColor,
                    modifier = Modifier.testTag("card_depth_effect_switch")
                )
            }
        }
    }
}

@Composable
private fun VisibilityToggleCard(
    title: String,
    icon: Any,
    isSelected: Boolean,
    onToggle: () -> Unit,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val cardShape = RectangleShape
    val backgroundColor = if (isSelected) primaryColor.copy(alpha = 0.12f) else PureWhite
    val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
    val borderWidth = 1.dp
    val contentColor = if (isSelected) primaryColor else Color(0xFF64748B)

    Column(
        modifier = modifier
            .background(backgroundColor)
            .border(borderWidth, borderColor, cardShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = primaryColor),
                onClick = onToggle
            )
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (icon is ImageVector) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = contentColor,
                modifier = Modifier.size(20.dp)
            )
        } else if (icon is String) {
            Text(
                text = icon,
                fontFamily = FontFamily.Default,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                modifier = Modifier.height(20.dp)
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = title,
            fontFamily = FontFamily.Default,
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun CalendarHeaderStyleSelectorGrid(
    selectedStyleId: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color
) {
    val styles = CalendarHeaderStyle.entries
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        styles.forEach { calStyle ->
            val isSelected = selectedStyleId == calStyle.id
            val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
            val bgColor = if (isSelected) primaryColor.copy(alpha = 0.08f) else PureWhite
            val itemShape = RoundedCornerShape(8.dp)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clip(itemShape)
                    .background(bgColor)
                    .border(if (isSelected) 1.5.dp else 1.dp, borderColor, itemShape)
                    .clickable { onStyleChange(calStyle.id) }
                    .padding(horizontal = 6.dp, vertical = 8.dp)
                    .testTag("calendar_header_style_${calStyle.id}"),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                CalendarHeaderMiniPreview(
                    style = calStyle,
                    primaryColor = primaryColor,
                    isSelected = isSelected
                )
                Text(
                    text = calStyle.label,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) primaryColor else OnSurfaceLight
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
