# Widget Stüdyosu & Yatay Masaüstü Saati (Landscape Desk Clock) Tam Entegrasyon Paketi

Bu doküman, **Ezan Vakti Pro** projesindeki **Yatay Masaüstü Saati (Landscape Desk Clock)** ve **Widget Stüdyosu (Geri Sayım Sayacı + Hicrî Takvim Widgetları)** sisteminin **tüm kaynak kodlarını, ayarlar sayfası bağlantılarını, XML layout/provider tanımlarını ve Manifest eklemelerini** tek parça halinde içerir. Başka bir uygulamaya (ör. müstakil bir Masaüstü Saati / Ezan Vakti projesine) entegre etmek isteyen geliştirici veya yapay zeka ajanı, aşağıdaki mimari rehberi ve eksiksiz dosya içeriklerini birebir uygulayabilir.

---

## Bölüm 1: Diğer Uygulamaya Entegrasyon & Adaptasyon Rehberi

### 1.1. Hedef Projede Bulunması / Uyarlanması Gereken Bağımlılıklar
Kodların tamamı `package com.example...` yapısındadır. Farklı bir `namespace` / `applicationId` kullanan projeye aktarırken `package com.example...` ve `import com.example...` satırlarını hedef pakete uyarlayın. Ayrıca şu yardımcı sınıfların ve kaynakların hedef projede mevcut olması gerekir:

1. **Vakit & Zaman & Konum Motorları** (`com.example.util.*`):
   - `PrayerTimeCalculator` (`DailyPrayerTimes`: `imsak`, `gunes`, `ogle`, `ikindi`, `aksam`, `yatsi` ve `*Formatted` String alanları)
   - `PrayerLocationManager` (`getSelectedProvinceName`, `getSelectedDistrictName`, `getPrayerTimesForDate`, `isPrayerSoundEnabled`, `setPrayerSoundEnabled`, `isPrayerVibrationEnabled`, `setPrayerVibrationEnabled`)
   - `AppTimeManager` (`ensureStarted(context)`, `rememberAppTimeSnapshot()`, `ZoneId`, `civilDate`, `currentTime`)
   - `HijriCalendarCalculator` (`getDayData(effectiveIslamicDate, civilDate)`, `MoonPhaseInfo`, `formattedHijriDate`, `moonPhaseInfo`)
   - `PrayerAlarmScheduler` (`scheduleAllPrayerAlarms(context)`)
2. **Ekran & UI Yardımcı Sembolleri**:
   - `ScreenPrayerStatusInfo` (`app/src/main/java/com/example/ui/screens/PrayerTimesScreen.kt`):
     ```kotlin
     data class ScreenPrayerStatusInfo(
         val currentPrayerName: String,
         val nextPrayerName: String,
         val currentPrayerStartTime: String,
         val nextPrayerTargetTime: String,
         val formattedRemainingTime: String,
         val progress: Float,
         val activeSlotIndex: Int
     )
     ```
   - `RealisticMoonDisc(...)` (`app/src/main/java/com/example/ui/screens/HijriCalendarScreen.kt`): `HijriWidgetLivePreview` içinde Ay Küresi önizlemesi için kullanılır (`R.drawable.img_realistic_moon_transparent` gerektirir). Eğer Ay görseli henüz yoksa `res/drawable/` altına `img_realistic_moon_transparent.png` eklenmeli veya `RealisticMoonDisc` sadeleştirilmelidir.
   - **Tema Sabitleri** (`com.example.ui.theme.*`):
     - `PureWhite = Color(0xFFFFFFFF)`, `OnSurfaceLight = Color(0xFF0F172A)`
     - `HighlightPalette2Colors` (7 neon renk listesi: `#FDFF00`, `#FF5F00`, `#B026FF`, `#FF3CAC`, `#EC185D`, `#00E5FF`, `#A8FF35`)
     - `getAppThemeColor(id: String)`
     - `VarelaFontFamily = FontFamily(Font(R.font.varela))` (`res/font/varela.ttf` gerekir; yoksa `FontFamily.SansSerif` ile değiştirilebilir)
     - `LocalTurkishFontFamily` (`compositionLocalOf<FontFamily> { FontFamily.Default }`)
   - **Widget Renk & Çerçeve Yardımcıları**: `WidgetSettingsContent` ve `HijriWidgetStudioComponents`, hedef uygulamada `SettingsGroupCard` / `AppSwitch` gibi ortak bileşenlere veya kendi paketinizdeki karşılıklarına bağlanmalıdır (`SettingPageAppearanceSection.kt` veya ortak UI bileşenleri).
3. **SharedPreferences Dosya Adı**:
   - `ElementVisibilityManager`: `"esma_app_prefs"`
   - `WidgetPreferencesManager`: `"esma_widget_prefs"`
   - `HijriWidgetPreferencesManager`: `"hijri_widget_prefs"`
4. **Masaüstü Saati Başlangıç Davranışı**:
   - Yatay moda (`Configuration.ORIENTATION_LANDSCAPE`) geçildiğinde doğrudan tam ekran Masaüstü Saati açılması için `MainActivity` içinde `configChanges="orientation|screenSize|screenLayout|keyboardHidden|smallestScreenSize"` mutlaka eklenmelidir. Böylece telefon yan çevrildiğinde Activity yeniden başlatılmadan anında tam ekran `LandscapeDeskClockScreen` devreye girer.

---

## Bölüm 2: Ayarlar, Manifest, XML ve Ana Ekran Bağlantıları

### 2.1. `app/src/main/AndroidManifest.xml`
Ana `<activity>` tanımına `android:configChanges` ekleyin ve `<application>` içine her iki Widget `<receiver>` bloğunu yerleştirin:

```xml
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:label="@string/app_name"
            android:configChanges="orientation|screenSize|screenLayout|keyboardHidden|smallestScreenSize"
            android:windowSoftInputMode="adjustResize"
            android:theme="@style/Theme.App.Starting">
            <!-- ... -->
        </activity>

        <receiver
            android:name=".widget.CountdownPrayerWidgetProvider"
            android:exported="true"
            android:label="Geri Sayım Sayacı">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
                <action android:name="android.intent.action.TIME_SET" />
                <action android:name="android.intent.action.TIMEZONE_CHANGED" />
                <action android:name="android.intent.action.DATE_CHANGED" />
                <action android:name="android.intent.action.USER_PRESENT" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/countdown_widget_info" />
        </receiver>

        <receiver
            android:name=".widget.HijriCalendarWidgetProvider"
            android:exported="true"
            android:label="Hicri Takvim">
            <intent-filter>
                <action android:name="android.appwidget.action.APPWIDGET_UPDATE" />
                <action android:name="android.intent.action.TIME_SET" />
                <action android:name="android.intent.action.TIMEZONE_CHANGED" />
                <action android:name="android.intent.action.DATE_CHANGED" />
                <action android:name="android.intent.action.USER_PRESENT" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
            <meta-data
                android:name="android.appwidget.provider"
                android:resource="@xml/hijri_widget_info" />
        </receiver>
```

### 2.2. XML Kaynak Dosyaları (`res/`)

#### `app/src/main/res/values/strings.xml` (eklenecek stringler)
```xml
    <string name="widget_countdown_description">Namaz Vakti Geri Sayım Sayacı</string>
    <string name="widget_hijri_description">Hicri Takvim ve Ay Evresi Widget</string>
```

#### `app/src/main/res/layout/widget_countdown_layout.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_countdown_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/widget_countdown_image"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription="@string/widget_countdown_description"
        android:scaleType="fitXY" />

    <FrameLayout
        android:id="@+id/widget_chrono_container"
        android:layout_width="match_parent"
        android:layout_height="match_parent">

        <Chronometer
            android:id="@+id/widget_chronometer_light"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:layout_gravity="center"
            android:countDown="true"
            android:ellipsize="none"
            android:fontFamily="sans-serif-light"
            android:fontFeatureSettings="tnum"
            android:gravity="center"
            android:includeFontPadding="false"
            android:letterSpacing="0.03"
            android:maxLines="1"
            android:singleLine="true"
            android:textStyle="normal"
            android:visibility="gone" />

        <Chronometer
            android:id="@+id/widget_chronometer_bold"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:layout_gravity="center"
            android:countDown="true"
            android:ellipsize="none"
            android:fontFamily="sans-serif-black"
            android:fontFeatureSettings="tnum"
            android:gravity="center"
            android:includeFontPadding="false"
            android:letterSpacing="0.02"
            android:maxLines="1"
            android:singleLine="true"
            android:textStyle="bold"
            android:visibility="gone" />

        <TextClock
            android:id="@+id/widget_text_clock_light"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:layout_gravity="center"
            android:ellipsize="none"
            android:fontFamily="sans-serif-light"
            android:fontFeatureSettings="tnum"
            android:format12Hour="HH:mm:ss"
            android:format24Hour="HH:mm:ss"
            android:gravity="center"
            android:includeFontPadding="false"
            android:letterSpacing="0.03"
            android:maxLines="1"
            android:singleLine="true"
            android:textStyle="normal"
            android:visibility="gone" />

        <TextClock
            android:id="@+id/widget_text_clock_bold"
            android:layout_width="match_parent"
            android:layout_height="match_parent"
            android:layout_gravity="center"
            android:ellipsize="none"
            android:fontFamily="sans-serif-black"
            android:fontFeatureSettings="tnum"
            android:format12Hour="HH:mm:ss"
            android:format24Hour="HH:mm:ss"
            android:gravity="center"
            android:includeFontPadding="false"
            android:letterSpacing="0.02"
            android:maxLines="1"
            android:singleLine="true"
            android:textStyle="bold"
            android:visibility="gone" />

    </FrameLayout>

</FrameLayout>
```

#### `app/src/main/res/layout/widget_hijri_layout.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<FrameLayout xmlns:android="http://schemas.android.com/apk/res/android"
    android:id="@+id/widget_hijri_root"
    android:layout_width="match_parent"
    android:layout_height="match_parent">

    <ImageView
        android:id="@+id/widget_hijri_image"
        android:layout_width="match_parent"
        android:layout_height="match_parent"
        android:contentDescription="@string/widget_hijri_description"
        android:scaleType="fitXY" />

</FrameLayout>
```

#### `app/src/main/res/xml/countdown_widget_info.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/widget_countdown_description"
    android:initialLayout="@layout/widget_countdown_layout"
    android:minWidth="250dp"
    android:minHeight="110dp"
    android:minResizeWidth="180dp"
    android:minResizeHeight="90dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="4"
    android:targetCellHeight="2"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen" />
```

#### `app/src/main/res/xml/hijri_widget_info.xml`
```xml
<?xml version="1.0" encoding="utf-8"?>
<appwidget-provider xmlns:android="http://schemas.android.com/apk/res/android"
    android:description="@string/widget_hijri_description"
    android:initialLayout="@layout/widget_hijri_layout"
    android:minWidth="250dp"
    android:minHeight="110dp"
    android:minResizeWidth="180dp"
    android:minResizeHeight="90dp"
    android:resizeMode="horizontal|vertical"
    android:targetCellWidth="4"
    android:targetCellHeight="2"
    android:updatePeriodMillis="1800000"
    android:widgetCategory="home_screen" />
```

---

### 2.3. State & Ayar Bağlantıları

#### A) `ElementVisibilityManager.kt` (`app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`)
Masaüstü saati ve saat stili / rengi için yönetilen durum değişkenleri ve setterlar:

```kotlin
    // Ana Sayfa Geri Sayım Saat Stili ("standart", "kalin_dijital", "led_7_segment")
    var prayerClockStyle by mutableStateOf("led_7_segment")
    // Namaz Vakitleri Yazı Rengi ("auto" = Zemine göre dinamik, "pt_dark_1..7", "pt_vib_1..7")
    var prayerTextColorId by mutableStateOf("auto")
    // Yatay Desk Clock Modu: false = Geri Sayım Sayacı, true = Normal Güncel Saat
    var deskClockShowNormalTime by mutableStateOf(false)
    // Yatay Desk Clock Zemin Rengi ("siyah" = Saf AMOLED Siyah, "beyaz" = Tam Ekran Beyaz)
    var deskClockBackgroundTheme by mutableStateOf("siyah")

    // load(context) içinde:
    prayerClockStyle = prefs.getString("prayer_clock_style", "led_7_segment") ?: "led_7_segment"
    prayerTextColorId = prefs.getString("prayer_text_color_id", "auto") ?: "auto"
    deskClockShowNormalTime = prefs.getBoolean("desk_clock_show_normal_time", false)
    deskClockBackgroundTheme = prefs.getString("desk_clock_background_theme", "siyah") ?: "siyah"

    // Setter metodları:
    fun setPrayerClockStyle(context: Context, style: String) {
        prayerClockStyle = style
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString("prayer_clock_style", style).apply()
    }

    fun setPrayerTextColorId(context: Context, colorId: String) {
        prayerTextColorId = colorId
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString("prayer_text_color_id", colorId).apply()
    }

    fun setDeskClockNormalTime(context: Context, showNormalTime: Boolean) {
        deskClockShowNormalTime = showNormalTime
        save(context, "desk_clock_show_normal_time", showNormalTime)
    }

    fun setDeskClockBackgroundTheme(context: Context, theme: String) {
        deskClockBackgroundTheme = theme
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit().putString("desk_clock_background_theme", theme).apply()
    }
```

#### B) `SettingsScreen.kt` ve `SettingDetailScreen.kt`
`SettingsScreen.kt` içindeki kategori listesine (`defaultSettingCategories`) Widget Stüdyosu öğesini ekleyin:

```kotlin
    SettingCategory(
        id = "widgets",
        title = "Widget Stüdyosu",
        icon = Icons.Filled.Widgets
    )
```

`SettingDetailScreen.kt` içinde `"widgets"` durumunu yönlendirin:

```kotlin
    when (category.id) {
        // ...
        "widgets" -> {
            item {
                WidgetSettingsContent(
                    primaryColor = primaryColor
                )
            }
        }
        // ...
    }
```

#### C) `SettingPageAppearanceSection.kt` (Geri Sayım Saat Stili & Yatay Masa Saati Zemini)
"Sayfa ve Kart Görünümü" ayarları içerisindeki saat stili ve masa saati zemini seçicileri:

```kotlin
            HorizontalDivider(
                color = primaryColor.copy(alpha = 0.10f),
                thickness = 1.dp
            )

            Text(
                text = "Geri Sayım Saat Stili",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_prayer_clock_style")
            )
            PrayerClockStyleSelectorGrid(
                selectedStyleId = ElementVisibilityManager.prayerClockStyle,
                onStyleChange = { styleId ->
                    ElementVisibilityManager.setPrayerClockStyle(context, styleId)
                },
                primaryColor = primaryColor
            )

            HorizontalDivider(
                color = primaryColor.copy(alpha = 0.10f),
                thickness = 1.dp
            )

            Text(
                text = "Yatay Masa Saati Zemini",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_desk_clock_background")
            )
            DeskClockBackgroundSelectorRow(
                selectedTheme = ElementVisibilityManager.deskClockBackgroundTheme,
                onThemeChange = { themeId ->
                    ElementVisibilityManager.setDeskClockBackgroundTheme(context, themeId)
                },
                primaryColor = primaryColor
            )
```

Yardımcı bileşenler (`SettingPageAppearanceSection.kt` içinden):

```kotlin
@Composable
private fun DeskClockBackgroundSelectorRow(
    selectedTheme: String,
    onThemeChange: (String) -> Unit,
    primaryColor: Color
) {
    val options = listOf(
        "siyah" to "Siyah (AMOLED)",
        "beyaz" to "Beyaz"
    )
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        options.forEach { (themeId, label) ->
            val isSelected = selectedTheme == themeId
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) primaryColor else PureWhite)
                    .border(
                        border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onThemeChange(themeId) }
                    .padding(vertical = 12.dp)
                    .testTag("desk_clock_bg_$themeId"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(if (themeId == "siyah") Color.Black else Color.White)
                            .border(
                                width = 1.dp,
                                color = if (isSelected) Color.White.copy(alpha = 0.7f) else Color(0xFFCBD5E1),
                                shape = CircleShape
                            )
                    )
                    Text(
                        text = label,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PrayerClockStyleSelectorGrid(
    selectedStyleId: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color
) {
    val styles = PrayerClockStyle.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        styles.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { clockStyle ->
                    val isSelected = selectedStyleId == clockStyle.id
                    val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
                    val bgColor = if (isSelected) primaryColor.copy(alpha = 0.08f) else PureWhite
                    val itemShape = RoundedCornerShape(8.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .background(bgColor)
                            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, itemShape)
                            .clickable { onStyleChange(clockStyle.id) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("prayer_clock_style_${clockStyle.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrayerClockMiniPreview(
                            style = clockStyle,
                            primaryColor = primaryColor,
                            isSelected = isSelected
                        )
                        Text(
                            text = clockStyle.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) primaryColor else OnSurfaceLight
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
```

#### D) `SettingThemesAppearanceSection.kt` (Asil Koyu & Neon Saat Yazı Renk Paletleri)
Masaüstü saati ve vakit ekranı yazı rengi paleti seçimi:

```kotlin
            // --- 4. NAMAZ VAKİTLERİ YAZI RENK PALETLERİ (ASİL KOYU & NEON) ---
            SettingsGroupCard(
                primaryColor = primaryColor,
                showFrame = false,
                modifier = Modifier.testTag("group_card_prayer_text_palettes")
            ) {
                val selectedPrayerTextColorId = ElementVisibilityManager.prayerTextColorId
                Text(
                    text = "Asil Koyu Namaz Vakitleri Yazı Paleti",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(top = 6.dp, bottom = 2.dp)
                        .testTag("subheading_prayer_text_dark_palette")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_text_dark_color_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val isAutoSelected = selectedPrayerTextColorId == "auto" ||
                        PrayerTextColorPalettes.resolveColorOrNull(selectedPrayerTextColorId) == null
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 3.dp)
                            .height(cubeHeight)
                            .border(
                                width = 1.dp,
                                color = if (isAutoSelected) primaryColor else Color.Transparent,
                                shape = RoundedCornerShape(5.dp)
                            )
                            .padding(3.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (isAutoSelected) primaryColor.copy(alpha = 0.14f) else Color(0xFFF1F5F9))
                            .border(
                                width = 1.dp,
                                color = if (isAutoSelected) primaryColor.copy(alpha = 0.45f) else Color(0xFFCBD5E1),
                                shape = RoundedCornerShape(5.dp)
                            )
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = primaryColor),
                                onClick = {
                                    ElementVisibilityManager.setPrayerTextColorId(context, "auto")
                                }
                            )
                            .testTag("prayer_text_color_auto_box"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Oto",
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = if (isAutoSelected) primaryColor else Color(0xFF475569)
                            ),
                            maxLines = 1
                        )
                    }

                    PrayerTextColorPalettes.asilKoyuColors.forEach { (colorId, color) ->
                        val isSelected = selectedPrayerTextColorId == colorId
                        val isWhiteCube = color == Color(0xFFFFFFFF)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color)
                                .then(
                                    if (isWhiteCube) {
                                        Modifier.border(
                                            width = 1.dp,
                                            color = Color(0xFFCBD5E1),
                                            shape = RoundedCornerShape(5.dp)
                                        )
                                    } else Modifier
                                )
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = if (isWhiteCube) primaryColor else Color.White),
                                    onClick = {
                                        val nextId = if (isSelected) "auto" else colorId
                                        ElementVisibilityManager.setPrayerTextColorId(context, nextId)
                                    }
                                )
                                .testTag("prayer_text_dark_color_box_$colorId"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }

                Text(
                    text = "Neon Namaz Vakitleri Yazı Paleti",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier
                        .padding(bottom = 2.dp)
                        .testTag("subheading_prayer_text_vibrant_palette")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_text_vibrant_color_row"),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    PrayerTextColorPalettes.vurgu2Colors.forEach { (colorId, color) ->
                        val isSelected = selectedPrayerTextColorId == colorId
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 3.dp)
                                .height(cubeHeight)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) primaryColor else Color.Transparent,
                                    shape = RoundedCornerShape(5.dp)
                                )
                                .padding(3.dp)
                                .clip(RoundedCornerShape(5.dp))
                                .background(color)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(color = Color.White),
                                    onClick = {
                                        val nextId = if (isSelected) "auto" else colorId
                                        ElementVisibilityManager.setPrayerTextColorId(context, nextId)
                                    }
                                )
                                .testTag("prayer_text_vibrant_color_box_$colorId"),
                            contentAlignment = Alignment.Center
                        ) {}
                    }
                }
            }
```

#### E) `MainActivity.kt` & `PrayerTimesScreen.kt` Yatay Masaüstü Saati Bağlantısı
`MainActivity.kt` başlangıcında (`onCreate`):

```kotlin
        com.example.ui.screens.ElementVisibilityManager.load(this)
        com.example.widget.WidgetPreferencesManager.load(this)
        com.example.util.AppTimeManager.ensureStarted(this)
```

`MainActivity` Compose hiyerarşisinde yatay moda geçişte alt barı gizleyen ve `Scaffold` arka planını AMOLED siyah / beyaz ayarlayan yapı:

```kotlin
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val isPrayerDestination = currentDestination == AppDestination.HOME || currentDestination == AppDestination.PRAYER_TIMES
    val isLandscapeDeskClock = isLandscape &&
            isPrayerDestination &&
            !isShowingWelcomeScreen &&
            !isSubPageOpen &&
            !isPrayerHomeSearchActive &&
            searchQuery.isBlank()

    val isBottomBarVisible = selectedHijriDayForReader == null &&
            !isLocationSelectionOpen &&
            !isHijriReaderOpen &&
            !isLandscapeDeskClock &&
            !isLandscapeHijriFullScreen

    val deskClockScaffoldColor = if (com.example.ui.screens.ElementVisibilityManager.deskClockBackgroundTheme == "beyaz") {
        Color.White
    } else {
        Color.Black
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(if (isLandscapeDeskClock) deskClockScaffoldColor else MaterialTheme.colorScheme.background),
        containerColor = if (isLandscapeDeskClock) deskClockScaffoldColor else MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = { /* if (isBottomBarVisible) ... */ }
    ) { innerPadding ->
        // ...
    }
```

`PrayerTimesScreen.kt` (ana sayfa veya namaz vakitleri ekranı) içinde yatay saat kaydırma hareketleri (`deskClockSwipeModifier`) ve `LandscapeDeskClockScreen(...)` çağrısı:

```kotlin
    val deskClockSwipeModifier = Modifier
        .fillMaxSize()
        .pointerInput(Unit) {
            val thresholdPx = with(density) { 22.dp.toPx() }
            var totalDragX = 0f
            var totalDragY = 0f
            var switchedInGesture = false
            detectDragGestures(
                onDragStart = {
                    totalDragX = 0f
                    totalDragY = 0f
                    switchedInGesture = false
                },
                onDragEnd = {
                    totalDragX = 0f
                    totalDragY = 0f
                    switchedInGesture = false
                },
                onDragCancel = {
                    totalDragX = 0f
                    totalDragY = 0f
                    switchedInGesture = false
                },
                onDrag = { change, dragAmount ->
                    change.consume()
                    totalDragX += dragAmount.x
                    totalDragY += dragAmount.y
                    if (!switchedInGesture) {
                        val absX = abs(totalDragX)
                        val absY = abs(totalDragY)
                        if (absY >= thresholdPx && absY >= absX) {
                            switchedInGesture = true
                            if (totalDragY < 0f) {
                                clockSwipeDirection = 1
                                val next = PrayerClockStyle.next(ElementVisibilityManager.prayerClockStyle)
                                ElementVisibilityManager.setPrayerClockStyle(context, next.id)
                            } else {
                                clockSwipeDirection = -1
                                val prev = PrayerClockStyle.previous(ElementVisibilityManager.prayerClockStyle)
                                ElementVisibilityManager.setPrayerClockStyle(context, prev.id)
                            }
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            clockModeBadgeTrigger++
                        } else if (absX >= thresholdPx && absX > absY) {
                            switchedInGesture = true
                            val isWhiteBg = ElementVisibilityManager.deskClockBackgroundTheme == "beyaz"
                            val step = if (totalDragX < 0f) 1 else -1
                            val nextColorId = PrayerTextColorPalettes.stepDeskClockColor(
                                currentId = ElementVisibilityManager.prayerTextColorId,
                                step = step,
                                isWhiteBackground = isWhiteBg
                            )
                            ElementVisibilityManager.setPrayerTextColorId(context, nextColorId)
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            clockColorBadgeTrigger++
                        }
                    }
                }
            )
        }
        .testTag("prayer_countdown_clock_swipe_area")

    if (isLandscape && enableLandscapeDeskClock) {
        val deskClockTimeFormatter = remember {
            DateTimeFormatter.ofPattern("HH:mm:ss", Locale.US)
        }
        val targetPrayerName = prayerStatus.nextPrayerName
        val isNextSoundEnabled = prayerSoundStates[targetPrayerName] ?: (targetPrayerName != "Güneş")
        val isNextVibrationEnabled = prayerVibrationStates[targetPrayerName] ?: (targetPrayerName != "Güneş")

        LandscapeDeskClockScreen(
            selectedProvinceName = selectedProvinceName,
            selectedDistrictName = selectedDistrictName,
            formattedGregorianDate = currentDate.format(dateFormatter),
            formattedHijriDate = hijriDayData.formattedHijriDate,
            formattedCurrentTime = currentTime.format(deskClockTimeFormatter),
            prayerStatus = prayerStatus,
            activeClockStyle = activeClockStyle,
            isNormalClockMode = ElementVisibilityManager.deskClockShowNormalTime,
            isNextPrayerSoundEnabled = isNextSoundEnabled,
            isNextPrayerVibrationEnabled = isNextVibrationEnabled,
            clockSwipeDirection = clockSwipeDirection,
            showClockModeBadge = showClockModeBadge,
            showClockColorBadge = showClockColorBadge,
            clockSwipeModifier = deskClockSwipeModifier,
            isImmersiveActive = !showCountrySelection && !showProvinceSelection && !showDistrictSelection,
            onProvinceClick = { showProvinceSelection = true },
            onDateClick = openDatePickerAction,
            onToggleNormalClockMode = {
                val nextMode = !ElementVisibilityManager.deskClockShowNormalTime
                ElementVisibilityManager.setDeskClockNormalTime(context, nextMode)
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            },
            onToggleSound = {
                val newSound = !isNextSoundEnabled
                prayerSoundStates = prayerSoundStates + (targetPrayerName to newSound)
                PrayerLocationManager.setPrayerSoundEnabled(context, targetPrayerName, newSound)
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                Toast.makeText(
                    context,
                    if (newSound) "$targetPrayerName ezan sesi açıldı" else "$targetPrayerName ezan sesi kapatıldı",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onToggleVibration = {
                val newVibrate = !isNextVibrationEnabled
                prayerVibrationStates = prayerVibrationStates + (targetPrayerName to newVibrate)
                PrayerLocationManager.setPrayerVibrationEnabled(context, targetPrayerName, newVibrate)
                PrayerAlarmScheduler.scheduleAllPrayerAlarms(context)
                Toast.makeText(
                    context,
                    if (newVibrate) "$targetPrayerName titreşimi açıldı" else "$targetPrayerName titreşimi kapatıldı",
                    Toast.LENGTH_SHORT
                ).show()
            },
            modifier = modifier
        )
    }
```

---

## Bölüm 3: Yatay Masaüstü Saati & Ortak Saat / Renk Yardımcıları

### 3.1. `app/src/main/java/com/example/ui/screens/LandscapeDeskClockScreen.kt`

```kotlin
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.ui.components.PrayerClockStyle
import com.example.ui.components.PrayerCountdownClock
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.util.PrayerTextColorPalettes

/**
 * Yatay (Landscape) modda Ana Sayfa'da otomatik açılan
 * Minimum Güç Tüketimli Tam Her Zaman Açık (Always-On) Siyah Zemin Desk Clock arayüzü.
 * - Saf #000000 AMOLED siyah zemin + düşük güç tüketimli ekran parlaklığı (%16 AOD) + piksel yanma koruması.
 * - Sol üstte: Konum bilgisi ve altında vakte kalan süre + Normal Saat/Geri Sayım mod değiştirme düğmesi.
 * - Sağ üstte: Milâdî/Hicrî tarih ve altında ezan sesi/titreşim açma-kapama ikonları.
 * - Ortada: Sistemde seçili saat stiliyle dev geri sayım sayacı veya güncel saat.
 * - Altta: Tam genişlikte vakit geçiş bilgisi ve ilerleme çubuğu.
 */
@Composable
fun LandscapeDeskClockScreen(
    selectedProvinceName: String,
    selectedDistrictName: String,
    formattedGregorianDate: String,
    formattedHijriDate: String,
    formattedCurrentTime: String,
    prayerStatus: ScreenPrayerStatusInfo,
    activeClockStyle: PrayerClockStyle,
    isNormalClockMode: Boolean,
    isNextPrayerSoundEnabled: Boolean,
    isNextPrayerVibrationEnabled: Boolean,
    clockSwipeDirection: Int,
    showClockModeBadge: Boolean,
    showClockColorBadge: Boolean = false,
    clockSwipeModifier: Modifier,
    isImmersiveActive: Boolean,
    onProvinceClick: () -> Unit,
    onDateClick: () -> Unit,
    onToggleNormalClockMode: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleVibration: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val view = LocalView.current

    val isWhiteTheme = ElementVisibilityManager.deskClockBackgroundTheme == "beyaz"

    // Tam Her Zaman Açık (Always-On) modu: Ekranı açık tut, sistem çubuklarını gizle ve tam kenardan kenara seçili zemin rengini uygula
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
    val selectedColorId = ElementVisibilityManager.prayerTextColorId
    val customPrayerTextColor = PrayerTextColorPalettes.resolveColorOrNull(selectedColorId)
    val baseClockColor = remember(selectedColorId, customPrayerTextColor, isWhiteTheme) {
        if (isWhiteTheme) {
            if (customPrayerTextColor != null && selectedColorId != "pt_dark_1" && customPrayerTextColor != Color.White) {
                customPrayerTextColor
            } else {
                Color(0xFF111111)
            }
        } else {
            if (customPrayerTextColor != null && selectedColorId != "pt_dark_2" && customPrayerTextColor != Color.Black) {
                customPrayerTextColor
            } else {
                Color.White
            }
        }
    }
    // Seçili zemine göre kontrastlı ve OLED dostu renk tonları
    val clockPrimaryColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.94f else 0.90f)
    val secondaryColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.65f else 0.58f)
    val mutedColor = baseClockColor.copy(alpha = if (isWhiteTheme) 0.50f else 0.42f)

    // OLED piksel yanma koruması için dakika bazlı hafif kaydırma (±2dp)
    val minuteStep = remember(formattedCurrentTime) {
        formattedCurrentTime.substringAfter(':', "00").substringBefore(':').toIntOrNull() ?: 0
    }
    val burnInOffsetX = when (minuteStep % 4) {
        1 -> 1.5.dp
        2 -> 0.dp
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
        targetValue = prayerStatus.progress,
        animationSpec = tween(durationMillis = 600),
        label = "desk_clock_progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(deskBgColor)
            .padding(
                start = 0.dp,
                end = 0.dp,
                top = topSafePadding,
                bottom = bottomSafePadding
            )
            .testTag("prayer_landscape_desk_clock")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .offset(x = burnInOffsetX, y = burnInOffsetY),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. ÜST SATIR:
            // Sol Üst: Konum + Vakte Kalan Süre & Normal Saat/Geri Sayım Mod Düğmesi
            // Sağ Üst: Tarih (Takvim) + Ezan Ses & Titreşim Açma/Kapama İkonları
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 40.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                // SOL ÜST BLOK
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
                                onClick = onProvinceClick
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                            .testTag("desk_clock_location_btn"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Konum Değiştir",
                            tint = clockPrimaryColor,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = "$selectedProvinceName / $selectedDistrictName",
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

                    // Konum bilgisinin hemen altında: Vakte kalan süre etiketi + mod değiştirme düğmesi
                    Row(
                        modifier = Modifier.padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isNormalClockMode) {
                                "Güncel Saat • ${prayerStatus.nextPrayerName} (${prayerStatus.formattedRemainingTime})"
                            } else {
                                "${prayerStatus.nextPrayerName} Vaktine Kalan Süre"
                            },
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = TextStyle(
                                fontFamily = LocalTurkishFontFamily.current,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp,
                                letterSpacing = 0.4.sp,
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
                                    onClick = onToggleNormalClockMode
                                )
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("desk_clock_mode_toggle_btn"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (isNormalClockMode) Icons.Default.Timer else Icons.Default.AccessTime,
                                contentDescription = if (isNormalClockMode) "Geri Sayım Moduna Geç" else "Normal Saat Moduna Geç",
                                tint = clockPrimaryColor,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isNormalClockMode) "Geri Sayım" else "Normal Saat",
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
                                        text = PrayerTextColorPalettes.colorLabel(selectedColorId),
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

                // SAĞ ÜST BLOK: Tarih + Altında Ses ve Titreşim Düğmeleri
                Column(
                    horizontalAlignment = Alignment.End
                ) {
                    Column(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = clockPrimaryColor),
                                onClick = onDateClick
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                            .testTag("desk_clock_date_btn"),
                        horizontalAlignment = Alignment.End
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
                        if (formattedHijriDate.isNotBlank()) {
                            Spacer(modifier = Modifier.height(1.dp))
                            Text(
                                text = formattedHijriDate,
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
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Takvimin altında Ezan Ses & Titreşim Açma/Kapama İkonları
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        val soundActiveBg = clockPrimaryColor.copy(alpha = 0.14f)
                        val soundInactiveBg = clockPrimaryColor.copy(alpha = 0.04f)
                        val activeBorder = clockPrimaryColor.copy(alpha = 0.45f)

                        // Ezan Sesi Aç/Kapat Düğmesi (48dp dokunma alanı)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .semantics {
                                    contentDescription = if (isNextPrayerSoundEnabled) {
                                        "${prayerStatus.nextPrayerName} ezan sesi açık"
                                    } else {
                                        "${prayerStatus.nextPrayerName} ezan sesi kapalı"
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 22.dp, color = clockPrimaryColor),
                                    onClick = onToggleSound
                                )
                                .testTag("desk_clock_sound_toggle_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isNextPrayerSoundEnabled) soundActiveBg else soundInactiveBg)
                                    .then(
                                        if (isNextPrayerSoundEnabled) Modifier.border(1.dp, activeBorder, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isNextPrayerSoundEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                                    contentDescription = null,
                                    tint = if (isNextPrayerSoundEnabled) clockPrimaryColor else clockPrimaryColor.copy(alpha = 0.34f),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }

                        // Titreşim Aç/Kapat Düğmesi (48dp dokunma alanı)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .semantics {
                                    contentDescription = if (isNextPrayerVibrationEnabled) {
                                        "${prayerStatus.nextPrayerName} titreşimi açık"
                                    } else {
                                        "${prayerStatus.nextPrayerName} titreşimi kapalı"
                                    }
                                }
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = ripple(bounded = false, radius = 22.dp, color = clockPrimaryColor),
                                    onClick = onToggleVibration
                                )
                                .testTag("desk_clock_vibration_toggle_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(if (isNextPrayerVibrationEnabled) soundActiveBg else soundInactiveBg)
                                    .then(
                                        if (isNextPrayerVibrationEnabled) Modifier.border(1.dp, activeBorder, CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Vibration,
                                    contentDescription = null,
                                    tint = if (isNextPrayerVibrationEnabled) clockPrimaryColor else clockPrimaryColor.copy(alpha = 0.34f),
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }
            }

            // 2. ORTA ALAN: Sağ-sol 0.dp kapsayıcı içinde kamera çentiğini kesmeyecek şekilde ölçeklenen dev saat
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
                            onClick = onToggleNormalClockMode
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    PrayerCountdownClock(
                        formattedTime = if (isNormalClockMode) formattedCurrentTime else prayerStatus.formattedRemainingTime,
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

            // 3. ALT ALAN: Eşit ve Orantılı Kenar Paylı Vakit Geçiş Bilgisi ve İlerleme Çubuğu
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 44.dp)
                    .testTag("desk_clock_bottom_bar_section")
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${prayerStatus.currentPrayerName} • ${prayerStatus.currentPrayerStartTime}",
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
                        text = "${prayerStatus.nextPrayerName} • ${prayerStatus.nextPrayerTargetTime}",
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
```

### 3.2. `app/src/main/java/com/example/ui/components/PrayerCountdownClock.kt`

```kotlin
package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class PrayerClockStyle(val id: String, val label: String) {
    STANDART("standart", "Standart"),
    KALIN_DIJITAL("kalin_dijital", "Kalın Dijital"),
    LED_7_SEGMENT("led_7_segment", "7-Segment");

    companion object {
        fun fromId(id: String): PrayerClockStyle =
            entries.firstOrNull { it.id == id } ?: LED_7_SEGMENT

        fun next(currentId: String): PrayerClockStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx + 1) % entries.size]
        }

        fun previous(currentId: String): PrayerClockStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx - 1 + entries.size) % entries.size]
        }
    }
}

