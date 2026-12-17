package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontFamily
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceContainerHighest
import com.example.ui.theme.LocalTurkishFontFamily

@Composable
fun EmptyScreen(
    screenName: String,
    onScrollStateChange: (Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val topBarEstimatedHeight = statusBarHeight + 56.dp

    // Non-full-card pages: keep the scroll effect active while scrolled away from top,
    // only return to normal when back at the very top (index 0, offset 0).
    val isScrolledAwayFromTop by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 4
        }
    }

    LaunchedEffect(isScrolledAwayFromTop) {
        onScrollStateChange(isScrolledAwayFromTop)
    }

    val bottomNavInset = com.example.ui.components.LocalBottomNavOverlayHeight.current
    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .filterBackground()
            .testTag("empty_screen_${screenName.lowercase()}"),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = topBarEstimatedHeight + 12.dp,
            bottom = 24.dp + bottomNavInset
        )
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(SurfaceContainerHighest, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$screenName İçeriği",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.DarkGray
                    )
                )
            }
        }
    }
}
