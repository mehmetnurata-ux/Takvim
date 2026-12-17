package com.example.ui.components

import android.content.Context
import android.widget.TextView
import android.util.TypedValue
import android.view.Gravity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.text.HtmlCompat
import androidx.compose.ui.text.font.FontFamily

@Composable
fun HtmlText(
    html: String,
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified,
    fontSize: TextUnit = TextUnit.Unspecified,
    fontFamily: FontFamily? = null,
    textAlign: TextAlign? = null,
    lineHeight: TextUnit = TextUnit.Unspecified
) {
    if (html.isEmpty()) return

    val sanitizedHtml = remember(html, ArabicSeparatorManager.separatorStyle, ArabicSeparatorManager.separatorSize, ArabicSeparatorManager.separatorColorId) {
        val processed = AutoBoldEngine.process(html)
        val withSeparators = ArabicSeparatorManager.formatSeparators(processed)
        normalizeArabicTypography(withSeparators)
    }

    val spannedText = remember(sanitizedHtml) {
        HtmlCompat.fromHtml(sanitizedHtml, HtmlCompat.FROM_HTML_MODE_COMPACT)
    }

    AndroidView(
        modifier = modifier,
        factory = { context ->
            TextView(context).apply {
                layoutParams = android.view.ViewGroup.LayoutParams(
                    android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                    android.view.ViewGroup.LayoutParams.WRAP_CONTENT
                )
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
            }
        },
        update = { textView ->
            textView.text = spannedText

            if (color != Color.Unspecified) {
                textView.setTextColor(color.toArgb())
            }

            if (fontSize != TextUnit.Unspecified) {
                textView.setTextSize(TypedValue.COMPLEX_UNIT_SP, fontSize.value)
            }

            val targetGravity = when (textAlign) {
                TextAlign.Center -> Gravity.CENTER
                TextAlign.End, TextAlign.Right -> Gravity.END
                else -> Gravity.START
            }
            textView.gravity = targetGravity

            if (lineHeight != TextUnit.Unspecified && fontSize != TextUnit.Unspecified) {
                val extraSpacingSp = lineHeight.value - fontSize.value
                val extraSpacingPx = TypedValue.applyDimension(
                    TypedValue.COMPLEX_UNIT_SP,
                    extraSpacingSp,
                    textView.resources.displayMetrics
                )
                textView.setLineSpacing(extraSpacingPx, 1f)
            }
        }
    )
}