@Composable
fun PrayerCountdownClock(
    formattedTime: String,
    style: PrayerClockStyle,
    fgPrimary: Color,
    textShadow: Shadow?,
    baseFontSize: TextUnit,
    swipeDirection: Int = 1,
    isExpanded: Boolean = false,
    isDeskClock: Boolean = false,
    maxClockHeight: Dp = 70.dp,
    deskClockCutoutClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = style,
        transitionSpec = {
            val dir = if (swipeDirection >= 0) 1 else -1
            (slideInVertically(animationSpec = tween(220)) { it / 2 * dir } + fadeIn(tween(180)))
                .togetherWith(slideOutVertically(animationSpec = tween(180)) { -it / 2 * dir } + fadeOut(tween(150)))
        },
        label = "prayer_clock_style_transition",
        modifier = modifier
    ) { activeStyle ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = if (isExpanded || isDeskClock) Alignment.Center else Alignment.CenterStart
        ) {
            val availableWidth = maxWidth
            val density = LocalDensity.current
            val textMeasurer = rememberTextMeasurer()

            when (activeStyle) {
                PrayerClockStyle.STANDART -> {
                    val baseStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum",
                        color = fgPrimary,
                        letterSpacing = if (isDeskClock) 2.sp else if (isExpanded) 0.5.sp else 1.sp,
                        shadow = textShadow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val resolvedFontSize = if (isDeskClock) {
                        val refSp = 120.sp
                        val safeMaxW = if (deskClockCutoutClearance > 0.dp) {
                            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceAtLeast(220.dp)
                        } else {
                            availableWidth * 0.96f
                        }
                        val maxAllowedWidthPx = with(density) { safeMaxW.toPx() }
                        val maxAllowedHeightPx = with(density) { maxClockHeight.toPx() }
                        val measured = remember(availableWidth, maxClockHeight, deskClockCutoutClearance) {
                            textMeasurer.measure(
                                text = "88:88:88",
                                style = baseStyle.copy(fontSize = refSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        val widthRatio = if (measured.size.width > 0) maxAllowedWidthPx / measured.size.width.toFloat() else 1f
                        val heightRatio = if (measured.size.height > 0) maxAllowedHeightPx / measured.size.height.toFloat() else 1f
                        val scale = minOf(widthRatio, heightRatio) * 0.98f
                        with(density) { (refSp.toPx() * scale).coerceAtLeast(32.sp.toPx()).toSp() }
                    } else if (isExpanded) {
                        val segMetrics = computeSevenSegmentMetrics(
                            availableWidth = availableWidth,
                            isExpanded = isExpanded,
                            maxHeight = maxClockHeight,
                            isDeskClock = false
                        )
                        val targetFontDp = segMetrics.digitHeight / 0.76f
                        val initialSp = with(density) { targetFontDp.toSp() }
                        val maxAllowedWidthPx = with(density) { segMetrics.totalWidth.toPx() }
                        val measured = remember(initialSp, availableWidth, maxClockHeight) {
                            textMeasurer.measure(
                                text = "88:88:88",
                                style = baseStyle.copy(fontSize = initialSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (initialSp.toPx() * ratio).toSp() }
                        } else {
                            initialSp
                        }
                    } else {
                        baseFontSize
                    }
                    Text(
                        text = formattedTime,
                        maxLines = 1,
                        softWrap = false,
                        style = baseStyle.copy(fontSize = resolvedFontSize),
                        modifier = if (isExpanded || isDeskClock) Modifier.wrapContentHeight(unbounded = true) else Modifier
                    )
                }

                PrayerClockStyle.KALIN_DIJITAL -> {
                    val baseStyle = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontFeatureSettings = "tnum",
                        color = fgPrimary,
                        letterSpacing = if (isDeskClock) 1.5.sp else 0.4.sp,
                        shadow = textShadow,
                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                    )
                    val resolvedFontSize = if (isDeskClock) {
                        val refSp = 120.sp
                        val safeMaxW = if (deskClockCutoutClearance > 0.dp) {
                            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceAtLeast(220.dp)
                        } else {
                            availableWidth * 0.96f
                        }
                        val maxAllowedWidthPx = with(density) { safeMaxW.toPx() }
                        val maxAllowedHeightPx = with(density) { maxClockHeight.toPx() }
                        val measured = remember(availableWidth, maxClockHeight, deskClockCutoutClearance) {
                            textMeasurer.measure(
                                text = "88:88:88",
                                style = baseStyle.copy(fontSize = refSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        val widthRatio = if (measured.size.width > 0) maxAllowedWidthPx / measured.size.width.toFloat() else 1f
                        val heightRatio = if (measured.size.height > 0) maxAllowedHeightPx / measured.size.height.toFloat() else 1f
                        val scale = minOf(widthRatio, heightRatio) * 0.98f
                        with(density) { (refSp.toPx() * scale).coerceAtLeast(32.sp.toPx()).toSp() }
                    } else if (isExpanded) {
                        val segMetrics = computeSevenSegmentMetrics(
                            availableWidth = availableWidth,
                            isExpanded = isExpanded,
                            maxHeight = maxClockHeight,
                            isDeskClock = false
                        )
                        val targetFontDp = segMetrics.digitHeight / 0.76f
                        val initialSp = with(density) { targetFontDp.toSp() }
                        val maxAllowedWidthPx = with(density) { segMetrics.totalWidth.toPx() }
                        val measured = remember(initialSp, availableWidth, maxClockHeight) {
                            textMeasurer.measure(
                                text = "88:88:88",
                                style = baseStyle.copy(fontSize = initialSp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                        if (measured.size.width > maxAllowedWidthPx && measured.size.width > 0) {
                            val ratio = maxAllowedWidthPx / measured.size.width.toFloat()
                            with(density) { (initialSp.toPx() * ratio).toSp() }
                        } else {
                            initialSp
                        }
                    } else {
                        when {
                            availableWidth < 165.dp -> 28.sp
                            availableWidth < 185.dp -> 31.sp
                            else -> (baseFontSize.value + 2f).coerceAtMost(36f).sp
                        }
                    }
                    Text(
                        text = formattedTime,
                        maxLines = 1,
                        softWrap = false,
                        style = baseStyle.copy(fontSize = resolvedFontSize),
                        modifier = if (isExpanded || isDeskClock) Modifier.wrapContentHeight(unbounded = true) else Modifier
                    )
                }

                PrayerClockStyle.LED_7_SEGMENT -> {
                    SevenSegmentClockDisplay(
                        formattedTime = formattedTime,
                        activeColor = fgPrimary,
                        inactiveColor = fgPrimary.copy(alpha = if (isDeskClock) 0.04f else 0.14f),
                        availableWidth = availableWidth,
                        isExpanded = isExpanded,
                        isDeskClock = isDeskClock,
                        maxHeight = maxClockHeight,
                        deskClockCutoutClearance = deskClockCutoutClearance
                    )
                }
            }
        }
    }
}

private data class SevenSegmentMetrics(
    val totalWidth: Dp,
    val digitHeight: Dp,
    val digitWidth: Dp,
    val colonWidth: Dp,
    val gap: Dp
)

private fun computeSevenSegmentMetrics(
    availableWidth: Dp,
    isExpanded: Boolean,
    maxHeight: Dp,
    isDeskClock: Boolean = false,
    deskClockCutoutClearance: Dp = 0.dp
): SevenSegmentMetrics {
    if (isDeskClock) {
        val safeTargetW = if (deskClockCutoutClearance > 0.dp) {
            (availableWidth - (deskClockCutoutClearance * 2f) - 8.dp).coerceIn(220.dp, 1400.dp)
        } else {
            (availableWidth * 0.96f).coerceIn(220.dp, 1400.dp)
        }
        val gap = (safeTargetW * 0.015f).coerceIn(5.dp, 16.dp)
        val colonWidth = (safeTargetW * 0.036f).coerceIn(8.dp, 28.dp)
        val rawDigitW = ((safeTargetW - colonWidth * 2 - gap * 7) / 6f).coerceIn(24.dp, 220.dp)
        val maxDigitH = (maxHeight - 2.dp).coerceIn(60.dp, 280.dp)
        val digitHeight = (rawDigitW * 1.72f).coerceIn(48.dp, maxDigitH)
        val digitWidth = rawDigitW.coerceAtMost(digitHeight / 1.38f)
        val totalWidth = digitWidth * 6f + colonWidth * 2f + gap * 7f
        return SevenSegmentMetrics(
            totalWidth = totalWidth,
            digitHeight = digitHeight,
            digitWidth = digitWidth,
            colonWidth = colonWidth,
            gap = gap
        )
    }
    val maxW = if (isExpanded) 330.dp else 210.dp
    val totalTargetW = (availableWidth - 4.dp).coerceIn(136.dp, maxW)
    val gap = if (isExpanded) 5.dp else 3.dp
    val colonWidth = (totalTargetW * 0.042f).coerceIn(6.dp, if (isExpanded) 13.dp else 9.dp)
    val maxDigitW = if (isExpanded) 46.dp else 28.dp
    val rawDigitW = ((totalTargetW - colonWidth * 2 - gap * 7) / 6f).coerceIn(17.dp, maxDigitW)
    val maxDigitH = if (isExpanded) (maxHeight - 6.dp).coerceIn(42.dp, 68.dp) else 46.dp
    val digitHeight = (rawDigitW * 1.72f).coerceIn(31.dp, maxDigitH)
    val digitWidth = if (isExpanded) (digitHeight / 1.72f).coerceAtMost(rawDigitW) else rawDigitW
    val totalWidth = digitWidth * 6f + colonWidth * 2f + gap * 7f
    return SevenSegmentMetrics(
        totalWidth = totalWidth,
        digitHeight = digitHeight,
        digitWidth = digitWidth,
        colonWidth = colonWidth,
        gap = gap
    )
}

@Composable
private fun SevenSegmentClockDisplay(
    formattedTime: String,
    activeColor: Color,
    inactiveColor: Color,
    availableWidth: Dp,
    isExpanded: Boolean = false,
    isDeskClock: Boolean = false,
    maxHeight: Dp = 70.dp,
    deskClockCutoutClearance: Dp = 0.dp
) {
    // Expect "HH:MM:SS" -> 6 digits + 2 colons
    val metrics = computeSevenSegmentMetrics(
        availableWidth = availableWidth,
        isExpanded = isExpanded,
        maxHeight = maxHeight,
        isDeskClock = isDeskClock,
        deskClockCutoutClearance = deskClockCutoutClearance
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(metrics.gap),
        modifier = Modifier.padding(vertical = 3.dp)
    ) {
        formattedTime.forEach { ch ->
            if (ch == ':') {
                SevenSegmentColon(
                    color = activeColor,
                    width = metrics.colonWidth,
                    height = metrics.digitHeight
                )
            } else {
                SevenSegmentDigit(
                    digit = ch,
                    activeColor = activeColor,
                    inactiveColor = inactiveColor,
                    width = metrics.digitWidth,
                    height = metrics.digitHeight
                )
            }
        }
    }
}

@Composable
private fun SevenSegmentColon(
    color: Color,
    width: Dp,
    height: Dp
) {
    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val dotSize = (size.width * 0.62f).coerceAtLeast(3.dp.toPx())
        val cx = (size.width - dotSize) / 2f
        drawRect(
            color = color,
            topLeft = Offset(cx, size.height * 0.30f - dotSize / 2f),
            size = androidx.compose.ui.geometry.Size(dotSize, dotSize)
        )
        drawRect(
            color = color,
            topLeft = Offset(cx, size.height * 0.70f - dotSize / 2f),
            size = androidx.compose.ui.geometry.Size(dotSize, dotSize)
        )
    }
}

@Composable
private fun SevenSegmentDigit(
    digit: Char,
    activeColor: Color,
    inactiveColor: Color,
    width: Dp,
    height: Dp
) {
    // Bitmask order: a(0), b(1), c(2), d(3), e(4), f(5), g(6)
    val mask = when (digit) {
        '0' -> 0b0111111
        '1' -> 0b0000110
        '2' -> 0b1011011
        '3' -> 0b1001111
        '4' -> 0b1100110
        '5' -> 0b1101101
        '6' -> 0b1111101
        '7' -> 0b0000111
        '8' -> 0b1111111
        '9' -> 0b1101111
        else -> 0
    }

    Canvas(modifier = Modifier.size(width = width, height = height)) {
        val w = size.width
        val h = size.height
        val t = minOf(w * 0.21f, h * 0.115f)
        val halfT = t / 2f
        val gap = t * 0.24f
        val midY = h / 2f

        fun horizSegment(x1: Float, x2: Float, yCenter: Float, color: Color) {
            val sx = x1 + gap
            val ex = x2 - gap
            if (ex <= sx + t) return
            val path = Path().apply {
                moveTo(sx, yCenter)
                lineTo(sx + halfT, yCenter - halfT)
                lineTo(ex - halfT, yCenter - halfT)
                lineTo(ex, yCenter)
                lineTo(ex - halfT, yCenter + halfT)
                lineTo(sx + halfT, yCenter + halfT)
                close()
            }
            drawPath(path = path, color = color)
        }

        fun vertSegment(xCenter: Float, y1: Float, y2: Float, color: Color) {
            val sy = y1 + gap
            val ey = y2 - gap
            if (ey <= sy + t) return
            val path = Path().apply {
                moveTo(xCenter, sy)
                lineTo(xCenter + halfT, sy + halfT)
                lineTo(xCenter + halfT, ey - halfT)
                lineTo(xCenter, ey)
                lineTo(xCenter - halfT, ey - halfT)
                lineTo(xCenter - halfT, sy + halfT)
                close()
            }
            drawPath(path = path, color = color)
        }

        fun segColor(bit: Int): Color = if ((mask and (1 shl bit)) != 0) activeColor else inactiveColor

        // a (top), d (bottom), g (middle)
        horizSegment(halfT, w - halfT, halfT, segColor(0))
        horizSegment(halfT, w - halfT, h - halfT, segColor(3))
        horizSegment(halfT, w - halfT, midY, segColor(6))

        // f (top-left), b (top-right), e (bottom-left), c (bottom-right)
        vertSegment(halfT, halfT, midY, segColor(5))
        vertSegment(w - halfT, halfT, midY, segColor(1))
        vertSegment(halfT, midY, h - halfT, segColor(4))
        vertSegment(w - halfT, midY, h - halfT, segColor(2))
    }
}

@Composable
fun PrayerClockMiniPreview(
    style: PrayerClockStyle,
    primaryColor: Color,
    isSelected: Boolean
) {
    val fg = if (isSelected) primaryColor else Color(0xFF1E293B)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xFFF8FAFC)),
        contentAlignment = Alignment.Center
    ) {
        when (style) {
            PrayerClockStyle.STANDART -> {
                Text(
                    text = "04:12:38",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Light,
                        fontSize = 13.sp,
                        fontFeatureSettings = "tnum",
                        color = fg
                    )
                )
            }
            PrayerClockStyle.KALIN_DIJITAL -> {
                Text(
                    text = "04:12:38",
                    style = TextStyle(
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Black,
                        fontSize = 14.sp,
                        fontFeatureSettings = "tnum",
                        color = fg
                    )
                )
            }
            PrayerClockStyle.LED_7_SEGMENT -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    "04:12".forEach { ch ->
                        if (ch == ':') {
                            SevenSegmentColon(color = fg, width = 4.dp, height = 18.dp)
                        } else {
                            SevenSegmentDigit(
                                digit = ch,
                                activeColor = fg,
                                inactiveColor = fg.copy(alpha = 0.14f),
                                width = 10.dp,
                                height = 18.dp
                            )
                        }
                    }
                }
            }
        }
    }
}
```

### 3.3. `app/src/main/java/com/example/util/BackgroundContrastAnalyzer.kt`

```kotlin
package com.example.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.lerp
import androidx.core.graphics.ColorUtils
import com.example.ui.screens.wallpaper.BackgroundPattern
import com.example.ui.screens.wallpaper.Direction3x3
import com.example.ui.screens.wallpaper.PrayerTimesDesignConfig
import com.example.ui.screens.wallpaper.ResolvedPrayerBandStyle
import com.example.ui.theme.HighlightPalette2Colors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.hypot
import kotlin.math.pow

/**
 * Temalar sayfasında yer alan Namaz Vakitleri Saat Yazı Renk Paletleri:
 * - Asil Koyu: Beyaz, Siyah, Altın Sarı, Mercan Kor, Safir Mavi, Zümrüt Yeşil (6 renk + en başta Oto düğmesi)
 * - Neon Namaz Vakitleri Yazı Paleti: HighlightPalette2Colors (7 neon renk)
 */
object PrayerTextColorPalettes {
    val asilKoyuColors: List<Pair<String, Color>> = listOf(
        "pt_dark_1" to Color(0xFFFFFFFF), // 1. Küp: Saf Beyaz
        "pt_dark_2" to Color(0xFF000000), // 2. Küp: Saf Siyah
        "pt_dark_3" to Color(0xFFF6CE3E), // 3. Küp: Altın Sarı
        "pt_dark_4" to Color(0xFFFF4E36), // 4. Küp: Mercan Kor
        "pt_dark_6" to Color(0xFF3B82F6), // 5. Küp: Asil Safir Mavi
        "pt_dark_7" to Color(0xFF10B981)  // 6. Küp: Asil Zümrüt Yeşil
    )

    val vurgu2Colors: List<Pair<String, Color>> = HighlightPalette2Colors.mapIndexed { idx, color ->
        "pt_vib_${idx + 1}" to color
    }

    fun resolveColorOrNull(colorId: String): Color? {
        if (colorId == "auto" || colorId.isBlank()) return null
        return asilKoyuColors.firstOrNull { it.first == colorId }?.second
            ?: vurgu2Colors.firstOrNull { it.first == colorId }?.second
    }

    fun colorLabel(colorId: String): String = when (colorId) {
        "pt_dark_1" -> "Saf Beyaz"
        "pt_dark_2" -> "Saf Siyah"
        "pt_dark_3" -> "Altın Sarı"
        "pt_dark_4" -> "Mercan Kor"
        "pt_dark_6" -> "Safir Mavi"
        "pt_dark_7" -> "Zümrüt Yeşil"
        "pt_vib_1" -> "Limon Sarı"
        "pt_vib_2" -> "Neon Turuncu"
        "pt_vib_3" -> "Neon Mor"
        "pt_vib_4" -> "Elektrik Fuşya"
        "pt_vib_5" -> "Parlak Pembe"
        "pt_vib_6" -> "Canlı Siyan"
        "pt_vib_7" -> "Parlak Lime"
        else -> "Otomatik"
    }

    fun deskClockPalette(isWhiteBackground: Boolean): List<Pair<String, Color>> {
        val excludedId = if (isWhiteBackground) "pt_dark_1" else "pt_dark_2"
        return (asilKoyuColors + vurgu2Colors).filterNot { it.first == excludedId }
    }

    fun stepDeskClockColor(
        currentId: String,
        step: Int,
        isWhiteBackground: Boolean
    ): String {
        val options = deskClockPalette(isWhiteBackground)
        if (options.isEmpty()) return "auto"
        val currentIdx = options.indexOfFirst { it.first == currentId }.let { idx ->
            if (idx >= 0) idx else 0
        }
        val nextIdx = ((currentIdx + step) % options.size + options.size) % options.size
        return options[nextIdx].first
    }
}

/**
 * Katmanın arka plan rengi, galeri görseli/dokusu, harmanlama modu ve ışık/karartma
 * efektlerini analiz ederek okunaklılığı en yüksek ön plan yazı/ikon renklerini belirler.
 */
data class DynamicBandForeground(
    val useLightForeground: Boolean,
    val primary: Color,
    val secondary: Color,
    val textShadow: Shadow?,
    val effectiveBackground: Color
)

object BackgroundContrastAnalyzer {
    // Maksimum 128px küçültülmüş doku önizlemeleri için bellek dostu önbellek
    private val bitmapCache = object : LruCache<String, Bitmap>(28) {}

    fun cleanFilePath(rawPath: String?): String? {
        if (rawPath.isNullOrBlank()) return null
        return if (rawPath.startsWith("file://")) rawPath.substring(7) else rawPath
    }

    fun getCachedThumbnail(cleanPath: String?): Bitmap? {
        if (cleanPath.isNullOrBlank()) return null
        return bitmapCache.get(cleanPath)
    }

    suspend fun loadOrDecodeThumbnail(cleanPath: String): Bitmap? = withContext(Dispatchers.IO) {
        bitmapCache.get(cleanPath)?.let { return@withContext it }
        val file = File(cleanPath)
        if (!file.exists() || !file.isFile) return@withContext null

        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(cleanPath, boundsOpts)
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return@withContext null

            var sampleSize = 1
            val maxDim = 128
            while ((srcW / sampleSize) > maxDim * 2 || (srcH / sampleSize) > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sampleSize
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = BitmapFactory.decodeFile(cleanPath, decodeOpts) ?: return@withContext null
            bitmapCache.put(cleanPath, decoded)
            decoded
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Bir bant diliminin ([yStartFrac]..[yEndFrac]) ekranda oluşturduğu bileşik arka plan rengini hesaplar.
     */
    fun computeEffectiveBandColor(
        bandStyle: ResolvedPrayerBandStyle,
        designConfig: PrayerTimesDesignConfig,
        thumbnail: Bitmap?,
        boxAspectRatio: Float,
        yStartFrac: Float,
        yEndFrac: Float
    ): Color {
        val base = bandStyle.color
        var effective = base

        if (thumbnail != null && !thumbnail.isRecycled && thumbnail.width > 0 && thumbnail.height > 0) {
            effective = sampleAndCompositeBitmap(
                bitmap = thumbnail,
                baseColor = base,
                isTextureEnabled = bandStyle.isTextureEnabled,
                textureOpacity = designConfig.textureOpacity,
                boxAspectRatio = boxAspectRatio.coerceAtLeast(0.15f),
                yStartFrac = yStartFrac.coerceIn(0f, 0.99f),
                yEndFrac = yEndFrac.coerceIn(0.01f, 1f)
            )
        }

        val midY = ((yStartFrac + yEndFrac) * 0.5f).coerceIn(0f, 1f)

        // Spot ışığı (BlendMode.Screen) etkisi
        if (designConfig.spotlightIntensity > 0f) {
            val cx = designConfig.lightPosition.relX
            val cy = designConfig.lightPosition.relY
            val distNorm = (hypot(0.5f - cx, midY - cy) / 1.35f).coerceIn(0f, 1f)
            val spotFalloff = when {
                distNorm <= 0.25f -> 1.0f - (distNorm / 0.25f) * 0.35f
                distNorm <= 0.55f -> 0.65f - ((distNorm - 0.25f) / 0.30f) * 0.40f
                else -> (0.25f * (1f - (distNorm - 0.55f) / 0.45f)).coerceAtLeast(0f)
            }
            val spotAlpha = (designConfig.spotlightIntensity.coerceIn(0f, 1f) * 0.70f * spotFalloff).coerceIn(0f, 0.75f)
            if (spotAlpha > 0f) {
                // BlendMode.Screen with warm white (#FFFBE8)
                val sr = 1f
                val sg = 0.984f
                val sb = 0.910f
                effective = Color(
                    red = (1f - (1f - effective.red) * (1f - sr * spotAlpha)).coerceIn(0f, 1f),
                    green = (1f - (1f - effective.green) * (1f - sg * spotAlpha)).coerceIn(0f, 1f),
                    blue = (1f - (1f - effective.blue) * (1f - sb * spotAlpha)).coerceIn(0f, 1f),
                    alpha = 1f
                )
            }
        }

        // Yönsel gölge / karartma etkisi
        if (designConfig.bottomDarkeningIntensity > 0f) {
            val gradT = when (designConfig.shadowPosition) {
                Direction3x3.BOTTOM_CENTER -> midY
                Direction3x3.TOP_CENTER -> 1f - midY
                Direction3x3.CENTER_LEFT, Direction3x3.CENTER_RIGHT -> 0.5f
                Direction3x3.BOTTOM_LEFT, Direction3x3.BOTTOM_RIGHT -> (midY + 0.5f) * 0.5f
                Direction3x3.TOP_LEFT, Direction3x3.TOP_RIGHT -> ((1f - midY) + 0.5f) * 0.5f
                Direction3x3.CENTER -> 0.45f
            }.coerceIn(0f, 1f)

            val darkWeight = if (gradT <= 0.45f) {
                (gradT / 0.45f) * 0.20f
            } else {
                0.20f + ((gradT - 0.45f) / 0.55f) * 0.80f
            }
            val darkAlpha = (designConfig.bottomDarkeningIntensity.coerceIn(0f, 1f) * 0.75f * darkWeight).coerceIn(0f, 0.85f)
            if (darkAlpha > 0f) {
                effective = Color(
                    red = (effective.red * (1f - darkAlpha)).coerceIn(0f, 1f),
                    green = (effective.green * (1f - darkAlpha)).coerceIn(0f, 1f),
                    blue = (effective.blue * (1f - darkAlpha)).coerceIn(0f, 1f),
                    alpha = 1f
                )
            }
        }

        // Arka plan deseni katkısı
        if (designConfig.backgroundPattern != BackgroundPattern.NONE && designConfig.patternOpacity > 0f) {
            val patternWeight = (designConfig.patternOpacity.coerceIn(0f, 1f) * 0.18f).coerceIn(0f, 0.35f)
            effective = lerp(effective, designConfig.patternTint, patternWeight)
        }

        return effective
    }

    private fun sampleAndCompositeBitmap(
        bitmap: Bitmap,
        baseColor: Color,
        isTextureEnabled: Boolean,
        textureOpacity: Float,
        boxAspectRatio: Float,
        yStartFrac: Float,
        yEndFrac: Float
    ): Color {
        val w = bitmap.width
        val h = bitmap.height
        val bmpRatio = w.toFloat() / h.toFloat()

        val cropW: Float
        val cropH: Float
        val cropX0: Float
        val cropY0: Float
        if (bmpRatio > boxAspectRatio) {
            cropH = 1f
            cropW = (boxAspectRatio / bmpRatio).coerceIn(0.05f, 1f)
            cropX0 = (1f - cropW) * 0.5f
            cropY0 = 0f
        } else {
            cropW = 1f
            cropH = (bmpRatio / boxAspectRatio).coerceIn(0.05f, 1f)
            cropX0 = 0f
            cropY0 = (1f - cropH) * 0.5f
        }

        val ny0 = (cropY0 + cropH * yStartFrac).coerceIn(0f, 0.99f)
        val ny1 = (cropY0 + cropH * yEndFrac).coerceIn(ny0 + 0.01f, 1f)
        val nx0 = cropX0.coerceIn(0f, 0.99f)
        val nx1 = (cropX0 + cropW).coerceIn(nx0 + 0.01f, 1f)

        val cols = 12
        val rows = 6
        var sumR = 0f
        var sumG = 0f
        var sumB = 0f
        var sumA = 0f
        var count = 0

        for (ry in 0 until rows) {
            val fy = ny0 + (ny1 - ny0) * ((ry + 0.5f) / rows)
            val py = (fy * (h - 1)).toInt().coerceIn(0, h - 1)
            for (rx in 0 until cols) {
                val fx = nx0 + (nx1 - nx0) * ((rx + 0.5f) / cols)
                val px = (fx * (w - 1)).toInt().coerceIn(0, w - 1)
                val pixel = bitmap.getPixel(px, py)
                sumA += ((pixel ushr 24) and 0xFF) / 255f
                sumR += ((pixel ushr 16) and 0xFF) / 255f
                sumG += ((pixel ushr 8) and 0xFF) / 255f
                sumB += (pixel and 0xFF) / 255f
                count++
            }
        }

        if (count == 0) return baseColor

        val avgR = (sumR / count).coerceIn(0f, 1f)
        val avgG = (sumG / count).coerceIn(0f, 1f)
        val avgB = (sumB / count).coerceIn(0f, 1f)
        val avgA = (sumA / count).coerceIn(0f, 1f)

        return if (isTextureEnabled) {
            // ColorFilter.tint(baseColor, BlendMode.Multiply) + alpha = textureOpacity
            val multR = avgR * baseColor.red
            val multG = avgG * baseColor.green
            val multB = avgB * baseColor.blue
            val blendAlpha = (textureOpacity.coerceIn(0f, 1f) * avgA).coerceIn(0f, 1f)
            Color(
                red = (baseColor.red * (1f - blendAlpha) + multR * blendAlpha).coerceIn(0f, 1f),
                green = (baseColor.green * (1f - blendAlpha) + multG * blendAlpha).coerceIn(0f, 1f),
                blue = (baseColor.blue * (1f - blendAlpha) + multB * blendAlpha).coerceIn(0f, 1f),
                alpha = 1f
            )
        } else {
            // Doğrudan görsel / doku katmanı (alfa kanalı varsa zemin rengi üzerine harmanlanır)
            Color(
                red = (baseColor.red * (1f - avgA) + avgR * avgA).coerceIn(0f, 1f),
                green = (baseColor.green * (1f - avgA) + avgG * avgA).coerceIn(0f, 1f),
                blue = (baseColor.blue * (1f - avgA) + avgB * avgA).coerceIn(0f, 1f),
                alpha = 1f
            )
        }
    }

    private fun linearizeChannel(c: Float): Float {
        return if (c <= 0.03928f) c / 12.92f else ((c + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    }

    fun wcagLuminance(color: Color): Float {
        return 0.2126f * linearizeChannel(color.red) +
            0.7152f * linearizeChannel(color.green) +
            0.0722f * linearizeChannel(color.blue)
    }

    fun contrastRatio(c1: Color, c2: Color): Float {
        val l1 = wcagLuminance(c1)
        val l2 = wcagLuminance(c2)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    fun preferLightForeground(background: Color): Boolean {
        val whiteContrast = contrastRatio(background, Color.White)
        val darkContrast = contrastRatio(background, Color(0xFF0F172A))
        return whiteContrast * 1.08f >= darkContrast
    }

    fun resolveForeground(
        effectiveBackground: Color,
        hasImage: Boolean
    ): DynamicBandForeground {
        val useLightFg = preferLightForeground(effectiveBackground)
        return if (useLightFg) {
            DynamicBandForeground(
                useLightForeground = true,
                primary = Color.White,
                secondary = Color.White.copy(alpha = 0.80f),
                textShadow = if (hasImage) {
                    Shadow(color = Color.Black.copy(alpha = 0.55f), offset = Offset(0f, 1.5f), blurRadius = 5f)
                } else null,
                effectiveBackground = effectiveBackground
            )
        } else {
            DynamicBandForeground(
                useLightForeground = false,
                primary = Color(0xFF0F172A),
                secondary = Color(0xFF334155),
                textShadow = if (hasImage) {
                    Shadow(color = Color.White.copy(alpha = 0.65f), offset = Offset(0f, 1f), blurRadius = 4f)
                } else null,
                effectiveBackground = effectiveBackground
            )
        }
    }

    /**
     * Koyu zeminlerde sağ üstten yumuşak beyaz göksel ışık + alt gölge derinliği,
     * açık zeminlerde ise sağ üstü aydınlık bırakıp sol alta ve alt kenara doğru
     * yumuşak mimari derinlik gölgesi çizen Compose efekt katmanı.
     */
    fun drawAdaptiveCardLightDepth(
        drawScope: DrawScope,
        baseBgColor: Color,
        bgAlpha: Float = 1.0f,
        lightCenterXFrac: Float = 0.84f,
        lightCenterYFrac: Float = 0.22f
    ) {
        val alphaFactor = bgAlpha.coerceIn(0f, 1f)
        if (alphaFactor <= 0.15f) return

        val lum = wcagLuminance(baseBgColor)
        val size = drawScope.size
        if (size.width <= 1f || size.height <= 1f) return
        val center = Offset(size.width * lightCenterXFrac, size.height * lightCenterYFrac)
        val maxDim = maxOf(size.width, size.height)

        if (lum < 0.36f) {
            drawScope.drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.14f * alphaFactor),
                        Color.Transparent
                    ),
                    center = center,
                    radius = maxDim * 0.62f
                )
            )
            drawScope.drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.04f * alphaFactor),
                        Color.Transparent,
                        Color.Black.copy(alpha = 0.22f * alphaFactor)
                    )
                )
            )
        } else {
            val sheenAlpha = ((0.92f - lum).coerceIn(0f, 0.56f) * 0.20f) * alphaFactor
            if (sheenAlpha > 0.01f) {
                drawScope.drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White.copy(alpha = sheenAlpha),
                            Color.Transparent
                        ),
                        center = center,
                        radius = maxDim * 0.52f
                    )
                )
            }
            val darkTone = Color(0xFF0F172A)
            drawScope.drawRect(
                brush = Brush.radialGradient(
                    0.0f to Color.Transparent,
                    0.48f to darkTone.copy(alpha = 0.045f * alphaFactor),
                    1.0f to darkTone.copy(alpha = 0.135f * alphaFactor),
                    center = center,
                    radius = maxDim * 0.86f
                )
            )
            drawScope.drawRect(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.45f to darkTone.copy(alpha = 0.015f * alphaFactor),
                    1.0f to darkTone.copy(alpha = 0.085f * alphaFactor)
                )
            )
        }
    }

    /**
     * Ana ekran widget bitmap'leri (Android Canvas) için aynı zemin parlaklığına uyarlı
     * ışık ve derinlik efektini uygular.
     */
    fun drawAdaptiveWidgetLightDepthCanvas(
        canvas: android.graphics.Canvas,
        bgRect: RectF,
        baseBgColorInt: Int,
        bgAlpha: Float,
        lightCenterXFrac: Float = 0.84f,
        lightCenterYFrac: Float = 0.24f
    ) {
        val alphaFactor = bgAlpha.coerceIn(0f, 1f)
        if (alphaFactor <= 0.15f || bgRect.width() <= 1f || bgRect.height() <= 1f) return

        val lum = ColorUtils.calculateLuminance(baseBgColorInt).toFloat()
        val cx = bgRect.left + bgRect.width() * lightCenterXFrac
        val cy = bgRect.top + bgRect.height() * lightCenterYFrac
        val maxDim = maxOf(bgRect.width(), bgRect.height())

        if (lum < 0.36f) {
            val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    (maxDim * 0.62f).coerceAtLeast(1f),
                    android.graphics.Color.argb((0.14f * alphaFactor * 255f).toInt().coerceIn(0, 255), 255, 255, 255),
                    android.graphics.Color.TRANSPARENT,
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(bgRect, glowPaint)

            val depthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    bgRect.left,
                    bgRect.top,
                    bgRect.left,
                    bgRect.bottom,
                    intArrayOf(
                        android.graphics.Color.argb((0.04f * alphaFactor * 255f).toInt().coerceIn(0, 255), 0, 0, 0),
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.argb((0.22f * alphaFactor * 255f).toInt().coerceIn(0, 255), 0, 0, 0)
                    ),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(bgRect, depthPaint)
        } else {
            val sheenAlpha = ((0.92f - lum).coerceIn(0f, 0.56f) * 0.20f) * alphaFactor
            if (sheenAlpha > 0.01f) {
                val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = RadialGradient(
                        cx,
                        cy,
                        (maxDim * 0.52f).coerceAtLeast(1f),
                        android.graphics.Color.argb((sheenAlpha * 255f).toInt().coerceIn(0, 255), 255, 255, 255),
                        android.graphics.Color.TRANSPARENT,
                        Shader.TileMode.CLAMP
                    )
                }
                canvas.drawRect(bgRect, sheenPaint)
            }

            val shadowMid = android.graphics.Color.argb((0.045f * alphaFactor * 255f).toInt().coerceIn(0, 255), 15, 23, 42)
            val shadowEdge = android.graphics.Color.argb((0.135f * alphaFactor * 255f).toInt().coerceIn(0, 255), 15, 23, 42)
            val radialShadowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = RadialGradient(
                    cx,
                    cy,
                    (maxDim * 0.86f).coerceAtLeast(1f),
                    intArrayOf(android.graphics.Color.TRANSPARENT, shadowMid, shadowEdge),
                    floatArrayOf(0f, 0.48f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(bgRect, radialShadowPaint)

            val vertMid = android.graphics.Color.argb((0.015f * alphaFactor * 255f).toInt().coerceIn(0, 255), 15, 23, 42)
            val vertBot = android.graphics.Color.argb((0.085f * alphaFactor * 255f).toInt().coerceIn(0, 255), 15, 23, 42)
            val vertPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                shader = LinearGradient(
                    bgRect.left,
                    bgRect.top,
                    bgRect.left,
                    bgRect.bottom,
                    intArrayOf(android.graphics.Color.TRANSPARENT, vertMid, vertBot),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
            canvas.drawRect(bgRect, vertPaint)
        }
    }
}

@Composable
fun rememberDynamicBandForeground(
    bandStyle: ResolvedPrayerBandStyle,
    designConfig: PrayerTimesDesignConfig,
    boxAspectRatio: Float = 0.5f,
    yStartFrac: Float = 0f,
    yEndFrac: Float = 1f,
    overrideColor: Color? = null
): DynamicBandForeground {
    val cleanPath = remember(bandStyle.imagePath) {
        BackgroundContrastAnalyzer.cleanFilePath(bandStyle.imagePath)
    }

    val thumbnail by produceState<Bitmap?>(
        initialValue = if (overrideColor == null) BackgroundContrastAnalyzer.getCachedThumbnail(cleanPath) else null,
        key1 = cleanPath,
        key2 = overrideColor == null
    ) {
        value = if (overrideColor == null && cleanPath != null) {
            BackgroundContrastAnalyzer.loadOrDecodeThumbnail(cleanPath)
        } else {
            null
        }
    }

    val hasImage = !cleanPath.isNullOrBlank()
    return remember(
        overrideColor,
        bandStyle.color,
        bandStyle.isTextureEnabled,
        hasImage,
        thumbnail,
        designConfig.textureOpacity,
        designConfig.spotlightIntensity,
        designConfig.lightPosition,
        designConfig.bottomDarkeningIntensity,
        designConfig.shadowPosition,
        designConfig.backgroundPattern,
        designConfig.patternOpacity,
        designConfig.patternTint,
        boxAspectRatio,
        yStartFrac,
        yEndFrac
    ) {
        if (overrideColor != null) {
            val isLightText = BackgroundContrastAnalyzer.wcagLuminance(overrideColor) > 0.35f
            DynamicBandForeground(
                useLightForeground = isLightText,
                primary = overrideColor,
                secondary = overrideColor.copy(alpha = 0.80f),
                textShadow = if (hasImage) {
                    if (isLightText) {
                        Shadow(color = Color.Black.copy(alpha = 0.45f), offset = Offset(0f, 1.5f), blurRadius = 5f)
                    } else {
                        Shadow(color = Color.White.copy(alpha = 0.55f), offset = Offset(0f, 1f), blurRadius = 4f)
                    }
                } else null,
                effectiveBackground = bandStyle.color
            )
        } else {
            val effectiveBg = BackgroundContrastAnalyzer.computeEffectiveBandColor(
                bandStyle = bandStyle,
                designConfig = designConfig,
                thumbnail = thumbnail,
                boxAspectRatio = boxAspectRatio,
                yStartFrac = yStartFrac,
                yEndFrac = yEndFrac
            )
            BackgroundContrastAnalyzer.resolveForeground(
                effectiveBackground = effectiveBg,
                hasImage = hasImage
            )
        }
    }
}
```

### 3.4. `app/src/main/java/com/example/ui/components/SnapSlider.kt`

```kotlin
package com.example.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Hassas ve Kolay Kaydırılabilir SnapSlider:
 * - Tüm kutu alanından dokunma ve sürüklemeleri algılar (böylece çubuk üzerinden veya tutamaçtan kaydırmak son derece kolaydır).
 * - Snap hassasiyeti ve haptik titreşim yumuşatılmıştır, takılma yapmaz.
 */
@Composable
fun SnapSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    snapPoint: Float? = (valueRange.start + valueRange.endInclusive) / 2f,
    stepTicks: List<Float> = emptyList(),
    snapThresholdRatio: Float = 0.025f,
    thumbColor: Color = MaterialTheme.colorScheme.primary,
    activeTrackColor: Color = MaterialTheme.colorScheme.primary,
    inactiveTrackColor: Color = Color(0xFFE2E8F0),
    tickColor: Color = Color(0xFF64748B),
    thumbSize: Dp = 20.dp,
    trackHeight: Dp = 6.dp
) {
    val view = LocalView.current
    val density = LocalDensity.current
    val currentOnValueChange by rememberUpdatedState(onValueChange)

    val span = (valueRange.endInclusive - valueRange.start).coerceAtLeast(0.0001f)
    val snapFraction = snapPoint?.let { ((it - valueRange.start) / span).coerceIn(0f, 1f) }

    val allSnapFractions = remember(snapPoint, stepTicks, valueRange, span) {
        val list = mutableListOf<Float>()
        snapFraction?.let { list.add(it) }
        stepTicks.forEach { tick ->
            list.add(((tick - valueRange.start) / span).coerceIn(0f, 1f))
        }
        list.distinct()
    }

    var isSnappedInCenter by remember { mutableStateOf(false) }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(32.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        val widthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val thumbRadiusPx = with(density) { (thumbSize / 2).toPx() }
        val usableWidthPx = (widthPx - 2 * thumbRadiusPx).coerceAtLeast(1f)

        val currentFraction = ((value - valueRange.start) / span).coerceIn(0f, 1f)
        val thumbOffsetPx = thumbRadiusPx + currentFraction * usableWidthPx

        fun findClosestSnap(frac: Float): Float? {
            if (allSnapFractions.isEmpty()) return null
            var closest: Float? = null
            var minDistance = Float.MAX_VALUE
            for (sf in allSnapFractions) {
                val dist = abs(frac - sf)
                if (dist <= snapThresholdRatio && dist < minDistance) {
                    minDistance = dist
                    closest = sf
                }
            }
            return closest
        }

        val effectiveThumbColor = if (enabled) thumbColor else Color(0xFFCBD5E1)
        val effectiveActiveTrackColor = if (enabled) activeTrackColor else Color(0xFFCBD5E1)

        // Tüm alandan dokunma ve sürükleme jestleri (Anında tepki ve pürüzsüz kaydırma)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (enabled) {
                        Modifier.pointerInput(usableWidthPx, span, allSnapFractions, snapThresholdRatio, valueRange) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val clampedTouchX = (down.position.x - thumbRadiusPx).coerceIn(0f, usableWidthPx)
                                var newFraction = clampedTouchX / usableWidthPx
                                val targetSnap = findClosestSnap(newFraction)
                                if (targetSnap != null) {
                                    try {
                                        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                    } catch (_: Exception) {}
                                    newFraction = targetSnap
                                }
                                currentOnValueChange(valueRange.start + newFraction * span)

                                while (true) {
                                    val event = awaitPointerEvent()
                                    val change = event.changes.firstOrNull() ?: break
                                    if (!change.pressed) break
                                    change.consume()
                                    val dragX = (change.position.x - thumbRadiusPx).coerceIn(0f, usableWidthPx)
                                    var dragFraction = dragX / usableWidthPx
                                    val dragSnap = findClosestSnap(dragFraction)
                                    if (dragSnap != null) {
                                        if (!isSnappedInCenter) {
                                            try {
                                                view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
                                            } catch (_: Exception) {}
                                            isSnappedInCenter = true
                                        }
                                        dragFraction = dragSnap
                                    } else {
                                        isSnappedInCenter = false
                                    }
                                    currentOnValueChange(valueRange.start + dragFraction * span)
                                }
                            }
                        }
                    } else Modifier
                )
        )

        // Çubuk Çizimi
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(trackHeight)
                .align(Alignment.Center)
        ) {
            val h = size.height
            val w = size.width
            val trackCorner = CornerRadius(h / 2, h / 2)

            // Pasif Arka Plan
            drawRoundRect(
                color = inactiveTrackColor,
                topLeft = Offset(0f, 0f),
                size = Size(w, h),
                cornerRadius = trackCorner
            )

            // Aktif Dolgu
            val activeWidth = (thumbOffsetPx).coerceIn(0f, w)
            drawRoundRect(
                color = effectiveActiveTrackColor,
                topLeft = Offset(0f, 0f),
                size = Size(activeWidth, h),
                cornerRadius = trackCorner
            )

            // Çentikler (Adım Çentikleri veya Orta Çentik)
            if (stepTicks.isNotEmpty()) {
                stepTicks.forEach { tickVal ->
                    val tickFrac = ((tickVal - valueRange.start) / span).coerceIn(0f, 1f)
                    val notchXPx = thumbRadiusPx + tickFrac * usableWidthPx
                    val isZeroOrMain = tickVal == 0f || tickVal == snapPoint
                    val notchWidthPx = if (isZeroOrMain) 2.5.dp.toPx() else 1.8.dp.toPx()
                    val notchHeightPx = h + 4.dp.toPx()
                    val notchTopY = -2.dp.toPx()

                    drawRoundRect(
                        color = if (currentFraction >= tickFrac) Color.White.copy(alpha = 0.9f) else tickColor.copy(alpha = 0.65f),
                        topLeft = Offset(notchXPx - notchWidthPx / 2, notchTopY),
                        size = Size(notchWidthPx, notchHeightPx),
                        cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx())
                    )
                }
            } else if (snapFraction != null) {
                val notchXPx = thumbRadiusPx + snapFraction * usableWidthPx
                val notchWidthPx = 3.dp.toPx()
                val notchHeightPx = h + 4.dp.toPx()
                val notchTopY = -2.dp.toPx()

                drawRoundRect(
                    color = if (currentFraction >= snapFraction) Color.White.copy(alpha = 0.9f) else tickColor,
                    topLeft = Offset(notchXPx - notchWidthPx / 2, notchTopY),
                    size = Size(notchWidthPx, notchHeightPx),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
            }
        }

        // Tutamaç (Thumb)
        Box(
            modifier = Modifier
                .offset { IntOffset((thumbOffsetPx - thumbRadiusPx).roundToInt(), 0) }
                .size(thumbSize)
                .align(Alignment.CenterStart)
        ) {
            Surface(
                shape = CircleShape,
                color = effectiveThumbColor,
                shadowElevation = if (enabled) 3.dp else 0.dp,
                modifier = Modifier.fillMaxSize()
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        modifier = Modifier.size(thumbSize * 0.45f)
                    ) {}
                }
            }
        }
    }
}
```

### 3.5. `app/src/main/java/com/example/util/BorderGlowRenderer.kt`

```kotlin
package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PathMeasure
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.SweepGradient
import androidx.compose.ui.graphics.toArgb
import com.example.ui.theme.getAppThemeColor
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class BorderGlowStyle(
    val id: String,
    val label: String,
    val previewPrimaryHex: String,
    val previewSecondaryHex: String
) {
    NONE("none", "Düz", "#CBD5E1", "#64748B"),
    GLASS("glass", "Cam", "#FFFFFF", "#CBD5E1"),
    GOLD("gold", "Altın", "#FFE58F", "#8C5A08"),
    SILVER("silver", "Gümüş", "#F8FAFC", "#475569"),
    BRONZE("bronze", "Bronz", "#FFD7B3", "#6B3010"),
    THEME("theme", "Tema", "#60A5FA", "#1E3A8A");

    companion object {
        fun fromId(id: String?): BorderGlowStyle {
            if (id.isNullOrBlank()) return NONE
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: NONE
        }
    }
}

