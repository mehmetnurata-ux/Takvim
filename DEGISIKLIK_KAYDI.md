## 1. Boş Uygulama Şablonu Dönüşümü (`Şablon`)
- Eski içerik veri dosyaları (`*Data.kt`) ve eski marka/açılış görselleri (`logo.png`, `splash_logo.png`, `splash_seal.png`, `ic_splash_icon.xml`) kaldırıldı; tüm fonksiyonel okuma, arama, kategori, hatırlatıcı, yedekleme, yan menü, hızlı erişim ve AMOLED sayaç modülleri korundu.
- `ZikirDataStore.CORE_CARD_COUNT = 0`, `HomeScreen` boş durum (`home_empty_state`), `CategoryDataStore.seedExtraVirdsIfNeeded` no-op olarak güncellendi.
- Nötr uyarlanabilir başlatıcı ikonu (`template_app_icon_1797126271239.jpg` + `mipmap-*/ic_launcher*.png`) ve logosuz beyaz açılış ekranı (`ic_splash_empty.xml`) tanımlandı.
- Uygulama adı `Şablon`, tercih/veritabanı/yedek adları ise nötr şablon adlarına (`app_main_prefs`, `app_quick_access_prefs`, `app_database`, `uygulama_yedek_*`) güncellendi.

## 2. Üçüncü Kart Görünüm Modu: Full Tuval (`canvas`) & Alt Bar Hizalaması
- `SettingAppearanceSection.kt`, `SettingFontsAndPageSection.kt`, `SettingDetailScreen.kt`:
  - `CardModeSelectorRow` içine **16:9 Modu** (`16_9`) ve **Full Mod** (`full`) yanına 3. seçenek olarak **Full Tuval** (`canvas`, `${tagPrefix}_mode_canvas`) düğmesi eklendi.
  - *Sayfa ve Kart Görünümü* altında **Ana Sayfa**, **Kayıtlarım** ve **Ezberlerim** için ayrı ayrı 3 modlu seçici (`homeCardViewMode`, `recordsCardViewMode`, `memorizationCardViewMode`) sunuldu.
- `AppBottomNavigationBar.kt`: Fazladan yukarı kaymaya neden olan `.navigationBarsPadding()` kaldırıldı.
- `HomeScreen.kt`: `cardViewMode == "canvas"` iken `VerticalPager` kenar boşluksuz (`PaddingValues(0.dp)`, `pageSpacing = 0.dp`), köşesiz (`RectangleShape`, `0.dp` gölge/köşe yarıçapı) uçtan uca tam tuval kartları sunar; kart içindeki içerik üstte `statusBar + displayCutout + 16.dp`, altta `24.dp + bottomOverlayPadding` ile korunur; tüm dikey kaydırma, takvim, bugün rozeti, kaldığın yer ve tıklama özellikleri aynen çalışır.
- `CategoryDetailScreen.kt`: **Kayıtlarım** ve **Ezberlerim** yaprak kategori ekranlarında `"canvas"` (Full Tuval) modunda uçtan uca kart görünümü, üst barı gizleyip kart rengine göre durum çubuğu kontrastını ayarlama, arama açıldığında `AppTopBar` gösterme, sağ alttaki `+` FAB düğmesini `bottomOverlayPadding` ile alt bar üstünde tutma eklendi.
- `MainActivity.kt`: `homeCardViewMode == "canvas"` ve `CategoryDetailScreen` Full Tuval aktifken `nonHomeBottomInset = 0.dp` yapılarak kartların durum ve navigasyon barı arkasına kadar taşması sağlandı; `"qa_view_mode"` hızlı eylemi `"full" -> "16_9" -> "canvas"` arasında döner.

## 3. Yan Menüden ve Yan Menü Ayarlarından Gün Kartı Düğmelerinin Kaldırılması
- `app/src/main/java/com/example/ui/quickaccess/DelailulQuickAccessCatalog.kt`:
  - `buildSideMenuItems(activeCardNumber: Int? = null)` içindeki `ZikirDataStore.getAllCardNumbers()` döngüsü kaldırılarak `emptyList()` döndürecek şekilde güncellendi; kullanılmayan `iconForCard` ve ilgili ikon/store importları temizlendi.
  - Böylece hem yüzen yan menü (`FloatingSideMenu`) hem de **Ayarlar > Yan Menü** (`SideMenuSettingsSection`) ekranında yalnızca üst kısayol düğmeleri (`Kaldığın Yerden Devam Et`, `AMOLED Sayaç`) yer alır; takvim gün kartlarının düğmeleri gösterilmez.

## 4. Kart Saati, Yatay Masaüstü Saati, 3 Modlu Üst Takvim ve Ayarlar Entegrasyonu
- `app/src/main/java/com/example/util/ClockColorPalettes.kt` (Yeni):
  - Masaüstü ve kart saati için Asil Koyu + Neon renk paletleri (`asilKoyuColors`, `vurgu2Colors`, `deskClockPalette`, `stepDeskClockColor`) ve seçili normal Miladi gün için ay evresi hesaplayıcı (`LunarPhaseCalculator`, `LunarPhaseSnapshot`) eklendi.
- `app/src/main/java/com/example/ui/components/DeskClockDisplay.kt` (Yeni):
  - `DeskClockStyle` (`STANDART`, `KALIN_DIJITAL`, `LED_7_SEGMENT`) enum'u, `DeskClockDisplay` (`contentAlignment` ve `maxHeight` bazlı otomatik ölçekleme ile Canvas tabanlı 7-Segment LED çizimi) ve ayarlar ekranı için `DeskClockMiniPreview` bileşeni eklendi.
- `app/src/main/java/com/example/ui/components/DreamCalendarHeader.kt` (Yeni):
  - Hicri takvim yerine yalnızca uygulamanın mevcut Miladi takvim konseptiyle uyumlu 3 modlu üst takvim (`CalendarHeaderStyle`: `KLASIK` "Takvim Yaprağı", `AY_ISIGI` "Hilâl & Takvim", `MINIMAL` "Sade Şerit"), Canvas tabanlı vektörel ay evresi görseli (`VectorMoonPhaseDisc`) ve `CalendarHeaderMiniPreview` eklendi.
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `deskClockStyle`, `deskClockTextColorId`, `deskClockBackgroundTheme`, `showCardClock`, `showDeskClockSeconds`, `enableLandscapeDeskClock`, `cardClockPosition` (`"sol"`, `"orta"`, `"sag"`, `"sag_alt"`), `cardClockScale` (`0.55f..1.45f`) ve `calendarHeaderStyle` kalıcı tercihleri (`AppPreferencesManager`) eklendi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt` & `app/src/main/java/com/example/ui/theme/Color.kt`:
  - Canlı dijital saat (`DeskClockDisplay`, `testTag("full_kart_clock_$cardNumber")`), tam boy/tuval kartlarda `cardClockPosition` ve `cardClockScale` ayarlarına göre kart üstünde **Sol / Orta / Sağ** veya kartın **Sağ Alt** köşesinde (varsa devam et rozetinin hemen üstünde) gösterilir; kart üstünde yer aldığında `DreamCardCalendarHeader` altındaki ayırıcı çizgi ile `Bugün` / `Rüya Kaydı` rozetinin arasında konumlanır, sağ alta alındığında gereksiz üst ayırıcı çizgi gizlenir.
  - Sol alt (ve `style_2` sol üst) gün sayacı rakamı (`full_kart_number_$cardNumber`) eski konumuna geri getirildi; sıfır dolgusu kaldırılarak (`displayCounterValue.toString()`), `CardCounterOrange` (`#FF6B35`), `FontWeight.Bold`, `64.sp` (`46.sp` yatay) kalın turuncu stiliyle güncellendi.
  - `DreamCardCalendarHeader` aktif `calendarHeaderStyle` modunu kullanacak şekilde bağlandı.
