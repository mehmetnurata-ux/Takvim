package com.example.ui.components

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.screens.filterBackground

private val appTopBarHtmlTagRegex = Regex("<[^>]*>")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppTopBar(
    title: String,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    isScrolling: Boolean = false,
    themeColor: Color = MaterialTheme.colorScheme.primary,
    focusRequester: FocusRequester = remember { FocusRequester() },
    showSearch: Boolean = true,
    manageStatusBar: Boolean = true,
    screenKey: Any? = Unit,
    modifier: Modifier = Modifier
) {
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val view = LocalView.current

    var isFocused by remember { mutableStateOf(false) }
    val isKeyboardVisible = WindowInsets.isImeVisible

    BackHandler(enabled = searchQuery.isNotEmpty() || isKeyboardVisible || isFocused) {
        if (searchQuery.isNotEmpty()) {
            onSearchQueryChange("")
        } else if (isKeyboardVisible) {
            keyboardController?.hide()
        } else if (isFocused) {
            focusManager.clearFocus()
        }
    }

    // Set system status bar icon colors (Clock, Battery, Wi-Fi):
    // Re-sync whenever scrolling state, active ownership (manageStatusBar), or screen changes.
    LaunchedEffect(isScrolling, manageStatusBar, screenKey) {
        if (!manageStatusBar) return@LaunchedEffect
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        val targetLightStatusBars = !isScrolling
        if (insetsController.isAppearanceLightStatusBars != targetLightStatusBars) {
            insetsController.isAppearanceLightStatusBars = targetLightStatusBars
        }
    }

    // Keskin ve hızlı geçişler
    val shadowAlpha = if (isScrolling) 1f else 0f
    val topBarBgColor = if (isScrolling) Color.Transparent else PureWhite
    val titleTextColor = if (isScrolling) Color.White else themeColor
    val searchBarBgColor = Color.Transparent
    val searchBarBorderColor = if (isScrolling) Color.White.copy(alpha = 0.60f) else Color.Transparent
    val searchTextColor = if (isScrolling) Color.White else OnSurfaceLight
    val searchPlaceholderColor = if (isScrolling) Color.White.copy(alpha = 0.60f) else themeColor.copy(alpha = 0.55f)
    val searchIconColor = if (isScrolling) Color.White else themeColor
    val searchCursorColor = if (isScrolling) Color.White else themeColor

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(topBarBgColor)
    ) {
        // Decreasing top-to-bottom shadow gradient overlay during scroll, smoothly animated without flicker
        if (shadowAlpha > 0.001f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = shadowAlpha }
                    .background(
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
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val cleanTitle = remember(title) { title.replace(appTopBarHtmlTagRegex, "").trim() }
            // Page Title (20 sp font size at top left with active theme color, default font)
            Text(
                text = cleanTitle,
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    lineHeight = 26.sp
                ),
                color = titleTextColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .testTag("screen_title")
            )

            if (showSearch) {
                Spacer(modifier = Modifier.width(12.dp))

                val searchBoxWidth = LocalConfiguration.current.screenWidthDp.dp / 3f

                // Pill-shaped Search Box (1/3 of screen width)
                Box(
                    modifier = Modifier
                        .width(searchBoxWidth)
                        .height(36.dp)
                        .background(color = searchBarBgColor, shape = CircleShape)
                        .border(width = 1.dp, color = searchBarBorderColor, shape = CircleShape)
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = "Ara",
                            tint = searchIconColor,
                            modifier = Modifier
                                .size(16.dp)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        try { focusRequester.requestFocus() } catch (_: Exception) {}
                                        keyboardController?.show()
                                    }
                                )
                        )

                        Spacer(modifier = Modifier.width(6.dp))

                        ZeroPaddingOutlinedTextField(
                            value = searchQuery,
                            onValueChange = onSearchQueryChange,
                            focusRequester = focusRequester,
                            placeholder = {
                                Text(
                                    text = "Ara...",
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontSize = 13.sp,
                                        color = searchPlaceholderColor
                                    ),
                                    maxLines = 1
                                )
                            },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 13.sp,
                                color = searchTextColor
                            ),
                            cursorColor = searchCursorColor,
                            containerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            contentPadding = PaddingValues(0.dp),
                            forceTopLeftOnSelectAll = false,
                            forceBelowToolbar = true,
                            isSearchBox = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                focusManager.clearFocus()
                                keyboardController?.hide()
                            }),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .onFocusChanged { isFocused = it.isFocused }
                                .testTag("search_bar_input")
                        )

                        if (searchQuery.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Temizle",
                                tint = searchIconColor,
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null,
                                        onClick = { 
                                            onSearchQueryChange("")
                                            try { focusRequester.requestFocus() } catch (_: Exception) {}
                                            keyboardController?.show()
                                        }
                                    )
                                    .testTag("search_bar_clear_button")
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Universal SubPage Top Bar adhering strictly to the mandatory top bar scroll rules:
 * - When isScrolling is true: Dark gradient from top to bottom, white system status bar icons, white title and white action icons.
 * - When isScrolling is false: Pure white background, dark system status bar icons, themeColor/dark title and icons.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SubPageTopBar(
    title: String,
    onBack: () -> Unit,
    isScrolling: Boolean = false,
    themeColor: Color = MaterialTheme.colorScheme.primary,
    showBackArrow: Boolean = true,
    transparentBackground: Boolean = false,
    titleFontSize: TextUnit = 20.sp,
    fontFamily: FontFamily? = null,
    actions: @Composable (RowScope.(iconColor: Color) -> Unit)? = null,
    manageStatusBar: Boolean = true,
    screenKey: Any? = Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val isKeyboardVisible = WindowInsets.isImeVisible

    val handleBack = {
        focusManager.clearFocus()
        keyboardController?.hide()
        onBack()
    }

    // Set system status bar icon colors (Clock, Battery, Wi-Fi):
    // Re-sync whenever scrolling state, title, active ownership, or screen changes.
    LaunchedEffect(isScrolling, manageStatusBar, title, screenKey) {
        if (!manageStatusBar) return@LaunchedEffect
        val window = (context as? Activity)?.window ?: return@LaunchedEffect
        val insetsController = WindowCompat.getInsetsController(window, view)
        val targetLightStatusBars = !isScrolling
        if (insetsController.isAppearanceLightStatusBars != targetLightStatusBars) {
            insetsController.isAppearanceLightStatusBars = targetLightStatusBars
        }
    }

    // Keskin ve hızlı geçişler
    val shadowAlpha = if (isScrolling) 1f else 0f
    val contentColor = if (isScrolling) Color.White else themeColor
    val topBarBgColor = if (transparentBackground || isScrolling) Color.Transparent else PureWhite

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(topBarBgColor)
    ) {
        // Decreasing top-to-bottom shadow gradient overlay during scroll, smoothly animated without flicker
        if (shadowAlpha > 0.001f) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .graphicsLayer { alpha = shadowAlpha }
                    .background(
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
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(56.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left back arrow
            if (showBackArrow) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Geri",
                    tint = contentColor,
                    modifier = Modifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = handleBack
                        )
                        .padding(8.dp)
                        .size(20.dp)
                        .testTag("subpage_top_bar_back_button")
                )

                Spacer(modifier = Modifier.width(6.dp))
            }

            Text(
                text = title,
                style = TextStyle(
                    fontFamily = fontFamily ?: FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = titleFontSize,
                    lineHeight = if (titleFontSize <= 15.sp) 20.sp else 26.sp
                ),
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            if (actions != null) {
                actions(contentColor)
            }
        }
    }
}