object BorderGlowRenderer {

    fun resolveAppThemeColorInt(context: Context): Int {
        return try {
            val prefs = context.getSharedPreferences("esma_app_prefs", Context.MODE_PRIVATE)
            val id = prefs.getString("selectedThemeColorId", "slate") ?: "slate"
            getAppThemeColor(id).color.toArgb()
        } catch (_: Exception) {
            Color.parseColor("#2264E5")
        }
    }

    private data class GlowPalette(
        val sweepColors: IntArray,
        val sweepPositions: FloatArray,
        val linearColors: IntArray,
        val linearPositions: FloatArray,
        val auraColor: Int,
        val flareTint: Int,
        val drawStarburst: Boolean
    )

    private fun buildPalette(style: BorderGlowStyle, themeColorInt: Int): GlowPalette {
        return when (style) {
            BorderGlowStyle.GLASS -> GlowPalette(
                sweepColors = intArrayOf(
                    Color.argb(245, 255, 255, 255),
                    Color.argb(120, 226, 236, 248),
                    Color.argb(235, 255, 255, 255),
                    Color.argb(95, 203, 213, 225),
                    Color.argb(240, 255, 255, 255),
                    Color.argb(135, 241, 245, 249),
                    Color.argb(245, 255, 255, 255)
                ),
                sweepPositions = floatArrayOf(0f, 0.16f, 0.34f, 0.52f, 0.68f, 0.84f, 1f),
                linearColors = intArrayOf(
                    Color.argb(165, 226, 232, 240),
                    Color.argb(250, 255, 255, 255),
                    Color.argb(135, 203, 213, 225),
                    Color.argb(245, 255, 255, 255)
                ),
                linearPositions = floatArrayOf(0f, 0.30f, 0.65f, 1f),
                auraColor = Color.argb(95, 255, 255, 255),
                flareTint = Color.WHITE,
                drawStarburst = false
            )

            BorderGlowStyle.GOLD -> GlowPalette(
                sweepColors = intArrayOf(
                    Color.rgb(255, 247, 204), // specular highlight
                    Color.rgb(245, 208, 97),  // bright warm gold
                    Color.rgb(112, 75, 8),    // deep antique shadow
                    Color.rgb(234, 179, 8),   // rich gold mid
                    Color.rgb(79, 52, 5),     // dark bronze shadow
                    Color.rgb(253, 230, 138), // gleaming gold
                    Color.rgb(255, 247, 204)
                ),
                sweepPositions = floatArrayOf(0f, 0.14f, 0.32f, 0.50f, 0.68f, 0.85f, 1f),
                linearColors = intArrayOf(
                    Color.rgb(122, 82, 10),
                    Color.rgb(255, 245, 195),
                    Color.rgb(212, 165, 42),
                    Color.rgb(255, 248, 214),
                    Color.rgb(138, 94, 14)
                ),
                linearPositions = floatArrayOf(0f, 0.25f, 0.52f, 0.78f, 1f),
                auraColor = Color.argb(115, 250, 204, 21),
                flareTint = Color.rgb(255, 230, 128),
                drawStarburst = true
            )

            BorderGlowStyle.SILVER -> GlowPalette(
                sweepColors = intArrayOf(
                    Color.rgb(255, 255, 255),
                    Color.rgb(216, 224, 234),
                    Color.rgb(71, 85, 105),
                    Color.rgb(203, 213, 225),
                    Color.rgb(51, 65, 85),
                    Color.rgb(241, 245, 249),
                    Color.rgb(255, 255, 255)
                ),
                sweepPositions = floatArrayOf(0f, 0.15f, 0.33f, 0.52f, 0.70f, 0.86f, 1f),
                linearColors = intArrayOf(
                    Color.rgb(82, 96, 114),
                    Color.rgb(255, 255, 255),
                    Color.rgb(148, 163, 184),
                    Color.rgb(255, 255, 255),
                    Color.rgb(94, 108, 128)
                ),
                linearPositions = floatArrayOf(0f, 0.24f, 0.52f, 0.78f, 1f),
                auraColor = Color.argb(110, 226, 232, 240),
                flareTint = Color.rgb(224, 242, 254),
                drawStarburst = true
            )

            BorderGlowStyle.BRONZE -> GlowPalette(
                sweepColors = intArrayOf(
                    Color.rgb(255, 232, 212),
                    Color.rgb(229, 155, 97),
                    Color.rgb(90, 43, 14),
                    Color.rgb(212, 123, 66),
                    Color.rgb(61, 26, 6),
                    Color.rgb(244, 182, 132),
                    Color.rgb(255, 232, 212)
                ),
                sweepPositions = floatArrayOf(0f, 0.15f, 0.33f, 0.51f, 0.69f, 0.86f, 1f),
                linearColors = intArrayOf(
                    Color.rgb(98, 46, 14),
                    Color.rgb(255, 224, 194),
                    Color.rgb(204, 118, 60),
                    Color.rgb(255, 232, 208),
                    Color.rgb(108, 52, 18)
                ),
                linearPositions = floatArrayOf(0f, 0.25f, 0.52f, 0.78f, 1f),
                auraColor = Color.argb(115, 234, 144, 78),
                flareTint = Color.rgb(255, 206, 160),
                drawStarburst = true
            )

            BorderGlowStyle.THEME -> {
                val base = ensureVisibleThemeColor(themeColorInt)
                val bright = blendColors(base, Color.WHITE, 0.82f)
                val mid = blendColors(base, Color.WHITE, 0.22f)
                val deep = blendColors(base, Color.BLACK, 0.44f)
                val shadow = blendColors(base, Color.BLACK, 0.65f)
                val aura = withAlpha(blendColors(base, Color.WHITE, 0.35f), 115)
                val flare = blendColors(base, Color.WHITE, 0.68f)
                GlowPalette(
                    sweepColors = intArrayOf(bright, mid, deep, base, shadow, mid, bright),
                    sweepPositions = floatArrayOf(0f, 0.15f, 0.33f, 0.52f, 0.70f, 0.86f, 1f),
                    linearColors = intArrayOf(deep, bright, base, bright, deep),
                    linearPositions = floatArrayOf(0f, 0.24f, 0.52f, 0.78f, 1f),
                    auraColor = aura,
                    flareTint = flare,
                    drawStarburst = true
                )
            }

            BorderGlowStyle.NONE -> GlowPalette(
                sweepColors = intArrayOf(Color.WHITE, Color.WHITE),
                sweepPositions = floatArrayOf(0f, 1f),
                linearColors = intArrayOf(Color.WHITE, Color.WHITE),
                linearPositions = floatArrayOf(0f, 1f),
                auraColor = Color.TRANSPARENT,
                flareTint = Color.WHITE,
                drawStarburst = false
            )
        }
    }

    /**
     * Draws a luminous metallic/glass border + specular hotspots/starbursts around ANY closed Android Path.
     * Works identically on hardware Compose nativeCanvas and offscreen Bitmap Canvas.
     */
    fun drawGlowClosedPathCanvas(
        canvas: Canvas,
        path: Path,
        bounds: RectF,
        style: BorderGlowStyle,
        strokeWidthPx: Float,
        themeColorInt: Int,
        fallbackColorInt: Int = Color.WHITE,
        alphaMultiplier: Float = 1f,
        density: Float = 2f
    ) {
        if (strokeWidthPx <= 0.1f || bounds.width() <= 1f || bounds.height() <= 1f) return
        val clampedAlpha = alphaMultiplier.coerceIn(0f, 1f)
        if (clampedAlpha <= 0.01f) return

        if (style == BorderGlowStyle.NONE) {
            val plainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fallbackColorInt, clampedAlpha)
                this.style = Paint.Style.STROKE
                strokeWidth = strokeWidthPx
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(path, plainPaint)
            return
        }

        val palette = buildPalette(style, themeColorInt)