- `app/src/main/java/com/example/ui/screens/LandscapeDeskClockScreen.kt` (Yeni) & `app/src/main/java/com/example/MainActivity.kt`:
  - Telefon ana ekrandayken yatay konuma çevrildiğinde açılan tam ekran Always-On AMOLED Siyah/Beyaz masaüstü saati (`LandscapeDeskClockScreen`) eklendi; dikey kaydırma ile 3 saat stili, yatay kaydırma ile renk paleti değiştirilir, Miladi tarih + yıl günü + ay evresi + günlük rüya durumu ve gün ilerleme çubuğu gösterilir; Bugünün kartına/rüya girişine hızlı geçiş düğmeleri (`desk_clock_theme_toggle_btn`, `desk_clock_dream_entry_btn`) bulunur.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` (Yeni), `SettingsScreen.kt`, `SettingDetailScreen.kt`, `SettingFontsAndPageSection.kt`:
  - Ayarlar listesine **Masaüstü Saati** (`id = "desk_clock"`) başlığı ve canlı önizlemeli özel ayar sayfası (`DeskClockSettingsContent`: canlı hizalama/boyut önizlemesi, saat stili seçimi, Siyah/Beyaz tema, Oto + Asil Koyu + Neon renk seçici, **Kart Saati Konumu** `Sol / Orta / Sağ / Sağ Alt`, **Kart Saati Boyutu** `Küçük / Orta / Büyük` + `SnapSlider`, kart saati/saniye/yatay mod anahtarları) eklendi.
  - **Ayarlar > Sayfa ve Kart Görünümü** altına 3 modlu **Ana Sayfa Takvim Modu** (`CalendarHeaderStyleSelectorGrid`) eklendi.

## 5. Widget Stüdyosu, Masaüstü Saati Widget'ı ve Miladi Takvim Widget'ı
- `SettingsScreen.kt` & `SettingDetailScreen.kt`:
  - Ayarlar listesinde **Masaüstü Saati** (`desk_clock`) hemen altına **Widget Stüdyosu** (`id = "widgets"`, `Icons.Filled.Widgets`) eklendi.
- Ortak Stüdyo Yardımcıları (Yeni):
  - `app/src/main/java/com/example/ui/components/SnapSlider.kt`: Orta snap noktalı ve dokunsal geri bildirimli ayar kaydırıcısı.
  - `app/src/main/java/com/example/util/BorderGlowRenderer.kt` & `app/src/main/java/com/example/ui/components/BorderGlowSelector.kt`: Tema parlaması, altın, kristal beyaz, kehribar ve zümrüt çerçeve parlama stilleri (uygulama tema rengini `AppPreferencesManager` / `AppPrefStore.MAIN` üzerinden okur).
  - `app/src/main/java/com/example/util/BackgroundContrastAnalyzer.kt`: Widget yüzeyi parlaklık analizine göre uyarlanabilir ışık derinliği çizimi.
  - `app/src/main/java/com/example/ui/theme/StudioPalettes.kt`: 8 hazır renk paleti (`PaletteSelectorCubes`, `StudioColorCubes`).
- Ana Ekran Widget Motoru & Kaynakları (`app/src/main/java/com/example/widget/`, `res/layout/`, `res/xml/`, `AndroidManifest.xml`):
  - **Masaüstü Saati Widget'ı** (`ClockDeskWidgetProvider`, `ClockWidgetRenderer`, `ClockWidgetPreferencesManager`, `widget_clock_layout.xml`, `clock_widget_info.xml`): `Standart`, `Kalın Dijital` (native `TextClock`) ve `7-Segment` (canlı Canvas saniye destekli) saat stilleri, Miladi tarih, yıl günü (`348 / 365. Gün`), bugünkü rüya kaydı rozeti ve gün ilerleme çubuğu.
  - **Miladi Takvim Widget'ı** (`GregorianCalendarWidgetProvider`, `GregorianWidgetRenderer`, `GregorianWidgetPreferencesManager`, `widget_gregorian_layout.xml`, `gregorian_widget_info.xml`): Hicri takvim ve namaz vakitleri yerine uygulamanın kendi Miladi takvim konseptine uygun 3 görünüm modu (`Takvim Yaprağı`, `Hilâl & Takvim`, `Sade`), saf Canvas ay evresi diski, rüya durumu rozeti ve haftalık Miladi şerit (`Pzt..Paz` — bugün ve rüya kaydedilmiş günler vurgulu).
  - `WidgetLiveUpdater.kt` & `MainActivity.kt`: Ekran açıkken 7-Segment saniye yenilemesi, tarih/tema senkronizasyonu ve widget'a tıklandığında Bugünün kartını (`open_today_card`) doğrudan açma.
- Widget Stüdyosu Arayüzü (Yeni):
  - `WidgetStudioCommonComponents.kt`, `ClockWidgetStudioComponents.kt`, `GregorianWidgetStudioComponents.kt`, `WidgetSettingsContent.kt`: Sol üstte `Önizleme` ve sağ üstte `Sıfırla` başlık satırlı, çerçevesiz ve `204.dp` sabit yükseklikli canlı önizleme alanı, tam genişlik `Ana Ekrana Ekle` (`requestPinAppWidget`) düğmesi, `Mod | Şekil | Boyut | Görünüm | Renk` sekmeleri ve `Saat | Miladi Takvim` hedef seçicisi (`Hilâl Gece` dahil).


## 6. İnce Mono Saat Modu, Uyku Sağlığı Barı Altyapısı, Gerçek Hava Durumu ve Bluetooth Kulaklık Göstergesi
- `app/src/main/AndroidManifest.xml`:
  - Open-Meteo hava durumu ve isteğe bağlı konum tespiti için `INTERNET`, `ACCESS_NETWORK_STATE` ve `ACCESS_COARSE_LOCATION` izinleri eklendi.
- `app/src/main/java/com/example/ui/components/DeskClockDisplay.kt`, `ClockWidgetStudioComponents.kt`:
  - 4. saat modu olarak `DeskClockStyle.INCE_MONO` (`"ince_mono"`, `"İnce Mono"`) eklendi: ince monospace rakamlar (`08:26`) ve sağ üstte küçük üst-indis saniye (`43`) gösterimi; `DeskClockMiniPreview` ve ayar/stüdyo seçim gridleri 2x2 düzene alındı.
- `app/src/main/java/com/example/util/WeatherRepository.kt` (Yeni):
  - Open-Meteo Geocoding ve Forecast API üzerinden gerçek zamanlı şehir arama, cihaz konumu (`ACCESS_COARSE_LOCATION` + `Geocoder`) ile otomatik koordinat/sıcaklık çekme ve `AppPrefStore.MAIN` önbelleklemesi eklendi.
- `app/src/main/java/com/example/util/BluetoothHeadsetMonitor.kt` (Yeni):
  - `AudioManager` + `AudioDeviceCallback` ile gerçek zamanlı Bluetooth kulaklık/ses cihazı (`TYPE_BLUETOOTH_A2DP`, `TYPE_BLUETOOTH_SCO`, `TYPE_BLE_HEADSET`, `TYPE_BLE_SPEAKER`) bağlantı algılayıcısı eklendi (ekstra runtime izin gerektirmez).
- `app/src/main/java/com/example/util/SleepSessionManager.kt` (Yeni):
  - Kalıcı uyku takibi altyapısı (`IDLE`, `RUNNING`, `PAUSED`), play/pause/sıfırlama durumu, geçen süre rozeti (`8S 32D` / `HAZIR`), zaman segmentleri ve temaya/seçime göre uyku barı renk çözücüsü (`turuncu`, `tema`, `safir`, `zumrut`, `mor`, `mercan`) eklendi.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` (Yeni):
  - Kart üstünde küçük sola dayalı tarih (`Pazartesi 14`), altında canlı saat, üzerinde Play/Pause düğmeli + süre rozetli tema uyumlu uyku kapsül barı (cetvel çizgili ve zaman segmentli), alt satırında solda canlı hava durumu (`25°C`), sağda Bluetooth kulaklık bağlandığında beliren kulaklık/Bluetooth göstergesi eklendi.
- `ElementVisibilityManager.kt`, `DeskClockSettingsSection.kt` & `HomeScreen.kt`:
  - `showCardSleepBar`, `sleepBarColorId`, `showCardWeather` ve `showCardBluetooth` tercihleri eklendi; Masaüstü Saati ayarlarına **Uyku Barı Rengi**, **Hava Durumu (Şehir Arama, Hızlı Şehirler ve Otomatik Konum)** ve ilgili aç/kapa anahtarları yerleştirildi; `HomeScreen` (`style_1` ve `style_2`) kart üstü bölümü `SleepStatusHeaderPanel` ile yenilendi.

## 7. Uygulama Paket Adı (`applicationId`) Güncellemesi
- `app/build.gradle.kts`:
  - Diğer uygulamayla yükleme çakışmasını önlemek için `applicationId` değeri `"com.aistudio.delailulhayrat.xrmpvk"` yerine `"com.aistudio.ruyarehberim.kzmwtq"` olarak güncellendi (`namespace = "com.example"` korundu; `FileProvider` `${applicationId}.fileprovider` üzerinden otomatik güncellenir).

## 8. İstatistik Sayfası Kasma, Donma ve Çökme Sorunlarının Giderilmesi
- `app/src/main/java/com/example/dream/DreamCalendarManager.kt` & `DreamStatsEngine.kt`:
  - `CategoryDataStore.recordsCategories` içindeki boş 365 adet ön-ekli takvim gün kartının (`core_esma_*`) her istatistik açılışında rüya kaydı gibi taranıp her kartta tüm sembol eşleştiricisinin (`buildMatchers`) ana iş parçacığında baştan oluşturulması kaynaklı ağır donma/ANR hatası giderildi.
  - `hasRecordedDream(CustomZikir)` kontrolü eklendi; boş takvim kartları atlanır, `SymbolMatcher` listesi önbelleğe alınır (`getOrBuildMatchers`), `walkCategories` döngü koruması (`visitedCategoryIds`) ve güvenli tarih çözümü (`coerceIn` + `try/catch`) ile `ConcurrentModificationException` önleyen değişmez anlık görüntü (`captureSourceSnapshot` / `computeStatsFromSnapshot`) eklendi.
- `app/src/main/java/com/example/dream/DreamSymbolSearchEngine.kt`:
  - `PreparedSymbol` ve Türkçe kök türetme (`stemCache`) önbelleğe alındı; uzun kelimelerde üstel dallanmayı önlemek için aday sayısı ve kelime uzunluğu sınırlandırıldı.
- `app/src/main/java/com/example/dream/DreamSymbolRepository.kt`:
  - Sembol birleştirme akışına `.flowOn(Dispatchers.Default)`, `.distinctUntilChanged()` ve `.catch` hata koruması eklendi.
- `app/src/main/java/com/example/ui/screens/DreamStatsAndSymbolsScreen.kt` & `DreamSymbolBrowserScreen.kt`:
  - Tüm istatistik analizi ve sembol arama işlemleri ana UI iş parçacığından `Dispatchers.Default` arka planına taşındı; grafikte sembol filtresi seçimi tüm rüyaları tekrar taramak yerine yalnızca seri verisini anlık günceller.
  - `İstatistik & Grafik` ve `İşaret Veritabanı` sekmeleri için ayrı `LazyListState` kullanıldı; `LazyRow`/`LazyColumn` listelerinde `distinctBy { it.symbol.id }` ile yinelenen anahtar kaynaklı çökme ihtimali ortadan kaldırıldı.

## 9. Widget Stüdyosu Orijinal 8'li Renk Paleti Modülü & Köşe Yuvarlama Hazır Ayarları
- `app/src/main/java/com/example/ui/theme/StudioPalettes.kt`:
  - Orijinal 8 paletli (her biri 20 renk, toplam 160 renk) `StudioPalettes` (`Klasik`, `Canlı & Vurgu`, `Pastel & Doğa`, `Açık & Zemin`, `Metal & Antrasit`, `Vurgu & Neon`, `Sosyal & Özel`, `Doğa & Mars`), numaralı palet seçici `PaletteSelectorCubes` (`1..8`) ve `✦` cam şeffaflık seçenekli `2x10` `StudioColorCubes` ızgarası ile güncellendi.
- `app/src/main/java/com/example/ui/theme/StudioColorPickerPanel.kt` (Yeni):
  - Palet adı başlığı, `PaletteSelectorCubes`, `StudioColorCubes`, kompakt `HEX + Uygula` ve `R / G / B` kanal giriş kutularını içeren `StudioColorPickerPanel` eklendi.
- `app/src/main/java/com/example/ui/screens/WidgetStudioCommonComponents.kt` & `WidgetSettingsContent.kt`:
  - `WidgetShapeSection` içinde köşe yuvarlaklığı kaydırıcısının hemen altına 4 hazır ayar düğmesi eklendi: **Kare (0dp)**, **Hafif (12dp)**, **Yuvarlak (22dp)**, **Kapsül (36dp)** (`testTag("${testTagPrefix}_corner_preset_0/12/22/36")`).
  - `WidgetColorSection` içinde `StudioColorPickerPanel` bağlandı ve cam şeffaflık (`bgAlpha <= 0.26f`) sonrası düz renk seçildiğinde opaklığın `1.0f` olarak geri yüklenmesi sağlandı.

## 10. Masaüstü Saati ve Uyku Barı İçin 8 Palet Modülü Entegrasyonu
- `app/src/main/java/com/example/util/ClockColorPalettes.kt` & `SleepSessionManager.kt`:
  - Mevcut Masaüstü Saati renklerini (6 Asil Koyu + 7 Neon) ve Uyku Barı ön tanımlarını (`#FF6B35` Turuncu, Mavi, Yeşil, Mor, Mercan, Altın) 1. palette (`deskAndSleepPalette1` - "Saat & Uyku") toplayan 8 paletli `deskAndSleepPalettes` listesi oluşturuldu (2–8. paletler `StudioPalettes.Palette2..Palette8` ile aynıdır).
  - `resolveColorOrNull` ve `resolveBarColor` fonksiyonlarına `#RRGGBB` HEX kodlarını güvenli çözme desteği eklendi; varsayılan değerler (`"auto"` ve `"turuncu"`) ile geriye dönük ID uyumluluğu korundu.
