package com.example.util

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.luminance

object BackgroundContrastAnalyzer {

    fun DrawScope.drawAdaptiveCardLightDepth(
        bgColor: Color,
        bgAlpha: Float,
        accentColor: Color = Color.White,
        enabled: Boolean = true
    ) {
        if (!enabled || bgAlpha < 0.04f) return
        val lum = bgColor.luminance()
        val isDark = lum < 0.45f
        val topHighlightAlpha = if (isDark) 0.14f else 0.35f
        val glowCenter = Offset(size.width * 0.22f, size.height * 0.12f)
        val radius = maxOf(size.width, size.height) * 0.85f
        val highlightColor = if (isDark) {
            blendColor(Color.White, accentColor, 0.20f)
        } else {
            Color.White
        }

        drawRect(
            brush = Brush.radialGradient(
                colors = listOf(
                    highlightColor.copy(alpha = topHighlightAlpha * bgAlpha.coerceIn(0.25f, 1f)),
                    Color.Transparent
                ),
                center = glowCenter,
                radius = radius
            )
        )

        if (isDark) {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.18f * bgAlpha.coerceIn(0.2f, 1f))
                    )
                )
            )
        }
    }

    fun drawAdaptiveWidgetLightDepthCanvas(
        canvas: Canvas,
        bounds: RectF,
        bgColorInt: Int,
        bgAlpha: Float,
        accentColorInt: Int,
        enabled: Boolean = true
    ) {
        if (!enabled || bgAlpha < 0.04f) return
        val r = android.graphics.Color.red(bgColorInt) / 255f
        val g = android.graphics.Color.green(bgColorInt) / 255f
        val b = android.graphics.Color.blue(bgColorInt) / 255f
        val lum = 0.2126f * r + 0.7152f * g + 0.0722f * b
        val isDark = lum < 0.45f
        val alphaFactor = bgAlpha.coerceIn(0.25f, 1f)
        val highlightAlpha = ((if (isDark) 36 else 85) * alphaFactor).toInt().coerceIn(0, 255)
        val cx = bounds.left + bounds.width() * 0.22f
        val cy = bounds.top + bounds.height() * 0.12f
        val radius = maxOf(bounds.width(), bounds.height()).coerceAtLeast(10f) * 0.85f

        val topColor = android.graphics.Color.argb(
            highlightAlpha,
            if (isDark) (204 + (android.graphics.Color.red(accentColorInt) * 0.2f).toInt()).coerceAtMost(255) else 255,
            if (isDark) (204 + (android.graphics.Color.green(accentColorInt) * 0.2f).toInt()).coerceAtMost(255) else 255,
            if (isDark) (204 + (android.graphics.Color.blue(accentColorInt) * 0.2f).toInt()).coerceAtMost(255) else 255
        )
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx,
                cy,
                radius,
                intArrayOf(topColor, android.graphics.Color.TRANSPARENT),
                null,
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(bounds, paint)
    }

    private fun blendColor(c1: Color, c2: Color, ratio: Float): Color {
        val inv = 1f - ratio
        return Color(
            red = c1.red * inv + c2.red * ratio,
            green = c1.green * inv + c2.green * ratio,
            blue = c1.blue * inv + c2.blue * ratio,
            alpha = 1f
        )
    }
}