        // 1. Soft Ambient Outer Halo (2 concentric feathered strokes)
        val auraPaintWide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx * 2.8f + (2f * density)
            strokeJoin = Paint.Join.ROUND
            color = applyAlpha(palette.auraColor, 0.34f * clampedAlpha)
        }
        canvas.drawPath(path, auraPaintWide)

        val auraPaintInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx * 1.65f + (0.8f * density)
            strokeJoin = Paint.Join.ROUND
            color = applyAlpha(palette.auraColor, 0.58f * clampedAlpha)
        }
        canvas.drawPath(path, auraPaintInner)

        // 2. Main Metallic / Glass SweepGradient Stroke
        val sweep = SweepGradient(
            bounds.centerX(),
            bounds.centerY(),
            palette.sweepColors,
            palette.sweepPositions
        )
        val shaderMatrix = Matrix().apply {
            postRotate(-38f, bounds.centerX(), bounds.centerY())
        }
        sweep.setLocalMatrix(shaderMatrix)

        val metallicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            strokeJoin = Paint.Join.ROUND
            shader = sweep
            alpha = (clampedAlpha * 255f).toInt().coerceIn(0, 255)
        }
        canvas.drawPath(path, metallicPaint)

        // 3. Crisp Inner Specular Rim Line
        val innerHighlightW = (strokeWidthPx * 0.34f).coerceIn(0.6f * density, 1.5f * density)
        val innerHighlight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = innerHighlightW
            strokeJoin = Paint.Join.ROUND
            shader = LinearGradient(
                bounds.left, bounds.top, bounds.right, bounds.bottom,
                intArrayOf(
                    Color.argb((175 * clampedAlpha).toInt(), 255, 255, 255),
                    Color.argb((30 * clampedAlpha).toInt(), 255, 255, 255),
                    Color.argb((150 * clampedAlpha).toInt(), 255, 255, 255)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, innerHighlight)

        // 4. Perimeter Glints & Starburst Flares using PathMeasure direction sampling
        val flareBaseRadius = (strokeWidthPx * 3.6f + 7f * density).coerceIn(9f * density, 22f * density)
        val anchors = findPerimeterAnchors(path, bounds)

        when (style) {
            BorderGlowStyle.GLASS -> {
                // Reference Image 1 style: top-left bright glint + lower-left glint + subtle top-right glint
                drawEdgeGlint(canvas, anchors.topLeftEdge.first, anchors.topLeftEdge.second, flareBaseRadius * 0.95f, Color.WHITE, clampedAlpha * 0.95f)
                drawEdgeGlint(canvas, anchors.lowerLeftEdge.first, anchors.lowerLeftEdge.second, flareBaseRadius * 0.85f, Color.WHITE, clampedAlpha * 0.85f)
                drawEdgeGlint(canvas, anchors.bottomRightCorner.first, anchors.bottomRightCorner.second, flareBaseRadius * 0.72f, Color.WHITE, clampedAlpha * 0.65f)
            }
            BorderGlowStyle.GOLD -> {
                // Reference Image 2 & 3 style: top-left-center bright hotspot + opposing bottom-right hotspot + crisp top-right starburst flare
                drawEdgeGlint(canvas, anchors.topLeftEdge.first, anchors.topLeftEdge.second, flareBaseRadius * 1.05f, palette.flareTint, clampedAlpha)
                drawEdgeGlint(canvas, anchors.bottomRightCorner.first, anchors.bottomRightCorner.second, flareBaseRadius * 0.90f, palette.flareTint, clampedAlpha * 0.92f)
                drawStarburstFlare(canvas, anchors.topRightCorner.first, anchors.topRightCorner.second, flareBaseRadius * 1.10f, palette.flareTint, clampedAlpha)
            }
            BorderGlowStyle.SILVER, BorderGlowStyle.BRONZE, BorderGlowStyle.THEME -> {
                // Reference Image 3 style: prominent top-right starburst flare + secondary bottom-left/top-left rim glow
                drawStarburstFlare(canvas, anchors.topRightCorner.first, anchors.topRightCorner.second, flareBaseRadius * 1.15f, palette.flareTint, clampedAlpha)
                drawEdgeGlint(canvas, anchors.lowerLeftEdge.first, anchors.lowerLeftEdge.second, flareBaseRadius * 0.92f, palette.flareTint, clampedAlpha * 0.90f)
                drawEdgeGlint(canvas, anchors.topLeftEdge.first, anchors.topLeftEdge.second, flareBaseRadius * 0.68f, Color.WHITE, clampedAlpha * 0.65f)
            }
            BorderGlowStyle.NONE -> Unit
        }
    }

    /**
     * Draws a luminous metallic/glass edge for open divider paths (e.g., Card Creator Notch / Çentik).
     */
    fun drawGlowOpenEdgeCanvas(
        canvas: Canvas,
        path: Path,
        bounds: RectF,
        style: BorderGlowStyle,
        strokeWidthPx: Float,
        themeColorInt: Int,
        fallbackColorInt: Int = Color.WHITE,
        contrastColorInt: Int? = null,
        alphaMultiplier: Float = 1f,
        density: Float = 2f
    ) {
        if (strokeWidthPx <= 0.1f) return
        val clampedAlpha = alphaMultiplier.coerceIn(0f, 1f)
        if (clampedAlpha <= 0.01f) return

        if (contrastColorInt != null && style == BorderGlowStyle.NONE) {
            val contrastPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = contrastColorInt
                this.style = Paint.Style.STROKE
                strokeWidth = strokeWidthPx + 1.5f * density
                strokeCap = Paint.Cap.BUTT
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(path, contrastPaint)
        }

        if (style == BorderGlowStyle.NONE) {
            val plainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = applyAlpha(fallbackColorInt, clampedAlpha)
                this.style = Paint.Style.STROKE
                strokeWidth = strokeWidthPx
                strokeCap = Paint.Cap.BUTT
                strokeJoin = Paint.Join.ROUND
            }
            canvas.drawPath(path, plainPaint)
            return
        }

        val palette = buildPalette(style, themeColorInt)

        // 1. Subtle backing aura along the notch arc
        val auraPaintWide = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx * 2.8f + 2f * density
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = applyAlpha(palette.auraColor, 0.30f * clampedAlpha)
        }
        canvas.drawPath(path, auraPaintWide)

        val auraPaintInner = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx * 1.6f + 0.8f * density
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            color = applyAlpha(palette.auraColor, 0.54f * clampedAlpha)
        }
        canvas.drawPath(path, auraPaintInner)

        // 2. Brushed Metallic LinearGradient along span
        val safeRight = if (bounds.width() < 4f) bounds.left + 40f else bounds.right
        val safeBottom = if (bounds.height() < 4f) bounds.top + 40f else bounds.bottom
        val grad = LinearGradient(
            bounds.left, bounds.top, safeRight, safeBottom,
            palette.linearColors,
            palette.linearPositions,
            Shader.TileMode.CLAMP
        )

        val edgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = strokeWidthPx
            strokeCap = Paint.Cap.BUTT
            strokeJoin = Paint.Join.ROUND
            shader = grad
            alpha = (clampedAlpha * 255f).toInt().coerceIn(0, 255)
        }
        canvas.drawPath(path, edgePaint)

        // 3. Sharp white highlight center streak
        val streakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.STROKE
            strokeWidth = (strokeWidthPx * 0.35f).coerceIn(0.6f * density, 1.4f * density)
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            shader = LinearGradient(
                bounds.left, bounds.top, safeRight, safeBottom,
                intArrayOf(
                    Color.argb(0, 255, 255, 255),
                    Color.argb((190 * clampedAlpha).toInt(), 255, 255, 255),
                    Color.argb((60 * clampedAlpha).toInt(), 255, 255, 255),
                    Color.argb((180 * clampedAlpha).toInt(), 255, 255, 255),
                    Color.argb(0, 255, 255, 255)
                ),
                floatArrayOf(0f, 0.25f, 0.52f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawPath(path, streakPaint)

        // 4. Glint & flare along the notch path at 26% and 78%
        val pm = PathMeasure(path, false)
        val totalLen = pm.length
        if (totalLen > 4f) {
            val pos1 = FloatArray(2)
            val pos2 = FloatArray(2)
            pm.getPosTan(totalLen * 0.26f, pos1, null)
            pm.getPosTan(totalLen * 0.78f, pos2, null)
            val flareR = (strokeWidthPx * 3.8f + 7f * density).coerceIn(9f * density, 20f * density)

            drawEdgeGlint(canvas, pos1[0], pos1[1], flareR * 0.90f, palette.flareTint, clampedAlpha * 0.92f)
            if (palette.drawStarburst) {
                drawStarburstFlare(canvas, pos2[0], pos2[1], flareR * 1.05f, palette.flareTint, clampedAlpha)
            } else {
                drawEdgeGlint(canvas, pos2[0], pos2[1], flareR * 0.85f, Color.WHITE, clampedAlpha * 0.88f)
            }
        }
    }

    private data class PerimeterAnchors(
        val topLeftEdge: Pair<Float, Float>,
        val topRightCorner: Pair<Float, Float>,
        val bottomRightCorner: Pair<Float, Float>,
        val lowerLeftEdge: Pair<Float, Float>
    )

    private fun findPerimeterAnchors(path: Path, bounds: RectF): PerimeterAnchors {
        val pm = PathMeasure(path, false)
        val len = pm.length
        val cx = bounds.centerX()
        val cy = bounds.centerY()
        val halfW = (bounds.width() / 2f).coerceAtLeast(1f)
        val halfH = (bounds.height() / 2f).coerceAtLeast(1f)

        if (len <= 2f) {
            return PerimeterAnchors(
                topLeftEdge = bounds.left + bounds.width() * 0.28f to bounds.top,
                topRightCorner = bounds.right to bounds.top,
                bottomRightCorner = bounds.right to bounds.bottom,
                lowerLeftEdge = bounds.left to bounds.top + bounds.height() * 0.74f
            )
        }

        // Sample path points
        val samples = 72
        val ptsX = FloatArray(samples)
        val ptsY = FloatArray(samples)
        val tmp = FloatArray(2)
        for (i in 0 until samples) {
            val d = (i.toFloat() / samples) * len
            pm.getPosTan(d, tmp, null)
            ptsX[i] = tmp[0]
            ptsY[i] = tmp[1]
        }

        fun bestForAngle(deg: Double): Pair<Float, Float> {
            val rad = deg * PI / 180.0
            val dx = cos(rad).toFloat()
            val dy = sin(rad).toFloat()
            var bestIdx = 0
            var bestDot = -Float.MAX_VALUE
            for (i in 0 until samples) {
                val nx = (ptsX[i] - cx) / halfW
                val ny = (ptsY[i] - cy) / halfH
                val dot = nx * dx + ny * dy
                if (dot > bestDot) {
                    bestDot = dot
                    bestIdx = i
                }
            }
            return ptsX[bestIdx] to ptsY[bestIdx]
        }

        return PerimeterAnchors(
            topLeftEdge = bestForAngle(-116.0),
            topRightCorner = bestForAngle(-42.0),
            bottomRightCorner = bestForAngle(44.0),
            lowerLeftEdge = bestForAngle(152.0)
        )
    }

    private fun drawEdgeGlint(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        tintColor: Int,
        alpha: Float
    ) {
        if (radius <= 1f || alpha <= 0.02f) return
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.argb((240 * alpha).toInt().coerceIn(0, 255), 255, 255, 255),
                    applyAlpha(tintColor, 0.58f * alpha),
                    applyAlpha(tintColor, 0.16f * alpha),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.24f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, glowPaint)
    }

    private fun drawStarburstFlare(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        radius: Float,
        tintColor: Int,
        alpha: Float
    ) {
        if (radius <= 1f || alpha <= 0.02f) return

        // 1. Soft radial bloom halo
        val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, radius,
                intArrayOf(
                    Color.argb((250 * alpha).toInt().coerceIn(0, 255), 255, 255, 255),
                    applyAlpha(tintColor, 0.65f * alpha),
                    applyAlpha(tintColor, 0.18f * alpha),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.22f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, radius, haloPaint)

        // 2. Primary 4-point crisp tapered starburst rays (tilted ~20 deg for lens sheen)
        val starPath = createFourPointStarPath(
            cx = cx,
            cy = cy,
            rayLength = radius * 1.15f,
            waist = radius * 0.09f,
            rotationDeg = 22f
        )
        val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((242 * alpha).toInt().coerceIn(0, 255), 255, 255, 255)
            style = Paint.Style.FILL
        }
        canvas.drawPath(starPath, starPaint)

        // 3. Secondary subtle orthogonal shimmer rays
        val secondaryPath = createFourPointStarPath(
            cx = cx,
            cy = cy,
            rayLength = radius * 0.68f,
            waist = radius * 0.06f,
            rotationDeg = 67f
        )
        val secondaryPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = applyAlpha(tintColor, 0.65f * alpha)
            style = Paint.Style.FILL
        }
        canvas.drawPath(secondaryPath, secondaryPaint)

        // 4. Crisp pinhole core
        val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((255 * alpha).toInt().coerceIn(0, 255), 255, 255, 255)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, cy, max(1.2f, radius * 0.14f), corePaint)
    }

    private fun createFourPointStarPath(
        cx: Float,
        cy: Float,
        rayLength: Float,
        waist: Float,
        rotationDeg: Float
    ): Path {
        val path = Path()
        val rotRad = rotationDeg * PI / 180.0
        val cosR = cos(rotRad).toFloat()
        val sinR = sin(rotRad).toFloat()

        fun rotX(x: Float, y: Float) = cx + (x * cosR - y * sinR)
        fun rotY(x: Float, y: Float) = cy + (x * sinR + y * cosR)

        path.moveTo(rotX(0f, -rayLength), rotY(0f, -rayLength))
        path.lineTo(rotX(waist, -waist), rotY(waist, -waist))
        path.lineTo(rotX(rayLength, 0f), rotY(rayLength, 0f))
        path.lineTo(rotX(waist, waist), rotY(waist, waist))
        path.lineTo(rotX(0f, rayLength), rotY(0f, rayLength))
        path.lineTo(rotX(-waist, waist), rotY(-waist, waist))
        path.lineTo(rotX(-rayLength, 0f), rotY(-rayLength, 0f))
        path.lineTo(rotX(-waist, -waist), rotY(-waist, -waist))
        path.close()
        return path
    }

    private fun ensureVisibleThemeColor(colorInt: Int): Int {
        val hsv = FloatArray(3)
        Color.colorToHSV(colorInt, hsv)
        if (hsv[2] < 0.45f) {
            hsv[2] = 0.62f
        }
        if (hsv[1] < 0.15f) {
            // Very desaturated slate -> lift slightly into cool steel blue-slate highlight
            hsv[1] = 0.25f
        }
        return Color.HSVToColor(hsv)
    }

    private fun blendColors(c1: Int, c2: Int, ratio: Float): Int {
        val r = ratio.coerceIn(0f, 1f)
        val inv = 1f - r
        val a = (Color.alpha(c1) * inv + Color.alpha(c2) * r).toInt().coerceIn(0, 255)
        val red = (Color.red(c1) * inv + Color.red(c2) * r).toInt().coerceIn(0, 255)
        val green = (Color.green(c1) * inv + Color.green(c2) * r).toInt().coerceIn(0, 255)
        val blue = (Color.blue(c1) * inv + Color.blue(c2) * r).toInt().coerceIn(0, 255)
        return Color.argb(a, red, green, blue)
    }

    private fun applyAlpha(colorInt: Int, factor: Float): Int {
        val a = (Color.alpha(colorInt) * factor.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        return Color.argb(a, Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
    }

    private fun withAlpha(colorInt: Int, alpha: Int): Int {
        return Color.argb(alpha.coerceIn(0, 255), Color.red(colorInt), Color.green(colorInt), Color.blue(colorInt))
    }

    fun buildClosedShapePath(
        bounds: RectF,
        cornerRadiusPx: Float = 0f,
        isCircle: Boolean = false,
        isShield: Boolean = false
    ): Path {
        val path = Path()
        when {
            isCircle -> path.addOval(bounds, Path.Direction.CW)
            isShield -> {
                val w = bounds.width()
                val h = bounds.height()
                val l = bounds.left
                val t = bounds.top
                val r = bounds.right
                val b = bounds.bottom
                path.moveTo(l + w / 2f, t)
                path.lineTo(r, t + h * 0.14f)
                path.lineTo(r, t + h * 0.56f)
                path.cubicTo(r, t + h * 0.84f, l + w / 2f, b, l + w / 2f, b)
                path.cubicTo(l + w / 2f, b, l, t + h * 0.84f, l, t + h * 0.56f)
                path.lineTo(l, t + h * 0.14f)
                path.close()
            }
            cornerRadiusPx > 0.5f -> {
                val clampedR = min(cornerRadiusPx, min(bounds.width(), bounds.height()) / 2f)
                path.addRoundRect(bounds, clampedR, clampedR, Path.Direction.CW)
            }
            else -> path.addRect(bounds, Path.Direction.CW)
        }
        return path
    }
}
```

### 3.6. `app/src/main/java/com/example/ui/components/BorderGlowSelector.kt`

```kotlin
package com.example.ui.components

import android.graphics.Path
import android.graphics.RectF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PureWhite
import com.example.ui.theme.VarelaFontFamily
import com.example.util.BorderGlowRenderer
import com.example.util.BorderGlowStyle

fun outlineToAndroidPath(outline: Outline): Path {
    return when (outline) {
        is Outline.Generic -> outline.path.asAndroidPath()
        is Outline.Rounded -> androidx.compose.ui.graphics.Path().apply {
            addRoundRect(outline.roundRect)
        }.asAndroidPath()
        is Outline.Rectangle -> Path().apply {
            addRect(outline.rect.left, outline.rect.top, outline.rect.right, outline.rect.bottom, Path.Direction.CW)
        }
    }
}

fun DrawScope.drawComposeClosedBorderGlow(
    shape: Shape,
    style: BorderGlowStyle,
    strokeWidthPx: Float,
    themeColorInt: Int,
    fallbackColorInt: Int,
    alphaMultiplier: Float = 1f,
    insetHalfStroke: Boolean = false
) {
    if (strokeWidthPx <= 0.1f || size.width <= 1f || size.height <= 1f) return
    val outline = shape.createOutline(size, layoutDirection, this)
    val path = outlineToAndroidPath(outline)
    val halfInset = if (insetHalfStroke) strokeWidthPx / 2f else 0f
    val bounds = RectF(
        halfInset,
        halfInset,
        (size.width - halfInset).coerceAtLeast(halfInset + 1f),
        (size.height - halfInset).coerceAtLeast(halfInset + 1f)
    )
    drawIntoCanvas { composeCanvas ->
        BorderGlowRenderer.drawGlowClosedPathCanvas(
            canvas = composeCanvas.nativeCanvas,
            path = path,
            bounds = bounds,
            style = style,
            strokeWidthPx = strokeWidthPx,
            themeColorInt = themeColorInt,
            fallbackColorInt = fallbackColorInt,
            alphaMultiplier = alphaMultiplier,
            density = density
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BorderGlowSelectorRow(
    selectedStyle: BorderGlowStyle,
    themeColor: Color,
    onSelect: (BorderGlowStyle) -> Unit,
    testTagPrefix: String,
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val styles = BorderGlowStyle.entries

    if (compact) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            styles.forEach { style ->
                val isSelected = selectedStyle == style
                val swatchColors = resolveGlowSwatchColors(style, themeColor)
                Surface(
                    onClick = { onSelect(style) },
                    shape = RoundedCornerShape(7.dp),
                    color = if (isSelected) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                    border = BorderStroke(
                        width = if (isSelected) 1.2.dp else 1.dp,
                        color = if (isSelected) themeColor else Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .height(30.dp)
                        .testTag("${testTagPrefix}_glow_${style.id}")
                        .semantics { contentDescription = "Kenar parlaması: ${style.label}" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(swatchColors))
                                .border(
                                    0.7.dp,
                                    if (style == BorderGlowStyle.GLASS) Color(0xFF94A3B8) else Color.White.copy(alpha = 0.7f),
                                    CircleShape
                                )
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = style.label,
                            fontFamily = VarelaFontFamily,
                            fontSize = 10.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) PureWhite else Color(0xFF334155),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    } else {
        FlowRow(
            modifier = modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            styles.forEach { style ->
                val isSelected = selectedStyle == style
                val swatchColors = resolveGlowSwatchColors(style, themeColor)
                val chipShape = RoundedCornerShape(8.dp)
                Row(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 84.dp, minHeight = 44.dp)
                        .clip(chipShape)
                        .background(if (isSelected) themeColor else PureWhite)
                        .border(
                            BorderStroke(1.dp, if (isSelected) themeColor else Color(0xFFE2E8F0)),
                            shape = chipShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else themeColor),
                            onClick = { onSelect(style) }
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("${testTagPrefix}_glow_${style.id}")
                        .semantics { contentDescription = "Çerçeve parlaması: ${style.label}" },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .then(
                                if (style != BorderGlowStyle.NONE) {
                                    Modifier.shadow(2.dp, CircleShape)
                                } else Modifier
                            )
                            .clip(CircleShape)
                            .background(Brush.linearGradient(swatchColors))
                            .border(
                                1.dp,
                                if (style == BorderGlowStyle.GLASS) Color(0xFFCBD5E1) else Color.White.copy(alpha = 0.75f),
                                CircleShape
                            )
                    )
                    Spacer(modifier = Modifier.width(7.dp))
                    Text(
                        text = style.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.Default,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else OnSurfaceLight
                    )
                }
            }
        }
    }
}

private fun resolveGlowSwatchColors(style: BorderGlowStyle, themeColor: Color): List<Color> {
    return when (style) {
        BorderGlowStyle.THEME -> {
            val baseInt = themeColor.toArgb()
            val hsv = FloatArray(3)
            android.graphics.Color.colorToHSV(baseInt, hsv)
            val lighter = Color(android.graphics.Color.HSVToColor(floatArrayOf(hsv[0], (hsv[1] * 0.45f), 1f)))
            listOf(lighter, themeColor)
        }
        else -> listOf(
            Color(android.graphics.Color.parseColor(style.previewPrimaryHex)),
            Color(android.graphics.Color.parseColor(style.previewSecondaryHex))
        )
    }
}
```

### 3.7. `app/src/main/java/com/example/ui/theme/StudioPalettes.kt`

```kotlin
package com.example.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.ui.draw.shadow

data class StudioPalette(
    val id: Int,
    val name: String,
    val colors: List<Color>
)

object StudioPalettes {
    // Palet 1: Klasik Stüdyo Seti (20 Ayırt Edilebilir Net Renk)
    val Palette1 = StudioPalette(
        id = 1,
        name = "Klasik",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFFFFFFF), // Saf Beyaz
            Color(0xFF000000), // Saf Siyah
            Color(0xFF008751), // Zümrüt Yeşil (Amed Yeşili)
            Color(0xFFD32F2F), // Bayrak Kırmızısı
            Color(0xFFFFD700), // Sarı
            Color(0xFF0F172A), // Lacivert
            Color(0xFF1E293B), // Antrasit
            Color(0xFF64748B), // Koyu Gri
            Color(0xFFD2D6D7), // Açık Gri
            Color(0xFF0284C7), // Mavi
            // Row 2 (10 Colors - Son 3'ü Şeffaf/Buzlu Cam Seçenekleri)
            Color(0xFF38BDF8), // Açık Mavi
            Color(0xFF06B6D4), // Siyan
            Color(0xFF10B981), // Zümrüt
            Color(0xFF84CC16), // Limon
            Color(0xFFEAB308), // Altın Sarı
            Color(0xFFF97316), // Turuncu
            Color(0xFFEF4444), // Kırmızı
            Color(0x00FFFFFF), // Tam Cam (%100 Şeffaf)
            Color(0x0DFFFFFF), // Ultra İnce Cam (%95 Şeffaf)
            Color(0x40FFFFFF)  // Buzlu Cam (%75 Şeffaf)
        )
    )

    // Palet 2: Canlı Kapak & Lazer Vurgu Serisi (20 Normal Özgün Renk)
    val Palette2 = StudioPalette(
        id = 2,
        name = "Canlı & Vurgu",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF0A192F), // Koyu Okyanus Lacivert
            Color(0xFF59057B), // Derin Mor
            Color(0xFFAB0E86), // Orkide Magenta
            Color(0xFFBB2253), // Koyu Vişne
            Color(0xFFE63946), // Parlak Kırmızı
            Color(0xFFE01171), // Canlı Fuşya
            Color(0xFFFF007F), // Sıcak Elektrik Pembe
            Color(0xFF008751), // Amed Yeşili
            Color(0xFFD32F2F), // Amed Kırmızısı
            Color(0xFFFFD500), // Canlı Güneş Sarı
            // Row 2 (10 Colors)
            Color(0xFFD4AF37), // Şampanya Altın
            Color(0xFFFFB300), // Kehribar Sarı
            Color(0xFFE5B869), // Varak Altın
            Color(0xFFC4F226), // Lazer Tenis Yeşili
            Color(0xFF00E5FF), // Elektrik Siyan
            Color(0xFF0077B6), // Safir Mavi
            Color(0xFF8B5CF6), // Elektrik Mor
            Color(0xFFFF2A85), // Neon Fuşya
            Color(0xFFFF4E36), // Mercan Kor
            Color(0xFFFF6D00)  // Enerjik Neon Turuncu
        )
    )

    // Palet 3: Sıcak Tonlar, Doğa, Pastel & Gül Kurusu (20 Normal Özgün Renk)
    val Palette3 = StudioPalette(
        id = 3,
        name = "Pastel & Doğa",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFE65100), // Sıcak Yanık Turuncu
            Color(0xFFE9C46A), // Pastel Hardal
            Color(0xFFB85042), // Sıcak Terracotta
            Color(0xFF7986CB), // Yumuşak Lavanta İndigo
            Color(0xFFBA68C8), // Pastel Lavanta Mor
            Color(0xFFFF8A80), // Pastel Mercan Pembe
            Color(0xFFFFD180), // Pastel Şeftali
            Color(0xFF6D597A), // Mürdüm Lavanta
            Color(0xFF8B9D83), // Adaçayı Yeşili
            Color(0xFFB5C99A), // Açık Zeytin Yeşili
            // Row 2 (10 Colors)
            Color(0xFF8B3A6C), // Gül Kurusu
            Color(0xFFC77D9E), // Pembe Kuvars
            Color(0xFF5D7A9E), // Dumanlı Mavi
            Color(0xFF8BA4BE), // Açık Gökyüzü Mavi
            Color(0xFF78909C), // Nötr Mineral Gri
            Color(0xFFC86432), // Kiremit Turuncu
            Color(0xFFE8985E), // Çöl Kumu
            Color(0xFF795548), // Sıcak Karamel
            Color(0xFFA1887F), // Sütlü Kahve
            Color(0xFFD7CCC8)  // Latte
        )
    )

    // Palet 4: Açık Zemin, Krem, Nötr & Pastel Tonları (20 Normal Özgün Renk)
    val Palette4 = StudioPalette(
        id = 4,
        name = "Açık & Zemin",
        colors = listOf(
            // Row 1 (10 Distinct Light & Pastel Colors)
            Color(0xFFFFFFFF), // Saf Beyaz
            Color(0xFFF5E6CA), // Sıcak Krem Bej
            Color(0xFFBAE6FD), // Açık Buzul Mavisi
            Color(0xFFA7F3D0), // Taze Nane Yeşili
            Color(0xFFFECDD3), // Tatlı Şeftali Pembesi
            Color(0xFFFDE68A), // Pastel Sıcak Sarı
            Color(0xFFDDD6FE), // Pastel Lavanta Mor
            Color(0xFFC7D2FE), // Soft İndigo Mavisi
            Color(0xFFCBD5E1), // Platin Duman Grisi
            Color(0xFFD9F99D), // Açık Fıstık Yeşili
            // Row 2 (10 Colors)
            Color(0xFF14B8A6), // Canlı Deniz Yeşili
            Color(0xFF0284C7), // Canlı Gök Mavi
            Color(0xFFEAB308), // Parlak Güneş Sarı
            Color(0xFFF43F5E), // Canlı Gül Kırmızı
            Color(0xFFA855F7), // Parlak Mor Vurgu
            Color(0xFFFB923C), // Canlı Mercan Turuncu
            Color(0xFF22C55E), // Taze Bahar Yeşili
            Color(0xFFD6DFE8), // Buzul Beyazı
            Color(0xFFE0FAFF), // Kutup Beyazı
            Color(0xFFF3E5F5)  // Pastel Krem
        )
    )

    // Palet 5: Metal, Antrasit & Bordo Serisi (20 Normal Özgün Renk)
    val Palette5 = StudioPalette(
        id = 5,
        name = "Metal & Antrasit",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF121212), // Karbon Siyah
            Color(0xFF1E293B), // Koyu Antrasit Lacivert
            Color(0xFF334155), // Titanyum Gri
            Color(0xFF475569), // Çelik Metali
            Color(0xFF64748B), // Dumanlı Antrasit
            Color(0xFF94A3B8), // Gümüş Platin
            Color(0xFF1E1B4B), // Gece İndigosu
            Color(0xFF311B92), // Derin Safir Mor
            Color(0xFF0F172A), // Gece Mavisi Siyah
            Color(0xFF1E3A8A), // Klasik Navy Mavi
            // Row 2 (10 Colors)
            Color(0xFF4C0519), // Koyu Vişne Bordo
            Color(0xFF881337), // Derin Bordo
            Color(0xFFBE123C), // Canlı Bordo Kırmızı
            Color(0xFF064E3B), // Koyu Zümrüt Petrol
            Color(0xFF047857), // Oksit Petrol Yeşili
            Color(0xFF155E75), // Derin Prusya Mavi
            Color(0xFF0E7490), // Okyanus Çeliği
            Color(0xFF232B32), // Titanyum Çelik
            Color(0xFF343B42), // Gunmetal Tabanca Metali
            Color(0xFF1B1D22)  // Derin Karbon Platin
        )
    )

    // Palet 6: Vurgu & Neon Serisi (20 Normal Özgün Renk)
    val Palette6 = StudioPalette(
        id = 6,
        name = "Vurgu & Neon",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFFFDFF00), // Lemon Glacier Lazer Sarı
            Color(0xFFFF5F00), // Neon Turuncu
            Color(0xFFB026FF), // Neon Mor
            Color(0xFFFF3CAC), // Elektrik Fuşya
            Color(0xFFFF0055), // Hot Magenta Pembe
            Color(0xFF00E5FF), // Canlı Siyan
            Color(0xFFA8FF35), // Parlak Lime Yeşili
            Color(0xFFF44336), // Canlı Kırmızı
            Color(0xFFFFC107), // Vivid Kehribar
            Color(0xFF00897B), // Derin Turkuaz Yeşili
            // Row 2 (10 Colors)
            Color(0xFFFF9800), // Canlı Sıcak Turuncu
            Color(0xFF4CAF50), // Canlı Çim Yeşili
            Color(0xFF6574C4), // İndigo Mavi
            Color(0xFFE91E63), // Canlı Pembe
            Color(0xFFFFE500), // Elektrik Sarı
            Color(0xFF00E676), // Parlak Neon Yeşil
            Color(0xFF7C4DFF), // Derin Mor
            Color(0xFFFF1744), // Lazer Kırmızı
            Color(0xFF18FFFF), // Lazer Siyan
            Color(0xFFFFC400)  // Kehribar Sarı
        )
    )

    // Palet 7: Hazır Palet Sosyal & Özel Tonlar (20 Normal Özgün Renk)
    val Palette7 = StudioPalette(
        id = 7,
        name = "Sosyal & Özel",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF075E55), // WhatsApp Koyu Zümrüt
            Color(0xFF26D367), // WhatsApp Canlı Yeşil
            Color(0xFF128C7F), // WhatsApp Teal Yeşil
            Color(0xFFECE5DD), // İpek Krem Zemin
            Color(0xFF742092), // Derin Viola Mor
            Color(0xFFCA58BA), // Canlı Orkide Fuşya
            Color(0xFFFFB703), // Canlı Kehribar Sarı
            Color(0xFF1878F3), // Facebook Canlı Mavi
            Color(0xFF0088CC), // Telegram Mavi
            Color(0xFFE1306C), // Instagram Fuşya Kırmızı
            // Row 2 (10 Colors)
            Color(0xFF833AB4), // Instagram Mor
            Color(0xFFFF7C4F), // Sıcak Mercan Turuncu
            Color(0xFF9D1242), // Koyu Vişne Çürüğü
            Color(0xFFC74459), // Gül Pembesi
            Color(0xFF00F2FE), // TikTok Siyan
            Color(0xFFFF0050), // TikTok Kırmızı Pembe
            Color(0xFF79CE67), // Luigi Elma Yeşili
            Color(0xFF4167B2), // Facebook Koyu Mavi
            Color(0xFF5890FF), // Facebook Gökyüzü Mavisi
            Color(0xFFC2DD6C)  // Luigi Fıstık Yeşili
        )
    )

    // Palet 8: Hazır Palet Doğa, Kahve, Mars & Gece Tonları (20 Normal Özgün Renk)
    val Palette8 = StudioPalette(
        id = 8,
        name = "Doğa & Mars",
        colors = listOf(
            // Row 1 (10 Colors)
            Color(0xFF2E1C14), // Espresso Kahve
            Color(0xFF5C3D2E), // Kakao Kahve
            Color(0xFF8D5B4C), // Toprak Tarçın
            Color(0xFFD4A373), // Çöl Kumu Bej
            Color(0xFF051923), // Derin Kutup Gecesi
            Color(0xFF005F73), // Okyanus Turkuazı
            Color(0xFF0A9396), // Deniz Yeşili
            Color(0xFF94D2BD), // Köpük Yeşili
            Color(0xFF2D6A4F), // Orman Yeşili
            Color(0xFF52B788), // Canlı Çam Yeşili
            // Row 2 (10 Colors)
            Color(0xFF370617), // Mars Koyu Bordo
            Color(0xFF9D0208), // Mars Alev Kırmızı
            Color(0xFFD00000), // Mars Kor Kırmızı
            Color(0xFFDC2F02), // Mars Ateş Turuncu
            Color(0xFFE85D04), // Güneş Turuncu
            Color(0xFFF48C06), // Kehribar Turuncu
            Color(0xFF591C49), // Derin Şarap Mürdüm
            Color(0xFF6A040F), // Mars Yakut Kırmızısı
            Color(0xFF2B0927), // Koyu Mürdüm
            Color(0xFF3D1308)  // Koyu Kahve Terracotta
        )
    )

    val allPalettes = listOf(Palette1, Palette2, Palette3, Palette4, Palette5, Palette6, Palette7, Palette8)
}

/**
 * Başlığın hemen sağına eklenen 1, 2, 3, 4 numaralı palet değiştirici küpleri.
 * Renk küpleriyle aynı boyutta, yuvarlatılmış ve seçili duruma duyarlıdır.
 */
@Composable
fun PaletteSelectorCubes(
    selectedPalette: Int,
    onPaletteSelected: (Int) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    cubeSize: Dp = 26.dp
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        StudioPalettes.allPalettes.forEachIndexed { index, _ ->
            val isSelected = selectedPalette == index
            Box(
                modifier = Modifier
                    .size(cubeSize)
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (isSelected) themeColor else Color(0xFFF1F5F9))
                    .border(
                        width = if (isSelected) 2.dp else 1.dp,
                        color = if (isSelected) themeColor else Color(0xFFCBD5E1),
                        shape = RoundedCornerShape(6.dp)
                    )
                    .clickable { onPaletteSelected(index) },
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${index + 1}",
                    fontFamily = VarelaFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = if (cubeSize < 22.dp) 9.sp else 12.sp,
                    color = if (isSelected) PureWhite else Color(0xFF334155)
                )
            }
        }
    }
}

/**
 * Uygulamanın tüm ekranlarında (Ana Sayfa Çekmeceleri, Biçim Stüdyosu, Şablon Stüdyosu)
 * ortak kullanılan tek ve standart 2x10 Renk Küpleri Bileşeni.
 */
