package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

@Composable
fun ZikirmatikReaderCounter(
    modifier: Modifier = Modifier,
    title: String = "Tekrar Sayacı",
    counterKey: String = "global",
    externalCount: Int? = null,
    onExternalIncrement: (() -> Unit)? = null,
    onExternalReset: (() -> Unit)? = null,
    onDismiss: (() -> Unit)? = null,
    centerInParent: Boolean = true,
    maxAvailableWidth: Dp? = null,
    onDragDelta: ((Offset) -> Unit)? = null,
    onDragEnd: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        ZikirCounterPreferences.load(context)
    }

    var localCount by remember(counterKey) {
        mutableIntStateOf(ZikirCounterPreferences.loadCount(context, counterKey))
    }
    val displayCount = externalCount ?: localCount
    val config = ZikirCounterPreferences.config

    val bgColor = ZikirCounterPreferences.parseColorSafe(config.bgColorHex, Color(0xFF18191B))
        .copy(alpha = config.bgAlpha.coerceIn(0f, 1f))
    val fgColor = ZikirCounterPreferences.parseColorSafe(config.textColorHex, Color.White)
    val fgSecondary = fgColor.copy(alpha = 0.78f)
    val accentColor = ZikirCounterPreferences.parseColorSafe(config.accentColorHex, fgColor)
    val onAccentColor = if (accentColor.luminance() > 0.58f) Color(0xFF0F172A) else Color.White
    val borderColor = ZikirCounterPreferences.parseColorSafe(config.borderColorHex, Color.White)
        .copy(alpha = config.borderAlpha.coerceIn(0f, 1f))

    val scale = config.scaleFactor.coerceIn(0.55f, 1.25f)
    val widthFraction = config.widthFraction.coerceIn(0.60f, 1.0f)
    val heightDp = config.heightDp.coerceIn(82f, 196f).dp
    val shape = RoundedCornerShape(config.cornerRadiusDp.dp)
    val style = ZikirCounterStyle.fromId(config.counterStyleId)
    val countText = if (style == ZikirCounterStyle.LED_7_SEGMENT) {
        displayCount.toString().padStart(4, '0')
    } else {
        displayCount.toString()
    }

    val primaryColor = MaterialTheme.colorScheme.primary
    val primaryHex = remember(primaryColor) { ZikirCounterPreferences.toHex(primaryColor) }
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }
    val waves = remember { mutableStateListOf<Animatable<Float, *>>() }

    fun handleIncrement() {
        if (onExternalIncrement != null) {
            onExternalIncrement()
        } else {
            val next = (localCount + 1).coerceAtMost(999_999)
            localCount = next
            ZikirCounterPreferences.saveCount(context, counterKey, next)
        }
        ZikirCounterPreferences.triggerFeedback(context, config.feedbackMode)

        val wave = Animatable(0f)
        waves.add(wave)
        scope.launch {
            wave.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing)
            )
            waves.remove(wave)
        }
    }

    fun handleReset() {
        if (onExternalReset != null) {
            onExternalReset()
        } else {
            localCount = 0
            ZikirCounterPreferences.saveCount(context, counterKey, 0)
        }
        if (config.feedbackMode == ZikirCounterPreferences.FEEDBACK_VIBRATE) {
            ZikirCounterPreferences.triggerFeedback(context, ZikirCounterPreferences.FEEDBACK_VIBRATE, durationMs = 40L)
        }
    }

    val cardWidthModifier = if (maxAvailableWidth != null) {
        Modifier.width(maxAvailableWidth * widthFraction)
    } else {
        Modifier.fillMaxWidth(widthFraction)
    }

    val cardContent: @Composable () -> Unit = {
        Box(
            modifier = (if (centerInParent) Modifier else modifier)
                .then(cardWidthModifier)
                .height(heightDp)
                .clip(shape)
                .background(bgColor)
                .then(
                    if (config.themePresetId == "glass") {
                        Modifier.background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.22f),
                                    Color.White.copy(alpha = 0.06f),
                                    Color.White.copy(alpha = 0.12f)
                                )
                            )
                        )
                    } else Modifier
                )
                .then(
                    if (config.borderWidthDp > 0.1f) {
                        Modifier.border(config.borderWidthDp.dp, borderColor, shape)
                    } else Modifier
                )
                .then(
                    if (onDragDelta != null) {
                        Modifier.pointerInput(onDragDelta, onDragEnd) {
                            detectDragGestures(
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    onDragDelta(dragAmount)
                                },
                                onDragEnd = { onDragEnd?.invoke() },
                                onDragCancel = { onDragEnd?.invoke() }
                            )
                        }
                    } else Modifier
                )
                .testTag("zikirmatik_reader_counter")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = (14f * scale).coerceIn(8f, 20f).dp,
                        vertical = (10f * scale).coerceIn(5f, 16f).dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sol Sütun: Başlık + Sıfırla, Sayaç, Sesli/Sessiz/Titreşim
                Column(
                    modifier = Modifier
                        .weight(1.38f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showTitle) {
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (13f * scale).coerceIn(9f, 16f).sp,
                                    lineHeight = (15f * scale).coerceIn(11f, 19f).sp,
                                    color = fgSecondary,
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        } else {
                            Spacer(modifier = Modifier.width(1.dp))
                        }

                        if (config.showReset) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = ripple(color = fgColor),
                                        onClick = { handleReset() }
                                    )
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                                    .testTag("reader_counter_reset_btn"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Sıfırla",
                                    tint = fgColor.copy(alpha = 0.85f),
                                    modifier = Modifier.size((12f * scale).coerceIn(8.5f, 14f).dp)
                                )
                                Text(
                                    text = "Sıfırla",
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (10.5f * scale).coerceIn(7.5f, 13f).sp,
                                        lineHeight = (12.5f * scale).coerceIn(9f, 15f).sp,
                                        color = fgColor.copy(alpha = 0.85f),
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                            }
                        }
                    }

                    // Orta Satır: 3 Sayaç Modu (Dikey Kaydır) + 6 Tema (Yatay Kaydır)
                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .pointerInput(config.counterStyleId, config.themePresetId, primaryHex) {
                                detectDragGestures(
                                    onDragStart = {
                                        dragAccumX = 0f
                                        dragAccumY = 0f
                                    },
                                    onDrag = { change, dragAmount ->
                                        change.consume()
                                        dragAccumX += dragAmount.x
                                        dragAccumY += dragAmount.y
                                    },
                                    onDragEnd = {
                                        val absX = kotlin.math.abs(dragAccumX)
                                        val absY = kotlin.math.abs(dragAccumY)
                                        val minSwipePx = 1.dp.toPx()
                                        if (absY >= absX && absY > minSwipePx) {
                                            val next = if (dragAccumY < 0f) {
                                                ZikirCounterStyle.next(config.counterStyleId)
                                            } else {
                                                ZikirCounterStyle.previous(config.counterStyleId)
                                            }
                                            ZikirCounterPreferences.update(context) {
                                                it.copy(counterStyleId = next.id)
                                            }
                                        } else if (absX > absY && absX > minSwipePx) {
                                            val nextTheme = if (dragAccumX < 0f) {
                                                ZikirCounterPreferences.nextThemePreset(config.themePresetId, primaryHex)
                                            } else {
                                                ZikirCounterPreferences.previousThemePreset(config.themePresetId, primaryHex)
                                            }
                                            ZikirCounterPreferences.applyThemePreset(context, nextTheme)
                                        }
                                        dragAccumX = 0f
                                        dragAccumY = 0f
                                    },
                                    onDragCancel = {
                                        dragAccumX = 0f
                                        dragAccumY = 0f
                                    }
                                )
                            }
                            .testTag("reader_counter_digit_area"),
                        contentAlignment = Alignment.Center
                    ) {
                        val lengthScale = when {
                            countText.length >= 6 -> 0.70f
                            countText.length == 5 -> 0.84f
                            else -> 1f
                        }
                        val matchedFontSp = (maxHeight.value * 0.96f * lengthScale).coerceIn(22f, 54f)
                        val matchedLineHeightSp = (maxHeight.value * 0.98f).coerceAtLeast(22f)
                        when (style) {
                            ZikirCounterStyle.LED_7_SEGMENT -> ZikirSevenSegmentDisplay(
                                text = countText,
                                activeColor = fgColor,
                                inactiveColor = fgColor.copy(alpha = 0.14f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .fillMaxHeight(0.86f)
                                    .padding(horizontal = 4.dp)
                            )
                            ZikirCounterStyle.KALIN_DIJITAL -> Text(
                                text = countText,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.Black,
                                    fontSize = matchedFontSp.sp,
                                    lineHeight = matchedLineHeightSp.sp,
                                    color = fgColor,
                                    letterSpacing = 1.5.sp,
                                    fontFeatureSettings = "tnum",
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                            ZikirCounterStyle.STANDART -> Text(
                                text = countText,
                                maxLines = 1,
                                softWrap = false,
                                style = TextStyle(
                                    fontFamily = FontFamily.SansSerif,
                                    fontWeight = FontWeight.Light,
                                    fontSize = matchedFontSp.sp,
                                    lineHeight = matchedLineHeightSp.sp,
                                    color = fgColor,
                                    letterSpacing = 1.sp,
                                    fontFeatureSettings = "tnum",
                                    platformStyle = PlatformTextStyle(includeFontPadding = false)
                                )
                            )
                        }
                    }

                    // Alt Satır: Sesli / Sessiz / Titreşim
                    if (config.showFeedbackBar) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(
                                Triple(ZikirCounterPreferences.FEEDBACK_SOUND, "Sesli", Icons.AutoMirrored.Filled.VolumeUp),
                                Triple(ZikirCounterPreferences.FEEDBACK_SILENT, "Sessiz", Icons.AutoMirrored.Filled.VolumeOff),
                                Triple(ZikirCounterPreferences.FEEDBACK_VIBRATE, "Titreşim", Icons.Default.Vibration)
                            ).forEach { (modeId, label, icon) ->
                                val isSelected = config.feedbackMode == modeId
                                val tint = if (isSelected) accentColor else fgColor.copy(alpha = 0.50f)
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable {
                                            ZikirCounterPreferences.setFeedbackMode(context, modeId)
                                        }
                                        .padding(horizontal = 3.dp, vertical = (4f * scale).coerceIn(2f, 6f).dp)
                                        .testTag("reader_counter_mode_$modeId"),
                                    horizontalArrangement = Arrangement.Center,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = label,
                                        tint = tint,
                                        modifier = Modifier.size((11f * scale).coerceIn(8.5f, 14f).dp)
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            fontSize = (9.5f * scale).coerceIn(7f, 11.5f).sp,
                                            lineHeight = (11.5f * scale).coerceIn(8.5f, 14f).sp,
                                            color = tint,
                                            platformStyle = PlatformTextStyle(includeFontPadding = false)
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // Sağ Sütun: +1 ZİKİR Düğmesi + Sonar Dalga Efekti
                BoxWithConstraints(
                    modifier = Modifier
                        .weight(0.82f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    val maxDim = minOf(maxWidth, maxHeight)
                    val btnScale = (scale / 0.75f).coerceIn(0.76f, 1.15f)
                    val outerSize = (maxDim * 0.92f * 0.85f * btnScale).coerceIn(46.dp, 124.dp)
                    val innerSize = outerSize * 0.84f

                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val baseR = outerSize.toPx() * 0.44f
                        val maxExpand = outerSize.toPx() * 0.48f
                        waves.forEach { anim ->
                            val p = anim.value
                            val alpha = (1f - p).coerceIn(0f, 1f) * 0.65f
                            drawCircle(
                                color = accentColor.copy(alpha = alpha),
                                radius = baseR + maxExpand * p,
                                center = center,
                                style = Stroke(width = (2.4f * (1f - p * 0.5f)).dp.toPx())
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(outerSize)
                            .clip(CircleShape)
                            .background(accentColor.copy(alpha = 0.22f))
                            .border(1.5.dp, accentColor.copy(alpha = 0.48f), CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = onAccentColor),
                                onClick = { handleIncrement() }
                            )
                            .testTag("reader_counter_increment_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(innerSize)
                                .clip(CircleShape)
                                .background(accentColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = "+1",
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (outerSize.value * 0.28f).coerceIn(12f, 30f).sp,
                                        color = onAccentColor
                                    )
                                )
                                Text(
                                    text = "ZİKİR",
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (outerSize.value * 0.115f).coerceIn(6.5f, 12f).sp,
                                        color = onAccentColor.copy(alpha = 0.85f)
                                    )
                                )
                            }
                        }
                    }
                }
            }

            if (onDismiss != null) {
                val closeBtnScale = (scale / 0.75f).coerceIn(0.82f, 1.15f)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .size((20f * closeBtnScale).dp)
                        .clip(CircleShape)
                        .background(fgColor.copy(alpha = 0.14f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = fgColor),
                            onClick = onDismiss
                        )
                        .testTag("reader_counter_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Sayacı Kapat",
                        tint = fgColor.copy(alpha = 0.85f),
                        modifier = Modifier.size((12f * closeBtnScale).dp)
                    )
                }
            }
        }
    }

    if (centerInParent) {
        Box(
            modifier = modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            cardContent()
        }
    } else {
        cardContent()
    }
}

