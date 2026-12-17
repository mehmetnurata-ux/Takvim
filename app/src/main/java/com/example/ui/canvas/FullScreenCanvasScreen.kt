package com.example.ui.canvas

import android.app.Activity
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.union
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.core.view.WindowCompat

/**
 * Tam ekran tuval çevresindeki sistem boşluk bilgileri (üzerine koyulacak yüzen
 * butonlar veya yan menü için gerektiğinde kullanılabilir; tuvalin kendisi her zaman
 * uçtan uca tüm ekranı kaplar).
 */
data class CanvasWindowMetrics(
    val statusBarTopDp: Dp,
    val navigationBarBottomDp: Dp,
    val imeBottomDp: Dp,
    val shellHeightPx: Float,
    val shellTopInWindowPx: Float
)

/**
 * Katmansız ve çekmecesiz, uçtan uca tam ekran tuval kabuğu.
 *
 * - Dokunma ile arayüzü (overlayContent) gizler / gösterir.
 * - Açık yan menü veya diyalog varsa dokunuşta ve geri tuşunda önce onu kapatır.
 * - Arka plan renginin parlaklığına göre sistem durum çubuğu ikonlarını (siyah/beyaz) otomatik ayarlar.
 */
@Composable
fun FullScreenCanvasShell(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    isSideMenuExpanded: Boolean = false,
    onDismissSideMenu: () -> Unit = {},
    isOverlayVisible: Boolean = true,
    onOverlayVisibleChange: (Boolean) -> Unit = {},
    restoreOverlayOnBack: Boolean = true,
    manageStatusBar: Boolean = true,
    canvasContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {},
    overlayContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current

    // Sistem forced-dark engeli ve durum çubuğu ikon renginin tuval zeminine göre ayarlanması
    LaunchedEffect(view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            view.isForceDarkAllowed = false
        }
    }
    DisposableEffect(backgroundColor, manageStatusBar) {
        if (manageStatusBar) {
            val window = (context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = backgroundColor.luminance() > 0.60f
        }
        onDispose {}
    }

    // Ekran ve sistem barı ölçümleri
    val statusBarTopDp = WindowInsets.statusBars
        .union(WindowInsets.displayCutout)
        .asPaddingValues()
        .calculateTopPadding()
    val navigationBarBottomDp = WindowInsets.navigationBars
        .asPaddingValues()
        .calculateBottomPadding()
    val imeBottomDp = WindowInsets.ime
        .asPaddingValues()
        .calculateBottomPadding()

    var shellHeightPx by remember { mutableFloatStateOf(0f) }
    var shellTopInWindowPx by remember { mutableFloatStateOf(0f) }

    val metrics = remember(
        statusBarTopDp,
        navigationBarBottomDp,
        imeBottomDp,
        shellHeightPx,
        shellTopInWindowPx
    ) {
        CanvasWindowMetrics(
            statusBarTopDp = statusBarTopDp,
            navigationBarBottomDp = navigationBarBottomDp,
            imeBottomDp = imeBottomDp,
            shellHeightPx = shellHeightPx,
            shellTopInWindowPx = shellTopInWindowPx
        )
    }

    // Geri tuşu yönetimi: Önce açık yan menüyü kapat, arayüz gizliyse geri getir
    BackHandler(enabled = isSideMenuExpanded || (restoreOverlayOnBack && !isOverlayVisible)) {
        when {
            isSideMenuExpanded -> onDismissSideMenu()
            !isOverlayVisible -> onOverlayVisibleChange(true)
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .testTag("full_screen_canvas_shell")
            .onGloballyPositioned { coords ->
                shellHeightPx = coords.size.height.toFloat()
                shellTopInWindowPx = coords.positionInWindow().y.coerceAtLeast(0f)
            }
            .background(backgroundColor)
            .pointerInput(isSideMenuExpanded, isOverlayVisible) {
                detectTapGestures {
                    if (isSideMenuExpanded) {
                        onDismissSideMenu()
                    } else {
                        onOverlayVisibleChange(!isOverlayVisible)
                    }
                }
            }
    ) {
        // 1. TAM EKRAN TUVAL İÇERİĞİ
        canvasContent(metrics)

        // 2. YÜZEN ARAYÜZ KATMANI (Ekrana dokunulunca yumuşakça gizlenir / gösterilir)
        AnimatedVisibility(
            visible = isOverlayVisible,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                overlayContent(metrics)
            }
        }
    }
}

/**
 * Bağımsız tam ekran tuval bileşeni.
 */
@Composable
fun FullScreenCanvasScreen(
    modifier: Modifier = Modifier,
    backgroundColor: Color = Color.White,
    isSideMenuExpanded: Boolean = false,
    onDismissSideMenu: () -> Unit = {},
    canvasContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {},
    overlayContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {}
) {
    var isOverlayVisible by remember { mutableStateOf(true) }

    FullScreenCanvasShell(
        modifier = modifier,
        backgroundColor = backgroundColor,
        isSideMenuExpanded = isSideMenuExpanded,
        onDismissSideMenu = onDismissSideMenu,
        isOverlayVisible = isOverlayVisible,
        onOverlayVisibleChange = { isOverlayVisible = it },
        canvasContent = canvasContent,
        overlayContent = overlayContent
    )
}
