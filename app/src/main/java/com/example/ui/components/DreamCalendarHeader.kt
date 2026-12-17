package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dream.CalendarCardMeta
import com.example.dream.DreamCalendarManager
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.LunarPhaseCalculator
import kotlin.math.abs

enum class CalendarHeaderStyle(val id: String, val label: String) {
    KLASIK("klasik", "Takvim Yaprağı"),
    AY_ISIGI("ay_isigi", "Hilâl & Takvim"),
    MINIMAL("minimal", "Sade Şerit");

    companion object {
        fun fromId(id: String): CalendarHeaderStyle =
            entries.firstOrNull { it.id == id } ?: KLASIK
    }
}

@Composable
fun DreamCardCalendarHeader(
    calendarMeta: CalendarCardMeta,
    filteredHomeCards: List<Int>,
    todayCardNumber: Int,
    style: CalendarHeaderStyle = CalendarHeaderStyle.KLASIK,
    compact: Boolean = false,
    onSelectCardNumber: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalDaysInYear = remember(calendarMeta.date.year) {
        DreamCalendarManager.daysInYear(calendarMeta.date.year)
    }
    val canJumpToday = !calendarMeta.isToday && todayCardNumber > 0 && filteredHomeCards.contains(todayCardNumber)
    val lunarPhase = remember(calendarMeta.date) {
        LunarPhaseCalculator.forDate(calendarMeta.date)
    }

    when (style) {
        CalendarHeaderStyle.KLASIK -> {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color.White.copy(alpha = 0.10f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 14.dp else 18.dp,
                            vertical = if (compact) 10.dp else 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = String.format("%02d", calendarMeta.dayOfMonth),
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.ExtraLight,
                            fontSize = if (compact) 36.sp else 48.sp,
                            lineHeight = if (compact) 36.sp else 48.sp,
                            letterSpacing = (-1.5).sp,
                            color = Color.White
                        ),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.width(if (compact) 12.dp else 16.dp))

                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .height(if (compact) 32.dp else 44.dp)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.45f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )

                    Spacer(modifier = Modifier.width(if (compact) 12.dp else 16.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${calendarMeta.monthName.uppercase()} ${calendarMeta.date.year}",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 10.sp else 11.5.sp,
                                letterSpacing = 1.6.sp,
                                color = Color(0xFFFDE68A)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = calendarMeta.weekdayName,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (compact) 17.sp else 21.sp,
                                lineHeight = if (compact) 21.sp else 26.sp,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    YearDayJumpBadge(
                        text = "${calendarMeta.cardNumber} / $totalDaysInYear",
                        canJumpToday = canJumpToday,
                        compact = compact,
                        onJumpToday = { onSelectCardNumber(todayCardNumber) }
                    )
                }
            }
        }

        CalendarHeaderStyle.AY_ISIGI -> {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.24f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.24f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 14.dp else 18.dp,
                            vertical = if (compact) 10.dp else 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${calendarMeta.dayOfMonth}",
                        style = TextStyle(
                            fontFamily = FontFamily.SansSerif,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 34.sp else 44.sp,
                            lineHeight = if (compact) 34.sp else 44.sp,
                            letterSpacing = (-1).sp,
                            color = Color(0xFFFDE68A)
                        ),
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.width(if (compact) 10.dp else 14.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "${calendarMeta.monthName} ${calendarMeta.date.year}",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = if (compact) 15.sp else 18.sp,
                                color = Color.White
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${calendarMeta.weekdayName} • ${calendarMeta.cardNumber}/$totalDaysInYear",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = if (compact) 11.sp else 12.5.sp,
                                color = Color.White.copy(alpha = 0.82f)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .then(
                                if (canJumpToday) {
                                    Modifier.clickable { onSelectCardNumber(todayCardNumber) }
                                } else {
                                    Modifier
                                }
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        VectorMoonPhaseDisc(
                            illuminationPercent = lunarPhase.illuminationPercent,
                            isWaxing = lunarPhase.isWaxing,
                            size = if (compact) 32.dp else 40.dp
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = if (canJumpToday) "Bugün" else lunarPhase.phaseName,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (compact) 9.5.sp else 10.5.sp,
                                color = if (canJumpToday) Color(0xFFFDE68A) else Color.White.copy(alpha = 0.85f)
                            ),
                            maxLines = 1
                        )
                    }
                }
            }
        }

        CalendarHeaderStyle.MINIMAL -> {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.06f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.14f)),
                modifier = modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = if (compact) 12.dp else 16.dp,
                            vertical = if (compact) 8.dp else 12.dp
                        ),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "${calendarMeta.dayOfMonth} ${calendarMeta.monthName} ${calendarMeta.date.year}",
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Bold,
                            fontSize = if (compact) 16.sp else 19.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${calendarMeta.weekdayName} • ${calendarMeta.cardNumber} / $totalDaysInYear",
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = if (compact) 11.sp else 12.5.sp,
                                color = Color(0xFFFDE68A)
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (canJumpToday) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier.clickable { onSelectCardNumber(todayCardNumber) }
                            ) {
                                Text(
                                    text = "Bugün",
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.sp,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun YearDayJumpBadge(
    text: String,
    canJumpToday: Boolean,
    compact: Boolean,
    onJumpToday: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f)),
        modifier = if (canJumpToday) {
            Modifier.clickable(onClick = onJumpToday)
        } else {
            Modifier
        }
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = if (compact) 8.dp else 10.dp,
                vertical = if (compact) 5.dp else 6.dp
            ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Default.NightsStay,
                contentDescription = null,
                tint = Color(0xFFFCD34D),
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Text(
                text = text,
                style = TextStyle(
                    fontFamily = LocalTurkishFontFamily.current,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = if (compact) 10.sp else 11.sp,
                    color = Color.White.copy(alpha = 0.92f)
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun VectorMoonPhaseDisc(
    illuminationPercent: Int,
    isWaxing: Boolean,
    size: Dp = 36.dp,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier.size(size)) {
        val radius = this.size.minDimension / 2f
        val cx = this.size.width / 2f
        val cy = this.size.height / 2f

        // Soft outer glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFEF3C7).copy(alpha = 0.30f),
                    Color.Transparent
                ),
                center = Offset(cx, cy),
                radius = radius * 1.25f
            ),
            radius = radius * 1.25f,
            center = Offset(cx, cy)
        )

        // Dark side of the moon
        drawCircle(
            color = Color(0xFF0F172A).copy(alpha = 0.85f),
            radius = radius,
            center = Offset(cx, cy)
        )

        val fraction = (illuminationPercent / 100f).coerceIn(0f, 1f)
        val litPath = Path().apply {
            val outerRect = Rect(cx - radius, cy - radius, cx + radius, cy + radius)
            if (fraction >= 0.985f) {
                addOval(outerRect)
            } else if (fraction > 0.015f) {
                val f = fraction.coerceIn(0.02f, 0.98f)
                val a = radius * abs(2f * f - 1f)
                val innerRect = Rect(cx - a, cy - radius, cx + a, cy + radius)
                if (isWaxing) {
                    moveTo(cx, cy - radius)
                    arcTo(outerRect, -90f, 180f, false)
                    when {
                        a < 0.5f -> lineTo(cx, cy - radius)
                        f >= 0.5f -> arcTo(innerRect, 90f, 180f, false)
                        else -> arcTo(innerRect, 90f, -180f, false)
                    }
                    close()
                } else {
                    moveTo(cx, cy - radius)
                    arcTo(outerRect, -90f, -180f, false)
                    when {
                        a < 0.5f -> lineTo(cx, cy - radius)
                        f >= 0.5f -> arcTo(innerRect, 90f, -180f, false)
                        else -> arcTo(innerRect, 90f, 180f, false)
                    }
                    close()
                }
            }
        }

        clipPath(litPath) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color(0xFFFFFBEB),
                        Color(0xFFFDE68A),
                        Color(0xFFE2E8F0)
                    ),
                    center = Offset(cx - radius * 0.25f, cy - radius * 0.25f),
                    radius = radius * 1.4f
                ),
                radius = radius,
                center = Offset(cx, cy)
            )
        }

        // Subtle rim
        drawCircle(
            color = Color.White.copy(alpha = 0.28f),
            radius = radius,
            center = Offset(cx, cy),
            style = Stroke(width = 1.dp.toPx())
        )
    }
}