- `app/src/main/java/com/example/ui/theme/StudioPalettes.kt` & `StudioColorPickerPanel.kt`:
  - `PaletteSelectorCubes` ve `StudioColorPickerPanel` özel palet listesi (`palettes: List<StudioPalette>`) alabilecek şekilde genişletildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Canlı önizleme kutusuna Saat ile birlikte mini **Uyku Barı** önizleme şeridi eklendi.
  - Eski ayrı renk satırları tek **Renk Ayarları** bölümünde birleştirildi; palet modülünün hemen üstüne yan yana **Masaüstü Saati** (`desk_clock_color_target_clock`) ve **Uyku Barı** (`desk_clock_color_target_sleep`) hedef seçici düğmeleri, hızlı sıfırlama çipleri (`Otomatik` / `Varsayılan Turuncu` / `Uygulama Teması`) ve cam seçeneksiz 8 paletli `StudioColorPickerPanel` yerleştirildi.

## 11. İki Sekmeli Masaüstü Saati / Uyku Barı Düzeni, Geniş Kart Önizlemesi & Bar Şekil/Opaklık Ayarları
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - Uyku barı için kalıcı tercihler eklendi: `sleepBarCornerRadiusDp` (`0f..28f`, varsayılan `16f`), `sleepBarHeightDp` (`36f..72f`, varsayılan `56f`), `sleepBarWidthFraction` (`0.60f..1.0f`, varsayılan `1.0f`), `sleepBarAlpha` (`0.15f..1.0f`, varsayılan `1.0f`).
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `HomeScreen.kt`:
  - `SleepStatusHeaderPanel` ve `SleepCapsuleTimelineBar` bileşenleri dinamik köşe kavisi, yükseklik, genişlik oranı, bar opaklığı (yarı saydamlıkta ince kenarlık + kontrast uyumlu yazı) ve açık/koyu zemin desteği (`isLightSurface`) ile güncellendi; `HomeScreen` kartlarına bağlandı.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - En üstteki canlı önizleme kutusu `216.dp+` yüksekliğinde gerçek `SleepStatusHeaderPanel` bileşeniyle büyütülerek tarih, saat (gerçek boyut/konum), uyku barı (gerçek kavis/boyut/opaklık), hava durumu ve Bluetooth görünümünü karttaki haliyle birebir yansıtır hale getirildi.
  - Önizlemenin hemen altına **Masaüstü Saati** (`desk_clock_tab_clock`) ve **Uyku Barı** (`desk_clock_tab_sleep`) ana sekmeleri eklendi; palet üstündeki fazladan hedef düğmesi kaldırıldı.
  - **Uyku Barı** sekmesine **Köşe Kavisi** (`Kare 0`, `Hafif 8`, `Yuvarlak 16`, `Kapsül 28` + Slider), **Bar Boyutu** (`İnce 42`, `Orta 56`, `Geniş 68` + Yükseklik & Genişlik Slider), **Bar Opaklığı** (`%15–%100` Slider), **8 Palet Modülü**, **Hava Durumu** ve ilgili anahtarlar yerleştirildi.

## 12. Sabit 324dp Önizleme Kapsayıcısı (1:1 Kart Akışı) & İnce Mono Saniye Hizalaması
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` & `SleepStatusHeaderPanel.kt`:
  - İçerik arası yapay boşluk ekleyen slot kısıtları kaldırılarak önizlemenin ana kart üstü (`SleepStatusHeaderPanel`) ile birebir 1:1 akması sağlandı; dış önizleme kutusu `324.dp` sabit yükseklikte tutularak alt sekmelerin kayması engellendi.
- `app/src/main/java/com/example/ui/components/DeskClockDisplay.kt`:
  - `computeSevenSegmentMetrics` ve `SevenSegmentColon` içinde iki nokta üst üste (`:`) genişliği ve nokta boyutu aktif `digitWidth` ve `digitHeight` değerlerine orantılı ölçeklenecek şekilde güncellendi.
  - `DeskClockStyle.INCE_MONO` modunda saat (`mainHm`) ve saniye (`secPart`) için `lineHeight = fontSize` sabitlendi, `mainHm` üzerinden `wrapContentHeight(unbounded = true)` kaldırıldı ve saniyenin üst boşluğu yazı boyutuna orantılı (`0.16f`) ayarlanarak sağ üstte yukarı taşması giderildi.

## 13. Tek Dokunuşta Sıfırlama, Bluetooth Önizleme Testi & Uyku Barı İç Metni Anahtarı
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `showSleepBarLabel` (`"sleep_bar_show_label"`, varsayılan `true`) tercihi ile `setSleepBarLabelVisible` ve tüm Masaüstü Saati + Uyku Barı görsel/anahtar ayarlarını fabrika varsayılanlarına döndüren `resetDeskClockAndSleepBarDefaults(context)` fonksiyonu eklendi.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `HomeScreen.kt`:
  - `SleepStatusHeaderPanel` ve `SleepCapsuleTimelineBar` bileşenlerine `showSleepBarLabel` parametresi eklendi (kapalıyken kapsül içi metinler gizlenerek yalnızca Play/Pause düğmesi, cetvel çizgileri ve zaman segmentleri sade biçimde gösterilir); `HomeScreen` kartlarına bağlandı.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Canlı önizlemenin hemen üstüne **Önizleme** başlık satırı ile sağda **BT Test** (`desk_clock_bt_preview_toggle_btn` — kulaklık bağlı olmadan önizlemede kulaklık göstergesini test eder) ve **Sıfırla** (`desk_clock_reset_defaults_btn` — varsayılanlara döndürür) düğmeleri eklendi.
  - **Uyku Barı** sekmesine **Uyku Barı İç Metni** (`desk_clock_show_sleep_label_switch`) anahtarı eklendi.

## 14. Kırmızı Önizleme Düğmeleri & Kart Tarih Etiketi Sadeleştirmesi
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Önizleme başlık satırındaki **BT Test** ve **Sıfırla** düğmeleri Widget Stüdyosu'ndaki `Sıfırla` düğmesiyle birebir aynı boyuta (`16.dp` ikon, `12.5.sp` kalın yazı, `10.dp x 6.dp` iç boşluk, `8.dp` kavis) ve kırmızı (`#DC2626`) temaya güncellendi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - Kart üzerinde büyük gün sayacı açıkken sol alttaki (ve `style_2` üstündeki) tarih başlığından (`15 ARALIK · SALI`) yinelenen gün sayısı çıkarıldı (`ARALIK · SALI`); metin `FontWeight.ExtraBold`, `14.sp`/`14.5.sp` ve tam opak beyaz (`Color.White`) yapılarak belirginleştirildi.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Uyku barının üstündeki `HAZIR` / süre rozetinin (`sleep_bar_duration_pill`) köşe yuvarlaması sabit `6.dp` yerine uyku barının `sleepBarCornerRadiusDp` değeriyle orantılı (`0..18.dp`) uyumlu hale getirildi.

## 15. Tema Uyumlu Saat Stili Ön İzleme Kartları & Çerçevesiz Widget Ayar Grubu
- `app/src/main/java/com/example/ui/components/DeskClockDisplay.kt`:
  - `DeskClockMiniPreview` içindeki gri iç zemin kaldırılarak saat rakamları doğrudan kart zemini üzerine alındı; seçili kartta rakamlar saf beyaza (`Color.White`), seçili olmayan kartta koyu tona (`#0F172A`) döner ve önizleme rakam boyutları (`23.sp` Standart/Kalın Dijital, `25.dp` 7-Segment, `21.sp` İnce Mono) büyütüldü.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` & `ClockWidgetStudioComponents.kt`:
  - Saat görünüm stili kartları seçili durumda doğrudan uygulama tema rengi (`primaryColor`) zemin + beyaz metin, seçili değilken beyaz zemin + koyu metin (`10.dp` köşe kavisi, `12.dp` dikey iç boşluk, `13.sp` başlık) olacak şekilde eşitlendi.
- `app/src/main/java/com/example/ui/screens/WidgetStudioCommonComponents.kt`:
  - `WidgetGroupCard` etrafındaki `Card` çerçevesi ve gölgesi kaldırılarak ayar grubu doğrudan sayfa zemininde düz `Column` olarak düzenlendi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - Tam boy / tuval kartlardaki büyük gün sayacı rakamı (`full_kart_number_$cardNumber`, hem `style_1` hem `style_2`) sabit `CardCounterOrange` yerine seçili uyku barı rengiyle (`sleepBarColor`) senkronize edildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` (Renk Hızlı Seçim Düğmeleri & Palet Sıralaması):
  - **Saat Yazı Rengi** (`Otomatik (Zemine Göre)` + etiket kutusu) ve **Uyku Barı Rengi** (`Varsayılan Turuncu`, `Uygulama Teması`) düğmeleri diğer ayar düğmeleriyle aynı `RoundedCornerShape(6.dp)` köşe kavisine, `10.dp` dikey iç boşluğa, seçili durumda tam `primaryColor` zemin ve beyaz (`PureWhite`) metin stiline eşitlendi.
  - Renk seçimi yapılırken canlı önizlemenin ekranda görünür kalması için **Saat Yazı Rengi** ve **Uyku Barı Rengi** 8 palet modülleri ilgili sekmelerin en üst sırasına (canlı önizlemenin hemen altına) taşındı.

