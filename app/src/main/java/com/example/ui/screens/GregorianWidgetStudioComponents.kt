package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dream.DreamCalendarManager
import com.example.ui.components.VectorMoonPhaseDisc
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.BackgroundContrastAnalyzer.drawAdaptiveCardLightDepth
import com.example.util.BorderGlowRenderer.drawComposeBorderWithGlow
import com.example.util.BorderGlowStyle
import com.example.util.LunarPhaseCalculator
import com.example.widget.GregorianCalendarWidgetProvider
import com.example.widget.GregorianWidgetConfig
import com.example.widget.GregorianWidgetPreferencesManager
import com.example.widget.GregorianWidgetStyle
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

private data class GregorianReadyDesign(
    val id: String,
    val label: String,
    val styleId: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String,
    val showMoon: Boolean = true,
    val showWeekStrip: Boolean = true
)

@Composable
internal fun GregorianWidgetLivePreview(
    config: GregorianWidgetConfig,
    currentDate: LocalDate,
    primaryColor: Color,
    hasDreamOverride: Boolean? = null
) {
    val baseBg = GregorianWidgetPreferencesManager.parseColorSafe(config.bgColorHex, Color(0xFF0A192F))
    val bgColor = baseBg.copy(alpha = config.bgAlpha.coerceIn(0f, 1f))
    val fgColor = GregorianWidgetPreferencesManager.parseColorSafe(config.textColorHex, Color.White)
    val accentColor = GregorianWidgetPreferencesManager.parseColorSafe(config.accentColorHex, Color(0xFFFF6B35))
    val borderColor = GregorianWidgetPreferencesManager.parseColorSafe(config.borderColorHex, Color(0xFF1E3A5F))
    val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)

    val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)
    val widthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
    val heightDp = config.widgetHeightDp.coerceIn(110f, 204f).dp
    val cornerRadius = config.cornerRadiusDp.coerceIn(0f, 36f).dp
    val shape = RoundedCornerShape(cornerRadius)
    val density = LocalDensity.current

    val monthName = DreamCalendarManager.turkishMonths[(currentDate.monthValue - 1).coerceIn(0, 11)]
    val yearDays = DreamCalendarManager.daysInYear(currentDate.year)
    val dayOfYear = currentDate.dayOfYear
    val meta = remember(currentDate) { DreamCalendarManager.getCardMeta(dayOfYear, currentDate.year, currentDate) }
    val weekdayName = meta?.weekdayName ?: ""
    val lunar = remember(currentDate) { LunarPhaseCalculator.forDate(currentDate) }
    val hasTodayDream = hasDreamOverride ?: remember(dayOfYear, ZikirDataStore.zikirDataMap.size) {
        ZikirDataStore.zikirDataMap.containsKey(dayOfYear) &&
            DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(dayOfYear))
    }

    val style = GregorianWidgetStyle.fromId(config.styleId)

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
            .padding(horizontal = (15f * scale).dp, vertical = (11f * scale).dp)
            .testTag("gregorian_widget_live_preview")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                when (style) {
                    GregorianWidgetStyle.KLASIK -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = String.format("%02d", currentDate.dayOfMonth),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (38f * scale).sp,
                                    lineHeight = (38f * scale).sp,
                                    color = fgColor
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width((10f * scale).dp))
                            Box(
                                modifier = Modifier
                                    .width(1.5.dp)
                                    .height((38f * scale).dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(Color.Transparent, fgColor.copy(alpha = 0.45f), Color.Transparent)
                                        )
                                    )
                            )
                            Spacer(modifier = Modifier.width((10f * scale).dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${monthName.uppercase()} ${currentDate.year}",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (10.5f * scale).sp,
                                        letterSpacing = 1.sp,
                                        color = accentColor
                                    ),
                                    maxLines = 1
                                )
                                Text(
                                    text = if (config.showWeekday) weekdayName else monthName,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (16f * scale).sp,
                                        color = fgColor
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = buildList {
                                    if (config.showYearDay) add("$dayOfYear / $yearDays")
                                    if (config.showDreamStatus) add(if (hasTodayDream) "Not Kaydı Var" else "Bugün")
                                }.joinToString(" • ")
                                if (sub.isNotEmpty()) {
                                    Text(
                                        text = sub,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = (10f * scale).sp,
                                            color = fgColor.copy(alpha = 0.72f)
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (config.showMoon) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    VectorMoonPhaseDisc(
                                        illuminationPercent = lunar.illuminationPercent,
                                        isWaxing = lunar.isWaxing,
                                        size = (32f * scale).dp
                                    )
                                    if (config.showMoonPhaseName) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = lunar.phaseName,
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (9f * scale).sp,
                                                color = fgColor.copy(alpha = 0.78f)
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GregorianWidgetStyle.AY_ISIGI -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = currentDate.dayOfMonth.toString(),
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (38f * scale).sp,
                                    lineHeight = (38f * scale).sp,
                                    color = accentColor
                                ),
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width((10f * scale).dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "$monthName ${currentDate.year}",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (15.5f * scale).sp,
                                        color = fgColor
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val sub = buildList {
                                    if (config.showWeekday) add(weekdayName)
                                    if (config.showYearDay) add("$dayOfYear/$yearDays")
                                }.joinToString(" • ")
                                if (sub.isNotEmpty()) {
                                    Text(
                                        text = sub,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Medium,
                                            fontSize = (11f * scale).sp,
                                            color = fgColor.copy(alpha = 0.80f)
                                        ),
                                        maxLines = 1
                                    )
                                }
                                if (config.showDreamStatus) {
                                    Surface(
                                        shape = CircleShape,
                                        color = if (hasTodayDream) accentColor.copy(alpha = 0.18f) else fgColor.copy(alpha = 0.10f)
                                    ) {
                                        Text(
                                            text = if (hasTodayDream) "Not Kaydı Var" else "Bugün",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (9f * scale).sp,
                                                color = if (hasTodayDream) accentColor else fgColor.copy(alpha = 0.78f)
                                            ),
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                            if (config.showMoon) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    VectorMoonPhaseDisc(
                                        illuminationPercent = lunar.illuminationPercent,
                                        isWaxing = lunar.isWaxing,
                                        size = (36f * scale).dp
                                    )
                                    if (config.showMoonPhaseName) {
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = "${lunar.phaseName} • %${lunar.illuminationPercent}",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = (8.8f * scale).sp,
                                                color = fgColor.copy(alpha = 0.82f)
                                            ),
                                            maxLines = 1
                                        )
                                    }
                                }
                            }
                        }
                    }

                    GregorianWidgetStyle.MINIMAL -> {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.align(Alignment.Center),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "${currentDate.dayOfMonth} $monthName ${currentDate.year}",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (18f * scale).sp,
                                        color = fgColor,
                                        textAlign = TextAlign.Center
                                    ),
                                    maxLines = 1
                                )
                                val sub = buildList {
                                    if (config.showWeekday) add(weekdayName)
                                    if (config.showYearDay) add("$dayOfYear / $yearDays")
                                    if (config.showDreamStatus) add(if (hasTodayDream) "Not Kaydı Var" else "Bugün")
                                }.joinToString(" • ")
                                if (sub.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = sub,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (10.5f * scale).sp,
                                            color = accentColor,
                                            textAlign = TextAlign.Center
                                        ),
                                        maxLines = 1
                                    )
                                }
                            }
                            if (config.showMoon) {
                                VectorMoonPhaseDisc(
                                    illuminationPercent = lunar.illuminationPercent,
                                    isWaxing = lunar.isWaxing,
                                    size = (20f * scale).dp,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                )
                            }
                        }
                    }
                }
            }

            if (config.showWeekStrip) {
                GregorianWeekStripPreview(
                    today = currentDate,
                    fgColor = fgColor,
                    accentColor = accentColor,
                    scale = scale
                )
            }
        }
    }
}

