package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.example.dream.DreamCalendarManager
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.BorderGlowStyle
import com.example.widget.ClockWidgetPreferencesManager
import com.example.widget.GregorianWidgetPreferencesManager
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

@Composable
internal fun WidgetSettingsContent(
    primaryColor: Color
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        ClockWidgetPreferencesManager.load(context)
        GregorianWidgetPreferencesManager.load(context)
    }

    val clockConfig = ClockWidgetPreferencesManager.configState
    val gregorianConfig = GregorianWidgetPreferencesManager.configState

    var selectedWidgetTarget by rememberSaveable { mutableStateOf(StudioWidgetTarget.SAAT) }
    var selectedTab by rememberSaveable { mutableStateOf(WidgetStudioTab.MOD) }

    var currentDate by remember { mutableStateOf(LocalDate.now()) }
    var currentTime by remember { mutableStateOf(LocalTime.now()) }

    LaunchedEffect(clockConfig.showSeconds) {
        while (true) {
            currentDate = LocalDate.now()
            currentTime = LocalTime.now()
            val delayMs = if (clockConfig.showSeconds) {
                (1000L - (currentTime.nano / 1_000_000L)).coerceIn(200L, 1000L)
            } else {
                ((60 - currentTime.second) * 1000L - (currentTime.nano / 1_000_000L)).coerceIn(500L, 60_000L)
            }
            delay(delayMs)
        }
    }

    val yearDays = remember(currentDate.year) { DreamCalendarManager.daysInYear(currentDate.year) }
    val dayOfYear = currentDate.dayOfYear
    val yearDayLabel = "$dayOfYear / $yearDays. Gün"
    val hasTodayDream = remember(dayOfYear, ZikirDataStore.zikirDataMap.size) {
        ZikirDataStore.zikirDataMap.containsKey(dayOfYear) &&
            DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(dayOfYear))
    }

    val resetActiveWidget: () -> Unit = {
        when (selectedWidgetTarget) {
            StudioWidgetTarget.SAAT -> {
                ClockWidgetPreferencesManager.reset(context)
                Toast.makeText(context, "Saat widget ayarları sıfırlandı", Toast.LENGTH_SHORT).show()
            }
            StudioWidgetTarget.MILADI_TAKVIM -> {
                GregorianWidgetPreferencesManager.reset(context)
                Toast.makeText(context, "Miladi Takvim widget ayarları sıfırlandı", Toast.LENGTH_SHORT).show()
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 1. Canlı Önizleme Alanı + Eylem Düğmeleri
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Önizleme",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier.testTag("subheading_widget_preview")
                )

                val resetPillShape = RoundedCornerShape(8.dp)
                val resetRed = Color(0xFFDC2626)
                Row(
                    modifier = Modifier
                        .clip(resetPillShape)
                        .background(resetRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = resetActiveWidget
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("widget_reset_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sıfırla",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sıfırla",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PureWhite
                        )
                    )
                }
            }

            // Şekil ve renk içermeyen, takvim widgetinin maksimum büyüklüğüne sabitlenmiş düz zemin önizleme alanı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(204.dp)
                    .testTag("widget_live_preview_container"),
                contentAlignment = Alignment.Center
            ) {
                if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
                    ClockWidgetLivePreview(
                        config = clockConfig,
                        currentDate = currentDate,
                        currentTime = currentTime,
                        yearDayLabel = yearDayLabel,
                        hasTodayDream = hasTodayDream,
                        primaryColor = primaryColor,
                        onClockStyleChange = { nextStyleId ->
                            ClockWidgetPreferencesManager.update(context) {
                                it.copy(clockStyleId = nextStyleId)
                            }
                        }
                    )
                } else {
                    GregorianWidgetLivePreview(
                        config = gregorianConfig,
                        currentDate = currentDate,
                        primaryColor = primaryColor
                    )
                }
            }

            val actionShape = RoundedCornerShape(6.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .clip(actionShape)
                    .background(primaryColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = PureWhite),
                        onClick = {
                            when (selectedWidgetTarget) {
                                StudioWidgetTarget.SAAT -> requestPinClockWidget(context)
                                StudioWidgetTarget.MILADI_TAKVIM -> requestPinGregorianWidget(context)
                            }
                        }
                    )
                    .padding(horizontal = 16.dp)
                    .testTag("widget_add_to_home_btn"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.AddCircleOutline,
                    contentDescription = null,
                    tint = PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ana Ekrana Ekle",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PureWhite
                    )
                )
            }
        }

        // 2. Hedef Widget Seçici (Saat | Miladi Takvim)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StudioWidgetTarget.entries.forEach { target ->
                val isSelected = selectedWidgetTarget == target
                val targetShape = RoundedCornerShape(8.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(targetShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = targetShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else primaryColor),
                            onClick = { selectedWidgetTarget = target }
                        )
                        .padding(vertical = 12.dp)
                        .testTag("widget_target_${target.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = target.label,
                        maxLines = 1,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (isSelected) PureWhite else OnSurfaceLight
                        )
                    )
                }
            }
        }

        // 3. Yatay Sekme Şeridi (Mod | Şekil | Boyut | Görünüm | Renk)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetStudioTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val tabShape = RoundedCornerShape(6.dp)
                Box(
                    modifier = Modifier
                        .clip(tabShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = tabShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else primaryColor),
                            onClick = { selectedTab = tab }
                        )
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("widget_tab_${tab.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            color = if (isSelected) PureWhite else OnSurfaceLight
                        )
                    )
                }
            }
        }

        // 4. Seçili Widget'ın Aktif Sekme İçeriği
        if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
            when (selectedTab) {
                WidgetStudioTab.MOD -> ClockWidgetModContent(config = clockConfig, primaryColor = primaryColor)
                WidgetStudioTab.SEKIL -> WidgetShapeSection(
                    primaryColor = primaryColor,
                    cornerRadiusDp = clockConfig.cornerRadiusDp,
                    onCornerRadiusChange = { v ->
                        ClockWidgetPreferencesManager.update(context) { it.copy(cornerRadiusDp = v.coerceIn(0f, 36f)) }
                    },
                    widgetHeightDp = clockConfig.widgetHeightDp,
                    heightRange = 110f..196f,
                    heightSnap = 160f,
                    onHeightChange = { v ->
                        ClockWidgetPreferencesManager.update(context) { it.copy(widgetHeightDp = v.coerceIn(110f, 196f)) }
                    },
                    widgetWidthFraction = clockConfig.widgetWidthFraction,
                    onWidthFractionChange = { v ->
                        ClockWidgetPreferencesManager.update(context) { it.copy(widgetWidthFraction = v.coerceIn(0.60f, 1.0f)) }
                    },
                    borderWidthDp = clockConfig.borderWidthDp,
                    onBorderWidthChange = { bw ->
                        ClockWidgetPreferencesManager.update(context) { it.copy(borderWidthDp = bw) }
                    },
                    borderGlowStyleId = clockConfig.borderGlowStyleId,
                    onGlowStyleChange = { glow ->
                        ClockWidgetPreferencesManager.update(context) {
                            it.copy(
                                borderGlowStyleId = glow.id,
                                borderWidthDp = if (glow != BorderGlowStyle.NONE && it.borderWidthDp <= 0.1f) 2f else it.borderWidthDp
                            )
                        }
                    },
                    testTagPrefix = "clock_widget"
                )
                WidgetStudioTab.BOYUT -> {
                    val sizePresetId = when {
                        abs(clockConfig.scaleFactor - 0.85f) < 0.05f -> "kucuk"
                        abs(clockConfig.scaleFactor - 1.15f) < 0.05f -> "buyuk"
                        abs(clockConfig.scaleFactor - 1.0f) < 0.05f -> "orta"
                        else -> "custom"
                    }
                    WidgetSizeSection(
                        primaryColor = primaryColor,
                        sizePresetId = sizePresetId,
                        scaleFactor = clockConfig.scaleFactor,
                        onSelectPreset = { _, scaleVal, h, w ->
                            ClockWidgetPreferencesManager.update(context) {
                                it.copy(scaleFactor = scaleVal, widgetHeightDp = h, widgetWidthFraction = w)
                            }
                        },
                        onScaleChange = { v ->
                            ClockWidgetPreferencesManager.update(context) { it.copy(scaleFactor = v.coerceIn(0.75f, 1.25f)) }
                        },
                        testTagPrefix = "clock_widget"
                    )
                }
                WidgetStudioTab.GORUNUM -> ClockWidgetAppearanceContent(config = clockConfig, primaryColor = primaryColor)
                WidgetStudioTab.RENK -> WidgetColorSection(
                    primaryColor = primaryColor,
                    accentLabel = "Vurgu",
                    bgColorHex = clockConfig.bgColorHex,
                    bgAlpha = clockConfig.bgAlpha,
                    textColorHex = clockConfig.textColorHex,
                    accentColorHex = clockConfig.accentColorHex,
                    borderColorHex = clockConfig.borderColorHex,
                    onApplyColor = { targetId, picked ->
                        val hex = ClockWidgetPreferencesManager.toHex(picked)
                        ClockWidgetPreferencesManager.update(context) { cur ->
                            when (targetId) {
                                "text" -> cur.copy(textColorHex = hex)
                                "accent" -> cur.copy(accentColorHex = hex)
                                "border" -> cur.copy(
                                    borderColorHex = hex,
                                    borderWidthDp = if (cur.borderWidthDp <= 0.1f) 1f else cur.borderWidthDp
                                )
                                else -> {
                                    val nextAlpha = when {
                                        picked.alpha < 0.9f -> picked.alpha
                                        cur.bgAlpha <= 0.26f -> 1.0f
                                        else -> cur.bgAlpha
                                    }
                                    cur.copy(bgColorHex = hex, bgAlpha = nextAlpha)
                                }
                            }
                        }
                    },
                    onBgAlphaChange = { alpha ->
                        ClockWidgetPreferencesManager.update(context) { it.copy(bgAlpha = alpha) }
                    },
                    onApplyPreset = { preset ->
                        ClockWidgetPreferencesManager.update(context) {
                            it.copy(
                                bgColorHex = preset.bgHex,
                                bgAlpha = preset.bgAlpha,
                                textColorHex = preset.textHex,
                                accentColorHex = preset.accentHex,
                                borderWidthDp = preset.borderWidth,
                                borderColorHex = preset.borderHex
                            )
                        }
                    },
                    testTagPrefix = "clock_widget"
                )
            }
        } else {
            when (selectedTab) {
                WidgetStudioTab.MOD -> GregorianWidgetModContent(config = gregorianConfig, primaryColor = primaryColor)
                WidgetStudioTab.SEKIL -> WidgetShapeSection(
                    primaryColor = primaryColor,
                    cornerRadiusDp = gregorianConfig.cornerRadiusDp,
                    onCornerRadiusChange = { v ->
                        GregorianWidgetPreferencesManager.update(context) { it.copy(cornerRadiusDp = v.coerceIn(0f, 36f)) }
                    },
                    widgetHeightDp = gregorianConfig.widgetHeightDp,
                    heightRange = 110f..204f,
                    heightSnap = 166f,
                    onHeightChange = { v ->
                        GregorianWidgetPreferencesManager.update(context) { it.copy(widgetHeightDp = v.coerceIn(110f, 204f)) }
                    },
                    widgetWidthFraction = gregorianConfig.widgetWidthFraction,
                    onWidthFractionChange = { v ->
                        GregorianWidgetPreferencesManager.update(context) { it.copy(widgetWidthFraction = v.coerceIn(0.60f, 1.0f)) }
                    },
                    borderWidthDp = gregorianConfig.borderWidthDp,
                    onBorderWidthChange = { bw ->
                        GregorianWidgetPreferencesManager.update(context) { it.copy(borderWidthDp = bw) }
                    },
                    borderGlowStyleId = gregorianConfig.borderGlowStyleId,
                    onGlowStyleChange = { glow ->
                        GregorianWidgetPreferencesManager.update(context) {
                            it.copy(
                                borderGlowStyleId = glow.id,
                                borderWidthDp = if (glow != BorderGlowStyle.NONE && it.borderWidthDp <= 0.1f) 2f else it.borderWidthDp
                            )
                        }
                    },
                    testTagPrefix = "gregorian_widget"
                )
                WidgetStudioTab.BOYUT -> {
                    val sizePresetId = when {
                        abs(gregorianConfig.scaleFactor - 0.85f) < 0.05f -> "kucuk"
                        abs(gregorianConfig.scaleFactor - 1.15f) < 0.05f -> "buyuk"
                        abs(gregorianConfig.scaleFactor - 1.0f) < 0.05f -> "orta"
                        else -> "custom"
                    }
                    WidgetSizeSection(
                        primaryColor = primaryColor,
                        sizePresetId = sizePresetId,
                        scaleFactor = gregorianConfig.scaleFactor,
                        onSelectPreset = { _, scaleVal, h, w ->
                            GregorianWidgetPreferencesManager.update(context) {
                                it.copy(scaleFactor = scaleVal, widgetHeightDp = h, widgetWidthFraction = w)
                            }
                        },
                        onScaleChange = { v ->
                            GregorianWidgetPreferencesManager.update(context) { it.copy(scaleFactor = v.coerceIn(0.75f, 1.25f)) }
                        },
                        testTagPrefix = "gregorian_widget"
                    )
                }
                WidgetStudioTab.GORUNUM -> GregorianWidgetAppearanceContent(config = gregorianConfig, primaryColor = primaryColor)
                WidgetStudioTab.RENK -> WidgetColorSection(
                    primaryColor = primaryColor,
                    accentLabel = "Vurgu",
                    bgColorHex = gregorianConfig.bgColorHex,
                    bgAlpha = gregorianConfig.bgAlpha,
                    textColorHex = gregorianConfig.textColorHex,
                    accentColorHex = gregorianConfig.accentColorHex,
                    borderColorHex = gregorianConfig.borderColorHex,
                    onApplyColor = { targetId, picked ->
                        val hex = GregorianWidgetPreferencesManager.toHex(picked)
                        GregorianWidgetPreferencesManager.update(context) { cur ->
                            when (targetId) {
                                "text" -> cur.copy(textColorHex = hex)
                                "accent" -> cur.copy(accentColorHex = hex)
                                "border" -> cur.copy(
                                    borderColorHex = hex,
                                    borderWidthDp = if (cur.borderWidthDp <= 0.1f) 1f else cur.borderWidthDp
                                )
                                else -> {
                                    val nextAlpha = when {
                                        picked.alpha < 0.9f -> picked.alpha
                                        cur.bgAlpha <= 0.26f -> 1.0f
                                        else -> cur.bgAlpha
                                    }
                                    cur.copy(bgColorHex = hex, bgAlpha = nextAlpha)
                                }
                            }
                        }
                    },
                    onBgAlphaChange = { alpha ->
                        GregorianWidgetPreferencesManager.update(context) { it.copy(bgAlpha = alpha) }
                    },
                    onApplyPreset = { preset ->
                        GregorianWidgetPreferencesManager.update(context) {
                            it.copy(
                                bgColorHex = preset.bgHex,
                                bgAlpha = preset.bgAlpha,
                                textColorHex = preset.textHex,
                                accentColorHex = preset.accentHex,
                                borderWidthDp = preset.borderWidth,
                                borderColorHex = preset.borderHex
                            )
                        }
                    },
                    testTagPrefix = "gregorian_widget"
                )
            }
        }
    }
}
