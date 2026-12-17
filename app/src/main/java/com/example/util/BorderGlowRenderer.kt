package com.example.util

import android.content.Context
import android.graphics.BlurMaskFilter
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.ColorInt
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import com.example.data.preferences.AppPrefStore
import com.example.data.preferences.AppPreferencesManager
import com.example.ui.theme.getAppThemeColor

enum class BorderGlowStyle(
    val id: String,
    val label: String
) {
    NONE("none", "Yok"),
    THEME_GLOW("theme", "Tema Parlaması"),
    GOLD_AURA("gold", "Altın Işıltı"),
    NEON_WHITE("white", "Kristal Beyaz"),
    SUNSET_GOLD("sunset", "Kehribar"),
    EMERALD_BEAM("emerald", "Zümrüt");

    companion object {
        fun fromId(id: String?): BorderGlowStyle =
            entries.firstOrNull { it.id == id } ?: NONE
    }
}

object BorderGlowRenderer {

    @ColorInt
    fun resolveAppThemeColorInt(context: Context): Int {
        val prefs = AppPreferencesManager.prefs(context, AppPrefStore.MAIN)
        val themeId = prefs.getString("selectedThemeColorId", "slate") ?: "slate"
        return getAppThemeColor(themeId).color.toArgb()
    }

    @ColorInt
    fun resolveGlowColors(
        style: BorderGlowStyle,
        @ColorInt themeColor: Int,
        @ColorInt borderColor: Int
    ): IntArray {
        return when (style) {
            BorderGlowStyle.NONE -> intArrayOf(borderColor, borderColor)
            BorderGlowStyle.THEME_GLOW -> {
                val brighter = blendColors(themeColor, Color.WHITE, 0.35f)
                intArrayOf(brighter, themeColor, blendColors(themeColor, Color.WHITE, 0.25f))
            }
            BorderGlowStyle.GOLD_AURA -> intArrayOf(
                Color.parseColor("#FEF08A"),
                Color.parseColor("#D4AF37"),
                Color.parseColor("#FDE047")
            )
            BorderGlowStyle.NEON_WHITE -> intArrayOf(
                Color.WHITE,
                Color.parseColor("#E0F2FE"),
                Color.WHITE
            )
            BorderGlowStyle.SUNSET_GOLD -> intArrayOf(
                Color.parseColor("#FDBA74"),
                Color.parseColor("#F97316"),
                Color.parseColor("#FDE047")
            )
            BorderGlowStyle.EMERALD_BEAM -> intArrayOf(
                Color.parseColor("#6EE7B7"),
                Color.parseColor("#10B981"),
                Color.parseColor("#34D399")
            )
        }
    }

    fun resolveComposeGlowBrushes(
        style: BorderGlowStyle,
        themeColor: androidx.compose.ui.graphics.Color,
        borderColor: androidx.compose.ui.graphics.Color
    ): List<androidx.compose.ui.graphics.Color> {
        val ints = resolveGlowColors(style, themeColor.toArgb(), borderColor.toArgb())
        return ints.map { androidx.compose.ui.graphics.Color(it) }
    }

    fun DrawScope.drawComposeBorderWithGlow(
        style: BorderGlowStyle,
        borderWidthPx: Float,
        cornerRadiusPx: Float,
        borderColor: androidx.compose.ui.graphics.Color,
        themeColor: androidx.compose.ui.graphics.Color
    ) {
        if (borderWidthPx <= 0.1f && style == BorderGlowStyle.NONE) return
        val effectiveStroke = if (style != BorderGlowStyle.NONE && borderWidthPx <= 0.1f) {
            2f * density
        } else {
            borderWidthPx
        }
        val half = effectiveStroke / 2f
        val topLeft = Offset(half, half)
        val rectSize = Size(
            width = (size.width - effectiveStroke).coerceAtLeast(1f),
            height = (size.height - effectiveStroke).coerceAtLeast(1f)
        )
        val cr = CornerRadius(
            (cornerRadiusPx - half).coerceAtLeast(0f),
            (cornerRadiusPx - half).coerceAtLeast(0f)
        )

        if (style == BorderGlowStyle.NONE) {
            drawRoundRect(
                color = borderColor,
                topLeft = topLeft,
                size = rectSize,
                cornerRadius = cr,
                style = Stroke(width = effectiveStroke)
            )
            return
        }

        val glowColors = resolveComposeGlowBrushes(style, themeColor, borderColor)
        val gradientBrush = Brush.linearGradient(
            colors = glowColors,
            start = Offset.Zero,
            end = Offset(size.width, size.height)
        )

        drawRoundRect(
            color = glowColors[1 % glowColors.size].copy(alpha = 0.24f),
            topLeft = Offset(half, half),
            size = rectSize,
            cornerRadius = cr,
            style = Stroke(width = effectiveStroke + 8f * density)
        )
        drawRoundRect(
            color = glowColors.first().copy(alpha = 0.45f),
            topLeft = Offset(half, half),
            size = rectSize,
            cornerRadius = cr,
            style = Stroke(width = effectiveStroke + 3.5f * density)
        )
        drawRoundRect(
            brush = gradientBrush,
            topLeft = topLeft,
            size = rectSize,
            cornerRadius = cr,
            style = Stroke(width = effectiveStroke)
        )
    }

    fun drawCanvasBorderWithGlow(
        canvas: Canvas,
        rect: RectF,
        cornerRadiusPx: Float,
        borderWidthPx: Float,
        @ColorInt borderColor: Int,
        style: BorderGlowStyle,
        @ColorInt themeColor: Int,
        density: Float
    ) {
        if (borderWidthPx <= 0.1f && style == BorderGlowStyle.NONE) return
        val effectiveStroke = if (style != BorderGlowStyle.NONE && borderWidthPx <= 0.1f) {
            2f * density
        } else {
            borderWidthPx
        }
        val half = effectiveStroke / 2f
        val strokeRect = RectF(
            rect.left + half,
            rect.top + half,
            rect.right - half,
            rect.bottom - half
        )
        val cr = (cornerRadiusPx - half).coerceAtLeast(0f)

        if (style == BorderGlowStyle.NONE) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.style = Paint.Style.STROKE
                strokeWidth = effectiveStroke
                color = borderColor
            }
            canvas.drawRoundRect(strokeRect, cr, cr, paint)
            return
        }

        val colors = resolveGlowColors(style, themeColor, borderColor)
        val primaryGlow = colors[1 % colors.size]
        val outerGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = effectiveStroke + 4f * density
            color = Color.argb(
                115,
                Color.red(primaryGlow),
                Color.green(primaryGlow),
                Color.blue(primaryGlow)
            )
            maskFilter = BlurMaskFilter(8f * density, BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawRoundRect(strokeRect, cr, cr, outerGlowPaint)

        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = effectiveStroke
            shader = LinearGradient(
                strokeRect.left, strokeRect.top,
                strokeRect.right, strokeRect.bottom,
                colors,
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(strokeRect, cr, cr, corePaint)
    }

    @ColorInt
    private fun blendColors(@ColorInt c1: Int, @ColorInt c2: Int, ratio: Float): Int {
        val inv = 1f - ratio
        val r = (Color.red(c1) * inv + Color.red(c2) * ratio).toInt().coerceIn(0, 255)
        val g = (Color.green(c1) * inv + Color.green(c2) * ratio).toInt().coerceIn(0, 255)
        val b = (Color.blue(c1) * inv + Color.blue(c2) * ratio).toInt().coerceIn(0, 255)
        return Color.argb(Color.alpha(c1), r, g, b)
    }
}
