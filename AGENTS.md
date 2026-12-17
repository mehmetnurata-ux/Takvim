# Project Conventions & Architecture Guidelines: Şablon

## View Modes & Top Bar Scroll Rules (MANDATORY FOR ALL SCREENS & SUBPAGES)

Every screen and sub-screen in this application must follow these specific top bar scroll behaviors and visual rules:

### 1. View Modes & Scroll Trigger Rules:

- **A) Full Kart Modu (Ana Sayfa / Full Card View Mode)**:
  - Ekran tam boy kartlardan (`VerticalPager`) oluşur; şablon başlangıçta boş (`CORE_CARD_COUNT = 0`) olarak gelir.
  - Kartlar arasında dikey geçiş yapılırken (`isScrollInProgress` veya `currentPageOffsetFraction > 0.005f`) üst bar şeffaflaşır, koyu yukarıdan aşağı azalan gölge efekti devreye girer ve ikonlar/yazılar saf beyaza döner.
  - Kart yerine oturduğunda (sayfada durduğunda) efekt sonlanır ve saf beyaz zemin ile koyu renk ikon/yazılara geri döner.

- **B) Diğer Tüm Sayfalar ve Alt Sayfalar (Listeler / Ayarlar / Detay Sayfaları vb.)**:
  - Sayfa en üst konumdan aşağıya kaydırıldığı andan itibaren (`firstVisibleItemIndex > 0 || firstVisibleItemScrollOffset > 0`), üst bar gölge efekti ve beyaz ikon/metin modu **sürekli aktif kalır**.
  - Kullanıcı kaydırmayı durdursa/parmağını çekse dahi **efekt kesilmez ve durmaz**.
  - Efekt **yalnızca sayfanın en üstüne geri dönüldüğünde** (`firstVisibleItemIndex == 0 && firstVisibleItemScrollOffset == 0`) normale (saf beyaz zemin, koyu ikonlar/yazılar) döner.

### 2. Top Bar Overlay Architecture:
- `AppTopBar` ana ekran içeriğinin üzerine bir katman olarak yerleştirilir (`Box` overlay layout).
- Ekran içerikleri üst barın altından akar. Üst içerik boşluğu (`contentPadding.top`) durum çubuğu + üst bar yüksekliğine göre ayarlanmalıdır (`statusBarHeight + 56.dp + offset`).

### 3. Scroll Dynamics (`isScrolling == true`):
- **Background**: Saf beyazdan, yukarıdan aşağıya azalan hafif ve yumuşak gölge gradyanına (`Color.Black.copy(alpha = 0.55f)` -> `0.38f` -> `0.20f` -> `0.06f` -> `Transparent`) anında geçer.
- **System Status Bar**: Sistem bildirim ikonları (saat, pil, Wi-Fi) net beyaz olur (`isAppearanceLightStatusBars = false`).
- **Page Title**: Net beyaz (`Color.White`), kalın Varela yazı tipi 20sp.
- **Search Box**: Arka planı **tamamen şeffaf** (`Color.Transparent`), kenarlığı %60 opaklıkta net beyaz (`Color.White.copy(alpha = 0.60f)`), arama ikonu ve metni net beyaz (`Color.White`).

### 4. Resting / Stationary State (`isScrolling == false`):
- **Background**: Saf beyaz (`PureWhite`).
- **System Status Bar**: Sistem ikonları koyu olur (`isAppearanceLightStatusBars = true`).
- **Page Title**: Seçili tema rengi (`themeColor` / `MaterialTheme.colorScheme.primary`).
- **Search Box**: Arka planı tema rengi tonu (`themeColor.copy(alpha = 0.08f)`), kenarlığı tema rengi (`themeColor.copy(alpha = 0.35f)`), arama ikonu seçili tema rengi (`themeColor`), metin imleci tema rengi, placeholder `%55` tema rengi opaklığında.

### 5. Dynamic Theme Colors & Universal Icon Rules (MANDATORY FOR CURRENT & FUTURE COMPONENTS):
- Temalar ve Görünüm altından seçilen 7 tema rengi (Antrasit, Pembe, Yeşil, Mavi, Turkuaz, Turuncu, Bordo) uygulamanın:
  - **Üst Bar Başlığı** ve **Üst Bar Arama Kutucuğu (Zemin, Kenarlık, Arama İkonu, Temizle İkonu, İmleç)**,
  - **Alt Gezinme Çubuğu (Bottom Navigation) TÜM İkonları**: Aralarında hiçbir ton/opaklık veya zemin vurgusu farkı olmaksızın tüm ikonlar %100 koyu tema rengindedir (`tint = activeColor`). İkon arkasında hiçbir kapsül/vurgu zemini yer almaz.
  - **Alt Bar Arama İkonu**: Arama butonuna tıklandığında ayrı bir boş sayfaya geçiş yapılmaz; doğrudan üst bardaki arama kutucuğuna odaklanılır (`focusRequester`) ve klavye açılır.
  - **Uygulamadaki tüm geri dönüş okları, eylem butonları, indikatörler ve interaktif ikonlar**,
  - **Uygulama genelindeki düğme, imleç ve aktif bileşenleri** (`MaterialTheme.colorScheme.primary`) anında günceller.
- Bundan sonra oluşturulacak tüm ekran, kart ve bileşenlerdeki ikonlar, kenarlıklar ve vurgular `MaterialTheme.colorScheme.primary` / `themeColor` üzerinden beslenmelidir.