@Composable
fun CalendarHeaderMiniPreview(
    style: CalendarHeaderStyle,
    primaryColor: Color,
    isSelected: Boolean
) {
    val accent = if (isSelected) primaryColor else Color(0xFF1E293B)
    val muted = Color(0xFF64748B)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF8FAFC))
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        when (style) {
            CalendarHeaderStyle.KLASIK -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "14",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Light,
                            color = accent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Box(modifier = Modifier.width(1.dp).height(14.dp).background(accent.copy(alpha = 0.35f)))
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text("ARALIK", fontSize = 6.sp, fontWeight = FontWeight.Bold, lineHeight = 7.sp, color = accent)
                            Text("Pzt", fontSize = 7.sp, fontWeight = FontWeight.SemiBold, lineHeight = 8.sp, color = muted)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(accent.copy(alpha = 0.10f))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text("348", fontSize = 6.sp, fontWeight = FontWeight.Bold, color = accent)
                    }
                }
            }
            CalendarHeaderStyle.AY_ISIGI -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "14",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = accent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Column {
                            Text("Aralık", fontSize = 7.5.sp, fontWeight = FontWeight.Bold, lineHeight = 8.5.sp, color = Color(0xFF0F172A))
                            Text("Pzt • 348", fontSize = 6.sp, lineHeight = 7.sp, color = muted)
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.20f))
                            .border(1.dp, accent.copy(alpha = 0.55f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(9.dp)
                        )
                    }
                }
            }
            CalendarHeaderStyle.MINIMAL -> {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "14 Aralık 2026",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 10.sp,
                        color = accent,
                        maxLines = 1
                    )
                    Text(
                        text = "Pazartesi • 348/365",
                        fontSize = 6.sp,
                        lineHeight = 7.sp,
                        color = muted,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
