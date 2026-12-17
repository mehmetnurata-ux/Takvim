package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.dream.DreamCalendarManager
import com.example.ui.screens.ZikirDataStore
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowRenderer
import com.example.util.BorderGlowStyle
import com.example.util.LunarPhaseCalculator
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlin.math.abs

object GregorianWidgetRenderer {

    private val shortWeekdays = listOf("Pzt", "Sal", "Çar", "Per", "Cum", "Cmt", "Paz")

    fun render(
        context: Context,
        widthPx: Int,
        heightPx: Int,
        config: GregorianWidgetConfig
    ): Bitmap {
        val w = widthPx.coerceAtLeast(360)
        val h = heightPx.coerceAtLeast(180)
        val density = context.resources.displayMetrics.density
        val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)

        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val baseBgInt = GregorianWidgetPreferencesManager.parseAndroidColorSafe(
            config.bgColorHex,
            Color.parseColor("#0A192F")
        )
        val bgAlphaInt = (config.bgAlpha.coerceIn(0f, 1f) * 255f).toInt()
        val bgColorWithAlpha = Color.argb(
            bgAlphaInt,
            Color.red(baseBgInt),
            Color.green(baseBgInt),
            Color.blue(baseBgInt)
        )
        val fgInt = GregorianWidgetPreferencesManager.parseAndroidColorSafe(config.textColorHex, Color.WHITE)
        val accentInt = GregorianWidgetPreferencesManager.parseAndroidColorSafe(
            config.accentColorHex,
            Color.parseColor("#FF6B35")
        )
        val borderColorInt = GregorianWidgetPreferencesManager.parseAndroidColorSafe(
            config.borderColorHex,
            Color.parseColor("#1E3A5F")
        )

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

        val varelaTypeface = try {
            ResourcesCompat.getFont(context, R.font.varela) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }

        val today = LocalDate.now()
        val monthName = DreamCalendarManager.turkishMonths[(today.monthValue - 1).coerceIn(0, 11)]
        val yearDays = DreamCalendarManager.daysInYear(today.year)
        val dayOfYear = today.dayOfYear
        val meta = DreamCalendarManager.getCardMeta(dayOfYear, today.year, today)
        val weekdayName = meta?.weekdayName ?: ""
        val lunar = LunarPhaseCalculator.forDate(today)
        val hasTodayDream = if (ZikirDataStore.zikirDataMap.containsKey(dayOfYear)) {
            DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(dayOfYear))
        } else {
            false
        }

        val padH = (16f * density * scale).coerceAtLeast(10f * density)
        val padV = (12f * density * scale).coerceAtLeast(8f * density)
        val contentLeft = rect.left + padH
        val contentRight = rect.right - padH
        val contentTop = rect.top + padV
        val contentBottom = rect.bottom - padV

        val stripHeight = if (config.showWeekStrip) (38f * density * scale) else 0f
        val topAreaBottom = contentBottom - stripHeight - (if (config.showWeekStrip) 6f * density else 0f)
        val topAreaHeight = (topAreaBottom - contentTop).coerceAtLeast(48f * density)

        val style = GregorianWidgetStyle.fromId(config.styleId)

        when (style) {
            GregorianWidgetStyle.KLASIK -> {
                drawKlasikHeader(
                    canvas = canvas,
                    left = contentLeft,
                    top = contentTop,
                    right = contentRight,
                    bottom = topAreaBottom,
                    dayOfMonth = today.dayOfMonth,
                    monthName = monthName,
                    year = today.year,
                    weekdayName = weekdayName,
                    dayOfYear = dayOfYear,
                    yearDays = yearDays,
                    hasTodayDream = hasTodayDream,
                    lunarIllumination = lunar.illuminationPercent,
                    lunarWaxing = lunar.isWaxing,
                    lunarPhaseName = lunar.phaseName,
                    config = config,
                    fgInt = fgInt,
                    accentInt = accentInt,
                    density = density,
                    scale = scale,
                    typeface = varelaTypeface
                )
            }

            GregorianWidgetStyle.AY_ISIGI -> {
                drawAyIsigiHeader(
                    canvas = canvas,
                    left = contentLeft,
                    top = contentTop,
                    right = contentRight,
                    bottom = topAreaBottom,
                    dayOfMonth = today.dayOfMonth,
                    monthName = monthName,
                    year = today.year,
                    weekdayName = weekdayName,
                    dayOfYear = dayOfYear,
                    yearDays = yearDays,
                    hasTodayDream = hasTodayDream,
                    lunarIllumination = lunar.illuminationPercent,
                    lunarWaxing = lunar.isWaxing,
                    lunarPhaseName = lunar.phaseName,
                    config = config,
                    fgInt = fgInt,
                    accentInt = accentInt,
                    density = density,
                    scale = scale,
                    typeface = varelaTypeface
                )
            }

            GregorianWidgetStyle.MINIMAL -> {
                drawMinimalHeader(
                    canvas = canvas,
                    left = contentLeft,
                    top = contentTop,
                    right = contentRight,
                    bottom = topAreaBottom,
                    dayOfMonth = today.dayOfMonth,
                    monthName = monthName,
                    year = today.year,
                    weekdayName = weekdayName,
                    dayOfYear = dayOfYear,
                    yearDays = yearDays,
                    hasTodayDream = hasTodayDream,
                    lunarIllumination = lunar.illuminationPercent,
                    lunarWaxing = lunar.isWaxing,
                    config = config,
                    fgInt = fgInt,
                    accentInt = accentInt,
                    density = density,
                    scale = scale,
                    typeface = varelaTypeface
                )
            }
        }

        if (config.showWeekStrip && topAreaHeight >= 40f * density) {
            drawWeekStrip(
                canvas = canvas,
                left = contentLeft,
                top = topAreaBottom + 6f * density,
                right = contentRight,
                bottom = contentBottom,
                today = today,
                fgInt = fgInt,
                accentInt = accentInt,
                density = density,
                scale = scale,
                typeface = varelaTypeface
            )
        }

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

        return bitmap
    }

    private fun drawKlasikHeader(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        dayOfMonth: Int,
        monthName: String,
        year: Int,
        weekdayName: String,
        dayOfYear: Int,
        yearDays: Int,
        hasTodayDream: Boolean,
        lunarIllumination: Int,
        lunarWaxing: Boolean,
        lunarPhaseName: String,
        config: GregorianWidgetConfig,
        fgInt: Int,
        accentInt: Int,
        density: Float,
        scale: Float,
        typeface: Typeface
    ) {
        val centerY = (top + bottom) / 2f
        val dayStr = String.format("%02d", dayOfMonth)
        val dayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 42f * density * scale
            color = fgInt
        }
        val dayW = dayPaint.measureText(dayStr)
        val dayFm = dayPaint.fontMetrics
        canvas.drawText(dayStr, left, centerY - (dayFm.ascent + dayFm.descent) / 2f, dayPaint)

        val divX = left + dayW + 12f * density * scale
        val divHalfH = 22f * density * scale
        val divPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            strokeWidth = 1.6f * density
            shader = LinearGradient(
                divX, centerY - divHalfH,
                divX, centerY + divHalfH,
                intArrayOf(Color.TRANSPARENT, withAlpha(fgInt, 0.45f), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawLine(divX, centerY - divHalfH, divX, centerY + divHalfH, divPaint)

        val textStartX = divX + 12f * density * scale
        val monthPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 11f * density * scale
            letterSpacing = 0.08f
            color = accentInt
        }
        val weekdayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 17.5f * density * scale
            color = fgInt
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.NORMAL)
            textSize = 10.5f * density * scale
            color = withAlpha(fgInt, 0.72f)
        }

        val monthText = "${monthName.uppercase()} $year"
        val line2 = if (config.showWeekday) weekdayName else monthName
        val line3Parts = buildList {
            if (config.showYearDay) add("$dayOfYear / $yearDays")
            if (config.showDreamStatus) add(if (hasTodayDream) "Not Kaydı Var" else "Bugün")
        }
        val line3 = line3Parts.joinToString(" • ")

        if (line3.isNotEmpty()) {
            canvas.drawText(monthText, textStartX, centerY - 12f * density * scale, monthPaint)
            canvas.drawText(line2, textStartX, centerY + 6f * density * scale, weekdayPaint)
            canvas.drawText(line3, textStartX, centerY + 21f * density * scale, subPaint)
        } else {
            canvas.drawText(monthText, textStartX, centerY - 4f * density * scale, monthPaint)
            canvas.drawText(line2, textStartX, centerY + 15f * density * scale, weekdayPaint)
        }

        if (config.showMoon) {
            val moonRadius = 17f * density * scale
            val moonCx = right - moonRadius - 4f * density
            val moonCy = if (config.showMoonPhaseName) centerY - 6f * density * scale else centerY
            drawMoonSphereOnCanvas(
                canvas = canvas,
                cx = moonCx,
                cy = moonCy,
                radius = moonRadius,
                illuminationPercent = lunarIllumination,
                isWaxing = lunarWaxing,
                density = density
            )
            if (config.showMoonPhaseName) {
                val moonTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 9.5f * density * scale
                    color = withAlpha(fgInt, 0.78f)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    lunarPhaseName,
                    moonCx,
                    moonCy + moonRadius + 12f * density * scale,
                    moonTextPaint
                )
            }
        }
    }

    private fun drawAyIsigiHeader(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        dayOfMonth: Int,
        monthName: String,
        year: Int,
        weekdayName: String,
        dayOfYear: Int,
        yearDays: Int,
        hasTodayDream: Boolean,
        lunarIllumination: Int,
        lunarWaxing: Boolean,
        lunarPhaseName: String,
        config: GregorianWidgetConfig,
        fgInt: Int,
        accentInt: Int,
        density: Float,
        scale: Float,
        typeface: Typeface
    ) {
        val centerY = (top + bottom) / 2f
        val dayStr = dayOfMonth.toString()
        val dayPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            textSize = 42f * density * scale
            color = accentInt
        }
        val dayW = dayPaint.measureText(dayStr)
        val dayFm = dayPaint.fontMetrics
        canvas.drawText(dayStr, left, centerY - (dayFm.ascent + dayFm.descent) / 2f, dayPaint)

        val textStartX = left + dayW + 12f * density * scale
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 17f * density * scale
            color = fgInt
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.NORMAL)
            textSize = 11.5f * density * scale
            color = withAlpha(fgInt, 0.80f)
        }

        val line1 = "$monthName $year"
        val line2Parts = buildList {
            if (config.showWeekday) add(weekdayName)
            if (config.showYearDay) add("$dayOfYear/$yearDays")
        }
        val line2 = line2Parts.joinToString(" • ")

        canvas.drawText(line1, textStartX, centerY - 6f * density * scale, titlePaint)
        if (line2.isNotEmpty()) {
            canvas.drawText(line2, textStartX, centerY + 10f * density * scale, subPaint)
        }
        if (config.showDreamStatus) {
            val badgeLabel = if (hasTodayDream) "Not Kaydı Var" else "Bugün"
            val badgePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.typeface = Typeface.create(typeface, Typeface.BOLD)
                textSize = 9.5f * density * scale
                color = if (hasTodayDream) accentInt else withAlpha(fgInt, 0.78f)
            }
            val bw = badgePaint.measureText(badgeLabel) + 14f * density * scale
            val bh = 16f * density * scale
            val bTop = centerY + 15f * density * scale
            val bRect = RectF(textStartX, bTop, textStartX + bw, bTop + bh)
            val pillBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = if (hasTodayDream) withAlpha(accentInt, 0.16f) else withAlpha(fgInt, 0.10f)
            }
            canvas.drawRoundRect(bRect, bh / 2f, bh / 2f, pillBg)
            val bFm = badgePaint.fontMetrics
            canvas.drawText(
                badgeLabel,
                textStartX + 7f * density * scale,
                bRect.centerY() - (bFm.ascent + bFm.descent) / 2f,
                badgePaint
            )
        }

        if (config.showMoon) {
            val moonRadius = 19f * density * scale
            val moonCx = right - moonRadius - 6f * density
            val moonCy = if (config.showMoonPhaseName) centerY - 7f * density * scale else centerY
            drawMoonSphereOnCanvas(
                canvas = canvas,
                cx = moonCx,
                cy = moonCy,
                radius = moonRadius,
                illuminationPercent = lunarIllumination,
                isWaxing = lunarWaxing,
                density = density
            )
            if (config.showMoonPhaseName) {
                val moonPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    this.typeface = Typeface.create(typeface, Typeface.BOLD)
                    textSize = 9.5f * density * scale
                    color = withAlpha(fgInt, 0.82f)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    "$lunarPhaseName • %$lunarIllumination",
                    moonCx,
                    moonCy + moonRadius + 12f * density * scale,
                    moonPaint
                )
            }
        }
    }

    private fun drawMinimalHeader(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        dayOfMonth: Int,
        monthName: String,
        year: Int,
        weekdayName: String,
        dayOfYear: Int,
        yearDays: Int,
        hasTodayDream: Boolean,
        lunarIllumination: Int,
        lunarWaxing: Boolean,
        config: GregorianWidgetConfig,
        fgInt: Int,
        accentInt: Int,
        density: Float,
        scale: Float,
        typeface: Typeface
    ) {
        val centerX = (left + right) / 2f
        val centerY = (top + bottom) / 2f

        val mainPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 20f * density * scale
            color = fgInt
            textAlign = Paint.Align.CENTER
        }
        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 11.5f * density * scale
            color = accentInt
            textAlign = Paint.Align.CENTER
        }

        val dateTitle = "$dayOfMonth $monthName $year"
        val subParts = buildList {
            if (config.showWeekday) add(weekdayName)
            if (config.showYearDay) add("$dayOfYear / $yearDays")
            if (config.showDreamStatus) add(if (hasTodayDream) "Not Kaydı Var" else "Bugün")
        }
        val subText = subParts.joinToString(" • ")

        canvas.drawText(dateTitle, centerX, centerY - 2f * density * scale, mainPaint)
        if (subText.isNotEmpty()) {
            canvas.drawText(subText, centerX, centerY + 15f * density * scale, subPaint)
        }

        if (config.showMoon) {
            val moonRadius = 11f * density * scale
            drawMoonSphereOnCanvas(
                canvas = canvas,
                cx = right - moonRadius - 2f * density,
                cy = top + moonRadius + 2f * density,
                radius = moonRadius,
                illuminationPercent = lunarIllumination,
                isWaxing = lunarWaxing,
                density = density
            )
        }
    }

    private fun drawWeekStrip(
        canvas: Canvas,
        left: Float,
        top: Float,
        right: Float,
        bottom: Float,
        today: LocalDate,
        fgInt: Int,
        accentInt: Int,
        density: Float,
        scale: Float,
        typeface: Typeface
    ) {
        val stripWidth = (right - left).coerceAtLeast(70f)
        val colWidth = stripWidth / 7f
        val monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

        val dayNamePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 8.5f * density * scale
            textAlign = Paint.Align.CENTER
        }
        val dayNumPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            this.typeface = Typeface.create(typeface, Typeface.BOLD)
            textSize = 11f * density * scale
            textAlign = Paint.Align.CENTER
        }
        val circleRadius = 11f * density * scale
        val labelY = top + 9f * density * scale
        val circleCy = bottom - circleRadius - 1f * density

        for (i in 0 until 7) {
            val d = monday.plusDays(i.toLong())
            val isToday = d == today
            val hasDream = d.year == today.year &&
                ZikirDataStore.zikirDataMap.containsKey(d.dayOfYear) &&
                DreamCalendarManager.hasRecordedDream(ZikirDataStore.getData(d.dayOfYear))
            val cx = left + colWidth * (i + 0.5f)

            dayNamePaint.color = if (isToday) accentInt else withAlpha(fgInt, 0.62f)
            canvas.drawText(shortWeekdays[i], cx, labelY, dayNamePaint)

            if (isToday) {
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accentInt }
                canvas.drawCircle(cx, circleCy, circleRadius, bgPaint)
                dayNumPaint.color = Color.WHITE
            } else {
                if (hasDream) {
                    val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = withAlpha(accentInt, 0.22f)
                    }
                    canvas.drawCircle(cx, circleCy, circleRadius, ringPaint)
                    val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.STROKE
                        strokeWidth = 1f * density
                        color = withAlpha(accentInt, 0.65f)
                    }
                    canvas.drawCircle(cx, circleCy, circleRadius, strokePaint)
                } else {
                    val mutedCircle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        style = Paint.Style.FILL
                        color = withAlpha(fgInt, 0.08f)
                    }
                    canvas.drawCircle(cx, circleCy, circleRadius, mutedCircle)
                }
                dayNumPaint.color = fgInt
            }

            val fm = dayNumPaint.fontMetrics
            canvas.drawText(
                d.dayOfMonth.toString(),
                cx,
                circleCy - (fm.ascent + fm.descent) / 2f,
                dayNumPaint
            )
        }
    }

    private fun drawMoonSphereOnCanvas(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        illuminationPercent: Int,
        isWaxing: Boolean,
        density: Float
    ) {
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius * 1.32f,
                intArrayOf(Color.argb(80, 254, 243, 199), Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius * 1.32f, haloPaint)

        val darkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(220, 15, 23, 42)
        }
        canvas.drawCircle(cx, cy, radius, darkPaint)

        val fraction = (illuminationPercent / 100f).coerceIn(0f, 1f)
        val litPath = Path().apply {
            val outerRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
            if (fraction >= 0.985f) {
                addOval(outerRect, Path.Direction.CW)
            } else if (fraction > 0.015f) {
                val f = fraction.coerceIn(0.02f, 0.98f)
                val a = radius * abs(2f * f - 1f)
                val innerRect = RectF(cx - a, cy - radius, cx + a, cy + radius)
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

        canvas.save()
        canvas.clipPath(litPath)
        val litPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx - radius * 0.25f,
                cy - radius * 0.25f,
                radius * 1.45f,
                intArrayOf(
                    Color.parseColor("#FFFBEB"),
                    Color.parseColor("#FDE68A"),
                    Color.parseColor("#E2E8F0")
                ),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(cx, cy, radius, litPaint)
        canvas.restore()

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1f * density
            color = Color.argb(72, 255, 255, 255)
        }
        canvas.drawCircle(cx, cy, radius, rimPaint)
    }

    private fun withAlpha(color: Int, alpha: Float): Int {
        val a = (Color.alpha(color) * alpha.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(color), Color.green(color), Color.blue(color))
    }
}