## 16. Tek Sıra Kompakt 4 Saat Stili Ön İzlemesi & Palet Üstü Konumlandırma
- `app/src/main/java/com/example/ui/components/DeskClockDisplay.kt`:
  - `DeskClockMiniPreview` içine `compact: Boolean = false` parametresi eklendi (`22.dp` yükseklik; Standart/Kalın Dijital `16.sp`, 7-Segment `8.5x17.dp`, İnce Mono `14.5.sp` + `7.5.sp`).
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` & `ClockWidgetStudioComponents.kt`:
  - `DeskClockStyleSelectorGrid` ve `ClockWidgetModContent` içindeki 4 saat stili kartı (`Standart`, `Kalın Dijital`, `7-Segment`, `İnce Mono`) `chunked(2)` yerine tek yatay `Row` (`spacedBy(6.dp)`, `RoundedCornerShape(8.dp)`, `10.5.sp` başlık, `compact = true`) içine sığdırıldı.
  - `Saatler` sekmesinde **1. Saat Görünüm Stili** tek sıra olarak doğrudan **2. Saat Yazı Rengi** 8-palet modülünün üstüne konumlandırıldı.

## 17. Masaüstü Saati & Uyku Barı İçin "Stil | Renk" Alt Sekmeleri
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - `selectedClockSubTab` ve `selectedSleepSubTab` (`"style"` / `"color"`) durumları eklendi.
  - Ana sekmelerin (`Masaüstü Saati` | `Uyku Barı`) hemen altına yumuşak çerçeveli (`RoundedCornerShape(8.dp)`) ama düğmeleri kapsül olmayan keskin-yumuşak **`RoundedCornerShape(6.dp)`** köşeli **Stil** (`Icons.Default.Tune`) ve **Renk** (`Icons.Default.Palette`) alt sekme düğmeleri (`desk_clock_sub_tabs`) eklendi.
  - **Stil** alt sekmesinde saat görünüm stilleri, konum, boyut, zemin, köşe kavisi, bar boyutu/opaklığı, hava durumu ve anahtarlar; **Renk** alt sekmesinde ise doğrudan canlı önizlemenin hemen altında 8-palet renk modülü gösterilerek kaydırmadan önizleme üzerinde anlık renk seçimi sağlandı.

## 18. Bugün Dışındaki Kartlarda Üst Hiza Kaymasının Düzeltilmesi
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Bugün dışındaki kartlarda sağ üstte çıkan **Bugün** düğmesinin (`card_top_jump_today_btn`) `Surface(onClick = ...)` kaynaklı `48.dp` minimum dokunma yüksekliğinin üst tarih satırını ve altındaki saat/uyku barı/hava durumu öğelerini ~30dp aşağı itmesi giderildi.
  - Panel `Box` içine alınarak **Bugün** düğmesi (`minimumInteractiveComponentSize()` korunarak) `Alignment.TopEnd` katmanına taşındı; böylece tüm kartların üst öğeleri birebir aynı dikey hizada sabitlendi.

## 19. "Sensörler ve Hava Durumu" Ayar Sayfası & Uyku Barı Sadeleştirmesi
- `app/src/main/java/com/example/ui/screens/SettingsScreen.kt` & `SettingDetailScreen.kt`:
  - Ana Ayarlar listesine `"sensors_weather"` kimliğiyle **Sensörler ve Hava Durumu** (`Icons.Filled.Sensors`) kategorisi eklendi ve detay sayfasına bağlandı.
- `app/src/main/java/com/example/ui/screens/SensorsAndWeatherSettingsSection.kt` (Yeni Dosya):
  - Masaüstü Saati sayfasıyla birebir aynı **Önizleme | BT Test | Sıfırla** başlık satırı ve `324.dp` sabit yükseklikli 1:1 canlı kart üstü önizlemesi (`sensors_weather_live_preview`) eklendi.
  - Önizlemenin altına **Hava Durumu** (`WeatherSettingsCard`: Kartta Hava Durumu, güncel durum özeti, cihaz konumu, şehir arama, hızlı şehirler) ve **Sensör & Bluetooth** (`Bluetooth Kulaklık Göstergesi` anahtarı + canlı Bluetooth, Konum Erişimi ve Uyku Oturumu durum kartları) sekmeleri yerleştirildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` & `ElementVisibilityManager.kt`:
  - `WeatherSettingsCard` ve `Bluetooth Kulaklık Göstergesi` anahtarı `Uyku Barı > Stil` altından kaldırılarak yalnızca bar ayarları bırakıldı; `resetSensorsAndWeatherDefaults(context)` eklendi.
- `app/src/main/java/com/example/ui/screens/SensorsAndWeatherSettingsSection.kt` (Sabit Özet Yüksekliği):
  - `weather_status_summary_card` sağ tarafındaki yükleme göstergesi ve yenile düğmesi sabit `48.dp` `Box` içine alınarak hızlı şehir seçimi sırasında panelin yukarı-aşağı kayması engellendi.

## 20. Navigasyon Barı Ayarlarının Tek Başlıkta Toplanması, Yeni Bar Stilleri & Şeffaf Overlay Mimarisi
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `navBarStyle` (`"classic"` | `"spotlight"`), `navBarShape` (`"full"` | `"floating"`), `navBarColorId` (5 küp `OverlaySurfaceStyle` anahtarı), `showNavSpotlightBeam`, setter'lar, `normalizeNavBarSurfaceKey` ve 6 sekmeyi sıfırlayan `resetNavBarDefaults(context)` eklendi.
- `app/src/main/java/com/example/ui/components/AppBottomNavigationBar.kt`:
  - `LocalBottomNavOverlayHeight`, 5 yüzey stili (`MATTE_LIGHT`, `FROSTED_LIGHT`, `FULL_GLASS`, `FROSTED_DARK`, `MATTE_DARK`) çözümleyicisi (`resolveNavBarColors`), `Işık Huzmeli` üst gösterge + spot ışığı konisi, `Yüzen Kapsül` (`18.dp`) formu ve `isPreview` modu eklendi; uygulamanın mevcut 6 görünür sekmesi (`Ana Sayfa`, `Kayıtlar`, `Ezberler`, `İstatistik`, `Arama`, `Ayarlar`) korundu.
- `app/src/main/java/com/example/ui/screens/NavBarSettingsSection.kt` (Yeni Dosya):
  - Sabit `96.dp` canlı önizleme + `Varsayılan` sıfırlama düğmesi, `Navigasyon Barı Stili` (`Klasik Görünüm` / `Işık Huzmeli`), `İkon Spot Işığı` anahtarı, `Bar Yerleşimi` (`Tam Genişlik` / `Yüzen Kapsül`), `Navigasyon Barı Modları` (`56/50/46 dp`), 5 küp yüzey rengi ve boşluksuz/etiketsiz 1:1 6 sekme göster/gizle şeridi (`NavBarItemsToggleStrip`) oluşturuldu.
- `app/src/main/java/com/example/ui/screens/SettingsScreen.kt` & `SettingDetailScreen.kt`:
  - Ayarlar ana listesine `"nav_bar"` (`Navigasyon Barı`, `Icons.Filled.SpaceDashboard`) kategorisi eklendi ve detay sayfasına bağlandı.
- `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`:
  - Dağınık duran eski `"Navigasyon Barı"` ve `"Navigasyon Barı Modları"` bölümleri ve kullanılmayan ikon importları temizlendi.
- `app/src/main/java/com/example/MainActivity.kt` & Alt Boşluk Senkronizasyonu (`HomeScreen.kt`, `CategoryDetailScreen.kt`, `UnifiedSearchResultsScreen.kt`, `CategoryScreens.kt`, `DreamStatsAndSymbolsScreen.kt`, `DreamSymbolBrowserScreen.kt`, `HatimTrackerDialog.kt`, `SettingsScreen.kt`, `SettingDetailScreen.kt`, `EmptyScreen.kt`):
  - `nonHomeBottomInset` kırpması kaldırılıp kök içerik katmanı tam boy açıldı (`CompositionLocalProvider(LocalBottomNavOverlayHeight provides bottomNavOverlayHeight)`); tüm kaydırılabilir listeler, pager'lar ve FAB alt boşlukları `bottomNavOverlayHeight` / `LocalBottomNavOverlayHeight.current` ile hizalandı.

## 21. Tam Cam & Saydam Navigasyon Barında Dinamik Zemin Kontrastı Sistemi
- `app/src/main/java/com/example/ui/components/AppBottomNavigationBar.kt`:
  - `backdropColor: Color = PureWhite` parametresi, alfa harmanlama (`compositeOver`) ve WCAG kontrast hesaplayıcısı (`contrastRatio`) eklendi.
  - Saydam (`Tam Cam`, `Buzlu Açık`, `Buzlu Koyu`) ve koyu bar modlarında ikonlar, spot ışığı konisi, üst gösterge çizgisi ve cam kenarlık seçili tema rengiyle bileşik yüzeyin kontrastını ölçer; kontrast `< 3.0f` olduğunda `animateColorAsState` ile yumuşak geçişle koyu zeminde net beyaza (`Color.White`), açık zeminde koyu renge (`OnSurfaceLight`) otomatik dönüşür.
- `app/src/main/java/com/example/MainActivity.kt` & `app/src/main/java/com/example/ui/screens/CategoryDetailScreen.kt`:
  - Ana Sayfa Full Tuval ve Kayıtlar/Ezberler Full Tuval kart geçişlerinde (özel kapak görselleri dahil ve dikey kaydırma sırasında komşu kart rengiyle `lerp` edilerek) aktif alt zemin rengi gerçek zamanlı olarak `AppBottomNavigationBar`'a iletildi.
- `app/src/main/java/com/example/ui/screens/NavBarSettingsSection.kt`:
  - `Canlı Önizleme` başlığına **Açık Zemin / Koyu Zemin** geçiş düğmesi eklenerek her iki zemindeki dinamik ikon dönüşümünün ayarlar içinden canlı test edilebilmesi sağlandı.

## 22. Kalan "Rüya Rehberim" Metin ve Etiket Kalıntılarının "Takvim & Not" Temasına Uyarlanması (Görünüm Korunarak)
- `app/src/main/java/com/example/ui/screens/AboutSettingsSection.kt`:
  - Hakkında ana kartındaki, sürüm satırındaki, sürüm toast bildirimindeki ve uygulama paylaşım metnindeki `"Rüya Rehberim"` ifadeleri `"Takvim & Not"` olarak güncellendi.
- `app/src/main/java/com/example/widget/ClockWidgetRenderer.kt` & `GregorianWidgetRenderer.kt`:
  - Widget üzerindeki `"Rüya Kaydı Var"` durum rozeti `"Not Kaydı Var"` olarak güncellendi.
- `app/src/main/java/com/example/ui/screens/ClockWidgetStudioComponents.kt` & `GregorianWidgetStudioComponents.kt`:
  - Widget Stüdyosu önizlemelerindeki `"Rüya Kaydı Var"` rozeti `"Not Kaydı Var"`, görünüm öğesi çipindeki `"Rüya Durumu"` etiketi ise `"Not Durumu"` olarak güncellendi.
- `app/src/main/java/com/example/ui/components/ReaderNavigationDialogs.kt`:
  - Okuyucu içi arama penceresindeki alt başlık, boş durum yönergesi ve sonuç sayısı metinlerindeki `"Rüya İşaretleri"` / `"rüya işareti"` kalıntıları `"Kayıtlı İfadeler"` / `"kayıt"` şeklinde güncellendi.
- `app/src/main/java/com/example/ui/screens/DreamSymbolBrowserScreen.kt`, `DreamSymbolDialogs.kt`, `app/src/main/java/com/example/dream/DreamSymbolModels.kt` & `DreamSymbolRepository.kt`:
  - Kalan kullanıcıya dönük `"Rüya Rehberim"`, `"rüya cümleni"`, `"rüyalarında"`, `"Rüya İfadesinden"` ve `"kişisel rüya işareti"` metinleri not/takvim konseptiyle uyumlu hale getirildi.
- `metadata.json`, `app/src/main/res/values/strings.xml`, `NavigationItem.kt`, `MainActivity.kt`, `SettingDetailScreen.kt`, `BackupRestoreManager.kt`, `HomeScreen.kt`, `DreamCalendarManager.kt`, `LandscapeDeskClockScreen.kt`, `CategoryPlacementScreen.kt` & `DreamStatsAndSymbolsScreen.kt`:
  - Önceki oturum geri yüklemesinde `"Rüya Rehberim"` haline dönen uygulama adı, alt gezinme sekme başlıkları (`Aylık Notlar`, `Özel Notlarım`, `Takvim Özeti`, `Gün Takibi`), ana sayfa rozeti (`Not Kaydı`), yatay masaüstü saati, istatistik metinleri ve kategori başlıkları (`$month Notları` / `Özel günler ve kişisel notlarım`) mevcut görünüm düzeni korunarak eksiksiz `"Takvim & Not"` durumuna geri getirildi.

