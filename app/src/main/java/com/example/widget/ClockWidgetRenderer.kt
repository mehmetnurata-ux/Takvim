package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.dream.DreamCalendarManager
import com.example.ui.components.DeskClockStyle
import com.example.ui.screens.ZikirDataStore
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowRenderer
import com.example.util.BorderGlowStyle
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

data class ClockWidgetRenderResult(
    val bitmap: Bitmap,
    val clockTopPx: Int,
    val clockHeightPx: Int,
    val clockTextSizeSp: Float,
    val textColorInt: Int,
    val clockStyle: DeskClockStyle
)

object ClockWidgetRenderer {

    fun render(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        config: ClockWidgetConfig
    ): ClockWidgetRenderResult {
        val w = widthPx.coerceAtLeast(320)
        val h = heightPx.coerceAtLeast(180)
        val density = context.resources.displayMetrics.density
        val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val baseBgInt = ClockWidgetPreferencesManager.parseAndroidColorSafe(
            config.bgColorHex,
            Color.parseColor("#18191B")
        )
        val bgAlphaInt = (config.bgAlpha.coerceIn(0f, 1f) * 255f).toInt()
        val bgColorWithAlpha = Color.argb(
            bgAlphaInt,
            Color.red(baseBgInt),
            Color.green(baseBgInt),
            Color.blue(baseBgInt)
        )

        val fgInt = ClockWidgetPreferencesManager.parseAndroidColorSafe(config.textColorHex, Color.WHITE)
        val accentInt = ClockWidgetPreferencesManager.parseAndroidColorSafe(
            config.accentColorHex,
            Color.parseColor("#FF6B35")
        )
        val borderColorInt = ClockWidgetPreferencesManager.parseAndroidColorSafe(config.borderColorHex, Color.WHITE)

        val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)
        val themeColorInt = BorderGlowRenderer.resolveAppThemeColorInt(context)

        val insetPx = if (glowStyle != BorderGlowStyle.NONE) (4f * density) else 0f
        val rect = RectF(insetPx, insetPx, w - insetPx, h - insetPx)
        val cornerPx = (config.cornerRadiusDp * density).coerceAtMost(minOf(rect.width(), rect.height()) / 2f)

