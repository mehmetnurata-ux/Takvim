package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.PureWhite
import com.example.util.AppHaptics
import java.util.UUID

data class CategoryPlacementData(
    val cardNumber: Int? = null,
    val customZikir: CustomZikir? = null,
    val currentTitle: String = "",
    val currentCardSubtitle: String = "",
    val currentArabic1: String = "",
    val currentArabic2: String = "",
    val currentTurkish: String = "",
    val currentVirtues: String = "",
    val currentUserNote: String = "",
    val currentCoverImageUri: String? = null,
    val currentCoverImageUri169: String? = null,
    val currentVisualNotes: List<String> = emptyList()
)

private fun collectPlacementCategories(cats: List<CategoryItem>): List<CategoryItem> {
    val result = mutableListOf<CategoryItem>()
    fun walk(items: List<CategoryItem>) {
        for (c in items) {
            if (!CategoryDataStore.isProtectedCategory(c)) {
                result.add(c)
                walk(c.subCategories)
            }
        }
    }
    walk(cats)
    return result.distinctBy { it.id }
}

@Composable
fun CategoryPlacementScreen(
    data: CategoryPlacementData,
    themeColor: Color,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    // State for opening the Add Category screen and active section tab ("records" or "memorization")
    var selectedTab by rememberSaveable { mutableStateOf("records") }
    var isAddingCategory by rememberSaveable { mutableStateOf(false) }

    // Keep system status bar icons dark on PureWhite background
    LaunchedEffect(isAddingCategory) {
        if (!isAddingCategory) {
            val window = (context as? android.app.Activity)?.window
            if (window != null) {
                val insetsController = androidx.core.view.WindowCompat.getInsetsController(window, view)
                insetsController.isAppearanceLightStatusBars = true
            }
        }
    }

    BackHandler {
        onDismiss()
    }

    // Build the concrete CustomZikir object representing this item
    val activeZikir = remember(data.cardNumber, data.customZikir, data.currentTitle, data.currentCardSubtitle) {
        if (data.customZikir != null) {
            data.customZikir.copy(
                title = data.currentTitle,
                cardSubtitle = data.currentCardSubtitle,
                arabicReading1 = data.currentArabic1,
                arabicReading2 = data.currentArabic2,
                turkishTranslation = data.currentTurkish,
                virtuesAndSecrets = data.currentVirtues,
                userNote = data.currentUserNote,
                coverImageUri = data.currentCoverImageUri,
                coverImageUri169 = data.currentCoverImageUri169,
                visualNoteImageUris = data.currentVisualNotes
            )
        } else {
            val numStr = data.cardNumber?.let { String.format("%02d", it) }
            val generatedId = if (data.cardNumber != null) "core_esma_${data.cardNumber}" else UUID.randomUUID().toString()
            CustomZikir(
                id = generatedId,
                title = data.currentTitle.ifBlank { if (data.cardNumber != null) "${data.cardNumber}. Bölüm" else "Not" },
                cardSubtitle = data.currentCardSubtitle,
                customNumber = numStr,
                arabicReading1 = data.currentArabic1,
                arabicReading2 = data.currentArabic2,
                turkishTranslation = data.currentTurkish,
                virtuesAndSecrets = data.currentVirtues,
                userNote = data.currentUserNote,
                coverImageUri = data.currentCoverImageUri,
                coverImageUri169 = data.currentCoverImageUri169,
                visualNoteImageUris = data.currentVisualNotes
            )
        }
    }

    // Containing category IDs stored locally for instant UI update on click
    var containingCatIds by remember(
        activeZikir.id,
        activeZikir.title,
        CategoryDataStore.recordsCategories.size,
        CategoryDataStore.memorizationCategories.size,
        isAddingCategory
    ) {
        mutableStateOf(CategoryDataStore.getContainingCategoryIds(activeZikir.id, activeZikir.title))
    }

    val recordCategories = remember(
        CategoryDataStore.recordsCategories.toList(),
        isAddingCategory
    ) {
        collectPlacementCategories(CategoryDataStore.recordsCategories)
    }

    val memorizationCategories = remember(
        CategoryDataStore.memorizationCategories.toList(),
        isAddingCategory
    ) {
        collectPlacementCategories(CategoryDataStore.memorizationCategories)
    }

    val activeCategories = if (selectedTab == "memorization") memorizationCategories else recordCategories

    val hatimHizbInfo = remember(data.cardNumber) {
        if (ZikirDataStore.CORE_CARD_COUNT > 0) {
            data.cardNumber?.let { num ->
                if (DailyVirdHatimManager.isDailyHizbCard(num)) {
                    DailyVirdHatimManager.weeklyHizbs.firstOrNull { it.cardNumber == num }
                } else {
                    null
                }
            }
        } else {
            null
        }
    }

    // If user clicked Add Category, show AddCategoryScreen overlay under active section
    if (isAddingCategory) {
        AddCategoryScreen(
            categoryType = selectedTab,
            themeColor = themeColor,
            onCategorySaved = { _ ->
                isAddingCategory = false
            },
            onBack = {
                isAddingCategory = false
            }
        )
        return
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PureWhite)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = { /* Intercept touches so they don't fall through to ReaderScreen */ }
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // --- TOP BAR ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "KATEGORİYE EKLE",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = themeColor
                    ),
                    modifier = Modifier.weight(1f)
                )

                // Red cube close button (consistent with app-wide close design)
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("category_placement_close_button")
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {
                                AppHaptics.performClick(view, haptic)
                                onDismiss()
                            }
                        )
                        .padding(7.dp)
                        .size(20.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color(0xFFDC2626)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }

            HorizontalDivider(thickness = 0.5.dp, color = Color.Black.copy(alpha = 0.08f))

            // --- KAYITLARIM / EZBERLERİM TAB SWITCHER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val isRecordsSelected = selectedTab == "records"
                Surface(
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        selectedTab = "records"
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isRecordsSelected) themeColor else Color(0xFFF1F5F9),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("category_placement_tab_records")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Bookmark,
                            contentDescription = null,
                            tint = if (isRecordsSelected) PureWhite else Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Aylık Notlar (${recordCategories.size})",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isRecordsSelected) PureWhite else Color(0xFF334155)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val isMemSelected = selectedTab == "memorization"
                Surface(
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        selectedTab = "memorization"
                    },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isMemSelected) themeColor else Color(0xFFF1F5F9),
                    modifier = Modifier
                        .weight(1f)
                        .height(42.dp)
                        .testTag("category_placement_tab_memorization")
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = if (isMemSelected) PureWhite else Color(0xFF475569),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Özel Notlar (${memorizationCategories.size})",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isMemSelected) PureWhite else Color(0xFF334155)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (containingCatIds.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = themeColor.copy(alpha = 0.12f)
                    ) {
                        Text(
                            text = "${containingCatIds.size} seçili",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = themeColor
                            ),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // --- CATEGORY LIST ---
            Box(modifier = Modifier.weight(1f)) {
                val listState = rememberLazyListState()
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(top = 2.dp, bottom = 16.dp)
                ) {
                    if (hatimHizbInfo != null) {
                        item(key = "hatim_status_${hatimHizbInfo.cardNumber}") {
                            val isHatimDone = DailyVirdHatimManager.isHizbCompleted(hatimHizbInfo.cardNumber)
                            val completedCount = DailyVirdHatimManager.completedHizbCards.size
                            val totalSteps = DailyVirdHatimManager.weeklyHizbs.size
                            HatimPlacementCard(
                                dayName = hatimHizbInfo.dayName,
                                isCompleted = isHatimDone,
                                completedCount = completedCount,
                                totalSteps = totalSteps,
                                themeColor = themeColor,
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    DailyVirdHatimManager.toggleHizbCompleted(context, hatimHizbInfo.cardNumber)
                                }
                            )
                        }
                    }

                    if (activeCategories.isEmpty()) {
                        item(key = "empty_categories_$selectedTab") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = Color(0xFFF8FAFC),
                                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp)
                                    .testTag("category_placement_empty_state")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 20.dp, vertical = 28.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (selectedTab == "memorization") Icons.Default.AutoAwesome else Icons.Default.Bookmark,
                                        contentDescription = null,
                                        tint = themeColor.copy(alpha = 0.7f),
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = if (selectedTab == "memorization") "Henüz özel not kategorisi yok" else "Henüz aylık not kategorisi yok",
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = if (selectedTab == "memorization") {
                                            "Özel günleri ve not kayıtlarını aktarmak için aşağıdan yeni bir Özel Notlar kategorisi oluşturabilirsiniz."
                                        } else {
                                            "Aşağıdaki \"Yeni Kategori Oluştur\" düğmesinden Aylık Notlar altına yeni kategori ekleyebilirsiniz."
                                        },
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 13.sp,
                                            lineHeight = 18.sp,
                                            color = Color(0xFF64748B)
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(activeCategories, key = { "${selectedTab}_${it.id}" }) { category ->
                            val isAdded = containingCatIds.contains(category.id)
                            CategoryButton(
                                category = category,
                                isAdded = isAdded,
                                themeColor = themeColor,
                                onClick = {
                                    AppHaptics.performClick(view, haptic)
                                    containingCatIds = if (isAdded) {
                                        containingCatIds - category.id
                                    } else {
                                        containingCatIds + category.id
                                    }
                                    CategoryDataStore.toggleZikirInCategory(selectedTab, category.id, activeZikir)
                                }
                            )
                        }
                    }
                }
            }

            // --- BOTTOM ACTION BUTTONS ---
            HorizontalDivider(thickness = 0.5.dp, color = Color.Black.copy(alpha = 0.08f))
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PureWhite)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        isAddingCategory = true
                    },
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = themeColor.copy(alpha = 0.06f),
                        contentColor = themeColor
                    ),
                    border = BorderStroke(1.dp, themeColor.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("category_placement_create_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Yeni Kategori Oluştur",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }

                Button(
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = themeColor,
                        contentColor = PureWhite
                    ),
                    shape = RoundedCornerShape(8.dp),
                    elevation = ButtonDefaults.buttonElevation(
                        defaultElevation = 0.dp,
                        pressedElevation = 0.dp
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp)
                        .testTag("category_placement_done_button")
                ) {
                    Text(
                        text = "Tamam",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun HatimPlacementCard(
    dayName: String,
    isCompleted: Boolean,
    completedCount: Int,
    totalSteps: Int,
    themeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (isCompleted) themeColor.copy(alpha = 0.10f) else Color(0xFFF8FAFC),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCompleted) themeColor.copy(alpha = 0.45f) else Color(0xFFE2E8F0)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .testTag("category_placement_hatim_card")
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (isCompleted) "Okundu" else "Okunmadı",
                tint = if (isCompleted) themeColor else Color(0xFF64748B),
                modifier = Modifier.size(24.dp)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Hatim Takibi · $dayName",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 14.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (isCompleted) {
                        "Haftalık hatimde okundu ($completedCount/$totalSteps)"
                    } else {
                        "Haftalık hatimde okundu işaretle ($completedCount/$totalSteps)"
                    },
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.5.sp,
                        color = if (isCompleted) themeColor else Color(0xFF64748B)
                    )
                )
            }
        }
    }
}

