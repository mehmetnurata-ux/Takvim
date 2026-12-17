package com.example.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.components.AppConfirmationDialog
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import kotlinx.coroutines.launch
import java.io.File

@Composable
internal fun BackupSettingContent(
    primaryColor: Color,
    onThemeColorSelected: (String) -> Unit = {},
    onCardColorSelected: (String) -> Unit = {},
    onMixedColorsChange: (Boolean) -> Unit = {},
    onArabicFontSelected: (String) -> Unit = {},
    onTurkishFontSelected: (String) -> Unit = {},
    onHomeCardViewModeChange: (String) -> Unit = {},
    onRecordsCardViewModeChange: (String) -> Unit = {},
    onMemorizationCardViewModeChange: (String) -> Unit = {},
    onFullCardStyleChange: (String) -> Unit = {},
    onAppTitleChange: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var deviceSummary by remember { mutableStateOf<DeviceDataSummary?>(null) }
    var autoBackups by remember { mutableStateOf<List<AutoBackupEntry>>(emptyList()) }
    var loadingMessage by remember { mutableStateOf<String?>(null) }
    var loadingProgress by remember { mutableFloatStateOf(0f) }
    var pendingPreview by remember { mutableStateOf<BackupPreviewInfo?>(null) }
    var showRestoreSuccessDialog by remember { mutableStateOf(false) }
    var restoreSuccessMessage by remember { mutableStateOf("") }
    var showBackupSuccessDialog by remember { mutableStateOf(false) }
    var backupSuccessMessage by remember { mutableStateOf("") }
    var statusBanner by remember { mutableStateOf<Pair<Boolean, String>?>(null) }
    var autoDeleteConfirmTarget by remember { mutableStateOf<AutoBackupEntry?>(null) }

    fun refreshMetadata() {
        scope.launch {
            deviceSummary = BackupRestoreManager.getDeviceDataSummary(context)
            autoBackups = BackupRestoreManager.getAutoBackups(context)
        }
    }

    LaunchedEffect(Unit) {
        refreshMetadata()
    }

    DisposableEffect(Unit) {
        onDispose {
            pendingPreview?.cleanup()
        }
    }

    fun applyRestoredPreferences() {
        val prefs = com.example.data.preferences.AppPreferencesManager.prefs(
            context,
            com.example.data.preferences.AppPrefStore.MAIN
        )
        prefs.getString("selectedThemeColorId", null)?.let { onThemeColorSelected(it) }
        prefs.getString("selectedCardColorId", null)?.let { onCardColorSelected(it) }
        onMixedColorsChange(prefs.getBoolean("isMixedColors", false))
        prefs.getString("selectedArabicFontId", null)?.let { onArabicFontSelected(it) }
        prefs.getString("selectedTurkishFontId", null)?.let { onTurkishFontSelected(it) }
        prefs.getString("homeCardViewMode", null)?.let { onHomeCardViewModeChange(it) }
        prefs.getString("recordsCardViewMode", null)?.let { onRecordsCardViewModeChange(it) }
        prefs.getString("memorizationCardViewMode", null)?.let { onMemorizationCardViewModeChange(it) }
        prefs.getString("fullCardStyle", null)?.let { onFullCardStyleChange(it) }
        prefs.getString("appTitle", null)?.let { onAppTitleChange(it) }
        ElementVisibilityManager.load(context)
        refreshMetadata()
    }

    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/zip")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                loadingProgress = 0.05f
                loadingMessage = "Yedek paketi hazırlanıyor..."
                try {
                    val result = BackupRestoreManager.exportBackupToUri(
                        context = context,
                        uri = uri,
                        onProgress = { p, msg ->
                            loadingProgress = p
                            loadingMessage = msg
                        }
                    )
                    refreshMetadata()
                    backupSuccessMessage = result.summaryMessage
                    statusBanner = true to result.summaryMessage
                    showBackupSuccessDialog = true
                } catch (e: Exception) {
                    val errMsg = "Yedekleme hatası: ${e.localizedMessage ?: "Bilinmeyen hata"}"
                    statusBanner = false to errMsg
                    Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                } finally {
                    loadingMessage = null
                    loadingProgress = 0f
                }
            }
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                loadingProgress = 0.05f
                loadingMessage = "Yedek dosyası doğrulanıyor..."
                try {
                    val preview = BackupRestoreManager.inspectBackupUri(
                        context = context,
                        uri = uri,
                        onProgress = { p, msg ->
                            loadingProgress = p
                            loadingMessage = msg
                        }
                    )
                    pendingPreview?.cleanup()
                    pendingPreview = preview
                } catch (e: Exception) {
                    val errMsg = "Dosya okunamadı: ${e.localizedMessage ?: "Geçersiz yedek dosyası"}"
                    statusBanner = false to errMsg
                    Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                } finally {
                    loadingMessage = null
                    loadingProgress = 0f
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. PROJE / YEDEKLEME ÖZET KARTI (8.dp köşe, 1.dp #E2E8F0 çerçeve, 14.dp iç boşluk)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp),
            colors = CardDefaults.cardColors(containerColor = PureWhite),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Yedekleme Özeti",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF0F172A)
                        )
                    )
                    Text(
                        text = "Son yedek / geri yükleme: ${deviceSummary?.lastBackupDate ?: BackupRestoreManager.getLastBackupDate(context)}",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 13.sp,
                            color = Color(0xFF475569)
                        ),
                        modifier = Modifier.testTag("last_backup_date_text")
                    )
                }

                deviceSummary?.let { summary ->
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SummaryStatBox(
                                label = "Bölüm",
                                value = "${summary.homeEsmaCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Kategori",
                                value = "${summary.recordsCategoryCount + summary.memorizationCategoryCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Kayıt",
                                value = "${summary.recordsZikirCount + summary.memorizationZikirCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Bildirim",
                                value = "${summary.notificationsCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            SummaryStatBox(
                                label = "Özel Not",
                                value = "${summary.customNotesCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Görsel Not",
                                value = "${summary.visualNotesCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "İşaret",
                                value = "${summary.annotationsCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Kapak",
                                value = "${summary.coverImagesCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                            SummaryStatBox(
                                label = "Ayar",
                                value = "${summary.settingsCount}",
                                primaryColor = primaryColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                Text(
                    text = "Tüm gün düzenlemeleri, aylık notlar, özel notlar, metin işaretlemeleri, hatırlatıcılar, görseller ve görünüm ayarları tek bir taşınabilir .zip arşivine kaydedilir.",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }
        }

        // 2. DURUM / SONUÇ BİLDİRİM BANNER KUTUSU (8.dp köşe, 1.dp çerçeve, 12.dp iç boşluk)
        statusBanner?.let { (isSuccess, message) ->
            val bannerBg = if (isSuccess) primaryColor.copy(alpha = 0.08f) else Color(0xFFFEF2F2)
            val bannerBorder = if (isSuccess) primaryColor.copy(alpha = 0.35f) else Color(0xFFFCA5A5)
            val bannerText = if (isSuccess) Color(0xFF0F172A) else Color(0xFF991B1B)
            val bannerIcon = if (isSuccess) Icons.Default.CheckCircle else Icons.Default.ErrorOutline
            val bannerIconTint = if (isSuccess) primaryColor else Color(0xFFDC2626)

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("backup_status_banner"),
                shape = RoundedCornerShape(8.dp),
                color = bannerBg,
                border = BorderStroke(1.dp, bannerBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = bannerIcon,
                        contentDescription = if (isSuccess) "Başarılı" else "Hata",
                        tint = bannerIconTint,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = message,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 13.sp,
                            lineHeight = 18.sp,
                            color = bannerText
                        ),
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .padding(4.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0xFFDC2626))
                            .clickable { statusBanner = null },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Kapat",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }

        // 3. YEDEĞİ DIŞA AKTAR (.zip) & PAYLAŞ (44.dp yükseklik, 6.dp köşe, tam genişlik)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Yedeği Dışa Aktar (.zip)",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_yedekleme")
            )

            Button(
                onClick = {
                    val fileName = BackupArchiveHelper.readableBackupFileName(isZip = true)
                    createDocLauncher.launch(fileName)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("export_backup_button"),
                shape = RoundedCornerShape(6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = primaryColor,
                    contentColor = PureWhite
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = 0.dp,
                    pressedElevation = 0.dp
                )
            ) {
                Icon(
                    imageVector = Icons.Default.SaveAs,
                    contentDescription = "Yedeği .zip Olarak Kaydet",
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Yedeği .zip Olarak Kaydet",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PureWhite
                    )
                )
            }
        }

        // 4. YEDEKTEN GERİ YÜKLE (.zip / .json) (44.dp yükseklik, 6.dp köşe, tam genişlik)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Yedekten Geri Yükle",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )

            OutlinedButton(
                onClick = {
                    openDocLauncher.launch(
                        arrayOf("application/zip", "application/octet-stream", "application/json", "text/*", "*/*")
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("import_backup_button"),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFF334155)),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PureWhite,
                    contentColor = Color(0xFF0F172A)
                )
            ) {
                Icon(
                    imageVector = Icons.Default.FolderOpen,
                    contentDescription = "Yedekten İçe Aktar",
                    tint = primaryColor,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = ".zip / .json Yedeği Seç ve Geri Yükle",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color(0xFF0F172A)
                    )
                )
            }

            Text(
                text = "Yedek seçildiğinde önce içerik ve bütünlük doğrulanır; geri yüklenecek bölümleri tek tek seçebilirsiniz.",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = Color(0xFF64748B)
                )
            )
        }

        // 5. CİHAZ İÇİ ANLIK YEDEKLER (SON 3 KAYIT - 8.dp köşe, 1.dp #E2E8F0 çerçeve)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Cihaz İçi Anlık Yedekler",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_auto_backups")
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = PureWhite),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFFF8FAFC))
                            .heightIn(min = 56.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = {
                                    scope.launch {
                                        loadingProgress = 0.05f
                                        loadingMessage = "Anlık yedek oluşturuluyor..."
                                        try {
                                            BackupRestoreManager.saveAutoBackupSnapshot(
                                                context = context,
                                                onProgress = { p, msg ->
                                                    loadingProgress = p
                                                    loadingMessage = msg
                                                }
                                            )
                                            refreshMetadata()
                                            statusBanner = true to "Cihaz içi anlık yedek güvenle oluşturuldu."
                                        } catch (e: Exception) {
                                            val errMsg = "Hata: ${e.localizedMessage ?: "Bilinmeyen hata"}"
                                            statusBanner = false to errMsg
                                            Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                                        } finally {
                                            loadingMessage = null
                                            loadingProgress = 0f
                                        }
                                    }
                                }
                            )
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                            .testTag("create_snapshot_button"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(primaryColor.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = "Şimdi Anlık Yedek Al",
                                tint = primaryColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Şimdi Anlık Yedek Al",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F172A)
                                )
                            )
                            Text(
                                text = "En son 3 anlık kopya uygulama içinde güvenle saklanır",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    color = Color(0xFF64748B)
                                )
                            )
                        }
                    }

                    if (autoBackups.isEmpty()) {
                        HorizontalDivider(color = Color(0xFFCBD5E1), thickness = 1.dp)
                        Text(
                            text = "Henüz cihaz içi anlık yedek oluşturulmadı.",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                color = Color(0xFF64748B)
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                        )
                    } else {
                        autoBackups.forEachIndexed { idx, entry ->
                            HorizontalDivider(color = Color(0xFFE2E8F0), thickness = 1.dp)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp)
                                    .testTag("auto_backup_row_$idx"),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = "Anlık Yedek",
                                    tint = primaryColor,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.dateStr,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = Color(0xFF0F172A)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = BackupArchiveHelper.formatByteSize(entry.sizeBytes),
                                        style = TextStyle(
                                            fontFamily = FontFamily.Default,
                                            fontSize = 12.sp,
                                            color = Color(0xFF64748B)
                                        )
                                    )
                                }
                                IconButton(
                                    onClick = {
                                        scope.launch {
                                            loadingProgress = 0.05f
                                            loadingMessage = "Anlık yedek inceleniyor..."
                                            try {
                                                val preview = BackupRestoreManager.inspectBackupFile(
                                                    context = context,
                                                    file = File(entry.filePath),
                                                    onProgress = { p, msg ->
                                                        loadingProgress = p
                                                        loadingMessage = msg
                                                    }
                                                )
                                                pendingPreview?.cleanup()
                                                pendingPreview = preview
                                            } catch (e: Exception) {
                                                Toast.makeText(
                                                    context,
                                                    "Yedek açılamadı: ${e.localizedMessage}",
                                                    Toast.LENGTH_LONG
                                                ).show()
                                            } finally {
                                                loadingMessage = null
                                                loadingProgress = 0f
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("restore_snapshot_button_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Restore,
                                        contentDescription = "Anlık Yedeği Geri Yükle",
                                        tint = primaryColor
                                    )
                                }
                                IconButton(
                                    onClick = { autoDeleteConfirmTarget = entry },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("delete_snapshot_button_$idx")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = "Anlık Yedeği Sil",
                                        tint = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // DOLAN İLERLEME ÇUBUĞU DİYALOĞU
    loadingMessage?.let { msg ->
        val animatedProgress by animateFloatAsState(
            targetValue = loadingProgress.coerceIn(0.03f, 1f),
            animationSpec = tween(durationMillis = 220),
            label = "backup_progress_anim"
        )
        Dialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureWhite)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(20.dp)
                    .testTag("backup_loading_dialog")
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = msg,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = Color(0xFF0F172A)
                            ),
                            modifier = Modifier.weight(1f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "%${(animatedProgress * 100).toInt()}",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = primaryColor
                            )
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .testTag("backup_progress_bar"),
                        color = primaryColor,
                        trackColor = primaryColor.copy(alpha = 0.16f)
                    )
                }
            }
        }
    }

    // ÖN İZLEME VE SEÇMELİ GERİ YÜKLEME DİYALOĞU
    pendingPreview?.let { preview ->
        RestorePreviewDialog(
            preview = preview,
            primaryColor = primaryColor,
            onDismiss = {
                preview.cleanup()
                pendingPreview = null
            },
            onConfirmRestore = { selectedScope ->
                val targetPreview = preview
                pendingPreview = null
                scope.launch {
                    loadingProgress = 0.05f
                    loadingMessage = "Veriler güvenle geri yükleniyor..."
                    try {
                        val msg = BackupRestoreManager.executeRestore(
                            context = context,
                            preview = targetPreview,
                            scope = selectedScope,
                            onProgress = { p, stepMsg ->
                                loadingProgress = p
                                loadingMessage = stepMsg
                            }
                        )
                        applyRestoredPreferences()
                        restoreSuccessMessage = msg
                        statusBanner = true to msg
                        showRestoreSuccessDialog = true
                    } catch (e: Exception) {
                        val errMsg = "Geri yükleme hatası (eski veriler korundu): ${e.localizedMessage ?: "Geçersiz dosya"}"
                        statusBanner = false to errMsg
                        Toast.makeText(context, errMsg, Toast.LENGTH_LONG).show()
                    } finally {
                        loadingMessage = null
                        loadingProgress = 0f
                    }
                }
            }
        )
    }

    autoDeleteConfirmTarget?.let { target ->
        AppConfirmationDialog(
            title = "Anlık Yedeği Sil",
            message = "${target.dateStr} tarihli cihaz içi anlık yedek silinsin mi?",
            confirmText = "SİL",
            dismissText = "İPTAL",
            onConfirm = {
                autoDeleteConfirmTarget = null
                scope.launch {
                    BackupRestoreManager.deleteAutoBackup(target.filePath)
                    refreshMetadata()
                }
            },
            onDismiss = { autoDeleteConfirmTarget = null },
            themeColor = primaryColor
        )
    }

    if (showRestoreSuccessDialog) {
        AppConfirmationDialog(
            title = "Başarılı",
            message = restoreSuccessMessage,
            confirmText = "TAMAM",
            dismissText = null,
            onConfirm = { showRestoreSuccessDialog = false },
            onDismiss = { showRestoreSuccessDialog = false },
            themeColor = primaryColor
        )
    }

    if (showBackupSuccessDialog) {
        AppConfirmationDialog(
            title = "Başarılı",
            message = backupSuccessMessage.ifBlank { "Yedek cihaza başarıyla kaydedildi" },
            confirmText = "TAMAM",
            dismissText = null,
            onConfirm = { showBackupSuccessDialog = false },
            onDismiss = { showBackupSuccessDialog = false },
            themeColor = primaryColor
        )
    }
}