## 23. Aylık Notlar & Özel Notlarım Sekmelerindeki Eski "Zikir / Kayıtlarım / Ezberlerim" Metinlerinin "Not" Konseptine Uyarlanması
- `app/src/main/java/com/example/ui/screens/CategoryScreens.kt` & `CategoryPlacementScreen.kt`:
  - `CategoryCardItem`, `CategoryDetailHeaderCard` ve `CategoryButton` kategori kartları üzerindeki `"${category.zikirs.size} Zikir"` sayacı `"${category.zikirs.size} Not"` olarak güncellendi.
  - `CategoryListScreen` arama boş durum metni (`"eşleşen kategori veya not bulunamadı."`) ve `CategoryPlacementScreen` sekme/boş durum etiketleri (`Aylık Notlar`, `Özel Notlar`, `"Henüz aylık not kategorisi yok"`, `"Henüz özel not kategorisi yok"`) güncellendi.
- `app/src/main/java/com/example/MainActivity.kt`:
  - Aşağı çekme üst başlık kartları (`CategoryListHeaderCard`) `"Aylık Notlar kategorileri"` ve `"Özel Notlarım kategorileri"` olarak güncellendi.
- `app/src/main/java/com/example/ui/screens/CategoryDetailScreen.kt` & `EditZikirScreen.kt`:
  - Kategori detayındaki `"ZİKİRLER (N)"` alt başlığı `"NOTLAR (N)"`, boş durum ve arama metinleri (`"Henüz eklenmiş bir not yok"`, `"Sağ alttaki + butonuna basarak yeni not ekleyin"`), yedek kart başlıkları (`"$cardNumber. Not"`), kategori silme onayı (`"tüm notları"`), FAB açıklaması (`"Yeni Not Ekle"`), üst bar yedek başlığı (`"Aylık Notlar"` / `"Özel Notlarım"`) ve `EditZikirScreen` üst başlığı (`"NOTU DÜZENLE"` / `"YENİ NOT"`) güncellendi.
- `UnifiedSearchResultsScreen.kt`, `SettingFontsAndPageSection.kt`, `NavBarSettingsSection.kt`, `DelailulQuickAccessCatalog.kt`, `BackupRestoreManager.kt`, `BackupSettingsSection.kt`, `ReaderScreen.kt` & `ZikirNotificationReceiver.kt`:
  - Arama sonuç rozeti (`Aylık Notlar` / `Özel Notlarım`), sayfa görünümü ayar başlıkları (`Not Ekleme Düğmesini Göster`), navigasyon ayar yuvaları, hızlı erişim öğesi, yedekleme özetleri ve bildirim kanalı adları görünüm düzeni bozulmadan `"Not / Aylık Notlar / Özel Notlarım"` konseptiyle eşitlendi.

## 24. Takip Barı ve Sensörler Sayfası + Bağımsız Hava Durumu Ayar Sayfası
- `app/src/main/java/com/example/util/TrackerSessionManager.kt`:
  - Kart içi etkileşimli takip barı için zamanlayıcı, oturum durumları (`IDLE`, `RUNNING`, `PAUSED`), segment kaydı ve bar/sayaç renk çözümleyici (`resolveBarColor`) eklendi (`AppPreferencesManager.prefs(context, AppPrefStore.MAIN)` ile kalıcı).
