package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class DeskClockStyle(val id: String, val label: String) {
    STANDART("standart", "Standart"),
    KALIN_DIJITAL("kalin_dijital", "Kalın Dijital"),
    LED_7_SEGMENT("led_7_segment", "7-Segment"),
    INCE_MONO("ince_mono", "İnce Mono");

    companion object {
        fun fromId(id: String): DeskClockStyle =
            entries.firstOrNull { it.id == id } ?: LED_7_SEGMENT

        fun next(currentId: String): DeskClockStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx + 1) % entries.size]
        }

        fun previous(currentId: String): DeskClockStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx - 1 + entries.size) % entries.size]
        }
    }
}

@Composable
fun DeskClockDisplay(
    formattedTime: String,
    style: DeskClockStyle,
    fgPrimary: Color,
    textShadow: Shadow? = null,
    baseFontSize: TextUnit = 38.sp,
    swipeDirection: Int = 1,
    isExpanded: Boolean = false,
    isDeskClock: Boolean = false,
    maxClockHeight: Dp = 70.dp,
    deskClockCutoutClearance: Dp = 0.dp,
    contentAlignment: Alignment = if (isExpanded || isDeskClock) Alignment.Center else Alignment.CenterStart,
    modifier: Modifier = Modifier
) {
    val sampleMaskText = if (formattedTime.count { it == ':' } >= 2) "88:88:88" else "88:88"
    AnimatedContent(
        targetState = style,
        transitionSpec = {
            val dir = if (swipeDirection >= 0) 1 else -1
            (slideInVertically(animationSpec = tween(220)) { it / 2 * dir } + fadeIn(tween(180)))
                .togetherWith(slideOutVertically(animationSpec = tween(180)) { -it / 2 * dir } + fadeOut(tween(150)))
        },
        label = "desk_clock_style_transition",
        modifier = modifier
    ) { activeStyle ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = contentAlignment
        ) {
            val availableWidth = maxWidth
            val density = LocalDensity.current
            val textMeasurer = rememberTextMeasurer()
            val digitCount = formattedTime.count { it != ':' }.coerceAtLeast(4)
            val colonCount = formattedTime.count { it == ':' }.coerceAtLeast(1)

            when (activeStyle) {
                DeskClockStyle.STANDART -> {
                    val baseStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum",
                        color = fgPrimary,
                        letterSpacing = if (isDeskClock) 2.sp else if (isExpanded) 0.5.sp else 1.sp,
                        shadow = textShadow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val resolvedFontSize = if (isDeskClock) {
                        val refSp = 120.sp
                        val safeMaxW = if (deskClockCutoutClearance > 0.dp) {
                            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceAtLeast(220.dp)
                        } else {
                            availableWidth * 0.96f
                        }
                        val maxAllowedWidthPx = with(density) { safeMaxW.toPx() }
                        val maxAllowedHeightPx = with(density) { maxClockHeight.toPx() }
                        val measured = remember(availableWidth, maxClockHeight, deskClockCutoutClearance, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = refSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        val widthRatio = if (measured.size.width > 0) maxAllowedWidthPx / measured.size.width.toFloat() else 1f
                        val heightRatio = if (measured.size.height > 0) maxAllowedHeightPx / measured.size.height.toFloat() else 1f
                        val scale = minOf(widthRatio, heightRatio) * 0.98f
                        with(density) { (refSp.toPx() * scale).coerceAtLeast(32.sp.toPx()).toSp() }
                    } else if (isExpanded) {
                        val segMetrics = computeSevenSegmentMetrics(
                            availableWidth = availableWidth,
                            isExpanded = true,
                            maxHeight = maxClockHeight,
                            isDeskClock = false,
                            digitCount = digitCount,
                            colonCount = colonCount
                        )
                        val targetFontDp = segMetrics.digitHeight / 0.76f
                        val initialSp = with(density) { targetFontDp.toSp() }
                        val maxAllowedWidthPx = with(density) { segMetrics.totalWidth.toPx() }
                        val measured = remember(initialSp, availableWidth, maxClockHeight, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = initialSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (initialSp.toPx() * ratio).toSp() }
                        } else {
                            initialSp
                        }
                    } else {
                        val maxAllowedWidthPx = with(density) { (availableWidth - 4.dp).coerceAtLeast(100.dp).toPx() }
                        val measured = remember(baseFontSize, availableWidth, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = baseFontSize),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (baseFontSize.toPx() * ratio).toSp() }
                        } else {
                            baseFontSize
                        }
                    }
                    Text(
                        text = formattedTime,
                        maxLines = 1,
                        softWrap = false,
                        style = baseStyle.copy(
                            fontSize = resolvedFontSize,
                            lineHeight = resolvedFontSize
                        ),
                        modifier = if (isExpanded || isDeskClock) Modifier.wrapContentHeight(unbounded = true) else Modifier
                    )
                }

                DeskClockStyle.KALIN_DIJITAL -> {
                    val baseStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                        color = fgPrimary,
                        letterSpacing = if (isDeskClock) 1.5.sp else 0.4.sp,
                        shadow = textShadow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val resolvedFontSize = if (isDeskClock) {
                        val refSp = 120.sp
                        val safeMaxW = if (deskClockCutoutClearance > 0.dp) {
                            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceAtLeast(220.dp)
                        } else {
                            availableWidth * 0.96f
                        }
                        val maxAllowedWidthPx = with(density) { safeMaxW.toPx() }
                        val maxAllowedHeightPx = with(density) { maxClockHeight.toPx() }
                        val measured = remember(availableWidth, maxClockHeight, deskClockCutoutClearance, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = refSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        val widthRatio = if (measured.size.width > 0) maxAllowedWidthPx / measured.size.width.toFloat() else 1f
                        val heightRatio = if (measured.size.height > 0) maxAllowedHeightPx / measured.size.height.toFloat() else 1f
                        val scale = minOf(widthRatio, heightRatio) * 0.98f
                        with(density) { (refSp.toPx() * scale).coerceAtLeast(32.sp.toPx()).toSp() }
                    } else if (isExpanded) {
                        val segMetrics = computeSevenSegmentMetrics(
                            availableWidth = availableWidth,
                            isExpanded = true,
                            maxHeight = maxClockHeight,
                            isDeskClock = false,
                            digitCount = digitCount,
                            colonCount = colonCount
                        )
                        val targetFontDp = segMetrics.digitHeight / 0.76f
                        val initialSp = with(density) { targetFontDp.toSp() }
                        val maxAllowedWidthPx = with(density) { segMetrics.totalWidth.toPx() }
                        val measured = remember(initialSp, availableWidth, maxClockHeight, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = initialSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (initialSp.toPx() * ratio).toSp() }
                        } else {
                            initialSp
                        }
                    } else {
                        val candidateSp = when {
                            availableWidth < 165.dp -> 28.sp
                            availableWidth < 185.dp -> 31.sp
                            else -> (baseFontSize.value).coerceAtMost(38f).sp
                        }
                        val maxAllowedWidthPx = with(density) { (availableWidth - 4.dp).coerceAtLeast(100.dp).toPx() }
                        val measured = remember(candidateSp, availableWidth, sampleMaskText) {
                            textMeasurer.measure(
                                text = sampleMaskText,
                                style = baseStyle.copy(fontSize = candidateSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (candidateSp.toPx() * ratio).toSp() }
                        } else {
                            candidateSp
                        }
                    }
                    Text(
                        text = formattedTime,
                        maxLines = 1,
                        softWrap = false,
                        style = baseStyle.copy(
                            fontSize = resolvedFontSize,
                            lineHeight = resolvedFontSize
                        ),
                        modifier = if (isExpanded || isDeskClock) Modifier.wrapContentHeight(unbounded = true) else Modifier
                    )
                }

                DeskClockStyle.LED_7_SEGMENT -> {
                    SevenSegmentClockDisplay(
                        formattedTime = formattedTime,
                        activeColor = fgPrimary,
                        inactiveColor = fgPrimary.copy(alpha = if (isDeskClock) 0.04f else 0.14f),
                        availableWidth = availableWidth,
                        isExpanded = isExpanded,
                        isDeskClock = isDeskClock,
                        maxHeight = maxClockHeight,
                        deskClockCutoutClearance = deskClockCutoutClearance
                    )
                }

                DeskClockStyle.INCE_MONO -> {
                    val parts = formattedTime.split(":")
                    val mainHm = if (parts.size >= 2) "${parts[0]}:${parts[1]}" else formattedTime
                    val secPart = if (parts.size >= 3) parts[2] else null
                    val monoSampleMask = if (secPart != null) "88:88 88" else "88:88"
                    val baseStyle = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.ExtraLight,
                        fontFeatureSettings = "tnum",
                        color = fgPrimary,
                        letterSpacing = if (isDeskClock) 2.sp else 0.8.sp,
                        shadow = textShadow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val resolvedFontSize = if (isDeskClock) {
                        val refSp = 120.sp
                        val safeMaxW = if (deskClockCutoutClearance > 0.dp) {
                            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceAtLeast(220.dp)
                        } else {
                            availableWidth * 0.96f
                        }
                        val maxAllowedWidthPx = with(density) { safeMaxW.toPx() }
                        val maxAllowedHeightPx = with(density) { maxClockHeight.toPx() }
                        val measured = remember(availableWidth, maxClockHeight, deskClockCutoutClearance, monoSampleMask) {
                            textMeasurer.measure(
                                text = monoSampleMask,
                                style = baseStyle.copy(fontSize = refSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        val widthRatio = if (measured.size.width > 0) maxAllowedWidthPx / measured.size.width.toFloat() else 1f
                        val heightRatio = if (measured.size.height > 0) maxAllowedHeightPx / measured.size.height.toFloat() else 1f
                        val scale = minOf(widthRatio, heightRatio) * 0.98f
                        with(density) { (refSp.toPx() * scale).coerceAtLeast(32.sp.toPx()).toSp() }
                    } else if (isExpanded) {
                        val segMetrics = computeSevenSegmentMetrics(
                            availableWidth = availableWidth,
                            isExpanded = true,
                            maxHeight = maxClockHeight,
                            isDeskClock = false,
                            digitCount = 4,
                            colonCount = 1
                        )
                        val targetFontDp = segMetrics.digitHeight / 0.74f
                        val initialSp = with(density) { targetFontDp.toSp() }
                        val maxAllowedWidthPx = with(density) {
                            val reserveSec = if (secPart != null) 0.78f else 0.96f
                            (availableWidth * reserveSec).coerceAtLeast(96.dp).toPx()
                        }
                        val measured = remember(initialSp, availableWidth, maxClockHeight, mainHm) {
                            textMeasurer.measure(
                                text = "88:88",
                                style = baseStyle.copy(fontSize = initialSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (initialSp.toPx() * ratio).toSp() }
                        } else {
                            initialSp
                        }
                    } else {
                        val maxAllowedWidthPx = with(density) { (availableWidth - 16.dp).coerceAtLeast(90.dp).toPx() }
                        val measured = remember(baseFontSize, availableWidth, secPart != null) {
                            textMeasurer.measure(
                                text = if (secPart != null) "88:88 88" else "88:88",
                                style = baseStyle.copy(fontSize = baseFontSize),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (baseFontSize.toPx() * ratio).toSp() }
                        } else {
                            baseFontSize
                        }
                    }
                    val secFontSize = with(density) { (resolvedFontSize.toPx() * 0.34f).coerceAtLeast(10.sp.toPx()).toSp() }
                    val secTopOffset = with(density) { (resolvedFontSize.toPx() * 0.16f).toDp() }
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(if (isDeskClock) 10.dp else 5.dp)
                    ) {
                        Text(
                            text = mainHm,
                            maxLines = 1,
                            softWrap = false,
                            style = baseStyle.copy(
                                fontSize = resolvedFontSize,
                                lineHeight = resolvedFontSize
                            )
                        )
                        if (secPart != null) {
                            Text(
                                text = secPart,
                                maxLines = 1,
                                softWrap = false,
                                style = baseStyle.copy(
                                    fontSize = secFontSize,
                                    lineHeight = secFontSize,
                                    fontWeight = FontWeight.Light,
                                    color = fgPrimary.copy(alpha = 0.84f)
                                ),
                                modifier = Modifier.padding(top = secTopOffset)
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class SevenSegmentMetrics(
    val totalWidth: Dp,
    val digitHeight: Dp,
    val digitWidth: Dp,
    val colonWidth: Dp,
    val gap: Dp
)

private fun computeSevenSegmentMetrics(
    availableWidth: Dp,
    isExpanded: Boolean,
    maxHeight: Dp,
    isDeskClock: Boolean = false,
    deskClockCutoutClearance: Dp = 0.dp,
    digitCount: Int = 6,
    colonCount: Int = 2
): SevenSegmentMetrics {
    val safeDigits = digitCount.coerceAtLeast(4)
    val safeColons = colonCount.coerceAtLeast(1)
    val gapCount = (safeDigits + safeColons - 1).coerceAtLeast(4)

    if (isDeskClock) {
        val safeTargetW = if (deskClockCutoutClearance > 0.dp) {
            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceIn(220.dp, 1400.dp)
        } else {
            (availableWidth * 0.96f).coerceIn(220.dp, 1400.dp)
        }
        val gap = (safeTargetW * 0.015f).coerceIn(5.dp, 16.dp)
        val colonWidth = (safeTargetW * 0.036f).coerceIn(8.dp, 28.dp)
        val rawDigitW = ((safeTargetW - colonWidth * safeColons - gap * gapCount) / safeDigits.toFloat()).coerceIn(24.dp, 220.dp)
        val maxDigitH = (maxHeight - 2.dp).coerceIn(60.dp, 280.dp)
        val digitHeight = (rawDigitW * 1.72f).coerceIn(48.dp, maxDigitH)
        val digitWidth = rawDigitW.coerceAtMost(digitHeight / 1.38f)
        val totalWidth = digitWidth * safeDigits.toFloat() + colonWidth * safeColons.toFloat() + gap * gapCount.toFloat()
        return SevenSegmentMetrics(
            totalWidth = totalWidth,
            digitHeight = digitHeight,
            digitWidth = digitWidth,
            colonWidth = colonWidth,
            gap = gap
        )
    }

    val maxW = if (isExpanded) 380.dp else 210.dp
    val minW = minOf(availableWidth - 4.dp, 120.dp).coerceAtLeast(80.dp)
    val totalTargetW = (availableWidth - 4.dp).coerceIn(minW, maxW)
    val maxDigitW = if (isExpanded) 58.dp else 28.dp
    val prelimDigitW = ((totalTargetW * 0.82f) / safeDigits.toFloat()).coerceIn(10.dp, maxDigitW)
    val maxDigitH = if (isExpanded) (maxHeight - 6.dp).coerceIn(18.dp, 90.dp) else 44.dp
    val minDigitH = minOf(18.dp, maxDigitH)
    val digitHeight = (prelimDigitW * 1.72f).coerceIn(minDigitH, maxDigitH)
    val digitWidth = if (isExpanded) (digitHeight / 1.72f).coerceAtMost(prelimDigitW) else prelimDigitW
    val colonWidth = (digitWidth * 0.28f).coerceIn(2.5.dp, if (isExpanded) 16.dp else 9.dp)
    val gap = if (isExpanded) (digitWidth * 0.14f).coerceIn(1.8.dp, 6.dp) else 3.dp
    val totalWidth = digitWidth * safeDigits.toFloat() + colonWidth * safeColons.toFloat() + gap * gapCount.toFloat()
    return SevenSegmentMetrics(
        totalWidth = totalWidth,
        digitHeight = digitHeight,
        digitWidth = digitWidth,
        colonWidth = colonWidth,
        gap = gap
    )
}

@Composable
private fun SevenSegmentClockDisplay(
    formattedTime: String,
    activeColor: Color,
    inactiveColor: Color,
    availableWidth: Dp,
    isExpanded: Boolean = false,
    isDeskClock: Boolean = false,
    maxHeight: Dp = 70.dp,
    deskClockCutoutClearance: Dp = 0.dp
) {
    val digitCount = formattedTime.count { it != ':' }.coerceAtLeast(4)
    val colonCount = formattedTime.count { it == ':' }.coerceAtLeast(1)
    val metrics = computeSevenSegmentMetrics(
        availableWidth = availableWidth,
        isExpanded = isExpanded,
        maxHeight = maxHeight,
        isDeskClock = isDeskClock,
        deskClockCutoutClearance = deskClockCutoutClearance,
        digitCount = digitCount,
        colonCount = colonCount
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(metrics.gap),
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        formattedTime.forEach { ch ->
            if (ch == ':') {
                SevenSegmentColon(
                    color = activeColor,
                    width = metrics.colonWidth,
                    height = metrics.digitHeight
                )
            } else {
                SevenSegmentDigit(
                    digit = ch,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    width = metrics.digitWidth,
                    height = metrics.digitHeight
                )
            }
        }
    }
}

@Composable
private fun SevenSegmentColon(
    color: Color,
    width: Dp,
    height: Dp
) {
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val dotSize = minOf(size.width * 0.70f, size.height * 0.145f).coerceAtLeast(2.dp.toPx())
        val cx = (size.width - dotSize) / 2f
        drawRect(
            color = color,
            topLeft = Offset(cx, size.height * 0.30f - dotSize / 2f),
            size = Size(dotSize, dotSize)
        )
        drawRect(
            color = color,
            topLeft = Offset(cx, size.height * 0.70f - dotSize / 2f),
            size = Size(dotSize, dotSize)
        )
    }
}

@Composable
private fun SevenSegmentDigit(
    digit: Char,
    activeColor: Color,
    inactiveColor: Color,
    width: Dp,
    height: Dp
) {
    val mask = when (digit) {
        '0' -> 0b0111111
        '1' -> 0b0000110
        '2' -> 0b1011011
        '3' -> 0b1001111
        '4' -> 0b1100110
        '5' -> 0b1101101
        '6' -> 0b1111101
        '7' -> 0b0000111
        '8' -> 0b1111111
        '9' -> 0b1101111
        else -> 0
    }

    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val t = minOf(w * 0.21f, h * 0.115f)
        val halfT = t / 2f
        val gap = t * 0.24f
        val midY = h / 2f

        fun horizSegment(x1: Float, x2: Float, yCenter: Float, color: Color) {
            val sx = x1 + gap
            val ex = x2 - gap
            if (ex <= sx + t) return
            val path = Path().apply {
                moveTo(sx, yCenter)
                lineTo(sx + halfT, yCenter - halfT)
                lineTo(ex - halfT, yCenter - halfT)
                lineTo(ex, yCenter)
                lineTo(ex - halfT, yCenter + halfT)
                lineTo(sx + halfT, yCenter + halfT)
                close()
            }
            drawPath(path = path, color = color)
        }

        fun vertSegment(xCenter: Float, y1: Float, y2: Float, color: Color) {
            val sy = y1 + gap
            val ey = y2 - gap
            if (ey <= sy + t) return
            val path = Path().apply {
                moveTo(xCenter, sy)
                lineTo(xCenter + halfT, sy + halfT)
                lineTo(xCenter + halfT, ey - halfT)
                lineTo(xCenter, ey)
                lineTo(xCenter - halfT, ey - halfT)
                lineTo(xCenter - halfT, sy + halfT)
                close()
            }
            drawPath(path = path, color = color)
        }

        fun segColor(bit: Int): Color = if ((mask and (1 shl bit)) != 0) activeColor else inactiveColor

        horizSegment(halfT, w - halfT, halfT, segColor(0))
        horizSegment(halfT, w - halfT, h - halfT, segColor(3))
        horizSegment(halfT, w - halfT, midY, segColor(6))

        vertSegment(halfT, halfT, midY, segColor(5))
        vertSegment(w - halfT, halfT, midY, segColor(1))
        vertSegment(halfT, midY, h - halfT, segColor(4))
        vertSegment(w - halfT, midY, h - halfT, segColor(2))
    }
}

@Composable
fun DeskClockMiniPreview(
    style: DeskClockStyle,
    primaryColor: Color,
    isSelected: Boolean,
    compact: Boolean = false
) {
    val fg = if (isSelected) Color.White else Color(0xFF0F172A)
    val inactiveSeg = if (isSelected) Color.White.copy(alpha = 0.22f) else Color(0xFF0F172A).copy(alpha = 0.14f)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(if (compact) 22.dp else 34.dp),
        contentAlignment = Alignment.Center
    ) {
        when (style) {
            DeskClockStyle.STANDART -> {
                Text(
                    text = "04:12",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        fontSize = if (compact) 16.sp else 23.sp,
                        lineHeight = if (compact) 18.sp else 26.sp,
                        fontFeatureSettings = "tnum",
                        color = fg,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1
                )
            }
            DeskClockStyle.KALIN_DIJITAL -> {
                Text(
                    text = if (compact) "04:12" else "04 : 12",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (compact) 16.sp else 23.sp,
                        lineHeight = if (compact) 18.sp else 26.sp,
                        fontFeatureSettings = "tnum",
                        color = fg,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    ),
                    maxLines = 1
                )
            }
            DeskClockStyle.LED_7_SEGMENT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 1.8.dp else 2.5.dp)
                ) {
                    "04:12".forEach { ch ->
                        if (ch == ':') {
                            SevenSegmentColon(
                                color = fg,
                                width = if (compact) 3.dp else 4.5.dp,
                                height = if (compact) 17.dp else 25.dp
                            )
                        } else {
                            SevenSegmentDigit(
                                digit = ch,
                                activeColor = fg,
                                inactiveColor = inactiveSeg,
                                width = if (compact) 8.5.dp else 13.5.dp,
                                height = if (compact) 17.dp else 25.dp
                            )
                        }
                    }
                }
            }
            DeskClockStyle.INCE_MONO -> {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(if (compact) 1.5.dp else 2.5.dp)
                ) {
                    Text(
                        text = "08:26",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.ExtraLight,
                            fontSize = if (compact) 14.5.sp else 21.sp,
                            lineHeight = if (compact) 17.sp else 24.sp,
                            fontFeatureSettings = "tnum",
                            color = fg,
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        maxLines = 1
                    )
                    Text(
                        text = "43",
                        style = TextStyle(
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Light,
                            fontSize = if (compact) 7.5.sp else 9.5.sp,
                            lineHeight = if (compact) 9.sp else 11.sp,
                            fontFeatureSettings = "tnum",
                            color = fg.copy(alpha = 0.84f),
                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                        ),
                        modifier = Modifier.padding(top = if (compact) 1.5.dp else 2.dp),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
