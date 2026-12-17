# Tam Ekran Tuval Modülü (Katmansız & Çekmecesiz, Bağımsız Jetpack Compose)

Bu dosya, mevcut uygulamanın ana sayfasındaki **uçtan uca (kenardan kenara) tek parça tam ekran tuval** yapısını; **katmanlar, alt çekmeceler, logo/yazı/efekt gibi hiçbir AuraGrid özelliği olmadan** başka bir Android Jetpack Compose uygulamasına doğrudan aktarman için hazırlanmış tam kurulum paketidir.

---

## Bu Modül Neleri Sağlar?

- **Gerçek Uçtan Uca (`Edge-to-Edge`) Tuval:** Ekranın en üstündeki durum çubuğu (saat/pil), kamera çentiği (`displayCutout`) ve en alttaki sistem navigasyon çubuğunun arkasına kadar sıfır boşlukla uzanan tek parça `Box(Modifier.fillMaxSize())` yapısı (`Scaffold` kısıtlaması olmadan).
- **Katmansız & Çekmecesiz Temiz Zemin:** Çoklu katman kartları veya alttan açılan çekmece sistemleri yoktur; yalnızca tek parça tam ekran tuval ve üzerine kendi uygulamanın içeriğini yerleştirebileceğin alan vardır.
- **Tek Dokunuşla Arayüzü Gizle / Göster (`isOverlayVisible`):** Tuvalin boş bir yerine dokunulduğunda yüzen menü/butonlar yumuşakça gizlenir, tekrar dokunulduğunda geri gelir (açık yan menü varsa önce menüyü kapatır).
- **Sistem Geri Tuşu (`BackHandler`) Yönetimi:** Açık yan menü/pencere varsa geri tuşuyla kapatır; arayüz gizliyken geri tuşuna basılırsa arayüzü tekrar görünür yapar.
- **Otomatik Durum Çubuğu İkon Rengi:** Tuvalin arka plan rengi açıksa durum çubuğu ikonları (saat, pil, Wi-Fi) koyu, zemin koyuysa otomatik beyaz olur.
- **Üst/Alt Güvenli Boşluk (`WindowInsets`) Ölçümleri:** Üzerine koyacağın yüzen bileşenler (örneğin sağ yan menü veya gizlenebilir alt bar) için hazır inset değerleri sunar; tuvalin kendisini küçültmez.

---

## İçindekiler

1. **`themes.xml` & `AndroidManifest.xml` — Tam Ekran Pencere Ayarları**
2. **`MainActivity.kt` — `enableEdgeToEdge`, Çentik İzni ve Kök `Box` Yerleşimi**
3. **`FullScreenCanvasScreen.kt` — Katmansız & Çekmecesiz Tam Ekran Tuval Bileşeni**
4. **Diğer Uygulamada Yan Menü ve Alt Bar ile Bağlantı Örneği**

---

## 1. `themes.xml` & `AndroidManifest.xml` Ayarları

### `app/src/main/res/values/themes.xml`
Durum çubuğu ve alt gezinme çubuğunu şeffaf yaparak uygulamanın tam ekran açılmasını sağlar:

```xml
<?xml version="1.0" encoding="utf-8"?>
<resources xmlns:tools="http://schemas.android.com/tools">

    <style name="Theme.MyApplication" parent="android:Theme.Material.Light.NoActionBar">
        <item name="android:windowBackground">@android:color/white</item>
        <item name="android:statusBarColor">@android:color/transparent</item>
        <item name="android:navigationBarColor">@android:color/transparent</item>
        <item name="android:windowNoTitle">true</item>
        <item name="android:windowActionBar">false</item>
        <item name="android:forceDarkAllowed" tools:targetApi="q">false</item>
    </style>

</resources>
```

### `app/src/main/AndroidManifest.xml`
Aktivite üzerinde klavye ve kenar ayarının düzgün çalışması için `windowSoftInputMode="adjustResize"` tanımlanır:

```xml
<activity
    android:name=".MainActivity"
    android:exported="true"
    android:theme="@style/Theme.MyApplication"
    android:windowSoftInputMode="adjustResize">
    <intent-filter>
        <action android:name="android.intent.action.MAIN" />
        <category android:name="android.intent.category.LAUNCHER" />
    </intent-filter>
</activity>
```

---

## 2. `MainActivity.kt` — `enableEdgeToEdge`, Çentik ve Kök `Box` Yerleşimi

Bu uygulamada `Scaffold` kullanılmaz; kök yerleşim `Box(Modifier.fillMaxSize())` şeklindedir. Böylece ana ekran tuvali tüm ekranı kaplar, alt navigasyon barı ise istenirse tuvalin en altına (`Alignment.BottomCenter`) üst katman olarak biner ve gizlendiğinde tuval hiç oynamaz.

