package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.ui.amoled.AmoledZikirPrefs
import com.example.ui.amoled.ZikirAmoledActivity
import com.example.ui.components.AppSwitch
import com.example.ui.components.ZikirCounterPreferences
import com.example.ui.components.ZikirCounterSizePreset
import com.example.ui.components.ZikirCounterStyle
import com.example.ui.components.ZikirSevenSegmentDisplay
import com.example.ui.components.ZikirmatikReaderCounter
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.AppHaptics

@Composable
fun ZikirCounterSettingsContent(
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val haptic = LocalHapticFeedback.current
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(Unit) {
        ZikirCounterPreferences.load(context)
        AmoledZikirPrefs.load(context, "default")
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                AmoledZikirPrefs.load(context, "default")
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val config = ZikirCounterPreferences.config
    val amoledState = AmoledZikirPrefs.state
    val primaryHex = remember(primaryColor) { ZikirCounterPreferences.toHex(primaryColor) }
    val presets = remember(primaryHex) { ZikirCounterPreferences.getThemePresets(primaryHex) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // 1. Canlı Önizleme (Sabit yükseklikli alan)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Canlı Önizleme",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    )
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable {
                            ZikirCounterPreferences.resetSettingsToDefault(context)
                            Toast.makeText(context, "Sayaç ayarları varsayılana sıfırlandı", Toast.LENGTH_SHORT).show()
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("counter_settings_reset_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Ayarları Sıfırla",
                        tint = primaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sıfırla",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp,
                            color = primaryColor
                        )
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(114.dp)
                    .testTag("counter_settings_preview_container"),
                contentAlignment = Alignment.Center
            ) {
                ZikirmatikReaderCounter(
                    title = "Tekrar Sayacı",
                    counterKey = "settings_preview"
                )
            }
        }

        // Full AMOLED Zikirmatik Launcher Card (Sadece yazı ve düğme renkleri ortak, zemin her zaman #000000)
        val (amoledTextHex, amoledAccentHex) = remember(
            config.themePresetId,
            config.textColorHex,
            config.accentColorHex,
            primaryHex
        ) {
            ZikirCounterPreferences.resolveAmoledColors(config, primaryHex)
        }
        val amoledTextColor = remember(amoledTextHex) {
            ZikirCounterPreferences.parseColorSafe(amoledTextHex, Color.White)
        }
        val amoledAccentColor = remember(amoledAccentHex, amoledTextColor) {
            ZikirCounterPreferences.parseColorSafe(amoledAccentHex, amoledTextColor)
        }

        LaunchedEffect(config.counterStyleId, amoledTextHex, amoledAccentHex) {
            AmoledZikirPrefs.applyColorsAndStyle(
                context = context,
                styleId = config.counterStyleId,
                textColorHex = amoledTextHex,
                accentColorHex = amoledAccentHex
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Tam Ekran AMOLED Zikirmatik",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.Black)
                    .border(
                        width = 1.dp,
                        color = amoledAccentColor.copy(alpha = 0.45f),
                        shape = RoundedCornerShape(14.dp)
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = amoledAccentColor),
                        onClick = {
                            AppHaptics.performClick(view, haptic)
                            context.startActivity(
                                ZikirAmoledActivity.createIntent(
                                    context = context,
                                    counterKey = "default",
                                    styleId = config.counterStyleId,
                                    textColorHex = amoledTextHex,
                                    accentColorHex = amoledAccentHex
                                )
                            )
                        }
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .testTag("counter_open_amoled_btn")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .border(2.dp, amoledAccentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Fullscreen,
                            contentDescription = "Tam Ekran AMOLED Zikirmatik Aç",
                            tint = amoledAccentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Saf Siyah Zikirmatik",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = amoledTextColor
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(amoledTextColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 7.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = amoledState.count.toString(),
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.5.sp,
                                        color = amoledAccentColor
                                    )
                                )
                            }
                        }
                        Text(
                            text = "Çift dokunuşla hayalet mod • Seçili stil ve tema renkleriyle",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.5.sp,
                                color = amoledTextColor.copy(alpha = 0.72f)
                            )
                        )
                    }

                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = amoledAccentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // 2. Sayaç Modu (Standart / Kalın Dijital / 7-Segment)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Sayaç Modu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZikirCounterStyle.entries.forEach { style ->
                    val isSelected = config.counterStyleId == style.id
                    val shape = RoundedCornerShape(6.dp)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(shape)
                            .background(if (isSelected) primaryColor else PureWhite)
                            .border(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0), shape)
                            .clickable {
                                ZikirCounterPreferences.update(context) { it.copy(counterStyleId = style.id) }
                            }
                            .padding(vertical = 10.dp, horizontal = 4.dp)
                            .testTag("counter_style_${style.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val previewCol = if (isSelected) Color.White else primaryColor
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(38.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            when (style) {
                                ZikirCounterStyle.STANDART -> Text(
                                    text = "0033",
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Light,
                                        fontSize = 18.sp,
                                        color = previewCol,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                                ZikirCounterStyle.KALIN_DIJITAL -> Text(
                                    text = "0033",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 17.sp,
                                        color = previewCol,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                                ZikirCounterStyle.LED_7_SEGMENT -> ZikirSevenSegmentDisplay(
                                    text = "0033",
                                    activeColor = previewCol,
                                    inactiveColor = previewCol.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .fillMaxWidth(0.75f)
                                        .height(20.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = style.label,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 12.sp,
                                color = if (isSelected) Color.White else OnSurfaceLight
                            )
                        )
                    }
                }
            }
        }

        // 3. Sayaç Boyutu (Küçük / Orta / Büyük)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Sayaç Boyutu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ZikirCounterSizePreset.entries.forEach { preset ->
                    val isSelected = config.sizePresetId == preset.id
                    CounterOptionButton(
                        label = preset.label,
                        isSelected = isSelected,
                        primaryColor = primaryColor,
                        onClick = { ZikirCounterPreferences.applySizePreset(context, preset) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("counter_size_${preset.id}")
                    )
                }
            }
        }

        // 4. Sayacı Sabitle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    ZikirCounterPreferences.setPositionLocked(context, !config.isPositionLocked)
                }
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 12.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Sayacı Sabitle",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    )
                )
                Text(
                    text = "Açıkken sayaç standart alt konumda kilitli ve hareketsiz kalır",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 12.sp,
                        color = Color(0xFF64748B)
                    )
                )
            }
            AppSwitch(
                checked = config.isPositionLocked,
                onCheckedChange = { ZikirCounterPreferences.setPositionLocked(context, it) },
                activeColor = primaryColor,
                modifier = Modifier.testTag("counter_lock_position_switch")
            )
        }

        HorizontalDivider(thickness = 1.dp, color = Color(0xFFE2E8F0))

        // 5. Hazır Temalar (3'lü ızgara eşit boyutlu düğmeler)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Hazır Temalar",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                presets.chunked(3).forEach { rowPresets ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowPresets.forEach { preset ->
                            val isPresetActive = config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                                kotlin.math.abs(config.bgAlpha - preset.bgAlpha) < 0.05f &&
                                config.textColorHex.equals(preset.textHex, ignoreCase = true)
                            CounterOptionButton(
                                label = preset.label,
                                isSelected = isPresetActive,
                                primaryColor = primaryColor,
                                onClick = { ZikirCounterPreferences.applyThemePreset(context, preset) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("counter_theme_${preset.id}")
                            )
                        }
                        if (rowPresets.size < 3) {
                            repeat(3 - rowPresets.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // 6. Görünüm Öğeleri (3 eşit boyutlu düğme)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Görünüm Öğeleri",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CounterOptionButton(
                    label = "Başlık",
                    isSelected = config.showTitle,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.update(context) { it.copy(showTitle = !it.showTitle) } },
                    modifier = Modifier.weight(1f)
                )
                CounterOptionButton(
                    label = "Sıfırla",
                    isSelected = config.showReset,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.update(context) { it.copy(showReset = !it.showReset) } },
                    modifier = Modifier.weight(1f)
                )
                CounterOptionButton(
                    label = "Ses / Titreşim",
                    isSelected = config.showFeedbackBar,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.update(context) { it.copy(showFeedbackBar = !it.showFeedbackBar) } },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7. Geri Bildirim Modu (3 eşit boyutlu düğme)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Geri Bildirim Modu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                )
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CounterOptionButton(
                    label = "Sesli",
                    isSelected = config.feedbackMode == ZikirCounterPreferences.FEEDBACK_SOUND,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.setFeedbackMode(context, ZikirCounterPreferences.FEEDBACK_SOUND) },
                    modifier = Modifier.weight(1f)
                )
                CounterOptionButton(
                    label = "Sessiz",
                    isSelected = config.feedbackMode == ZikirCounterPreferences.FEEDBACK_SILENT,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.setFeedbackMode(context, ZikirCounterPreferences.FEEDBACK_SILENT) },
                    modifier = Modifier.weight(1f)
                )
                CounterOptionButton(
                    label = "Titreşim",
                    isSelected = config.feedbackMode == ZikirCounterPreferences.FEEDBACK_VIBRATE,
                    primaryColor = primaryColor,
                    onClick = { ZikirCounterPreferences.setFeedbackMode(context, ZikirCounterPreferences.FEEDBACK_VIBRATE) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun CounterOptionButton(
    label: String,
    isSelected: Boolean,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .height(44.dp)
            .clip(shape)
            .background(if (isSelected) primaryColor else PureWhite)
            .border(
                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else OnSurfaceLight
            )
        )
    }
}
