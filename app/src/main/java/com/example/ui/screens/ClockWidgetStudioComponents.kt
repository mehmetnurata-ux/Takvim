package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.DeskClockDisplay
import com.example.ui.components.DeskClockMiniPreview
import com.example.ui.components.DeskClockStyle
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.BackgroundContrastAnalyzer.drawAdaptiveCardLightDepth
import com.example.util.BorderGlowRenderer.drawComposeBorderWithGlow
import com.example.util.BorderGlowStyle
import com.example.widget.ClockDeskWidgetProvider
import com.example.widget.ClockWidgetConfig
import com.example.widget.ClockWidgetPreferencesManager
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private data class ClockReadyPreset(
    val id: String,
    val label: String,
    val styleId: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String,
    val showDate: Boolean = true,
    val showYearDay: Boolean = true,
    val showDreamStatus: Boolean = true,
    val showSeconds: Boolean = true,
    val showProgressBar: Boolean = true
)

@Composable
internal fun ClockWidgetLivePreview(
    config: ClockWidgetConfig,
    currentDate: LocalDate,
    currentTime: LocalTime,
    yearDayLabel: String,
    hasTodayDream: Boolean,
    primaryColor: Color,
    onClockStyleChange: (String) -> Unit,
    enableSwipeStyleChange: Boolean = true
) {
    val baseBg = ClockWidgetPreferencesManager.parseColorSafe(config.bgColorHex, Color(0xFF18191B))
    val bgColor = baseBg.copy(alpha = config.bgAlpha.coerceIn(0f, 1f))
    val fgColor = ClockWidgetPreferencesManager.parseColorSafe(config.textColorHex, Color.White)
    val accentColor = ClockWidgetPreferencesManager.parseColorSafe(config.accentColorHex, Color(0xFFFF6B35))
    val borderColor = ClockWidgetPreferencesManager.parseColorSafe(config.borderColorHex, Color.White)
    val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)

    val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)
    val widthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
    val heightDp = config.widgetHeightDp.coerceIn(110f, 196f).dp
    val cornerRadius = config.cornerRadiusDp.coerceIn(0f, 36f).dp
    val shape = RoundedCornerShape(cornerRadius)

    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr")) }
    val timePattern = if (config.showSeconds) "HH:mm:ss" else "HH:mm"
    val formattedTime = currentTime.format(DateTimeFormatter.ofPattern(timePattern, Locale.US))
    val totalSeconds = currentTime.hour * 3600 + currentTime.minute * 60 + currentTime.second
    val dayProgress = (totalSeconds / 86400f).coerceIn(0f, 1f)

    val haptic = LocalHapticFeedback.current
    val density = LocalDensity.current
    var dragAccum by remember { mutableFloatStateOf(0f) }
    var swipeDir by remember { mutableIntStateOf(1) }

    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(heightDp)
            .drawBehind {
                drawComposeBorderWithGlow(
                    style = glowStyle,
                    borderWidthPx = config.borderWidthDp * density.density,
                    cornerRadiusPx = cornerRadius.toPx(),
                    borderColor = borderColor,
                    themeColor = primaryColor
                )
            }
            .clip(shape)
            .background(bgColor)
            .drawBehind {
                drawAdaptiveCardLightDepth(
                    bgColor = baseBg,
                    bgAlpha = config.bgAlpha,
                    accentColor = accentColor,
                    enabled = config.showLightDepth
                )
            }
            .then(
                if (enableSwipeStyleChange) {
                    Modifier.pointerInput(config.clockStyleId) {
                        detectVerticalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                                if (abs(dragAccum) >= 48f) {
                                    val next = if (dragAccum < 0f) {
                                        swipeDir = 1
                                        DeskClockStyle.next(config.clockStyleId)
                                    } else {
                                        swipeDir = -1
                                        DeskClockStyle.previous(config.clockStyleId)
                                    }
                                    onClockStyleChange(next.id)
                                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    dragAccum = 0f
                                }
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = (16f * scale).dp, vertical = (12f * scale).dp)
            .testTag("clock_widget_live_preview")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (config.showYearDay || config.showDreamStatus) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (config.showYearDay) {
                        Text(
                            text = yearDayLabel,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = (11f * scale).sp,
                                color = fgColor.copy(alpha = 0.78f)
                            ),
                            maxLines = 1
                        )
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }

                    if (config.showDreamStatus) {
                        Surface(
                            shape = CircleShape,
                            color = if (hasTodayDream) accentColor.copy(alpha = 0.18f) else fgColor.copy(alpha = 0.10f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (hasTodayDream) accentColor.copy(alpha = 0.45f) else fgColor.copy(alpha = 0.22f)
                            )
                        ) {
                            Text(
                                text = if (hasTodayDream) "Not Kaydı Var" else "Bugün",
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (9.5f * scale).sp,
                                    color = if (hasTodayDream) accentColor else fgColor.copy(alpha = 0.86f)
                                ),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                DeskClockDisplay(
                    formattedTime = formattedTime,
                    style = DeskClockStyle.fromId(config.clockStyleId),
                    fgPrimary = fgColor,
                    baseFontSize = (36f * scale).sp,
                    swipeDirection = swipeDir,
                    isExpanded = true,
                    maxClockHeight = (62f * scale).dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (config.showDate) {
                    Text(
                        text = currentDate.format(dateFormatter),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = (12f * scale).sp,
                            color = fgColor.copy(alpha = 0.86f)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (config.showProgressBar) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height((5f * scale).dp)
                                .clip(CircleShape)
                                .background(fgColor.copy(alpha = 0.16f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(dayProgress.coerceAtLeast(0.03f))
                                    .height((5f * scale).dp)
                                    .clip(CircleShape)
                                    .background(accentColor)
                            )
                        }
                        Text(
                            text = "%${(dayProgress * 100f).toInt()}",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = (10f * scale).sp,
                                color = fgColor.copy(alpha = 0.78f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClockWidgetModContent(
    config: ClockWidgetConfig,
    primaryColor: Color
) {
    val context = LocalContext.current
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("clock_widget_mod_card")
    ) {
        Text(
            text = "Saat Görünüm Stili",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_clock_widget_style")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            DeskClockStyle.entries.forEach { clockStyle ->
                val isSelected = config.clockStyleId == clockStyle.id
                val itemShape = RoundedCornerShape(8.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0), itemShape)
                        .clickable {
                            ClockWidgetPreferencesManager.update(context) {
                                it.copy(clockStyleId = clockStyle.id)
                            }
                        }
                        .padding(horizontal = 4.dp, vertical = 9.dp)
                        .testTag("clock_widget_style_${clockStyle.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    DeskClockMiniPreview(
                        style = clockStyle,
                        primaryColor = primaryColor,
                        isSelected = isSelected,
                        compact = true
                    )
                    Text(
                        text = clockStyle.label,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 10.5.sp,
                            letterSpacing = (-0.2).sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Hazır Tasarımlar",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )

        val readyDesigns = remember {
            listOf(
                ClockReadyPreset("klasik", "Klasik", "standart", "#18191B", 1f, "#FFFFFF", "#FF6B35", 0f, "#FFFFFF"),
                ClockReadyPreset("cam", "Cam Saat", "standart", "#0F172A", 0.52f, "#FFFFFF", "#38BDF8", 1f, "#FFFFFF"),
                ClockReadyPreset("minimal", "Minimal", "kalin_dijital", "#FFFFFF", 1f, "#0F172A", "#FF6B35", 1f, "#E2E8F0", showSeconds = false),
                ClockReadyPreset("gece", "Gece", "led_7_segment", "#000000", 1f, "#FDE68A", "#FDE68A", 1f, "#334155"),
                ClockReadyPreset("turuncu", "Kehribar", "kalin_dijital", "#18191B", 1f, "#FF6B35", "#FFFFFF", 0f, "#FFFFFF"),
                ClockReadyPreset("led", "LED Neon", "led_7_segment", "#0A192F", 1f, "#22D3EE", "#22D3EE", 1f, "#1E3A5F")
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            readyDesigns.forEach { preset ->
                val isSelected = config.clockStyleId == preset.styleId &&
                    config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                    config.textColorHex.equals(preset.textHex, ignoreCase = true) &&
                    abs(config.bgAlpha - preset.bgAlpha) < 0.05f
                WidgetOptionChip(
                    label = preset.label,
                    isSelected = isSelected,
                    primaryColor = primaryColor,
                    onClick = {
                        ClockWidgetPreferencesManager.update(context) {
                            it.copy(
                                clockStyleId = preset.styleId,
                                bgColorHex = preset.bgHex,
                                bgAlpha = preset.bgAlpha,
                                textColorHex = preset.textHex,
                                accentColorHex = preset.accentHex,
                                borderWidthDp = preset.borderWidth,
                                borderColorHex = preset.borderHex,
                                showDate = preset.showDate,
                                showYearDay = preset.showYearDay,
                                showDreamStatus = preset.showDreamStatus,
                                showSeconds = preset.showSeconds,
                                showProgressBar = preset.showProgressBar
                            )
                        }
                    },
                    modifier = Modifier.testTag("clock_widget_design_${preset.id}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ClockWidgetAppearanceContent(
    config: ClockWidgetConfig,
    primaryColor: Color
) {
    val context = LocalContext.current
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("clock_widget_elements_card")
    ) {
        Text(
            text = "Görünüm Öğeleri",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_clock_widget_elements")
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetOptionChip(
                label = "Tarih",
                isSelected = config.showDate,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showDate = !it.showDate) } },
                modifier = Modifier.testTag("clock_widget_toggle_date")
            )
            WidgetOptionChip(
                label = "Yıl Günü",
                isSelected = config.showYearDay,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showYearDay = !it.showYearDay) } },
                modifier = Modifier.testTag("clock_widget_toggle_year_day")
            )
            WidgetOptionChip(
                label = "Not Durumu",
                isSelected = config.showDreamStatus,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showDreamStatus = !it.showDreamStatus) } },
                modifier = Modifier.testTag("clock_widget_toggle_dream_status")
            )
            WidgetOptionChip(
                label = "Saniye",
                isSelected = config.showSeconds,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showSeconds = !it.showSeconds) } },
                modifier = Modifier.testTag("clock_widget_toggle_seconds")
            )
            WidgetOptionChip(
                label = "Gün Çubuğu",
                isSelected = config.showProgressBar,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showProgressBar = !it.showProgressBar) } },
                modifier = Modifier.testTag("clock_widget_toggle_progress")
            )
            WidgetOptionChip(
                label = "Işık Derinliği",
                isSelected = config.showLightDepth,
                primaryColor = primaryColor,
                onClick = { ClockWidgetPreferencesManager.update(context) { it.copy(showLightDepth = !it.showLightDepth) } },
                modifier = Modifier.testTag("clock_widget_toggle_light_depth")
            )
        }
    }
}

internal fun requestPinClockWidget(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, ClockDeskWidgetProvider::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, ClockDeskWidgetProvider::class.java).apply {
                action = ClockDeskWidgetProvider.ACTION_REFRESH_CLOCK_WIDGET
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                1001,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            manager.requestPinAppWidget(provider, null, successCallback)
            return
        }
    }
    Toast.makeText(
        context,
        "Ana ekranınıza uzun basıp Widget'lar bölümünden \"Masaüstü Saati\" widget'ını ekleyebilirsiniz.",
        Toast.LENGTH_LONG
    ).show()
}