```kotlin
package com.example

import android.graphics.Color as AndroidColor
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Sistem karanlık zorlamasını devre dışı bırak
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.decorView.isForceDarkAllowed = false
        }

        // Tam ekran şeffaf durum ve navigasyon çubukları
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )

        // Kamera çentiği / deliği alanına tam yayılma
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_ALWAYS
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode =
                WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        setContent {
            var isBottomBarVisible by remember { mutableStateOf(true) }

            // Kök Box: Scaffold yerine tam ekran katmanlı yerleşim
            Box(modifier = Modifier.fillMaxSize()) {

                // 1. Tam Ekran Ana Tuval (Alt bar gizlense de açılsa da tam ekran kalır)
                FullScreenCanvasScreen(
                    backgroundColor = Color.White,
                    onToggleBottomBar = { isBottomBarVisible = !isBottomBarVisible }
                )

                // 2. İsteğe bağlı Alt Navigasyon Barı (En altta, tuvalin üzerine biner)
                if (isBottomBarVisible) {
                    // Kendi AppBottomNavigationBar(...) bileşenini buraya koyabilirsin:
                    // modifier = Modifier.align(Alignment.BottomCenter)
                }
            }
        }
    }
}
```

---

## 3. `FullScreenCanvasScreen.kt` — Bağımsız Tam Ekran Tuval Bileşeni

`HomeSerbestView` içindeki gerçek tam ekran kabuk mimarisinin katmanlar ve çekmecelerden tamamen arındırılmış, tertemiz ve üretime hazır halidir.

```kotlin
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

/**
 * Tam ekran tuval çevresindeki sistem boşluk bilgileri (üzerine koyacağın yüzen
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
 * Katmansız ve çekmecesiz, uçtan uca tam ekran tuval ekranı.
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
    canvasContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {},
    overlayContent: @Composable BoxScope.(CanvasWindowMetrics) -> Unit = {}
) {
    val context = LocalContext.current
    val view = LocalView.current
    val density = LocalDensity.current

    // Sistem forced-dark engeli ve durum çubuğu ikon renginin tuval zeminine göre ayarlanması
    LaunchedEffect(view) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            view.isForceDarkAllowed = false
        }
    }
    DisposableEffect(backgroundColor) {
        val window = (context as? Activity)?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = backgroundColor.luminance() > 0.60f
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
        // 1. TAM EKRAN TUVAL İÇERİĞİ (Diğer uygulamanın ana içeriği buraya gelir)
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
```

---

## 4. Diğer Uygulamada Kullanım Örneği (Yan Menü + Alt Bar ile)

Kendi uygulamanda `FullScreenCanvasScreen` içini tamamen boş bırakıp yalnızca kendi özelliğini (`canvasContent`) ve diğer taraftaki yan menünü (`overlayContent`) koyabilirsin:

```kotlin
@Composable
fun FullScreenCanvasScreen(
    backgroundColor: Color = Color.White,
    onToggleBottomBar: () -> Unit = {}
) {
    var isSideMenuExpanded by remember { mutableStateOf(false) }
    var isOverlayVisible by remember { mutableStateOf(true) }

    FullScreenCanvasShell(
        backgroundColor = backgroundColor,
        isSideMenuExpanded = isSideMenuExpanded,
        onDismissSideMenu = { isSideMenuExpanded = false },
        isOverlayVisible = isOverlayVisible,
        onOverlayVisibleChange = { isOverlayVisible = it },
        canvasContent = { metrics ->
            // BURAYA DİĞER UYGULAMANIN ANA İÇERİĞİ GELECEK
            // (Örn: fotoğraf, not, okuma alanı, harita veya düz tam ekran içerik)
            // Üstte durum çubuğuna çarpmamak istersen içeride:
            // Modifier.padding(top = metrics.statusBarTopDp) kullanabilirsin.
        },
        overlayContent = { _ ->
            // BURAYA DİĞER UYGULAMADAKİ MEVCUT YAN MENÜN GELECEK
            // Boş alana dokununca otomatik kapanır/gizlenir; tekrar dokununca geri gelir.
            // Örnek:
            // MySideMenu(
            //     isExpanded = isSideMenuExpanded,
            //     onExpandChange = { expanded ->
            //         isSideMenuExpanded = expanded
            //         if (expanded) isOverlayVisible = true
            //     },
            //     modifier = Modifier.align(Alignment.CenterEnd)
            // )
        }
    )
}
```