@Composable
private fun SummaryStatBox(
    label: String,
    value: String,
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(6.dp),
        color = primaryColor.copy(alpha = 0.05f),
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.25f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.5.sp,
                    color = Color(0xFF0F172A)
                ),
                maxLines = 1
            )
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontSize = 9.5.sp,
                    letterSpacing = (-0.2).sp,
                    color = Color(0xFF475569)
                ),
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RestorePreviewDialog(
    preview: BackupPreviewInfo,
    primaryColor: Color,
    onDismiss: () -> Unit,
    onConfirmRestore: (RestoreScope) -> Unit
) {
    val fullRestoreScope = RestoreScope(
        includePreferences = !preview.isLegacyArrayFormat,
        includeEsmaCustomizations = true,
        includeCategories = true,
        includeAnnotations = !preview.isLegacyArrayFormat && preview.annotationsCount > 0,
        includeNotifications = !preview.isLegacyArrayFormat
    )

    val badgeBg = when (preview.checksumValid) {
        true -> Color(0xFFF0FDF4)
        false -> Color(0xFFFEF2F2)
        null -> Color(0xFFF8FAFC)
    }
    val badgeBorder = when (preview.checksumValid) {
        true -> Color(0xFF86EFAC)
        false -> Color(0xFFFCA5A5)
        null -> Color(0xFFE2E8F0)
    }
    val badgeColor = when (preview.checksumValid) {
        true -> Color(0xFF15803D)
        false -> Color(0xFFB91C1C)
        null -> Color(0xFF475569)
    }
    val badgeText = when (preview.checksumValid) {
        true -> "Doğrulandı"
        false -> "İmza Hatalı"
        null -> "JSON"
    }

    val extraParts = buildList {
        if (preview.coreEsmaNotesCount > 0) add("${preview.coreEsmaNotesCount} özel bölüm notu")
        if (preview.notificationsCount > 0) add("${preview.notificationsCount} hatırlatıcı")
    }
    val footerText = if (extraParts.isNotEmpty()) {
        "Pakette ayrıca ${extraParts.joinToString(" ve ")} yer alıyor. Geri yüklemede tüm veriler ve ayarlar uygulanır."
    } else {
        "Tüm gün düzenlemeleri, aylık notlar, özel notlar, görseller ve görünüm ayarları geri yüklenir."
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 520.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(PureWhite)
                    .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(16.dp))
                    .padding(16.dp)
                    .testTag("restore_preview_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "Yedek Ön İzlemesi",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = Color(0xFF0F172A)
                                )
                            )
                            Text(
                                text = "${preview.backupDateStr} • ${preview.format} (${BackupArchiveHelper.formatByteSize(preview.totalSizeBytes)})",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    color = Color(0xFF475569)
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(badgeBg)
                                .border(1.dp, badgeBorder, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = when (preview.checksumValid) {
                                    true -> Icons.Default.VerifiedUser
                                    false -> Icons.Default.WarningAmber
                                    null -> Icons.Default.Info
                                },
                                contentDescription = badgeText,
                                tint = badgeColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = badgeText,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                    color = badgeColor
                                )
                            )
                        }
                    }

                    // Ayarlar sayfasındaki Yedekleme Özeti kartıyla aynı şık görünüm
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Paket İçeriği",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = Color(0xFF0F172A)
                                )
                            )

                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    SummaryStatBox(
                                        label = "Bölüm",
                                        value = "${ZikirDataStore.CORE_CARD_COUNT + preview.addedEsmasCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Kategori",
                                        value = "${preview.recordsCategoriesCount + preview.memorizationCategoriesCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Kayıt",
                                        value = "${preview.recordsZikirsCount + preview.memorizationZikirsCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Bildirim",
                                        value = "${preview.notificationsCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    SummaryStatBox(
                                        label = "Özel Not",
                                        value = "${preview.customNotesCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Görsel Not",
                                        value = "${preview.visualNotesCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "İşaret",
                                        value = "${preview.annotationsCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Kapak",
                                        value = "${preview.coverImagesCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    SummaryStatBox(
                                        label = "Ayar",
                                        value = "${preview.settingsCount}",
                                        primaryColor = primaryColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }

                            Text(
                                text = footerText,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp,
                                    color = Color(0xFF64748B)
                                )
                            )
                        }
                    }

                    // En alt 2 düğme (44.dp yükseklik, 6.dp köşe, tam genişlik)
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onConfirmRestore(fullRestoreScope) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = primaryColor,
                                contentColor = PureWhite
                            ),
                            shape = RoundedCornerShape(6.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            elevation = ButtonDefaults.buttonElevation(
                                defaultElevation = 0.dp,
                                pressedElevation = 0.dp
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("preview_confirm_restore_button")
                        ) {
                            Text(
                                text = "Yedeği Geri Yükle",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = PureWhite
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = PureWhite,
                                contentColor = Color(0xFF334155)
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(44.dp)
                                .testTag("preview_cancel_button")
                        ) {
                            Text(
                                text = "Vazgeç",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF334155)
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