@Composable
internal fun ZikirSevenSegmentDisplay(
    text: String,
    activeColor: Color,
    inactiveColor: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val count = text.length.coerceAtLeast(1)
        val totalParts = count + (count - 1) * 0.18f
        val digitW = minOf(size.width / totalParts, size.height / 1.72f).coerceAtLeast(6f)
        val digitH = digitW * 1.72f
        val gap = digitW * 0.18f
        val totalW = count * digitW + (count - 1) * gap
        var cursorX = (size.width - totalW) / 2f
        val topY = (size.height - digitH) / 2f

        text.forEach { ch ->
            val mask = when (ch) {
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
            val t = minOf(digitW * 0.21f, digitH * 0.115f)
            val halfT = t / 2f
            val segGap = t * 0.22f
            val midY = topY + digitH / 2f

            fun horiz(x1: Float, x2: Float, yc: Float, col: Color) {
                val sx = x1 + segGap
                val ex = x2 - segGap
                if (ex <= sx + t) return
                val p = Path().apply {
                    moveTo(sx, yc)
                    lineTo(sx + halfT, yc - halfT)
                    lineTo(ex - halfT, yc - halfT)
                    lineTo(ex, yc)
                    lineTo(ex - halfT, yc + halfT)
                    lineTo(sx + halfT, yc + halfT)
                    close()
                }
                drawPath(p, col)
            }

            fun vert(xc: Float, y1: Float, y2: Float, col: Color) {
                val sy = y1 + segGap
                val ey = y2 - segGap
                if (ey <= sy + t) return
                val p = Path().apply {
                    moveTo(xc, sy)
                    lineTo(xc + halfT, sy + halfT)
                    lineTo(xc + halfT, ey - halfT)
                    lineTo(xc, ey)
                    lineTo(xc - halfT, ey - halfT)
                    lineTo(xc - halfT, sy + halfT)
                    close()
                }
                drawPath(p, col)
            }

            fun c(bit: Int) = if ((mask and (1 shl bit)) != 0) activeColor else inactiveColor

            horiz(cursorX + halfT, cursorX + digitW - halfT, topY + halfT, c(0))
            horiz(cursorX + halfT, cursorX + digitW - halfT, topY + digitH - halfT, c(3))
            horiz(cursorX + halfT, cursorX + digitW - halfT, midY, c(6))
            vert(cursorX + halfT, topY + halfT, midY, c(5))
            vert(cursorX + digitW - halfT, topY + halfT, midY, c(1))
            vert(cursorX + halfT, midY, topY + digitH - halfT, c(4))
            vert(cursorX + digitW - halfT, midY, topY + digitH - halfT, c(2))

            cursorX += digitW + gap
        }
    }
}
