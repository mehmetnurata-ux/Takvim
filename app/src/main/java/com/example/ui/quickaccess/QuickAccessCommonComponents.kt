package com.example.ui.quickaccess

import android.app.Activity
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsIgnoringVisibility
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsIgnoringVisibility
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun rememberInvariantStatusBarTopDp(): Dp {
    val orientation = LocalConfiguration.current.orientation
    val view = LocalView.current
    val density = LocalDensity.current
    val currentTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val ignoringTop = WindowInsets.statusBarsIgnoringVisibility.asPaddingValues().calculateTopPadding()
    val viewIgnoringTop = remember(view, density, currentTop, ignoringTop) {
        val compatTopPx = ViewCompat.getRootWindowInsets(view)
            ?.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.statusBars())
            ?.top ?: 0
        with(density) { compatTopPx.toDp() }
    }
    val initialTop = maxOf(currentTop, ignoringTop, viewIgnoringTop)
    var latchedTop by remember(orientation) { mutableStateOf(initialTop) }
    val resolved = maxOf(initialTop, latchedTop)
    if (resolved > latchedTop) {
        SideEffect {
            if (resolved > latchedTop) {
                latchedTop = resolved
            }
        }
    }
    return resolved
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun rememberInvariantNavigationBarBottomDp(): Dp {
    val orientation = LocalConfiguration.current.orientation
    val view = LocalView.current
    val density = LocalDensity.current
    val currentBottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val ignoringBottom = WindowInsets.navigationBarsIgnoringVisibility.asPaddingValues().calculateBottomPadding()
    val viewIgnoringBottom = remember(view, density, currentBottom, ignoringBottom) {
        val compatBottomPx = ViewCompat.getRootWindowInsets(view)
            ?.getInsetsIgnoringVisibility(WindowInsetsCompat.Type.navigationBars())
            ?.bottom ?: 0
        with(density) { compatBottomPx.toDp() }
    }
    val initialBottom = maxOf(currentBottom, ignoringBottom, viewIgnoringBottom)
    var latchedBottom by remember(orientation) { mutableStateOf(initialBottom) }
    val resolved = maxOf(initialBottom, latchedBottom)
    if (resolved > latchedBottom) {
        SideEffect {
            if (resolved > latchedBottom) {
                latchedBottom = resolved
            }
        }
    }
    return resolved
}

@Composable
fun QuickAccessSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    activeColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = Color(0xFFE2E4EB),
    thumbColor: Color = Color.White,
    enabled: Boolean = true
) {
    val trackColor by animateColorAsState(
        targetValue = if (checked) activeColor else inactiveTrackColor,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchTrackColor"
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 22.1.dp else 0.dp,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "switchThumbOffset"
    )

    Box(
        modifier = modifier
            .size(width = 54.dp, height = 48.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                onClick = { onCheckedChange(!checked) }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(width = 50.dp, height = 28.dp)
                .clip(CircleShape)
                .background(trackColor),
            contentAlignment = Alignment.CenterStart
        ) {
            Box(
                modifier = Modifier
                    .padding(horizontal = 3.5.dp)
                    .offset { IntOffset(thumbOffset.roundToPx(), 0) }
                    .size(20.9.dp)
                    .clip(CircleShape)
                    .background(thumbColor)
            )
        }
    }
}

@Composable
fun FiveOptionStyleSelectorRow(
    selectedStyle: OverlaySurfaceStyle,
    onStyleChange: (OverlaySurfaceStyle) -> Unit,
    primaryColor: Color,
    tagPrefix: String = "style"
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        OverlaySurfaceStyle.entries.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                rowItems.forEach { style ->
                    val isSelected = selectedStyle == style
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (isSelected) primaryColor else Color.White)
                            .border(
                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                shape = RoundedCornerShape(6.dp)
                            )
                            .clickable { onStyleChange(style) }
                            .testTag("${tagPrefix}_${style.key}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = style.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else Color(0xFF0F172A)
                            ),
                            maxLines = 1
                        )
                    }
                }
                if (rowItems.size < 3) {
                    repeat(3 - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun QuickAccessPickerTopBar(
    title: String,
    onBack: () -> Unit,
    isScrolling: Boolean,
    themeColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current

    DisposableEffect(isScrolling) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        val targetLight = !isScrolling
        if (controller != null && controller.isAppearanceLightStatusBars != targetLight) {
            controller.isAppearanceLightStatusBars = targetLight
        }
        onDispose {
            if (controller != null && !controller.isAppearanceLightStatusBars) {
                controller.isAppearanceLightStatusBars = true
            }
        }
    }

    val contentColor = if (isScrolling) Color.White else themeColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (isScrolling) {
                    Modifier.background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.55f),
                                Color.Black.copy(alpha = 0.38f),
                                Color.Black.copy(alpha = 0.20f),
                                Color.Black.copy(alpha = 0.06f),
                                Color.Transparent
                            )
                        )
                    )
                } else {
                    Modifier.background(Color.White)
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Geri",
                tint = contentColor,
                modifier = Modifier
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = {
                            focusManager.clearFocus()
                            keyboardController?.hide()
                            onBack()
                        }
                    )
                    .padding(12.dp)
                    .size(20.dp)
                    .testTag("quick_action_picker_back")
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = title,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .testTag("quick_action_picker_title")
            )
        }
    }
}
