package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.Spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.screens.ReadingFilterManager
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.AppHaptics
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReadingFilterDialog(
    themeColor: Color,
    isActive: Boolean,
    onActiveChange: (Boolean) -> Unit,
    intensity: Float,
    onIntensityChange: (Float) -> Unit,
    colorIndex: Int,
    onColorIndexChange: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
    val haptic = LocalHapticFeedback.current
    val view = LocalView.current

    Surface(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .wrapContentHeight()
            .padding(bottom = if (isLandscape) 8.dp else 0.dp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = BorderStroke(1.dp, themeColor.copy(alpha = 0.25f)),
        tonalElevation = 0.dp,
        shadowElevation = 10.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    vertical = if (isLandscape) 14.dp else 24.dp,
                    horizontal = 20.dp
                )
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = themeColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Göz Koruma & Okuma Filtresi",
                    style = TextStyle(
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = themeColor
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(Color(0xFFDC2626))
                        .clickable {
                            AppHaptics.performClick(view, haptic)
                            onDismiss()
                        }
                        .testTag("reading_filter_close_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Kapat",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(if (isLandscape) 10.dp else 16.dp))

            HorizontalDivider(color = themeColor.copy(alpha = 0.15f), thickness = 1.dp)

            Spacer(modifier = Modifier.height(if (isLandscape) 10.dp else 16.dp))

            // Toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isActive) "Filtre Açık" else "Filtre Kapalı",
                        style = TextStyle(
                            fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Color(0xFF1E293B)
                        )
                    )
                }
                AppSwitch(
                    checked = isActive,
                    onCheckedChange = onActiveChange,
                    activeColor = themeColor
                )
            }

            AnimatedVisibility(
                visible = isActive,
                enter = fadeIn(animationSpec = tween(220, easing = FastOutSlowInEasing)) + 
                        expandVertically(
                            animationSpec = tween(250, easing = FastOutSlowInEasing),
                            expandFrom = Alignment.Top
                        ),
                exit = fadeOut(animationSpec = tween(180, easing = FastOutSlowInEasing)) + 
                       shrinkVertically(
                           animationSpec = tween(250, easing = FastOutSlowInEasing),
                           shrinkTowards = Alignment.Top
                       )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                        .padding(top = if (isLandscape) 12.dp else 20.dp),
                    verticalArrangement = Arrangement.spacedBy(if (isLandscape) 12.dp else 20.dp)
                ) {
                    // Intensity Slider
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Filtre Yoğunluğu",
                                style = TextStyle(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 15.sp,
                                    color = Color(0xFF1E293B)
                                )
                            )
                            Text(
                                text = "%${(intensity * 100).roundToInt()}",
                                style = TextStyle(
                                    fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = themeColor
                                )
                            )
                        }
                        Slider(
                            value = intensity,
                            onValueChange = onIntensityChange,
                            valueRange = 0f..0.75f,
                            colors = SliderDefaults.colors(
                                thumbColor = themeColor,
                                activeTrackColor = themeColor,
                                inactiveTrackColor = themeColor.copy(alpha = 0.15f)
                            ),
                            modifier = Modifier
                                .padding(top = if (isLandscape) 0.dp else 4.dp)
                                .then(if (isLandscape) Modifier.height(34.dp) else Modifier)
                        )
                    }

                    // Color Options
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Renk Tonu",
                            style = TextStyle(
                                fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                                fontWeight = FontWeight.Medium,
                                fontSize = 15.sp,
                                color = Color(0xFF1E293B)
                            ),
                            modifier = Modifier.padding(bottom = if (isLandscape) 8.dp else 12.dp)
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val colorNames = listOf("Kehribar", "Sepya", "Mint", "Gri", "Sarı")
                            ReadingFilterManager.filterColors.forEachIndexed { index, color ->
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier.clickable { onColorIndexChange(index) }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .requiredSize(42.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                            .border(
                                                width = if (colorIndex == index) 2.5.dp else 1.dp,
                                                color = if (colorIndex == index) themeColor else Color.Black.copy(alpha = 0.1f),
                                                shape = CircleShape
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (colorIndex == index) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(if (isLandscape) 4.dp else 6.dp))
                                    Text(
                                        text = colorNames[index],
                                        style = TextStyle(
                                            fontFamily = androidx.compose.ui.text.font.FontFamily.Default,
                                            fontSize = 12.sp,
                                            color = if (colorIndex == index) themeColor else Color(0xFF64748B),
                                            fontWeight = if (colorIndex == index) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