        val clipPath = Path().apply {
            addRoundRect(rect, cornerPx, cornerPx, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = bgColorWithAlpha
        }
        canvas.drawRect(rect, bgPaint)

        BackgroundContrastAnalyzer.drawAdaptiveWidgetLightDepthCanvas(
            canvas = canvas,
            bounds = rect,
            bgColorInt = baseBgInt,
            bgAlpha = config.bgAlpha,
            accentColorInt = accentInt,
            enabled = config.showLightDepth
        )

        val padH = (16f * density * scale).coerceAtLeast(10f * density)
        val padV = (12f * density * scale).coerceAtLeast(8f * density)
        val contentLeft = rect.left + padH
        val contentRight = rect.right - padH
        val contentWidth = (contentRight - contentLeft).coerceAtLeast(40f)
        val contentTop = rect.top + padV
        val contentBottom = rect.bottom - padV

        val varelaTypeface = try {
            ResourcesCompat.getFont(context, R.font.varela) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        val today = LocalDate.now()
        val nowTime = LocalTime.now()
        val yearDays = DreamCalendarManager.daysInYear(today.year)
        val yearDayNum = today.dayOfYear
        val hasTodayDream = if (ZikirDataStore.zikirDataMap.containsKey(yearDayNum)) {
            DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(yearDayNum))
        } else {
            false
        }

        val hasTopRow = config.showYearDay || config.showDreamStatus
        val topRowHeight = if (hasTopRow) 20f * density * scale else 0f

        if (hasTopRow) {
            val topCenterY = contentTop + topRowHeight / 2f
            if (config.showYearDay) {
                val yearDayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = Typeface.create(varelaTypeface, Typeface.BOLD)
                    textSize = 11f * density * scale
                    color = withAlpha(fgInt, 0.78f)
                }
                val fm = yearDayPaint.fontMetrics
                val baseY = topCenterY - (fm.ascent + fm.descent) / 2f
                canvas.drawText("$yearDayNum / $yearDays. Gün", contentLeft, baseY, yearDayPaint)
            }

            if (config.showDreamStatus) {
                val badgeLabel = if (hasTodayDream) "Not Kaydı Var" else "Bugün"
                val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = Typeface.create(varelaTypeface, Typeface.BOLD)
                    textSize = 10f * density * scale
                    color = if (hasTodayDream) accentInt else withAlpha(fgInt, 0.85f)
                }
                val textW = badgePaint.measureText(badgeLabel)
                val pillPadH = 8f * density * scale
                val pillH = 18f * density * scale
                val pillW = textW + pillPadH * 2f
                val pillRect = RectF(
                    contentRight - pillW,
                    topCenterY - pillH / 2f,
                    contentRight,
                    topCenterY + pillH / 2f
                )
                val pillBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.FILL
                    color = if (hasTodayDream) withAlpha(accentInt, 0.18f) else withAlpha(fgInt, 0.10f)
                }
                canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBgPaint)
                val pillBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = 1f * density
                    color = if (hasTodayDream) withAlpha(accentInt, 0.45f) else withAlpha(fgInt, 0.22f)
                }
                canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, pillBorderPaint)
                val fm = badgePaint.fontMetrics
                val textBaseY = topCenterY - (fm.ascent + fm.descent) / 2f
                canvas.drawText(badgeLabel, pillRect.left + pillPadH, textBaseY, badgePaint)
            }
        }

        val progressRowHeight = if (config.showProgressBar) 16f * density * scale else 0f
        val dateRowHeight = if (config.showDate) 18f * density * scale else 0f
        val bottomSpacing = (if (config.showProgressBar && config.showDate) 4f else 0f) * density * scale
        val bottomReserved = progressRowHeight + dateRowHeight + bottomSpacing

        if (config.showProgressBar) {
            val barBottom = contentBottom
            val barTop = barBottom - progressRowHeight
            val barCenterY = (barTop + barBottom) / 2f
            val totalSeconds = nowTime.hour * 3600 + nowTime.minute * 60 + nowTime.second
            val dayProgress = (totalSeconds / 86400f).coerceIn(0f, 1f)
            val pctText = "%${(dayProgress * 100f).toInt()}"

            val pctPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(varelaTypeface, Typeface.BOLD)
                textSize = 10f * density * scale
                color = withAlpha(fgInt, 0.78f)
            }
            val pctWidth = pctPaint.measureText("100%") + 6f * density
            val trackRight = contentRight - pctWidth
            val trackHeight = 5f * density * scale
            val trackRect = RectF(
                contentLeft,
                barCenterY - trackHeight / 2f,
                trackRight,
                barCenterY + trackHeight / 2f
            )
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = withAlpha(fgInt, 0.16f)
            }
            canvas.drawRoundRect(trackRect, trackHeight / 2f, trackHeight / 2f, trackPaint)

            val fillW = (trackRect.width() * dayProgress).coerceAtLeast(trackHeight)
            val fillRect = RectF(
                trackRect.left,
                trackRect.top,
                (trackRect.left + fillW).coerceAtMost(trackRect.right),
                trackRect.bottom
            )
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = accentInt
            }
            canvas.drawRoundRect(fillRect, trackHeight / 2f, trackHeight / 2f, fillPaint)

            val fm = pctPaint.fontMetrics
            val pctBaseY = barCenterY - (fm.ascent + fm.descent) / 2f
            pctPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(pctText, contentRight, pctBaseY, pctPaint)
        }

        if (config.showDate) {
            val dateFormatter = DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr"))
            val dateStr = today.format(dateFormatter)
            val datePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = Typeface.create(varelaTypeface, Typeface.NORMAL)
                textSize = 12.5f * density * scale
                color = withAlpha(fgInt, 0.86f)
                textAlign = Paint.Align.CENTER
            }
            val ellipsized = TextUtils.ellipsize(dateStr, datePaint, contentWidth, TextUtils.TruncateAt.END).toString()
            val dateBottom = contentBottom - progressRowHeight - bottomSpacing
            val dateCenterY = dateBottom - dateRowHeight / 2f
            val fm = datePaint.fontMetrics
            val baseY = dateCenterY - (fm.ascent + fm.descent) / 2f
            canvas.drawText(ellipsized, (contentLeft + contentRight) / 2f, baseY, datePaint)
        }

        val clockTop = (contentTop + topRowHeight + 4f * density).toInt()
        val clockBottom = (contentBottom - bottomReserved - 4f * density).toInt().coerceAtLeast(clockTop + (40f * density).toInt())
        val clockAreaHeight = (clockBottom - clockTop).coerceAtLeast((36f * density).toInt())
        val clockStyle = DeskClockStyle.fromId(config.clockStyleId)

        val timePattern = if (config.showSeconds) "HH:mm:ss" else "HH:mm"
        val formattedTime = nowTime.format(DateTimeFormatter.ofPattern(timePattern, Locale.US))

        if (clockStyle == DeskClockStyle.LED_7_SEGMENT) {
            drawSevenSegmentTimeOnCanvas(
                canvas = canvas,
                formattedTime = formattedTime,
                areaLeft = contentLeft,
                areaTop = clockTop.toFloat(),
                areaWidth = contentWidth,
                areaHeight = clockAreaHeight.toFloat(),
                activeColor = fgInt,
                inactiveColor = withAlpha(fgInt, 0.14f)
            )
        }

        val charCount = formattedTime.length.coerceAtLeast(5)
        val maxFontByHeight = (clockAreaHeight * 0.72f) / density
        val maxFontByWidth = (contentWidth / (charCount * 0.58f)) / density
        val clockTextSizeSp = minOf(maxFontByHeight, maxFontByWidth).coerceIn(22f, 68f)

        canvas.restore()

        BorderGlowRenderer.drawCanvasBorderWithGlow(
            canvas = canvas,
            rect = rect,
            cornerRadiusPx = cornerPx,
            borderWidthPx = config.borderWidthDp * density,
            borderColor = borderColorInt,
            style = glowStyle,
            themeColor = themeColorInt,
            density = density
        )

        return ClockWidgetRenderResult(
            bitmap = bitmap,
            clockTopPx = clockTop,
            clockHeightPx = clockAreaHeight,
            clockTextSizeSp = clockTextSizeSp,
            textColorInt = fgInt,
            clockStyle = clockStyle
        )
    }

    private fun drawSevenSegmentTimeOnCanvas(
        canvas: Canvas,
        formattedTime: String,
        areaLeft: Float,
        areaTop: Float,
        areaWidth: Float,
        areaHeight: Float,
        activeColor: Int,
        inactiveColor: Int
    ) {
        val digits = formattedTime.count { it != ':' }.coerceAtLeast(4)
        val colons = formattedTime.count { it == ':' }.coerceAtLeast(1)
        val gapCount = (digits + colons - 1).coerceAtLeast(4)

        val targetWidth = areaWidth * 0.92f
        val gap = (targetWidth * 0.018f).coerceAtLeast(3f)
        val colonW = (targetWidth * 0.042f).coerceAtLeast(6f)
        val rawDigitW = (targetWidth - colonW * colons - gap * gapCount) / digits.toFloat()
        val maxDigitH = areaHeight * 0.88f
        val digitH = minOf(rawDigitW * 1.72f, maxDigitH).coerceAtLeast(18f)
        val digitW = minOf(rawDigitW, digitH / 1.48f).coerceAtLeast(10f)
        val totalW = digitW * digits + colonW * colons + gap * gapCount

        var cursorX = areaLeft + (areaWidth - totalW) / 2f
        val topY = areaTop + (areaHeight - digitH) / 2f

        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = activeColor
        }
        val inactivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.FILL
            color = inactiveColor
        }

        formattedTime.forEach { ch ->
            if (ch == ':') {
                val dotSize = (colonW * 0.62f).coerceAtLeast(3f)
                val cx = cursorX + (colonW - dotSize) / 2f
                canvas.drawRect(
                    cx, topY + digitH * 0.30f - dotSize / 2f,
                    cx + dotSize, topY + digitH * 0.30f + dotSize / 2f,
                    activePaint
                )
                canvas.drawRect(
                    cx, topY + digitH * 0.70f - dotSize / 2f,
                    cx + dotSize, topY + digitH * 0.70f + dotSize / 2f,
                    activePaint
                )
                cursorX += colonW + gap
            } else {
                drawSevenSegmentDigitCanvas(
                    canvas = canvas,
                    digit = ch,
                    left = cursorX,
                    top = topY,
                    width = digitW,
                    height = digitH,
                    activePaint = activePaint,
                    inactivePaint = inactivePaint
                )
                cursorX += digitW + gap
            }
        }
    }

    private fun drawSevenSegmentDigitCanvas(
        canvas: Canvas,
        digit: Char,
        left: Float,
        top: Float,
        width: Float,
        height: Float,
        activePaint: Paint,
        inactivePaint: Paint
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
        val t = minOf(width * 0.21f, height * 0.115f)
        val halfT = t / 2f
        val segGap = t * 0.24f
        val midY = top + height / 2f
        val right = left + width
        val bottom = top + height

        fun horiz(x1: Float, x2: Float, yCenter: Float, paint: Paint) {
            val sx = x1 + segGap
            val ex = x2 - segGap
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
            canvas.drawPath(path, paint)
        }

        fun vert(xCenter: Float, y1: Float, y2: Float, paint: Paint) {
            val sy = y1 + segGap
            val ey = y2 - segGap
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
            canvas.drawPath(path, paint)
        }

        fun p(bit: Int): Paint = if ((mask and (1 shl bit)) != 0) activePaint else inactivePaint

        horiz(left + halfT, right - halfT, top + halfT, p(0))
        horiz(left + halfT, right - halfT, bottom - halfT, p(3))
        horiz(left + halfT, right - halfT, midY, p(6))

        vert(left + halfT, top + halfT, midY, p(5))
        vert(right - halfT, top + halfT, midY, p(1))
        vert(left + halfT, midY, bottom - halfT, p(4))
        vert(right - halfT, midY, bottom - halfT, p(2))
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (Color.alpha(color) * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