@Composable
fun StudioColorCubes(
    palette: List<Color>,
    selectedColor: Color?,
    onColorSelected: (Color) -> Unit,
    themeColor: Color,
    modifier: Modifier = Modifier,
    cubeHeight: Dp = 28.dp,
    shapeRadius: Dp = 6.dp
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        palette.take(20).chunked(10).forEach { rowColors ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                rowColors.forEach { col ->
                    val isGlass = col.alpha < 0.9f
                    val isSel = (selectedColor == col)
                    val darkness = 1 - (0.299 * col.red + 0.587 * col.green + 0.114 * col.blue)
                    val isDark = darkness >= 0.5

                    Surface(
                        onClick = { onColorSelected(col) },
                        shape = RoundedCornerShape(shapeRadius),
                        color = if (isGlass) Color(0xFF1E293B) else col,
                        border = BorderStroke(
                            width = if (isSel) 2.5.dp else 1.dp,
                            color = if (isSel) themeColor else if (isGlass) Color(0xFF38BDF8) else Color(0xFFCBD5E1)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(cubeHeight)
                            .shadow(if (isSel) 2.dp else 0.dp, RoundedCornerShape(shapeRadius))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(col),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isGlass) {
                                Text(
                                    text = "✦",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PureWhite
                                )
                            }
                            if (isSel) {
                                Icon(
                                    Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (!isGlass && !isDark) Color(0xFF0F172A) else PureWhite,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
```

---

## Bölüm 4: Widget Motoru (`app/src/main/java/com/example/widget/`)


### 4.1. `app/src/main/java/com/example/widget/WidgetPreferencesManager.kt`

```kotlin
package com.example.widget

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import com.example.util.PrayerTimeCalculator
import java.time.LocalTime
import java.util.Locale

data class CountdownWidgetConfig(
    val selectedWidgetType: String = "countdown",
    val clockStyleId: String = "led_7_segment",
    val shapeId: String = "kavisli",
    val cornerRadiusDp: Float = 20f,
    val sizePresetId: String = "orta",
    val widgetHeightDp: Float = 166f,
    val widgetWidthFraction: Float = 0.96f,
    val scaleFactor: Float = 1.0f,
    val bgColorHex: String = "#18191B",
    val bgAlpha: Float = 1.0f,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#FFFFFF",
    val borderWidthDp: Float = 0f,
    val borderColorHex: String = "#FFFFFF",
    val borderGlowStyleId: String = "none",
    val showLocation: Boolean = true,
    val showDate: Boolean = true,
    val showRemainingTitle: Boolean = true,
    val showSeconds: Boolean = true,
    val showProgressBar: Boolean = true,
    val showNormalClock: Boolean = false,
    val showCountdownLightDepth: Boolean = true,
    val showNormalClockLightDepth: Boolean = true
) {
    val activeLightDepthEnabled: Boolean
        get() = if (showNormalClock) showNormalClockLightDepth else showCountdownLightDepth
}

data class WidgetPrayerStatus(
    val currentPrayerName: String,
    val nextPrayerName: String,
    val formattedRemainingTime: String,
    val progress: Float,
    val remainingSeconds: Long = 0L
)

object WidgetPreferencesManager {
    private const val PREFS_NAME = "esma_app_prefs"

    var config by mutableStateOf(CountdownWidgetConfig())
        private set

    fun load(context: Context): CountdownWidgetConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loadedPresetId = prefs.getString("widget_size_preset_id", "orta") ?: "orta"
        val defaultHeightForPreset = when (loadedPresetId) {
            "kucuk" -> 136f
            "buyuk" -> 196f
            else -> 166f
        }
        val defaultWidthForPreset = when (loadedPresetId) {
            "kucuk" -> 0.86f
            "buyuk" -> 1.0f
            else -> 0.96f
        }
        val loaded = CountdownWidgetConfig(
            selectedWidgetType = prefs.getString("widget_selected_type", "countdown") ?: "countdown",
            clockStyleId = prefs.getString("widget_clock_style", "led_7_segment") ?: "led_7_segment",
            shapeId = prefs.getString("widget_shape_id", "kavisli") ?: "kavisli",
            cornerRadiusDp = prefs.getFloat("widget_corner_radius_dp", 20f).coerceIn(0f, 40f),
            sizePresetId = loadedPresetId,
            widgetHeightDp = prefs.getFloat("widget_height_dp", defaultHeightForPreset).coerceIn(110f, 196f),
            widgetWidthFraction = prefs.getFloat("widget_width_fraction", defaultWidthForPreset).coerceIn(0.60f, 1.0f),
            scaleFactor = prefs.getFloat("widget_scale_factor", 1.0f).coerceIn(0.75f, 1.25f),
            bgColorHex = prefs.getString("widget_bg_color_hex", "#18191B") ?: "#18191B",
            bgAlpha = prefs.getFloat("widget_bg_alpha", 1.0f).coerceIn(0f, 1f),
            textColorHex = prefs.getString("widget_text_color_hex", "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = prefs.getString("widget_accent_color_hex", "#FFFFFF") ?: "#FFFFFF",
            borderWidthDp = prefs.getFloat("widget_border_width_dp", 0f).coerceIn(0f, 4f),
            borderColorHex = prefs.getString("widget_border_color_hex", "#FFFFFF") ?: "#FFFFFF",
            borderGlowStyleId = prefs.getString("widget_border_glow_style", "none") ?: "none",
            showLocation = prefs.getBoolean("widget_show_location", true),
            showDate = prefs.getBoolean("widget_show_date", true),
            showRemainingTitle = prefs.getBoolean("widget_show_remaining_title", true),
            showSeconds = prefs.getBoolean("widget_show_seconds", true),
            showProgressBar = prefs.getBoolean("widget_show_progress_bar", true),
            showNormalClock = prefs.getBoolean("widget_show_normal_clock", false),
            showCountdownLightDepth = prefs.getBoolean("widget_show_countdown_light_depth", true),
            showNormalClockLightDepth = prefs.getBoolean("widget_show_normal_clock_light_depth", true)
        )
        config = loaded
        return loaded
    }

    fun update(context: Context, transform: (CountdownWidgetConfig) -> CountdownWidgetConfig) {
        val updated = transform(config)
        config = updated
        save(context, updated)
        CountdownPrayerWidgetProvider.updateAllWidgets(context)
    }

    fun resetToDefault(context: Context) {
        val defaults = CountdownWidgetConfig()
        config = defaults
        save(context, defaults)
        CountdownPrayerWidgetProvider.updateAllWidgets(context)
    }

    private fun save(context: Context, c: CountdownWidgetConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("widget_selected_type", c.selectedWidgetType)
            .putString("widget_clock_style", c.clockStyleId)
            .putString("widget_shape_id", c.shapeId)
            .putFloat("widget_corner_radius_dp", c.cornerRadiusDp)
            .putString("widget_size_preset_id", c.sizePresetId)
            .putFloat("widget_height_dp", c.widgetHeightDp)
            .putFloat("widget_width_fraction", c.widgetWidthFraction)
            .putFloat("widget_scale_factor", c.scaleFactor)
            .putString("widget_bg_color_hex", c.bgColorHex)
            .putFloat("widget_bg_alpha", c.bgAlpha)
            .putString("widget_text_color_hex", c.textColorHex)
            .putString("widget_accent_color_hex", c.accentColorHex)
            .putFloat("widget_border_width_dp", c.borderWidthDp)
            .putString("widget_border_color_hex", c.borderColorHex)
            .putString("widget_border_glow_style", c.borderGlowStyleId)
            .putBoolean("widget_show_location", c.showLocation)
            .putBoolean("widget_show_date", c.showDate)
            .putBoolean("widget_show_remaining_title", c.showRemainingTitle)
            .putBoolean("widget_show_seconds", c.showSeconds)
            .putBoolean("widget_show_progress_bar", c.showProgressBar)
            .putBoolean("widget_show_normal_clock", c.showNormalClock)
            .putBoolean("widget_show_countdown_light_depth", c.showCountdownLightDepth)
            .putBoolean("widget_show_normal_clock_light_depth", c.showNormalClockLightDepth)
            .apply()
    }

    fun parseColorSafe(hex: String, fallback: Color): Color {
        return try {
            val cleaned = if (hex.startsWith("#")) hex else "#$hex"
            Color(android.graphics.Color.parseColor(cleaned))
        } catch (_: Exception) {
            fallback
        }
    }

    fun parseAndroidColorSafe(hex: String, fallback: Int): Int {
        return try {
            val cleaned = if (hex.startsWith("#")) hex else "#$hex"
            android.graphics.Color.parseColor(cleaned)
        } catch (_: Exception) {
            fallback
        }
    }

    fun toHex(color: Color): String {
        val r = (color.red * 255).toInt().coerceIn(0, 255)
        val g = (color.green * 255).toInt().coerceIn(0, 255)
        val b = (color.blue * 255).toInt().coerceIn(0, 255)
        return String.format(Locale.US, "#%02X%02X%02X", r, g, b)
    }

    fun calculateWidgetPrayerStatus(
        times: PrayerTimeCalculator.DailyPrayerTimes,
        now: LocalTime,
        includeSeconds: Boolean
    ): WidgetPrayerStatus {
        val nowSec = now.toSecondOfDay()
        val imsakSec = times.imsak.toSecondOfDay()
        val gunesSec = times.gunes.toSecondOfDay()
        val ogleSec = times.ogle.toSecondOfDay()
        val ikindiSec = times.ikindi.toSecondOfDay()
        val aksamSec = times.aksam.toSecondOfDay()
        val yatsiSec = times.yatsi.toSecondOfDay()

        fun formatSeconds(sec: Long): String {
            val s = sec.coerceAtLeast(0)
            val h = s / 3600
            val m = (s % 3600) / 60
            val remS = s % 60
            return if (includeSeconds) {
                String.format(Locale.US, "%02d:%02d:%02d", h, m, remS)
            } else {
                String.format(Locale.US, "%02d:%02d", h, m)
            }
        }

        return when {
            nowSec < imsakSec -> {
                val total = (24 * 3600 - yatsiSec) + imsakSec
                val elapsed = nowSec + (24 * 3600 - yatsiSec)
                val remaining = (imsakSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "Yatsı Vakti",
                    nextPrayerName = "İmsak",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            nowSec < gunesSec -> {
                val total = gunesSec - imsakSec
                val elapsed = nowSec - imsakSec
                val remaining = (gunesSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "İmsak Vakti",
                    nextPrayerName = "Güneş",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            nowSec < ogleSec -> {
                val total = ogleSec - gunesSec
                val elapsed = nowSec - gunesSec
                val remaining = (ogleSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "Güneş Vakti",
                    nextPrayerName = "Öğle",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            nowSec < ikindiSec -> {
                val total = ikindiSec - ogleSec
                val elapsed = nowSec - ogleSec
                val remaining = (ikindiSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "Öğle Vakti",
                    nextPrayerName = "İkindi",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            nowSec < aksamSec -> {
                val total = aksamSec - ikindiSec
                val elapsed = nowSec - ikindiSec
                val remaining = (aksamSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "İkindi Vakti",
                    nextPrayerName = "Akşam",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            nowSec < yatsiSec -> {
                val total = yatsiSec - aksamSec
                val elapsed = nowSec - aksamSec
                val remaining = (yatsiSec - nowSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "Akşam Vakti",
                    nextPrayerName = "Yatsı",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
            else -> {
                val total = (24 * 3600 - yatsiSec) + imsakSec
                val elapsed = nowSec - yatsiSec
                val remaining = ((24 * 3600 - nowSec) + imsakSec).toLong()
                WidgetPrayerStatus(
                    currentPrayerName = "Yatsı Vakti",
                    nextPrayerName = "İmsak",
                    formattedRemainingTime = formatSeconds(remaining),
                    progress = (elapsed.toFloat() / total.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f),
                    remainingSeconds = remaining
                )
            }
        }
    }
}
```

### 4.2. `app/src/main/java/com/example/widget/CountdownWidgetRenderer.kt`

```kotlin
package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.ui.components.PrayerClockStyle
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowRenderer
import com.example.util.BorderGlowStyle
import com.example.util.PrayerLocationManager
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import android.os.Build
import java.util.Locale

data class RenderedWidgetOutput(
    val bitmap: Bitmap,
    val remainingSeconds: Long,
    val fgColor: Int,
    val topPadFrac: Float,
    val bottomPadFrac: Float,
    val leftPadFrac: Float,
    val rightPadFrac: Float,
    val clockAvailWidthFrac: Float,
    val clockAvailHeightFrac: Float
)

object CountdownWidgetRenderer {

    fun renderCountdownBitmap(
        context: Context,
        config: CountdownWidgetConfig,
        widthPx: Int,
        heightPx: Int,
        cardWidthFraction: Float = 1.0f,
        cardHeightFraction: Float = 1.0f
    ): Bitmap {
        return renderCountdown(
            context = context,
            config = config,
            widthPx = widthPx,
            heightPx = heightPx,
            cardWidthFraction = cardWidthFraction,
            cardHeightFraction = cardHeightFraction,
            drawClock = true
        ).bitmap
    }

    fun renderCountdown(
        context: Context,
        config: CountdownWidgetConfig,
        widthPx: Int,
        heightPx: Int,
        cardWidthFraction: Float = 1.0f,
        cardHeightFraction: Float = 1.0f,
        logicalDensity: Float? = null,
        drawClock: Boolean = true
    ): RenderedWidgetOutput {
        val w = widthPx.coerceIn(220, 1200)
        val h = heightPx.coerceIn(110, 720)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardW = (w * cardWidthFraction.coerceIn(0.60f, 1.0f)).coerceAtLeast(180f)
        val cardH = (h * cardHeightFraction.coerceIn(0.55f, 1.0f)).coerceAtLeast(96f)
        val cardLeft = (w - cardW) / 2f
        val cardTop = (h - cardH) / 2f
        val cardRight = cardLeft + cardW
        val cardBottom = cardTop + cardH
        val cardCenterX = (cardLeft + cardRight) / 2f

        val density = (logicalDensity ?: context.resources.displayMetrics.density).coerceAtLeast(1f)
        val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)

        val zoneId = PrayerLocationManager.getSelectedZoneId(context)
        val nowDate = LocalDate.now(zoneId)
        val nowTime = LocalTime.now(zoneId)
        val times = PrayerLocationManager.getPrayerTimesForDate(context, nowDate)
        val status = WidgetPreferencesManager.calculateWidgetPrayerStatus(
            times = times,
            now = nowTime,
            includeSeconds = config.showSeconds
        )

        val province = PrayerLocationManager.getSelectedProvince(context)
        val district = PrayerLocationManager.getSelectedDistrict(context)
        val dateStr = nowDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr")))

        val baseBg = WidgetPreferencesManager.parseAndroidColorSafe(config.bgColorHex, Color.parseColor("#18191B"))
        val bgAlphaInt = (config.bgAlpha.coerceIn(0f, 1f) * 255f).toInt()
        val bgColorWithAlpha = Color.argb(
            bgAlphaInt,
            Color.red(baseBg),
            Color.green(baseBg),
            Color.blue(baseBg)
        )

        val fgColor = WidgetPreferencesManager.parseAndroidColorSafe(config.textColorHex, Color.WHITE)
        val accentColor = WidgetPreferencesManager.parseAndroidColorSafe(config.accentColorHex, fgColor)
        val borderColor = WidgetPreferencesManager.parseAndroidColorSafe(config.borderColorHex, Color.WHITE)

        val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)
        val themeColorInt = BorderGlowRenderer.resolveAppThemeColorInt(context)
        val cornerPx = (config.cornerRadiusDp * density).coerceAtMost(minOf(cardW, cardH) / 2f)
        val effectiveBorderPx = if (glowStyle != BorderGlowStyle.NONE && config.borderWidthDp <= 0.1f) {
            2f * density
        } else {
            (config.borderWidthDp * density).coerceAtLeast(0f)
        }
        val inset = effectiveBorderPx / 2f
        val bgRect = RectF(cardLeft + inset, cardTop + inset, cardRight - inset, cardBottom - inset)

        // 1. Background
        if (bgAlphaInt > 0) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgColorWithAlpha
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(bgRect, cornerPx, cornerPx, bgPaint)
        }

        val clipPath = Path().apply {
            addRoundRect(bgRect, cornerPx, cornerPx, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // Adaptive light & depth layer (Geri Sayım / Normal Saat modları için bağımsız)
        if (config.activeLightDepthEnabled && bgAlphaInt > 40) {
            BackgroundContrastAnalyzer.drawAdaptiveWidgetLightDepthCanvas(
                canvas = canvas,
                bgRect = bgRect,
                baseBgColorInt = baseBg,
                bgAlpha = config.bgAlpha,
                lightCenterXFrac = 0.84f,
                lightCenterYFrac = 0.24f
            )
        }

        val typefaceRegular = try {
            ResourcesCompat.getFont(context, R.font.varela) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val typefaceBold = Typeface.create(typefaceRegular, Typeface.BOLD)

        val padH = (cardW * 0.055f).coerceIn(12f * density, 28f * density)
        val padV = (cardH * 0.085f).coerceIn(9f * density, 24f * density)

        val unitScale = (minOf(cardW / (320f * density), cardH / (165f * density))).coerceIn(0.68f, 1.35f) * scale

        var topCursorY = cardTop + padV

        // 3. Top Location & Date Row
        if (config.showLocation || config.showDate) {
            val citySize = 16.5f * density * unitScale
            val dateSize = 12f * density * unitScale

            val cityPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgColor
                textSize = citySize
                typeface = typefaceBold
            }
            val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgColor
                textSize = dateSize
                typeface = typefaceBold
                textAlign = Paint.Align.RIGHT
            }

            if (config.showLocation) {
                val cityText = "$province / $district"
                val maxCityW = if (config.showDate) (cardW - padH * 2) * 0.56f else (cardW - padH * 2 - 20f * density)
                val ellipsizedCity = ellipsizeText(cityText, cityPaint, maxCityW)
                val cityBaseline = topCursorY - cityPaint.ascent()
                canvas.drawText(ellipsizedCity, cardLeft + padH, cityBaseline, cityPaint)

                // Draw Location Pin icon next to City
                val cityWidth = cityPaint.measureText(ellipsizedCity)
                val pinSize = 14f * density * unitScale
                val pinX = cardLeft + padH + cityWidth + (5f * density * unitScale)
                val pinCenterY = (topCursorY + cityBaseline + cityPaint.descent()) / 2f
                drawLocationPin(canvas, pinX + pinSize / 2f, pinCenterY, pinSize, fgColor)

                if (config.showDate) {
                    canvas.drawText(dateStr, cardRight - padH, cityBaseline, datePaint)
                }

                topCursorY = cityBaseline + cityPaint.descent() + (3f * density * unitScale)
            } else if (config.showDate) {
                val dateBaseline = topCursorY - datePaint.ascent()
                canvas.drawText(dateStr, cardRight - padH, dateBaseline, datePaint)
                topCursorY = dateBaseline + datePaint.descent() + (3f * density * unitScale)
            }
        }

        // 4. "<Vakit> Vaktine Kalan Süre" veya "Güncel Saat • <Vakit> (<ss:dd>)"
        if (config.showRemainingTitle) {
            val subtitleSize = 13f * density * unitScale
            val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = fgColor
                textSize = subtitleSize
                typeface = typefaceBold
            }
            val subtitleBaseline = topCursorY - subtitlePaint.ascent()
            val subtitleText = if (config.showNormalClock) {
                val remH = status.remainingSeconds / 3600
                val remM = (status.remainingSeconds % 3600) / 60
                val remHm = String.format(Locale.US, "%02d:%02d", remH, remM)
                "Güncel Saat • ${status.nextPrayerName} ($remHm)"
            } else {
                "${status.nextPrayerName} Vaktine Kalan Süre"
            }
            canvas.drawText(subtitleText, cardLeft + padH, subtitleBaseline, subtitlePaint)
            topCursorY = subtitleBaseline + subtitlePaint.descent()
        }

        // 5. Bottom Progress Bar reservation
        val barHeight = (5.5f * density * unitScale).coerceIn(3f * density, 9f * density)
        val bottomAreaTop = if (config.showProgressBar) {
            cardBottom - padV - barHeight
        } else {
            cardBottom - padV
        }

        if (config.showProgressBar) {
            val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb(
                    (0.22f * 255f).toInt(),
                    Color.red(accentColor),
                    Color.green(accentColor),
                    Color.blue(accentColor)
                )
                style = Paint.Style.FILL
            }
            val trackRect = RectF(cardLeft + padH, bottomAreaTop, cardRight - padH, bottomAreaTop + barHeight)
            val barRadius = barHeight / 2f
            canvas.drawRoundRect(trackRect, barRadius, barRadius, trackPaint)

            val fillWidth = (trackRect.width() * status.progress.coerceIn(0.02f, 1f))
            if (fillWidth > 0f) {
                val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.FILL
                }
                val fillRect = RectF(cardLeft + padH, bottomAreaTop, cardLeft + padH + fillWidth, bottomAreaTop + barHeight)
                canvas.drawRoundRect(fillRect, barRadius, barRadius, fillPaint)
            }
        }

        // 6. Center Countdown Clock Area
        val clockTop = topCursorY + (4f * density)
        val clockBottom = bottomAreaTop - (6f * density)
        val clockAvailH = (clockBottom - clockTop).coerceAtLeast(24f * density)
        val clockAvailW = (cardW - padH * 2).coerceAtLeast(100f)
        val clockCenterY = (clockTop + clockBottom) / 2f

        val clockStyle = PrayerClockStyle.fromId(config.clockStyleId)
        val displayedClockText = if (config.showNormalClock) {
            nowTime.format(DateTimeFormatter.ofPattern(if (config.showSeconds) "HH:mm:ss" else "HH:mm", Locale.US))
        } else {
            status.formattedRemainingTime
        }
        if (drawClock) {
            when (clockStyle) {
                PrayerClockStyle.STANDART -> {
                    val thinTypeface = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        Typeface.create(Typeface.SANS_SERIF, 300, false)
                    } else {
                        Typeface.create("sans-serif-light", Typeface.NORMAL)
                    }
                    drawTextClock(
                        canvas = canvas,
                        timeText = displayedClockText,
                        typeface = thinTypeface,
                        color = fgColor,
                        centerX = cardCenterX,
                        centerY = clockCenterY,
                        maxW = clockAvailW * 0.94f,
                        maxH = clockAvailH * 0.88f,
                        scale = scale,
                        fakeBold = false
                    )
                }
                PrayerClockStyle.KALIN_DIJITAL -> {
                    val heavySans = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                        Typeface.create(Typeface.SANS_SERIF, 900, false)
                    } else {
                        Typeface.create("sans-serif-black", Typeface.BOLD)
                    }
                    drawTextClock(
                        canvas = canvas,
                        timeText = displayedClockText,
                        typeface = heavySans,
                        color = fgColor,
                        centerX = cardCenterX,
                        centerY = clockCenterY,
                        maxW = clockAvailW * 0.94f,
                        maxH = clockAvailH * 0.90f,
                        scale = scale,
                        fakeBold = Build.VERSION.SDK_INT < Build.VERSION_CODES.P
                    )
                }
                PrayerClockStyle.LED_7_SEGMENT -> {
                    val inactiveSegColor = Color.argb(
                        (0.14f * 255f).toInt(),
                        Color.red(fgColor),
                        Color.green(fgColor),
                        Color.blue(fgColor)
                    )
                    drawSevenSegmentClock(
                        canvas = canvas,
                        timeText = displayedClockText,
                        activeColor = fgColor,
                        inactiveColor = inactiveSegColor,
                        centerX = cardCenterX,
                        centerY = clockCenterY,
                        maxW = clockAvailW * 0.92f,
                        maxH = clockAvailH * 0.84f * scale.coerceAtMost(1.08f)
                    )
                }
            }
        }

        canvas.restore()

        // 2. Border & Starburst Glow (rendered after clip restore so flares/halos sit cleanly over the edge)
        if (effectiveBorderPx > 0.5f) {
            BorderGlowRenderer.drawGlowClosedPathCanvas(
                canvas = canvas,
                path = clipPath,
                bounds = bgRect,
                style = glowStyle,
                strokeWidthPx = effectiveBorderPx,
                themeColorInt = themeColorInt,
                fallbackColorInt = borderColor,
                alphaMultiplier = 1f,
                density = density
            )
        }
        return RenderedWidgetOutput(
            bitmap = bitmap,
            remainingSeconds = status.remainingSeconds,
            fgColor = fgColor,
            topPadFrac = (clockTop / h.toFloat()).coerceIn(0f, 0.7f),
            bottomPadFrac = ((h - clockBottom) / h.toFloat()).coerceIn(0f, 0.7f),
            leftPadFrac = ((cardLeft + padH) / w.toFloat()).coerceIn(0f, 0.4f),
            rightPadFrac = ((w - (cardRight - padH)) / w.toFloat()).coerceIn(0f, 0.4f),
            clockAvailWidthFrac = (clockAvailW / w.toFloat()).coerceIn(0.2f, 1f),
            clockAvailHeightFrac = (clockAvailH / h.toFloat()).coerceIn(0.15f, 1f)
        )
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }

    private fun drawLocationPin(canvas: Canvas, cx: Float, cy: Float, size: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            style = Paint.Style.FILL
        }
        val r = size * 0.34f
        val topY = cy - size * 0.12f
        val bottomY = cy + size * 0.48f

        val path = Path().apply {
            addCircle(cx, topY, r, Path.Direction.CW)
            moveTo(cx - r * 0.85f, topY + r * 0.45f)
            lineTo(cx, bottomY)
            lineTo(cx + r * 0.85f, topY + r * 0.45f)
            close()
        }
        canvas.drawPath(path, paint)

        val holePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.TRANSPARENT
            xfermode = android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.CLEAR)
        }
        // Instead of CLEAR which erases background, draw dark/inverted dot or leave solid sleek pin
        val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = Color.argb(110, 0, 0, 0)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(cx, topY, r * 0.36f, dotPaint)
        holePaint.xfermode = null
    }

    private fun drawTextClock(
        canvas: Canvas,
        timeText: String,
        typeface: Typeface,
        color: Int,
        centerX: Float,
        centerY: Float,
        maxW: Float,
        maxH: Float,
        scale: Float,
        fakeBold: Boolean = false
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            this.typeface = typeface
            this.isFakeBoldText = fakeBold
            textAlign = Paint.Align.CENTER
            fontFeatureSettings = "tnum"
            letterSpacing = 0.04f
        }
        var size = maxH * 0.92f * scale.coerceAtMost(1.08f)
        paint.textSize = size
        val measuredW = paint.measureText(timeText)
        if (measuredW > maxW && measuredW > 0f) {
            size *= (maxW / measuredW)
            paint.textSize = size
        }
        val fm = paint.fontMetrics
        val baseline = centerY - (fm.ascent + fm.descent) / 2f
        canvas.drawText(timeText, centerX, baseline, paint)
    }

    private fun drawSevenSegmentClock(
        canvas: Canvas,
        timeText: String,
        activeColor: Int,
        inactiveColor: Int,
        centerX: Float,
        centerY: Float,
        maxW: Float,
        maxH: Float
    ) {
        val digitCount = timeText.count { it != ':' }.coerceAtLeast(4)
        val colonCount = timeText.count { it == ':' }.coerceAtLeast(1)

        // Ratio: digitW / digitH = 1 / 1.72, colonW = 0.25 * digitW, gap = 0.16 * digitW
        val totalParts = digitCount + colonCount * 0.28f + (digitCount + colonCount - 1) * 0.17f
        val maxDigitWFromW = maxW / totalParts
        val maxDigitWFromH = maxH / 1.72f
        val digitW = minOf(maxDigitWFromW, maxDigitWFromH).coerceAtLeast(10f)
        val digitH = digitW * 1.72f
        val colonW = digitW * 0.28f
        val gap = digitW * 0.17f

        val actualTotalW = digitCount * digitW + colonCount * colonW + (digitCount + colonCount - 1) * gap
        var cursorX = centerX - actualTotalW / 2f
        val topY = centerY - digitH / 2f

        val activePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = activeColor
            style = Paint.Style.FILL
        }
        val inactivePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inactiveColor
            style = Paint.Style.FILL
        }

        timeText.forEach { ch ->
            if (ch == ':') {
                val dotSize = (colonW * 0.72f).coerceAtLeast(3f)
                val cx = cursorX + (colonW - dotSize) / 2f
                canvas.drawRect(
                    cx,
                    topY + digitH * 0.30f - dotSize / 2f,
                    cx + dotSize,
                    topY + digitH * 0.30f + dotSize / 2f,
                    activePaint
                )
                canvas.drawRect(
                    cx,
                    topY + digitH * 0.70f - dotSize / 2f,
                    cx + dotSize,
                    topY + digitH * 0.70f + dotSize / 2f,
                    activePaint
                )
                cursorX += colonW + gap
            } else {
                drawSevenSegmentDigitCanvas(
                    canvas = canvas,
                    digit = ch,
                    left = cursorX,
                    top = topY,
                    w = digitW,
                    h = digitH,
                    activePaint = activePaint,
                    inactivePaint = inactivePaint
                )
                cursorX += digitW + gap
            }
        }
    }

    private fun drawSevenSegmentDigitCanvas(
        canvas: Canvas,
        digit: Char,
        left: Float,
        top: Float,
        w: Float,
        h: Float,
        activePaint: Paint,
        inactivePaint: Paint
    ) {
        val mask = when (digit) {
            '0' -> 0b0111111
            '1' -> 0b0000110
            '2' -> 0b1011011
            '3' -> 0b1001111
            '4' -> 0b1100110
            '5' -> 0b1101101
            '6' -> 0b1111101
            '7' -> 0b0000111
            '8' -> 0b1111111
            '9' -> 0b1101111
            else -> 0
        }

        val t = minOf(w * 0.21f, h * 0.115f)
        val halfT = t / 2f
        val gap = t * 0.22f
        val midY = top + h / 2f

        fun horizSeg(x1: Float, x2: Float, yCenter: Float, paint: Paint) {
            val sx = x1 + gap
            val ex = x2 - gap
            if (ex <= sx + t) return
            val p = Path().apply {
                moveTo(sx, yCenter)
                lineTo(sx + halfT, yCenter - halfT)
                lineTo(ex - halfT, yCenter - halfT)
                lineTo(ex, yCenter)
                lineTo(ex - halfT, yCenter + halfT)
                lineTo(sx + halfT, yCenter + halfT)
                close()
            }
            canvas.drawPath(p, paint)
        }

        fun vertSeg(xCenter: Float, y1: Float, y2: Float, paint: Paint) {
            val sy = y1 + gap
            val ey = y2 - gap
            if (ey <= sy + t) return
            val p = Path().apply {
                moveTo(xCenter, sy)
                lineTo(xCenter + halfT, sy + halfT)
                lineTo(xCenter + halfT, ey - halfT)
                lineTo(xCenter, ey)
                lineTo(xCenter - halfT, ey - halfT)
                lineTo(xCenter - halfT, sy + halfT)
                close()
            }
            canvas.drawPath(p, paint)
        }

        fun pFor(bit: Int): Paint = if ((mask and (1 shl bit)) != 0) activePaint else inactivePaint

        // a (top), d (bottom), g (middle)
        horizSeg(left + halfT, left + w - halfT, top + halfT, pFor(0))
        horizSeg(left + halfT, left + w - halfT, top + h - halfT, pFor(3))
        horizSeg(left + halfT, left + w - halfT, midY, pFor(6))

        // f, b, e, c
        vertSeg(left + halfT, top + halfT, midY, pFor(5))
        vertSeg(left + w - halfT, top + halfT, midY, pFor(1))
        vertSeg(left + halfT, midY, top + h - halfT, pFor(4))
        vertSeg(left + w - halfT, midY, top + h - halfT, pFor(2))
    }
}
```

### 4.3. `app/src/main/java/com/example/widget/CountdownPrayerWidgetProvider.kt`

```kotlin
package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.ui.components.PrayerClockStyle
import com.example.util.PrayerLocationManager
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt
import kotlin.math.sqrt

class CountdownPrayerWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        WidgetLiveUpdater.ensureRegistered(context)
        val config = WidgetPreferencesManager.load(context)
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId, config)
        }
        if (appWidgetIds.isNotEmpty()) {
            scheduleNextTick(context)
            WidgetLiveUpdater.syncTickerState(context)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        WidgetLiveUpdater.ensureRegistered(context)
        val config = WidgetPreferencesManager.load(context)
        updateSingleWidget(context, appWidgetManager, appWidgetId, config, newOptions)
        WidgetLiveUpdater.syncTickerState(context)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        WidgetLiveUpdater.ensureRegistered(context)
        scheduleNextTick(context)
        WidgetLiveUpdater.syncTickerState(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        WidgetLiveUpdater.stopTicker()
        cancelNextTick(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        WidgetLiveUpdater.ensureRegistered(context)
        when (intent.action) {
            ACTION_TICK_UPDATE,
            ACTION_REFRESH_WIDGET,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_USER_PRESENT,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_TICK_UPDATE = "com.example.widget.ACTION_TICK_UPDATE"
        const val ACTION_REFRESH_WIDGET = "com.example.widget.ACTION_REFRESH_WIDGET"
        private const val TICK_REQUEST_CODE = 8421

        fun updateAllWidgets(context: Context) {
            try {
                WidgetLiveUpdater.ensureRegistered(context)
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, CountdownPrayerWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                if (appWidgetIds == null || appWidgetIds.isEmpty()) {
                    WidgetLiveUpdater.stopTicker()
                    cancelNextTick(context)
                    return
                }
                val config = WidgetPreferencesManager.load(context)
                for (id in appWidgetIds) {
                    updateSingleWidget(context, appWidgetManager, id, config)
                }
                scheduleNextTick(context)
                WidgetLiveUpdater.syncTickerState(context)
            } catch (_: Exception) {
            }
        }

        fun refreshWidgetsOnly(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, CountdownPrayerWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                if (appWidgetIds == null || appWidgetIds.isEmpty()) {
                    WidgetLiveUpdater.stopTicker()
                    return
                }
                val config = WidgetPreferencesManager.load(context)
                for (id in appWidgetIds) {
                    updateSingleWidget(context, appWidgetManager, id, config)
                }
            } catch (_: Exception) {
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            config: CountdownWidgetConfig,
            optionsOverride: Bundle? = null
        ) {
            val options = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
            val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

            val defaultW = 340
            val defaultH = config.widgetHeightDp.roundToInt().coerceIn(110, 196)

            val cellW = (if (isLandscape) {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, defaultW)
            } else {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, defaultW)
            }).coerceAtLeast(180)
            val cellH = (if (isLandscape) {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, defaultH)
            } else {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, defaultH)
            }).coerceAtLeast(90)

            val cardWidthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
            val cardHeightFraction = if (cellH > config.widgetHeightDp) {
                (config.widgetHeightDp / cellH.toFloat()).coerceIn(0.55f, 1.0f)
            } else {
                1.0f
            }

            // Cap total bitmap pixel count so RemoteViews never hits Android's 1MB Binder transaction limit
            val targetScale = minOf(density, 1.8f)
            val rawW = (cellW * targetScale).coerceIn(280f, 680f)
            val rawH = (cellH * targetScale).coerceIn(140f, 380f)
            val maxPixels = 165_000f
            val pixelScale = if (rawW * rawH > maxPixels) sqrt(maxPixels / (rawW * rawH)) else 1f
            val widthPx = (rawW * pixelScale).roundToInt().coerceAtLeast(220)
            val heightPx = (rawH * pixelScale).roundToInt().coerceAtLeast(110)
            val logicalDensity = (widthPx.toFloat() / cellW.toFloat()).coerceAtLeast(0.75f)

            val clockStyle = PrayerClockStyle.fromId(config.clockStyleId)
            val isTextStyle = clockStyle == PrayerClockStyle.STANDART || clockStyle == PrayerClockStyle.KALIN_DIJITAL
            val useNativeTextClock = config.showNormalClock && isTextStyle
            val useNativeChronometer = !config.showNormalClock && config.showSeconds && isTextStyle

            val rendered = CountdownWidgetRenderer.renderCountdown(
                context = context,
                config = config,
                widthPx = widthPx,
                heightPx = heightPx,
                cardWidthFraction = cardWidthFraction,
                cardHeightFraction = cardHeightFraction,
                logicalDensity = logicalDensity,
                drawClock = !(useNativeChronometer || useNativeTextClock)
            )

            val views = RemoteViews(context.packageName, R.layout.widget_countdown_layout)
            views.setImageViewBitmap(R.id.widget_countdown_image, rendered.bitmap)

            if (useNativeTextClock || useNativeChronometer) {
                val leftPx = (rendered.leftPadFrac * cellW * density).roundToInt()
                val rightPx = (rendered.rightPadFrac * cellW * density).roundToInt()
                val topPx = (rendered.topPadFrac * cellH * density).roundToInt()
                val bottomPx = (rendered.bottomPadFrac * cellH * density).roundToInt()
                views.setViewPadding(R.id.widget_chrono_container, leftPx, topPx, rightPx, bottomPx)

                val availWDp = rendered.clockAvailWidthFrac * cellW
                val availHDp = rendered.clockAvailHeightFrac * cellH
                val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)
                val divider = if (config.showSeconds) 5.2f else 3.6f
                val fontDp = (minOf(availHDp * 0.68f, availWDp / divider) * scale.coerceAtMost(1.08f))
                    .coerceIn(18f, 52f)

                if (useNativeTextClock) {
                    views.setViewVisibility(R.id.widget_chronometer_light, View.GONE)
                    views.setViewVisibility(R.id.widget_chronometer_bold, View.GONE)

                    val activeClockId = if (clockStyle == PrayerClockStyle.STANDART) {
                        R.id.widget_text_clock_light
                    } else {
                        R.id.widget_text_clock_bold
                    }
                    val inactiveClockId = if (clockStyle == PrayerClockStyle.STANDART) {
                        R.id.widget_text_clock_bold
                    } else {
                        R.id.widget_text_clock_light
                    }
                    val formatPattern = if (config.showSeconds) "HH:mm:ss" else "HH:mm"
                    val zoneId = PrayerLocationManager.getSelectedZoneId(context).id

                    views.setViewVisibility(inactiveClockId, View.GONE)
                    views.setViewVisibility(activeClockId, View.VISIBLE)
                    views.setTextColor(activeClockId, rendered.fgColor)
                    views.setTextViewTextSize(activeClockId, TypedValue.COMPLEX_UNIT_DIP, fontDp)
                    views.setCharSequence(activeClockId, "setFormat24Hour", formatPattern)
                    views.setCharSequence(activeClockId, "setFormat12Hour", formatPattern)
                    views.setString(activeClockId, "setTimeZone", zoneId)
                } else {
                    views.setViewVisibility(R.id.widget_text_clock_light, View.GONE)
                    views.setViewVisibility(R.id.widget_text_clock_bold, View.GONE)

                    val activeId = if (clockStyle == PrayerClockStyle.STANDART) {
                        R.id.widget_chronometer_light
                    } else {
                        R.id.widget_chronometer_bold
                    }
                    val inactiveId = if (clockStyle == PrayerClockStyle.STANDART) {
                        R.id.widget_chronometer_bold
                    } else {
                        R.id.widget_chronometer_light
                    }
                    val baseElapsed = SystemClock.elapsedRealtime() + rendered.remainingSeconds * 1000L + 500L

                    views.setViewVisibility(inactiveId, View.GONE)
                    views.setViewVisibility(activeId, View.VISIBLE)
                    views.setTextColor(activeId, rendered.fgColor)
                    views.setTextViewTextSize(activeId, TypedValue.COMPLEX_UNIT_DIP, fontDp)
                    views.setChronometerCountDown(activeId, true)
                    views.setChronometer(activeId, baseElapsed, null, true)
                }
            } else {
                views.setViewVisibility(R.id.widget_chronometer_light, View.GONE)
                views.setViewVisibility(R.id.widget_chronometer_bold, View.GONE)
                views.setViewVisibility(R.id.widget_text_clock_light, View.GONE)
                views.setViewVisibility(R.id.widget_text_clock_bold, View.GONE)
            }

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_prayer_times", true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_countdown_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun scheduleNextTick(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, CountdownPrayerWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                if (appWidgetIds == null || appWidgetIds.isEmpty()) return

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, CountdownPrayerWidgetProvider::class.java).apply {
                    action = ACTION_TICK_UPDATE
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    TICK_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
                val isInteractive = pm?.isInteractive ?: true
                val config = WidgetPreferencesManager.load(context)
                val style = PrayerClockStyle.fromId(config.clockStyleId)

                val zoneId = PrayerLocationManager.getSelectedZoneId(context)
                val times = PrayerLocationManager.getPrayerTimesForDate(context, LocalDate.now(zoneId))
                val status = WidgetPreferencesManager.calculateWidgetPrayerStatus(
                    times = times,
                    now = LocalTime.now(zoneId),
                    includeSeconds = config.showSeconds
                )

                val now = System.currentTimeMillis()
                val nextPrayerAt = now + (status.remainingSeconds.coerceAtLeast(1L) * 1000L) + 250L
                val nextMinute = ((now / 60_000L) + 1L) * 60_000L + 150L

                val isGraphicalSeconds = config.showSeconds && style == PrayerClockStyle.LED_7_SEGMENT

                val triggerAt = when {
                    !isInteractive -> minOf(nextPrayerAt, now + 30 * 60_000L)
                    isGraphicalSeconds -> minOf(now + 5_000L, nextPrayerAt)
                    else -> minOf(nextMinute, nextPrayerAt)
                }

                val alarmType = if (!isInteractive && triggerAt == nextPrayerAt) {
                    AlarmManager.RTC_WAKEUP
                } else {
                    AlarmManager.RTC
                }

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(alarmType, triggerAt, pi)
                    } else if (isInteractive) {
                        alarmManager.set(alarmType, triggerAt, pi)
                    } else {
                        alarmManager.setAndAllowWhileIdle(alarmType, triggerAt, pi)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(alarmType, triggerAt, pi)
                }
            } catch (_: Exception) {
            }
        }

        fun cancelNextTick(context: Context) {
            try {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, CountdownPrayerWidgetProvider::class.java).apply {
                    action = ACTION_TICK_UPDATE
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    TICK_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                    pi.cancel()
                }
            } catch (_: Exception) {
            }
        }
    }
}
```

### 4.4. `app/src/main/java/com/example/widget/HijriWidgetPreferencesManager.kt`

```kotlin
package com.example.widget

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

enum class HijriWidgetStyle(val id: String, val label: String) {
    KLASIK("klasik", "Takvim Yaprağı"),
    AY_ISIGI("ay_isigi", "Hilâl & Vakit"),
    MINIMAL("minimal", "Sade");

    companion object {
        fun fromId(id: String): HijriWidgetStyle {
            return entries.firstOrNull { it.id == id } ?: KLASIK
        }

        fun next(currentId: String): HijriWidgetStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx + 1) % entries.size]
        }

        fun previous(currentId: String): HijriWidgetStyle {
            val idx = entries.indexOf(fromId(currentId))
            return entries[(idx - 1 + entries.size) % entries.size]
        }
    }
}

data class HijriWidgetConfig(
    val layoutStyleId: String = "klasik",
    val shapeId: String = "kavisli",
    val cornerRadiusDp: Float = 20f,
    val sizePresetId: String = "orta",
    val widgetHeightDp: Float = 166f,
    val widgetWidthFraction: Float = 0.96f,
    val scaleFactor: Float = 1.0f,
    val bgColorHex: String = "#152536",
    val bgAlpha: Float = 1.0f,
    val textColorHex: String = "#FFFFFF",
    val accentColorHex: String = "#E8C574",
    val borderWidthDp: Float = 0f,
    val borderColorHex: String = "#FFFFFF",
    val borderGlowStyleId: String = "none",
    val showMoon: Boolean = true,
    val showMoonPhaseName: Boolean = true,
    val showGregorianDate: Boolean = true,
    val showYearDay: Boolean = true,
    val showLocation: Boolean = true,
    val showSpecialEvent: Boolean = true,
    val showPrayerTimes: Boolean = true,
    val showLightDepth: Boolean = true
)

object HijriWidgetPreferencesManager {
    private const val PREFS_NAME = "esma_app_prefs"

    var config by mutableStateOf(HijriWidgetConfig())
        private set

    fun load(context: Context): HijriWidgetConfig {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val loadedPresetId = prefs.getString("hijri_widget_size_preset_id", "orta") ?: "orta"
        val defaultHeightForPreset = when (loadedPresetId) {
            "kucuk" -> 136f
            "buyuk" -> 196f
            else -> 166f
        }
        val defaultWidthForPreset = when (loadedPresetId) {
            "kucuk" -> 0.86f
            "buyuk" -> 1.0f
            else -> 0.96f
        }
        val loaded = HijriWidgetConfig(
            layoutStyleId = prefs.getString("hijri_widget_layout_style", "klasik") ?: "klasik",
            shapeId = prefs.getString("hijri_widget_shape_id", "kavisli") ?: "kavisli",
            cornerRadiusDp = prefs.getFloat("hijri_widget_corner_radius_dp", 20f).coerceIn(0f, 40f),
            sizePresetId = loadedPresetId,
            widgetHeightDp = prefs.getFloat("hijri_widget_height_dp", defaultHeightForPreset).coerceIn(110f, 196f),
            widgetWidthFraction = prefs.getFloat("hijri_widget_width_fraction", defaultWidthForPreset).coerceIn(0.60f, 1.0f),
            scaleFactor = prefs.getFloat("hijri_widget_scale_factor", 1.0f).coerceIn(0.75f, 1.25f),
            bgColorHex = prefs.getString("hijri_widget_bg_color_hex", "#152536") ?: "#152536",
            bgAlpha = prefs.getFloat("hijri_widget_bg_alpha", 1.0f).coerceIn(0f, 1f),
            textColorHex = prefs.getString("hijri_widget_text_color_hex", "#FFFFFF") ?: "#FFFFFF",
            accentColorHex = prefs.getString("hijri_widget_accent_color_hex", "#E8C574") ?: "#E8C574",
            borderWidthDp = prefs.getFloat("hijri_widget_border_width_dp", 0f).coerceIn(0f, 4f),
            borderColorHex = prefs.getString("hijri_widget_border_color_hex", "#FFFFFF") ?: "#FFFFFF",
            borderGlowStyleId = prefs.getString("hijri_widget_border_glow_style", "none") ?: "none",
            showMoon = prefs.getBoolean("hijri_widget_show_moon", true),
            showMoonPhaseName = prefs.getBoolean("hijri_widget_show_moon_phase", true),
            showGregorianDate = prefs.getBoolean("hijri_widget_show_gregorian", true),
            showYearDay = prefs.getBoolean("hijri_widget_show_year_day", true),
            showLocation = prefs.getBoolean("hijri_widget_show_location", true),
            showSpecialEvent = prefs.getBoolean("hijri_widget_show_special_event", true),
            showPrayerTimes = prefs.getBoolean("hijri_widget_show_prayer_times", true),
            showLightDepth = prefs.getBoolean("hijri_widget_show_light_depth", true)
        )
        config = loaded
        return loaded
    }

    fun update(context: Context, transform: (HijriWidgetConfig) -> HijriWidgetConfig) {
        val updated = transform(config)
        config = updated
        save(context, updated)
        HijriCalendarWidgetProvider.updateAllWidgets(context)
    }

    fun resetToDefault(context: Context) {
        val defaults = HijriWidgetConfig()
        config = defaults
        save(context, defaults)
        HijriCalendarWidgetProvider.updateAllWidgets(context)
    }

    private fun save(context: Context, c: HijriWidgetConfig) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString("hijri_widget_layout_style", c.layoutStyleId)
            .putString("hijri_widget_shape_id", c.shapeId)
            .putFloat("hijri_widget_corner_radius_dp", c.cornerRadiusDp)
            .putString("hijri_widget_size_preset_id", c.sizePresetId)
            .putFloat("hijri_widget_height_dp", c.widgetHeightDp)
            .putFloat("hijri_widget_width_fraction", c.widgetWidthFraction)
            .putFloat("hijri_widget_scale_factor", c.scaleFactor)
            .putString("hijri_widget_bg_color_hex", c.bgColorHex)
            .putFloat("hijri_widget_bg_alpha", c.bgAlpha)
            .putString("hijri_widget_text_color_hex", c.textColorHex)
            .putString("hijri_widget_accent_color_hex", c.accentColorHex)
            .putFloat("hijri_widget_border_width_dp", c.borderWidthDp)
            .putString("hijri_widget_border_color_hex", c.borderColorHex)
            .putString("hijri_widget_border_glow_style", c.borderGlowStyleId)
            .putBoolean("hijri_widget_show_moon", c.showMoon)
            .putBoolean("hijri_widget_show_moon_phase", c.showMoonPhaseName)
            .putBoolean("hijri_widget_show_gregorian", c.showGregorianDate)
            .putBoolean("hijri_widget_show_year_day", c.showYearDay)
            .putBoolean("hijri_widget_show_location", c.showLocation)
            .putBoolean("hijri_widget_show_special_event", c.showSpecialEvent)
            .putBoolean("hijri_widget_show_prayer_times", c.showPrayerTimes)
            .putBoolean("hijri_widget_show_light_depth", c.showLightDepth)
            .apply()
    }
}
```

### 4.5. `app/src/main/java/com/example/widget/HijriWidgetRenderer.kt`

```kotlin
package com.example.widget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.util.AppTimeManager
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowRenderer
import com.example.util.BorderGlowStyle
import com.example.util.HijriCalendarCalculator
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

object HijriWidgetRenderer {

    fun renderHijriBitmap(
        context: Context,
        config: HijriWidgetConfig,
        widthPx: Int,
        heightPx: Int,
        cardWidthFraction: Float = 1.0f,
        cardHeightFraction: Float = 1.0f,
        logicalDensity: Float? = null
    ): Bitmap {
        val w = widthPx.coerceIn(220, 1200)
        val h = heightPx.coerceIn(110, 720)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val cardW = (w * cardWidthFraction.coerceIn(0.60f, 1.0f)).coerceAtLeast(180f)
        val cardH = (h * cardHeightFraction.coerceIn(0.55f, 1.0f)).coerceAtLeast(96f)
        val cardLeft = (w - cardW) / 2f
        val cardTop = (h - cardH) / 2f
        val cardRight = cardLeft + cardW
        val cardBottom = cardTop + cardH

        val density = (logicalDensity ?: context.resources.displayMetrics.density).coerceAtLeast(1f)
        val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)

        val snapshot = AppTimeManager.refreshNow(context)
        val dayData = snapshot.hijriTodayData
        val yearDayIndex = HijriCalendarCalculator.getHijriYearDayIndex(dayData.hijriMonth, dayData.hijriDay, dayData.hijriYear)
        val formattedYearDay = if (yearDayIndex < 100) "0$yearDayIndex" else "$yearDayIndex"
        val prayerTimes = snapshot.todayPrayerTimes
        val locationLabel = "${snapshot.provinceName} / ${snapshot.districtName}"
        val gregorianStr = snapshot.civilDate.format(DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr")))
        val hijriFullDate = "${dayData.hijriDay} ${dayData.hijriMonthName} ${dayData.hijriYear}"

        val baseBg = WidgetPreferencesManager.parseAndroidColorSafe(config.bgColorHex, Color.parseColor("#152536"))
        val bgAlphaInt = (config.bgAlpha.coerceIn(0f, 1f) * 255f).toInt()
        val bgColorWithAlpha = Color.argb(bgAlphaInt, Color.red(baseBg), Color.green(baseBg), Color.blue(baseBg))

        val fgColor = WidgetPreferencesManager.parseAndroidColorSafe(config.textColorHex, Color.WHITE)
        val fgSecondary = Color.argb((0.80f * 255f).toInt(), Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
        val accentColor = WidgetPreferencesManager.parseAndroidColorSafe(config.accentColorHex, Color.parseColor("#E8C574"))
        val borderColor = WidgetPreferencesManager.parseAndroidColorSafe(config.borderColorHex, Color.WHITE)

        val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)
        val themeColorInt = BorderGlowRenderer.resolveAppThemeColorInt(context)
        val cornerPx = (config.cornerRadiusDp * density).coerceAtMost(minOf(cardW, cardH) / 2f)
        val effectiveBorderPx = if (glowStyle != BorderGlowStyle.NONE && config.borderWidthDp <= 0.1f) {
            2f * density
        } else {
            (config.borderWidthDp * density).coerceAtLeast(0f)
        }
        val inset = effectiveBorderPx / 2f
        val bgRect = RectF(cardLeft + inset, cardTop + inset, cardRight - inset, cardBottom - inset)

        // 1. Background
        if (bgAlphaInt > 0) {
            val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = bgColorWithAlpha
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(bgRect, cornerPx, cornerPx, bgPaint)
        }

        val clipPath = Path().apply {
            addRoundRect(bgRect, cornerPx, cornerPx, Path.Direction.CW)
        }
        canvas.save()
        canvas.clipPath(clipPath)

        // Adaptive light & depth layer (koyu ve açık zeminlere uyumlu)
        if (config.showLightDepth && bgAlphaInt > 40) {
            BackgroundContrastAnalyzer.drawAdaptiveWidgetLightDepthCanvas(
                canvas = canvas,
                bgRect = bgRect,
                baseBgColorInt = baseBg,
                bgAlpha = config.bgAlpha,
                lightCenterXFrac = 0.84f,
                lightCenterYFrac = 0.28f
            )
        }

        val typefaceRegular = try {
            ResourcesCompat.getFont(context, R.font.varela) ?: Typeface.DEFAULT
        } catch (_: Exception) {
            Typeface.DEFAULT
        }
        val typefaceBold = Typeface.create(typefaceRegular, Typeface.BOLD)
        val typefaceLight = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            Typeface.create(Typeface.SANS_SERIF, 250, false)
        } else {
            Typeface.create("sans-serif-light", Typeface.NORMAL)
        }

