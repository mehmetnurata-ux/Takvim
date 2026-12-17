package com.example.ui.screens

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.WindowManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.ui.components.DeskClockDisplay
import com.example.ui.components.DeskClockStyle
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.ClockColorPalettes

/**
 * Yatay (Landscape) modda Ana Sayfa'da otomatik açılan
 * Saf AMOLED Siyah / Beyaz zeminli Her Zaman Açık (Always-On) Masaüstü Saati arayüzü.
 * - Dikey kaydırma: Saat stilini (Standart / Kalın Dijital / 7-Segment) değiştirir.
 * - Yatay kaydırma: Saat yazı rengini (Asil Koyu + Neon paletleri) değiştirir.
 */
@Composable
fun LandscapeDeskClockScreen(
    appTitle: String,
    formattedCurrentTime: String,
    formattedGregorianDate: String,
    weekdayAndYearDay: String,
    lunarPhaseLabel: String,
    hasTodayDream: Boolean,
    dayProgress: Float,
    activeClockStyle: DeskClockStyle,
    showSeconds: Boolean,
    clockSwipeDirection: Int,
    showClockModeBadge: Boolean,
    showClockColorBadge: Boolean = false,
    clockSwipeModifier: Modifier,
    isImmersiveActive: Boolean,
    onToggleSeconds: () -> Unit,
    onToggleBackgroundTheme: () -> Unit,
    onOpenTodayCard: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val isWhiteTheme = ElementVisibilityManager.deskClockBackgroundTheme == "beyaz"

    DisposableEffect(isImmersiveActive, isWhiteTheme, view) {
        val window = (context as? Activity)?.window
        val insetsController = window?.let { WindowCompat.getInsetsController(it, view) }
        val previousDecorBg = window?.decorView?.background

        if (isImmersiveActive && window != null && insetsController != null) {
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            window.setBackgroundDrawable(
                ColorDrawable(if (isWhiteTheme) android.graphics.Color.WHITE else android.graphics.Color.BLACK)
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                window.isNavigationBarContrastEnforced = false
                window.isStatusBarContrastEnforced = false
            }
            val lp = window.attributes
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
            } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                lp.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
            window.attributes = lp

            insetsController.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController.isAppearanceLightStatusBars = isWhiteTheme
            insetsController.isAppearanceLightNavigationBars = isWhiteTheme
            insetsController.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            if (window != null) {
                window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                if (previousDecorBg != null) {
                    window.setBackgroundDrawable(previousDecorBg)
                }
            }
            insetsController?.show(WindowInsetsCompat.Type.systemBars())
        }
    }

    val deskBgColor = if (isWhiteTheme) Color.White else Color.Black
    val selectedColorId = ElementVisibilityManager.deskClockTextColorId
    val customClockColor = ClockColorPalettes.resolveColorOrNull(selectedColorId)
    val baseClockColor = remember(selectedColorId, customClockColor, isWhiteTheme) {
        if (isWhiteTheme) {
            if (customClockColor != null && selectedColorId != "pt_dark_1" && customClockColor != Color.White) {
                customClockColor
            } else {
                Color(0xFF111111)
            }
        } else {
            if (customClockColor != null && selectedColorId != "pt_dark_2" && customClockColor != Color.Black) {
                customClockColor
            } else {
                Color.White
            }
        }
    }
    val clockPrimaryColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.94f else 0.92f)
    val secondaryColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.65f else 0.58f)
    val mutedColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.50f else 0.44f)

    // OLED piksel yanma koruması için dakika bazlı hafif kaydırma (±1.5dp)
    val minuteStep = remember(formattedCurrentTime) {
        formattedCurrentTime.substringAfter(':', "00").substringBefore(':').toIntOrNull() ?: 0
    }
    val burnInOffsetX = when (minuteStep % 4) {
        1 -> 1.5.dp
        3 -> (-1.5).dp
        else -> 0.dp
    }
    val burnInOffsetY = when ((minuteStep / 2) % 3) {
        1 -> 1.dp
        2 -> (-1).dp
        else -> 0.dp
    }

    val layoutDirection = LocalLayoutDirection.current
    val cutoutPadding = WindowInsets.displayCutout.asPaddingValues()
    val leftCutout = cutoutPadding.calculateLeftPadding(layoutDirection)
    val rightCutout = cutoutPadding.calculateRightPadding(layoutDirection)
    val clockCutoutClearance = maxOf(leftCutout, rightCutout)
    val topSafePadding = maxOf(cutoutPadding.calculateTopPadding(), 18.dp)
    val bottomSafePadding = maxOf(cutoutPadding.calculateBottomPadding(), 20.dp)

    val animatedProgress by animateFloatAsState(
        targetValue = dayProgress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 600),
        label = "desk_clock_day_progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(deskBgColor)
            .padding(
                top = topSafePadding,
                bottom = bottomSafePadding
            )
            .testTag("landscape_desk_clock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = burnInOffsetX, y = burnInOffsetY),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. ÜST SATIR
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = maxOf(40.dp, clockCutoutClearance + 16.dp)),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // SOL ÜST: Başlık, Ay Evresi ve Saniye / Stil / Renk Rozetleri
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 16.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = clockPrimaryColor),
                                onClick = onOpenTodayCard
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("desk_clock_today_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.NightsStay,
                            contentDescription = "Bugünün Kartını Aç",
                            tint = clockPrimaryColor,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = appTitle.ifBlank { "Takvim & Not" },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.5.sp,
                                color = clockPrimaryColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = lunarPhaseLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                letterSpacing = 0.3.sp,
                                color = secondaryColor
                            ),
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(clockPrimaryColor.copy(alpha = 0.10f))
                                .border(
                                    width = 1.dp,
                                    color = clockPrimaryColor.copy(alpha = 0.24f),
                                    shape = CircleShape
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = clockPrimaryColor),
                                    onClick = onToggleSeconds
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("desk_clock_seconds_toggle_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.AccessTime,
                                contentDescription = if (showSeconds) "Saniyeyi Gizle" else "Saniyeyi Göster",
                                tint = clockPrimaryColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (showSeconds) "Saniye Açık" else "Saniye Gizli",
                                maxLines = 1,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = clockPrimaryColor
                                )
                            )
                        }

                        AnimatedVisibility(
                            visible = showClockModeBadge,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(250))
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = clockPrimaryColor.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = activeClockStyle.label,
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 10.5.sp,
                                        color = clockPrimaryColor
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = showClockColorBadge,
                            enter = fadeIn(tween(150)),
                            exit = fadeOut(tween(250))
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = clockPrimaryColor.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(baseClockColor)
                                            .border(0.6.dp, clockPrimaryColor.copy(alpha = 0.5f), CircleShape)
                                    )
                                    Text(
                                        text = ClockColorPalettes.colorLabel(selectedColorId),
                                        maxLines = 1,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 10.5.sp,
                                            color = clockPrimaryColor
                                        )
                                    )
                                }
                            }
                        }
                    }
                }

                // SAĞ ÜST: Milâdî Tarih + Zemin Teması & Bugünkü Rüya Kartı Düğmeleri
                Column(horizontalAlignment = Alignment.End) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = formattedGregorianDate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = clockPrimaryColor
                            )
                        )
                        Spacer(modifier = Modifier.height(1.dp))
                        Text(
                            text = weekdayAndYearDay,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.End,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = secondaryColor
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val activeBg = clockPrimaryColor.copy(alpha = 0.14f)
                        val inactiveBg = clockPrimaryColor.copy(alpha = 0.05f)
                        val activeBorder = clockPrimaryColor.copy(alpha = 0.45f)

                        // Zemin Teması Değiştir (Siyah AMOLED / Beyaz)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .semantics {
                                    contentDescription = if (isWhiteTheme) "AMOLED Siyah Zemine Geç" else "Beyaz Zemine Geç"
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 22.dp, color = clockPrimaryColor),
                                    onClick = onToggleBackgroundTheme
                                )
                                .testTag("desk_clock_theme_toggle_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(activeBg)
                                    .border(1.dp, activeBorder, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isWhiteTheme) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    contentDescription = null,
                                    tint = clockPrimaryColor,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        // Bugünkü Rüya Notu Düğmesi
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .semantics {
                                    contentDescription = if (hasTodayDream) "Bugünkü Notu Görüntüle" else "Bugüne Not Ekle"
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 22.dp, color = clockPrimaryColor),
                                    onClick = onOpenTodayCard
                                )
                                .testTag("desk_clock_dream_entry_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (hasTodayDream) activeBg else inactiveBg)
                                    .then(
                                        if (hasTodayDream) Modifier.border(1.dp, activeBorder, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (hasTodayDream) Icons.Default.Bookmark else Icons.Default.EditNote,
                                    contentDescription = null,
                                    tint = if (hasTodayDream) clockPrimaryColor else clockPrimaryColor.copy(alpha = 0.72f),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. ORTA ALAN: Kamera çentiğini kesmeden ekranı dolduran dev saat
            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                contentAlignment = Alignment.Center
            ) {
                val clockMaxH = (maxHeight - 2.dp).coerceIn(80.dp, 290.dp)

                Box(
                    modifier = clockSwipeModifier
                        .fillMaxSize()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onToggleSeconds
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    DeskClockDisplay(
                        formattedTime = formattedCurrentTime,
                        style = activeClockStyle,
                        fgPrimary = clockPrimaryColor,
                        textShadow = null,
                        baseFontSize = 80.sp,
                        swipeDirection = clockSwipeDirection,
                        isExpanded = true,
                        isDeskClock = true,
                        maxClockHeight = clockMaxH,
                        deskClockCutoutClearance = clockCutoutClearance,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 3. ALT ALAN: Günün İlerlemesi ve Rüya Kayıt Durumu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = maxOf(44.dp, clockCutoutClearance + 20.dp))
                    .testTag("desk_clock_bottom_bar_section")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (hasTodayDream) "Bugün için not kaydı mevcut" else "Bugün için henüz not eklenmedi",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = mutedColor
                        )
                    )
                    Text(
                        text = "Günün %${(animatedProgress * 100).toInt().coerceIn(0, 100)}'i",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.sp,
                            color = mutedColor
                        )
                    )
                }

                Spacer(modifier = Modifier.height(5.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(CircleShape)
                        .background(clockPrimaryColor.copy(alpha = 0.14f))
                        .testTag("desk_clock_progress_bar")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(clockPrimaryColor)
                    )
                }
            }
        }
    }
}