- `app/src/main/java/com/example/ui/components/TrackerStatusHeaderPanel.kt` & `CardVisualDepthOverlay.kt`:
  - `TrackerStatusHeaderPanel`, `TrackerCapsuleTimelineBar` ve `CardBluetoothIndicator` bileşenleri ile `CardGlassHorizontalDivider` / `CardEditorialVerticalAccent` yardımcı bileşenleri eklendi.
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `TrackerBarScope` (`Tümü`, `Ana Sayfa`, `Aylık Not`, `Özel Not`) ve `TrackerBarSectionConfig` eklendi; kapsam bazlı ayırıcı modu (`bar` / `divider`), bar & sayaç renkleri (`trackerBarColorId`, `counterColorId`), köşe kavisi, boyut, genişlik, opaklık, etiket ve Bluetooth kulaklık göstergesi ayarları kalıcı hale getirildi. Bağımsız Hava Durumu sayfası için `resetWeatherDefaults(context)` eklendi.
- `app/src/main/java/com/example/ui/screens/TrackerBarSettingsSection.kt` & `SensorsAndWeatherSettingsSection.kt`:
  - **Takip Barı ve Sensörler** (`TrackerBarSettingsContent`): Canlı kart önizlemesi, **BT Test** & **Sıfırla** düğmeleri, 4 kapsam seçicisi, **Ayırıcı Çizgi / Takip Barı** seçimi, **Stil | Renk** alt sekmeleri (`Tümü | Bar | Sayaç` + 8'li `StudioColorPickerPanel`) ve Bluetooth kulaklık sensör kartı oluşturuldu.
  - **Hava Durumu** (`WeatherSettingsContent`): Eski `Sensörler ve Hava Durumu` sayfasından ayrılarak canlı önizleme, Sıfırla düğmesi, kartta hava durumu anahtarı, GPS konum yenileme ve şehir arama/hızlı seçim kartıyla bağımsız ayar sayfasına dönüştürüldü.
- `app/src/main/java/com/example/ui/screens/SettingsScreen.kt` & `SettingDetailScreen.kt`:
  - Ayarlar menüsüne **Takip Barı ve Sensörler** (`id = "tracking_bar_sensors"`) ve **Hava Durumu** (`id = "weather"`) kategorileri eklenip yönlendirildi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt` & `CategoryDetailScreen.kt`:
  - Ana Sayfa (`TrackerBarScope.HOME`), Aylık Notlar (`TrackerBarScope.RECORDS`) ve Özel Notlar (`TrackerBarScope.MEMORIZATION`) tam kart/tuval görünümlerinde `TrackerStatusHeaderPanel`, `CardGlassHorizontalDivider`, `CardBluetoothIndicator` ve bağımsız `cardCounterColor` entegrasyonları tamamlandı.

## 25. Takip Barı ve Hava Durumu Sayfalarında Saatli 1:1 Ortak Kart Önizlemesi
- `app/src/main/java/com/example/ui/components/CardVisualDepthOverlay.kt`:
  - `CardGlassHorizontalDivider` bileşenine `color: Color = Color.White` parametresi eklendi; açık/beyaz önizleme zeminlerinde koyu ayırıcı çizgi çizilmesi sağlandı.
- `app/src/main/java/com/example/ui/screens/TrackerBarSettingsSection.kt`:
  - `SharedCardLivePreviewBox` (`348.dp` sabit yükseklik) oluşturuldu: masaüstü saati zemini (`siyah` / `beyaz`), aktif saat stili/rengi/boyutu/konumu (`sag_alt` dahil), tarih satırı, canlı hava durumu rozeti, Bluetooth kulaklık göstergesi, Takip Barı / Ayırıcı Çizgi ve alt gün sayacı önizlemede birebir gösterilir.
  - `TrackerBarSettingsContent` içine `WeatherRepository` yükleme/yenileme ve `SharedCardLivePreviewBox` bağlandı.
- `app/src/main/java/com/example/ui/screens/SensorsAndWeatherSettingsSection.kt`:
  - `WeatherSettingsContent` üst bölümü **Önizleme | BT Test | Sıfırla** başlık satırı ve `SharedCardLivePreviewBox` ile güncellenerek Takip Barı ve Sensörler sayfasındaki önizlemeyle birebir (1:1) aynı hale getirildi.

## 26. Eski Tek Bar Düzenine Dönüş, "Uyku Barı" -> "Takip Barı" İsimlendirmesi & 1:1 Hava Durumu Önizlemesi
- **Kaldırılan Dosyalar:** Yanlışlıkla eklenen ikinci takip barı sistemi (`TrackerBarSettingsSection.kt`, `TrackerStatusHeaderPanel.kt`, `TrackerSessionManager.kt`) tamamen kaldırıldı.
- `app/src/main/java/com/example/ui/screens/SettingsScreen.kt` & `SettingDetailScreen.kt`:
  - Ayarlar listesinden `"tracking_bar_sensors"` (`Takip Barı ve Sensörler`) kategorisi ve yönlendirmesi kaldırıldı; bağımsız `"weather"` (`Hava Durumu`) sayfası ve `"desk_clock"` (`Masaüstü Saati`) sayfası korundu.
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `TrackerBarScope`, `TrackerBarSectionConfig` ve ikinci bar tercihleri temizlendi; `setCardBluetoothVisible`, `showCardSleepBar`, `sleepBar*`, `showCardWeather` ve `resetDeskClockAndSleepBarDefaults` / `resetWeatherDefaults` ile sade eski yapı geri getirildi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt` & `CategoryDetailScreen.kt`:
  - Kart üstündeki çift bar kaldırılarak `HomeScreen` üzerinde yalnızca tek `SleepStatusHeaderPanel` ve `CardGlassHorizontalDivider` düzeni geri yüklendi; `CategoryDetailScreen` kategori kart numaraları eski `CardCounterOrange` düzenine döndürüldü.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `app/src/main/java/com/example/util/ClockColorPalettes.kt`:
  - Kullanıcıya görünen tüm `"Uyku"` / `"Uyku Barı"` ifadeleri (`Takip · Aktif`, `Takip · Duraklatıldı`, `Takip`, `Takip Oturumunu Sıfırla`, `Takip Oturumunu Duraklat/Başlat`, `TAKİP BARI · BAŞLAT`, `"Saat & Takip"`, `"Takip Turuncu"`) **Takip Barı** olarak güncellendi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt` & `SensorsAndWeatherSettingsSection.kt`:
  - Masaüstü Saati ayarlarındaki `"Uyku Barı"` sekmesi, renk/görünürlük başlıkları ve iç metin anahtarı **Takip Barı** olarak yeniden adlandırıldı; `Takip Barı > Stil` altına **Kartta Bluetooth Kulaklık Göstergesi** anahtarı eklendi.
  - Ortak `DeskClockAndTrackerLivePreviewBox` (`324.dp`) çıkarılarak bağımsız **Hava Durumu** (`WeatherSettingsContent`) sayfasının önizlemesi **Masaüstü Saati** önizlemesiyle birebir (1:1) aynı hale getirildi.

## 27. Yan Menüden Geçişli Takvim Modları (Günlük / Haftalık / Aylık / Yıllık)
- `app/src/main/java/com/example/dream/DreamCalendarManager.kt`:
  - `HomeCalendarMode` (`DAILY`, `WEEKLY`, `MONTHLY`, `YEARLY`) ve dönem meta modelleri (`WeeklyCalendarDaySlot`, `WeeklyCalendarCardMeta`, `MonthlyCalendarDaySlot`, `MonthlyCalendarCardMeta`, `YearlyCalendarCardMeta`) eklendi.
  - Standart Pazartesi–Pazar takvim haftası bazlı `buildWeeklyCards` (**52–53 kart**), `buildMonthlyCards` (**12 kart**, `Ocak`..`Aralık`) ve `buildYearlyCard` (**1 kart**, 12 mini ay) üreticileri ile mevcut hafta/ay indeks yardımcıları eklendi.
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - Seçili takvim görünüm modunu kalıcı olarak saklayan `homeCalendarMode` (`"home_calendar_mode"`, `AppPrefStore.MAIN`) ve `setHomeCalendarMode` eklendi.
- `app/src/main/java/com/example/ui/quickaccess/DelailulQuickAccessCatalog.kt` & `SideMenuModule.kt`:
  - Yan menüde üst kısayolların (*Devam Et*, *AMOLED Sayaç*) hemen altına **Günlük**, **Haftalık**, **Aylık** ve **Yıllık** mod düğmeleri (`SIDE_MODE_*`) ve `parseCalendarModeFromSideMenuId` eklendi; aktif mod tüm koyu/açık yan menü stillerinde tema rengiyle vurgulanır.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `HomeCalendarPeriodCards.kt` (Yeni):
  - `SleepStatusHeaderPanel` dönem başlığı ve hızlı dönüş (*Bu Hafta* / *Bu Ay*) desteğiyle genişletilerek haftalık, aylık ve yıllık kartların üst kısmında da canlı **Saat + Takip Barı + Hava Durumu + Bluetooth** düzeninin korunması sağlandı.
  - `WeeklyCalendarCardGrid` (7 günlük etkileşimli satırlar + not önizlemesi), `MonthlyCalendarCardGrid` (7 sütunlu tam ay tablosu + not noktaları), `YearlyCalendarCardGrid` (12 mini ay tablosu) ve `PeriodDaysQuickPickerDialog` (yıllık moddan veya 16:9 dönem kartlarından doğrudan güne tıklayıp not açma penceresi) oluşturuldu.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt` & `MainActivity.kt`:
  - Ana sayfa kart sayısı seçili moda göre otomatik **365/366**, **52–53**, **12** veya **1** karta güncellenir; yan menüden mod değiştirildiğinde veya uygulama açıldığında ilgili bugünkü güne/haftaya/aya otomatik odaklanılır, **Full**, **Full Tuval** ve **16:9** görünümlerinin tamamı ve üst arama filtresi tüm modlarla uyumlu çalışır.

## 28. Haftalık / Aylık / Yıllık Kartlarda Editoryal (Dieter Rams / İsviçre) Takvim Tasarımı
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`:
  - Eski kutulu ızgara görünümleri (`WeeklyCalendarCardGrid`, `MonthlyCalendarCardGrid`, `YearlyCalendarCardGrid`) kaldırılarak tüm kart alanını kullanan üç özgün editoryal tasarım eklendi:
    - `WeeklyEditorialCardContent`: Üst ilerleme çizgileri ve üst tarih kaldırıldı; sol üstte sayaç renginde (`accentColor`) hafta numarası ve altında `"HAFTA"` etiketi, ortada 7 dokunmatik gün dairesi, sol altta ise sayaç büyüklüğünde hafta tarih aralığı (`rangeTitle`) konumlandırıldı.
    - `MonthlyEditorialCardContent`: Sol üstte sayaç renginde gün/ay numarası ve altında büyük harf ay adı, ortada 7 sütunlu dairesel nokta matrisi (`P S Ç P C C P`), sol altta ise sayaç renginde yıl (`2026`) yerleştirildi.
    - `YearlyEditorialCardContent`: Üstte sayaç renginde büyük yıl başlığı (`2026`) + ufak alt başlık, kalan kart alanına `BoxWithConstraints` + `Alignment.Center` ile dikey/yatay tam ortalanmış 12 aylık tipografik takvim yerleştirildi.
  - Açık ve koyu kart zeminlerinde yüksek kontrast için parlaklık (`luminance() > 0.58f`) uyarlamalı mürekkep renkleri uygulandı.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - Haftalık, aylık ve yıllık kartların üstündeki **Saat + Takip Barı** paneli ve alt sayaç satırı kaldırıldı (`SleepStatusHeaderPanel` ve saat sayacı artık yalnızca **Günlük** modda çalışır); yerlerine doğrudan tam kart `WeeklyEditorialCardContent`, `MonthlyEditorialCardContent` ve `YearlyEditorialCardContent` bağlandı.

## 29. Aylık Kart Sağ Üst Gün Adı/Hizalama Düzeltmesi ve Kartlardan Hızlı Dönüş Düğmelerinin Kaldırılması
- `app/src/main/java/com/example/dream/DreamCalendarManager.kt`:
  - `turkishWeekday(dayOfWeek: DayOfWeek)` fonksiyonu `public` yapıldı (`Pazartesi`..`Pazar` tam gün adı).
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`:
  - `MonthlyEditorialCardContent` sağ üstte mevcut ay için kısaltma (`turkishWeekdayShort`) yerine tam gün adı (`DreamCalendarManager.turkishWeekday(today.dayOfWeek)`) gösterilecek şekilde güncellendi; diğer aylarda `"${monthMeta.days.size} gün"` korundu.
  - Aylık ve haftalık kartlardaki sağ üst hızlı dönüş düğmeleri (`"Bu Ay"`, `"Bu Hafta"`, `card_top_jump_today_btn`) tamamen kaldırıldı (`onJumpCurrentMonth` ve `onJumpCurrentWeek` parametreleri temizlendi).
  - Sağ üst metin (`rightSideLabel` ve haftalık `year`) `PlatformTextStyle(includeFontPadding = false)`, `lineHeight = fontSize` ve `padding(top = if (isLandscape) 4.dp else 6.dp)` ile sol üstteki büyük sayaç rakamıyla üstten tam hizalandı; dikey boşluklara dokunulmadı.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `HomeScreen.kt`:
  - Günlük kartlarda da sağ üstte çıkan `"Bugün"` hızlı dönüş düğmesi (`card_top_jump_today_btn`) ve `topHeaderLabel` sağındaki `88.dp` rezerve boşluk kaldırıldı; `HomeScreen` çağrılarından `onJumpCurrentWeek` / `onJumpCurrentMonth` kaldırıldı.

## 30. Yıllık Kart 12 Ay Izgarasının Dikey Olarak Dengelenmesi
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`:
  - `YearlyEditorialCardContent` içinde 12 aylık ızgarayı aşağı doğru iten `Box(Modifier.weight(1f), contentAlignment = Alignment.Center)` sarmalayıcısı ve sabit `72.dp` `Canvas` yüksekliği kaldırıldı.
  - Yıl başlığı (`58.sp` dikey / `42.sp` yatay) ve alt başlık (`bottom = 14.dp` dikey) hemen altında `Column(Modifier.weight(1f))` içinde her ay satırına `Modifier.weight(1f)` ve `Canvas` bileşenine `Modifier.weight(1f)` verilerek 12 ay kart yüksekliğine eşit ve dengeli şekilde yayıldı (`cellH = minOf(size.height / 6f, cellW * 1.12f)` ile büyük ekranlarda hücre oranı korundu).

## 31. Haftalık Kartta Yılın Sol Alta Alınması, Tarih Aralığının Sağ Üste Taşınması ve Halkaların Ortalanması
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`:
  - `WeeklyEditorialCardContent` içinde sol alttaki tarih aralığı (`weekMeta.rangeTitle`) sağ üste taşındı ve sol üstteki hafta sayısıyla üstten hizalandı.
  - Ay moduyla birebir uyumlu olacak şekilde sol alta sayaç renginde yıl (`weekMeta.year.toString()`, `50.sp` / `34.sp` yatay) ve sağ alta `"$weekNoteCount NOT KAYDI"` yerleştirildi.
  - 7 günlük daire şeridi kart içinde `Alignment.Center` konumuna yerleştirilerek sayfaya tam ortalandı; haftalık not önizlemeleri alt bölümde yıl satırının hemen üzerine konumlandırıldı.

## 32. Günlük Karttan "Bugün / Not Kaydı" Barının Kaldırılması ve Takip Barının Sadeleştirilmesi
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - Günlük kartlardaki (`style_1`, `style_2` ve `16_9` günlük görünüm) `HomeCardStatusBadge` ("Bugün" ve "Not Kaydı") barı/rozeti tamamen kaldırıldı.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Takip Barı üstündeki Play/Pause düğmesi (`sleep_bar_play_pause_btn`) ve yanındaki `"HAZIR"` / süre kutusu (`sleep_bar_duration_pill`) kaldırıldı.
  - Bar boşta (`IDLE`) iken üstündeki `"Takip"` etiket satırı tamamen gizlendi; yalnızca takip başlatıldığında (`RUNNING`/`PAUSED`) durum yazısı ve sıfırlama ikonu (`sleep_bar_reset_btn`) gösterilir.

## 33. Tüm Takvim Modlarında İmza Takip Barı ve Moda Göre Aç/Kapa & İncelik Ayarı
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - Haftalık (`showSleepBarWeekly`, `sleepBarHeightWeeklyDp = 56f`), Aylık (`showSleepBarMonthly`, `sleepBarHeightMonthlyDp = 36f`) ve Yıllık (`showSleepBarYearly`, `sleepBarHeightYearlyDp = 36f`) modlar için bağımsız Takip Barı görünürlüğü ve yükseklik ayarları eklendi (`isSleepBarVisibleForMode`, `setSleepBarVisibleForMode`, `sleepBarHeightForMode`, `setSleepBarHeightForMode`, aralık `28f..72f`).
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Yeniden kullanılabilir `CardSignatureTrackerBar` bileşeni çıkarıldı ve ince bar yükseklikleri (`< 40.dp`) için iç dolgu/yazı tipi ölçeklemesi eklendi.
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`:
  - `WeeklyEditorialCardContent` (Hafta başlığı ile `< >` okları arasında), `MonthlyEditorialCardContent` (Ay başlığı ile `< >` okları arasında) ve `YearlyEditorialCardContent` (Yıl başlığının hemen altında) içine `CardSignatureTrackerBar` eklendi; içerik yazı boyutları küçültülmeden bar yüksekliği kadar kaydırma/scroll eşiği güncellendi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - `calendarMode` seçimine göre ilgili modun bar görünürlüğü ve kalınlığı okunarak Günlük, Haftalık, Aylık ve Yıllık kartlara iletildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - **Masaüstü Saati > Takip Barı > Stil** sekmesine 4 modlu seçici (`Günlük`, `Haftalık`, `Aylık`, `Yıllık`), her mod için bağımsız **Kartta Takip Barı** aç/kapa anahtarı, ince/orta/geniş yükseklik ayarı (`28f..72f` slider) ve seçili moda duyarlı canlı önizleme eklendi.

## 34. İki Modlu Takip Barı (Sesli Not + Pil Dostu Uyku & Horlama Yakalama + Sayfa İçi Oynatıcı)
- `app/src/main/AndroidManifest.xml`:
  - `RECORD_AUDIO`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_MICROPHONE` izinleri ve `SleepTrackerService` (`foregroundServiceType="microphone"`) eklendi.
- `app/src/main/java/com/example/util/DayTrackerStorage.kt`:
  - Her gün kartı (`cardNumber`) için kalıcı sesli notlar (`VoiceNoteEntry`), uyku kayıtları (`SleepRecordEntry`) ve paylaşımlı ses oynatıcı (`DayTrackerAudioPlayer`) eklendi.
- `app/src/main/java/com/example/util/VoiceNoteRecorderManager.kt`:
  - Duraklat/devam et destekli `.m4a` AAC ses kaydı ve canlı 48 çubuklu mikrofon genlik dalga geçmişi (`amplitudeHistory`) eklendi.
- `app/src/main/java/com/example/util/SleepSessionManager.kt` & `app/src/main/java/com/example/service/SleepTrackerService.kt`:
  - Geceleri 8kHz mono PCM ile yalnızca RAM'de RMS (dB) dinleyen pil dostu arka plan servisi eklendi; horlama/ses eşiği aşıldığında otomatik `.wav` klip açıp sessizlikte kapatır, bitirildiğinde sabah uyandığın günün kartına uyku kaydı olarak kaydeder. Ayarlar'dan sessiz sıfır-pil modu seçilebilir.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Bar sağ üstüne iki kompakt kutucuk (`[Sesli Not]` ve `[Uyku]`) eklendi; bar dokunuşu aktif modu başlatır/duraklatır/devam ettirir, aktif durumda sol üstte süre + Kaydet (`✓`) ve Sıfırla (`↺`) görünür, ses kaydında bar içi 48 çubuk canlı ses dalgasına dönüşür.
- `app/src/main/java/com/example/ui/components/DayTrackerRecordsSection.kt`, `PaginatedBookReader.kt`, `ReaderScreen.kt`, `HomeScreen.kt`, `HomeCalendarPeriodCards.kt`, `MainActivity.kt` & `DeskClockSettingsSection.kt`:
  - Kaydedilen sesli notlar ve uyku/horlama klipleri ilgili günün okuma sayfasına oynatıcı kartlar olarak otomatik eklenir, takvimde notlu gün olarak işaretlenir ve **Ayarlar > Uyku Modunda Ses Sensörü (Horlama Yakala)** anahtarıyla yönetilebilir.

## 35. Kayıt/Uykuda Otomatik Sessiz Mod + Eski Moda Dönüş & Xiaomi Stili Ses Dalgası
- `app/src/main/AndroidManifest.xml`:
  - Zil modunu sessize alıp geri yükleyebilmek için `ACCESS_NOTIFICATION_POLICY` izni eklendi.
- `app/src/main/java/com/example/util/SilentModeManager.kt` (Yeni Dosya):
  - `autoSilentEnabled` (`true` varsayılan), `isSilentSessionActive`, `hasPolicyAccess` ve `openPolicySettings` yardımcıları eklendi; kayıt/uyku başladığında mevcut `AudioManager.ringerMode` değerini kalıcı olarak kaydedip `RINGER_MODE_SILENT` moduna alır, duraklatıldığında/bittiğinde veya iptal edildiğinde önceki moda (Normal/Titreşim/Sessiz) geri döndürür.
- `app/src/main/java/com/example/util/VoiceNoteRecorderManager.kt`, `SleepSessionManager.kt` & `MainActivity.kt`:
  - Ses kaydı (`startNew`/`resumeRecording` -> `pauseRecording`/`saveAndFinish`/`discard(context)`) ve uyku takibi (`IDLE/PAUSED -> RUNNING` -> `PAUSED/finishAndSave/reset`) döngülerine otomatik sessiz mod geçişi ve geri yükleme bağlandı; uygulama açılışında yarım kalan oturum varsa eski zil modu güvenli biçimde geri yüklenir.
  - `MAX_WAVE_BARS = 24` yapılarak canlı örneklerin barın sol yarısını merkezden sola doğru beslemesi sağlandı.
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Ses kaydı sırasında bar içine Xiaomi ses kaydedici düzeninde **ortada dikey kayıt çizgisi** (üst/alt nokta uçlu), sağ tarafta bekleyen soluk çizgiler ve merkezden sola akan canlı ses dalgası eklendi; sessiz mod aktifken üst durum satırına `NotificationsOff` rozeti ve izin yoksa tek seferlik isteğe bağlı izin penceresi yerleştirildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - **Masaüstü Saati > Takip Barı > Stil** altına **Kayıt ve Uykuda Otomatik Sessiz Mod** (`auto_silent_on_record_switch`) anahtarı ve Rahatsız Etmeyin izni yoksa doğrudan ayarlara yönlendiren durum kartı eklendi.

## 36. Diğer Modlarda Barın Sol Altında Hava Durumu & Sağ Altta İleri/Geri Okları
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - Günlük kartlarda kullanılan canlı hava durumu rozeti yeniden kullanılabilir `CardWeatherIndicator` bileşeni olarak ayrıldı.
- `app/src/main/java/com/example/ui/components/HomeCalendarPeriodCards.kt`, `HomeScreen.kt` & `DeskClockSettingsSection.kt`:
  - **Haftalık**, **Aylık** ve **Yıllık** kartlarda da Takip Barının sol altına `CardWeatherIndicator` (hava durumu) eklendi; Haftalık ve Aylık modlardaki `< >` ileri/geri okları barın sağ altına taşındı (`HomeScreen` üzerinden `showCardWeather` ve `weatherSnapshot` bağlandı, ayarlar önizlemesinde tüm modlar için hava durumu görünür hale getirildi).

## 37. Hava Durumu "/" Tek Tip Yazı Düzeni, Orijinal Dönem Önizlemesi & Eşit Düğme Yükseklikleri
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt` & `HomeCalendarPeriodCards.kt`:
  - `CardWeatherIndicator` içinde sıcaklık ile şehir/konum adı `"25°C / Şehir"` formatında `/` ile ayrıldı ve şehir yazısı da hava durumuyla aynı `FontFamily.Monospace`, `FontWeight.Light` ve aynı boyutta tek satır (`weight(1f, fill = false)` + `Ellipsis`) olacak şekilde eşitlendi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - `DeskClockAndTrackerLivePreviewBox` önizlemesi **Haftalık**, **Aylık** ve **Yıllık** modlarda da düz başlık yerine karttaki orijinal sol üst görünümü (büyük sayaç rakamı + `HAFTA` / ay adı / yıl başlığı, tarih/gün etiketi, Takip Barı, hava durumu ve `< >` okları) gösterecek şekilde güncellendi.
  - **Masaüstü Saati > Takip Barı** içindeki `Stil | Renk` alt sekmeleri ve `Stil`/`Renk` altındaki tüm düğmelerin (`Kare / Hafif / Yuvarlak / Kapsül`, `Günlük / Haftalık / Aylık / Yıllık`, `İnce / Orta / Geniş`, `Varsayılan Turuncu / Uygulama Teması`) yüksekliği birebir `40.dp` olarak eşitlendi.

## 38. 4 Düğmeli Bar Görünürlük Seçici & Kart Alanına Dokununca Mevcut Günün Not Sayfasına Geçiş
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - **Kartta Takip Barı** aç/kapa anahtarı (`Switch`) kaldırılarak yerine yan yana 4 eşit `40.dp` düğme (`Günlük | Haftalık | Aylık | Yıllık`, `sleep_bar_visible_btn_*`) konuldu; seçili olan modlarda Takip Barı görünür olur.
  - **Takip Barı > Stil** bölüm sıralaması **1. Kartta Takip Barı → 2. Köşe Kavisi → 3. Bar Boyutu** olarak düzenlendi.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt` & `HomeCalendarPeriodCards.kt`:
  - **Haftalık**, **Aylık** ve **Yıllık** kartların herhangi bir boş/başlık alanına dokunulduğunda doğrudan **mevcut günün (`todayCalendarCardNumber`)** not sayfasına geçiş eklendi; Haftalık ve Aylık kartlardaki gün tuşlarına dokunulduğunda ise o günün not sayfası açılmaya devam eder (pasif `< >` oklarına dokunuşun kart zeminine sızması engellendi).

## 39. Takip Barı > Stil Altında Yan Yana Bölüm Sekme Düğmeleri
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - **Takip Barı > Stil** altındaki ayar başlıkları (`Kartta Bar`, `Köşe Kavisi`, `Bar Boyutu`, `Opaklık`, `Seçenekler`) dikey liste yerine üstteki düğmelerle aynı `40.dp` yükseklik ve `6.dp` köşe kavisli yan yana kaydırılabilir düğme şeridine (`sleep_bar_style_section_tabs`) dönüştürüldü; seçilen düğmeye ait ayar çubuk ve anahtarları hemen altında açılır, böylece canlı önizleme ekrandan kaybolmadan tüm ayarlar yapılabilir.

## 40. Tek Sıra İkonsuz Üst Sekmeler & Kaydırmasız 5'li Stil Düğmeleri (Masaüstü Saati + Takip Barı)
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Üstteki `Masaüstü Saati`, `Takip Barı`, `Stil`, `Renk` sekmeleri `Stil` ve `Renk` ikonları kaldırılarak tek yatay satırda (`40.dp`, ince ayraçlı, yan yana orantılı genişliklerde) birleştirildi.
  - **Takip Barı > Stil** içindeki 5 bölüm düğmesi (`Kartta Bar`, `Köşe Kavisi`, `Bar Boyutu`, `Opaklık`, `Seçenekler`) sağa-sola kaydırma olmadan tek satıra sığacak şekilde eşit `weight(1f)` + kompakt punto ile düzenlendi.
  - **Masaüstü Saati > Stil** altındaki 5 başlık da (`Saat Stili`, `Konum`, `Boyut`, `Zemin`, `Seçenekler`, `desk_clock_style_section_tabs`) aynı şekilde sağa-sola kaymasız tek satır `40.dp` sekme düğmelerine dönüştürüldü.

## 41. Masaüstü Saati Önizleme Altı Sekmelerin İki Satıra Bölünmesi
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Önizleme altındaki tek satırlı 4 düğme iki satıra ayrıldı: üst satırda yan yana eşit genişlikte **Masaüstü Saati** ve **Takip Barı** (`desk_clock_main_tabs`), hemen altındaki satırda ise yan yana eşit genişlikte **Stil** ve **Renk** (`desk_clock_sub_tabs`, `40.dp` yükseklik, `13.sp`) konumlandırıldı.

## 42. Hepsi / Ana Sayfa / Aylık Notlar / Özel Günler Bağımsız Görünüm Profilleri
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `CardAppearanceTarget` (`ALL("all", "Hepsi")`, `HOME("home", "Ana Sayfa")`, `RECORDS("records", "Aylık Notlar")`, `MEMORIZATION("memorization", "Özel Günler")`) ve her sayfa için bağımsız durum tutan `CardAppearanceProfileState` (`homeProfile`, `recordsProfile`, `memorizationProfile`, `profileForTarget(...)`, `profileForCategoryType(...)`) eklendi.
  - `records_` ve `memorization_` ön ekli kalıcı `SharedPreferences` kayıtları eklendi (ilk yüklemede özel kayıt yoksa `homeProfile` değerlerinden devralır); `Hepsi` hedefiyle yapılan değişiklikler ve `Sıfırla` işlemi tüm profillere veya seçili hedefe göre uygulanır.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - Ana sayfa kartları doğrudan `ElementVisibilityManager.homeProfile` alanlarından beslenecek şekilde bağlandı.
- `app/src/main/java/com/example/ui/screens/CategoryDetailScreen.kt`:
  - `Aylık Notlar` (`categoryType == "records"`) ve `Özel Günler` (`categoryType == "memorization"`) tam/tuval kartlarına (`style_1` ve `style_2`) `profileForCategoryType(categoryType)` profiline bağlı `SleepStatusHeaderPanel` ve sağ alt `DeskClockDisplay` entegre edildi.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - Canlı önizleme kutusunun hemen altına sırasıyla **1.** `Masaüstü Saati | Takip Barı`, **2.** `Hepsi | Ana Sayfa | Aylık Notlar | Özel Günler` (`desk_clock_target_tabs`), **3.** `Stil | Renk` satırları yerleştirildi; canlı önizleme, `Sıfırla`, tüm Masaüstü Saati / Takip Barı stil-renk-konum-boyut-opaklık ayarları seçili hedefe göre çalışır hale getirildi.
  - **Takip Barı > Stil** içinde **Kartta Takip Barı** bölümü (Hepsi ve Ana Sayfa'da başlık + 4 takvim modu düğmesi, Aylık Notlar ve Özel Günler'de aç/kapa anahtarı) `Köşe Kavisi | Bar Boyutu | Opaklık | Seçenekler` düğme şeridinin üstüne alındı.

## 43. Widget Stüdyosunda Saat ve Miladi Takvim Düğmelerinin Üste Alınması
- `app/src/main/java/com/example/ui/screens/WidgetSettingsContent.kt`:
  - **Saat | Miladi Takvim** hedef widget seçici düğmeleri, `Mod | Şekil | Boyut | Görünüm | Renk` yatay sekme şeridinin üstüne (canlı önizleme + `Ana Ekrana Ekle` bloğunun hemen altına) taşındı.

## 44. Sayfa ve Kart Görünümü — Kullanılmayan Ana Sayfa Takvim Modu Grubunun Kaldırılması
- `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`, `SettingDetailScreen.kt` & `ElementVisibilityManager.kt`:
  - Uygulama içinde hiçbir ekrandan okunmayan eski **Ana Sayfa Takvim Modu** (`Klasik | Ay Işığı | Minimal`, `calendarHeaderStyle`, `CalendarHeaderStyleSelectorGrid`) ayar grubu ve kullanılmayan `isMixedColors`/`selectedCardColorId` parametreleri kaldırıldı.

## 45. Sayfa ve Kart Görünümü — Arapça Ayırıcı/Yazı Temizliği & Okuma Sayfası Sil Anahtarı Düzeltmesi
- `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`:
  - **Full Kart Görünümü** gridinden **Arapça Yazı** düğmesi (`ElementVisibilityManager.showFullArabicText`) ve **Arapça Metin Ayırıcı Stili / Ayırıcı Boyutu** (`ArabicSeparatorStyleSelector`, `ArabicSeparatorSizeSelector`) ayar grubu kaldırıldı.
- `app/src/main/java/com/example/ui/screens/CategoryDetailScreen.kt` & `UnifiedSearchResultsScreen.kt`:
  - Aylık Notlar ve Özel Günler tam kartlarında (`style_1`, `style_2`) ve arama sonuçlarındaki özel not tam kartlarında (`CustomZikirResult`) sabit Besmele gösterimi kaldırıldı.
- `app/src/main/java/com/example/ui/screens/ReaderScreen.kt`:
  - `showDeleteAction` koşulu `ElementVisibilityManager.showDeleteButton && onDeleteZikir != null` olarak düzeltildi; böylece **Okuma Sayfası > Sil** anahtarı kapatıldığında silme ikonu gerçekten gizlenir (hem `ReaderScreen` hem `CustomZikirReaderScreen` senkron çalışır).

## 46. Sayfa ve Kart Görünümü — Tam Kart Görünüm Stili (Görünüm 1 / 2) Düğmelerinin Kaldırılması
- `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`, `SettingDetailScreen.kt`, `SettingAppearanceSection.kt` & `MainActivity.kt`:
  - **Sayfa ve Kart Görünümü** ekranından **Tam Kart Görünüm Stili** (`Görünüm 1` | `Görünüm 2`, `FullCardStyleSelectorRow`) başlığı ve iki düğmesi kaldırıldı; kullanılmayan `FullCardStyleSelectorRow` bileşeni temizlendi ve uygulama varsayılan `style_1` (Görünüm 1) düzeniyle sabitlendi.

## 47. Sesli Not ve Uyku Düğmelerinin Köşe Kavisinin Bar ile Eşzamanlı Orantılanması
- `app/src/main/java/com/example/ui/components/SleepStatusHeaderPanel.kt`:
  - `CardSignatureTrackerBar` sağ üstündeki **Sesli Not** ve **Uyku** düğmelerinin (`pillShape`) sabit `9.dp` köşe kavisi kaldırılarak barın `cornerRadiusDp` (`0f..28f`) ayarıyla eşzamanlı ve orantılı (`0.dp` Kare → `~4.6.dp` Hafif → `~9.1.dp` Yuvarlak → `16.dp` Kapsül) güncellenmesi sağlandı.

## 48. Aylık Notlar'ın Ana Sayfa İle Birebir Takvim Görünümüne Alınması ve Akıllı Yan Menü
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`:
  - `recordsCalendarMode` (`records_calendar_mode`, varsayılan `MONTHLY`, asla `YEARLY` olmaz) ile **Aylık Notlar** sayfası için **Günlük | Haftalık | Aylık** bağımsız mod kalıcılığı eklendi.
  - `recordsShowSleepBarWeekly`, `recordsShowSleepBarMonthly`, `recordsSleepBarHeightWeeklyDp`, `recordsSleepBarHeightMonthlyDp` alanları ve `CardAppearanceTarget` destekli `isSleepBarVisibleForMode`, `setSleepBarVisibleForMode`, `sleepBarHeightForMode`, `setSleepBarHeightForMode`, `resetDeskClockAndSleepBarDefaults` güncellemeleri yapıldı.
- `app/src/main/java/com/example/ui/screens/HomeScreen.kt`:
  - `appearanceTarget: CardAppearanceTarget = CardAppearanceTarget.HOME` parametresi eklendi; böylece `HomeScreen`, `Ana Sayfa` (`HOME`) ve `Aylık Notlar` (`RECORDS`) için ilgili profili (`profileForTarget`) ve mod bazlı takip barı görünürlüğü / yüksekliğini kullanır.
- `app/src/main/java/com/example/ui/quickaccess/DelailulQuickAccessCatalog.kt`:
  - `buildSideMenuItems` fonksiyonuna `includeYearly: Boolean = true` parametresi eklendi; `false` olduğunda yan menüden **Yıllık** seçeneği otomatik gizlenir.
- `app/src/main/java/com/example/ui/screens/SettingFontsAndPageSection.kt`:
  - `Aylık Notlar` bölümünden artık kullanılmayan `"Not Ekleme Düğmesini Göster"` (`records_fab_visibility_switch`) satırı kaldırıldı.
- `app/src/main/java/com/example/ui/screens/DeskClockSettingsSection.kt`:
  - **Takip Barı > Aylık Notlar** sekmesi altında canlı önizleme, **Kartta Takip Barı** görünürlük düğmeleri ve **Bar Boyutu** ayarları `Günlük | Haftalık | Aylık` 3 modlu hale getirildi (`HOME`/`ALL` 4 mod, `RECORDS` 3 mod, `MEMORIZATION` tek anahtar).
- `app/src/main/java/com/example/MainActivity.kt`:
  - `AppDestination.RECORDS` ana ekranı ay klasörleri (`CategoryListScreen`) yerine `HomeScreen(..., appearanceTarget = CardAppearanceTarget.RECORDS)` ile birebir Ana Sayfa görünümüne alındı.
  - `FloatingSideMenu`, bulunduğu sayfayı (`isSideMenuRecordsContext`) algılayarak **Ana Sayfa**'da `Günlük | Haftalık | Aylık | Yıllık`, **Aylık Notlar**'da ise yalnızca `Günlük | Haftalık | Aylık` gösterip sayfadan çıkmadan yalnızca ilgili sayfanın modunu değiştirir.

## 49. İkinci Sekmenin Tamamen Sıfırlanarak "Özel Notlar"a Dönüştürülmesi ve Alt Bar Tekilleştirme
- `app/src/main/java/com/example/ui/navigation/NavigationItem.kt`, `AppBottomNavigationBar.kt`, `NavBarSettingsSection.kt` & `DelailulQuickAccessCatalog.kt`:
  - Alt gezinme çubuğundaki ikinci **Özel Notlar** ikonu (`AppDestination.MEMORIZATION`) hem navigasyon barından hem de **Ayarlar > Navigasyon Barı** öğe şeridinden kaldırıldı.
  - Eski **Aylık Notlar** sekmesi (`AppDestination.RECORDS`) ve hızlı erişim öğesi (`qa_records`) **Özel Notlar** adıyla güncellendi (`Bookmark` ikonu korundu).
  - `DelailulQuickAccessCatalog.buildSideMenuItems` her zaman **Ana Sayfa**'nın 4 takvim modunu (`Günlük | Haftalık | Aylık | Yıllık`) sunacak şekilde sadeleştirildi.
- `app/src/main/java/com/example/dream/DreamCalendarManager.kt`:
  - `seedDefaultCategoriesInto` içine tek seferlik `"records_reset_to_custom_notes_v1"` sıfırlama kuralı eklendi; mevcut ve yeni kurulumlarda eski `Ocak..Aralık` aylık klasörleri temizlenir ve artık otomatik aylık kategori oluşturulmaz.
- `app/src/main/java/com/example/ui/screens/ElementVisibilityManager.kt`, `HomeScreen.kt`, `DeskClockSettingsSection.kt`, `SettingFontsAndPageSection.kt` & `CategoryPlacementScreen.kt`:
  - `CardAppearanceTarget` 3 hedefe (`Hepsi | Ana Sayfa | Özel Notlar`) indirildi; `recordsCalendarMode`, `memorizationProfile` ve gereksiz mod alanları temizlendi.
  - **Sayfa ve Kart Görünümü** ve **Kategori Ekle / Taşı** (`CategoryPlacementScreen`) ekranları tek **Özel Notlar** (`"records"`) yapısına göre sadeleştirildi.
- `app/src/main/java/com/example/MainActivity.kt`, `CategoryDetailScreen.kt`, `UnifiedSearchResultsScreen.kt`, `BackupRestoreManager.kt` & `DreamCalendarAndStatsTest.kt`:
  - `AppDestination.RECORDS` içindeki geçici takvim görünümü kaldırılarak doğrudan temiz **Özel Notlar** kategori ekranı (`CategoryListScreen(categoryType = "records", headingTitle = "Özel Notlar kategorileri")`) bağlandı; kaydedilmiş eski `MEMORIZATION` durumu varsa otomatik olarak `RECORDS`'a yönlendirilir.
  - Yedekleme özeti, arama rozeti ve kategori detay yedek başlıklarındaki `"Aylık Notlar"` / `"Özel Notlarım"` metinleri **Özel Notlar** olarak eşitlendi.