@Composable
private fun CategoryButton(
    category: CategoryItem,
    isAdded: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    val currentFont = LocalTurkishFontFamily.current
    val hasCover = ElementVisibilityManager.showCustomCoverImages && category.coverImageUri != null
    val bgColor = if (isAdded) themeColor else PureWhite
    val contentColor = if (isAdded || hasCover) Color.White else themeColor
    val secondaryColor = if (isAdded || hasCover) Color.White.copy(alpha = 0.88f) else Color(0xFF64748B)
    val borderColor = if (isAdded) themeColor else themeColor.copy(alpha = 0.60f)
    val itemCountText = if (category.subCategories.isNotEmpty()) {
        "${category.subCategories.size} Kategori"
    } else {
        "${category.zikirs.size} Not"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 130.dp)
            .shadow(if (isAdded) 4.dp else 1.dp, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .testTag("category_placement_item_${category.id}")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = Color.White),
                onClick = onClick
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        border = BorderStroke(
            width = 1.5.dp,
            color = borderColor
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 130.dp)
        ) {
            if (hasCover) {
                AsyncImage(
                    model = category.coverImageUri,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.matchParentSize()
                )
            }
            if (isAdded || hasCover) {
                CardVisualDepthOverlay(
                    hasCoverImage = hasCover,
                    cornerRadius = 20.dp,
                    modifier = Modifier.matchParentSize()
                )
            }

            if (isAdded) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = Color.White.copy(alpha = 0.22f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.42f)),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Eklendi",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Eklendi",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 130.dp)
                    .padding(20.dp),
                verticalArrangement = Arrangement.Bottom,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = category.name.uppercase(),
                    style = TextStyle(
                        fontFamily = currentFont,
                        fontWeight = FontWeight.Bold,
                        fontSize = 19.sp,
                        lineHeight = 24.sp,
                        color = contentColor
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = itemCountText,
                    style = TextStyle(
                        fontFamily = currentFont,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = secondaryColor
                    )
                )
            }
        }
    }
}
