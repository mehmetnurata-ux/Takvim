package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.dream.DreamSymbol
import com.example.dream.DreamSymbolCategory
import com.example.ui.components.AppConfirmationDialog
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.VarelaFontFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DreamSymbolDetailDialog(
    symbol: DreamSymbol,
    themeColor: Color,
    onToggleFavorite: (DreamSymbol) -> Unit,
    onSavePersonalMeaning: (DreamSymbol, String) -> Unit,
    onEditCustomSymbol: ((DreamSymbol) -> Unit)? = null,
    onDeleteCustomSymbol: ((DreamSymbol) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var personalText by remember(symbol.id, symbol.personalMeaning) {
        mutableStateOf(symbol.personalMeaning)
    }
    var savedBannerVisible by remember(symbol.id) { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    val category = symbol.category

    if (showDeleteConfirm) {
        AppConfirmationDialog(
            title = "İşareti Sil",
            message = "\"${symbol.name}\" işaretini kendi veritabanından silmek istiyor musun?",
            confirmText = "Sil",
            dismissText = "Vazgeç",
            isDestructive = true,
            themeColor = themeColor,
            onConfirm = {
                showDeleteConfirm = false
                onDeleteCustomSymbol?.invoke(symbol)
                onDismiss()
            },
            onDismiss = { showDeleteConfirm = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("dream_symbol_detail_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .padding(20.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(category.accentColor.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = category.icon,
                            contentDescription = category.title,
                            tint = category.accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = symbol.name,
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = Color(0xFF0F172A)
                            ),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("dream_symbol_detail_title")
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = category.title,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = category.accentColor
                                )
                            )
                            if (symbol.isCustom) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = themeColor.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = "Özel",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = themeColor
                                        ),
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }

                    IconButton(
                        onClick = { onToggleFavorite(symbol) },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dream_symbol_favorite_btn")
                    ) {
                        Icon(
                            imageVector = if (symbol.isFavorite) Icons.Filled.Star else Icons.Outlined.StarBorder,
                            contentDescription = if (symbol.isFavorite) "Favorilerden çıkar" else "Favorilere ekle",
                            tint = if (symbol.isFavorite) Color(0xFFF59E0B) else Color(0xFF64748B)
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dream_symbol_detail_close")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Kapat",
                            tint = Color(0xFF475569)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Personal Meaning Section (Benim İçin Anlamı)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = themeColor.copy(alpha = 0.06f),
                        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AutoAwesome,
                                    contentDescription = null,
                                    tint = themeColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Benim İçin Anlamı",
                                    style = TextStyle(
                                        fontFamily = VarelaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = themeColor
                                    )
                                )
                            }

                            OutlinedTextField(
                                value = personalText,
                                onValueChange = {
                                    personalText = it
                                    savedBannerVisible = false
                                },
                                placeholder = {
                                    Text(
                                        text = "Bu kavram senin için neyi ifade ediyor? Kendi notunu buraya yaz...",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = 13.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    )
                                },
                                minLines = 2,
                                maxLines = 5,
                                textStyle = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    color = Color(0xFF0F172A)
                                ),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = themeColor,
                                    unfocusedBorderColor = themeColor.copy(alpha = 0.30f),
                                    focusedContainerColor = Color.White,
                                    unfocusedContainerColor = Color.White,
                                    cursorColor = themeColor
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("dream_symbol_personal_meaning_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (savedBannerVisible) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = Color(0xFF16A34A),
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = "Kişisel anlam kaydedildi",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF16A34A)
                                            )
                                        )
                                    }
                                } else {
                                    Spacer(modifier = Modifier.width(4.dp))
                                }

                                val hasChanges = personalText.trim() != symbol.personalMeaning.trim()
                                Button(
                                    onClick = {
                                        onSavePersonalMeaning(symbol, personalText)
                                        savedBannerVisible = true
                                    },
                                    enabled = hasChanges || (personalText.isNotBlank() && !savedBannerVisible),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = themeColor,
                                        contentColor = Color.White
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("dream_symbol_save_personal_btn")
                                ) {
                                    Text(
                                        text = "Kaydet",
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // General Meaning
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Genel Sembolik Bakış",
                                style = TextStyle(
                                    fontFamily = VarelaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F172A)
                                )
                            )
                            Text(
                                text = symbol.generalMeaning,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontSize = 14.sp,
                                    lineHeight = 21.sp,
                                    color = Color(0xFF334155)
                                )
                            )
                        }
                    }

                    // Reflection Question
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color(0xFFFFFBEB),
                        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Psychology,
                                contentDescription = null,
                                tint = Color(0xFFD97706),
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Kendine Sor",
                                    style = TextStyle(
                                        fontFamily = VarelaFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF92400E)
                                    )
                                )
                                Text(
                                    text = symbol.reflectionQuestion,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontSize = 13.5.sp,
                                        lineHeight = 19.sp,
                                        color = Color(0xFF78350F)
                                    )
                                )
                            }
                        }
                    }

                    // Aliases
                    if (symbol.aliases.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Aramada Eşleşen İlişkili Kelimeler",
                                style = TextStyle(
                                    fontFamily = VarelaFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                symbol.aliases.forEach { alias ->
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = Color(0xFFF1F5F9),
                                        border = BorderStroke(1.dp, Color(0xFFE2E8F0))
                                    ) {
                                        Text(
                                            text = alias,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontSize = 12.sp,
                                                color = Color(0xFF334155)
                                            ),
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Custom symbol actions
                    if (symbol.isCustom && (onEditCustomSymbol != null || onDeleteCustomSymbol != null)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (onEditCustomSymbol != null) {
                                OutlinedButton(
                                    onClick = { onEditCustomSymbol(symbol) },
                                    border = BorderStroke(1.dp, themeColor.copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dream_symbol_edit_custom_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Edit,
                                        contentDescription = null,
                                        tint = themeColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Düzenle", color = themeColor, fontWeight = FontWeight.SemiBold)
                                }
                            }
                            if (onDeleteCustomSymbol != null) {
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = true },
                                    border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .testTag("dream_symbol_delete_custom_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = null,
                                        tint = Color(0xFFEF4444),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Sil", color = Color(0xFFEF4444), fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddOrEditDreamSymbolDialog(
    initialName: String = "",
    editingSymbol: DreamSymbol? = null,
    themeColor: Color,
    onSave: (name: String, categoryId: String, aliases: List<String>, generalMeaning: String, personalMeaning: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nameText by remember(editingSymbol?.id, initialName) {
        mutableStateOf(editingSymbol?.name ?: initialName.trim())
    }
    var selectedCategoryId by remember(editingSymbol?.id) {
        mutableStateOf(editingSymbol?.categoryId ?: DreamSymbolCategory.OBJECTS.id)
    }
    var aliasesText by remember(editingSymbol?.id) {
        mutableStateOf(editingSymbol?.aliases?.joinToString(", ") ?: "")
    }
    var personalMeaningText by remember(editingSymbol?.id) {
        mutableStateOf(editingSymbol?.personalMeaning ?: "")
    }
    var generalMeaningText by remember(editingSymbol?.id) {
        mutableStateOf(editingSymbol?.generalMeaning ?: "")
    }
    val isEditing = editingSymbol != null

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 24.dp)
                .testTag("dream_add_symbol_dialog"),
            shape = RoundedCornerShape(24.dp),
            color = Color.White,
            shadowElevation = 12.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 620.dp)
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "İşareti Düzenle" else "Yeni İşaret Ekle",
                        style = TextStyle(
                            fontFamily = VarelaFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 19.sp,
                            color = themeColor
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "Kapat",
                            tint = Color(0xFF475569)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = nameText,
                        onValueChange = { nameText = it },
                        label = { Text("İşaret / Sembol Adı *") },
                        placeholder = { Text("Örn: Mavi Bisiklet, Eski Saat...") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor,
                            cursorColor = themeColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dream_symbol_name_input")
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Kategori",
                            style = TextStyle(
                                fontFamily = VarelaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF334155)
                            )
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(DreamSymbolCategory.entries) { category ->
                                val selected = category.id == selectedCategoryId
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (selected) themeColor else Color(0xFFF1F5F9),
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) themeColor else Color(0xFFE2E8F0)
                                    ),
                                    modifier = Modifier
                                        .clickable { selectedCategoryId = category.id }
                                        .testTag("dream_symbol_cat_${category.id}")
                                ) {
                                    Text(
                                        text = category.shortTitle,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (selected) Color.White else Color(0xFF334155)
                                        ),
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    OutlinedTextField(
                        value = aliasesText,
                        onValueChange = { aliasesText = it },
                        label = { Text("İlişkili Kelimeler (virgülle ayır)") },
                        placeholder = { Text("Örn: pedal, iki teker, gezinti") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor,
                            cursorColor = themeColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dream_symbol_aliases_input")
                    )

                    OutlinedTextField(
                        value = personalMeaningText,
                        onValueChange = { personalMeaningText = it },
                        label = { Text("Benim İçin Anlamı") },
                        placeholder = { Text("Bu sembol senin hayatında neye işaret ediyor?") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor,
                            cursorColor = themeColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dream_symbol_personal_input")
                    )

                    OutlinedTextField(
                        value = generalMeaningText,
                        onValueChange = { generalMeaningText = it },
                        label = { Text("Genel Açıklama (Opsiyonel)") },
                        placeholder = { Text("Sembolle ilgili genel notlar...") },
                        minLines = 2,
                        maxLines = 4,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor,
                            cursorColor = themeColor
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dream_symbol_general_input")
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Vazgeç", color = Color(0xFF64748B))
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val parsedAliases = aliasesText.split(',')
                                .map { it.trim() }
                                .filter { it.isNotBlank() }
                                .distinct()
                            onSave(
                                nameText.trim(),
                                selectedCategoryId,
                                parsedAliases,
                                generalMeaningText.trim(),
                                personalMeaningText.trim()
                            )
                        },
                        enabled = nameText.trim().length >= 2,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = themeColor,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("dream_symbol_save_custom_btn")
                    ) {
                        Text(
                            text = if (isEditing) "Güncelle" else "Kaydet",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