        val padH = (cardW * 0.05f).coerceIn(10f * density, 24f * density)
        val padV = (cardH * 0.075f).coerceIn(8f * density, 18f * density)
        val unitScale = (minOf(cardW / (320f * density), cardH / (165f * density))).coerceIn(0.66f, 1.32f) * scale

        val layoutStyle = HijriWidgetStyle.fromId(config.layoutStyleId)

        // Bottom prayer bar height reservation
        val prayerBarBottomLift = if (config.showPrayerTimes) (6f * density * unitScale).coerceIn(4f * density, 10f * density) else 0f
        val prayerBarH = if (config.showPrayerTimes) (30f * density * unitScale).coerceIn(22f * density, 40f * density) else 0f
        val prayerBarGap = if (config.showPrayerTimes) (4f * density * unitScale) else 0f
        val contentBottom = cardBottom - padV - prayerBarBottomLift - prayerBarH - prayerBarGap

        // Moon space reservation on right if shown
        val moonSize = when {
            !config.showMoon -> 0f
            layoutStyle == HijriWidgetStyle.AY_ISIGI -> minOf(cardH * 0.44f, 64f * density * unitScale)
            layoutStyle == HijriWidgetStyle.MINIMAL -> minOf(cardH * 0.34f, 50f * density * unitScale)
            else -> minOf(cardH * 0.40f, 58f * density * unitScale)
        }

        val rightZoneW = if (config.showMoon) moonSize + (10f * density * unitScale) else 0f
        val leftMaxW = (cardW - padH * 2f - rightZoneW).coerceAtLeast(80f)

        // Draw Moon on right
        if (config.showMoon && moonSize > 10f) {
            val moonCx = cardRight - padH - moonSize / 2f
            val moonTop = if (layoutStyle == HijriWidgetStyle.MINIMAL) {
                (cardTop + contentBottom) / 2f - moonSize / 2f
            } else {
                cardTop + padV + (2f * density)
            }
            val moonCy = moonTop + moonSize / 2f
            drawMoonOnCanvas(
                context = context,
                canvas = canvas,
                centerX = moonCx,
                centerY = moonCy,
                radius = moonSize / 2f,
                illuminationPercent = dayData.moonPhase.illuminationPercent,
                isWaxing = dayData.moonPhase.isWaxing
            )
            if (config.showMoonPhaseName) {
                val phasePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgSecondary
                    textSize = (9.8f * density * unitScale).coerceIn(7.5f * density, 12f * density)
                    typeface = typefaceBold
                    textAlign = Paint.Align.CENTER
                }
                val phaseText = ellipsizeText(dayData.moonPhase.name, phasePaint, moonSize + 14f * density)
                val phaseY = moonCy + moonSize / 2f + (3.5f * density * unitScale) - phasePaint.ascent()
                if (phaseY < contentBottom) {
                    canvas.drawText(phaseText, moonCx, phaseY, phasePaint)
                }
            }
        }

        // Left side rendering per style
        var cursorY = cardTop + padV
        val leftX = cardLeft + padH

        when (layoutStyle) {
            HijriWidgetStyle.KLASIK -> {
                if (config.showLocation) {
                    val locPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgColor
                        textSize = (12.5f * density * unitScale).coerceIn(9f * density, 16f * density)
                        typeface = typefaceBold
                    }
                    val locText = ellipsizeText(locationLabel, locPaint, leftMaxW)
                    val baseline = cursorY - locPaint.ascent()
                    canvas.drawText(locText, leftX, baseline, locPaint)
                    cursorY = baseline + locPaint.descent() + (1.5f * density * unitScale)
                }

                if (config.showGregorianDate) {
                    val gregPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgSecondary
                        textSize = (10.5f * density * unitScale).coerceIn(8f * density, 13.5f * density)
                        typeface = typefaceRegular
                    }
                    val gregText = ellipsizeText(gregorianStr, gregPaint, leftMaxW)
                    val baseline = cursorY - gregPaint.ascent()
                    canvas.drawText(gregText, leftX, baseline, gregPaint)
                    cursorY = baseline + gregPaint.descent() + (3f * density * unitScale)
                }

                if (config.showSpecialEvent) {
                    val eventNote = dayData.specialEvent ?: dayData.historicalEventTitle
                    if (eventNote.isNotBlank()) {
                        val evtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = accentColor
                            textSize = (10.2f * density * unitScale).coerceIn(8f * density, 13f * density)
                            typeface = typefaceBold
                        }
                        val evtText = ellipsizeText(eventNote, evtPaint, leftMaxW)
                        val baseline = cursorY - evtPaint.ascent()
                        if (baseline < contentBottom - (26f * density)) {
                            canvas.drawText(evtText, leftX, baseline, evtPaint)
                            cursorY = baseline + evtPaint.descent() + (2f * density * unitScale)
                        }
                    }
                }

                // Bottom-anchored Hijri Date + Year Day inside left column
                val hijriPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgColor
                    textSize = (15.5f * density * unitScale).coerceIn(11f * density, 20f * density)
                    typeface = typefaceBold
                }
                val hijriText = ellipsizeText(hijriFullDate, hijriPaint, leftMaxW)
                val hijriBaseline = contentBottom - hijriPaint.descent()

                if (config.showYearDay) {
                    val counterPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgColor
                        textSize = (28f * density * unitScale).coerceIn(18f * density, 38f * density)
                        typeface = typefaceLight
                        fontFeatureSettings = "tnum"
                    }
                    val suffixPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgSecondary
                        textSize = (11.5f * density * unitScale).coerceIn(8.5f * density, 15f * density)
                        typeface = typefaceRegular
                    }
                    val counterBaseline = (hijriBaseline + hijriPaint.ascent()) - (3f * density * unitScale) - counterPaint.descent()
                    if (counterBaseline > cursorY + 4f) {
                        canvas.drawText(formattedYearDay, leftX, counterBaseline, counterPaint)
                        val numW = counterPaint.measureText(formattedYearDay)
                        canvas.drawText(". Gün", leftX + numW + (3f * density), counterBaseline - (2f * density), suffixPaint)
                    }
                }
                canvas.drawText(hijriText, leftX, hijriBaseline, hijriPaint)
            }

            HijriWidgetStyle.AY_ISIGI -> {
                // Hero Hijri Day Number + Month/Year + Event pill
                val bigDayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    textSize = (36f * density * unitScale).coerceIn(22f * density, 48f * density)
                    typeface = typefaceBold
                    fontFeatureSettings = "tnum"
                }
                val dayStr = "${dayData.hijriDay}"
                val bigDayBaseline = cursorY - bigDayPaint.ascent()
                canvas.drawText(dayStr, leftX, bigDayBaseline, bigDayPaint)
                val dayStrW = bigDayPaint.measureText(dayStr) + (8f * density * unitScale)

                val monthPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgColor
                    textSize = (15.5f * density * unitScale).coerceIn(11f * density, 20f * density)
                    typeface = typefaceBold
                }
                val yearPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgSecondary
                    textSize = (11.5f * density * unitScale).coerceIn(8.5f * density, 15f * density)
                    typeface = typefaceRegular
                }
                val monthX = leftX + dayStrW
                val monthAvailW = (leftMaxW - dayStrW).coerceAtLeast(50f)
                val monthBaseline = cursorY + (4f * density) - monthPaint.ascent()
                canvas.drawText(ellipsizeText(dayData.hijriMonthName, monthPaint, monthAvailW), monthX, monthBaseline, monthPaint)
                val subLine = if (config.showYearDay) "${dayData.hijriYear} • $formattedYearDay. Gün" else "${dayData.hijriYear}"
                val subBaseline = monthBaseline + monthPaint.descent() + (2f * density) - yearPaint.ascent()
                canvas.drawText(ellipsizeText(subLine, yearPaint, monthAvailW), monthX, subBaseline, yearPaint)

                cursorY = maxOf(bigDayBaseline + bigDayPaint.descent(), subBaseline + yearPaint.descent()) + (4f * density * unitScale)

                if (config.showGregorianDate) {
                    val gregPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgSecondary
                        textSize = (10.5f * density * unitScale).coerceIn(8f * density, 13.5f * density)
                        typeface = typefaceRegular
                    }
                    val gBase = cursorY - gregPaint.ascent()
                    if (gBase < contentBottom) {
                        canvas.drawText(ellipsizeText(gregorianStr, gregPaint, leftMaxW), leftX, gBase, gregPaint)
                        cursorY = gBase + gregPaint.descent() + (2f * density)
                    }
                }
                if (config.showLocation) {
                    val locPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgSecondary
                        textSize = (10.2f * density * unitScale).coerceIn(8f * density, 13f * density)
                        typeface = typefaceBold
                    }
                    val lBase = cursorY - locPaint.ascent()
                    if (lBase < contentBottom) {
                        canvas.drawText(ellipsizeText(locationLabel, locPaint, leftMaxW), leftX, lBase, locPaint)
                        cursorY = lBase + locPaint.descent() + (2f * density)
                    }
                }
                if (config.showSpecialEvent) {
                    val eventNote = dayData.specialEvent ?: dayData.historicalEventTitle
                    if (eventNote.isNotBlank()) {
                        val evtPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = accentColor
                            textSize = (10.2f * density * unitScale).coerceIn(8f * density, 13f * density)
                            typeface = typefaceBold
                        }
                        val eBase = cursorY - evtPaint.ascent()
                        if (eBase < contentBottom) {
                            canvas.drawText(ellipsizeText(eventNote, evtPaint, leftMaxW), leftX, eBase, evtPaint)
                        }
                    }
                }
            }

            HijriWidgetStyle.MINIMAL -> {
                val centerY = (cardTop + padV + contentBottom) / 2f
                val hijriPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = fgColor
                    textSize = (17.5f * density * unitScale).coerceIn(12f * density, 22f * density)
                    typeface = typefaceBold
                }
                val hijriBaseline = centerY - (hijriPaint.ascent() + hijriPaint.descent()) / 2f - (if (config.showGregorianDate) 6f * density else 0f)
                canvas.drawText(ellipsizeText(hijriFullDate, hijriPaint, leftMaxW), leftX, hijriBaseline, hijriPaint)

                if (config.showLocation || config.showYearDay) {
                    val topText = listOfNotNull(
                        if (config.showLocation) locationLabel else null,
                        if (config.showYearDay) "$formattedYearDay. Gün" else null
                    ).joinToString(" • ")
                    val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = fgSecondary
                        textSize = (10.5f * density * unitScale).coerceIn(8f * density, 13.5f * density)
                        typeface = typefaceRegular
                    }
                    val topBaseline = (hijriBaseline + hijriPaint.ascent()) - (4f * density * unitScale) - topPaint.descent()
                    if (topBaseline > cardTop + padV) {
                        canvas.drawText(ellipsizeText(topText, topPaint, leftMaxW), leftX, topBaseline, topPaint)
                    }
                }

                if (config.showGregorianDate || config.showSpecialEvent) {
                    val evt = if (config.showSpecialEvent) (dayData.specialEvent ?: dayData.historicalEventTitle) else ""
                    val bottomText = when {
                        config.showGregorianDate && evt.isNotBlank() -> "$gregorianStr • $evt"
                        config.showGregorianDate -> gregorianStr
                        else -> evt
                    }
                    if (bottomText.isNotBlank()) {
                        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = if (evt.isNotBlank() && !config.showGregorianDate) accentColor else fgSecondary
                            textSize = (10.5f * density * unitScale).coerceIn(8f * density, 13.5f * density)
                            typeface = typefaceRegular
                        }
                        val subBaseline = hijriBaseline + hijriPaint.descent() + (4f * density * unitScale) - subPaint.ascent()
                        if (subBaseline < contentBottom) {
                            canvas.drawText(ellipsizeText(bottomText, subPaint, leftMaxW), leftX, subBaseline, subPaint)
                        }
                    }
                }
            }
        }

        // Bottom 6-prayer strip when showPrayerTimes == true
        if (config.showPrayerTimes && prayerBarH > 0f) {
            val barBottom = cardBottom - padV - prayerBarBottomLift
            val barTop = barBottom - prayerBarH
            val barRect = RectF(cardLeft + padH, barTop, cardRight - padH, barBottom)
            val barBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb((0.12f * 255f).toInt(), Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
                style = Paint.Style.FILL
            }
            val barBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.argb((0.22f * 255f).toInt(), Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
                style = Paint.Style.STROKE
                strokeWidth = 0.75f * density
            }
            val outerRadiusDp = config.cornerRadiusDp.coerceIn(0f, 40f)
            val padVDp = padV / density
            val concentricBarRadiusDp = if (outerRadiusDp <= 1f) {
                0f
            } else {
                maxOf(outerRadiusDp - (padVDp * 0.65f), outerRadiusDp * 0.42f).coerceIn(0f, 18f)
            }
            val barRadius = (concentricBarRadiusDp * density).coerceAtMost(prayerBarH / 2f)
            canvas.drawRoundRect(barRect, barRadius, barRadius, barBgPaint)
            canvas.drawRoundRect(barRect, barRadius, barRadius, barBorderPaint)

            val items = listOf(
                "İmsak" to prayerTimes.imsakFormatted,
                "Güneş" to prayerTimes.gunesFormatted,
                "Öğle" to prayerTimes.ogleFormatted,
                "İkindi" to prayerTimes.ikindiFormatted,
                "Akşam" to prayerTimes.aksamFormatted,
                "Yatsı" to prayerTimes.yatsiFormatted
            )
            val colW = barRect.width() / items.size.toFloat()
            val lblPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = (8.4f * density * unitScale).coerceIn(6.8f * density, 10.5f * density)
                typeface = typefaceRegular
                textAlign = Paint.Align.CENTER
            }
            val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = (10.2f * density * unitScale).coerceIn(8f * density, 13f * density)
                typeface = typefaceBold
                fontFeatureSettings = "tnum"
                textAlign = Paint.Align.CENTER
            }
            val centerY = barRect.centerY()
            items.forEachIndexed { idx, (lbl, tm) ->
                val cx = barRect.left + colW * (idx + 0.5f)
                val isAksam = idx == 4
                lblPaint.color = if (isAksam) accentColor else fgSecondary
                timePaint.color = if (isAksam) accentColor else fgColor
                canvas.drawText(lbl, cx, centerY - (1.5f * density), lblPaint)
                canvas.drawText(tm, cx, centerY - timePaint.ascent() + (0.5f * density), timePaint)
            }
        }

        canvas.restore()

        // 2. Border & Starburst Glow (rendered after clip restore so flares/halos sit cleanly over the edge)
        if (effectiveBorderPx > 0.5f) {
            BorderGlowRenderer.drawGlowClosedPathCanvas(
                canvas = canvas,
                path = clipPath,
                bounds = bgRect,
                style = glowStyle,
                strokeWidthPx = effectiveBorderPx,
                themeColorInt = themeColorInt,
                fallbackColorInt = borderColor,
                alphaMultiplier = 1f,
                density = density
            )
        }
        return bitmap
    }

    private fun drawMoonOnCanvas(
        context: Context,
        canvas: Canvas,
        centerX: Float,
        centerY: Float,
        radius: Float,
        illuminationPercent: Int,
        isWaxing: Boolean
    ) {
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                centerX,
                centerY,
                radius * 1.24f,
                intArrayOf(
                    Color.argb(72, 255, 251, 235),
                    Color.argb(24, 255, 255, 255),
                    Color.TRANSPARENT
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(centerX, centerY, radius * 1.24f, glowPaint)

        val dstRect = RectF(centerX - radius, centerY - radius, centerX + radius, centerY + radius)
        val moonBitmap = try {
            BitmapFactory.decodeResource(context.resources, R.drawable.img_realistic_moon_transparent)
        } catch (_: Exception) {
            null
        }
        val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Base dark sphere
        if (moonBitmap != null) {
            val srcRect = Rect(0, 0, moonBitmap.width, moonBitmap.height)
            canvas.drawBitmap(moonBitmap, srcRect, dstRect, bitmapPaint)
        }
        val darkOverlayPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(224, 15, 23, 42)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(centerX, centerY, radius, darkOverlayPaint)

        // Illuminated phase clipped path
        val fraction = (illuminationPercent / 100f).coerceIn(0f, 1f)
        val phasePath = createIlluminatedMoonAndroidPath(centerX, centerY, radius, fraction, isWaxing)
        if (!phasePath.isEmpty) {
            canvas.save()
            canvas.clipPath(phasePath)
            if (moonBitmap != null) {
                val srcRect = Rect(0, 0, moonBitmap.width, moonBitmap.height)
                canvas.drawBitmap(moonBitmap, srcRect, dstRect, bitmapPaint)
            } else {
                val fallbackMoon = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#F1F5F9")
                    style = Paint.Style.FILL
                }
                canvas.drawCircle(centerX, centerY, radius, fallbackMoon)
            }
            canvas.restore()
        }

        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(54, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 1.5f
        }
        canvas.drawCircle(centerX, centerY, radius, rimPaint)
    }

    private fun createIlluminatedMoonAndroidPath(
        cx: Float,
        cy: Float,
        radius: Float,
        fraction: Float,
        isWaxing: Boolean
    ): Path {
        val path = Path()
        if (fraction >= 0.985f) {
            path.addOval(RectF(cx - radius, cy - radius, cx + radius, cy + radius), Path.Direction.CW)
            return path
        }
        if (fraction <= 0.015f) return path

        val f = fraction.coerceIn(0.02f, 0.98f)
        val a = radius * abs(2f * f - 1f)
        val outerRect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val innerRect = RectF(cx - a, cy - radius, cx + a, cy + radius)

        if (isWaxing) {
            path.moveTo(cx, cy - radius)
            path.arcTo(outerRect, -90f, 180f, false)
            when {
                a < 0.5f -> path.lineTo(cx, cy - radius)
                f >= 0.5f -> path.arcTo(innerRect, 90f, 180f, false)
                else -> path.arcTo(innerRect, 90f, -180f, false)
            }
            path.close()
        } else {
            path.moveTo(cx, cy - radius)
            path.arcTo(outerRect, -90f, -180f, false)
            when {
                a < 0.5f -> path.lineTo(cx, cy - radius)
                f >= 0.5f -> path.arcTo(innerRect, 90f, -180f, false)
                else -> path.arcTo(innerRect, 90f, 180f, false)
            }
            path.close()
        }
        return path
    }

    private fun ellipsizeText(text: String, paint: Paint, maxWidth: Float): String {
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end--
        }
        return text.substring(0, end) + "…"
    }
}
```

### 4.6. `app/src/main/java/com/example/widget/HijriCalendarWidgetProvider.kt`

```kotlin
package com.example.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.util.PrayerLocationManager
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime
import kotlin.math.roundToInt
import kotlin.math.sqrt

class HijriCalendarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val config = HijriWidgetPreferencesManager.load(context)
        for (appWidgetId in appWidgetIds) {
            updateSingleWidget(context, appWidgetManager, appWidgetId, config)
        }
        if (appWidgetIds.isNotEmpty()) {
            scheduleNextTransition(context)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val config = HijriWidgetPreferencesManager.load(context)
        updateSingleWidget(context, appWidgetManager, appWidgetId, config, newOptions)
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
        scheduleNextTransition(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
        cancelNextTransition(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH_HIJRI_WIDGET,
            ACTION_TRANSITION_UPDATE,
            Intent.ACTION_TIME_CHANGED,
            Intent.ACTION_TIMEZONE_CHANGED,
            Intent.ACTION_DATE_CHANGED,
            Intent.ACTION_USER_PRESENT,
            Intent.ACTION_MY_PACKAGE_REPLACED -> {
                updateAllWidgets(context)
            }
        }
    }

    companion object {
        const val ACTION_REFRESH_HIJRI_WIDGET = "com.example.widget.ACTION_REFRESH_HIJRI_WIDGET"
        const val ACTION_TRANSITION_UPDATE = "com.example.widget.ACTION_HIJRI_TRANSITION_UPDATE"
        private const val TRANSITION_REQUEST_CODE = 8429

        fun updateAllWidgets(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, HijriCalendarWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                if (appWidgetIds == null || appWidgetIds.isEmpty()) {
                    cancelNextTransition(context)
                    return
                }
                val config = HijriWidgetPreferencesManager.load(context)
                for (id in appWidgetIds) {
                    updateSingleWidget(context, appWidgetManager, id, config)
                }
                scheduleNextTransition(context)
            } catch (_: Exception) {
            }
        }

        private fun updateSingleWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            config: HijriWidgetConfig,
            optionsOverride: Bundle? = null
        ) {
            val options = optionsOverride ?: appWidgetManager.getAppWidgetOptions(appWidgetId)
            val density = context.resources.displayMetrics.density.coerceAtLeast(1f)
            val isLandscape = context.resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

            val defaultW = 340
            val defaultH = config.widgetHeightDp.roundToInt().coerceIn(110, 196)

            val cellW = (if (isLandscape) {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, defaultW)
            } else {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, defaultW)
            }).coerceAtLeast(180)
            val cellH = (if (isLandscape) {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, defaultH)
            } else {
                options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, defaultH)
            }).coerceAtLeast(90)

            val cardWidthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
            val cardHeightFraction = if (cellH > config.widgetHeightDp) {
                (config.widgetHeightDp / cellH.toFloat()).coerceIn(0.55f, 1.0f)
            } else {
                1.0f
            }

            // Cap total bitmap pixels below RemoteViews Binder limits
            val targetScale = minOf(density, 1.8f)
            val rawW = (cellW * targetScale).coerceIn(280f, 680f)
            val rawH = (cellH * targetScale).coerceIn(140f, 380f)
            val maxPixels = 165_000f
            val pixelScale = if (rawW * rawH > maxPixels) sqrt(maxPixels / (rawW * rawH)) else 1f
            val widthPx = (rawW * pixelScale).roundToInt().coerceAtLeast(220)
            val heightPx = (rawH * pixelScale).roundToInt().coerceAtLeast(110)
            val logicalDensity = (widthPx.toFloat() / cellW.toFloat()).coerceAtLeast(0.75f)

            val bitmap = HijriWidgetRenderer.renderHijriBitmap(
                context = context,
                config = config,
                widthPx = widthPx,
                heightPx = heightPx,
                cardWidthFraction = cardWidthFraction,
                cardHeightFraction = cardHeightFraction,
                logicalDensity = logicalDensity
            )

            val views = RemoteViews(context.packageName, R.layout.widget_hijri_layout)
            views.setImageViewBitmap(R.id.widget_hijri_image, bitmap)

            val launchIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra("open_hijri_calendar", true)
            }
            val pendingIntent = PendingIntent.getActivity(
                context,
                appWidgetId + 5000,
                launchIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_hijri_root, pendingIntent)

            appWidgetManager.updateAppWidget(appWidgetId, views)
        }

        fun scheduleNextTransition(context: Context) {
            try {
                val appWidgetManager = AppWidgetManager.getInstance(context)
                val component = ComponentName(context, HijriCalendarWidgetProvider::class.java)
                val appWidgetIds = appWidgetManager.getAppWidgetIds(component)
                if (appWidgetIds == null || appWidgetIds.isEmpty()) return

                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, HijriCalendarWidgetProvider::class.java).apply {
                    action = ACTION_TRANSITION_UPDATE
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    TRANSITION_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )

                val zoneId = PrayerLocationManager.getSelectedZoneId(context)
                val nowDate = LocalDate.now(zoneId)
                val nowTime = LocalTime.now(zoneId)
                val times = PrayerLocationManager.getPrayerTimesForDate(context, nowDate)

                val nextTransitionDateTime: LocalDateTime = when {
                    nowTime < times.imsak -> LocalDateTime.of(nowDate, times.imsak)
                    nowTime < times.aksam -> LocalDateTime.of(nowDate, times.aksam)
                    else -> LocalDateTime.of(nowDate.plusDays(1), LocalTime.MIDNIGHT)
                }.plusSeconds(2)

                val triggerAt = ZonedDateTime.of(nextTransitionDateTime, zoneId).toInstant().toEpochMilli()

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pi)
                    } else {
                        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pi)
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC, triggerAt, pi)
                }
            } catch (_: Exception) {
            }
        }

        fun cancelNextTransition(context: Context) {
            try {
                val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
                val intent = Intent(context, HijriCalendarWidgetProvider::class.java).apply {
                    action = ACTION_TRANSITION_UPDATE
                }
                val pi = PendingIntent.getBroadcast(
                    context,
                    TRANSITION_REQUEST_CODE,
                    intent,
                    PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
                )
                if (pi != null) {
                    alarmManager.cancel(pi)
                    pi.cancel()
                }
            } catch (_: Exception) {
            }
        }
    }
}
```

### 4.7. `app/src/main/java/com/example/widget/WidgetLiveUpdater.kt`

```kotlin
package com.example.widget

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import com.example.ui.components.PrayerClockStyle

object WidgetLiveUpdater {
    private val mainHandler = Handler(Looper.getMainLooper())
    @Volatile
    private var receiverRegistered = false
    @Volatile
    private var isTicking = false
    @Volatile
    private var appContext: Context? = null

    private val systemEventReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val ctx = context.applicationContext
            when (intent.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    stopTicker()
                    CountdownPrayerWidgetProvider.scheduleNextTick(ctx)
                }
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT -> {
                    CountdownPrayerWidgetProvider.updateAllWidgets(ctx)
                    HijriCalendarWidgetProvider.updateAllWidgets(ctx)
                }
                Intent.ACTION_TIME_TICK -> {
                    if (hasActiveWidgets(ctx)) {
                        CountdownPrayerWidgetProvider.refreshWidgetsOnly(ctx)
                        syncTickerState(ctx)
                    } else {
                        stopTicker()
                    }
                }
            }
        }
    }

    private val tickRunnable = object : Runnable {
        override fun run() {
            val ctx = appContext
            if (ctx == null || !isTicking || !shouldRunSecondTicker(ctx)) {
                isTicking = false
                return
            }
            CountdownPrayerWidgetProvider.refreshWidgetsOnly(ctx)
            val delayMs = (1000L - (System.currentTimeMillis() % 1000L)) + 15L
            mainHandler.postDelayed(this, delayMs.coerceIn(250L, 1050L))
        }
    }

    fun ensureRegistered(context: Context) {
        val ctx = context.applicationContext
        appContext = ctx
        if (!receiverRegistered) {
            synchronized(this) {
                if (!receiverRegistered) {
                    val filter = IntentFilter().apply {
                        addAction(Intent.ACTION_TIME_TICK)
                        addAction(Intent.ACTION_SCREEN_ON)
                        addAction(Intent.ACTION_SCREEN_OFF)
                        addAction(Intent.ACTION_USER_PRESENT)
                    }
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            ctx.registerReceiver(systemEventReceiver, filter, Context.RECEIVER_NOT_EXPORTED)
                        } else {
                            ctx.registerReceiver(systemEventReceiver, filter)
                        }
                        receiverRegistered = true
                    } catch (_: Exception) {
                    }
                }
            }
        }
    }

    fun syncTickerState(context: Context) {
        val ctx = context.applicationContext
        ensureRegistered(ctx)
        if (shouldRunSecondTicker(ctx)) {
            if (!isTicking) {
                isTicking = true
                mainHandler.removeCallbacks(tickRunnable)
                val initialDelay = (1000L - (System.currentTimeMillis() % 1000L)) + 15L
                mainHandler.postDelayed(tickRunnable, initialDelay.coerceIn(250L, 1050L))
            }
        } else {
            stopTicker()
        }
    }

    fun stopTicker() {
        isTicking = false
        mainHandler.removeCallbacks(tickRunnable)
    }

    private fun shouldRunSecondTicker(context: Context): Boolean {
        if (!hasActiveWidgets(context)) return false
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager
        if (pm != null && !pm.isInteractive) return false
        val config = WidgetPreferencesManager.load(context)
        if (!config.showSeconds) return false
        val style = PrayerClockStyle.fromId(config.clockStyleId)
        return style == PrayerClockStyle.LED_7_SEGMENT
    }

    private fun hasActiveWidgets(context: Context): Boolean {
        return try {
            val mgr = AppWidgetManager.getInstance(context)
            val ids = mgr.getAppWidgetIds(ComponentName(context, CountdownPrayerWidgetProvider::class.java))
            ids != null && ids.isNotEmpty()
        } catch (_: Exception) {
            false
        }
    }
}
```

---

## Bölüm 5: Widget Stüdyosu Arayüzü

### 5.1. `app/src/main/java/com/example/ui/screens/WidgetSettingsContent.kt`

```kotlin
package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddToHomeScreen
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BorderGlowSelectorRow
import com.example.ui.components.PrayerClockMiniPreview
import com.example.ui.components.PrayerClockStyle
import com.example.ui.components.PrayerCountdownClock
import com.example.ui.components.SnapSlider
import com.example.ui.components.drawComposeClosedBorderGlow
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PaletteSelectorCubes
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorCubes
import com.example.ui.theme.StudioPalettes
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowStyle
import com.example.util.PrayerLocationManager
import com.example.util.rememberAppTimeSnapshot
import com.example.widget.CountdownPrayerWidgetProvider
import com.example.widget.CountdownWidgetConfig
import com.example.widget.HijriWidgetPreferencesManager
import com.example.widget.WidgetPreferencesManager
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private data class CountdownReadyDesignPreset(
    val id: String,
    val label: String,
    val clockStyle: PrayerClockStyle,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String,
    val cornerRadius: Float,
    val shapeId: String,
    val showProgressBar: Boolean
)

private data class WidgetColorPreset(
    val id: String,
    val label: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String
)

private enum class WidgetStudioTab(val id: String, val label: String, val weight: Float) {
    MOD("mod", "Mod", 0.85f),
    SEKIL("sekil", "Şekil", 0.90f),
    BOYUT("boyut", "Boyut", 0.95f),
    GORUNUM("gorunum", "Görünüm", 1.38f),
    RENK("renk", "Renk", 0.92f)
}

private enum class StudioWidgetTarget(val id: String, val label: String) {
    SAAT("saat", "Saat"),
    HICRI_TAKVIM("hicri_takvim", "Hicri Takvim")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WidgetSettingsContent(
    primaryColor: Color,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        WidgetPreferencesManager.load(context)
        HijriWidgetPreferencesManager.load(context)
    }

    val config = WidgetPreferencesManager.config
    val hijriConfig = HijriWidgetPreferencesManager.config
    val timeSnapshot = rememberAppTimeSnapshot()
    val activeZoneId = remember { PrayerLocationManager.getSelectedZoneId(context) }
    val selectedProvince = remember { PrayerLocationManager.getSelectedProvince(context) }
    val selectedDistrict = remember { PrayerLocationManager.getSelectedDistrict(context) }

    var currentTime by remember { mutableStateOf(LocalTime.now(activeZoneId)) }
    var currentDate by remember { mutableStateOf(LocalDate.now(activeZoneId)) }

    LaunchedEffect(activeZoneId) {
        while (true) {
            currentTime = LocalTime.now(activeZoneId)
            currentDate = LocalDate.now(activeZoneId)
            delay(1000L)
        }
    }

    val todayPrayerTimes = remember(currentDate) {
        PrayerLocationManager.getPrayerTimesForDate(context, currentDate)
    }
    val prayerStatus = remember(todayPrayerTimes, currentTime, config.showSeconds) {
        WidgetPreferencesManager.calculateWidgetPrayerStatus(
            times = todayPrayerTimes,
            now = currentTime,
            includeSeconds = config.showSeconds
        )
    }

    val primaryHex = remember(primaryColor) { WidgetPreferencesManager.toHex(primaryColor) }
    var selectedWidgetTarget by remember { mutableStateOf(StudioWidgetTarget.SAAT) }
    var selectedTab by remember { mutableStateOf(WidgetStudioTab.MOD) }
    var selectedColorTarget by remember { mutableStateOf("bg") }
    var selectedPaletteIndex by remember { mutableIntStateOf(0) }

