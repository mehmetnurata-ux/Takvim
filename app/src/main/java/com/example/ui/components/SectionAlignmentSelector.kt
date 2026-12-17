package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import com.example.util.AppHaptics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.ui.screens.filterBackground

@Composable
fun SectionAlignmentSelector(
    selectedAlign: String,
    onAlignSelected: (String) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    Row(
        modifier = modifier
            .height(28.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        // Sola Hizala
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selectedAlign == "LEFT") themeColor.copy(alpha = 0.18f) else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        onAlignSelected("LEFT")
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.FormatAlignLeft,
                contentDescription = "Sola Hizala",
                tint = if (selectedAlign == "LEFT") themeColor else Color(0xFF64748B),
                modifier = Modifier.size(14.dp)
            )
        }

        // Ortala
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selectedAlign == "CENTER") themeColor.copy(alpha = 0.18f) else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        onAlignSelected("CENTER")
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.FormatAlignCenter,
                contentDescription = "Ortala",
                tint = if (selectedAlign == "CENTER") themeColor else Color(0xFF64748B),
                modifier = Modifier.size(14.dp)
            )
        }

        // Sağa Hizala
        Box(
            modifier = Modifier
                .size(22.dp)
                .clip(CircleShape)
                .background(if (selectedAlign == "RIGHT") themeColor.copy(alpha = 0.18f) else Color.Transparent)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(bounded = true),
                    onClick = {
                        AppHaptics.performClick(view, haptic)
                        onAlignSelected("RIGHT")
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.FormatAlignRight,
                contentDescription = "Sağa Hizala",
                tint = if (selectedAlign == "RIGHT") themeColor else Color(0xFF64748B),
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

fun getTurkishTextAlign(align: String): TextAlign = when (align) {
    "LEFT" -> TextAlign.Left
    "RIGHT" -> TextAlign.Right
    else -> TextAlign.Center
}

fun getArabicTextAlign(align: String): TextAlign = when (align) {
    "LEFT" -> TextAlign.Left
    "RIGHT" -> TextAlign.Right
    "JUSTIFY" -> TextAlign.Justify
    else -> TextAlign.Center
}
