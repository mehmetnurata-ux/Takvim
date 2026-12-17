package com.example.dream

internal fun sym(
    id: String,
    name: String,
    category: DreamSymbolCategory,
    aliases: List<String>,
    generalMeaning: String,
    reflection: String = "Bu sembol rüyanda hangi duygu ve ortamla birlikte göründü?"
): DreamSymbol = DreamSymbol(
    id = "sym_$id",
    name = name,
    categoryId = category.id,
    aliases = aliases,
    generalMeaning = generalMeaning,
    reflectionQuestion = reflection
)

internal object DreamSymbolCatalogPart1 {
    val objectsAndNature: List<DreamSymbol> = listOf(
        // === NESNELER & EŞYALAR ===
        sym(
            "sigara", "Sigara", DreamSymbolCategory.OBJECTS,
            listOf("tutun", "duman", "izmarit", "paket", "tuturmek", "puro", "sigara icmek", "kul"),
            "Gerginlik, bastırılmış stres, çevreyle iletişimde tedirginlik veya bir konuyu kafada sürekli döndürme duygusunu simgeleyebilir. Kişisel deneyimlerde çoğu zaman ruhsal yorgunluk ve dikkat sinyaliyle ilişkilendirilir.",
            "Son günlerde seni içten içe yoran veya gerilim yaratan bir konu var mı?"
        ),
        sym(
            "anahtar", "Anahtar", DreamSymbolCategory.OBJECTS,
            listOf("kilit acmak", "anahtarlik", "yedek anahtar", "kapi anahtari"),
            "Çözüm arayışı, yeni bir kapının açılması, gizli kalmış bir konunun netleşmesi veya bir sorumluluğun devralınmasını temsil edebilir.",
            "Hayatında şu an açılmasını veya çözülmesini beklediğin bir mesele nedir?"
        ),
        sym(
            "ayna", "Ayna", DreamSymbolCategory.OBJECTS,
            listOf("yansima", "kendini gormek", "kirik ayna", "cam", "ayna karsisi"),
            "Öz farkındalık, kendini dışarıdan değerlendirme, kimlik duygusu ve içsel dürüstlükle yüzleşme temalarını yansıtır.",
            "Rüyada aynaya baktığında gördüğün görüntü sende nasıl bir his bıraktı?"
        ),
        sym(
            "kirik_ayna", "Kırık Ayna", DreamSymbolCategory.OBJECTS,
            listOf("catlak ayna", "cam kirigi", "parcalanmis ayna"),
            "Özgüven sarsıntısı, dağınık hissetme veya kendini başkalarının gözünden fazla yargılama eğilimini gösterebilir.",
            "Kendine karşı fazla sert davrandığın bir alan var mı?"
        ),
        sym(
            "saat", "Saat", DreamSymbolCategory.OBJECTS,
            listOf("kol saati", "duvar saati", "zaman", "yelkovan", "akrep", "dakika"),
            "Zaman baskısı, beklenen bir tarih, yaklaşan bir karar veya hayatın temposunu sorgulama ihtiyacını ifade edebilir.",
            "Şu sıralar yetişmeye çalıştığın veya zamanını beklediğin bir iş var mı?"
        ),
        sym(
            "telefon", "Telefon", DreamSymbolCategory.OBJECTS,
            listOf("cep telefonu", "arama", "mesaj", "bildirim", "ekran", "cagri"),
            "İletişim ihtiyacı, birinden haber bekleme, duyulma isteği veya söylenmemiş sözleri simgeler.",
            "Yakın zamanda konuşmak veya netleştirmek istediğin biri var mı?"
        ),
        sym(
            "kitap", "Kitap", DreamSymbolCategory.OBJECTS,
            listOf("okumak", "sayfa", "defter", "roman", "ansiklopedi", "bilgi"),
            "Öğrenme merakı, deneyim birikimi, yeni bir bakış açısı kazanma veya geçmiş kayıtları gözden geçirme arzusunu temsil eder.",
            "Hayatında yeni bir sayfa açma veya yeni bir şey öğrenme isteği duyuyor musun?"
        ),
        sym(
            "kalem", "Kalem", DreamSymbolCategory.OBJECTS,
            listOf("yazmak", "tukenmez", "kursun kalem", "imza", "not almak"),
            "İfade gücü, karar alma, sözleşme veya düşüncelerini kalıcı hale getirme isteğini simgeler.",
            "İçinden geçen ama henüz yazıya veya söze dökemediğin neler var?"
        ),
        sym(
            "mum", "Mum", DreamSymbolCategory.OBJECTS,
            listOf("alev", "isik", "eriyen mum", "kandil", "isik yakmak"),
            "Umut, içsel huzur, karanlık bir dönemde yön bulma çabası ve sabrı temsil eder.",
            "Zorlandığın bir konuda sana ışık tutan şey ne?"
        ),
        sym(
            "fener", "Fener", DreamSymbolCategory.OBJECTS,
            listOf("el feneri", "isildak", "lamba", "aydinlatmak"),
            "Belirsiz bir durumda rehberlik arayışı, gerçeği görme isteği ve dikkatli ilerlemeyi simgeler.",
            "Önünü daha net görmek istediğin konu hangisi?"
        ),
        sym(
            "yuzuk", "Yüzük", DreamSymbolCategory.OBJECTS,
            listOf("alyans", "nisan yuzugu", "tek tas", "parmak", "baglilik"),
            "Bağlılık, verilen sözler, birliktelik veya kendine olan sadakat ve değer duygusunu simgeler.",
            "Hayatında bağlılık duyduğun veya söz verdiğin bir durum nasıl gidiyor?"
        ),
        sym(
            "kolye", "Kolye", DreamSymbolCategory.OBJECTS,
            listOf("gerdanlik", "zincir", "taki", "madalyon", "muska"),
            "Kalbe yakın tutulan anılar, değer verilen ilişkiler veya duygusal yüklerin taşınıp taşınmadığını ifade eder.",
            "Boynunda taşıdığın bir anı veya sorumluluk sana ağır mı yoksa değerli mi geliyor?"
        ),
        sym(
            "makas", "Makas", DreamSymbolCategory.OBJECTS,
            listOf("kesmek", "bicak makas", "ayirmak", "terzi makasi"),
            "Keskin bir karar alma, bir alışkanlığı veya bağı sonlandırma ya da sınır çizme ihtiyacını yansıtır.",
            "Hayatında artık net bir sınır çizmek istediğin bir konu var mı?"
        ),
        sym(
            "bicak", "Bıçak", DreamSymbolCategory.OBJECTS,
            listOf("kesici", "caki", "mutfak bicagi", "hançer", "kesmek"),
            "Keskin sözler, incinme korkusu, savunma mekanizması veya bir durumdan sıyrılma kararlılığını simgeleyebilir.",
            "Kendini savunmak zorunda hissettiğin bir iletişim yaşadın mı?"
        ),
        sym(
            "igne", "İğne", DreamSymbolCategory.OBJECTS,
            listOf("dikis", "toplu igne", "enjektor", "batmak"),
            "Küçük ama rahatsız edici detaylar, ince işçilik gerektiren konular veya iyileşme/onarım sürecini ifade eder.",
            "Küçük görünse de zihnini kurcalayan bir ayrıntı var mı?"
        ),
        sym(
            "iplik", "İplik", DreamSymbolCategory.OBJECTS,
            listOf("ip", "yumak", "orgu", "bag", "dugum"),
            "İnsanlar arası görünmez bağlar, sabırla örülen süreçler veya çözülmeyi bekleyen düğümleri simgeler.",
            "Çözmek için sabır gerektiren bir durumla mı uğraşıyorsun?"
        ),
        sym(
            "bardak", "Bardak", DreamSymbolCategory.OBJECTS,
            listOf("fincan", "kadeh", "su bardagi", "cam bardak"),
            "Duygusal kapasiteyi, paylaşılan sohbetleri ve günlük ihtiyaçların karşılanma düzeyini temsil eder.",
            "Kendini duygusal olarak dolu mu yoksa tükenmiş mi hissediyorsun?"
        ),
        sym(
            "kirik_cam", "Kırık Cam", DreamSymbolCategory.OBJECTS,
            listOf("cam kirigi", "parcalanmis cam", "pencere kirigi", "bardak kirilmasi"),
            "Kırılganlık, hayal kırıklığı, dikkat gerektiren hassas bir durum veya eski kalıpların kırılmasını gösterebilir.",
            "Son zamanlarda seni hassaslaştıran veya üzen bir olay oldu mu?"
        ),
        sym(
            "canta", "Çanta", DreamSymbolCategory.OBJECTS,
            listOf("el cantasi", "sirt cantasi", "valiz", "yuk"),
            "Yanında taşıdığın sorumluluklar, sırlar, anılar ve kişisel kaynakları temsil eder.",
            "Sırtında veya elinde gereğinden fazla yük taşıyor olabilir misin?"
        ),
        sym(
            "bavul", "Bavul / Valiz", DreamSymbolCategory.OBJECTS,
            listOf("valiz", "bavul hazirlamak", "seyahat cantasi", "bagaj"),
            "Değişim hazırlığı, taşınma, yolculuk arzusu veya geçmiş deneyimlerle yeni bir döneme geçme hissini simgeler.",
            "Hayatında yeni bir aşamaya geçmeye hazırlanıyor musun?"
        ),
        sym(
            "cuzdan", "Cüzdan", DreamSymbolCategory.OBJECTS,
            listOf("para cantasi", "kartlik", "kimlik", "kayip cuzdan"),
            "Maddi güvenlik hissi, kişisel değer, kimlik ve kaynak yönetimiyle ilgili kaygı veya güveni yansıtır.",
            "Maddi veya kişisel güvenliğinle ilgili kafana takılan bir nokta var mı?"
        ),
        sym(
            "para", "Para", DreamSymbolCategory.OBJECTS,
            listOf("bozuk para", "kagit para", "banknot", "nakit", "maas", "borc"),
            "Kendi emeğine verdiğin değer, özgüven, geçim düşünceleri veya hayatındaki karşılıklı alışveriş dengesini simgeler.",
            "Verdiğin emeğin karşılığını aldığını düşünüyor musun?"
        ),
        sym(
            "altin", "Altın", DreamSymbolCategory.OBJECTS,
            listOf("bilezik", "ceyrek", "gram altin", "kulce", "ziynet"),
            "Kalıcı değerler, öz saygı, önemli kazanımlar ve uzun vadeli güvence arayışını temsil eder.",
            "Hayatında en çok değer verdiğin ve korumak istediğin şey nedir?"
        ),
        sym(
            "gumus", "Gümüş", DreamSymbolCategory.OBJECTS,
            listOf("gumus yuzuk", "gumus taki", "parlak metal"),
            "Duru niyet, sezgi, zarafet ve abartıdan uzak sakin bir değeri simgeler.",
            "Sadeleşmeye veya iç sesini daha net duymaya ihtiyacın var mı?"
        ),
        sym(
            "gozluk", "Gözlük", DreamSymbolCategory.OBJECTS,
            listOf("gunes gozlugu", "numarali gozluk", "cam", "net gormek"),
            "Bakış açısı, bir gerçeği daha net görme ihtiyacı veya durumu farklı bir çerçeveden incelemeyi temsil eder.",
            "Olaylara başka bir açıdan bakmayı denemen gereken bir konu var mı?"
        ),
        sym(
            "ayakkabi", "Ayakkabı", DreamSymbolCategory.OBJECTS,
            listOf("bot", "spor ayakkabi", "terlik", "topuklu", "eski ayakkabi"),
            "Hayatta attığın adımlar, seçtiğin yol, uyum sağlama ve günlük hayattaki duruşunu simgeler.",
            "Şu an yürüdüğün yol veya seçimler sana rahat hissettiriyor mu?"
        ),
        sym(
            "kiyafet", "Kıyafet / Elbise", DreamSymbolCategory.OBJECTS,
            listOf("gomlek", "pantolon", "ceket", "palto", "giysi", "elbise"),
            "Dış dünyaya gösterdiğin kimlik, sosyal rollerin ve kendini nasıl ifade etmek istediğinle ilgilidir.",
            "İnsanların seni nasıl gördüğü konusunda bir kaygı veya değişim isteği taşıyor musun?"
        ),
        sym(
            "gelinlik", "Gelinlik", DreamSymbolCategory.OBJECTS,
            listOf("duvak", "beyaz elbise", "nisanlik"),
            "Yeni başlangıç, temiz bir sayfa, önemli bir karar veya yaşam düzeninde köklü bir değişim beklentisini temsil eder.",
            "Kendini yeni bir döneme hazır veya heyecanlı hissediyor musun?"
        ),
        sym(
            "kapi", "Kapı", DreamSymbolCategory.OBJECTS,
            listOf("acik kapi", "kapali kapi", "kapi calmak", "esik", "demir kapi"),
            "Fırsatlar, geçiş aşamaları, sınırlar ve yeni bir alana girme veya bir alanı kapatma kararını simgeler.",
            "Önünde açılmasını beklediğin ya da kapatman gereken bir kapı var mı?"
        ),
        sym(
            "pencere", "Pencere", DreamSymbolCategory.OBJECTS,
            listOf("cam", "perde", "disari bakmak", "balkon kapisi"),
            "Dış dünyaya açılan bakış, umut, nefes alma alanı ve geleceğe yönelik beklentileri simgeler.",
            "Bulunduğun ortamda biraz ferahlamaya ihtiyacın var mı?"
        ),
        sym(
            "kilit", "Kilit", DreamSymbolCategory.OBJECTS,
            listOf("asma kilit", "kilitli", "surgu", "mandal"),
            "Korunma ihtiyacı, gizlilik, ertelenmiş bir konu veya aşılması gereken bir engeli ifade eder.",
            "İçinde kilitli tuttuğun bir duygu ya da paylaşamadığın bir düşünce var mı?"
        ),
        sym(
            "merdiven", "Merdiven", DreamSymbolCategory.OBJECTS,
            listOf("basamak", "merdiven cikmak", "merdiven inmek", "dik merdiven"),
            "Aşamalı ilerleyiş, çaba, yükselme hedefi veya geçmişin derinliklerine inme sürecini simgeler.",
            "Hedefine doğru adım adım ilerlediğini hissediyor musun?"
        ),
        sym(
            "asansor", "Asansör", DreamSymbolCategory.OBJECTS,
            listOf("yukari cikmak", "asagi inmek", "asansor bozulmasi", "kat"),
            "Hayattaki hızlı iniş çıkışlar, kontrol hissi ve ruh halindeki ani değişimleri yansıtabilir.",
            "Son günlerde duygularında hızlı iniş çıkışlar yaşıyor musun?"
        ),
        sym(
            "semsiye", "Şemsiye", DreamSymbolCategory.OBJECTS,
            listOf("yagmurluk", "korunak", "tente"),
            "Zorlayıcı koşullara karşı korunma arayışı, hazırlıklı olma ve kendini dış etkenlerden koruma isteğini simgeler.",
            "Kendini dış etkilerden korumaya çalıştığın bir dönemden mi geçiyorsun?"
        ),
        sym(
            "mektup", "Mektup / Zarf", DreamSymbolCategory.OBJECTS,
            listOf("zarf", "posta", "not kagidi", "haber", "telgraf"),
            "Beklenen veya önemli bir haber, geçmişten gelen bir iz ya da dile getirilmemiş duyguları simgeler.",
            "İçinden birine söylemek istediğin ama ertelediğin bir mesaj var mı?"
        ),
        sym(
            "fotograf", "Fotoğraf", DreamSymbolCategory.OBJECTS,
            listOf("resim", "album", "kare", "eski fotograf", "kamera"),
            "Anılar, geçmişe duyulan özlem, unutulmayan bir dönem veya bir olayı tekrar hatırlama isteğini yansıtır.",
            "Geçmişten hangi anı bugün hâlâ zihninde canlı duruyor?"
        ),
        sym(
            "hediye", "Hediye", DreamSymbolCategory.OBJECTS,
            listOf("armagan", "paket", "surpriz", "kutu"),
            "Takdir görme, beklenmedik bir güzellik, değer verilme hissi veya kendi yeteneklerini fark etmeyi simgeler.",
            "Kendine veya bir yakınına küçük bir iyilik yapma zamanı gelmiş olabilir mi?"
        ),
        sym(
            "yatak", "Yatak", DreamSymbolCategory.OBJECTS,
            listOf("yorgan", "yastik", "carsaf", "uyumak", "dinlenmek"),
            "Dinlenme ihtiyacı, güven alanı, mahremiyet ve bedensel-zihinsel toparlanma isteğini temsil eder.",
            "Günlük koşuşturmada gerçekten yeterince dinlenebiliyor musun?"
        ),
        sym(
            "sabun", "Sabun / Temizlik", DreamSymbolCategory.OBJECTS,
            listOf("kopuk", "yikanmak", "deterjan", "temizlemek", "su sabun"),
            "Arınma, suçluluk veya yüklerden kurtulma isteği ve zihinsel tazelenme ihtiyacını simgeler.",
            "Üzerinden atmak istediğin bir stres veya kırgınlık var mı?"
        ),
        sym(
            "tarak", "Tarak", DreamSymbolCategory.OBJECTS,
            listOf("sac taramak", "firca", "duzeltmek"),
            "Dağınık düşünceleri toplama, hayatına düzen verme ve karmaşık bir durumu sadeleştirme isteğini gösterir.",
            "Hayatında düzene koymak istediğin en önemli konu nedir?"
        ),
        sym(
            "cakmak", "Çakmak / Kibrit", DreamSymbolCategory.OBJECTS,
            listOf("kibrit", "kivilcim", "ates yakmak", "ocak"),
            "İlk kıvılcım, ani bir fikir, hızla parlayabilen öfke veya yeni bir motivasyonu simgeler.",
            "İçinde yeni bir istek mi doğuyor yoksa çabuk parlayan bir öfken mi var?"
        ),
        sym(
            "kul", "Kül / Kömür", DreamSymbolCategory.OBJECTS,
            listOf("komur", "yanik", "kor", "sonmus ates"),
            "Sönmüş bir heyecan, tamamlanmış bir dönem, geride kalan izler veya içten içe süren potansiyeli simgeler.",
            "Artık geride kalmış ama izi hâlâ süren bir olay var mı?"
        ),
        sym(
            "tas", "Taş / Kaya", DreamSymbolCategory.OBJECTS,
            listOf("kaya", "cakil", "mermer", "agir tas"),
            "Dayanıklılık, inatçılık, karşılaşılan sert bir engel veya duygusal katılığı ifade edebilir.",
            "Sert veya değişmez gibi görünen bir durumla mı karşı karşıyasın?"
        ),
        sym(
            "cop", "Çöp / Atık", DreamSymbolCategory.OBJECTS,
            listOf("atik", "poset", "cop kutusu", "kirli"),
            "Artık işine yaramayan düşüncelerden, alışkanlıklardan veya olumsuz etkilerden kurtulma ihtiyacını gösterir.",
            "Zihninden çıkarıp atman gereken en gereksiz endişe hangisi?"
        ),
        sym(
            "tablo", "Tablo / Çerçeve", DreamSymbolCategory.OBJECTS,
            listOf("cerceve", "sanat", "duvar resmi", "manzara"),
            "Hayata baktığın çerçeve, estetik arayışı veya donmuş bir anıyı koruma isteğini simgeler.",
            "Kendini hangi çerçevenin içine sıkışmış hissediyorsun?"
        ),
        sym(
            "hali", "Halı / Kilim", DreamSymbolCategory.OBJECTS,
            listOf("kilim", "seccade", "yer ortusu", "desen"),
            "Ev sıcaklığı, köklü gelenekler, güven zemini veya üstü örtülen konuları simgeleyebilir.",
            "Görmezden gelip üstünü örttüğün bir konu var mı?"
        ),
        sym(
            "cop_kutusu", "Kutu / Sandık", DreamSymbolCategory.OBJECTS,
            listOf("sandik", "cekmeceler", "gizli kutu", "kasa"),
            "Saklanan sırlar, korunmuş anılar, keşfedilmeyi bekleyen potansiyel veya merakı simgeler.",
            "İçinde sakladığın ve kimseyle paylaşmadığın duygular neler?"
        ),
        sym(
            "ip_merdiven", "Halat / İp", DreamSymbolCategory.OBJECTS,
            listOf("halat", "urgan", "baglamak", "tutunmak"),
            "Zor bir anda tutunacak dal arama, bağlanma veya güvende kalma çabasını temsil eder.",
            "Zorlandığında tutunduğun en sağlam dayanak nedir?"
        ),

        // === DOĞA & HAVA OLAYLARI ===
        sym(
            "su", "Su", DreamSymbolCategory.NATURE,
            listOf("berrak su", "bulanik su", "icme suyu", "damla", "akarsu"),
            "Duygusal akış, ruhsal berraklık veya bulanıklık, yenilenme ve yaşam enerjisini temsil eder. Suyun berraklığı ruh halinle paralel ipuçları verebilir.",
            "Rüyadaki su berrak ve sakin miydi yoksa bulanık ve taşkın mıydı?"
        ),
        sym(
            "deniz", "Deniz", DreamSymbolCategory.NATURE,
            listOf("dalga", "sakin deniz", "dalgalı deniz", "sahil", "kiyi", "derin"),
            "Bilinçdışının genişliği, derin duygular, özgürlük hissi ve belirsizliklerle yüzleşmeyi simgeler.",
            "Deniz sakin miydi yoksa dalgalı mıydı; yanında kendini güvende hissettin mi?"
        ),
        sym(
            "okyanus", "Okyanus", DreamSymbolCategory.NATURE,
            listOf("ucsuz bucaksiz", "derin sular", "acik deniz"),
            "Çok büyük duygusal derinlik, hayatın büyüklüğü karşısında hayranlık veya kontrol edemediğin büyük değişimleri simgeler.",
            "Seni aşan ama meraklandıran büyük bir değişim yaşıyor musun?"
        ),
        sym(
            "nehir", "Nehir / Dere", DreamSymbolCategory.NATURE,
            listOf("dere", "irmak", "akinti", "cay", "selale"),
            "Zamanın akışı, hayatın doğal yönü, bir süreçten diğerine geçiş ve duyguların ilerlemesini simgeler.",
            "Hayatın akışına direniyor musun yoksa uyum içinde misin?"
        ),
        sym(
            "selale", "Şelale", DreamSymbolCategory.NATURE,
            listOf("caglayan", "akan su", "dokulen su"),
            "Duyguların güçlü bir şekilde boşalması, ferahlama ve ani bir arınma hissini ifade eder.",
            "İçinde biriken duyguları dışa vurmaya ihtiyacın var mı?"
        ),
        sym(
            "yagmur", "Yağmur", DreamSymbolCategory.NATURE,
            listOf("saganak", "cisenti", "islanmak", "yagmur damlasi"),
            "Ruhsal tazelenme, duygusal boşalma, rahatlama veya üzerinde biriken yüklerin yıkanmasını simgeler.",
            "Rüyadaki yağmur seni ferahlattı mı yoksa üşütüp zorladı mı?"
        ),
        sym(
            "firtina", "Fırtına / Kasırga", DreamSymbolCategory.NATURE,
            listOf("kasirga", "hortum", "bora", "sert ruzgar", "tayfun"),
            "Yoğun içsel çalkantı, bastırılmış öfke/kaygı veya dış dünyada kontrol dışı hızlı değişimleri yansıtır.",
            "Şu sıralar seni sarsan, kontrol etmekte zorlandığın bir durum var mı?"
        ),
        sym(
            "kar", "Kar", DreamSymbolCategory.NATURE,
            listOf("kar yagisi", "beyaz ortu", "tipi", "kardan adam", "buz"),
            "Sükunet, duygusal mesafe, temiz bir başlangıç veya bir konunun geçici olarak donmasını simgeleyebilir.",
            "Duygularını dondurduğun veya biraz sessizliğe ihtiyaç duyduğun bir an mı?"
        ),
        sym(
            "sis", "Sis / Pus", DreamSymbolCategory.NATURE,
            listOf("pus", "dumanli hava", "gorunmezlik", "bulutlu"),
            "Belirsizlik, kararsızlık, önünü net görememe ve acele etmeden beklemek gerektiğini simgeler.",
            "Şu an senin için en belirsiz görünen konu hangisi?"
        ),
        sym(
            "bulut", "Bulut", DreamSymbolCategory.NATURE,
            listOf("kara bulut", "beyaz bulut", "gokyuzu", "bulutlu"),
            "Geçici düşünceler, hayal kurma, hafiflik veya yaklaşan bir ruh hali değişimini temsil eder.",
            "Zihnini gölgeleyen geçici bir endişe var mı?"
        ),
        sym(
            "ruzgar", "Rüzgar", DreamSymbolCategory.NATURE,
            listOf("esinti", "meltem", "yel", "ugultu"),
            "Değişim rüzgarları, yeni fikirler, hareketlilik ve görünmeyen etkileri simgeler.",
            "Hayatında bir değişim havası hissediyor musun?"
        ),
        sym(
            "simsek", "Şimşek / Yıldırım", DreamSymbolCategory.NATURE,
            listOf("yildirim", "gok gurultusu", "parlama", "carpmak"),
            "Ani bir farkındalık, beklenmedik bir gelişme, şok etkisi veya zihinde çakan güçlü bir fikri simgeler.",
            "Seni aniden uyandıran veya şaşırtan bir gelişme yaşadın mı?"
        ),
        sym(
            "gokkusagi", "Gökkuşağı", DreamSymbolCategory.NATURE,
            listOf("renkli yay", "yagmur sonrasi", "umut"),
            "Zor bir dönemin ardından gelen umut, denge, iyileşme ve renkli bir nefes alma hissini simgeler.",
            "Sıkıntılı bir sürecin ardından iyiye giden bir işaret görüyor musun?"
        ),
        sym(
            "gunes", "Güneş", DreamSymbolCategory.NATURE,
            listOf("gun dogumu", "gunes isigi", "sicaklik", "aydinlik", "gun batimi"),
            "Canlılık, netlik, umut, özgüven ve hayat enerjisini temsil eder.",
            "Sana enerji ve netlik veren şeylerin neler olduğunu hatırlıyor musun?"
        ),
        sym(
            "ay", "Ay / Dolunay", DreamSymbolCategory.NATURE,
            listOf("dolunay", "hilal", "mehtap", "ay isigi"),
            "Sezgiler, gizli duygular, geceleri yoğunlaşan düşünceler ve döngüsel değişimleri simgeler.",
            "Gece sessizliğinde aklından en çok ne geçiyor?"
        ),
        sym(
            "yildiz", "Yıldız", DreamSymbolCategory.NATURE,
            listOf("yildizlar", "kayan yildiz", "takimyildiz", "gece gokyuzu"),
            "Yüksek hedefler, rehberlik, ilham, dilek ve umut duygusunu temsil eder.",
            "Ulaşmak istediğin en parlak hedefin nedir?"
        ),
        sym(
            "gece", "Gece / Karanlık", DreamSymbolCategory.NATURE,
            listOf("karanlik", "zifiri", "gece yarisi", "aksam"),
            "Bilinmeyenle yüzleşme, dinlenme, içe çekilme veya henüz aydınlanmamış korkuları simgeler.",
            "Karanlıkta kalmaktan çekindiğin bir konu var mı?"
        ),
        sym(
            "dag", "Dağ / Zirve", DreamSymbolCategory.NATURE,
            listOf("tepe", "zirve", "yamac", "kayalik", "tirmanis"),
            "Büyük hedefler, aşılması gereken güçlü engeller, sabır ve ulaşılan yüksek bakış açısını simgeler.",
            "Aşmaya çalıştığın büyük hedef seni yoruyor mu yoksa güçlendiriyor mu?"
        ),
        sym(
            "orman", "Orman", DreamSymbolCategory.NATURE,
            listOf("agaclik", "koru", "yesil orman", "karanlik orman"),
            "Bilinçaltının zenginliği, keşif, doğallık veya içinde kaybolmuş gibi hissettiğin karmaşık durumları yansıtır.",
            "Kendini doğayla bağlantılı mı yoksa yolunu ararken mi hissettin?"
        ),
        sym(
            "agac", "Ağaç", DreamSymbolCategory.NATURE,
            listOf("kok", "dal", "yaprak", "cinar", "zeytin", "meyve agaci"),
            "Kökler, aile bağları, büyüme, sabır ve zamanla gelişen emeği simgeler.",
            "Köklerinden güç aldığın yönlerin neler?"
        ),
        sym(
            "cicek", "Çiçek / Gül", DreamSymbolCategory.NATURE,
            listOf("gul", "papatya", "lale", "tomurcuk", "buket", "cicek acmak"),
            "İncelik, sevgi, güzellik, taze umutlar ve duygusal açılımı temsil eder.",
            "Hayatında özen gösterdikçe gelişen güzel bir şey var mı?"
        ),
        sym(
            "toprak", "Toprak", DreamSymbolCategory.NATURE,
            listOf("tarla", "bahce topragi", "kazmak", "ekmek", "verimli toprak"),
            "Sağlam zemin, gerçekçilik, üretkenlik, köklenme ve yeniden başlama gücünü simgeler.",
            "Ayaklarının yere sağlam bastığını hissediyor musun?"
        ),
        sym(
            "camur", "Çamur / Bataklık", DreamSymbolCategory.NATURE,
            listOf("bataklik", "balcik", "kir", "batmak"),
            "İçinden çıkılması zor gelen karmaşa, yorgunluk, ağırlaşmış hisler veya dedikodu/huzursuzluk ortamından uzak durma ihtiyacını yansıtır.",
            "Seni içine çeken, enerjini tüketen bir ortamdan uzaklaşman gerekiyor olabilir mi?"
        ),
        sym(
            "deprem", "Deprem / Sarsıntı", DreamSymbolCategory.NATURE,
            listOf("sarsinti", "yer sarsintisi", "yikilmak", "enkaz"),
            "Temel güvenlik hissinde sarsılma, büyük bir değişim korkusu veya alışılan düzenin değişmesini simgeler.",
            "Güven duyduğun zeminde bir belirsizlik hissediyor musun?"
        ),
        sym(
            "sel", "Sel / Taşkın", DreamSymbolCategory.NATURE,
            listOf("taskin", "su baskini", "tasan nehir"),
            "Taşan duygular, bastırılan stresin bir anda ortaya çıkması ve kontrolü kaybetme endişesini simgeler.",
            "İçinde tuttuğun duygular artık taşıyor olabilir mi?"
        ),
        sym(
            "ates", "Ateş / Alev", DreamSymbolCategory.NATURE,
            listOf("alev", "yangin", "kor", "ocak", "yanmak"),
            "Güçlü tutku, öfke, dönüşüm enerjisi veya dikkat edilmesi gereken yakıcı bir durumu simgeler.",
            "İçindeki enerji seni ısıtıyor mu yoksa yakıp yoruyor mu?"
        ),
        sym(
            "duman", "Duman", DreamSymbolCategory.NATURE,
            listOf("is", "dumanalti", "tutmek", "bogucu"),
            "Netlik kaybı, huzursuzluk, bir meselenin arka planındaki belirsizlik veya gergin bir atmosferi simgeler.",
            "Netleşmesini beklediğin ama kafanı bulandıran bir durum var mı?"
        ),
        sym(
            "yangin", "Yangın", DreamSymbolCategory.NATURE,
            listOf("ev yanmasi", "alevler", "itfaiye", "kul olmak"),
            "Büyük bir öfke, kriz hissi, acil çözüm ihtiyacı veya eski bir düzenin tamamen dönüşmesini simgeleyebilir.",
            "Acilen söndürmen veya ele alman gereken bir gerginlik var mı?"
        ),
        sym(
            "col", "Çöl / Kum", DreamSymbolCategory.NATURE,
            listOf("kum", "kuraklik", "vaha", "sicak col"),
            "Yalnızlık, duygusal kuraklık, susuz kalmış hissetme veya sabır gerektiren bir arayış dönemini yansıtır.",
            "Ruhunu besleyen kaynaklardan uzaklaştığını hissediyor musun?"
        ),
        sym(
            "magara", "Mağara", DreamSymbolCategory.NATURE,
            listOf("in", "karanlik gecit", "yeralti", "oyuk"),
            "İçe dönüş, sığınma, kendini koruma ve derinlerdeki duygularla baş başa kalmayı simgeler.",
            "Bir süreliğine kendi kabuğuna çekilme ihtiyacı duyuyor musun?"
        )
    )
}