    val resetActiveWidget: () -> Unit = {
        if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
            WidgetPreferencesManager.resetToDefault(context)
            Toast.makeText(context, "Saat widget ayarları varsayılana sıfırlandı", Toast.LENGTH_SHORT).show()
        } else {
            HijriWidgetPreferencesManager.resetToDefault(context)
            Toast.makeText(context, "Hicri Takvim widget ayarları varsayılana sıfırlandı", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // =========================================================================
        // 1. EN ÜSTTE: CANLI ÖNİZLEME VE ANA EKRANA EKLE
        // =========================================================================
        WidgetGroupCard(
            primaryColor = primaryColor,
            modifier = Modifier.testTag("widget_preview_card")
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Canlı Önizleme",
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = OnSurfaceLight
                    ),
                    modifier = Modifier.testTag("subheading_widget_preview")
                )

                val resetPillShape = RoundedCornerShape(8.dp)
                val resetRed = Color(0xFFDC2626)
                Row(
                    modifier = Modifier
                        .clip(resetPillShape)
                        .background(resetRed)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = PureWhite),
                            onClick = resetActiveWidget
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                        .testTag("widget_reset_btn"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Sıfırla",
                        tint = PureWhite,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Sıfırla",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp,
                            color = PureWhite
                        )
                    )
                }
            }

            // Şekil ve renk içermeyen, en büyük boyuta sabitlenmiş düz zemin önizleme alanı
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(196.dp),
                contentAlignment = Alignment.Center
            ) {
                if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
                    CountdownWidgetLivePreview(
                        config = config,
                        provinceName = selectedProvince,
                        districtName = selectedDistrict,
                        currentDate = currentDate,
                        currentTime = currentTime,
                        nextPrayerName = prayerStatus.nextPrayerName,
                        formattedRemainingTime = prayerStatus.formattedRemainingTime,
                        progress = prayerStatus.progress,
                        onClockStyleChange = { nextId ->
                            WidgetPreferencesManager.update(context) { it.copy(clockStyleId = nextId) }
                        }
                    )
                } else {
                    HijriWidgetLivePreview(
                        config = hijriConfig,
                        dayData = timeSnapshot.hijriTodayData,
                        civilDate = timeSnapshot.civilDate,
                        prayerTimes = timeSnapshot.todayPrayerTimes,
                        provinceName = timeSnapshot.provinceName,
                        districtName = timeSnapshot.districtName,
                        onLayoutStyleChange = { nextId ->
                            HijriWidgetPreferencesManager.update(context) { it.copy(layoutStyleId = nextId) }
                        }
                    )
                }
            }

            Button(
                onClick = {
                    if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
                        requestPinCountdownWidget(context)
                    } else {
                        requestPinHijriWidget(context)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = primaryColor),
                shape = RoundedCornerShape(6.dp),
                contentPadding = PaddingValues(vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 1.dp)
                    .testTag("widget_pin_to_home_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.AddToHomeScreen,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
                        "Ana Ekrana Ekle"
                    } else {
                        "Hicri Takvim Widget Ekle"
                    },
                    style = TextStyle(
                        fontFamily = FontFamily.Default,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Color.White
                    )
                )
            }
        }

        // =========================================================================
        // 2. YAN YANA STÜDYO SEKMELERİ: MOD | ŞEKİL | BOYUT | GÖRÜNÜM | RENK
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_studio_tabs_row"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            WidgetStudioTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val tabShape = RoundedCornerShape(6.dp)
                Box(
                    modifier = Modifier
                        .weight(tab.weight)
                        .clip(tabShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = tabShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else primaryColor),
                            onClick = { selectedTab = tab }
                        )
                        .padding(horizontal = 4.dp, vertical = 12.dp)
                        .testTag("widget_studio_tab_${tab.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        )
                    )
                }
            }
        }

        // =========================================================================
        // 2B. MOD DÜĞMESİNİN ALTINDA: SAAT | HİCRİ TAKVİM WİDGET SEÇİCİ
        // =========================================================================
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("widget_studio_target_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudioWidgetTarget.entries.forEach { target ->
                val isSelected = selectedWidgetTarget == target
                val btnShape = RoundedCornerShape(6.dp)
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(btnShape)
                        .background(if (isSelected) primaryColor else PureWhite)
                        .border(
                            border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                            shape = btnShape
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = ripple(color = if (isSelected) Color.White else primaryColor),
                            onClick = { selectedWidgetTarget = target }
                        )
                        .padding(horizontal = 10.dp, vertical = 11.dp)
                        .testTag("widget_target_${target.id}"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (target == StudioWidgetTarget.SAAT) {
                            Icons.Default.AccessTime
                        } else {
                            Icons.Default.CalendarToday
                        },
                        contentDescription = null,
                        tint = if (isSelected) Color.White else primaryColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = target.label,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) Color.White else OnSurfaceLight
                        )
                    )
                }
            }
        }

        // =========================================================================
        // 3. SEÇİLİ WİDGET VE SEKMESİNE GÖRE DÜĞMELER VE ÇUBUKLAR
        // =========================================================================
        if (selectedWidgetTarget == StudioWidgetTarget.HICRI_TAKVIM) {
            when (selectedTab) {
                WidgetStudioTab.MOD -> HijriModTabContent(
                    context = context,
                    config = hijriConfig,
                    dayData = timeSnapshot.hijriTodayData,
                    primaryColor = primaryColor
                )
                WidgetStudioTab.SEKIL -> HijriShapeTabContent(
                    context = context,
                    config = hijriConfig,
                    primaryColor = primaryColor
                )
                WidgetStudioTab.BOYUT -> HijriSizeTabContent(
                    context = context,
                    config = hijriConfig,
                    primaryColor = primaryColor
                )
                WidgetStudioTab.GORUNUM -> HijriAppearanceTabContent(
                    context = context,
                    config = hijriConfig,
                    primaryColor = primaryColor
                )
                WidgetStudioTab.RENK -> HijriColorTabContent(
                    context = context,
                    config = hijriConfig,
                    primaryColor = primaryColor
                )
            }
        } else {
            when (selectedTab) {
                WidgetStudioTab.MOD -> {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        WidgetGroupCard(
                            primaryColor = primaryColor,
                            modifier = Modifier.testTag("widget_clock_style_card")
                        ) {
                            Text(
                                text = "Sayaç Modu",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_widget_clock_style")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("widget_clock_mode_row"),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    Triple(false, "Geri Sayım", Icons.Default.Timer),
                                    Triple(true, "Normal Saat", Icons.Default.AccessTime)
                                ).forEach { (isNormal, label, icon) ->
                                    val isSelected = config.showNormalClock == isNormal
                                    val modeShape = RoundedCornerShape(6.dp)
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(modeShape)
                                            .background(if (isSelected) primaryColor else PureWhite)
                                            .border(
                                                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                                                shape = modeShape
                                            )
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = ripple(color = if (isSelected) Color.White else primaryColor),
                                                onClick = {
                                                    WidgetPreferencesManager.update(context) {
                                                        it.copy(showNormalClock = isNormal)
                                                    }
                                                }
                                            )
                                            .padding(horizontal = 10.dp, vertical = 11.dp)
                                            .testTag(if (isNormal) "widget_clock_mode_normal" else "widget_clock_mode_countdown"),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (isSelected) Color.White else primaryColor,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = TextStyle(
                                                fontFamily = FontFamily.Default,
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) Color.White else OnSurfaceLight
                                            )
                                        )
                                    }
                                }
                            }

                            HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                            WidgetClockStyleGrid(
                                selectedStyleId = config.clockStyleId,
                                onStyleChange = { styleId ->
                                    WidgetPreferencesManager.update(context) { it.copy(clockStyleId = styleId) }
                                },
                                primaryColor = primaryColor
                            )
                        }

                        // 2. Hazır Tasarımlar (Tek dokunuşla saat stili + renk + şekil + ilerleme çubuğu kombinasyonu)
                        WidgetGroupCard(
                            primaryColor = primaryColor,
                            modifier = Modifier.testTag("widget_ready_designs_card")
                        ) {
                            Text(
                                text = "Hazır Tasarımlar",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier.testTag("subheading_widget_ready_designs")
                            )

                            val readyDesigns = remember(primaryHex) {
                                listOf(
                                    CountdownReadyDesignPreset(
                                        id = "gece_led",
                                        label = "Gece 7-Segment",
                                        clockStyle = PrayerClockStyle.LED_7_SEGMENT,
                                        bgHex = "#18191B",
                                        bgAlpha = 1f,
                                        textHex = "#FFFFFF",
                                        accentHex = "#E8C574",
                                        borderWidth = 0f,
                                        borderHex = "#FFFFFF",
                                        cornerRadius = 20f,
                                        shapeId = "kavisli",
                                        showProgressBar = true
                                    ),
                                    CountdownReadyDesignPreset(
                                        id = "lacivert_dijital",
                                        label = "Lacivert Dijital",
                                        clockStyle = PrayerClockStyle.KALIN_DIJITAL,
                                        bgHex = "#0A192F",
                                        bgAlpha = 1f,
                                        textHex = "#F8FAFC",
                                        accentHex = "#38BDF8",
                                        borderWidth = 1f,
                                        borderHex = "#1E3A5F",
                                        cornerRadius = 20f,
                                        shapeId = "kavisli",
                                        showProgressBar = true
                                    ),
                                    CountdownReadyDesignPreset(
                                        id = "zumrut_vakit",
                                        label = "Zümrüt Vakit",
                                        clockStyle = PrayerClockStyle.LED_7_SEGMENT,
                                        bgHex = "#064E3B",
                                        bgAlpha = 1f,
                                        textHex = "#ECFDF5",
                                        accentHex = "#D4AF37",
                                        borderWidth = 1f,
                                        borderHex = "#10B981",
                                        cornerRadius = 18f,
                                        shapeId = "kavisli",
                                        showProgressBar = true
                                    ),
                                    CountdownReadyDesignPreset(
                                        id = "saf_beyaz",
                                        label = "Saf Beyaz",
                                        clockStyle = PrayerClockStyle.STANDART,
                                        bgHex = "#FFFFFF",
                                        bgAlpha = 1f,
                                        textHex = "#0F172A",
                                        accentHex = primaryHex,
                                        borderWidth = 1f,
                                        borderHex = "#E2E8F0",
                                        cornerRadius = 20f,
                                        shapeId = "kavisli",
                                        showProgressBar = false
                                    ),
                                    CountdownReadyDesignPreset(
                                        id = "seffaf_cam",
                                        label = "Şeffaf Cam",
                                        clockStyle = PrayerClockStyle.KALIN_DIJITAL,
                                        bgHex = "#0F172A",
                                        bgAlpha = 0.55f,
                                        textHex = "#FFFFFF",
                                        accentHex = "#E8C574",
                                        borderWidth = 1f,
                                        borderHex = "#FFFFFF",
                                        cornerRadius = 24f,
                                        shapeId = "kavisli",
                                        showProgressBar = true
                                    ),
                                    CountdownReadyDesignPreset(
                                        id = "tema_vurgu",
                                        label = "Tema Rengi",
                                        clockStyle = PrayerClockStyle.STANDART,
                                        bgHex = primaryHex,
                                        bgAlpha = 1f,
                                        textHex = "#FFFFFF",
                                        accentHex = "#FFFBEB",
                                        borderWidth = 0f,
                                        borderHex = "#FFFFFF",
                                        cornerRadius = 22f,
                                        shapeId = "kavisli",
                                        showProgressBar = true
                                    )
                                )
                            }

                            readyDesigns.chunked(2).forEach { rowPresets ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowPresets.forEach { preset ->
                                        val isActive = config.clockStyleId == preset.clockStyle.id &&
                                            config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                                            kotlin.math.abs(config.bgAlpha - preset.bgAlpha) < 0.05f &&
                                            config.textColorHex.equals(preset.textHex, ignoreCase = true)

                                        val previewBg = WidgetPreferencesManager.parseColorSafe(preset.bgHex, Color(0xFF18191B))
                                            .copy(alpha = preset.bgAlpha.coerceAtLeast(0.45f))
                                        val previewFg = WidgetPreferencesManager.parseColorSafe(preset.textHex, Color.White)
                                        val previewAccent = WidgetPreferencesManager.parseColorSafe(preset.accentHex, Color(0xFFE8C574))
                                        val itemShape = RoundedCornerShape(8.dp)
                                        val sampleSwatchText = if (config.showNormalClock) "14:30" else "02:15"

                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(itemShape)
                                                .background(if (isActive) primaryColor else PureWhite)
                                                .border(1.dp, if (isActive) primaryColor else Color(0xFFE2E8F0), itemShape)
                                                .clickable(
                                                    interactionSource = remember { MutableInteractionSource() },
                                                    indication = ripple(color = if (isActive) Color.White else primaryColor),
                                                    onClick = {
                                                        WidgetPreferencesManager.update(context) {
                                                            it.copy(
                                                                clockStyleId = preset.clockStyle.id,
                                                                bgColorHex = preset.bgHex,
                                                                bgAlpha = preset.bgAlpha,
                                                                textColorHex = preset.textHex,
                                                                accentColorHex = preset.accentHex,
                                                                borderWidthDp = preset.borderWidth,
                                                                borderColorHex = preset.borderHex,
                                                                cornerRadiusDp = preset.cornerRadius,
                                                                shapeId = preset.shapeId,
                                                                showProgressBar = preset.showProgressBar
                                                            )
                                                        }
                                                    }
                                                )
                                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                                .testTag("widget_ready_design_${preset.id}"),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(34.dp)
                                                    .height(28.dp)
                                                    .clip(RoundedCornerShape(6.dp))
                                                    .background(previewBg)
                                                    .border(
                                                        0.75.dp,
                                                        if (preset.bgHex.equals("#FFFFFF", true)) Color(0xFFCBD5E1) else previewAccent.copy(alpha = 0.7f),
                                                        RoundedCornerShape(6.dp)
                                                    ),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = sampleSwatchText,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    style = TextStyle(
                                                        fontFamily = if (preset.clockStyle == PrayerClockStyle.LED_7_SEGMENT) FontFamily.Monospace else FontFamily.SansSerif,
                                                        fontWeight = when (preset.clockStyle) {
                                                            PrayerClockStyle.STANDART -> FontWeight.Medium
                                                            PrayerClockStyle.KALIN_DIJITAL -> FontWeight.ExtraBold
                                                            PrayerClockStyle.LED_7_SEGMENT -> FontWeight.Bold
                                                        },
                                                        fontFeatureSettings = "tnum",
                                                        fontSize = 8.5.sp,
                                                        color = previewFg
                                                    )
                                                )
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = preset.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = TextStyle(
                                                        fontFamily = FontFamily.Default,
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp,
                                                        color = if (isActive) Color.White else OnSurfaceLight
                                                    )
                                                )
                                                Text(
                                                    text = preset.clockStyle.label,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = TextStyle(
                                                        fontFamily = FontFamily.Default,
                                                        fontWeight = FontWeight.Normal,
                                                        fontSize = 10.5.sp,
                                                        color = if (isActive) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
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

            WidgetStudioTab.SEKIL -> {
                WidgetGroupCard(
                    primaryColor = primaryColor,
                    modifier = Modifier.testTag("widget_shape_card")
                ) {
                    Text(
                        text = "Widget Şekli",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_widget_shape")
                    )

                    val shapeOptions = listOf(
                        Triple("keskin", "Keskin", 0f),
                        Triple("hafif", "Hafif", 12f),
                        Triple("kavisli", "Kavisli", 20f),
                        Triple("kapsul", "Kapsül", 34f)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        shapeOptions.forEach { (id, label, radius) ->
                            val isSelected = config.shapeId == id
                            WidgetOptionChip(
                                label = label,
                                isSelected = isSelected,
                                primaryColor = primaryColor,
                                onClick = {
                                    WidgetPreferencesManager.update(context) {
                                        it.copy(shapeId = id, cornerRadiusDp = radius)
                                    }
                                },
                                modifier = Modifier.testTag("widget_shape_$id")
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Köşe Yuvarlama:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            Text(
                                text = "${config.cornerRadiusDp.roundToInt()} dp",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = primaryColor
                                )
                            )
                        }
                        SnapSlider(
                            value = config.cornerRadiusDp,
                            onValueChange = { value ->
                                val matchedShape = when {
                                    value <= 2f -> "keskin"
                                    value <= 15f -> "hafif"
                                    value <= 26f -> "kavisli"
                                    else -> "kapsul"
                                }
                                WidgetPreferencesManager.update(context) {
                                    it.copy(shapeId = matchedShape, cornerRadiusDp = value)
                                }
                            },
                            valueRange = 0f..40f,
                            snapPoint = 20f,
                            thumbColor = primaryColor,
                            activeTrackColor = primaryColor,
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Widget Yüksekliği:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            Text(
                                text = "${config.widgetHeightDp.roundToInt()} dp",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = primaryColor
                                )
                            )
                        }
                        SnapSlider(
                            value = config.widgetHeightDp,
                            onValueChange = { value ->
                                WidgetPreferencesManager.update(context) {
                                    it.copy(widgetHeightDp = value.coerceIn(110f, 196f))
                                }
                            },
                            valueRange = 110f..196f,
                            snapPoint = 166f,
                            thumbColor = primaryColor,
                            activeTrackColor = primaryColor,
                            modifier = Modifier
                                .height(24.dp)
                                .testTag("widget_height_slider")
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Widget Genişliği:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            Text(
                                text = "%${(config.widgetWidthFraction * 100f).roundToInt()}",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = primaryColor
                                )
                            )
                        }
                        SnapSlider(
                            value = config.widgetWidthFraction,
                            onValueChange = { value ->
                                WidgetPreferencesManager.update(context) {
                                    it.copy(widgetWidthFraction = value.coerceIn(0.60f, 1.0f))
                                }
                            },
                            valueRange = 0.60f..1.0f,
                            snapPoint = 0.96f,
                            thumbColor = primaryColor,
                            activeTrackColor = primaryColor,
                            modifier = Modifier
                                .height(24.dp)
                                .testTag("widget_width_slider")
                        )
                    }

                    HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                    Text(
                        text = "Dış Çerçeve",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                    val borderWidths = listOf(
                        0f to "Yok",
                        1f to "İnce",
                        2f to "Orta"
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        borderWidths.forEach { (bw, label) ->
                            val isSelected = kotlin.math.abs(config.borderWidthDp - bw) < 0.2f
                            WidgetOptionChip(
                                label = label,
                                isSelected = isSelected,
                                primaryColor = primaryColor,
                                onClick = {
                                    WidgetPreferencesManager.update(context) { it.copy(borderWidthDp = bw) }
                                }
                            )
                        }
                    }

                    HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                    Text(
                        text = "Çerçeve Parlaması",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )
                    BorderGlowSelectorRow(
                        selectedStyle = BorderGlowStyle.fromId(config.borderGlowStyleId),
                        themeColor = primaryColor,
                        onSelect = { style ->
                            WidgetPreferencesManager.update(context) {
                                it.copy(
                                    borderGlowStyleId = style.id,
                                    borderWidthDp = if (style != BorderGlowStyle.NONE && it.borderWidthDp <= 0.1f) 2f else it.borderWidthDp
                                )
                            }
                        },
                        testTagPrefix = "saat_widget",
                        compact = false
                    )
                }
            }

            WidgetStudioTab.BOYUT -> {
                WidgetGroupCard(
                    primaryColor = primaryColor,
                    modifier = Modifier.testTag("widget_size_card")
                ) {
                    Text(
                        text = "Widget Büyüklüğü",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_widget_size")
                    )

                    val sizeOptions = listOf(
                        Triple("kucuk", "Küçük", 0.85f),
                        Triple("orta", "Orta", 1.0f),
                        Triple("buyuk", "Büyük", 1.15f)
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        sizeOptions.forEach { (id, label, scaleVal) ->
                            val isSelected = config.sizePresetId == id
                            val presetHeight = when (id) {
                                "kucuk" -> 136f
                                "buyuk" -> 196f
                                else -> 166f
                            }
                            val presetWidth = when (id) {
                                "kucuk" -> 0.86f
                                "buyuk" -> 1.0f
                                else -> 0.96f
                            }
                            WidgetOptionChip(
                                label = label,
                                isSelected = isSelected,
                                primaryColor = primaryColor,
                                onClick = {
                                    WidgetPreferencesManager.update(context) {
                                        it.copy(
                                            sizePresetId = id,
                                            scaleFactor = scaleVal,
                                            widgetHeightDp = presetHeight,
                                            widgetWidthFraction = presetWidth
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("widget_size_$id")
                            )
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "İçerik Ölçeği:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            Text(
                                text = "%${(config.scaleFactor * 100f).roundToInt()}",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = primaryColor
                                )
                            )
                        }
                        SnapSlider(
                            value = config.scaleFactor,
                            onValueChange = { value ->
                                WidgetPreferencesManager.update(context) {
                                    it.copy(scaleFactor = value)
                                }
                            },
                            valueRange = 0.75f..1.25f,
                            snapPoint = 1.0f,
                            thumbColor = primaryColor,
                            activeTrackColor = primaryColor,
                            modifier = Modifier.height(24.dp)
                        )
                    }
                }
            }

            WidgetStudioTab.GORUNUM -> {
                WidgetGroupCard(
                    primaryColor = primaryColor,
                    modifier = Modifier.testTag("widget_elements_card")
                ) {
                    Text(
                        text = "Görünüm Öğeleri",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_widget_elements")
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WidgetOptionChip(
                            label = "Konum",
                            isSelected = config.showLocation,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) { it.copy(showLocation = !it.showLocation) }
                            },
                            modifier = Modifier.testTag("widget_toggle_location")
                        )
                        WidgetOptionChip(
                            label = "Tarih",
                            isSelected = config.showDate,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) { it.copy(showDate = !it.showDate) }
                            },
                            modifier = Modifier.testTag("widget_toggle_date")
                        )
                        WidgetOptionChip(
                            label = "Kalan",
                            isSelected = config.showRemainingTitle,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) {
                                    it.copy(showRemainingTitle = !it.showRemainingTitle)
                                }
                            },
                            modifier = Modifier.testTag("widget_toggle_remaining_title")
                        )
                        WidgetOptionChip(
                            label = "Saniye",
                            isSelected = config.showSeconds,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) { it.copy(showSeconds = !it.showSeconds) }
                            },
                            modifier = Modifier.testTag("widget_toggle_seconds")
                        )
                        WidgetOptionChip(
                            label = "Çubuk",
                            isSelected = config.showProgressBar,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) { it.copy(showProgressBar = !it.showProgressBar) }
                            },
                            modifier = Modifier.testTag("widget_toggle_progress")
                        )
                        WidgetOptionChip(
                            label = "Işık (Sayaç)",
                            isSelected = config.showCountdownLightDepth,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) {
                                    it.copy(showCountdownLightDepth = !it.showCountdownLightDepth)
                                }
                            },
                            modifier = Modifier.testTag("widget_toggle_light_countdown")
                        )
                        WidgetOptionChip(
                            label = "Işık (Saat)",
                            isSelected = config.showNormalClockLightDepth,
                            primaryColor = primaryColor,
                            onClick = {
                                WidgetPreferencesManager.update(context) {
                                    it.copy(showNormalClockLightDepth = !it.showNormalClockLightDepth)
                                }
                            },
                            modifier = Modifier.testTag("widget_toggle_light_clock")
                        )
                    }
                }
            }

            WidgetStudioTab.RENK -> {
                WidgetGroupCard(
                    primaryColor = primaryColor,
                    modifier = Modifier.testTag("widget_colors_card")
                ) {
                    Text(
                        text = "Renk Ayarları",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        ),
                        modifier = Modifier.testTag("subheading_widget_colors")
                    )

                    // Renklendirilecek Öğe Seçimi
                    val colorTargets = listOf(
                        "bg" to "Arka Plan",
                        "text" to "Yazı",
                        "accent" to "Çubuk",
                        "border" to "Çerçeve"
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        colorTargets.forEach { (targetId, label) ->
                            WidgetOptionChip(
                                label = label,
                                isSelected = selectedColorTarget == targetId,
                                primaryColor = primaryColor,
                                onClick = { selectedColorTarget = targetId },
                                modifier = Modifier.testTag("widget_color_target_$targetId")
                            )
                        }
                    }

                    HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                    // Katmanlar & Renk Çekmecesindeki 8 Paletli Renk Seçici
                    val currentPalette = StudioPalettes.allPalettes.getOrNull(selectedPaletteIndex)
                        ?: StudioPalettes.Palette1

                    val activeHex = when (selectedColorTarget) {
                        "text" -> config.textColorHex
                        "accent" -> config.accentColorHex
                        "border" -> config.borderColorHex
                        else -> config.bgColorHex
                    }

                    val activeSelectedColor: Color = if (selectedColorTarget == "bg" && config.bgAlpha < 0.9f) {
                        // Palette 1 cam renkleri (alpha < 0.9f) ile eşleştir
                        currentPalette.colors.firstOrNull { col ->
                            col.alpha < 0.9f && kotlin.math.abs(col.alpha - config.bgAlpha) < 0.04f
                        } ?: WidgetPreferencesManager.parseColorSafe(activeHex, Color.Black)
                    } else {
                        WidgetPreferencesManager.parseColorSafe(activeHex, Color.Black)
                    }

                    fun applyPickedColor(picked: Color) {
                        val hex = WidgetPreferencesManager.toHex(picked)
                        WidgetPreferencesManager.update(context) { cur ->
                            when (selectedColorTarget) {
                                "text" -> cur.copy(textColorHex = hex)
                                "accent" -> cur.copy(accentColorHex = hex)
                                "border" -> cur.copy(
                                    borderColorHex = hex,
                                    borderWidthDp = if (cur.borderWidthDp <= 0.1f) 1f else cur.borderWidthDp
                                )
                                else -> {
                                    val nextAlpha = when {
                                        picked.alpha < 0.9f -> picked.alpha
                                        cur.bgAlpha < 0.1f -> 1.0f
                                        else -> cur.bgAlpha
                                    }
                                    cur.copy(bgColorHex = hex, bgAlpha = nextAlpha)
                                }
                            }
                        }
                    }

                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val cubeDim = if (maxWidth < 312.dp) 20.dp else 22.dp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Renk Paletleri",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = OnSurfaceLight
                                ),
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .padding(end = 6.dp)
                            )

                            PaletteSelectorCubes(
                                selectedPalette = selectedPaletteIndex,
                                onPaletteSelected = { selectedPaletteIndex = it },
                                themeColor = primaryColor,
                                cubeSize = cubeDim
                            )
                        }
                    }

                    StudioColorCubes(
                        palette = currentPalette.colors,
                        selectedColor = activeSelectedColor,
                        onColorSelected = { col -> applyPickedColor(col) },
                        themeColor = primaryColor,
                        cubeHeight = 32.dp
                    )

                    // Arka Plan Opaklığı
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Arka Plan Opaklığı:",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp,
                                    color = Color(0xFF475569)
                                )
                            )
                            Text(
                                text = "%${(config.bgAlpha * 100f).roundToInt()}",
                                style = TextStyle(
                                    fontFamily = FontFamily.Default,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp,
                                    color = primaryColor
                                )
                            )
                        }
                        SnapSlider(
                            value = config.bgAlpha,
                            onValueChange = { alpha ->
                                WidgetPreferencesManager.update(context) { it.copy(bgAlpha = alpha) }
                            },
                            valueRange = 0f..1f,
                            snapPoint = 0.5f,
                            thumbColor = primaryColor,
                            activeTrackColor = primaryColor,
                            modifier = Modifier.height(24.dp)
                        )
                    }

                    HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

                    Text(
                        text = "Hazır Temalar",
                        style = TextStyle(
                            fontFamily = FontFamily.Default,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = OnSurfaceLight
                        )
                    )

                    val presets = remember(primaryHex) {
                        listOf(
                            WidgetColorPreset("dark", "Koyu", "#18191B", 1f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF"),
                            WidgetColorPreset("theme", "Tema", primaryHex, 1f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF"),
                            WidgetColorPreset("light", "Açık", "#FFFFFF", 1f, "#0F172A", primaryHex, 1f, "#E2E8F0"),
                            WidgetColorPreset("navy", "Gece", "#0A192F", 1f, "#F8FAFC", "#38BDF8", 1f, "#1E3A5F"),
                            WidgetColorPreset("emerald", "Zümrüt", "#064E3B", 1f, "#ECFDF5", "#D4AF37", 1f, "#10B981"),
                            WidgetColorPreset("glass", "Cam", "#0F172A", 0.55f, "#FFFFFF", "#FFFFFF", 1f, "#FFFFFF")
                        )
                    }
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            val isPresetActive = config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                                kotlin.math.abs(config.bgAlpha - preset.bgAlpha) < 0.05f &&
                                config.textColorHex.equals(preset.textHex, ignoreCase = true)
                            WidgetOptionChip(
                                label = preset.label,
                                isSelected = isPresetActive,
                                primaryColor = primaryColor,
                                onClick = {
                                    WidgetPreferencesManager.update(context) {
                                        it.copy(
                                            bgColorHex = preset.bgHex,
                                            bgAlpha = preset.bgAlpha,
                                            textColorHex = preset.textHex,
                                            accentColorHex = preset.accentHex,
                                            borderWidthDp = preset.borderWidth,
                                            borderColorHex = preset.borderHex
                                        )
                                    }
                                },
                                modifier = Modifier.testTag("widget_color_preset_${preset.id}")
                            )
                        }
                    }
                }
            }
        }
        }

        // =========================================================================
        // 4. DÜZENLEME ALANI ALTI SIFIRLAMA DÜĞMESİ (SAAT & HİCRİ TAKVİM)
        // =========================================================================
        val editorResetShape = RoundedCornerShape(6.dp)
        val editorResetRed = Color(0xFFDC2626)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(editorResetShape)
                .background(editorResetRed)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(color = PureWhite),
                    onClick = resetActiveWidget
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
                .testTag("widget_editor_reset_btn"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = null,
                tint = PureWhite,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = if (selectedWidgetTarget == StudioWidgetTarget.SAAT) {
                    "Saat Ayarlarını Varsayılana Sıfırla"
                } else {
                    "Hicri Takvim Ayarlarını Varsayılana Sıfırla"
                },
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = PureWhite
                )
            )
        }
    }
}

@Composable
internal fun WidgetGroupCard(
    primaryColor: Color,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, primaryColor.copy(alpha = 0.16f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
internal fun WidgetOptionChip(
    label: String,
    isSelected: Boolean,
    primaryColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(6.dp)
    Box(
        modifier = modifier
            .defaultMinSize(minWidth = 72.dp)
            .clip(shape)
            .background(if (isSelected) primaryColor else PureWhite)
            .border(
                border = BorderStroke(1.dp, if (isSelected) primaryColor else Color(0xFFE2E8F0)),
                shape = shape
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(color = if (isSelected) Color.White else primaryColor),
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else OnSurfaceLight
            )
        )
    }
}

@Composable
private fun WidgetClockStyleGrid(
    selectedStyleId: String,
    onStyleChange: (String) -> Unit,
    primaryColor: Color
) {
    val styles = PrayerClockStyle.entries
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        styles.chunked(3).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rowItems.forEach { clockStyle ->
                    val isSelected = selectedStyleId == clockStyle.id
                    val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
                    val bgColor = if (isSelected) primaryColor else PureWhite
                    val itemShape = RoundedCornerShape(6.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .background(bgColor)
                            .border(1.dp, borderColor, itemShape)
                            .clickable { onStyleChange(clockStyle.id) }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("widget_clock_style_${clockStyle.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PrayerClockMiniPreview(
                            style = clockStyle,
                            primaryColor = primaryColor,
                            isSelected = isSelected
                        )
                        Text(
                            text = clockStyle.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else OnSurfaceLight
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
private fun CountdownWidgetLivePreview(
    config: CountdownWidgetConfig,
    provinceName: String,
    districtName: String,
    currentDate: LocalDate,
    currentTime: LocalTime,
    nextPrayerName: String,
    formattedRemainingTime: String,
    progress: Float,
    onClockStyleChange: (String) -> Unit
) {
    val baseBgColor = WidgetPreferencesManager.parseColorSafe(config.bgColorHex, Color(0xFF18191B))
    val bgColor = baseBgColor.copy(alpha = config.bgAlpha.coerceIn(0f, 1f))
    val fgColor = WidgetPreferencesManager.parseColorSafe(config.textColorHex, Color.White)
    val accentColor = WidgetPreferencesManager.parseColorSafe(config.accentColorHex, fgColor)
    val borderColor = WidgetPreferencesManager.parseColorSafe(config.borderColorHex, Color.White)
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr")) }

    val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)
    val widthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
    val baseHeightDp = config.widgetHeightDp.coerceIn(110f, 196f).dp
    val shape = RoundedCornerShape(config.cornerRadiusDp.dp)
    val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)
    val effectiveBorderDp = if (glowStyle != BorderGlowStyle.NONE && config.borderWidthDp <= 0.1f) {
        2f
    } else {
        config.borderWidthDp
    }
    val appThemeColorInt = MaterialTheme.colorScheme.primary.toArgb()
    val clockStyle = PrayerClockStyle.fromId(config.clockStyleId)
    var swipeDir by remember { mutableIntStateOf(1) }
    var dragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(baseHeightDp)
            .drawWithContent {
                drawContent()
                if (effectiveBorderDp > 0.1f) {
                    drawComposeClosedBorderGlow(
                        shape = shape,
                        style = glowStyle,
                        strokeWidthPx = effectiveBorderDp.dp.toPx(),
                        themeColorInt = appThemeColorInt,
                        fallbackColorInt = borderColor.toArgb(),
                        alphaMultiplier = 1f,
                        insetHalfStroke = true
                    )
                }
            }
            .clip(shape)
            .background(bgColor)
            .drawBehind {
                if (config.activeLightDepthEnabled) {
                    BackgroundContrastAnalyzer.drawAdaptiveCardLightDepth(
                        drawScope = this,
                        baseBgColor = baseBgColor,
                        bgAlpha = config.bgAlpha,
                        lightCenterXFrac = 0.84f,
                        lightCenterYFrac = 0.24f
                    )
                }
            }
            .padding(
                horizontal = (16f * scale).coerceIn(10f, 22f).dp,
                vertical = (12f * scale).coerceIn(8f, 18f).dp
            )
            .testTag("widget_live_preview_box")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Üst Satır: Konum, Tarih ve "<Vakit> Vaktine Kalan Süre"
            Column(modifier = Modifier.fillMaxWidth()) {
                if (config.showLocation || config.showDate) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (config.showLocation) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "$provinceName / $districtName",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (15f * scale).coerceIn(11f, 18f).sp,
                                        color = fgColor
                                    ),
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = fgColor,
                                    modifier = Modifier.size((15f * scale).coerceIn(11f, 18f).dp)
                                )
                            }
                        } else {
                            Spacer(modifier = Modifier.weight(1f))
                        }

                        if (config.showDate) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = currentDate.format(dateFormatter),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = (11.5f * scale).coerceIn(9f, 14f).sp,
                                    color = fgColor
                                )
                            )
                        }
                    }
                }

                if (config.showRemainingTitle) {
                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = if (config.showNormalClock) {
                            "Güncel Saat • $nextPrayerName ($formattedRemainingTime)"
                        } else {
                            "$nextPrayerName Vaktine Kalan Süre"
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        style = TextStyle(
                            fontFamily = LocalTurkishFontFamily.current,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = (12.5f * scale).coerceIn(9.5f, 15f).sp,
                            color = fgColor
                        )
                    )
                }
            }

            // Orta: Gerçek Ana Sayfa Sayaç Bileşeni (Kaydırmayla Mod Değişebilir)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .pointerInput(config.clockStyleId) {
                        detectVerticalDragGestures(
                            onDragStart = { dragAccum = 0f },
                            onVerticalDrag = { _, dragAmount ->
                                dragAccum += dragAmount
                            },
                            onDragEnd = {
                                if (kotlin.math.abs(dragAccum) > 24f) {
                                    val next = if (dragAccum < 0) {
                                        swipeDir = 1
                                        PrayerClockStyle.next(config.clockStyleId)
                                    } else {
                                        swipeDir = -1
                                        PrayerClockStyle.previous(config.clockStyleId)
                                    }
                                    onClockStyleChange(next.id)
                                }
                                dragAccum = 0f
                            }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                val heightRatio = ((config.widgetHeightDp - 110f) / (196f - 110f)).coerceIn(0f, 1f)
                val baseClockH = 36f + heightRatio * 30f
                val maxClockH = (baseClockH * scale)
                    .coerceIn(28f, (config.widgetHeightDp * 0.44f).coerceAtLeast(36f))
                    .dp
                val displayedTime = if (config.showNormalClock) {
                    currentTime.format(
                        DateTimeFormatter.ofPattern(
                            if (config.showSeconds) "HH:mm:ss" else "HH:mm",
                            Locale.US
                        )
                    )
                } else {
                    formattedRemainingTime
                }
                PrayerCountdownClock(
                    formattedTime = displayedTime,
                    style = clockStyle,
                    fgPrimary = fgColor,
                    textShadow = null,
                    baseFontSize = (30f * scale).coerceIn(20f, 40f).sp,
                    swipeDirection = swipeDir,
                    isExpanded = true,
                    maxClockHeight = maxClockH
                )
            }

            // Alt: İlerleme Çubuğu
            if (config.showProgressBar) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((5.5f * scale).coerceIn(3.5f, 7.5f).dp)
                        .clip(CircleShape)
                        .background(accentColor.copy(alpha = 0.22f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0.02f, 1f))
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .background(accentColor)
                    )
                }
            }
        }
    }
}

private fun requestPinCountdownWidget(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, CountdownPrayerWidgetProvider::class.java)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, CountdownPrayerWidgetProvider::class.java).apply {
                action = CountdownPrayerWidgetProvider.ACTION_REFRESH_WIDGET
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                9901,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            appWidgetManager.requestPinAppWidget(provider, null, successCallback)
            return
        }
    }
    Toast.makeText(
        context,
        "Ana ekrana uzun basıp Widgetlar menüsünden 'Geri Sayım Sayacı' widget'ını ekleyebilirsiniz.",
        Toast.LENGTH_LONG
    ).show()
}
```

---

## Bölüm 6: Hicrî Takvim Widget Stüdyosu Bileşenleri

### 6.1. `app/src/main/java/com/example/ui/screens/HijriWidgetStudioComponents.kt`

```kotlin
package com.example.ui.screens

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Build
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.BorderGlowSelectorRow
import com.example.ui.components.SnapSlider
import com.example.ui.components.drawComposeClosedBorderGlow
import com.example.ui.theme.LocalTurkishFontFamily
import com.example.ui.theme.OnSurfaceLight
import com.example.ui.theme.PaletteSelectorCubes
import com.example.ui.theme.PureWhite
import com.example.ui.theme.StudioColorCubes
import com.example.ui.theme.StudioPalettes
import com.example.util.BackgroundContrastAnalyzer
import com.example.util.BorderGlowStyle
import com.example.util.HijriCalendarCalculator
import com.example.util.PrayerTimeCalculator
import com.example.widget.HijriCalendarWidgetProvider
import com.example.widget.HijriWidgetConfig
import com.example.widget.HijriWidgetPreferencesManager
import com.example.widget.HijriWidgetStyle
import com.example.widget.WidgetPreferencesManager
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private data class HijriReadyDesignPreset(
    val id: String,
    val label: String,
    val style: HijriWidgetStyle,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String,
    val cornerRadius: Float,
    val shapeId: String,
    val showPrayerTimes: Boolean
)

private data class HijriColorPreset(
    val id: String,
    val label: String,
    val bgHex: String,
    val bgAlpha: Float,
    val textHex: String,
    val accentHex: String,
    val borderWidth: Float,
    val borderHex: String
)