### 6. Typography & Subpage Subheading Sizing:
- Google Font `Varela` (`VarelaFontFamily`) kullanılır.
- **Tüm alt başlıklarda yazı boyutu zorunlu olarak 15sp (`15.sp`) olacaktır.**
- Birincil yüzeyler ve alt gezinme çubuğu için saf beyaz tema (`#FFFFFF`).

### 7. Reading Screen Feature Synchronization Rule (MANDATORY FOR MAIN & CUSTOM READERS)
- **Okuma Sayfası Özellik Senkronizasyonu**:
  - Ana Okuma Ekranında (`ReaderScreen`) yapılan tüm görsel, biçimsel, dikey hizalama, yazı boyutu, göz koruma filtresi, paragraf aralığı ve liste tespiti değişiklikleri/iyileştirmeleri, **Kayıtlarım** ve **Ezberlerim** okuma ekranlarında kullanılan **Özel Okuma Ekranına (`CustomZikirReaderScreen`)** de **birebir, eksiksiz ve eşzamanlı olarak uygulanmalıdır**.
  - İki okuma ekranı arasında hiçbir özellik veya tasarım farklılığı olmamalıdır.

### 8. Template Launcher Icon & Blank Splash Screen:
- Şablon nötr geometrik uyarlanabilir başlatıcı ikonu (`mipmap-anydpi-v26/ic_launcher.xml` & `ic_launcher_round.xml`, `ic_launcher_foreground.xml`, `ic_launcher_background.xml`) ve logolar olmadan sade beyaz açılış ekranı (`ic_splash_empty.xml`) kullanır. Yeni projede istenen marka görselleriyle değiştirilebilir.

### 9. APK Derleme & İmzalama Kesin Kuralı (MANDATORY RELEASE & SIGNING RULE):
- **Varsayılan Derleme Modu:** Kullanıcı aksini açıkça ve özellikle belirtmediği sürece (`"Debug derle"` demediği müddetçe), `"APK derle"`, `"APK ver"`, `"Derle ver"` veya herhangi bir genel derleme talebinde **HER ZAMAN RELEASE APK (`:app:assembleRelease`)** derlenip teslim edilmelidir. Kullanıcının ayrıca `"Release"` kelimesini belirtmesine gerek yoktur.
- **Gerçek Yayın İmzalama Yapılandırması:** `app/build.gradle.kts` içindeki `buildTypes.release` bloğunun `signingConfig` ayarı kesinlikle gerçek yayın imzalama yapılandırmasını (`signingConfigs.getByName("release")`) kullanmalıdır. `release` imzasının yerine hata ayıklama imzası (`debugConfig`) atanarak uygulamanın "Hata Ayıklama (Debug) APK'sı" olarak imzalanması kesinlikle yasaktır.
- **Güvenli Geri Çekilme (Fallback) ve Otomatik Anahtar Mekanizması:** Çevre değişkenleri (environment variables) tanımlı olmadığında derleme hatası yaşanmaması için `signingConfigs.create("release")` bloğu varsayılan olarak local anahtar parametrelerine güvenli bir şekilde geri çekilebilmelidir (`?: "android"`, `?: "upload"` vb.). Ana dizinde her zaman bu yapılandırmaya uygun, otomatik üretilmiş gerçek imzalama anahtarı (`my-upload-key.jks`) hazır bulundurulmalıdır. Böylece harici jks karmaşası yaşanmadan, Google uyumlu gerçek imzalı sürüm otomatik üretilecektir.

### 10. Geliştirme ve Çalışma Prensipleri (Nokta Atışı ve Hızlı Uygulama Kuralı):
- **Gereksiz İşlemlerden Kaçınma:** Amaca doğrudan hizmet veren lüzumsuz komutlardan, arka planda tekrarlanan gereksiz durum/süreç kontrollerinden (yoklama), fazladan dosya okumalarından ve kapsam dışı kod düzenlemelerinden kesinlikle kaçınılır.
- **Hedefe Yönelik Doğrudan Nokta Atışı Müdahalesi:** İstenen iyileştirme, düzeltme veya çözümlerle doğrudan ilgili kaynak dosyaya ve kod geliştirmesine hassasiyetle uygulanır; çalışan diğer mekanizmalara dokunulmaz.
- **Kota ve Süre Tasarrufu Sağlama:** API, token ve sistem kaynakları maksimum verimlilikle kullanılır; işlemler en kısa sürede değişir, en yüksek hızda ve minimum ek yük ile tamamlanır.
- **İşlemin Ardından Anlık Özet Kontrol Yapılması:** Her müdahale biter bitmez yapılan işlemin gerçekleştiği ve sistem bütünlüğünün anında teyit edildiği; uzatmadan, net ve doğrudan sonuç odaklı özet bilgi iletilir.

### 11. Değişiklik Kaydı ve Kota Tasarrufu Kuralı (MANDATORY CHANGELOG FOR REPO SYNC):
- **Tek Dosya Kayıt Sistemi:** Kök dizinde yer alan `DEGISIKLIK_KAYDI.md` dosyası, diğer projedeki ajanın gereksiz dosya taramadan minimum token harcayarak değişiklikleri ana projeye uygulayabilmesi için hazırlanmış nokta atışı reçetedir.
- **Otomatik Kayıt:** Bu projede yapılan her yeni kodlama, eklenen her düğme, özellik veya düzeltme biter bitmez; hangi dosyaların değiştiği, nereye eklendiği ve tam kod parçası anında `DEGISIKLIK_KAYDI.md` dosyasına reçete formatında işlenir.
- **Temizleme Komutu:** Kullanıcı *"Değişiklik kaydını temizle"* dediğinde bu dosya içeriği sıfırlanır ve yeni işlemler temiz bir sayfaya yazılmaya başlar.