@Composable
private fun GregorianWeekStripPreview(
    today: LocalDate,
    fgColor: Color,
    accentColor: Color,
    scale: Float
) {
    val shortDays = remember { listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz") }
    val monday = remember(today) { today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 0 until 7) {
            val d = monday.plusDays(i.toLong())
            val isToday = d == today
            val hasDream = d.year == today.year &&
                ZikirDataStore.zikirDataMap.containsKey(d.dayOfYear) &&
                DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(d.dayOfYear))
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = shortDays[i],
                    style = TextStyle(
                        fontFamily = LocalTurkishFontFamily.current,
                        fontWeight = FontWeight.Bold,
                        fontSize = (8.5f * scale).sp,
                        color = if (isToday) accentColor else fgColor.copy(alpha = 0.62f)
                    ),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size((21f * scale).dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isToday -> accentColor
                                hasDream -> accentColor.copy(alpha = 0.22f)
                                else -> fgColor.copy(alpha = 0.08f)
                            }
                        )
                        .then(
                            if (!isToday && hasDream) {
                                Modifier.border(1.dp, accentColor.copy(alpha = 0.65f), CircleShape)
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = d.dayOfMonth.toString(),
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = (10f * scale).sp,
                            color = if (isToday) Color.White else fgColor
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GregorianWidgetModContent(
    config: GregorianWidgetConfig,
    primaryColor: Color
) {
    val context = LocalContext.current
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("gregorian_widget_mod_card")
    ) {
        Text(
            text = "Miladi Takvim Görünüm Modu",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_gregorian_widget_style")
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            GregorianWidgetStyle.entries.forEach { style ->
                val isSelected = config.styleId == style.id
                val itemShape = RoundedCornerShape(6.dp)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(itemShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0), itemShape)
                        .clickable {
                            GregorianWidgetPreferencesManager.update(context) {
                                it.copy(styleId = style.id)
                            }
                        }
                        .padding(horizontal = 6.dp, vertical = 10.dp)
                        .testTag("gregorian_widget_style_${style.id}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = when (style) {
                            GregorianWidgetStyle.KLASIK -> "14 | ARA"
                            GregorianWidgetStyle.AY_ISIGI -> "14 • Hilâl"
                            GregorianWidgetStyle.MINIMAL -> "14 Aralık"
                        },
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSelected) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = style.label,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 12.sp,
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

        val designs = remember {
            listOf(
                GregorianReadyDesign("gece_ay", "Gece Ay", "ay_isigi", "#0A192F", 1f, "#FFFFFF", "#FF6B35", 1f, "#1E3A5F"),
                GregorianReadyDesign("yaprak", "Takvim Yaprağı", "klasik", "#18191B", 1f, "#FFFFFF", "#FF6B35", 0f, "#FFFFFF"),
                GregorianReadyDesign("cam", "Cam Şeffaf", "ay_isigi", "#0F172A", 0.55f, "#FFFFFF", "#FDE68A", 1f, "#FFFFFF"),
                GregorianReadyDesign("hilal_gece", "Hilâl Gece", "ay_isigi", "#0A192F", 1f, "#F8FAFC", "#38BDF8", 1f, "#1E3A5F"),
                GregorianReadyDesign("altin", "Altın Gece", "klasik", "#0F172A", 1f, "#F8FAFC", "#D4AF37", 1f, "#D4AF37"),
                GregorianReadyDesign("zumrut", "Zümrüt", "ay_isigi", "#064E3B", 1f, "#ECFDF5", "#FDE68A", 1f, "#10B981")
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            designs.forEach { preset ->
                val isSelected = config.styleId == preset.styleId &&
                    config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                    config.textColorHex.equals(preset.textHex, ignoreCase = true) &&
                    config.accentColorHex.equals(preset.accentHex, ignoreCase = true) &&
                    abs(config.bgAlpha - preset.bgAlpha) < 0.05f
                WidgetOptionChip(
                    label = preset.label,
                    isSelected = isSelected,
                    primaryColor = primaryColor,
                    onClick = {
                        GregorianWidgetPreferencesManager.update(context) {
                            it.copy(
                                styleId = preset.styleId,
                                bgColorHex = preset.bgHex,
                                bgAlpha = preset.bgAlpha,
                                textColorHex = preset.textHex,
                                accentColorHex = preset.accentHex,
                                borderWidthDp = preset.borderWidth,
                                borderColorHex = preset.borderHex,
                                showMoon = preset.showMoon,
                                showWeekStrip = preset.showWeekStrip
                            )
                        }
                    },
                    modifier = Modifier.testTag("gregorian_widget_design_${preset.id}")
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun GregorianWidgetAppearanceContent(
    config: GregorianWidgetConfig,
    primaryColor: Color
) {
    val context = LocalContext.current
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("gregorian_widget_elements_card")
    ) {
        Text(
            text = "Görünüm Öğeleri",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            ),
            modifier = Modifier.testTag("subheading_gregorian_widget_elements")
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetOptionChip(
                label = "Ay Görseli",
                isSelected = config.showMoon,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showMoon = !it.showMoon) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_moon")
            )
            WidgetOptionChip(
                label = "Ay Evresi Adı",
                isSelected = config.showMoonPhaseName,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showMoonPhaseName = !it.showMoonPhaseName) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_moon_name")
            )
            WidgetOptionChip(
                label = "Yıl Günü",
                isSelected = config.showYearDay,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showYearDay = !it.showYearDay) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_year_day")
            )
            WidgetOptionChip(
                label = "Hafta Günü",
                isSelected = config.showWeekday,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showWeekday = !it.showWeekday) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_weekday")
            )
            WidgetOptionChip(
                label = "Not Durumu",
                isSelected = config.showDreamStatus,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showDreamStatus = !it.showDreamStatus) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_dream_status")
            )
            WidgetOptionChip(
                label = "Haftalık Şerit",
                isSelected = config.showWeekStrip,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showWeekStrip = !it.showWeekStrip) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_week_strip")
            )
            WidgetOptionChip(
                label = "Işık Derinliği",
                isSelected = config.showLightDepth,
                primaryColor = primaryColor,
                onClick = { GregorianWidgetPreferencesManager.update(context) { it.copy(showLightDepth = !it.showLightDepth) } },
                modifier = Modifier.testTag("gregorian_widget_toggle_light_depth")
            )
        }
    }
}

internal fun requestPinGregorianWidget(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val manager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, GregorianCalendarWidgetProvider::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, GregorianCalendarWidgetProvider::class.java).apply {
                action = GregorianCalendarWidgetProvider.ACTION_REFRESH_GREGORIAN_WIDGET
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                1002,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            manager.requestPinAppWidget(provider, null, successCallback)
            return
        }
    }
    Toast.makeText(
        context,
        "Ana ekranınıza uzun basıp Widget'lar bölümünden \"Miladi Takvim\" widget'ını ekleyebilirsiniz.",
        Toast.LENGTH_LONG
    ).show()
}