@Composable
internal fun HijriWidgetLivePreview(
    config: HijriWidgetConfig,
    dayData: HijriCalendarCalculator.HijriDayData,
    civilDate: LocalDate,
    prayerTimes: PrayerTimeCalculator.DailyPrayerTimes,
    provinceName: String,
    districtName: String,
    onLayoutStyleChange: (String) -> Unit
) {
    val baseBgColor = WidgetPreferencesManager.parseColorSafe(config.bgColorHex, Color(0xFF152536))
    val bgColor = baseBgColor.copy(alpha = config.bgAlpha.coerceIn(0f, 1f))
    val fgColor = WidgetPreferencesManager.parseColorSafe(config.textColorHex, Color.White)
    val fgSecondary = fgColor.copy(alpha = 0.80f)
    val accentColor = WidgetPreferencesManager.parseColorSafe(config.accentColorHex, Color(0xFFE8C574))
    val borderColor = WidgetPreferencesManager.parseColorSafe(config.borderColorHex, Color.White)

    val scale = config.scaleFactor.coerceIn(0.75f, 1.25f)
    val widthFraction = config.widgetWidthFraction.coerceIn(0.60f, 1.0f)
    val baseHeightDp = config.widgetHeightDp.coerceIn(110f, 196f).dp
    val shape = RoundedCornerShape(config.cornerRadiusDp.dp)
    val glowStyle = BorderGlowStyle.fromId(config.borderGlowStyleId)
    val effectiveBorderDp = if (glowStyle != BorderGlowStyle.NONE && config.borderWidthDp <= 0.1f) {
        2f
    } else {
        config.borderWidthDp
    }
    val appThemeColorInt = MaterialTheme.colorScheme.primary.toArgb()
    val layoutStyle = HijriWidgetStyle.fromId(config.layoutStyleId)
    val dateFormatter = remember { DateTimeFormatter.ofPattern("d MMMM yyyy, EEEE", Locale("tr")) }
    val yearDayIndex = remember(dayData.hijriMonth, dayData.hijriDay, dayData.hijriYear) {
        HijriCalendarCalculator.getHijriYearDayIndex(dayData.hijriMonth, dayData.hijriDay, dayData.hijriYear)
    }
    val formattedYearDay = if (yearDayIndex < 100) "0$yearDayIndex" else "$yearDayIndex"
    val hijriFullDate = "${dayData.hijriDay} ${dayData.hijriMonthName} ${dayData.hijriYear}"
    val eventNote = dayData.specialEvent ?: dayData.historicalEventTitle

    var dragAccum by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth(widthFraction)
            .height(baseHeightDp)
            .drawWithContent {
                drawContent()
                if (effectiveBorderDp > 0.1f) {
                    drawComposeClosedBorderGlow(
                        shape = shape,
                        style = glowStyle,
                        strokeWidthPx = effectiveBorderDp.dp.toPx(),
                        themeColorInt = appThemeColorInt,
                        fallbackColorInt = borderColor.toArgb(),
                        alphaMultiplier = 1f,
                        insetHalfStroke = true
                    )
                }
            }
            .clip(shape)
            .background(bgColor)
            .drawBehind {
                if (config.showLightDepth) {
                    BackgroundContrastAnalyzer.drawAdaptiveCardLightDepth(
                        drawScope = this,
                        baseBgColor = baseBgColor,
                        bgAlpha = config.bgAlpha,
                        lightCenterXFrac = 0.84f,
                        lightCenterYFrac = 0.28f
                    )
                }
            }
            .pointerInput(config.layoutStyleId) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccum = 0f },
                    onVerticalDrag = { _, dragAmount -> dragAccum += dragAmount },
                    onDragEnd = {
                        if (kotlin.math.abs(dragAccum) > 24f) {
                            val next = if (dragAccum < 0) {
                                HijriWidgetStyle.next(config.layoutStyleId)
                            } else {
                                HijriWidgetStyle.previous(config.layoutStyleId)
                            }
                            onLayoutStyleChange(next.id)
                        }
                        dragAccum = 0f
                    }
                )
            }
            .padding(
                horizontal = (14f * scale).coerceIn(9f, 20f).dp,
                vertical = (10f * scale).coerceIn(7f, 16f).dp
            )
            .testTag("hijri_widget_live_preview_box")
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = if (layoutStyle == HijriWidgetStyle.MINIMAL) Alignment.CenterVertically else Alignment.Top
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = if (config.showMoon) 10.dp else 0.dp),
                    verticalArrangement = if (layoutStyle == HijriWidgetStyle.KLASIK) {
                        Arrangement.SpaceBetween
                    } else {
                        Arrangement.Center
                    }
                ) {
                    when (layoutStyle) {
                        HijriWidgetStyle.KLASIK -> {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                if (config.showLocation) {
                                    Text(
                                        text = "$provinceName / $districtName",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (12.5f * scale).coerceIn(9.5f, 15.5f).sp,
                                            color = fgColor
                                        )
                                    )
                                }
                                if (config.showGregorianDate) {
                                    Text(
                                        text = civilDate.format(dateFormatter),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = (10.5f * scale).coerceIn(8.5f, 13f).sp,
                                            color = fgSecondary
                                        )
                                    )
                                }
                                if (config.showSpecialEvent && eventNote.isNotBlank()) {
                                    Text(
                                        text = eventNote,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (10f * scale).coerceIn(8f, 12.5f).sp,
                                            color = accentColor
                                        )
                                    )
                                }
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                if (config.showYearDay) {
                                    Row(
                                        verticalAlignment = Alignment.Bottom,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = formattedYearDay,
                                            style = TextStyle(
                                                fontFamily = FontFamily.SansSerif,
                                                fontWeight = FontWeight.ExtraLight,
                                                fontSize = (27f * scale).coerceIn(18f, 36f).sp,
                                                lineHeight = (27f * scale).coerceIn(18f, 36f).sp,
                                                color = fgColor,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            )
                                        )
                                        Text(
                                            text = ". Gün",
                                            style = TextStyle(
                                                fontFamily = LocalTurkishFontFamily.current,
                                                fontWeight = FontWeight.Light,
                                                fontSize = (11f * scale).coerceIn(8.5f, 14f).sp,
                                                color = fgSecondary,
                                                platformStyle = PlatformTextStyle(includeFontPadding = false)
                                            ),
                                            modifier = Modifier.padding(bottom = 3.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = hijriFullDate,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (15f * scale).coerceIn(11f, 19f).sp,
                                        color = fgColor
                                    )
                                )
                            }
                        }

                        HijriWidgetStyle.AY_ISIGI -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "${dayData.hijriDay}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (34f * scale).coerceIn(22f, 44f).sp,
                                        lineHeight = (34f * scale).coerceIn(22f, 44f).sp,
                                        color = accentColor,
                                        platformStyle = PlatformTextStyle(includeFontPadding = false)
                                    )
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                    Text(
                                        text = dayData.hijriMonthName,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = (15f * scale).coerceIn(11f, 19f).sp,
                                            color = fgColor
                                        )
                                    )
                                    Text(
                                        text = if (config.showYearDay) "${dayData.hijriYear} • $formattedYearDay. Gün" else "${dayData.hijriYear}",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = TextStyle(
                                            fontFamily = LocalTurkishFontFamily.current,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = (11f * scale).coerceIn(8.5f, 14f).sp,
                                            color = fgSecondary
                                        )
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            if (config.showGregorianDate) {
                                Text(
                                    text = civilDate.format(dateFormatter),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = (10.5f * scale).coerceIn(8.5f, 13f).sp,
                                        color = fgSecondary
                                    )
                                )
                            }
                            if (config.showLocation) {
                                Text(
                                    text = "$provinceName / $districtName",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (10.5f * scale).coerceIn(8.5f, 13f).sp,
                                        color = fgSecondary
                                    )
                                )
                            }
                            if (config.showSpecialEvent && eventNote.isNotBlank()) {
                                Text(
                                    text = eventNote,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (10f * scale).coerceIn(8f, 12.5f).sp,
                                        color = accentColor
                                    )
                                )
                            }
                        }

                        HijriWidgetStyle.MINIMAL -> {
                            val topLabel = listOfNotNull(
                                if (config.showLocation) "$provinceName / $districtName" else null,
                                if (config.showYearDay) "$formattedYearDay. Gün" else null
                            ).joinToString(" • ")
                            if (topLabel.isNotBlank()) {
                                Text(
                                    text = topLabel,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = (10.5f * scale).coerceIn(8.5f, 13f).sp,
                                        color = fgSecondary
                                    )
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                            }
                            Text(
                                text = hijriFullDate,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = (17f * scale).coerceIn(12f, 21f).sp,
                                    color = fgColor
                                )
                            )
                            val bottomInfo = when {
                                config.showGregorianDate && config.showSpecialEvent && eventNote.isNotBlank() ->
                                    "${civilDate.format(dateFormatter)} • $eventNote"
                                config.showGregorianDate -> civilDate.format(dateFormatter)
                                config.showSpecialEvent && eventNote.isNotBlank() -> eventNote
                                else -> ""
                            }
                            if (bottomInfo.isNotBlank()) {
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = bottomInfo,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = (10.5f * scale).coerceIn(8.5f, 13f).sp,
                                        color = if (!config.showGregorianDate && eventNote.isNotBlank()) accentColor else fgSecondary
                                    )
                                )
                            }
                        }
                    }
                }

                if (config.showMoon) {
                    val moonSizeDp = when (layoutStyle) {
                        HijriWidgetStyle.AY_ISIGI -> (56f * scale).coerceIn(38f, 68f).dp
                        HijriWidgetStyle.MINIMAL -> (46f * scale).coerceIn(32f, 56f).dp
                        HijriWidgetStyle.KLASIK -> (52f * scale).coerceIn(36f, 64f).dp
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        RealisticMoonDisc(
                            moonInfo = dayData.moonPhase,
                            hijriDay = dayData.hijriDay,
                            sizeDp = moonSizeDp,
                            onOpenDatePicker = {}
                        )
                        if (config.showMoonPhaseName) {
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = dayData.moonPhase.name,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                style = TextStyle(
                                    fontFamily = LocalTurkishFontFamily.current,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = (9.5f * scale).coerceIn(7.5f, 11.5f).sp,
                                    color = fgSecondary,
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }

            if (config.showPrayerTimes) {
                val outerCornerDp = config.cornerRadiusDp.coerceIn(0f, 40f)
                val padVDp = (10f * scale).coerceIn(7f, 16f)
                val prayerBarBottomLiftDp = (6f * scale).coerceIn(4f, 8f)
                val prayerBarCornerDp = if (outerCornerDp <= 1f) {
                    0f
                } else {
                    maxOf(outerCornerDp - (padVDp * 0.65f), outerCornerDp * 0.42f).coerceIn(0f, 18f)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = prayerBarBottomLiftDp.dp),
                    shape = RoundedCornerShape(prayerBarCornerDp.dp),
                    color = fgColor.copy(alpha = 0.12f),
                    border = BorderStroke(0.75.dp, fgColor.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 6.dp, vertical = (4.5f * scale).coerceIn(3f, 7f).dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val items = listOf(
                            "İmsak" to prayerTimes.imsakFormatted,
                            "Güneş" to prayerTimes.gunesFormatted,
                            "Öğle" to prayerTimes.ogleFormatted,
                            "İkindi" to prayerTimes.ikindiFormatted,
                            "Akşam" to prayerTimes.aksamFormatted,
                            "Yatsı" to prayerTimes.yatsiFormatted
                        )
                        items.forEachIndexed { idx, (lbl, tm) ->
                            val isAksam = idx == 4
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = lbl,
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = if (isAksam) FontWeight.Bold else FontWeight.Normal,
                                        fontSize = (8.2f * scale).coerceIn(6.8f, 10f).sp,
                                        color = if (isAksam) accentColor else fgSecondary
                                    )
                                )
                                Text(
                                    text = tm,
                                    maxLines = 1,
                                    style = TextStyle(
                                        fontFamily = LocalTurkishFontFamily.current,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = (9.8f * scale).coerceIn(8f, 12f).sp,
                                        fontFeatureSettings = "tnum",
                                        color = if (isAksam) accentColor else fgColor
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HijriModTabContent(
    context: Context,
    config: HijriWidgetConfig,
    dayData: HijriCalendarCalculator.HijriDayData,
    primaryColor: Color
) {
    val primaryHex = remember(primaryColor) { WidgetPreferencesManager.toHex(primaryColor) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // 1. Takvim Modu (Saat'teki 3 kartlı Sayaç Modu düzeni gibi)
        WidgetGroupCard(
            primaryColor = primaryColor,
            modifier = Modifier.testTag("hijri_widget_layout_style_card")
        ) {
            Text(
                text = "Takvim Modu",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_hijri_widget_style")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HijriWidgetStyle.entries.forEach { styleItem ->
                    val isSelected = config.layoutStyleId == styleItem.id
                    val borderColor = if (isSelected) primaryColor else Color(0xFFE2E8F0)
                    val bgColor = if (isSelected) primaryColor else PureWhite
                    val itemShape = RoundedCornerShape(6.dp)

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(itemShape)
                            .background(bgColor)
                            .border(1.dp, borderColor, itemShape)
                            .clickable {
                                HijriWidgetPreferencesManager.update(context) {
                                    it.copy(layoutStyleId = styleItem.id)
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 8.dp)
                            .testTag("hijri_widget_style_${styleItem.id}"),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        HijriWidgetMiniStylePreview(
                            style = styleItem,
                            dayData = dayData,
                            primaryColor = primaryColor,
                            isSelected = isSelected
                        )
                        Text(
                            text = styleItem.label,
                            style = TextStyle(
                                fontFamily = FontFamily.Default,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) Color.White else OnSurfaceLight
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 2. Hazır Tasarımlar (Tek dokunuşla stil + renk + şekil + vakit şeridi kombinasyonu)
        WidgetGroupCard(
            primaryColor = primaryColor,
            modifier = Modifier.testTag("hijri_widget_ready_designs_card")
        ) {
            Text(
                text = "Hazır Tasarımlar",
                style = TextStyle(
                    fontFamily = FontFamily.Default,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = OnSurfaceLight
                ),
                modifier = Modifier.testTag("subheading_hijri_ready_designs")
            )

            val readyDesigns = remember(primaryHex) {
                listOf(
                    HijriReadyDesignPreset(
                        id = "takvim_yapragi",
                        label = "Takvim Yaprağı",
                        style = HijriWidgetStyle.KLASIK,
                        bgHex = "#152536",
                        bgAlpha = 1f,
                        textHex = "#FFFFFF",
                        accentHex = "#E8C574",
                        borderWidth = 0f,
                        borderHex = "#FFFFFF",
                        cornerRadius = 20f,
                        shapeId = "kavisli",
                        showPrayerTimes = true
                    ),
                    HijriReadyDesignPreset(
                        id = "hilal_gece",
                        label = "Hilâl Gece",
                        style = HijriWidgetStyle.AY_ISIGI,
                        bgHex = "#0A192F",
                        bgAlpha = 1f,
                        textHex = "#F8FAFC",
                        accentHex = "#38BDF8",
                        borderWidth = 1f,
                        borderHex = "#1E3A5F",
                        cornerRadius = 20f,
                        shapeId = "kavisli",
                        showPrayerTimes = true
                    ),
                    HijriReadyDesignPreset(
                        id = "zumrut_vakit",
                        label = "Zümrüt Vakit",
                        style = HijriWidgetStyle.KLASIK,
                        bgHex = "#064E3B",
                        bgAlpha = 1f,
                        textHex = "#ECFDF5",
                        accentHex = "#D4AF37",
                        borderWidth = 1f,
                        borderHex = "#10B981",
                        cornerRadius = 18f,
                        shapeId = "kavisli",
                        showPrayerTimes = true
                    ),
                    HijriReadyDesignPreset(
                        id = "saf_beyaz",
                        label = "Saf Beyaz",
                        style = HijriWidgetStyle.MINIMAL,
                        bgHex = "#FFFFFF",
                        bgAlpha = 1f,
                        textHex = "#0F172A",
                        accentHex = primaryHex,
                        borderWidth = 1f,
                        borderHex = "#E2E8F0",
                        cornerRadius = 20f,
                        shapeId = "kavisli",
                        showPrayerTimes = false
                    ),
                    HijriReadyDesignPreset(
                        id = "seffaf_cam",
                        label = "Şeffaf Cam",
                        style = HijriWidgetStyle.AY_ISIGI,
                        bgHex = "#0F172A",
                        bgAlpha = 0.55f,
                        textHex = "#FFFFFF",
                        accentHex = "#E8C574",
                        borderWidth = 1f,
                        borderHex = "#FFFFFF",
                        cornerRadius = 24f,
                        shapeId = "kavisli",
                        showPrayerTimes = true
                    ),
                    HijriReadyDesignPreset(
                        id = "tema_vurgu",
                        label = "Tema Rengi",
                        style = HijriWidgetStyle.MINIMAL,
                        bgHex = primaryHex,
                        bgAlpha = 1f,
                        textHex = "#FFFFFF",
                        accentHex = "#FFFBEB",
                        borderWidth = 0f,
                        borderHex = "#FFFFFF",
                        cornerRadius = 22f,
                        shapeId = "kavisli",
                        showPrayerTimes = true
                    )
                )
            }

            readyDesigns.chunked(2).forEach { rowPresets ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowPresets.forEach { preset ->
                        val isActive = config.layoutStyleId == preset.style.id &&
                            config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                            kotlin.math.abs(config.bgAlpha - preset.bgAlpha) < 0.05f &&
                            config.textColorHex.equals(preset.textHex, ignoreCase = true)

                        val previewBg = WidgetPreferencesManager.parseColorSafe(preset.bgHex, Color(0xFF152536))
                            .copy(alpha = preset.bgAlpha.coerceAtLeast(0.45f))
                        val previewFg = WidgetPreferencesManager.parseColorSafe(preset.textHex, Color.White)
                        val previewAccent = WidgetPreferencesManager.parseColorSafe(preset.accentHex, Color(0xFFE8C574))
                        val itemShape = RoundedCornerShape(8.dp)

                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(itemShape)
                                .background(if (isActive) primaryColor else PureWhite)
                                .border(1.dp, if (isActive) primaryColor else Color(0xFFE2E8F0), itemShape)
                                .clickable {
                                    HijriWidgetPreferencesManager.update(context) {
                                        it.copy(
                                            layoutStyleId = preset.style.id,
                                            bgColorHex = preset.bgHex,
                                            bgAlpha = preset.bgAlpha,
                                            textColorHex = preset.textHex,
                                            accentColorHex = preset.accentHex,
                                            borderWidthDp = preset.borderWidth,
                                            borderColorHex = preset.borderHex,
                                            cornerRadiusDp = preset.cornerRadius,
                                            shapeId = preset.shapeId,
                                            showPrayerTimes = preset.showPrayerTimes
                                        )
                                    }
                                }
                                .padding(horizontal = 10.dp, vertical = 10.dp)
                                .testTag("hijri_ready_design_${preset.id}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(previewBg)
                                    .border(
                                        0.75.dp,
                                        if (preset.bgHex.equals("#FFFFFF", true)) Color(0xFFCBD5E1) else previewAccent.copy(alpha = 0.7f),
                                        RoundedCornerShape(6.dp)
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${dayData.hijriDay}",
                                    style = TextStyle(
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = previewFg
                                    )
                                )
                            }

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = preset.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.5.sp,
                                        color = if (isActive) Color.White else OnSurfaceLight
                                    )
                                )
                                Text(
                                    text = preset.style.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Default,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 10.5.sp,
                                        color = if (isActive) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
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

@Composable
private fun HijriWidgetMiniStylePreview(
    style: HijriWidgetStyle,
    dayData: HijriCalendarCalculator.HijriDayData,
    primaryColor: Color,
    isSelected: Boolean
) {
    val boxBg = if (isSelected) Color.White.copy(alpha = 0.14f) else Color(0xFFF1F5F9)
    val fg = if (isSelected) Color.White else Color(0xFF0F172A)
    val accent = if (isSelected) Color(0xFFFFFBEB) else primaryColor

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(42.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(boxBg)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        when (style) {
            HijriWidgetStyle.KLASIK -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "${dayData.hijriDay} ${dayData.hijriMonthNameShort}",
                                style = TextStyle(fontSize = 8.5.sp, fontWeight = FontWeight.Bold, color = fg),
                                maxLines = 1
                            )
                            Text(
                                text = "Takvim Yaprağı",
                                style = TextStyle(fontSize = 6.5.sp, color = fg.copy(alpha = 0.7f)),
                                maxLines = 1
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(13.dp)
                                .clip(CircleShape)
                                .background(accent)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(fg.copy(alpha = 0.18f))
                    )
                }
            }
            HijriWidgetStyle.AY_ISIGI -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = "${dayData.hijriDay}",
                            style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Bold, color = accent)
                        )
                        Column {
                            Text(
                                text = dayData.hijriMonthNameShort,
                                style = TextStyle(fontSize = 7.5.sp, fontWeight = FontWeight.Bold, color = fg),
                                maxLines = 1
                            )
                            Text(
                                text = "${dayData.hijriYear}",
                                style = TextStyle(fontSize = 6.5.sp, color = fg.copy(alpha = 0.72f)),
                                maxLines = 1
                            )
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.85f))
                    )
                }
            }
            HijriWidgetStyle.MINIMAL -> {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.Center) {
                        Text(
                            text = "${dayData.hijriDay} ${dayData.hijriMonthNameShort}",
                            style = TextStyle(fontSize = 9.sp, fontWeight = FontWeight.Bold, color = fg),
                            maxLines = 1
                        )
                        Text(
                            text = "${dayData.hijriYear} • Sade",
                            style = TextStyle(fontSize = 6.8.sp, color = fg.copy(alpha = 0.7f)),
                            maxLines = 1
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(11.dp)
                            .clip(CircleShape)
                            .background(fg.copy(alpha = 0.55f))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HijriShapeTabContent(
    context: Context,
    config: HijriWidgetConfig,
    primaryColor: Color
) {
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("hijri_widget_shape_card")
    ) {
        Text(
            text = "Widget Şekli",
            style = TextStyle(
                fontFamily = FontFamily.Default,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = OnSurfaceLight
            )
        )

        val shapeOptions = listOf(
            Triple("keskin", "Keskin", 0f),
            Triple("hafif", "Hafif", 12f),
            Triple("kavisli", "Kavisli", 20f),
            Triple("kapsul", "Kapsül", 34f)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            shapeOptions.forEach { (id, label, radius) ->
                WidgetOptionChip(
                    label = label,
                    isSelected = config.shapeId == id,
                    primaryColor = primaryColor,
                    onClick = {
                        HijriWidgetPreferencesManager.update(context) {
                            it.copy(shapeId = id, cornerRadiusDp = radius)
                        }
                    },
                    modifier = Modifier.testTag("hijri_widget_shape_$id")
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Köşe Yuvarlama:",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = Color(0xFF475569))
                )
                Text(
                    text = "${config.cornerRadiusDp.roundToInt()} dp",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = primaryColor)
                )
            }
            SnapSlider(
                value = config.cornerRadiusDp,
                onValueChange = { value ->
                    val matchedShape = when {
                        value <= 2f -> "keskin"
                        value <= 15f -> "hafif"
                        value <= 26f -> "kavisli"
                        else -> "kapsul"
                    }
                    HijriWidgetPreferencesManager.update(context) {
                        it.copy(shapeId = matchedShape, cornerRadiusDp = value)
                    }
                },
                valueRange = 0f..40f,
                snapPoint = 20f,
                thumbColor = primaryColor,
                activeTrackColor = primaryColor,
                modifier = Modifier.height(24.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Widget Yüksekliği:",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = Color(0xFF475569))
                )
                Text(
                    text = "${config.widgetHeightDp.roundToInt()} dp",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = primaryColor)
                )
            }
            SnapSlider(
                value = config.widgetHeightDp,
                onValueChange = { value ->
                    HijriWidgetPreferencesManager.update(context) {
                        it.copy(widgetHeightDp = value.coerceIn(110f, 196f))
                    }
                },
                valueRange = 110f..196f,
                snapPoint = 166f,
                thumbColor = primaryColor,
                activeTrackColor = primaryColor,
                modifier = Modifier.height(24.dp)
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Widget Genişliği:",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = Color(0xFF475569))
                )
                Text(
                    text = "%${(config.widgetWidthFraction * 100f).roundToInt()}",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = primaryColor)
                )
            }
            SnapSlider(
                value = config.widgetWidthFraction,
                onValueChange = { value ->
                    HijriWidgetPreferencesManager.update(context) {
                        it.copy(widgetWidthFraction = value.coerceIn(0.60f, 1.0f))
                    }
                },
                valueRange = 0.60f..1.0f,
                snapPoint = 0.96f,
                thumbColor = primaryColor,
                activeTrackColor = primaryColor,
                modifier = Modifier.height(24.dp)
            )
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Dış Çerçeve",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(0f to "Yok", 1f to "İnce", 2f to "Orta").forEach { (bw, label) ->
                WidgetOptionChip(
                    label = label,
                    isSelected = kotlin.math.abs(config.borderWidthDp - bw) < 0.2f,
                    primaryColor = primaryColor,
                    onClick = {
                        HijriWidgetPreferencesManager.update(context) { it.copy(borderWidthDp = bw) }
                    }
                )
            }
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Çerçeve Parlaması",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )
        BorderGlowSelectorRow(
            selectedStyle = BorderGlowStyle.fromId(config.borderGlowStyleId),
            themeColor = primaryColor,
            onSelect = { style ->
                HijriWidgetPreferencesManager.update(context) {
                    it.copy(
                        borderGlowStyleId = style.id,
                        borderWidthDp = if (style != BorderGlowStyle.NONE && it.borderWidthDp <= 0.1f) 2f else it.borderWidthDp
                    )
                }
            },
            testTagPrefix = "hicri_widget",
            compact = false
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HijriSizeTabContent(
    context: Context,
    config: HijriWidgetConfig,
    primaryColor: Color
) {
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("hijri_widget_size_card")
    ) {
        Text(
            text = "Widget Büyüklüğü",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )

        val sizeOptions = listOf(
            Triple("kucuk", "Küçük", 0.85f),
            Triple("orta", "Orta", 1.0f),
            Triple("buyuk", "Büyük", 1.15f)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            sizeOptions.forEach { (id, label, scaleVal) ->
                val presetHeight = when (id) {
                    "kucuk" -> 136f
                    "buyuk" -> 196f
                    else -> 166f
                }
                val presetWidth = when (id) {
                    "kucuk" -> 0.86f
                    "buyuk" -> 1.0f
                    else -> 0.96f
                }
                WidgetOptionChip(
                    label = label,
                    isSelected = config.sizePresetId == id,
                    primaryColor = primaryColor,
                    onClick = {
                        HijriWidgetPreferencesManager.update(context) {
                            it.copy(
                                sizePresetId = id,
                                scaleFactor = scaleVal,
                                widgetHeightDp = presetHeight,
                                widgetWidthFraction = presetWidth
                            )
                        }
                    },
                    modifier = Modifier.testTag("hijri_widget_size_$id")
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "İçerik Ölçeği:",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = Color(0xFF475569))
                )
                Text(
                    text = "%${(config.scaleFactor * 100f).roundToInt()}",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = primaryColor)
                )
            }
            SnapSlider(
                value = config.scaleFactor,
                onValueChange = { value ->
                    HijriWidgetPreferencesManager.update(context) { it.copy(scaleFactor = value) }
                },
                valueRange = 0.75f..1.25f,
                snapPoint = 1.0f,
                thumbColor = primaryColor,
                activeTrackColor = primaryColor,
                modifier = Modifier.height(24.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HijriAppearanceTabContent(
    context: Context,
    config: HijriWidgetConfig,
    primaryColor: Color
) {
    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("hijri_widget_elements_card")
    ) {
        Text(
            text = "Görünüm Öğeleri",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            WidgetOptionChip(
                label = "Ay Küresi",
                isSelected = config.showMoon,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showMoon = !it.showMoon) } },
                modifier = Modifier.testTag("hijri_widget_toggle_moon")
            )
            WidgetOptionChip(
                label = "Ay Evresi",
                isSelected = config.showMoonPhaseName,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showMoonPhaseName = !it.showMoonPhaseName) } },
                modifier = Modifier.testTag("hijri_widget_toggle_moon_phase")
            )
            WidgetOptionChip(
                label = "Milâdî Tarih",
                isSelected = config.showGregorianDate,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showGregorianDate = !it.showGregorianDate) } },
                modifier = Modifier.testTag("hijri_widget_toggle_gregorian")
            )
            WidgetOptionChip(
                label = "Yıl Günü",
                isSelected = config.showYearDay,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showYearDay = !it.showYearDay) } },
                modifier = Modifier.testTag("hijri_widget_toggle_year_day")
            )
            WidgetOptionChip(
                label = "Konum",
                isSelected = config.showLocation,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showLocation = !it.showLocation) } },
                modifier = Modifier.testTag("hijri_widget_toggle_location")
            )
            WidgetOptionChip(
                label = "Özel Gün",
                isSelected = config.showSpecialEvent,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showSpecialEvent = !it.showSpecialEvent) } },
                modifier = Modifier.testTag("hijri_widget_toggle_special")
            )
            WidgetOptionChip(
                label = "Vakitler",
                isSelected = config.showPrayerTimes,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showPrayerTimes = !it.showPrayerTimes) } },
                modifier = Modifier.testTag("hijri_widget_toggle_prayer_times")
            )
            WidgetOptionChip(
                label = "Işık Derinliği",
                isSelected = config.showLightDepth,
                primaryColor = primaryColor,
                onClick = { HijriWidgetPreferencesManager.update(context) { it.copy(showLightDepth = !it.showLightDepth) } },
                modifier = Modifier.testTag("hijri_widget_toggle_light_depth")
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun HijriColorTabContent(
    context: Context,
    config: HijriWidgetConfig,
    primaryColor: Color
) {
    val primaryHex = remember(primaryColor) { WidgetPreferencesManager.toHex(primaryColor) }
    var selectedColorTarget by remember { androidx.compose.runtime.mutableStateOf("bg") }
    var selectedPaletteIndex by remember { mutableIntStateOf(0) }

    WidgetGroupCard(
        primaryColor = primaryColor,
        modifier = Modifier.testTag("hijri_widget_colors_card")
    ) {
        Text(
            text = "Renk Ayarları",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )

        val colorTargets = listOf(
            "bg" to "Arka Plan",
            "text" to "Yazı",
            "accent" to "Vurgu",
            "border" to "Çerçeve"
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            colorTargets.forEach { (targetId, label) ->
                WidgetOptionChip(
                    label = label,
                    isSelected = selectedColorTarget == targetId,
                    primaryColor = primaryColor,
                    onClick = { selectedColorTarget = targetId },
                    modifier = Modifier.testTag("hijri_widget_color_target_$targetId")
                )
            }
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        val currentPalette = StudioPalettes.allPalettes.getOrNull(selectedPaletteIndex) ?: StudioPalettes.Palette1
        val activeHex = when (selectedColorTarget) {
            "text" -> config.textColorHex
            "accent" -> config.accentColorHex
            "border" -> config.borderColorHex
            else -> config.bgColorHex
        }
        val activeSelectedColor: Color = if (selectedColorTarget == "bg" && config.bgAlpha < 0.9f) {
            currentPalette.colors.firstOrNull { col ->
                col.alpha < 0.9f && kotlin.math.abs(col.alpha - config.bgAlpha) < 0.04f
            } ?: WidgetPreferencesManager.parseColorSafe(activeHex, Color(0xFF152536))
        } else {
            WidgetPreferencesManager.parseColorSafe(activeHex, Color(0xFF152536))
        }

        fun applyPickedColor(picked: Color) {
            val hex = WidgetPreferencesManager.toHex(picked)
            HijriWidgetPreferencesManager.update(context) { cur ->
                when (selectedColorTarget) {
                    "text" -> cur.copy(textColorHex = hex)
                    "accent" -> cur.copy(accentColorHex = hex)
                    "border" -> cur.copy(
                        borderColorHex = hex,
                        borderWidthDp = if (cur.borderWidthDp <= 0.1f) 1f else cur.borderWidthDp
                    )
                    else -> {
                        val nextAlpha = when {
                            picked.alpha < 0.9f -> picked.alpha
                            cur.bgAlpha < 0.1f -> 1.0f
                            else -> cur.bgAlpha
                        }
                        cur.copy(bgColorHex = hex, bgAlpha = nextAlpha)
                    }
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val cubeDim = if (maxWidth < 312.dp) 20.dp else 22.dp
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Renk Paletleri",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight),
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .padding(end = 6.dp)
                )
                PaletteSelectorCubes(
                    selectedPalette = selectedPaletteIndex,
                    onPaletteSelected = { selectedPaletteIndex = it },
                    themeColor = primaryColor,
                    cubeSize = cubeDim
                )
            }
        }

        StudioColorCubes(
            palette = currentPalette.colors,
            selectedColor = activeSelectedColor,
            onColorSelected = { col -> applyPickedColor(col) },
            themeColor = primaryColor,
            cubeHeight = 32.dp
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Arka Plan Opaklığı:",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, color = Color(0xFF475569))
                )
                Text(
                    text = "%${(config.bgAlpha * 100f).roundToInt()}",
                    style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = primaryColor)
                )
            }
            SnapSlider(
                value = config.bgAlpha,
                onValueChange = { alpha ->
                    HijriWidgetPreferencesManager.update(context) { it.copy(bgAlpha = alpha) }
                },
                valueRange = 0f..1f,
                snapPoint = 0.5f,
                thumbColor = primaryColor,
                activeTrackColor = primaryColor,
                modifier = Modifier.height(24.dp)
            )
        }

        HorizontalDivider(color = primaryColor.copy(alpha = 0.10f), thickness = 1.dp)

        Text(
            text = "Hazır Temalar",
            style = TextStyle(fontFamily = FontFamily.Default, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurfaceLight)
        )

        val presets = remember(primaryHex) {
            listOf(
                HijriColorPreset("celestial", "Takvim", "#152536", 1f, "#FFFFFF", "#E8C574", 0f, "#FFFFFF"),
                HijriColorPreset("dark", "Koyu", "#18191B", 1f, "#FFFFFF", "#FFFFFF", 0f, "#FFFFFF"),
                HijriColorPreset("theme", "Tema", primaryHex, 1f, "#FFFFFF", "#FFFBEB", 0f, "#FFFFFF"),
                HijriColorPreset("light", "Açık", "#FFFFFF", 1f, "#0F172A", primaryHex, 1f, "#E2E8F0"),
                HijriColorPreset("navy", "Gece", "#0A192F", 1f, "#F8FAFC", "#38BDF8", 1f, "#1E3A5F"),
                HijriColorPreset("emerald", "Zümrüt", "#064E3B", 1f, "#ECFDF5", "#D4AF37", 1f, "#10B981"),
                HijriColorPreset("glass", "Cam", "#0F172A", 0.55f, "#FFFFFF", "#E8C574", 1f, "#FFFFFF")
            )
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            presets.forEach { preset ->
                val isPresetActive = config.bgColorHex.equals(preset.bgHex, ignoreCase = true) &&
                    kotlin.math.abs(config.bgAlpha - preset.bgAlpha) < 0.05f &&
                    config.textColorHex.equals(preset.textHex, ignoreCase = true)
                WidgetOptionChip(
                    label = preset.label,
                    isSelected = isPresetActive,
                    primaryColor = primaryColor,
                    onClick = {
                        HijriWidgetPreferencesManager.update(context) {
                            it.copy(
                                bgColorHex = preset.bgHex,
                                bgAlpha = preset.bgAlpha,
                                textColorHex = preset.textHex,
                                accentColorHex = preset.accentHex,
                                borderWidthDp = preset.borderWidth,
                                borderColorHex = preset.borderHex
                            )
                        }
                    },
                    modifier = Modifier.testTag("hijri_widget_color_preset_${preset.id}")
                )
            }
        }
    }
}

internal fun requestPinHijriWidget(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val provider = ComponentName(context, HijriCalendarWidgetProvider::class.java)
        if (appWidgetManager.isRequestPinAppWidgetSupported) {
            val callbackIntent = Intent(context, HijriCalendarWidgetProvider::class.java).apply {
                action = HijriCalendarWidgetProvider.ACTION_REFRESH_HIJRI_WIDGET
            }
            val successCallback = PendingIntent.getBroadcast(
                context,
                9902,
                callbackIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            appWidgetManager.requestPinAppWidget(provider, null, successCallback)
            return
        }
    }
    Toast.makeText(
        context,
        "Ana ekrana uzun basıp Widgetlar menüsünden 'Hicri Takvim' widget'ını ekleyebilirsiniz.",
        Toast.LENGTH_LONG
    ).show()
}
```
