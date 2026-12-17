package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.util.BorderGlowStyle

@Composable
fun BorderGlowSelectorRow(
    selectedStyle: BorderGlowStyle,
    themeColor: Color,
    onSelect: (BorderGlowStyle) -> Unit,
    modifier: Modifier = Modifier,
    testTagPrefix: String = "glow",
    compact: Boolean = false
) {
    val styles = BorderGlowStyle.entries
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        styles.forEach { style ->
            val isSelected = style == selectedStyle
            val shape = RoundedCornerShape(6.dp)
            val previewColors = when (style) {
                BorderGlowStyle.NONE -> listOf(Color(0xFF94A3B8), Color(0xFFCBD5E1))
                BorderGlowStyle.THEME_GLOW -> listOf(themeColor, themeColor.copy(alpha = 0.65f))
                BorderGlowStyle.GOLD_AURA -> listOf(Color(0xFFFEF08A), Color(0xFFD4AF37))
                BorderGlowStyle.NEON_WHITE -> listOf(Color.White, Color(0xFFE0F2FE))
                BorderGlowStyle.SUNSET_GOLD -> listOf(Color(0xFFFDBA74), Color(0xFFF97316))
                BorderGlowStyle.EMERALD_BEAM -> listOf(Color(0xFF6EE7B7), Color(0xFF10B981))
            }

            Row(
                modifier = Modifier
                    .clip(shape)
                    .background(if (isSelected) themeColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) themeColor else Color(0xFFE2E8F0)),
                        shape = shape
                    )
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = ripple(color = if (isSelected) Color.White else themeColor),
                        onClick = { onSelect(style) }
                    )
                    .padding(
                        horizontal = if (compact) 10.dp else 12.dp,
                        vertical = if (compact) 8.dp else 10.dp
                    )
                    .testTag("${testTagPrefix}_glow_${style.id}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(if (compact) 11.dp else 13.dp)
                        .clip(CircleShape)
                        .background(Brush.linearGradient(previewColors))
                        .border(
                            width = 1.dp,
                            color = if (isSelected) Color.White.copy(alpha = 0.8f) else Color(0xFFCBD5E1),
                            shape = CircleShape
                        )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = style.label,
                    maxLines = 1,
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = if (compact) 12.sp else 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) PureWhite else OnSurfaceLight
                    )
                )
            }
        }
    }
}
