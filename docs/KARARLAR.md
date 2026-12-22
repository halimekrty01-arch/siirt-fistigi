# Alınan Kararlar

Bu dosya projedeki her tasarım kararının tek kaynağıdır. Yeni karar bir sonraki
numarayla eklenir; eski bir karar değişirse silinmez, "Durum" alanı
`Değiştirildi → Kxx` yapılır ve yeni karar eklenir. Böylece savunmada
"neden böyle yaptık, ne zaman fikir değiştirdik" sorusunun cevabı burada durur.

Brooks zorlukları: **Karmaşıklık** (gereksinim çıkarma), **Uyum** (sözleşme ve
dış kurallar), **Değişkenlik** (Hafta 11 değişiklik talebi), **Görünmezlik**
(gizli kabul testleri, doğruluğun testle kanıtı), **Sorumluluk** (Naur; kodu
açıklayıp canlı değiştirebilmek).

## Özet

| No | Karar | Brooks | Tarih | Durum |
|----|-------|--------|-------|-------|
| K1 | C# + .NET (ASP.NET Core Web API); para her yerde `decimal` | Uyum, Görünmezlik | 2026-12-12 | Değiştirildi → K27, K28 |
| K2 | Kod isimleri Türkçe, Türkçe karakter yok | Sorumluluk, Karmaşıklık | 2026-12-12 | Geçerli |
| K3 | Arayüz sözleşmesi henüz verilmedi | Uyum | 2026-12-12 | Açık risk |
| K4 | Proje kullanıcının bilgisayarında yerel klasörde | Sorumluluk | 2026-12-12 | Geçerli |
| K5 | Hesaplar C#'ta `decimal`; DB'de para kuruş cinsinden tam sayı | Değişkenlik, Görünmezlik | 2026-12-12 | Geçerli (Java: K28) |
| K6 | API testleri bellek içi SQLite kullanır (EF InMemory değil) | Görünmezlik | 2026-12-12 | Geçerli (Java: K28) |
| K7 | `DateTime.Now` yasak; `TimeProvider` kullanılır | Görünmezlik | 2026-12-12 | Geçerli (Java: K28) |
| K8 | `global.json` ile SDK .NET 10.0'a sabitlenir | Uyum | 2026-12-12 | Değiştirildi → K27 |
| K9 | API uç noktalarında hesap/iş kararı yok; her iş kuralı Cekirdek testiyle doğrulanabilir | Değişkenlik, Görünmezlik, Uyum | 2026-12-12 | Geçerli |
| K10 | Para tutarları Cekirdek'te `Para` (readonly record struct); kuruş converter yalnızca `Para`'ya | Görünmezlik, Sorumluluk | 2026-12-12 | Geçerli (Java: K28) |
| K11 | Adım 4'te `git init` + `.gitignore`; her adım sonunda commit önerisi, onay kullanıcıda | Sorumluluk, Değişkenlik | 2026-12-12 | Geçerli (`.gitignore`: K27) |
| K12 | İş akışları Cekirdek/IsAkislari'nda; veri erişimi Cekirdek'teki `I...Kayitlari` arayüzleriyle, Veri uygular; saf hesaplar ayrı sınıflar | Değişkenlik, Görünmezlik | 2026-12-12 | Geçerli |
| K13 | `Agirlik` (kg, 3 ondalık → DB'de gram `long`) ve `Oran` (yüzde, 2 ondalık → DB'de ×100 `long`) ayrı tipler; her tipin kendi converter'ı | Görünmezlik, Uyum | 2026-12-12 | Geçerli (Java: K28) |
| K14 | Kesinti türleri ve oranları koda sabit yazılmaz; geçerlilik tarihli parametre kayıtlarından okunur | Değişkenlik, Uyum | 2026-12-12 | Geçerli |
| K15 | `BirimFiyat` tipi (TL/kg, 2 ondalık → DB'de kuruş/kg `long`); `Agirlik × BirimFiyat → Para` ve yuvarlama tipin içinde | Görünmezlik, Değişkenlik | 2026-12-12 | Geçerli (Java: K28) |
| K16 | Hesap zinciri sabit; ağırlık düşümleri (`Agirlik`) ve para kesintileri (`Para`) ayrı kavramlar, ayrı hesaplayıcılar | Karmaşıklık, Görünmezlik, Değişkenlik | 2026-12-12 | Geçerli |
| K17 | Çözüm dosyası klasik `.sln` formatında (`.slnx` değil) | Uyum | 2026-12-16 | Değiştirildi → K27 |
| K18 | API minimal API stilinde (controller yok) | Değişkenlik, Sorumluluk | 2026-12-16 | Değiştirildi → K29 |
| K19 | Ortak derleme ayarları `Directory.Build.props`'ta (uyarılar hata sayılır); satır sonları `.gitattributes` ile sabit | Görünmezlik, Uyum | 2026-12-16 | Değiştirildi → K27 |
| K20 | `Para` en fazla 2 ondalıklı; giriş `TL` (katı) veya `Yuvarla` (hesap sonucu); otomatik dönüşüm yok; negatif serbest; kültürden bağımsız `ToString` | Görünmezlik, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli (Java: K28) |
| K21 | `Agirlik` (≤3 ondalık, negatif serbest, `Kg`/`Yuvarla`), `Oran` (≤2 ondalık, 0–100, yalnız katı kapı), `BirimFiyat` (≤2 ondalık, >0, yalnız katı kapı); çarpımlar sonucu kendi tipine çevirip bir kez yuvarlar | Görünmezlik, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli (Java: K28) |
| K22 | İş kuralı ihlali: `IsKuraliIhlali` (hata) + `IsKuraliKodu` (enum); ilk çiğnenen kural bildirilir, sonuç üretilmez | Görünmezlik, Uyum, Değişkenlik | 2026-12-16 | Geçerli |
| K23 | Hesaplayıcılar örneklenemez `final class` + `static` metot; girdi ve sonuç `record` | Görünmezlik, Sorumluluk | 2026-12-16 | Geçerli |
| K24 | Prototip arayüz ayrı Razor Pages projesi (`SiirtFistik.Arayuz`), yalnız Cekirdek'e bağlı, hesapları Cekirdek'ten alır, taslak veri bellekte | Uyum, Değişkenlik, Sorumluluk | 2026-12-16 | Kısmen değiştirildi → K30 → K31, K32 |
| K25 | Gereksinim belgelerinin tek kaynağı `docs/*.md`; arayüz okuyup gösterir | Görünmezlik, Sorumluluk | 2026-12-16 | Geçerli |
| K26 | Etiketler `VARSAYIM (DOĞRULANMALI)` / `AÇIK`; SORULAR.md → BELIRSIZLIK_KAYDI.md (6 tür), S-numaraları korunur | Karmaşıklık, Görünmezlik | 2026-12-16 | Geçerli |
| K27 | Java 21 + Spring Boot 4.2.0 + Maven çok modüllü (cekirdek, veri, api, arayuz); Maven Wrapper, enforcer, `-Xlint:all -Werror` | Uyum, Görünmezlik, Sorumluluk | 2026-12-16 | Geçerli |
| K28 | Değer tipleri `private` yapıcılı `final class`, içinde `BigDecimal`; `HALF_UP`; null reddedilir; C# kavramlarının Java karşılıkları | Görünmezlik, Sorumluluk | 2026-12-16 | Geçerli |
| K29 | API uç noktaları ince `@RestController` sınıflarında (minimal API yerine) | Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K30 | Prototip arayüz `arayuz` modülünde, Spring MVC + Thymeleaf | Uyum, Sorumluluk | 2026-12-16 | Değiştirildi → K31 |
| K31 | Arayüz React + TypeScript + Tailwind (Vite) `arayuz/` klasöründe; veriyi Spring Boot api'den alır; `npm run gelistir` ikisini birden başlatır | Uyum, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K32 | Arayüz hiçbir iş hesabı yapmaz; gösterdiği her hesaplanmış sayı api üzerinden cekirdek'ten gelir. Model adları Türkçe (K2), İngilizce eşlemesi belgede | Görünmezlik, Değişkenlik | 2026-12-16 | Geçerli |
| K33 | Kayıtlar şimdilik bellekte (`veri/.../bellek/`); kayıt yapan her uç nokta `IslemOzeti` döner ve İşlem Günlüğü'ne yazar; hata yanıtı `{kod, mesaj, alan}`, iş kuralı 422, okunamayan istek 400 | Görünmezlik, Değişkenlik, Uyum | 2026-12-16 | Saklama kısmı değiştirildi → K43; İşlem Günlüğü kalıcı → K55; işlem özeti ve hata biçimi geçerli |
| K34 | Üretici kimlik ve iletişim bilgileri değer tipleriyle: `KimlikNo` (`TcKimlikNo` kontrol haneli / `VergiNo` 10 hane), `Iban` (mod-97), `Telefon` (cep); dışarıya maskeli | Karmaşıklık, Uyum | 2026-12-16 | Geçerli |
| K35 | Net ağırlık iki aşamalı: kantarda `KantarFisi` (brüt, dara, tartım neti), kalitede ayrı kayıt (nem, yabancı madde, sınıf, kesin net). Fişin durum geçmişi var; durum yalnızca bir sonrakine ilerler (`FisDurumGecisi`). "Otomatik net" api önizlemesinden | Değişkenlik, Görünmezlik, Karmaşıklık | 2026-12-18 | Geçerli |
| K36 | Kalite: `KaliteAnalizi` kaydı (fiş başına bir, tek sınıf); sınıf listesi parametre kaydı (`KaliteSinifi` kod/ad/aktif), koda yazılmaz; fiyat çarpanı ve sınıf firesi modele eklenmez, ekranda AÇIK. Yeni durum `KALITE_BELIRLENDI` | Değişkenlik, Karmaşıklık, Görünmezlik | 2026-12-18 | Geçerli |
| K37 | Fiyat: `GunlukFiyat` (gün + sınıf → TL/kg, günde tek); `FiyatBelirlemeKurali` (teslim günü, sınıfın fiyatı; yoksa hesap yok); `FisFiyati` ayrı kayıt (tutar = net × fiyat, bir kez yuvarlanır); fiyatlandırma fiş başına kullanıcı düğmesiyle, fiş "Fiyatlandı" | Uyum, Değişkenlik, Görünmezlik | 2026-12-18 | Geçerli |
| K38 | Avans ve kesinti: avans yalnızca nakit TL (`AvansKaydi`; tutar > 0, gelecek tarih yok); açık avans `AvansDurumu`'nda; kesinti oranları `KesintiParametresiGirisi` (aynı tür çakışamaz, "Bitir" ile kapatılır, kendiliğinden kapanma yok); `KesintiHesaplayici` (brüt üzerinden, tür başına bir kez, ödeme günü oranı) | Değişkenlik, Uyum, Görünmezlik | 2026-12-18 | Geçerli |
| K39 | Ödeme: `OdemeHesaplayici` (K16 zinciri; avans en eskisinden, net ≥ 0); `UreticiOdemesi` ("Fiyatlandı" fişlerin hepsi, ödeme tarihi bugün; önizle / kaydet); fişler "Ödemeye Hazır" olur, ödemenin tek durumu "hesaplandı" (onay/iptal AÇIK); avans kalanı ödemelerdeki mahsuplardan | Karmaşıklık, Görünmezlik, Değişkenlik | 2026-12-18 | Geçerli |
| K40 | Depo: giriş kalite analizi kaydedilince (`KaliteSiniflandirma`), kesin net + sınıf, tarih = teslim günü; `StokHesaplayici` (sınıfa göre, tarihteki stok, kantarda bekleyen tartım neti); çıkış ve depo firesi AÇIK | Karmaşıklık, Uyum, Değişkenlik | 2026-12-18 | Geçerli |
| K41 | Raporlar: üretici hesap dökümü, günlük alım özeti, dönemsel kesinti özeti (saf hesaplayıcılar + `RaporHazirlama`, yazma yok); dönem uç günler dahil, kayıt kendi günüyle döneme girer; ekran + yazdırma, CSV/PDF AÇIK | Karmaşıklık, Görünmezlik | 2026-12-18 | Geçerli; CSV → K57 |
| K42 | Gereksinim ve Belirsizlik Kaydı ekranı `docs/*.md`'yi Vite ile derlemede okur (kopya yok, API'siz); Markdown `react-markdown` + `remark-gfm`; etiketler rozet, S/K/Gİ başlıkları kısa adres; sayfa ayrı parça | Görünmezlik, Sorumluluk | 2026-12-18 | Geçerli |
| K43 | Veri katmanı SQLite + açık SQL (`JdbcClient`), JPA yok; tam sayı sütunlar (kuruş, gram, baz puan, kuruş/kg) değer tiplerinin kendi dönüşümleriyle; `schema.sql`; `ICalismaBirimi` (tek işlem); kimlik sayacı tablosu | Görünmezlik, Sorumluluk, Değişkenlik | 2026-12-18 | Geçerli |
| K44 | Fiş durum geçişleri açık tablo (`FisDurumGecisi`); durumların iş soruları (`kantardaBekliyor`, `fiyatBekliyor`) `FisDurumu` yapıcısında; yazılış sırasına (`ordinal`/`compareTo`) dayanan karar yok; bekçi test | Görünmezlik, Değişkenlik | 2026-12-18 | Geçerli |
| K45 | API'nin bugünkü hâli `docs/API_SOZLESMESI.md`'de (resmî sözleşme değil, K3); bekçi test `ApiSozlesmesiTest` uç noktaları ve hata kodlarını belgeyle karşılaştırır; ölçülen üç tutarsızlık belgede, düzeltilmedi | Uyum, Görünmezlik | 2026-12-18 | Geçerli |
| K46 | Hata yanıtları tek biçimde `{kod, mesaj, alan}`: parametre hataları 400 `GECERSIZ_ISTEK`, detayda olmayan kayıt 404 + kod (S31); tek üretici için yapılan hesaplar olmayan üreticide `URETICI_BULUNAMADI`, liste süzgeçleri boş liste | Uyum, Görünmezlik | 2026-12-18 | Geçerli |
| K47 | Üretici güncelleme (Gİ-02): kimlik no ve numara sabit, diğer alanlar değişir; IBAN `null` değişmez / `""` silinir; eski değer yalnızca işlem özetinde; `PUT /api/ureticiler/{id}` | Değişkenlik, Uyum | 2026-12-18 | Geçerli |
| K48 | Mimari stil: modüler monolit, içi hexagonal (portlar `I...Kayitlari`, bağdaştırıcılar `veri/sqlite` ve api); mikroservis ve olay güdümlü seçilmedi | Görünmezlik, Sorumluluk, Değişkenlik | 2026-12-18 | Geçerli |
| K49 | Saat başlangıcı ayarlanabilir: `siirtfistik.saat-baslangici` (ör. `2026-12-31T23:59`) verilirse uygulamanın saati o andan başlayıp akar, verilmezse gerçek saat; testler "bugünü" uygulamanın saatinden okur | Görünmezlik, Değişkenlik | 2026-12-20 | Geçerli |
| K50 | Bağımsız kara kutu doğrulama paketi (`dogrulama/`, Node, yalnız HTTP, kendi kâhini) ve onun bulduğu iki hatanın düzeltmesi: yazma işlemleri `BEGIN IMMEDIATE`, TASLAK VERİ web sunucusundan önce; beklenmeyen hata da `{kod, mesaj, alan}` (500 `BEKLENMEYEN_HATA`) | Görünmezlik, Uyum | 2026-12-20 | Geçerli |
| K51 | Ara teslim (Hafta 9) eksiksiz: diyagramlar belgedeki `mermaid` metninden çizilir (tam ekran, yakınlaştırma); makinece okunabilir sözleşme `docs/openapi.json` (OpenAPI 3.1) API Sözleşmesi belgesinden **üretilir**; bağımsız paket her isteği ve hata kodunu ona karşı denetler; tek giriş sayfası `ARA_TESLIM.md` | Uyum, Görünmezlik | 2026-12-20 | Geçerli |
| K52 | Görsel kimlik: fıstık temalı tema tek yerde (`arayuz/src/index.css`: renk ölçeği, Inter yazı tipi, `kart` / `dugme-ana` / `sayfa-basligi`); gruplu koyu kenar çubuğu, simgeler (`Gorsel.tsx`, lucide-react); Pano'da bugünün özeti yalnızca API sayılarıyla | Görünmezlik | 2026-12-20 | Geçerli |
| K53 | Dağıtım: arayüz jar'ın içinde (tek adres, `ArayuzSunucusu`); `npm run paketle` → gömülü Java'lı `SiirtFistik.exe` + zip (`jpackage`), port 8765, açılınca tarayıcı (`TarayiciAcici`); bulut için `Dockerfile` (denenmedi) | Uyum, Görünmezlik | 2026-12-20 | Geçerli |
| K54 | Giriş ve yetki: 5 rol (`Rol`), işlem × rol tablosu (`YetkiKurali`, S22), PBKDF2 parola özeti (`ParolaOzeti`), `kullanici` tablosu, çerezli oturum (`/api/oturum`), `@Yetki` + `YetkiDenetimi` (401 `OTURUM_GEREKLI`, 403 `YETKI_YOK`); denetim ayarlı, varsayılan kapalı, pakette açık (S35); arayüzde giriş ekranı ve yetkiye göre kilitli formlar | Karmaşıklık, Uyum, Sorumluluk | 2026-12-20 | Geçerli (VARSAYIM) |
| K55 | Kullanıcı yönetimi (`KullaniciYonetimi`: ekle, ad/rol/aktiflik, parola sıfırla, kendi parolası; silme yok, pasifleştirme; son yönetici korunur), `@Yetki(herZaman)`; kalıcı İşlem Günlüğü (`islem_kaydi`, `?yapan`/`?model`/`?enFazla`); giriş denemesi sınırı (5 yanlış → 5 dk, 429); arayüzde Kullanıcılar, İşlem Günlüğü, Hesabım | Sorumluluk, Karmaşıklık | 2026-12-21 | Geçerli (VARSAYIM) |
| K56 | Veritabanı yedeği: günlük otomatik (`yedekler/siirtfistik-YYYY-AA-GG.db`, en yeni 7), Yönetici anlık indirir (`VACUUM INTO`), geri yükleme uygulama kapalıyken dosya değiştirerek; `/api/yedekler` her zaman denetlenir, indirme günlüğe yazılır | Sorumluluk, Görünmezlik | 2026-12-21 | Geçerli (VARSAYIM) |
| K58 | Proje raporu uygulamadan ayrı belge: `rapor/rapor.html` → `npm run rapor` → `rapor/Siirt_Fistigi_Proje_Raporu.pdf` (Chrome/Edge headless, ek paket yok); docs'u özetler, kopyalamaz; ekler (kriter, belirsizlik, uç nokta listeleri) her üretimde docs'tan okunur; kapsam diyagramı elle SVG, ER `sema.sql`'den | Görünmezlik, Sorumluluk | 2026-12-22 | Geçerli |
| K57 | Raporlar CSV olarak indirilir: arayüzde `csv.ts` (API'nin metinlerinden, hesap yok), Türkçe Excel biçimi (`;`, ondalık virgül, UTF-8 BOM), "yok" boş hücre, formül enjeksiyonuna karşı koruma; PDF AÇIK | Uyum, Görünmezlik | 2026-12-21 | Geçerli (VARSAYIM) |

## Ayrıntılar

### K1 — Dil, çatı ve para tipi
- **Karar:** C# + .NET, ASP.NET Core Web API. Para tutarları her yerde
  `decimal`; `double` ve `float` hiç kullanılmaz.
- **Gerekçe:** `double` ikili kayan noktadır; 0,1 + 0,2 tam 0,3 etmez, kuruş
  farkları birikir. `decimal` onluk tabanda tam çalışır.
- **Brooks:** Uyum (ödeme tutarı dış kurallara kuruşu kuruşuna uymalı),
  Görünmezlik (kuruş farkı gizli testte yakalanır).
- **Durum:** Değiştirildi → K27 (dil/çatı), K28 (para tipi `BigDecimal`). "Para
  asla `double`/`float` değil" kuralı aynen geçerlidir.
- **Tarih:** 2026-12-12

### K2 — İsimlendirme
- **Karar:** Sınıf, metot, değişken adları Türkçe (`Uretici`, `KantarFisi`,
  `GunlukFiyat`); Türkçe karakter kullanılmaz (ı→i, ş→s, ğ→g, ü→u, ö→o, ç→c).
- **Gerekçe:** Kod, alanın (fıstık alımı) diliyle konuşur; savunmada
  gereksinimle kod arasındaki bağ doğrudan görülür. Türkçe karakterler
  derleyicide sorun çıkarmaz ama klavye, dosya adı ve araç uyumsuzluğu riski
  taşır.
- **Brooks:** Sorumluluk, Karmaşıklık.
- **Tarih:** 2026-12-12

### K3 — Arayüz sözleşmesi
- **Karar:** Sözleşme henüz verilmedi. Sözleşme gelene kadar API katmanı
  ince tutulur; iş kuralları API'ye bağımlı olmaz.
- **Not (2026-12-18, K45):** API'nin bugünkü hâli `docs/API_SOZLESMESI.md`'de
  yazılı ve testle kodla eşit tutuluyor. Resmî sözleşme gelince o belgeyle
  karşılaştırılacak; farklar oradan listelenir.
- **Gerekçe:** Sözleşmedeki alan adları ve formatlar bilinmediğinden onları
  iş kurallarına sızdırmak, sözleşme gelince geniş çaplı değişiklik demektir.
- **Brooks:** Uyum.
- **Tarih:** 2026-12-12

### K4 — Çalışma yeri
- **Karar:** Proje kullanıcının bilgisayarındaki yerel klasörde durur.
- **Gerekçe:** Kullanıcı kodun sahibidir ve savunmada canlı değiştirecektir.
- **Brooks:** Sorumluluk.
- **Tarih:** 2026-12-12

### K5 — Para hesabı ve saklama
- **Karar:** İş kuralları ve tüm para hesapları C# kodunda `decimal` ile
  yapılır. Veritabanında para alanları **kuruş cinsinden tam sayı**
  (`long` / SQLite `INTEGER`) saklanır; dönüşümü EF Core value converter
  yapar. Yuvarlama tek bir yardımcı sınıfta toplanır.
- **VARSAYIM (DOĞRULANMALI) — yuvarlama:** Tutarlar 2 ondalığa, yarım değerler sıfırdan
  uzağa (`MidpointRounding.AwayFromZero`, "yarım yukarı") yuvarlanır. Kural
  netleşince yalnızca o yardımcı sınıf değişir. → Bkz. BELIRSIZLIK_KAYDI.md, S9.
- **Gerekçe:** SQLite'ın gerçek `decimal` tipi yok; EF Core decimal'i metin
  olarak saklar ve SQL'de toplama/sıralama çalışmaz. Kuruş tam sayısıyla
  hem kesinlik hem SQL toplama korunur. Hesapların C#'ta olması iş
  kurallarını veritabanı olmadan test edilebilir kılar.
- **Brooks:** Değişkenlik (kural tek yerde değişir), Görünmezlik (birim testi).
- **Java karşılığı (K28):** `decimal` → `BigDecimal`; EF value converter →
  JPA `AttributeConverter`; `AwayFromZero` → `RoundingMode.HALF_UP`.
- **Tarih:** 2026-12-12

### K6 — Test veritabanı
- **Karar:** API testleri EF InMemory sağlayıcısını değil, bellek içi SQLite
  (`DataSource=:memory:`) kullanır.
- **Gerekçe:** EF InMemory gerçek bir veritabanı değildir; kısıtları,
  benzersizlik kurallarını ve SQL çevirisini denetlemez. Bellek içi SQLite,
  üretimdekiyle aynı motoru kullanır, testler gerçeği yansıtır.
- **Brooks:** Görünmezlik.
- **Java karşılığı (K28):** EF yerine JPA; test veritabanı yine bellek içi SQLite.
- **Tarih:** 2026-12-12

### K7 — Zaman
- **Karar:** Kod `DateTime.Now` / `DateTime.UtcNow` çağırmaz; .NET'in
  `TimeProvider` sınıfı enjekte edilir.
- **Gerekçe:** Günlük fiyat, teslim tarihi ve raporlar tarihe bağlıdır.
  Testlerde tarih sabitlenebilmelidir, yoksa testler güne göre değişir.
- **Brooks:** Görünmezlik.
- **Java karşılığı (K28):** `TimeProvider` → `java.time.Clock` enjekte edilir;
  `LocalDate.now()` / `Instant.now()` argümansız çağrılmaz.
- **Tarih:** 2026-12-12

### K8 — SDK sürümü
- **Karar:** Proje kökündeki `global.json` SDK'yı `10.0.100` ve üzeri
  10.0.x sürümlerine sabitler (`rollForward: latestFeature`); .NET 11
  gibi başka bir ana sürüme kaymaz.
- **Gerekçe:** .NET 8 desteği Kasım 2026'da bitti; .NET 10 güncel uzun destekli
  sürüm. Hocanın bilgisayarında farklı SDK ile derlenip farklı davranması
  engellenir.
- **Brooks:** Uyum.
- **Durum:** Değiştirildi → K27 (Maven Wrapper + enforcer).
- **Tarih:** 2026-12-12

### K9 — İş kuralları API'de değil
- **Karar:** API uç noktalarında hiçbir hesap veya iş kararı bulunmaz. Uç nokta
  yalnızca isteği okur, Cekirdek'i çağırır, sonucu sözleşmedeki biçime çevirir.
  Her iş kuralı bir Cekirdek testiyle (veritabanı ve HTTP olmadan)
  doğrulanabilir olmalıdır.
- **Gerekçe:** Kural API'de olursa yalnızca yavaş uçtan uca testlerle
  denetlenebilir; sözleşme değişince kural da yanlışlıkla değişebilir. Kuralı
  tek yerde tutmak Hafta 11 değişikliğini yerel tutar.
- **Brooks:** Değişkenlik, Görünmezlik, Uyum.
- **Tarih:** 2026-12-12

### K10 — `Para` tipi
- **Karar:** Para tutarları düz `decimal` değil, Cekirdek'te `Para` adlı
  `readonly record struct` ile temsil edilir (içinde `decimal`). Toplama,
  çıkarma ve yuvarlama bu tipte yapılır. Kuruş value converter'ı
  **yalnızca** `Para` tipine uygulanır.
  Ağırlık, oranlar (nem, fire %) ve birim fiyat (TL/kg) `Para` değildir.
- **VARSAYIM (DOĞRULANMALI) — hassasiyet, S5 ve S9 cevaplanana kadar:**
  - Ağırlık: kg cinsinden, 3 ondalık (gram hassasiyeti). → K13: `Agirlik` tipi.
  - Oranlar (nem, fire, kesinti): yüzde cinsinden, 2 ondalık (ör. %12,50). → K13: `Oran` tipi.
  - Birim fiyat: TL/kg cinsinden, 2 ondalık. → K15: `BirimFiyat` tipi.
  - Ağırlık × birim fiyat çarpımının ara sonucu yuvarlanmaz; `Para`'ya
    dönüşürken K5'teki kuralla bir kez yuvarlanır.
- **Gerekçe:** Düz `decimal` ile "bu sayı TL mi, kg mı, yüzde mi?" karışabilir;
  derleyici kg ile TL'nin toplanmasını engellemez. `Para` tipi bunu engeller ve
  yuvarlama kuralını tek yere bağlar. Converter'ın yalnızca `Para`'ya
  uygulanması, ağırlık gibi kuruşla ilgisi olmayan değerlerin yanlışlıkla
  kuruşa çevrilmesini önler.
- **Brooks:** Görünmezlik (tip hatası derlemede yakalanır), Sorumluluk.
- **Java karşılığı (K28):** `readonly record struct` yerine `final class`, içinde `BigDecimal`.
- **Tarih:** 2026-12-12

### K11 — Sürüm kontrolü
- **Karar:** Adım 4'te projeler oluşturulmadan önce `git init` yapılır ve
  `.gitignore` eklenir (`bin/`, `obj/`, `*.db`, `.vs/`). Her adımın sonunda
  anlamlı mesajlı bir commit önerilir; commit'i kullanıcı onaylar.
- **Gerekçe:** Her kararın kodda ne zaman ve neden yapıldığı geçmişte görünür;
  Hafta 11 değişikliğinin farkı (diff) tek commit olarak gösterilebilir.
  Veritabanı dosyası ve derleme çıktıları repoya girmez.
- **Brooks:** Sorumluluk, Değişkenlik.
- **Not (K27):** `.gitignore` Java'ya göre güncellendi (`target/`, `.idea/`, `*.iml`, `*.db`).
- **Tarih:** 2026-12-12

### K12 — İş akışlarının yeri ve veri erişimi
- **Karar:** Birden çok adımlı iş akışları (ör. "ödeme yap") Cekirdek'te
  `IsAkislari/` altında durur. Veriye erişim Cekirdek'te tanımlı arayüzlerle
  (`IKantarFisiKayitlari`, `IAvansKayitlari`, `ICalismaBirimi` …) yapılır; bu
  arayüzleri Veri projesi uygular. Saf hesaplar (`...Hesaplayici`) ve iş
  kuralları (ör. `FiyatBelirlemeKurali`) akışlardan ayrı sınıflardır ve
  veritabanı, ağ, dosya erişimi yapmaz. Ayrı bir "Application" katmanı
  açılmaz.
- **İsimlendirme:** Veri erişim arayüzleri `...Kayitlari` ekiyle adlandırılır,
  `...Deposu` değil; çünkü alan dilinde "depo" fıstık ambarıdır (bkz. CLAUDE.md
  sözlüğü).
- **Gerekçe:** Akış kuralları (avans kapanır mı, aynı fiş iki kez ödenir mi)
  da iş kuralıdır; K9 gereği Cekirdek testiyle, sahte kayıtlarla, veritabanı
  olmadan doğrulanabilmelidir. Bağımlılık yönü korunur: Cekirdek hiçbir
  projeyi tanımaz.
- **Brooks:** Değişkenlik, Görünmezlik.
- **Tarih:** 2026-12-12

### K13 — `Agirlik` ve `Oran` tipleri
- **Karar:** Cekirdek'te `Para` gibi ayrı `readonly record struct` tipler:
  - `Agirlik` — kg cinsinden, 3 ondalık. Veritabanında **gram** cinsinden `long`.
  - `Oran` — yüzde cinsinden, 2 ondalık (ör. %12,50). Veritabanında
    **×100** ölçeklenmiş `long` (%12,50 → 1250).
  Her tipin (`Para`, `Agirlik`, `Oran`) kendi converter'ı vardır. Converter'lar
  katıdır: izin verilenden fazla ondalıklı değer gelirse sessizce yuvarlamaz,
  hata verir (yuvarlama yalnızca Cekirdek'te, bilinçli yapılır).
- **Gerekçe:** Depo stoku bir kg toplamıdır; `decimal` SQLite'ta metin olarak
  saklanırsa `Sum()` hata verir. Tam sayı saklama SQL'de toplama ve sıralamayı
  mümkün kılar. Ayrı tipler kg ile TL'nin ya da yüzde ile kg'nin karışmasını
  derleme anında engeller.
- **Açık nokta (kapandı → K15):** Birim fiyat (TL/kg) ayrı tip değildi; K15
  ile `BirimFiyat` tipi eklendi.
- **Brooks:** Görünmezlik, Uyum.
- **Java karşılığı (K28):** `final class`; converter'lar JPA `AttributeConverter`.
- **Tarih:** 2026-12-12

### K14 — Kesinti parametreleri
- **Karar:** Kesinti türleri ve oranları koda sabit yazılmaz. Geçerlilik
  tarihli bir parametre yapısından okunur: kesinti türü, `Oran`, başlangıç
  tarihi, bitiş tarihi. Okuma `IKesintiParametresiKayitlari` arayüzüyle yapılır.
- **VARSAYIM (DOĞRULANMALI) — S8, S14 cevaplanana kadar:**
  - Bir ödemede, **ödeme tarihinde** geçerli olan oran uygulanır.
  - Başlangıç ve bitiş tarihleri dahildir; bitiş tarihi boşsa süresizdir.
  - Aynı kesinti türü için geçerlilik aralıkları çakışamaz (kayıt sırasında
    reddedilir).
- **Gerekçe:** Yasal oranlar yıl içinde değişebilir; eski ödemeler eski oranla
  yeniden hesaplanabilmeli, yeni oran kod değişmeden girilebilmelidir.
  Hafta 11 değişiklik talebi büyük olasılıkla bir oran veya kesinti türü
  olacaktır.
- **Brooks:** Değişkenlik, Uyum.
- **Tarih:** 2026-12-12

### K15 — `BirimFiyat` tipi
- **Karar:** Cekirdek'te `BirimFiyat` adlı `readonly record struct`: TL/kg
  cinsinden, içinde `decimal`. Veritabanında **kuruş/kg** cinsinden `long`
  (285,50 TL/kg → 28550), kendi katı converter'ıyla.
  `Agirlik × BirimFiyat → Para` çarpımı ve sonucun yuvarlanması bu tipin
  içinde tanımlıdır: ara sonuç (ör. 123,456 kg × 285,50 = 35.246,688) hiç
  yuvarlanmadan hesaplanır, `Para`'ya dönüşürken K5 kuralıyla **bir kez**
  yuvarlanır.
- **VARSAYIM (DOĞRULANMALI) — S9:** 2 ondalık.
- **Gerekçe:** Günlük fiyatlar sıralanabilir/raporlanabilir olmalı; `decimal`
  SQLite'ta metin olarak saklanır (K13 ile aynı sorun). Çarpımı tipin içine
  koymak "tutar nasıl hesaplanır" sorusunun cevabını tek satıra indirir ve
  kg × kg, TL × TL gibi anlamsız çarpımları derlemede engeller.
- **Brooks:** Görünmezlik, Değişkenlik.
- **Java karşılığı (K28):** `final class`; çarpım `birimFiyat.tutar(agirlik)`.
- **Tarih:** 2026-12-12

### K16 — Hesap zinciri; ağırlık düşümü ≠ para kesintisi
- **Karar:** Bir fişten net ödemeye giden zincir sabittir:

  ```
  brüt kg
    − dara                                  ┐
    − nem düşümü                            │ NetAgirlikHesaplayici
    − yabancı madde / fire düşümü           │ (Agirlik üzerinde)
  = net kg                                  ┘
  × birim fiyat (BirimFiyat)                → fiş brüt tutarı (Para, fiş başına yuvarlanır)
  Σ fiş brüt tutarları                      → ödeme brütü
    − para kesintileri                      ┐ KesintiHesaplayici (Para üzerinde, K14 parametreleri)
  = net alacak                              ┘
    − avans mahsubu                         ┐ OdemeHesaplayici
  = net ödeme                               ┘
  ```

  **Düşüm** ağırlıktan (kg), **kesinti** paradan (TL) düşülen şeydir; ayrı
  kavramlar, ayrı hesaplayıcılar, ayrı testlerdir. `OdemeHesaplayici` zinciri
  birleştirir ama düşüm ya da kesinti kuralı içermez.
- **VARSAYIM (DOĞRULANMALI) — net ağırlığın zamanı, S4:** Net ağırlık **fiş oluşurken**
  (tartım ve nem/yabancı madde ölçümü girildiğinde) hesaplanır ve fişte
  saklanır: brüt, dara, ölçülen oranlar, her düşümün kg'ı ve net kg.
  Ödeme sırasında yeniden hesaplanmaz, yalnızca okunur.
  - *Neden:* Depo stoku girişi net kg ile ve teslim anında olur, ödemeyi
    beklemez. Üreticiye verilen fiş net kg'yi gösterir; sonradan değişmesi
    belgeyle sistemin çelişmesi demektir.
- **VARSAYIM (DOĞRULANMALI) — düşüm kuralları, S4:**
  - Nem ve yabancı madde düşümleri aynı taban üzerinden hesaplanır:
    (brüt − dara). Birbirinin ardından (zincirleme) uygulanmaz.
  - Ölçülen oranın tamamı düşülür; "standart nem" gibi bir eşik yoktur.
  - Her düşüm `Agirlik` tipinde grama, yarım yukarı (`AwayFromZero`) yuvarlanır.
- **Gerekçe:** Düşüm ve kesinti karışırsa (ör. nem kesintisi TL'den düşülürse)
  kuruş farkları ve yanlış stok oluşur. Ayrı hesaplayıcılar her kuralı tek
  başına test edilebilir kılar (K9); Hafta 11'de yeni bir düşüm veya kesinti
  türü tek sınıfa eklenir.
- **Brooks:** Karmaşıklık, Görünmezlik, Değişkenlik.
- **Tarih:** 2026-12-12

### K17 — Çözüm dosyası formatı
- **Karar:** `SiirtFistik.sln` klasik formatta oluşturulur
  (`dotnet new sln --format sln`).
- **Gerekçe:** .NET 10 varsayılan olarak yeni `.slnx` formatını üretir; eski
  Visual Studio sürümleri onu açamaz. Hocanın bilgisayarındaki sürüm
  bilinmediğinden her yerde açılan format seçildi.
- **Brooks:** Uyum.
- **Durum:** Değiştirildi → K27 (çözüm dosyası yerine üst `pom.xml`).
- **Tarih:** 2026-12-16

### K18 — Minimal API
- **Karar:** Uç noktalar controller sınıflarıyla değil, minimal API ile
  (`app.MapPost("/odemeler", ...)`) tanımlanır.
- **Gerekçe:** Uç nokta kısa bir fonksiyondur; içine iş mantığı yazmak için
  yer yoktur, K9 ("API ince") doğal olarak korunur. Savunmada bir uç nokta
  birkaç satırda gösterilebilir.
- **VARSAYIM (DOĞRULANMALI) — S2:** Şablondaki HTTP→HTTPS yönlendirmesi
  (`UseHttpsRedirection`) kaldırıldı. Gizli testlerin API'ye nasıl
  bağlanacağı bilinmiyor; düz HTTP ile çağrılırsa yönlendirme testleri
  bozabilir. S2 cevaplanınca yeniden değerlendirilecek.
- **Brooks:** Değişkenlik, Sorumluluk.
- **Durum:** Değiştirildi → K29. HTTPS VARSAYIMı (S2) K29'a taşındı.
- **Tarih:** 2026-12-16

### K19 — Ortak derleme ayarları ve satır sonları
- **Karar:** Kökteki `Directory.Build.props` tüm projelere uygulanır:
  `net10.0`, `ImplicitUsings`, `Nullable` açık, `TreatWarningsAsErrors` açık.
  Bu ayarlar `.csproj` dosyalarından kaldırıldı; `.csproj` yalnızca paket ve
  referans içerir. `.gitattributes` metin dosyalarını LF, `.sln`'i CRLF
  olarak sabitler.
- **Gerekçe:** Ayar tek yerde değişir. Uyarıların hata sayılması, olası null
  hatalarının gizli testte değil derlemede yakalanmasını sağlar. Satır sonu
  sabitlemesi farklı bilgisayarlarda sahte "her satır değişti" farklarını
  önler.
- **Brooks:** Görünmezlik, Uyum.
- **Durum:** Değiştirildi → K27 (üst `pom.xml`; `.gitattributes` güncellendi).
- **Tarih:** 2026-12-16

### K20 — `Para` tipinin kuralları
- **Karar:** (`Cekirdek/Degerler/Para.cs`)
  - Bir `Para` her zaman **en fazla 2 ondalıklıdır**; 12,345 TL diye bir Para
    var olamaz. Ara hesaplar düz `decimal` kalır.
  - Para'ya giriş yalnızca iki kapıdandır: `Para.TL(x)` dışarıdan gelen
    tutarlar için katıdır (fazla ondalıkta `ArgumentException`);
    `Para.Yuvarla(x)` hesap sonuçları içindir ve yuvarlama kuralının tek
    yeridir. Veritabanı için `Kurus` / `Para.Kurustan`.
  - `decimal` ↔ `Para` otomatik dönüşümü yoktur; `Para × Para`, `Para ÷ Para`
    tanımlı değildir. `+`, `-`, karşılaştırma ve `Para.Topla` vardır.
  - Negatif tutara izin verilir; "net ödeme eksi olamaz" gibi kurallar
    hesaplayıcılarda durur.
  - Değer ölçeği 2'ye sabitlenir (1,5 → 1,50); `ToString` kültürden bağımsızdır
    ("1234.56 TL").
  - Değer tipleri `Cekirdek/Degerler/` altında durur.
- **VARSAYIM (DOĞRULANMALI):** Hatalı girişte standart `ArgumentException`; alanımıza özgü hata
  tipi iş akışları yazılınca ayrıca değerlendirilecek.
- **Gerekçe:** Toplama/çıkarma 2 ondalığı kendiliğinden korur, böylece katı
  kuruş converter'ı (K13) hiç hata vermez ve "nerede yuvarlandı?" sorusunun
  cevabı her zaman bir `Yuvarla` çağrısıdır. Otomatik dönüşüm olmaması kg'ın
  yanlışlıkla TL'ye dönüşmesini engeller. Kültürden bağımsız yazım, testlerin
  Türkçe ve İngilizce Windows'ta aynı sonucu vermesini sağlar.
- **Kanıt:** `ParaTestleri` (26 test). Yuvarlama kuralı geçici olarak
  `ToEven`'a çevrildiğinde 3 testin kırıldığı görüldü; testler kuralı
  gerçekten denetliyor.
- **Brooks:** Görünmezlik, Değişkenlik, Sorumluluk.
- **Java karşılığı (K28):** `cekirdek/.../degerler/Para.java`; kapılar `Para.tl`,
  `Para.yuvarla`, `kurus()` / `Para.kurustan`; liste toplamı `Para.hepsiniTopla`;
  hata tipi `IllegalArgumentException`. Kanıt Java'da yeniden yapıldı: `ParaTest`,
  `HALF_EVEN` → 3 test kırıldı.
- **Tarih:** 2026-12-16

### K21 — `Agirlik`, `Oran`, `BirimFiyat` tipleri
- **Karar:** (`Cekirdek/Degerler/`) Üçü de `Para`'nın kalıbını izler (gizli
  yapıcı, sabit ölçek, kültürden bağımsız `ToString`). Farklar:

  | | `Agirlik` | `Oran` | `BirimFiyat` |
  |---|---|---|---|
  | Değer özelliği | `Kilogram` | `YuzdeDegeri` | `TLKgDegeri` |
  | Ondalık | 3 | 2 | 2 |
  | Veritabanı `long` | `Gram` / `Gramdan` | `BazPuan` / `BazPuandan` | `KurusKg` / `KurusKgdan` |
  | Katı kapı | `Agirlik.Kg` | `Oran.Yuzde` | `BirimFiyat.TLKg` |
  | Yuvarlayan kapı | `Agirlik.Yuvarla` (grama) | yok | yok |
  | Aralık | serbest (negatif dahil) | 0–100 | > 0 |

  Çarpımlar sonucu kendi tipine çevirir ve yuvarlama bu dönüşümde bir kez
  yapılır:
  - `agirlik.Yuzdesi(oran)` → `Agirlik` (grama) — düşümler için
  - `para.Yuzdesi(oran)` → `Para` (kuruşa) — kesintiler için
  - `agirlik * birimFiyat` (iki yönde) → `Para` (kuruşa) — fiş tutarı için

  Ondalık kontrolü her tipte ayrıdır; ortak yardımcı sınıf yoktur (her dosya
  tek başına okunur, kurallar bağımsız değişebilir). `Oran` ve `BirimFiyat`'ın
  veritabanı kapıları (`BazPuandan`, `KurusKgdan`) da aynı kurallardan geçer;
  bozuk veritabanı değeri sessizce kabul edilmez.
- **VARSAYIM (DOĞRULANMALI):**
  - `Agirlik.YuvarlamaKurali`: yarım gram sıfırdan uzağa (S4, S5); `Para`'nın
    kuralından bağımsız sabit.
  - `Oran` 0–100 aralığında (S6: kalite katsayısı %100'ü aşarsa gevşetilir ya
    da ayrı `Katsayi` tipi açılır).
  - `BirimFiyat` sıfırdan büyük (sıfır/eksi fiyat yanlış giriş sayılır).
  - Hatalı girişte `ArgumentException` (ondalık) ve
    `ArgumentOutOfRangeException` (aralık).
- **Bilinen sınır:** `default(BirimFiyat)` C# struct kuralı gereği yapıcıyı
  atlar ve 0 TL/kg olur. Fiyat yalnızca `TLKg`/`KurusKgdan` ile oluşturulur.
- **Gerekçe:** Oran ve fiyat hiçbir zaman hesapla üretilmez; yuvarlayan kapı
  olmaması, cihazdan ya da kullanıcıdan gelen fazla hassas değerin sessizce
  değiştirilmesini engeller. Çarpımın sonucu kendi tipine dönüştürmesi, ara
  sonucun bir değişkende saklanıp yanlışlıkla iki kez yuvarlanmasını ya da
  hiç yuvarlanmamasını imkânsız kılar.
- **Kanıt:** 82 test (Para 31, Agirlik 21, Oran 15, BirimFiyat 15; `[Theory]`
  satırları dahil). Her kural geçici olarak bozuldu ve testlerin kırıldığı
  görüldü: ağırlık yuvarlaması `ToEven` → 2 test; oran üst sınırı kaldırıldı
  → 2 test; sıfır fiyata izin verildi → 2 test.
- **Brooks:** Görünmezlik, Değişkenlik, Sorumluluk.
- **Java karşılığı (K28):** Adlar küçük harfle başlar (`Agirlik.kg`, `Oran.yuzde`,
  `BirimFiyat.tlKg`, `kilogram()`, `bazPuan()` …); aralık hatası da
  `IllegalArgumentException`; `agirlik * fiyat` → `birimFiyat.tutar(agirlik)` (tek
  yön). `default(BirimFiyat)` sınırı Java'da yoktur. Kanıt Java'da yeniden
  yapıldı: 84 test (Para 31, Agirlik 22, Oran 16, BirimFiyat 15); aynı üç
  bozma denemesi yine 2'şer test kırdı.
- **Tarih:** 2026-12-16

### K22 — İş kuralı ihlalleri
- **Karar:** (`cekirdek/.../kurallar/`) Bir iş kuralı çiğnenince
  `IsKuraliIhlali` fırlatılır; içinde makine için sabit bir `IsKuraliKodu`
  (enum) ve insan için Türkçe mesaj vardır. Hesap o noktada durur, sonuç
  üretilmez (Gİ-22). Kod adları değiştirilmez, yalnızca eklenir.
  İlk kodlar (Adım 7): `BRUT_SIFIR_VEYA_EKSI`, `DARA_EKSI`,
  `DARA_BRUTTEN_BUYUK_VEYA_ESIT`, `NET_AGIRLIK_SIFIR_VEYA_EKSI`.
- **VARSAYIM (DOĞRULANMALI):**
  - Kurallar belli bir sırayla denetlenir ve **ilk** çiğnenen bildirilir,
    hepsinin listesi değil (S1: dış sözleşme liste isteyebilir).
  - Net tam 0 kg da geçersizdir (S4).
- **Gerekçe:** `IllegalArgumentException` programlama hatasıdır (ör. 3
  ondalıklı Para); iş kuralı ihlali ise kullanıcının düzeltebileceği veri
  sorunudur. Ayrı tip, API'nin ikisini farklı yanıtlamasını sağlar. Sabit kod,
  gizli testlerin ve arayüzün mesaj metnine bağlanmasını önler.
- **Kanıt:** `NetAgirlikHesaplayiciTest` her kodu ayrı denetler.
- **Brooks:** Görünmezlik, Uyum, Değişkenlik.
- **Tarih:** 2026-12-16

### K23 — Hesaplayıcı biçimi
- **Karar:** Hesaplayıcılar (`cekirdek/.../hesaplayicilar/`) örneklenemez
  `final class` ve tek `static` metottur; durumları yoktur, veritabanı, dosya ve
  saat kullanmazlar (K12). Girdi ve sonuç ayrı `record`'lardır
  (`TartimOlcumu` → `NetAgirlikSonucu`); sonuç fişte saklanacak her ara değeri
  taşır (GİO-08).
- **Gerekçe:** Aynı girdi her zaman aynı sonucu verir; test için sahte nesne
  gerekmez, savunmada tek metot okunarak kural anlatılır. Kayıt tipi olduğu
  için sonuç sonradan değiştirilemez.
- **Kanıt:** `NetAgirlikHesaplayiciTest` (15 test): Gİ-05 kabul örneği
  (1.250,500 / 15,933 / %12,50 / %2 → 1.055,555 kg), sınırlar, 4 ihlal.
  Kural bozma: düşüm tabanı zincirlemeye çevrildi → 4 test; dara = brüt kabul
  edildi → 1 test; net 0 kabul edildi → 1 test kırıldı.
- **Brooks:** Görünmezlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K24 — Prototip arayüz ayrı bir Razor Pages projesi
- **Karar:** Hafta 1–4 isteğindeki 8 modül ekranı ve gereksinim belgeleri
  görünümü `src/SiirtFistik.Arayuz` adlı ayrı bir Razor Pages projesinde durur.
  Arayuz yalnızca Cekirdek'e referans verir; hesap gösteren ekranlar Cekirdek'teki
  gerçek hesaplayıcıları çağırır. Henüz yazılmamış bir kural için ekran sonuç
  uydurmaz, "Hesap kuralı henüz yazılmadı — bkz. Sxx" gösterir. Veriler bellekte
  tutulan, "TASLAK VERİ" etiketli örnek setten gelir. Api'ye dokunulmaz.
- **Gerekçe:** Api sabit sözleşmeye birebir uymak zorundadır (K3); prototip
  ekranlarını oraya koymak gizli testlerde risk yaratır. Kuralların JavaScript'te
  ikinci kez yazılması ekranla kodun ayrışmasına yol açardı (K9).
- **Brooks:** Uyum, Değişkenlik, Sorumluluk.
- **Durum:** Teknoloji (Razor Pages) → K30 → K31. "Yalnız Cekirdek'e bağlı"
  kısmı K31 ile değişti: arayüz artık api üzerinden konuşur. "Hesap uydurmaz"
  ve "TASLAK VERİ" kısımları K32 ile geçerli; taslak veri api'de bellekte durur.
- **Tarih:** 2026-12-16

### K25 — Gereksinim belgelerinin tek kaynağı `docs/`
- **Karar:** Belirsizlik kaydı, gereksinimler, paydaşlar ve önceliklendirme
  `docs/*.md` dosyalarında tutulur. Arayüz bu dosyaları okuyup gösterir
  (Markdown → HTML), kendi kopyasını tutmaz. Bir bilgi tek belgede durur; diğer
  belgeler ona bağlantı verir (ör. açık sorular yalnızca BELIRSIZLIK_KAYDI.md'de).
- **Gerekçe:** Aynı bilginin iki yerde tutulması zamanla çelişki üretir; hoca
  belgeyi editörde de uygulamada da aynı görür.
- **Brooks:** Görünmezlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K26 — Belirsizlik etiketleri ve kayıt numaraları
- **Karar:** Kodda ve belgelerde iki etiket kullanılır:
  **VARSAYIM (DOĞRULANMALI)** — geçici seçim yapıldı, kodda tek yerde duruyor;
  **AÇIK** — geçici seçim de yok. Eski `VARSAYIM:` etiketleri bu biçime
  çevrildi. `SORULAR.md`, 6 belirsizlik türüyle (Sözcüksel, Yapısal, Kapsam,
  Gönderim, Muğlaklık, Eksiklik) `BELIRSIZLIK_KAYDI.md`'ye dönüştürüldü;
  S1–S14 numaraları korundu, yeni kayıtlar S15'ten devam eder (S15–S21).
- **Gerekçe:** Ders (Hafta 4) bu etiketleri ve kayıt biçimini istiyor. Numaraların
  korunması, kod yorumlarındaki ve kararlardaki atıfların kopmamasını sağlar.
- **Brooks:** Karmaşıklık, Görünmezlik.
- **Tarih:** 2026-12-16

### K27 — Java 21 + Spring Boot + Maven
- **Karar:** Kod Java 21 ile yazılır. Çatı Spring Boot 4.2.0 (üst pom
  `spring-boot-starter-parent`), derleme aracı Maven, çok modüllü:
  `cekirdek` (bağımlılıksız; Spring bile yok), `veri` → cekirdek,
  `api` → veri, cekirdek; `arayuz` → cekirdek. Testler her modülün
  `src/test/java` klasöründe, JUnit 5 ile.
  - Maven Wrapper (`mvnw`, `mvnw.cmd`) Maven 3.9.16'yı sabitler; kimse Maven
    kurmak zorunda değildir. Komut: `.\mvnw.cmd verify`.
  - `maven-enforcer-plugin`: Java ≥ 21 ve Maven ≥ 3.9 değilse derleme baştan
    durur. Derleyici `--release 21` ile çalıştığı için daha yeni bir JDK aynı
    kodu üretir; bu yüzden üst sınır konmadı.
  - `-Xlint:all -Werror`: tüm uyarılar açık, uyarı = hata (K19'un karşılığı).
  - `.gitattributes`: metin LF; `mvnw` LF, `*.cmd` CRLF. `.gitignore`: `target/`,
    `*.db`, IDE dosyaları.
- **Gerekçe:** Kullanıcının isteği (dersin dili Java). C# sürümü 957a240
  commit'inde duruyor; kurallar ve testler birebir taşındı (J1–J3).
- **Değiştirdiği kararlar:** K1 (dil/çatı), K8, K17, K19.
- **Brooks:** Uyum, Görünmezlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K28 — Değer tiplerinin Java tasarımı ve C# karşılıkları
- **Karar:**
  - `Para`, `Agirlik`, `Oran`, `BirimFiyat` `private` yapıcılı `final class`.
    `record` değil: record'un yapıcısı gizlenemez, kapılar atlanabilirdi.
  - İçerik `BigDecimal`; ölçek yapıcıda `setScale(n, UNNECESSARY)` ile
    sabitlenir. Hem `BigDecimal.equals`'ın ölçek tuzağını (1.5 ≠ 1.50) kapatır
    hem de kapıdan fazla ondalık sızarsa hata verir.
  - Operatör yerine metot: `topla`, `cikar`, `negatif`, `kucuktur`,
    `buyuktur`, `kucukVeyaEsittir`, `buyukVeyaEsittir`, `compareTo`.
  - `null` her kapıda `Objects.requireNonNull` ile reddedilir (C#'taki
    `default(...)` sorununun karşılığı).
  - `toString` `BigDecimal.toPlainString()` kullanır; yerel ayardan bağımsızdır.
  - Hatalı girişte `IllegalArgumentException` (ondalık ve aralık için aynı).

  | C# | Java |
  |---|---|
  | `decimal` | `BigDecimal` |
  | `MidpointRounding.AwayFromZero` | `RoundingMode.HALF_UP` |
  | `Para.TL`, `Para.Yuvarla`, `Para.Topla(liste)` | `Para.tl`, `Para.yuvarla`, `Para.hepsiniTopla(liste)` |
  | `Kurus`, `Gram`, `BazPuan`, `KurusKg` | `kurus()`, `gram()`, `bazPuan()`, `kurusKg()` |
  | `agirlik * birimFiyat` | `birimFiyat.tutar(agirlik)` |
  | EF Core value converter | JPA `AttributeConverter` |
  | `TimeProvider` | `java.time.Clock` |
  | xUnit `[Theory]`/`[InlineData]` | JUnit 5 `@ParameterizedTest`/`@CsvSource` |
- **Gerekçe:** K10, K13, K15, K20, K21'deki kurallar değişmedi; yalnızca dilin
  araçları değişti. Bu tablo savunmada "C#'taki X Java'da nerede?" sorusunun
  cevabıdır.
- **Kanıt:** 84 test geçiyor; yuvarlama, ölçek, oran üst sınırı ve sıfır fiyat
  kuralları tek tek bozulunca testler kırıldı (J2, J3).
- **Brooks:** Görünmezlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K29 — İnce `@RestController`
- **Karar:** Uç noktalar Spring MVC `@RestController` sınıflarında durur
  (her kaynak için bir sınıf, ör. `OdemeController`). Metot gövdesi yalnızca
  isteği okur, cekirdek'i çağırır, sonucu DTO'ya çevirir (K9).
- **VARSAYIM (DOĞRULANMALI) — S2:** HTTP→HTTPS yönlendirmesi yok; Spring Boot
  bunu varsayılan olarak yapmaz (`ApiUygulamasi`). S2 cevaplanınca yeniden
  değerlendirilecek.
- **Gerekçe:** Java'da minimal API'nin doğrudan karşılığı yok; Spring'de
  standart ve hocanın tanıdığı yol controller'dır. İncelik kuralı K9 ile korunur.
- **Değiştirdiği karar:** K18.
- **Brooks:** Değişkenlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K30 — Prototip arayüz: Spring MVC + Thymeleaf
- **Karar:** K24'teki prototip arayüz `arayuz` modülünde, Spring MVC +
  Thymeleaf şablonlarıyla yazılır. Yalnızca cekirdek'e bağlıdır. `docs/*.md`
  belgelerini Markdown → HTML çevirerek gösterir (K25); kütüphane seçimi A4
  adımında yapılacak.
- **Gerekçe:** Razor Pages'in Java'daki en yakın karşılığı; sunucu tarafında
  HTML üretir, hesapları cekirdek'ten alır, JavaScript'te kural tekrarı olmaz.
- **Değiştirdiği karar:** K24'ün teknoloji kısmı.
- **Brooks:** Uyum, Sorumluluk.
- **Durum:** Değiştirildi → K31 (kullanıcı React + TypeScript + Tailwind istedi).
- **Tarih:** 2026-12-16

### K31 — React + TypeScript + Tailwind arayüz, Spring Boot api ile
- **Karar:** Prototip arayüz `arayuz/` klasöründe bir Vite projesidir: React 19,
  TypeScript 7, Tailwind CSS 4, React Router 8. Maven modülü değildir
  (üst `pom.xml`'den çıkarıldı). Veriyi Spring Boot api'den (`/api/...`) alır;
  geliştirme sunucusu `/api` isteklerini 8080'e iletir.
  - Tek komut: kökte ilk kez `npm install`, sonra `npm run gelistir` — api'yi
    (`araclar/api-baslat.mjs`: Java modüllerini kurar, `spring-boot:run`) ve
    arayüzü (5173) birlikte başlatır. Adres: http://localhost:5173
  - Modül listesi tek yerde: `arayuz/src/moduller.ts`.
  - Etiket rozetleri tek bileşende (`Etiket.tsx`), K26 adlarıyla:
    `VARSAYIM (DOĞRULANMALI)`, `AÇIK`, `TASLAK VERİ`.
- **Gerekçe:** Kullanıcı modern bir web arayüzü istedi (React + TS + Tailwind).
  Arka uç olarak ayrı bir Node mock API yerine mevcut Spring Boot api seçildi
  (kullanıcı onayı): hesaplar 84 testli Java çekirdeğinde kalır, JavaScript'te
  ikinci kez yazılmaz (K9).
- **Değiştirdiği karar:** K30; K24'ün "yalnız Cekirdek'e bağlı" kısmı.
- **Brooks:** Uyum, Değişkenlik, Sorumluluk.
- **Tarih:** 2026-12-16

### K32 — Arayüzde hesap yok; Türkçe model adları
- **Karar:** Arayüz yalnızca gösterir ve veri girişi toplar. Net ağırlık, tutar,
  kesinti, ödeme gibi hesaplanmış her sayı api üzerinden cekirdek'ten gelir;
  arayüz sayıları toplamaz, yuvarlamaz, yeniden hesaplamaz. Henüz yazılmamış bir
  kural için ekran sonuç uydurmaz, `AÇIK` rozetiyle "kural henüz yok" gösterir.
  Veri modellerinin adları Türkçe (K2); İngilizce karşılıkları R2'de belgeye
  eklenir (`Producer` → `Uretici` …). `AdvanceDeduction`, `Avans` ve
  `KesintiParametresi` olarak ikiye ayrılır (K16: avans ≠ kesinti).
  Belirsizlik kaydı bir veritabanı tablosu değildir; tek kaynak
  `docs/BELIRSIZLIK_KAYDI.md`'dir (K25).
- **Gerekçe:** Kural iki dilde yazılırsa biri değiştiğinde diğeri eskir ve
  ekran yanlış sayı gösterir; gizli testler Java'yı, kullanıcı ekranı görür.
  Türkçe adlar alan sözlüğüyle (depo, mahsup, dara) bağı korur.
- **Brooks:** Görünmezlik, Değişkenlik.
- **Tarih:** 2026-12-16

### K33 — Bellek kayıtları, işlem özeti, hata yanıtı
> **Saklama kısmı K43 ile değiştirildi (2026-12-18):** kayıtlar artık SQLite'ta,
> bellek sınıfları kaldırıldı. İşlem özeti, İşlem Günlüğü (hâlâ bellekte) ve
> hata biçimi aynen geçerli.

- **Karar:**
  - `I...Kayitlari` arayüzlerinin ilk uygulamaları bellekte
    (`veri/src/main/java/siirtfistik/veri/bellek/`). Uygulama kapanınca veri
    gider; açılışta TASLAK VERİ normal iş akışından geçirilerek yüklenir.
    Hangi uygulamanın kullanılacağı tek yerde seçilir (`api/.../ortak/Yapilandirma.java`).
  - Kayıt yapan her uç nokta, kaydın yanında bir `IslemOzeti` döner: model,
    işlem, kayıt no, yazılan alanlar (gizli alanlar maskeli), denetlenen
    kurallar. Özet bellekteki İşlem Günlüğü'ne de yazılır (`GET /api/islemler`).
  - Hata yanıtı `{kod, mesaj, alan}`. İş kuralı ihlali → **422**, okunamayan ya
    da eksik istek → **400**. Kural kodunun hangi form alanına ait olduğu tek
    yerde (`HataYakalayici.alan`) eşlenir.
- **Gerekçe:** Kullanıcı isteği "her işlemin hangi modeli nasıl güncellediği
  açıkça gösterilsin" diyor (Görünmezlik). SQLite'tan önce bellek: ekranlar ve
  kurallar veritabanı tasarımını beklemeden denenebilir; aynı arayüz sonra
  SQLite ile uygulanınca yalnızca `Yapilandirma` değişir (Değişkenlik). Sabit
  hata biçimi arayüzün ve dış sözleşmenin tek yolla hata okumasını sağlar (Uyum).
- **VARSAYIM (DOĞRULANMALI):** Bellekte saklama yalnızca prototip içindir;
  İşlem Günlüğü kalıcı denetim izi değildir (GİO-08, S20). Hata biçimi ve
  durum kodları dış sözleşmeyle değişebilir (S1).
- **Brooks:** Görünmezlik, Değişkenlik, Uyum.
- **Tarih:** 2026-12-16

### K34 — Üretici kimlik ve iletişim değer tipleri
- **Karar:** `cekirdek/.../degerler/` altında:
  - `KimlikNo` (`sealed`): 11 hane → `TcKimlikNo` (ilk hane 0 değil; resmî 10. ve
    11. hane algoritması), 10 hane → `VergiNo` (yalnız uzunluk).
  - `Iban`: `TR` + 24 rakam, ISO 13616 mod-97.
  - `Telefon`: boşluk/tire/`+90`/`0` ayıklanınca `5` ile başlayan 10 hane.
  - Hepsi `ayristir(metin)` ile oluşur; hatada `IsKuraliIhlali` (K22) fırlatır.
    Kimlik ve IBAN `maskeli()` verir; api dışarıya yalnız maskeli hâli gönderir.
  - `Uretici`ye kimlik no, kayıt türü (`URETICI`/`TUCCAR`/`ORTAK`), telefon,
    köy/bölge, IBAN eklendi; son üçü isteğe bağlı (`Optional`). Kimlik no benzersiz
    (`UreticiKaydi` iş akışında denetlenir).
- **Gerekçe:** Yazım hatası olan TC ya da IBAN'a ödeme yapılması geri dönüşü zor
  bir hatadır; kontrol haneleri bunu girişte yakalar. Kural cekirdek'te tek yerde
  durur, arayüz kopyalamaz (K32).
- **VARSAYIM (DOĞRULANMALI):** Alanların hepsi ve kayıt türleri S3, S21'e bağlı
  (aşağıdaki tablo). Vergi no kontrol hanesi algoritması doğrulanmadığı için
  denetlenmiyor — AÇIK.
- **Brooks:** Karmaşıklık, Uyum.
- **Tarih:** 2026-12-16

### K35 — İki aşamalı net ağırlık ve fiş durum akışı
- **Karar:**
  - **İki aşama.** Kantarda yalnızca brüt ve dara alınır; `KantarFisi` brüt,
    dara ve **tartım neti** (brüt − dara) tutar. Nem, yabancı madde, kalite
    sınıfı ve **kesin net** Kalite adımında ayrı bir kayıtta tutulur (M3).
    Ekranda iki sayı farklı adla görünür: "tartım neti" ve "net".
  - Brüt/dara kuralları tek yerde: `NetAgirlikHesaplayici.tartimNeti`;
    `hesapla()` da onu çağırır.
  - **Durum akışı.** `FisDurumu`: Tartıldı → Kalite Bekliyor → Fiyatlandı →
    Ödemeye Hazır. Fiş `durumGecmisi` (durum + zaman) tutar; şu anki durum
    geçmişin son kaydıdır (ayrı alan çelişebilirdi). Geçiş kuralı
    `kurallar/FisDurumGecisi`: yalnızca bir sonraki duruma. Son iki durum Fiyat
    ve Ödeme modülleri yazılınca kullanılacak; ekranda AÇIK.
    *(Güncel durum: araya `KALITE_BELIRLENDI` girdi ([K36](#k36)); son iki durum
    [K37](#k37) ve [K39](#k39) ile kullanılıyor; geçişler artık açık tabloda ([K44](#k44)).
    Tam durum makinesi: [DURUM_VE_SOZLESMELER.md](DURUM_VE_SOZLESMELER.md).)*
  - **Tartım akışı** `isakislari/KantarTartimi`: üretici kayıtlı mı → brüt/dara
    → fiş "Tartıldı" ve aynı anda "Kalite Bekliyor" → kaydet; aynı gün önceki
    tartım sayısını döner. Zaman enjekte edilen `Clock`'tan (K7), Türkiye saati.
  - **"Otomatik net"** `POST /api/kantar-fisleri/onizleme`: hesaplar, kaydetmez;
    arayüz yazıldıkça çağırır (K32: arayüz çıkarma yapmaz).
- **Gerekçe:** Kullanıcı akışında nem ve sınıf kantardan sonra ölçülüyor. Tek
  modelde tutulsaydı bu alanlar kaliteden önce boş kalmak zorunda olurdu ve her
  okuma "dolu mu?" diye sormak zorunda kalırdı (Karmaşıklık). Durum geçmişi
  "bu fiş ne zaman nerede bekledi?" sorusunu görünür kılar (Görünmezlik).
  Durumlar ve geçiş kuralı tek yerde olduğu için akış değişirse (S24) tek
  dosya değişir (Değişkenlik).
- **VARSAYIM (DOĞRULANMALI):** S4 (iki aşama), S15, S16, S24, S25 —
  aşağıdaki tablo.
- **Brooks:** Değişkenlik, Görünmezlik, Karmaşıklık.
- **Tarih:** 2026-12-18

### K36 — Kalite analizi, sınıf parametresi ve "Kalite Belirlendi" durumu
- **Karar:**
  - `KaliteAnalizi` (fiş no, zaman, sınıf kodu, nem ve yabancı madde oranı,
    iki düşüm, kesin net) ayrı kayıttır; fiş başına en fazla bir analiz, tek sınıf.
  - Sınıf listesi `KaliteSinifi` parametre kaydıdır (kod, ad, aktif); koda
    yazılmaz, "Kurallar / Parametreler" panelinde ve
    `GET /api/parametreler/kalite-siniflari`'nda görünür. Pasif sınıf yeni
    analizde seçilemez, silinmez. Şimdilik yalnızca okunur.
  - Fiyat çarpanı ve sınıfa özgü fire modele **eklenmez**; api ve ekran onları
    `AÇIK` olarak gösterir, hiçbir hesap kullanmaz.
  - İş akışı `isakislari/KaliteSiniflandirma`: fiş var mı → "Kalite Bekliyor"
    mu → sınıf aktif mi → `NetAgirlikHesaplayici.hesapla` → analiz eklenir ve
    fiş **"Kalite Belirlendi"**ye ilerler. Her şey yazmadan önce denetlenir;
    ihlalde hiçbir şey yazılmaz. `onizle` aynı hesabı kaydetmeden yapar.
  - `FisDurumu`'na `KALITE_BELIRLENDI` eklendi (Kalite Bekliyor ile Fiyatlandı
    arasına); akış beş adım.
- **Gerekçe:** Kullanıcı isteği çarpan/fire'ın "sabit kodlanmadan
  parametrelerden okunabilir" olmasını istedi; ama değerleri ve hesaba nasıl
  girecekleri bilinmiyor (S6). Bilinmeyen kurala alan açmak, sessizce bir
  varsayım gömmek olurdu (K26); AÇIK göstermek soruyu görünür kılar.
  "Kalite Belirlendi": fiyat kuralı yokken fişi "Fiyatlandı" göstermek uydurma
  olurdu (K32), "Kalite Bekliyor"da bırakmak yanıltıcı olurdu; kullanıcı yeni
  durumu seçti (2026-12-18).
- **VARSAYIM (DOĞRULANMALI):** S6 (sınıf listesi TASLAK, tek sınıf), S17
  (çürük yabancı maddeye dahil), S24 (yeni durum, analiz düzeltilemez).
- **Brooks:** Değişkenlik, Karmaşıklık, Görünmezlik.
- **Tarih:** 2026-12-18

### K37 — Günlük fiyat, fiyat belirleme kuralı ve fiş fiyatlandırma
- **Karar:**
  - `GunlukFiyat` (tarih, sınıf kodu, `BirimFiyat`) parametre kaydıdır; bir gün
    + sınıf için tek fiyat, ikincisi `FIYAT_ZATEN_GIRILMIS` ile reddedilir
    (`isakislari/FiyatGirisi`).
  - `kurallar/FiyatBelirlemeKurali` saf kuraldır (G/Ç yok): `fiyatGunu(fis)` =
    tartım günü (S7); `sec(fis, analiz, fiyatlar)` = o gün fişin sınıfının
    fiyatı (S6); yoksa `FIYAT_BULUNAMADI`, önceki güne bakılmaz (Gİ-10).
  - `FisFiyati` (fiş no, zaman, fiyat tarihi, sınıf, net, birim fiyat, tutar)
    ayrı kayıttır; tutar `BirimFiyat.tutar(net)` ile bir kez yuvarlanır (Gİ-11).
  - `isakislari/FisFiyatlandirma`: fiş var mı → "Kalite Belirlendi" mi → fiyat
    var mı; sonra `FisFiyati` eklenir, fiş "Fiyatlandı"ya ilerler. İhlalde hiçbir
    şey yazılmaz. `onizle` aynı hesabı kaydetmeden yapar.
  - Fiyatlandırma fiş başına, kullanıcının "Fiyatlandır" düğmesiyle olur; fiyat
    girilince kendiliğinden olmaz (kullanıcı kararı 2026-12-18).
  - api: `/api/gunluk-fiyatlar`, `/api/fis-fiyatlari`, `/api/fis-fiyatlari/bekleyenler`
    (her bekleyen fiş için önizleme ya da fiyatlanamama nedeni; yapıda önerilen
    `POST …/onizleme` yerine tablo için tek GET).
- **Gerekçe:** Müşterinin S6 cevabı beklenirken modül bekletilmedi; seçim tek
  yerde (`FiyatBelirlemeKurali`) tutuldu ki cevap farklı gelirse yalnızca orası
  değişsin (Değişkenlik). Otomatik fiyatlandırma, yanlış bir fiyatı sessizce
  birçok fişe yayardı; düğme, işlemi görünür kılar (Görünmezlik). Tutar
  fiyatlandırma anında sabitlenir; ödeme günü fiyatın değişmesi tutarı
  değiştirmez (Gİ-10).
- **VARSAYIM (DOĞRULANMALI):** S6, S7, S9, S16, S26.
- **Brooks:** Uyum, Değişkenlik, Görünmezlik.
- **Tarih:** 2026-12-18

### K38 — Avans kaydı, kesinti parametreleri ve kesinti hesaplayıcısı
- **Karar:**
  - Avans yalnızca nakit TL tutarıdır (S18, kullanıcı kararı 2026-12-18).
    `isakislari/AvansKaydi`: üretici var mı → tutar &gt; 0 mı → tarih bugünden
    sonra mı. `AvansDurumu` açık avans toplamını verir; mahsup Ödeme modülünde
    gelince yalnızca bu sınıf değişir.
  - `isakislari/KesintiParametresiGirisi`: tür boş değil; bitiş ≥ başlangıç;
    aynı tür için tarih aralıkları çakışamaz (uç günler dahil, bitiş boşsa
    süresiz; tür karşılaştırması büyük/küçük harfe duyarsız). `bitir(id, tarih)`
    yalnızca süresiz kayda bir kez uygulanır.
  - Oran değişince kullanıcı eski kaydı "Bitir" ile kapatır, sonra yenisini
    girer; hiçbir kayıt kendiliğinden kapanmaz (kullanıcı kararı 2026-12-18).
  - `hesaplayicilar/KesintiHesaplayici` (saf): her tür ödeme brütü üzerinden,
    tür başına bir kez yuvarlanır; ödeme günü geçerli oran; toplam brütü aşarsa
    `KESINTI_TOPLAMI_BRUTU_ASIYOR`. Sonuç `KesintiSonucu` (satırlar `Odeme.KesintiSatiri`).
  - api: `/api/avanslar`, `/api/ureticiler/{id}/avans-durumu`,
    `/api/parametreler/kesintiler` (+ `/{id}/bitir`), `/api/kesintiler/onizleme`.
- **Gerekçe:** AÇIK bir konuya dayanan kod yazılmaz (K26); avansın en dar
  yorumu (nakit) seçildi, genişletmesi modele alan eklemekle olur. Kendiliğinden
  kapanan bir oran kaydı, parametrenin sessizce değişmesi demektir; "Bitir"
  her değişikliği işlem özetinde görünür kılar (Görünmezlik). Kesinti hesabı
  Ödeme'den önce, tek başına testlendi: Ödeme modülü onu yalnızca çağıracak.
- **VARSAYIM (DOĞRULANMALI):** S8, S9, S10, S14, S18, S27.
- **Brooks:** Değişkenlik, Uyum, Görünmezlik.
- **Tarih:** 2026-12-18

### K39 — Ödeme hesaplayıcısı ve ödeme iş akışı
- **Karar:**
  - `hesaplayicilar/OdemeHesaplayici` (saf, K23): fiş tutarları → ödeme brütü →
    `KesintiHesaplayici` → net alacak → avans mahsubu → net ödeme. Kesinti
    kuralı içermez. Mahsup: en eski avans önce (aynı gün: küçük no önce),
    kısmi mahsup olur, net ödeme 0'ın altına inmez. Sonuç `OdemeDokumu`; yeni
    yuvarlama yok (toplama/çıkarma kuruşu bozmaz).
  - `isakislari/AvansDurumu`: avansın kalanı = tutar − önceki ödemelerin
    `avansMahsuplari`'ndaki payı. Mahsup avansta saklanmaz (tek kaynak ödeme).
  - `isakislari/UreticiOdemesi`: `onizle` (kaydetmeden döküm) ve `kaydet`.
    Kapsam: üreticinin "Fiyatlandı" durumundaki bütün fişleri (S11); ödeme
    tarihi bugün (sunucu saati), kesinti oranı bu güne göre (S14). Önce hepsi
    hesaplanır, sonra `Odeme` eklenir ve fişler "Ödemeye Hazır"a ilerler; kural
    ihlalinde hiçbir şey yazılmaz. Yeni kod `ODENECEK_FIS_YOK`.
  - Ödeme durumu (S20, kullanıcı kararı 2026-12-18): fiş akışı "Ödemeye
    Hazır"la biter; ödeme kaydının tek durumu "hesaplandı"; onay, "ödendi",
    havale ve iptal AÇIK (S28).
  - api `odeme/`: `/api/odemeler` (GET, POST), `/api/odemeler/onizleme`,
    `/api/odemeler/bekleyen-fisler`, `/api/ureticiler/{id}/hesap-ozeti`.
- **Gerekçe:** Zincirin her halkası ayrı bir testle doğrulanabilir (K16); Ödeme
  yalnızca daha önce testlenmiş parçaları birleştirir. Önizleme ile kayıt aynı
  hesabı çağırır: ekranda görülen sayı kaydedilen sayıdır (Görünmezlik). Onay
  mekanizması uydurulmadı (K26); durum ileride ödeme kaydına eklenir, fiş akışı
  değişmez (Değişkenlik).
- **VARSAYIM (DOĞRULANMALI):** S9, S10, S11, S14, S20, S28.
- **Brooks:** Karmaşıklık, Görünmezlik, Değişkenlik.
- **Tarih:** 2026-12-18

### K40 — Depo girişi ve stok hesabı
- **Karar:**
  - Depoya giriş **kalite analizi kaydedilince** yapılır: `KaliteSiniflandirma`
    analizle aynı adımda bir `DepoGirisi` yazar (miktar = kesin net, sınıf =
    analiz sınıfı, tarih = fişin teslim/tartım günü). Kural ihlalinde ne analiz
    ne giriş yazılır; fiş "Kalite Bekliyor"dan bir kez çıktığı için her fiş
    depoya bir kez girer (kullanıcı kararı 2026-12-18).
  - `hesaplayicilar/StokHesaplayici` (saf): bir gün sonundaki stok = tarihi o
    güne kadar olan girişlerin toplamı, sınıf koduna göre; ayrıca o güne kadar
    tartılmış ama kalitesi belirlenmemiş fişlerin tartım neti toplamı
    ("kantarda bekleyen"). Böylece tartılmış her fiş ya stokta ya bekleyende.
  - Çıkışlar (satış, işleme) ve depo firesi AÇIK: kod yok, stok yalnızca artar
    (kullanıcı kararı 2026-12-18, S12, S17). Tek depo.
  - api `depo/`: `/api/depo/stok?tarih=`, `/api/depo/girisler?sinif=&fisId=`;
    yazma uç noktası yok.
- **Gerekçe:** Gİ-19 "fiş kaydedildiğinde net" diyor ama net iki aşamalı (K35)
  ve modelde sınıf alanı var; sınıf ve kesin net kalite analizinde belli olur.
  Stok, üreticiye ödenen ağırlıkla aynı sayı olur (Uyum). Çıkış kuralları
  bilinmediği için uydurulmadı (K26); gelirse `DepoGirisi`'nin yanına ayrı bir
  çıkış kaydı eklenir, giriş akışı değişmez (Değişkenlik).
- **VARSAYIM (DOĞRULANMALI):** S4, S12, S17, S29.
- **Brooks:** Karmaşıklık, Uyum, Değişkenlik.
- **Tarih:** 2026-12-18

### K41 — Raporlar
- **Karar:**
  - Üç rapor (S13, kullanıcı kararı 2026-12-18): üretici hesap dökümü, günlük
    alım özeti, dönemsel kesinti özeti. Depo stok raporu Depo ekranında.
  - `hesaplayicilar/`: `Donem` (uç günler dahil; başlangıç > bitiş →
    `RAPOR_TARIHLERI_GECERSIZ`), `RaporTeslimati` (tartım + varsa kalite +
    varsa fiyat; olmayan değer boş, 0 değil), `AlimToplami` (kesin net ve tutar
    yalnızca değeri olan fişlerden, kaç fişten geldiğiyle), `GunlukAlimHesaplayici`,
    `KesintiOzetiHesaplayici` (tür harf farkı gözetmeden), `UreticiDokumuHesaplayici`.
    Saf; yeni yuvarlama yok.
  - `isakislari/RaporHazirlama`: kayıtları okur, hesaplayıcıları çağırır,
    hiçbir şey yazmaz. Dökümdeki "bugünkü durum" (açık avans, ödenecek net)
    Ödeme modülünün hesap özetinden okunur; iki yerde hesaplanmaz.
  - Kayıt döneme kendi günüyle girer (S30): fiş teslim günü, avans veriliş
    günü, ödeme/kesinti ödeme günü.
  - api `rapor/`: `/api/raporlar/uretici-dokumu`, `/gunluk-alim`,
    `/kesinti-ozeti` (GET; dönem boşsa ayın ilk günü – bugün). Arayüz:
    `RaporSayfasi`, tarayıcıdan yazdırma (menü ve kontroller yazdırılmaz).
- **Gerekçe:** Raporlar var olan kayıtların toplamıdır; yeni kural yok. "Henüz
  yok" ile "0" ayrı tutuldu, aksi hâlde kalitesi bekleyen fiş 0 kg gibi
  görünür (Görünmezlik). CSV biçimi bilinmediği için uydurulmadı (K26).
- **VARSAYIM (DOĞRULANMALI):** S13, S23, S30.
- **Brooks:** Karmaşıklık, Görünmezlik.
- **Tarih:** 2026-12-18

### K42 — Gereksinim ve Belirsizlik Kaydı ekranı
- **Karar:**
  - `arayuz/src/sayfalar/KayitSayfasi.tsx`, `docs/*.md` dosyalarını Vite'ın
    `import.meta.glob(..., { query: '?raw' })` ile okur. Belge kopyalanmaz;
    geliştirmede dosya kaydedilince ekran kendiliğinden yenilenir. Derlenmiş
    sürüm belgelerin derleme anındaki hâlini taşır. API'ye uç nokta eklenmedi.
    `vite.config.ts` yalnızca `../docs` klasörüne erişim izni verir.
  - Markdown → HTML: `react-markdown` + `remark-gfm` (tablolar). Kendi
    çözümleyicimiz yazılmadı.
  - Gösterim eklemeleri (metin değişmez): "VARSAYIM (DOĞRULANMALI)" ve "AÇIK"
    `Etiket` rozeti olur; S/K/Gİ numaralı başlıklar kısa adres alır
    (`/kayit?belge=BELIRSIZLIK_KAYDI#s30`); belgeler arası `.md` bağlantıları
    uygulama içinde açılır; içindekiler `##`/`###` başlıklarından.
  - Ekranda sayım/hesap yok; özetler belgelerin kendi tablolarında.
  - Sayfa ayrı parça olarak (`lazy`) yüklenir; ana paket büyümez.
  - Yer tutucu `ModulSayfasi` kaldırıldı: her menü maddesinin sayfası var.
- **Gerekçe:** K25'in uygulanması: bilgi tek yerde, hoca editörde ve
  uygulamada aynı metni görür. API seçeneği dosya yolu ve yol aşımı riski
  getirirdi; değeri (derlenmiş sürümde anlık güncellik) bu projede gerekmiyor.
- **Brooks:** Görünmezlik, Sorumluluk.
- **Tarih:** 2026-12-18

### K43 — Veri katmanı: SQLite + açık SQL
- **Karar:** (kullanıcı onayı 2026-12-18)
  - Kalıcı saklama SQLite; erişim Spring JDBC `JdbcClient` ile **açık SQL**.
    K5, K13, K15 ve K28'deki "JPA `AttributeConverter`" planının yerine geçer;
    kararların özü aynı: para kuruş, ağırlık gram, oran baz puan (×100),
    birim fiyat kuruş/kg olarak `INTEGER`; ondalık sayı yok. Dönüşüm değer
    tiplerinin kendi katı kapılarında (`kurus()`/`kurustan` vb.), tek yerde.
  - Tarih/zaman metin: `SqliteZaman` (zaman 9 kesirli haneyle; kayıpsız ve
    metin sırası = zaman sırası).
  - Şema `veri/src/main/resources/siirtfistik/veri/sema.sql`: her açılışta
    çalışır, var olan veriye dokunmaz. UNIQUE / FOREIGN KEY'ler iş kuralının
    yerine geçmez, bozuk veriye ikinci savunmadır (fiş başına tek analiz,
    fiyat, depo girişi; fiş tek ödemede; gün + sınıf başına tek fiyat; kimlik
    no tekil). Yabancı anahtar denetimi her bağlantıda açık.
  - Liste alanları alt tablolarda (`fis_durum_kaydi`, `odeme_fisi`,
    `odeme_kesintisi`, `odeme_avans_mahsubu`), `sira` sütunuyla.
  - Yeni numara `kimlik_sayaci` tablosundan tek komutla (`UPDATE … RETURNING`).
  - `ICalismaBirimi` (cekirdek/kayitlar): bir iş akışının yazmaları tek
    işlemde; hata olursa hepsi geri alınır; iç içe çağrı dıştakine katılır.
    Uygulaması `SqliteCalismaBirimi` (Spring işlem yöneticisi).
  - SQLite kısıt ihlali (kod 19) `DataIntegrityViolationException`'a çevrilir.
  - Testler bellek içi SQLite (K6), sahte veritabanı değil.
  - V2: on `Sqlite...Kayitlari` sınıfı (`veri/.../sqlite/`). Sıralama
    sözleşmesi bellek sınıflarıyla aynı: numaralı kayıtlar `id`, diğerleri
    giriş sırası (`rowid`). Bu yüzden `kalite_analizi` ve `fis_fiyati`'nda
    `fis_id` birincil anahtar değil UNIQUE (birincil anahtar olsaydı sıra fiş
    numarasına dönerdi). Birden çok komutlu yazma (fiş + durum geçmişi, ödeme +
    alt tablolar) kendi içinde tek işlemdir; dışta işlem varsa ona katılır.
  - Sözleşme testi `KayitlarSozlesmeTest`: aynı testler bellek ve SQLite
    sınıflarında koşar; değerler kuruş/gram/baz puan/nanosaniyeye kadar aynı
    dönmeli.
  - Alt adımlar: V1 altyapı (bu karar), V2 on `Sqlite...Kayitlari` sınıfı,
    V3 geçiş.
  - V3: `Yapilandirma` SQLite kayıtlarını bağlar; veritabanının yeri
    `siirtfistik.veritabani` ayarı (varsayılan `siirtfistik.db`; `npm run
    gelistir` proje kökündeki dosyayı verir; API testlerinde `:bellek:`).
    Çok kayda yazan üç iş akışı (`KaliteSiniflandirma.kaydet`,
    `FisFiyatlandirma.fiyatlandir`, `UreticiOdemesi.kaydet`) denetimler dahil
    tek işlemde çalışır. TASLAK VERİ yalnızca veritabanı boşken (hiç üretici
    yokken) yüklenir (`TaslakVeriKarari`); örnekleri baştan istemek için
    dosya silinir. Bellek sınıfları kaldırıldı. İşlem Günlüğü bellekte kalır
    (K33: denetim izi değildir); uygulama kapanınca boşalır.
  - Bağlantı havuzu yok: işlem dışındaki her sorgu yeni bağlantı açar; tek
    kullanıcılı prototip için yeterli, çok kullanıcıda havuz gerekir.
- **Gerekçe:** Modeller değiştirilemez `record`; JPA bunlar için ikinci bir
  sınıf ve eşleme ister (≈20 dosya) ve SQLite'ı yalnızca topluluk lehçesiyle
  destekler. Açık SQL'de neyin nasıl yazıldığı kodda görünür; sözlü savunmada
  canlı değiştirip açıklamak kolaydır (Görünmezlik, Sorumluluk).
- **VARSAYIM (DOĞRULANMALI):** Veritabanı dosyası tek kullanıcılı yerel dosya
  (proje kökünde `siirtfistik.db`, repoya girmez); çok kullanıcılı/sunucu
  kurulumu ve yedekleme AÇIK. Şema değişikliği (sürümlü göç) aracı yok; ilk
  şema değişikliğinde karar verilecek.
- **Brooks:** Görünmezlik, Sorumluluk, Değişkenlik.
- **Tarih:** 2026-12-18

### K44 — Fiş durum geçişleri açık tablo
- **Karar:**
  - Hangi durumdan hangisine geçilebileceği `FisDurumGecisi.GECISLER`
    tablosunda tek tek yazılır; `gecir` yalnızca bu tabloya bakar. Bugünkü
    akış değişmedi: Tartıldı → Kalite Bekliyor → Kalite Belirlendi →
    Fiyatlandı → Ödemeye Hazır (S24).
  - Durumların iki iş sorusu `FisDurumu`'nun yapıcısında açıkça cevaplanır:
    `kantardaBekliyor()` (stokta "kantarda bekleyen", `StokHesaplayici`) ve
    `fiyatBekliyor()` (ödemeye giremez, `UreticiOdemesi.odemeyeGirmeyenFisler`).
  - Durumların yazılış sırasına (`ordinal`, `compareTo`) dayanan iş kararı
    yoktur.
  - Bekçiler: yeni durum eklenip soruları cevaplanmazsa **derleme** durur;
    geçiş tablosuna satırı yazılmazsa `FisDurumGecisiTest.herDurumunGecisSatiriVar`
    kırılır.
- **Gerekçe:** Savunma rehberindeki Prova 5'te `IPTAL` sona eklendiğinde hiçbir
  test kırılmadı; sıra numarasına dayanan kural yüzünden "Ödemeye Hazır →
  İptal" geçişi sessizce geçerli oldu, stok ve ödeme süzgeçleri iptal fişini
  "en ileri durum" saydı. Kural sıradan değil tablodan okununca yeni bir
  durumun anlamı açıkça yazılmak zorunda kalır. Aynı denemede ödeme
  süzgecinin içeriğini hiçbir testin denetlemediği görüldü;
  `UreticiOdemesiTest.odemeyeGirmeyenFisler_yalnizcaFiyatBekleyenler` eklendi.
- **AÇIK:** İptal ve düzeltmenin kendisi (hangi durumdan, ödeme ve depo
  girişine etkisi) S24 ve S20'de açık kalır; bu karar yalnızca güvenle
  eklenebilmesini sağlar.
- **Brooks:** Görünmezlik (sessiz hata görünür oldu), Değişkenlik (Hafta 11'de
  durum eklemek güvenli).
- **Tarih:** 2026-12-18

### K45 — API sözleşme belgesi ve bekçi testi
- **Karar:**
  - API'nin bugünkü hâli `docs/API_SOZLESMESI.md`'de: ortak kurallar (sayı ve
    tarih biçimi, maskeleme, 201 + işlem özeti, hata biçimi), 35 uç nokta
    (K47'deki `PUT /api/ureticiler/{id}` ile bugün 36)
    (istek, yanıt, olası hata kodları, kaynak K/S), yanıt tipleri, 28 hata
    kodu (HTTP durumu, `alan`, anlamı, atıldığı sınıf).
  - Belge resmî sözleşme değildir (K3); resmî sözleşme gelince karşılaştırma
    tabanıdır.
  - `ApiSozlesmesiTest` (api, `ortak` paketi) Spring'e kayıtlı her `/api` uç
    noktasının ve her `IsKuraliKodu`'nun belgede olduğunu, belgedekilerin de
    kodda olduğunu ve `alan` sütununun `HataYakalayici.alan` ile aynı olduğunu
    denetler.
- **Gerekçe:** 35 uç nokta ve 28 hata kodu yalnızca koddan okunabiliyordu; gizli
  kabul testleri API'yi çağırır (Görünmezlik). Elle yazılan belge zamanla
  koddan ayrışır; bekçi test bunu engeller (savunma rehberindeki ilke).
  Swagger/OpenAPI gibi otomatik üretim seçilmedi: yeni bağımlılık ister,
  Türkçe açıklamaları ve K/S bağlantılarını taşımaz.
- **Ölçülen tutarsızlıklar (düzeltilmedi, belgenin 5. bölümü):** eksik ya da
  biçimsiz sorgu/yol parametresi 400 döner ama `{kod, mesaj, alan}` biçiminde
  değil; detay uç noktalarında 404 gövdesiz (başka yerlerde olmayan kayıt
  422); `bekleyen-fisler` olmayan üretici için `200 []`. Düzeltme API
  davranışını değiştirir, ayrı karar ister.
- **Brooks:** Uyum (sözleşmeye hazırlık), Görünmezlik (API görünür, belge ile
  kod ayrışamaz).
- **Tarih:** 2026-12-18
- **Not (K46):** Ölçülen üç tutarsızlık ve sonradan bulunan dördüncüsü
  (`avans-durumu`) K46 ile giderildi.

### K46 — Hata yanıtları tek biçimde
- **Karar:**
  - Bütün hata yanıtlarının gövdesi `{kod, mesaj, alan}`.
  - Eksik ya da biçimsiz sorgu/yol parametresi: 400 `GECERSIZ_ISTEK`, `alan` =
    parametre adı (`HataYakalayici`'da iki işleyici).
  - Detay uç noktalarında olmayan kayıt: 404 kalır, gövdeye kod eklenir
    (`URETICI_BULUNAMADI`, `FIS_BULUNAMADI`; `alan: null`; `KayitBulunamadi`).
    İstekteki numaranın kaydı yoksa 422 (iş kuralı). VARSAYIM (DOĞRULANMALI),
    S31 — kullanıcı kararı (A seçeneği).
  - **Liste süzgeci ile üretici hesabı ayrılır.** `?ureticiId=` süzgeçli
    listeler ("bu üreticinin fişleri") olmayan üretici için boş liste döner.
    Tek üretici için hesap yapan uçlar (`avans-durumu`, `hesap-ozeti`,
    `odemeler/onizleme`, `odemeler/bekleyen-fisler`) `URETICI_BULUNAMADI`
    döner. Denetim cekirdek'te: `AvansDurumu` ve
    `UreticiOdemesi.odemeyeGirmeyenFisler` (K9).
- **Gerekçe:** K45'te ölçülen tutarsızlıklar: aynı hata iki farklı biçimde
  geliyordu, arayüz ve kabul testleri ikisini de tanımak zorundaydı.
  `avans-durumu` olmayan üretici için "0,00 TL" diyordu: "yok" ≠ 0 kuralına
  (K41) aykırı. Bu eski davranışı `AvansKaydiTest` sabitlemişti; test yeni
  kurala göre değiştirildi.
- **Kapsam dışı:** Var olmayan adres (`/api/yok`) Spring'in gövdesiz 404'ünü
  döner; kayıt değil adres hatası.
- **Brooks:** Uyum (tek hata sözleşmesi), Görünmezlik ("yok" ≠ 0).
- **Tarih:** 2026-12-18

### K47 — Üretici güncelleme (Gİ-02)
- **Karar:**
  - `UreticiKaydi.guncelle(id, UreticiDegisikligi)` yeni kayıttaki denetimlerin
    aynısından geçer (ad boş değil, cep telefonu, IBAN mod-97); kural
    çiğnenirse hiçbir şey yazılmaz. Sonuç `UreticiGuncellemesi(eski, yeni)`.
  - Değişebilenler: ad-soyad, kayıt türü, telefon, köy/bölge, IBAN.
    **Kimlik no ve numara değişmez** — VARSAYIM (DOĞRULANMALI), S3.
  - IBAN dışarıya maskeli gittiği için form onu dolduramaz: istekte `iban`
    gönderilmez/`null` → değişmez, `""` → silinir, dolu → yeni IBAN.
  - Eski değerler kalıcı bir geçmiş tablosunda **tutulmaz**; yalnızca işlem
    özetinde (`GUNCELLENDI`, değişen alanlar `"eski → yeni"`) ve İşlem
    Günlüğü'nde görünür — VARSAYIM (DOĞRULANMALI), S3, S21.
  - `PUT /api/ureticiler/{id}`: 200; adresteki üretici yoksa 404 (S31);
    gövdede `kimlikNo` varsa 400 (sessizce yok sayılmaz).
  - Silme / pasife alma yazılmadı: S3'te AÇIK.
- **Seçenekler:** (a) yalnızca yeni kayıt, düzeltme yok; (b) her alan
  değişebilir, kimlik no dahil; (c) kimlik no sabit, diğerleri değişir
  (seçilen); (d) her değişiklik ayrı sürüm satırı olarak saklanır.
- **Gerekçe:** (a) Gİ-02 Must; telefon ya da IBAN değişince ödeme yanlış yere
  gider. (b) Kimlik no üreticiyi tanımlar; değişirse benzersizlik ve geçmiş
  fişlerin kime ait olduğu sorusu açılır. (d) Kişisel verinin saklama süresi
  AÇIK (KS-07, S21); sürüm tablosu bu soruyu cevapsız büyütür.
- **Sonuçlar:** Olumlu: geçmiş fişler ve ödemeler üreticiyi numarasıyla
  gösterdiği için hiçbiri değişmez (Gİ-02 ölçütü). Olumsuz: uygulama
  kapandığında "eski IBAN neydi?" sorusunun cevabı kaybolur (İşlem Günlüğü
  bellekte) — müşteri isterse (d) eklenir. Ödeme kaydı IBAN tutmadığı için IBAN
  değişince eski ödemenin hangi hesaba gittiği sistemden okunamaz (S33).
- **Brooks:** Değişkenlik (kayıt değişir, geçmiş değişmez), Uyum (KVKK).
- **Tarih:** 2026-12-18

### K48 — Mimari stil: modüler monolit, içi hexagonal
- **Karar:** Sistem tek bir Spring Boot süreci ve tek bir SQLite dosyasıdır
  (modüler monolit). İçi hexagonal düzendedir: merkez `cekirdek`; portlar
  `I...Kayitlari`, `ICalismaBirimi`, `Clock`; bağdaştırıcılar `veri/sqlite`
  (giden) ve api controller'ları (gelen). Mikroservis ve olay güdümlü yapı
  seçilmedi. Ayrıntı ve çizimler: [MIMARI.md](MIMARI.md).
- **Gerekçe:** Bu karar K9, K12 ve K27'de parça parça uygulanmıştı; stil olarak
  ilk kez burada yazıldı. Mikroservis: ödeme ile fiş durumu tek işlemde
  yazılmalı (GİO-05); iki kişilik ekip ve bir dönemlik sürede ağ, sürümleme ve
  çok süreç yükü karşılıksız. Olay güdümlü: "ödeme kaydedilince ne olur?"
  sorusunun cevabı bugün tek metotta okunuyor (`UreticiOdemesi.kaydet`);
  olaylara dağılınca akış koddan okunamaz olur ve sözlü savunmada canlı
  değiştirmek zorlaşır.
- **Bilerek kabul edilen olumsuz sonuç:** Süreç çökerse bütün ekranlar durur;
  sistem çok kullanıcıya ölçeklenmez (K43 VARSAYIM: tek bilgisayar).
- **Brooks:** Görünmezlik, Sorumluluk, Değişkenlik.
- **Tarih:** 2026-12-18

### K49 — Saat başlangıcı ayarlanabilir
- **Karar:** `Yapilandirma.saat` tek saati (K7) üretir. Ayar
  `siirtfistik.saat-baslangici` boşsa gerçek saat (`Europe/Istanbul`); doluysa
  saat o yerel andan başlar ve normal akar (`Clock.offset`, donmuş saat değil).
  Testlerde "bugün" artık bilgisayarın saatinden değil, uygulamanın saatinden
  okunur (`@Autowired Clock`).
- **Neden:** Gece 01:00–02:00 arasında başlayan bir derlemede testler kırıldı
  (TASLAK'ın bugünkü fişleri düne düşüyordu; `GeceYarisiTaslakTest`). Bu tür
  hatalar ancak günün o saatinde görülür. Ayar, bütün API testlerini istenen
  anda çalıştırır:
  `.\mvnw.cmd -pl api test "-Dsiirtfistik.saat-baslangici=2026-12-31T23:58"`.
  Savunmada "sistemi yıl sonuna al" provası da aynı ayarla yapılır.
- **Seçenekler:** (a) her test sınıfına ayrı test saati (yalnız birkaç sınıf
  için yapıldı: `ZamanaBagliKabulTest`, `GeceYarisiTaslakTest`); (b) tek ayar,
  donmuş saat; (c) tek ayar, akan saat (seçilen).
- **Gerekçe:** (b) Donmuş saatte bütün kayıtlar aynı ana düşer; "en yeni
  başta" gibi sıralar gerçek kullanımdaki gibi sınanmaz. (a) bütün testleri
  kapsamaz.
- **Sonuçlar:** Olumlu: zamana bağlı hatalar (gece yarısı, ay ve yıl dönümü,
  artık yıl) istenen anda yeniden üretilir. Olumsuz: üretimde yanlışlıkla
  ayarlanırsa kayıtlar yanlış tarihle yazılır; ayar varsayılan olarak boştur
  ve `npm run gelistir` onu vermez.
- **Brooks:** Görünmezlik (saate bağlı hata görünür olur), Değişkenlik.
- **Tarih:** 2026-12-20

### K50 — Bağımsız kara kutu doğrulama paketi; bulduğu iki hatanın düzeltmesi
- **Karar:**
  - `dogrulama/` klasöründe, Java'dan ve koddan bağımsız bir test paketi:
    Node'un kendi test aracı, ek paket yok, sistemi **yalnızca HTTP** ile
    görür. Hedef `HEDEF_ADRES` ile verilir; `npm run dogrula` bizim sunucuyu
    boş geçici veritabanıyla açar, paketi çalıştırır, kapatır
    (`araclar/dogrula.mjs`).
  - Testler belgelerden türetilir (kabul kriterleri, geçiş tablosu,
    değişmezler, API sözleşmesi); her test adı kaynağını söyler.
  - Beklenen sayılar bağımsız bir **kâhinden** gelir (`kahin.mjs`: BigInt,
    gram/kuruş/baz puan); kâhin önce kabul örnekleriyle sınanır
    (`00_kahin.test.mjs`).
  - Paket kendi verisini kurar (rastgele geçerli TC, uzak yıllarda
    çalıştırmaya özgü kesinti türleri), önce/sonra farkıyla karşılaştırır;
    TASLAK VERİ'ye dayanmaz.
  - `kural_bozma_taramasi.py dis-paket`: her bozma jar'a derlenir, gerçek
    sunucu açılır, yalnız bu paket çalışır (SAVUNMA_REHBERI §3).
- **Paketin ilk çalıştırmada bulduğu ve düzeltilenler:**
  1. **Açılışta çökme.** TASLAK VERİ `ApplicationReadyEvent` ile, yani web
     sunucusu istek almaya başladıktan *sonra* yükleniyordu. Bu arada gelen
     yazma isteği SQLite'ta `SQLITE_BUSY_SNAPSHOT` doğurdu, istisna açılışa
     taşındı ve uygulama kapandı. Düzeltme: `ortak/TaslakVeriYukleyici`
     (`SmartInitializingSingleton`) beş yükleyiciyi (`ITaslakVeri`, sınıf
     düzeyinde `@Order`) web sunucusundan önce çalıştırır. Test:
     `EszamanliIstekTest.webSunucusuAcildigindaTaslakVeriHazir` (eski hâlde 0
     üretici, şimdi 5).
  2. **Aynı anda iki yazma.** Varsayılan (DEFERRED) işlemde iki istek aynı
     anda okuyup yazmaya geçince ikincisi beklemeden `SQLITE_BUSY` alıyordu
     (5 sn bekleme ayarı bu durumu çözmez); kullanıcıya Spring'in 500 gövdesi
     dönüyordu. Düzeltme: `SqliteVeritabani.dosya` işlemleri
     `BEGIN IMMEDIATE` ile başlatır; ikinci işlem birincinin bitmesini bekler
     ve onun yazdığını görür. "Oku → kontrol et → yaz" (§9) artık araya kimse
     girmeden çalışır. Testler:
     `SqliteAltyapiTest.dosyadakiVeritabani_ayniAndaIkiOkuYazIslemi_siraylaCalisir_hataYok`,
     `EszamanliIstekTest.ayniUreticiyeAyniAndaAltiOdeme_yalnizcaBiriKaydedilir`
     (eski hâlde 500), `dogrulama/09_eszamanlilik.test.mjs`.
  3. **Beklenmeyen hata biçimi.** `HataYakalayici.beklenmeyen`: her
     `RuntimeException` 500 `{kod: "BEKLENMEYEN_HATA", mesaj, alan: null}`;
     ayrıntı yalnız sunucu günlüğüne (K46 "hata gövdesi her yerde").
  4. **Belge–sistem farkı.** `AlimToplamiYaniti` için belge "hiç yoksa
     `null`" diyordu; sistem `"0.000"` ve değerli fiş sayısı `0` döner. Belge
     düzeltildi, davranış korundu (arayüz sayıya bakıyor; Gİ-21.4 boş dönemde
     `"0.00"` bekliyor) — API_SOZLESMESI §5.
- **Neden:** Not başlığı "hatalı sürümleri yakalama" (%20): *testleriniz
  yanlış bir sistemi fark edebiliyor mu?* Ders döngüsünün 4. adımı: "koda
  bakmadan, davranışla kanıtla"; Hafta 9 kontrol listesi: "testler arayüz
  sözleşmesi üzerinden, kabul kriterleri ve durum makinelerinden türetildi
  mi?" Var olan HTTP testleri (`KaraKutu*Test`) bizim Java test altyapımıza
  (MockMvc, bellek içi veritabanı, TASLAK VERİ) bağlıydı: Hafta 10'da roller
  değişince başka bir ekibin sistemine yöneltilemezdi ve tek bağlantılı
  bellek veritabanı eşzamanlılık hatalarını hiç göremezdi.
- **Seçenekler:** (a) Java `KaraKutu*Test` sınıflarını gerçek HTTP istemcisine
  çevirmek; (b) aynı dilde ayrı Maven modülü; (c) başka dilde (Node), ayrı
  klasörde, kendi kâhiniyle paket (seçilen).
- **Gerekçe:** (c) Testler kodla aynı dilde ve aynı yardımcılarla yazılınca
  kodun yanlış yorumunu paylaşabilir (Hafta 1: "testleri kodu üreten kaynak
  yazarsa varsayımı doğrular"). Ayrı dil ve ayrı hesap yöntemi bu bağı keser.
  Node zaten projede (arayüz); ek bağımlılık yok. (a) ve (b) iç testleri
  bozardı ya da Java altyapısına bağlı kalırdı. `BEGIN IMMEDIATE`, satır
  kilidi ya da `synchronized`'a göre en küçük değişikliktir: tek ayar, iş
  kurallarına dokunmaz; SQLite'ın WAL kipinde okuyanlar yine beklemez.
- **Sonuçlar:** Olumlu: aynı paket başka bir sisteme yöneltilebilir;
  eşzamanlı yazmalar sıraya girer (S32'deki "aynı anda iki ödeme" riski
  ölçülerek kapandı; çok bilgisayarlı kullanım sorusu müşteriye yine açık).
  Olumsuz: iki test paketi bakım ister; bir yazma işlemi uzun sürerse
  diğerleri 5 saniyeye kadar bekler, sonra 500 `BEKLENMEYEN_HATA`; paket
  saati ileri alamaz (gün geçişini Java tarafındaki `ZamanaBagliKabulTest`
  sınar). Ölçüm (`dis-paket`): dışarıdan görülebilen 48 bozmanın ilk 42'si,
  6 test eklendikten sonra 48'i yakalanır.
- **Brooks:** Görünmezlik (koda bakmadan kanıt), Uyum (sözleşmeye göre sınama).
- **Tarih:** 2026-12-20

### K51 — Ara teslim eksiksiz: çizimler, OpenAPI, tek giriş sayfası
- **Karar:**
  - **Çizimler:** Belgelerdeki ` ```mermaid ` blokları uygulamanın belgeler
    ekranında çizim olarak görünür (`MermaidCizim`, mermaid 13, yalnız
    gerektiğinde yüklenir, `securityLevel: 'strict'`). Kaynak metin belgede
    kalır (K25: kopya yok); çizimin altındaki düğmeyle görülür. Büyük
    çizimler tam ekranda yakınlaştırılabilir.
  - **Makinece okunabilir sözleşme:** `docs/openapi.json` (OpenAPI 3.1),
    `docs/API_SOZLESMESI.md`'den `araclar/openapi-uret.mjs` ile **üretilir**,
    elle düzenlenmez (`npm run openapi`). Her işlemin parametreleri, başarı
    kodu, yanıt şeması ve her durum kodunda gelebilecek hata kodları
    (`x-hata-kodlari`) içindedir. Sayılar metin (`"12.50"`) olarak tanımlı.
  - **Üç bekçi:** `ApiSozlesmesiTest` (openapi.json'daki uç noktalar ve hata
    kodları kodla aynı); `npm run dogrula` önce `--denetle` (dosya belgeyle
    aynı mı); sonra bağımsız paket her isteğin yöntem + adresinin, gelen
    durum kodunun ve hata kodunun sözleşmede yazılı olduğunu denetler
    (`dogrulama/istemci.mjs`; `SOZLESME` ile başka bir sözleşme verilebilir).
  - **Tek giriş sayfası:** `docs/ARA_TESLIM.md` dersin Hafta 9 kontrol
    listesinin altı parçasını, haftalara göre ders konularını ve puanlama
    bileşenlerini kanıt bağlantılarıyla verir; belgeler ekranının ilk
    sekmesi, Pano'da "Ders teslimi" kutusu. Savunma Rehberi §7'deki eski
    tablo buraya taşındı (çift kayıt eskir).
  - **İlk üç soru:** Belirsizlik Kaydı'na "müşteriye ilk üç soru, önem
    sırasıyla" bölümü (S7+S14, S4, S9), ölçüt: yanlış tahminin kaç kuruşa
    mal olduğu.
- **Gerekçe:** Hafta 9 kontrol listesi "her ok etiketli mi?" diye diyagramı
  ister; metin olarak duran mermaid okunamıyordu. Hafta 9 arayüz sözleşmesini
  **makinece okunabilir** ister ve kara kutu testlerinin sözleşme üzerinden
  türetilmesini sorar. Sözleşmeyi elle ikinci kez yazmak iki kaynağın
  ayrışmasına yol açardı; üretmek ve üç bekçiyle bağlamak tek kaynağı korur.
- **Ölçüm:** Gerçek sözleşmeyle paket 64 / 64. Sözleşmeden bir uç nokta ve
  bir hata kodu silinmiş kopyayla (`SOZLESME=…`) 21 test düştü: 20'si
  "sözleşmede yok", 1'i "422 için `TC_KIMLIK_NO_GECERSIZ` yazılı değil".
  Yani paket sözleşmeye uymayan sistemi de, sisteme uymayan sözleşmeyi de
  yakalar.
- **Olumsuz sonuç:** Üretici belgenin tablo biçimine bağlıdır (K45'teki
  test gibi); satır biçimi bozulursa üretim hata verir. Yanıt gövdelerinin
  şemaya tam uyumu (her alanın tipi) denetlenmiyor, yalnızca durum ve hata
  kodu.
- **Brooks:** Uyum (dış sözleşme), Görünmezlik (yapı çizim olarak görünür).
- **Tarih:** 2026-12-20

### K52 — Görsel kimlik: fıstık teması
- **Karar:**
  - Tema **tek dosyada**: `arayuz/src/index.css`. Tailwind'in `emerald`
    ölçeği fıstık içi yeşiline çekildi (sayfalardaki bütün yeşil sınıflar
    kendiliğinden bu tonu alır); zemin kabuk kremi; mürdüm (iç zarın rengi)
    yalnızca vurgu. Yazı tipi Inter (`@fontsource-variable/inter`, yerel
    paket, internet gerekmez).
  - Ortak sınıflar: `kart` (her bölüm), `dugme-ana` (ana eylem),
    `sayfa-basligi`; tablo başlıkları ve satır vurgusu kart içinde ortak.
    Sayfalardaki tekrarlanan sınıf dizileri bunlarla değiştirildi.
  - Çerçeve (`Yerlesim`): koyu yeşil kenar çubuğu, logo, menü fıstığın
    yolculuğuna göre gruplu (Teslim alma, Para, Depo ve rapor, Ders teslimi),
    her modülün simgesi (`Gorsel.tsx`, lucide-react; simge eşlemesi tek
    yerde). Üst bantta bulunulan sayfa ve API durumu. Dar ekranda menü
    düğmeyle açılır.
  - Pano: karşılama bandı; **bugünün özeti** (bugün tartılan, bugünkü alım
    tutarı, depodaki fıstık, kalite bekleyen); fıstığın yolculuğu (6 adım ve
    fişin durumu); modül kartları; ders teslimi bağlantıları.
- **Gerekçe:** Görünmezlik: yazılımın yapısı (hangi adım hangi modül, fiş
  hangi durumda) ilk ekranda görünür olmalı. Temayı tek yere toplamak
  görünüm değişikliğini tek dosyaya indirir (bilgi gizleme).
- **K32 ile ilişkisi:** Pano'daki her sayı API'den gelir (`/api/depo/stok`,
  `/api/raporlar/gunluk-alim`); "bugün" sunucunun günüdür (stok yanıtındaki
  tarih, K49), tarayıcınınki değil. Arayüz toplama yapmaz.
- **Olumsuz sonuç:** İki yeni bağımlılık (yazı tipi, simge paketi); paket
  boyutu biraz arttı. Belge ekranındaki tablo başlıkları da büyük harfle
  görünür.
- **Brooks:** Görünmezlik.
- **Tarih:** 2026-12-20

### K53 — Dağıtım: tek parça uygulama, Windows paketi, bulut kabı
- **Karar:**
  - **Tek adres:** Derlenmiş arayüz (`arayuz/dist`) api jar'ının içine
    `static/` olarak girer (`api/pom.xml`). `ArayuzSunucusu` sayfa
    adreslerine `index.html` verir; `/api/...` ve uzantılı eksik dosyalar
    sayfaya düşmez (yanlış API adresi eskisi gibi 404; `ArayuzSunucusuTest`).
    Arayüz derlenmemişse hiçbir şey değişmez (testler, `npm run gelistir`).
  - **Windows uygulaması:** `npm run paketle` (`araclar/paketle.mjs`)
    arayüzü ve Java'yı derler, JDK 21'in `jpackage` aracıyla **gömülü
    Java'lı** `dagitim/SiirtFistik/SiirtFistik.exe` klasörü ve
    `SiirtFistik-Windows.zip` üretir. Hedef bilgisayarda Java gerekmez.
    Açılış ayarları: port **8765** (8080 başka programlarla çakışmasın),
    veritabanı uygulama klasöründe, `siirtfistik.tarayici-ac=true`.
  - **Paket kipi** (`TarayiciAcici`, yalnız `tarayici-ac=true` iken): açılınca
    yerel ve aynı ağdaki adresleri yazar, tarayıcıyı açar; uygulama zaten
    açıksa ikinci çift tıklama yeni sunucu açmaz, açık olanı gösterir;
    açılamazsa pencere mesaj okunabilsin diye 60 saniye bekler.
  - **Bulut:** Kökteki `Dockerfile` (üç aşama: arayüz, Java, yalnız JRE)
    aynı jar'ı üretir; port `PORT` ortam değişkeninden.
  - Kullanım rehberi: [Çalıştırma ve Dağıtım](CALISTIRMA_VE_DAGITIM.md).
- **Gerekçe:** Uygulama yalnızca geliştirici bilgisayarında (`npm run
  gelistir`: Node + Maven + iki sunucu) çalışıyordu; hocanın ya da sınıfın
  bilgisayarında gösterilemiyordu. Tek parça jar + gömülü Java, kurulum
  bilgisi istemeden çalışır. Arayüzü jar'a koymak CORS'u ve ikinci sunucuyu
  ortadan kaldırır. Gizli kabul testleri (S2) API'yi aynı biçimde görür.
- **Ölçüm (2026-12-20):** Zip başka klasöre açılıp `.exe` çalıştırıldı:
  sunucu ≈ 3 sn'de açıldı; bağımsız doğrulama paketi bu `.exe`'ye karşı
  **64 / 64**. İkinci kopya "zaten açık" deyip 5 sn'de çıktı; port başka
  programdayken pencere hatayı yazıp bekledi. Zip ≈ 90 MB.
- **Olumsuz sonuç:** Paket büyük (gömülü Java, ≈ 186 MB açık) ve imzasız
  (Windows "bilinmeyen yayıncı" uyarısı); yalnız Windows için zip üretilir
  (macOS/Linux'ta `.jar`). `Dockerfile` bu bilgisayarda Docker olmadığı için
  **denenmedi — VARSAYIM (DOĞRULANMALI)**. Bulutta ücretsiz planda disk
  kalıcı değildir. Paylaşılan adres herkese açıktır; giriş ve yetki K54'te
  eklendi (pakette açık).
- **Brooks:** Uyum (hedef ortam), Görünmezlik (çalışan sistem gösterilebilir).
- **Tarih:** 2026-12-20

### K54 — Giriş ve yetki: roller, oturum, ayarlı denetim
- **Karar:**
  - **Roller** (`cekirdek/.../model/Rol`): Kantar görevlisi, Kalite
    kontrolcü, Muhasebe, Depo sorumlusu, Yönetici —
    [PAYDASLAR.md](PAYDASLAR.md)'deki beş rol.
  - **Kim neyi yapar** (`cekirdek/.../kurallar/YetkiKurali`): sekiz kayıt
    işleminin (`YetkiliIslem`) her biri için açık bir tablo; sıraya ya da
    "rol seviyesi"ne dayanan karar yok (K44 ile aynı ilke). Okuma giriş
    yapan herkese açık. Tablo **VARSAYIM (DOĞRULANMALI)** —
    [S22](BELIRSIZLIK_KAYDI.md#s22): kantar = tartım + üretici kaydı; kalite =
    analiz; muhasebe = üretici, fiyat, fiyatlandırma, avans, kesinti, ödeme;
    depo = yalnız okur; yönetici = hepsi. Tablo [API Sözleşmesi
    §1](API_SOZLESMESI.md)'nde de yazılı; bekçi testler (`YetkiKuraliTest`)
    her rolün satırı olduğunu ve her işlemi en az bir rolün yapabildiğini
    denetler.
  - **Parola** (`ParolaOzeti`): düz metin hiçbir yerde saklanmaz;
    PBKDF2-HMAC-SHA256, 120.000 tekrar, kullanıcı başına 16 bayt rastgele tuz;
    karşılaştırma sabit sürede. `OturumAcma` "kullanıcı yok" ile "parola
    yanlış"ı ayırt etmez (ikisi de 401 `GIRIS_BASARISIZ`): hangi adların
    kayıtlı olduğu dışarıdan öğrenilemez.
  - **Veri:** `kullanici` tablosu (`SqliteKullaniciKayitlari`), kullanıcı adı
    küçük harfle. TASLAK VERİ: her rolden bir örnek hesap, **parola kullanıcı
    adıyla aynı** (`TaslakKullanicilar`); kullanıcı tablosu boşsa eklenir.
    Kullanıcı ekleme/silme ekranı yok — AÇIK.
  - **Oturum** (`api/.../oturum/`): `POST /api/oturum` → rastgele 256 bit
    anahtar `SIIRTFISTIK_OTURUM` çerezinde (`HttpOnly`, `SameSite=Strict`),
    12 saat (`Oturumlar.OMUR`, enjekte saat K7); oturumlar bellekte, uygulama
    kapanınca herkes yeniden girer. `GET /api/oturum` "ben kimim?" ve rolün
    yetkileri; `DELETE` çıkış.
  - **Denetim** (`YetkiDenetimi`): her kayıt uç noktası `@Yetki(işlem)` ile
    işaretli (`YetkiIsaretiTest` eksik işareti yakalar; işaretsiz yazma
    reddedilir). Denetim açıkken: oturumsuz 401 `OTURUM_GEREKLI`, rolün
    yapamadığı işlem 403 `YETKI_YOK` (mesajda yapabilen roller). Kayıt yapan
    yanıtın `islem.yapan` alanı kullanıcı adıdır (İşlem Günlüğü kim yaptı'yı
    gösterir).
  - **Ayar:** `siirtfistik.yetki-denetimi` — **varsayılan kapalı**,
    `npm run paketle` paketinde açık. **VARSAYIM (DOĞRULANMALI)** —
    [S35](BELIRSIZLIK_KAYDI.md#s35).
  - **Arayüz:** giriş ekranı (örnek hesap kartları), üst çubukta kullanıcı ve
    çıkış; rolün yapamadığı formlar kilitli görünür ("Bu işlemi Muhasebe,
    Yönetici yapabilir"). Arayüz kararı vermez: yetki listesi
    `GET /api/oturum`'dan gelir (K32).
- **Gerekçe:** Uygulama artık başka bilgisayarlarda ve ağda çalışıyor (K53);
  adresi bilen herkes ödeme kaydedebiliyordu. GİO-09 (yalnız yetkili
  kullanıcılar) ve PAYDASLAR'daki rol ayrımı (fiyatı kantar görevlisi
  girmemeli; ödemeyi muhasebe yapar) somut bir tasarım istiyordu. Yetki
  tablosunu cekirdek'e koymak onu çatıdan bağımsız test edilebilir kılar
  (K9, K12); ayarlı denetim gizli kabul testlerinin (S2) oturum bilmeden
  çalışabilmesini korur.
- **Ölçüm (2026-12-20):** cekirdek 25 yeni test, veri 4, api 10
  (`OturumVeYetkiTest` denetim açık, `YetkiIsaretiTest`); bağımsız paket
  `10_oturum`: denetim kapalıyken 68 geçti + 1 atlandı (rol testi); denetim
  açık sunucuda (`--siirtfistik.yetki-denetimi=true`) paket kendisi giriş
  yaparak **69 / 69**. Tarayıcıda: yanlış parola alanın altında; kantar
  görevlisiyle fiyat formu kilitli ("Muhasebe, Yönetici yapabilir"); çıkış
  giriş ekranına döner.
- **Olumsuz sonuç:** Oturumlar bellekte (yeniden başlatınca çıkış); parola
  değiştirme, kullanıcı yönetimi, giriş denemesi sınırı ve HTTPS yok (S2) —
  açık ağda parola düz HTTP ile gider. Okuma herkese açık: kantar görevlisi
  de raporları görür (S21 AÇIK).
- **Brooks:** Karmaşıklık (kim neyi yapar gereksinimi), Uyum (gizli testlerle
  uyum için ayar), Sorumluluk (işlemi kimin yaptığı kayıtlı).
- **Tarih:** 2026-12-20

### K55 — Kullanıcı yönetimi, kalıcı İşlem Günlüğü, giriş denemesi sınırı
- **Karar:**
  - **Kullanıcı yönetimi** (`cekirdek/.../isakislari/KullaniciYonetimi`):
    yönetici kullanıcı ekler, ad-soyad/rol/aktifliği değiştirir, parolayı
    sıfırlar; herkes kendi parolasını (mevcut parolayı girerek) değiştirir.
    Kurallar — **VARSAYIM (DOĞRULANMALI)**, [S22](BELIRSIZLIK_KAYDI.md#s22):
    kullanıcı adı 3–32 karakter (harf, rakam, `.` `_` `-`), benzersiz;
    parola en az 8 karakter ve kullanıcı adından farklı; kullanıcı
    **silinmez, pasifleştirilir** (İşlem Günlüğü'ndeki "yapan" her zaman bir
    kişiye karşılık gelsin); **son aktif yönetici** rolünü kaybedemez,
    pasifleşemez (sistem yönetilemez hâle gelmesin). Yeni yetki
    `KULLANICI_YONETIMI` (yalnız Yönetici). Pasifleşen kullanıcının ve
    parolası sıfırlananın açık oturumları kapanır; kendi parolasını
    değiştirenin öteki oturumları kapanır.
  - **Her zaman denetim:** `@Yetki(herZaman = true)` — kullanıcı yönetimi ve
    `POST /api/oturum/parola` `siirtfistik.yetki-denetimi` kapalıyken de
    oturum ister. Yeni uç noktalar olduğu için gizli testleri (S35)
    etkilemez; ayar kapalıyken kimsenin oturumsuz kullanıcı ekleyememesi için.
  - **Kalıcı İşlem Günlüğü** (K33'ün "bellekte" kısmının yerine):
    `islem_kaydi` + sıralı `islem_kaydi_alani` / `islem_kaydi_kurali`
    tabloları (`SqliteIslemKaydiKayitlari`); yalnızca eklenir.
    `GET /api/islemler?yapan=&model=&enFazla=` (varsayılan 500, en çok 5000).
    Günlük iş kaydından sonra ayrı işlemde yazılır — VARSAYIM (DOĞRULANMALI),
    [S36](BELIRSIZLIK_KAYDI.md#s36).
  - **Giriş denemesi sınırı** (`GirisDenemeleri`): aynı kullanıcı adına üst
    üste 5 yanlış parola → 5 dakika 429 `COK_FAZLA_DENEME`; doğru giriş
    sayacı sıfırlar; bellekte. Sayılar VARSAYIM (S22).
  - **Eski veritabanı:** `kullanici.aktif` sütunu yoksa açılışta eklenir
    (`SqliteVeritabani.eksikSutunlariEkle`); eski satırlar aktif.
  - **Arayüz:** "Yönetim" grubunda **Kullanıcılar** (yalnız Yönetici
    menüsünde) ve **İşlem Günlüğü** (herkes); üst bantta kullanıcıya
    tıklayınca **Hesabım** (rolün yetkileri, parola değiştirme).
- **Gerekçe:** K54 sonrası açık kalan üç eksik: kullanıcı eklenemiyor ve
  parola değişmiyordu (PAYDASLAR: "Sistem yöneticisi kullanıcı ve yetki
  tanımlar"); "kim ne yaptı" bilgisi uygulama kapanınca kayboluyordu
  (Sorumluluk, GİO-08); parola sınırsız denenebiliyordu (GİO-09).
- **Ölçüm (2026-12-21):** cekirdek `KullaniciYonetimiTest` 13 test; veri
  `SqliteIslemKaydiKayitlariTest` 2, `SqliteKullaniciKayitlariTest` +2
  (eski veritabanı geçişi dahil); api `KullaniciYonetimiApiTest` 8 (ayar
  kapalıyken 401/403, son yönetici, pasif oturumu, parola sıfırlama, 429,
  günlük süzgeci).
- **Olumsuz sonuç:** Kullanıcı adı bilen biri 5 yanlış denemeyle o kişiyi 5
  dakika dışarıda bırakabilir (ödünleşim). Günlük büyüdükçe veritabanı büyür;
  saklama süresi AÇIK (S21). "Düzeltmenin izi" (S20) hâlâ AÇIK: günlük kim
  ne yaptı'yı tutar, düzeltme akışı yok.
- **Brooks:** Sorumluluk (kalıcı, kişiye bağlı iz), Karmaşıklık (kullanıcı
  yaşam döngüsü kuralları).
- **Tarih:** 2026-12-21

### K56 — Veritabanı yedeği ve geri yükleme (GİO-05)
- **Karar:**
  - **Tutarlı kopya:** `SqliteYedekleme.yedekAl` SQLite'ın `VACUUM INTO`
    komutunu kullanır: uygulama çalışırken bile o anki işlenmiş verinin
    eksiksiz kopyası; yarım işlem kopyaya girmez. Dosyayı elle kopyalamak WAL
    dosyası yüzünden eksik kalabilirdi.
  - **Günlük otomatik yedek** (`api/.../ortak/Yedekleme`): saatte bir
    bakılır; o günün dosyası yoksa veritabanının yanındaki `yedekler/`
    klasörüne `siirtfistik-YYYY-AA-GG.db` yazılır (önce `.yaziliyor` adıyla,
    sonra taşınır: yarım dosya yedek sayılmaz). Gün uygulamanın saatinden (K7,
    K49). **En yeni 7 dosya** saklanır — VARSAYIM (DOĞRULANMALI),
    [S37](BELIRSIZLIK_KAYDI.md#s37). Bellek içi veritabanında (testler) yok.
  - **Anlık yedek ve indirme:** `GET /api/yedekler` (liste),
    `/api/yedekler/simdi` (şu anki verinin kopyası),
    `/api/yedekler/{ad}` (yalnız `siirtfistik-YYYY-AA-GG.db` biçimi: klasör
    dışına çıkılamaz; yoksa 404 `YEDEK_BULUNAMADI`). Yeni yetki `YEDEKLEME`
    (yalnız Yönetici) ve `@Yetki(herZaman)`: yedekte kimlik no ve IBAN
    maskesiz (S21). Her indirme İşlem Günlüğü'ne (`model = "Yedek"`).
  - **Geri yükleme** ekrandan değil: uygulama kapalıyken dosya değiştirilir
    (adımlar `CALISTIRMA_VE_DAGITIM.md` §6a ve Yedekleme sayfasında).
    Çalışan uygulamanın altından veritabanını değiştirmek veri kaybettirir.
- **Gerekçe:** GİO-05 "günlük yedek; geri yükleme ≤ 1 saat" diyordu, yedek
  hiç yoktu (MIMARI ISO 25010 tablosu: "yedek yok"). İş kuralı değil,
  işletim gereği; bu yüzden AÇIK iş konularından (S12, S13, S20, S24) farklı
  olarak beklemeden eklendi.
- **Ölçüm (2026-12-21):** veri `SqliteYedeklemeTest` 2 (kopya sonraki
  yazmaları içermez; bellek veritabanı); api `YedeklemeTest` 3 (günde bir,
  en yeni N, ad denetimi), `YedekApiTest` 3 (401/403, indirilen dosya
  "SQLite format 3" ile başlar ve günlüğe yazılır, 404); kara kutu
  `10_oturum` +1.
- **Olumsuz sonuç:** Yedekler aynı diskte: disk bozulursa yedek de gider
  (dışarı taşımak kullanıcının işi; anlık indirme bunun için). Yedek kişisel
  veri taşır; saklama süresi S21 ile birlikte AÇIK.
- **Brooks:** Sorumluluk (veri kaybına karşı), Görünmezlik (kim indirdi
  günlükte).
- **Tarih:** 2026-12-21

### K57 — Raporların CSV dışa aktarımı (S13)
- **Karar:** Üç rapor (üretici hesap dökümü, günlük alım özeti, dönemsel
  kesinti özeti) Raporlama ekranındaki **CSV indir** düğmesiyle dosyaya
  alınır. Kullanıcı kararı: "Yalnız CSV ekle" (2026-12-21); öteki AÇIK
  konular (S12 depo çıkışı, S20/S28 ödeme onayı ve iptali, S24 fiş iptali,
  S3 üretici pasifleştirme) bilerek AÇIK bırakıldı.
  - **Nerede:** arayüzde `arayuz/src/csv.ts` (saf fonksiyonlar) — API'ye yeni
    uç nokta eklenmedi: CSV, ekranda gösterilen API yanıtının başka bir
    gösterimidir; rakamlar API metninden karakterle çevrilir, toplanmaz
    (K32). Böylece arayüz sözleşmesi (K3, K45) büyümedi.
  - **Biçim** — VARSAYIM (DOĞRULANMALI), S13: ayırıcı `;` (Türkçe Excel
    virgülü ondalık sayar), ondalık virgül, binlik ayırıcı yok, tarih
    GG.AA.YYYY, CRLF, başta UTF-8 BOM (Excel Türkçe harfleri bozmasın).
  - **"Yok" ≠ 0** (K41): kalitesi/fiyatı olmayan fişin kesin net ve tutar
    hücresi boş; toplamın kaç fişten geldiği ayrı sütunda.
  - **Güvenlik:** "=", "+", "-", "@" ile başlayan metin hücresinin başına `'`
    konur (Excel formül enjeksiyonu; üretici adı serbest metin).
- **Gerekçe:** Muhasebe raporları Excel'de işler; yazdırma tek başına
  yetmiyordu. PDF için tarayıcının "PDF olarak kaydet"i var; ayrı PDF
  üretimi eklenmedi (AÇIK).
- **Ölçüm (2026-12-21):** `arayuz/test/csv.test.ts` 7 test (ondalık, BOM ve
  ayırıcı, tırnak, formül enjeksiyonu, boş ≠ 0, üç rapor); tarayıcıda
  üretici dökümü indirildi ve içerik denetlendi.
- **Olumsuz sonuç:** CSV yalnızca arayüzden alınır; başka bir program API'den
  CSV isteyemez (JSON alıp kendisi çevirir). Muhasebe programının beklediği
  özel bir düzen varsa (S13 sorusu) değişir.
- **Brooks:** Uyum (dış program: Excel'in Türkçe biçimi), Görünmezlik.
- **Tarih:** 2026-12-21

### K58 — Proje raporu: uygulamadan ayrı PDF
- **Karar:** Hocaya verilecek rapor uygulamanın içinde değil, ayrı bir
  belgedir (kullanıcı isteği: "uygulamadan ayrı rapor olcak", 2026-12-22).
  Kaynak `rapor/rapor.html`, çıktı `rapor/Siirt_Fistigi_Proje_Raporu.pdf`;
  `npm run rapor` bilgisayardaki Chrome ya da Edge'i penceresiz açıp
  yazdırır (`araclar/rapor-pdf.mjs`, ek paket yok). Bölümler Hafta 9 ara
  teslim kontrol listesinin sırasındadır; kullanıcının istediği kapsam
  diyagramı, kabul kriterleri ve ER diyagramı ayrı bölümlerdir.
  - **Tek kaynak (K25):** rapor `docs/*.md`'yi **özetler**; her bölüm
    ayrıntının hangi belgede olduğunu yazar. Belgedeki bir sayı değişirse
    rapor elle güncellenir ve yeniden üretilir. **Ekler** (84 kabul
    kriterinin listesi, 37 belirsizlik, 48 uç nokta ve hata kodları) ise
    elle yazılmaz: `araclar/rapor-ekler.mjs` her üretimde
    `KABUL_KRITERLERI.md`, `BELIRSIZLIK_KAYDI.md` ve `API_SOZLESMESI.md`'yi
    okuyup `<!-- EK:… -->` işaretlerine yerleştirir; bir ek boş kalırsa
    (belge biçimi değişmişse) üretim hata verir. Gövdedeki özet sayılar
    için otomatik eşitlik denetimi yok — VARSAYIM (DOĞRULANMALI) (raporu yazarken üç belgede eskimiş satır
    bulundu ve belgeler düzeltildi: kapsamda giriş/yedek "yok" diyordu,
    MİMARİ'de İşlem Günlüğü "bellekte" diyordu, kara kutu paketi 64 değil
    73 test).
  - **ER diyagramı** `veri/.../sema.sql`'den (19 tablo) çizildi; okunabilsin
    diye alım tarafı, ödeme tarafı ve kullanıcı/günlük olarak üçe bölündü.
    Kesikli ilişki = yabancı anahtar değil, değerin kopyalandığı mantıksal
    bağ (fiyat → fiş fiyatı, kesinti oranı → ödeme kesintisi).
  - **İçerik:** kapsam, senaryolar, kabul kriterleri (8 tam kart + tam
    liste), sınır değerleri, ER, durum makinesi + 35 hücreli geçiş tablosu,
    C4 bağlam ve kapsayıcı, rol-yetki tablosu (`YetkiKurali`), ADR,
    belirsizlik, doğrulama sonuçları, önemli kod parçaları, çalışan
    uygulamadan 6 ekran görüntüsü
    (`rapor/gorseller/`, örnek verilerle), kaynakça.
  - **Kod parçaları (bölüm 12):** elle kopyalanmaz; `rapor.html`'deki
    `<!-- KOD:dosya|ilk|son -->` işaretleri `rapor-ekler.mjs` ile her üretimde
    kaynak dosyadan doldurulur. Aranan satır yoksa ya da birden çoksa üretim
    durur; böylece rapordaki kod gerçek koddan ayrışamaz.
  - **Sunum notu:** `rapor/sunum.html` → `npm run sunum` →
    `rapor/Siirt_Fistigi_Sunum_Notu.pdf` (8 sayfa): raporu 10 dakikada
    anlatmak için zaman planı, bölüm başına konuşma metni ve rapor sayfası,
    ezberlenecek sayılar, canlı gösterim adımları (yedek planıyla), 12 olası
    soru. Yansıtılmaz; slayt ve rapor sayfa numaralarına bağlıdır, onlar
    değişirse elle güncellenir.
  - **Slaytlar:** `rapor/Siirt_Fistigi_Slaytlar.pptx` → `npm run slayt` →
    aynı adlı PDF (15 slayt, 16:9): hocanın gördüğü sunum. Kaynak PowerPoint
    dosyasıdır; kapsam, durum ve ER diyagramları düzenlenebilir şekillerdir,
    belgeler değişirse elle güncellenir. Anlatım tek örnek fişi izler
    (fiş #1, sayılar çalışan sistemden). Konuşma metni, ezber sayıları, yedek plan ve hesap bilgisi yalnız
    notta durur (kullanıcı isteği).
  - **Görünüm:** yeşil fıstık teması (kullanıcı isteği; uygulamanın
    renkleri ve fıstık logosu), kapakta özet sayılar.
  - **Kapsam diyagramı** raporda mermaid yerine elle konumlanmış SVG'dir
    (mermaid 20 etiketli oku okunamayacak kadar küçük çiziyordu); içerik
    KAPSAM_VE_SENARYOLAR §2 ile aynıdır.
- **Olumsuz sonuç:** rapor ile belgeler arasında ikinci bir kopya riski;
  PDF depoya eklenir (≈5 MB, ekran görüntüleriyle) ki Chrome olmayan yerde
  de açılsın; ekran görüntüleri arayüz değişince elle yenilenir.
- **Brooks:** Görünmezlik (yapı tek belgede görünür), Sorumluluk (savunmada
  dağıtılacak özet).
- **Tarih:** 2026-12-22

## Mimari karar kayıtları (ADR)

Dersin karar kaydı biçiminde (Nygard 2011; Hafta 9) en önemli altı karar.
Her biri numaralı K kayıtlarının özüdür; ayrıntı o kayıtlarda. **Kural:**
reddedilen bir seçeneğin gerekçesi repoda yazılı değilse uydurulmaz,
"(gerekçe kayıtta yok)" diye işaretlenir.

### ADR-001 · Mimari stil: modüler monolit, içi hexagonal
**Durum:** Kabul edildi

**Bağlam:** Ekip 1–2 kişi, süre bir dönem. Sistem tek kooperatifin tek
bilgisayarında çalışır (K43, VARSAYIM). Kalite senaryosu: "Hafta 11'de
habersiz bir kural değişikliği gelince (ne olunca), değişiklik tek modülde
kalmalı ve testler bunu doğrulamalı (ne kadar iyi: yeni kesinti oranı 0 kod
satırı, yuvarlama 1 sabit; GİO-07)."

**Seçenekler:** (a) Klasik üç katman: ekran → iş → veri, iş kuralları veri
katmanını doğrudan çağırır. (b) Modüler monolit, içi hexagonal. (c) Mikroservis.
(d) Olay güdümlü.

**Karar:** (b) — [K48](#k48), [K12](#k12), [K27](#k27).

**Gerekçe:** (a) İş kuralları veritabanına bağlı olurdu; her kural testi
veritabanı isterdi ([K9](#k9), [K12](#k12): kural, sahte kayıtlarla, veritabanı
olmadan doğrulanmalı). (c) Ödeme ve fiş durumu tek işlemde yazılmalı; iki
kişide ağ ve çok süreç yükü karşılıksız ([K48](#k48)). (d) Akış koddan okunamaz
olur; Görünmezlik büyür ([K48](#k48)).

**Sonuçlar:** Olumlu: kural değişikliği ölçülmüş olarak dar kalıyor
(SAVUNMA_REHBERI provaları: P2 tek sabit, P4 sıfır kod); `cekirdek` hiçbir
çatıyı tanımıyor. Olumsuz: tek süreç çökerse her şey durur; ölçeklenmez —
risk K43'teki "tek kullanıcı" VARSAYIM'ıyla sınırlanmış, ölçek gerekirse
yalnızca `veri` bağdaştırıcısı değişir. Ayrıca her kayıt türü için bir port
ve bir bağdaştırıcı yazmak gerekiyor (on `Sqlite...Kayitlari`).

**İlgili:** K9, K12, K27, K48; [MIMARI.md](MIMARI.md).

### ADR-002 · Para nasıl temsil edilir ve saklanır?
**Durum:** Kabul edildi — yuvarlama kuralı VARSAYIM (DOĞRULANMALI), S9

**Bağlam:** Her kuruş üreticiye ödenen paradır. Kalite senaryosu: "Ödeme
hesaplanınca (ne olunca) sonuç, aynı kurallarla elle yapılan hesapla aynı
olmalı (ne kadar iyi: örnek fiş setinde fark 0 kuruş; GİO-01)."

**Seçenekler:** (a) `double`/`float`. (b) Hesapta ondalık tip, veritabanında
ondalık/metin sütun. (c) Hesapta `BigDecimal` içeren `Para` tipi, veritabanında
kuruş cinsinden tam sayı. (d) Her yerde, hesapta da, yalnızca `long` kuruş.

**Karar:** (c) — [K1](#k1), [K5](#k5), [K20](#k20), [K28](#k28), [K43](#k43).

**Gerekçe:** (a) İkili kayan nokta; 0,1 + 0,2 tam 0,3 etmez, kuruş farkı birikir
([K1](#k1)). (b) SQLite'ın gerçek ondalık tipi yok; metin olarak saklanınca SQL'de
toplama ve sıralama çalışmaz ([K5](#k5)). (d) (gerekçe kayıtta yok —
eklenmeli).

**Sonuçlar:** Olumlu: kayan nokta hatası imkânsız (`ParaTest`); yuvarlama tek
yerde (`Para.YUVARLAMA_KURALI`), değişince 4 test kırılıyor (prova P2).
Olumsuz: her yerde `topla`/`cikar` gibi metotlar, operatör yok (kod uzar);
veritabanında okunabilir değil (125075 = 1.250,75 TL). Yuvarlama yönteminin
kendisi müşteriye sorulmayı bekliyor (S9).

**İlgili:** K1, K5, K20, K21, K28, K43; S9.

### ADR-003 · Veri nerede ve nasıl saklanır?
**Durum:** Kabul edildi — tek kullanıcılı yerel dosya VARSAYIM (DOĞRULANMALI)

**Bağlam:** Kayıtlar uygulama kapanınca kaybolmamalı (GİO-05). Modeller
değiştirilemez `record`. Sözlü savunmada veri yazımı canlı açıklanabilmeli.

**Seçenekler:** (a) Bellekte. (b) SQLite + JPA/Hibernate. (c) SQLite + Spring
`JdbcClient` ile açık SQL.

**Karar:** (c) — [K43](#k43) (kullanıcı onayı 2026-12-18).

**Gerekçe:** (a) Uygulama kapanınca veri gider; yalnızca prototip içindi
([K33](#k33)). (b) `record` modeller için ikinci bir sınıf ve eşleme gerekir
(≈20 dosya); SQLite yalnızca topluluk lehçesiyle destekleniyor ([K43](#k43)).

**Sonuçlar:** Olumlu: neyin nasıl yazıldığı kodda görünür; çok kayda yazan
akışlar tek işlemde (`ICalismaBirimi`); kalıcılık `KaliciVeritabaniTest` ile
kanıtlı. Olumsuz: şema göç aracı yok; bağlantı havuzu yok; çok kullanıcı ve
yedekleme AÇIK ([K43](#k43)). İşlem Günlüğü hâlâ bellekte.

**İlgili:** K6, K33, K43; GİO-05.

### ADR-004 · Arayüz teknolojisi ve hesapların yeri
**Durum:** Kabul edildi

**Bağlam:** Sekiz modül ekranı ve gereksinim belgeleri gösterilmeli; ekranda
görünen her sayı çekirdeğin hesabı olmalı (K32).

**Seçenekler:** (a) Sunucu tarafı şablon (Razor Pages, sonra Thymeleaf). (b) React
+ ayrı bir Node sahte API. (c) React + TypeScript + Tailwind, veriyi Spring Boot
api'den alır.

**Karar:** (c) — [K31](#k31), [K32](#k32).

**Gerekçe:** (a) Razor Pages, Java'ya geçişle ([K27](#k27)) düştü; Thymeleaf'in yerine
kullanıcı modern bir web arayüzü istedi ([K30](#k30) → [K31](#k31)). (b) Hesaplar
JavaScript'te ikinci kez yazılırdı ([K31](#k31), [K9](#k9)).

**Sonuçlar:** Olumlu: tek hesap kaynağı (cekirdek); arayüz yalnızca gösterir.
Olumsuz: iki çalışma zamanı (Node + Java) gerekir; `npm run gelistir` ikisini
birlikte başlatır. Arayüzün kendi otomatik testleri yok; yalnızca tip
denetimi (`npm run derle`) ve elle tarayıcı denemesi var.

**İlgili:** K24, K30, K31, K32, K42.

### ADR-005 · API sözleşmesi nasıl yazılır ve korunur?
**Durum:** Kabul edildi — resmî sözleşme gelene kadar (K3, S1)

**Bağlam:** Gizli kabul testleri sistemi HTTP üzerinden çağıracak; resmî
arayüz sözleşmesi henüz verilmedi (K3). Hyrum yasası: belgelenmeyen davranışa
da birileri bağlanır.

**Seçenekler:** (a) Belge yok; kod tek kaynak. (b) Koddan otomatik
Swagger/OpenAPI üretimi. (c) Elle yazılmış Türkçe belge (`API_SOZLESMESI.md`) ve
onu kodla karşılaştıran bekçi test.

**Karar:** (c) — [K45](#k45), [K46](#k46).

**Gerekçe:** (a) 35 (bugün 48) uç nokta ve 28 hata kodu yalnızca koddan okunabiliyordu
([K45](#k45)). (b) Yeni bağımlılık ister; Türkçe açıklamaları ve K/S
bağlantılarını taşımaz ([K45](#k45)). Ek not: OpenAPI kütüphanesinin Spring
Boot 4.2 ile uyumu doğrulanmadı.

**Sonuçlar:** Olumlu: belge koddan ayrışamaz (`ApiSozlesmesiTest`); bu belge
dört tutarsızlığı ortaya çıkardı ve K46 ile giderildi. Olumsuz: biçim
makinece okunabilir bir standart (OpenAPI) değil; bekçi test yanıt alan
adlarını ve liste sırasını denetlemiyor ([MIMARI.md](MIMARI.md) bölüm 10).
Resmî sözleşme OpenAPI gelirse bu belge onunla karşılaştırma tabanı olur.

**İlgili:** K3, K45, K46; S1, S31.

### ADR-006 · Kişisel veri API'den nasıl çıkar?
**Durum:** Kabul edildi — VARSAYIM (DOĞRULANMALI), S21

**Bağlam:** Üreticinin TC kimlik no ve IBAN'ı KVKK kapsamında kişisel veridir
(KS-07). Hangi rolün tam değeri göreceği belli değil (S21, S22).

**Seçenekler:** (a) Tam değer her yanıtta döner. (b) Dışarıya her zaman maskeli
döner (`100******46`, `TR46 **** 1001`). (c) Role göre tam ya da maskeli.

**Karar:** (b) — [K34](#k34).

**Gerekçe:** (a) Tam değeri kimin göreceği AÇIK (S21); açık kural yokken en az
veri vermek geri alınabilir, verilen veri geri alınamaz. (c) Roller ve
yetkiler AÇIK (S22); kimlik doğrulama yok.

**Sonuçlar:** Olumlu: tam kimlik ve IBAN API'den hiç çıkmaz. Olumsuz: formda
IBAN dolu getirilemez; güncellemede IBAN için ayrı kural gerekti
(`null` → değişmez; [K47](#k47)). Ödeme dosyası (banka) gerekirse tam IBAN'ı kimin
alacağı yeniden sorulacak.

**İlgili:** K34, K47; S21, S22; KS-07.

## Bekleyen VARSAYIMlar (kodda tek yerde)

| Konu | VARSAYIM (DOĞRULANMALI) | Kodda yeri | Kayıt |
|------|----------|-----------|------|
| Yuvarlama yöntemi | 2 ondalık, yarım yukarı (`HALF_UP`) | `Para.YUVARLAMA_KURALI` | S9 |
| Yuvarlama seviyesi | Her fişin brüt tutarı ayrı yuvarlanır; ödeme brütü = yuvarlanmış fiş tutarlarının toplamı | `OdemeHesaplayici` | S9 |
| Kesinti seviyesi | Kesintiler ödeme brüt toplamı üzerinden, her tür için bir kez hesaplanıp yuvarlanır | `KesintiHesaplayici` | S9 |
| Fiyat tarihi | Fişin teslim (tartım) tarihindeki fiyat uygulanır | `FiyatBelirlemeKurali` | S7 (S14 ile birlikte) |
| Fiyat ve kalite | Her kalite sınıfının o gün için ayrı birim fiyatı vardır (tarih + sınıf → fiyat) | `FiyatBelirlemeKurali` | S6 |
| Kesinti oranı tarihi | Ödeme tarihinde geçerli oran | `KesintiHesaplayici` | S14 (S7 ile birlikte) |
| Hassasiyet | Ağırlık 3, oran 2, birim fiyat 2 ondalık | `ONDALIK_BASAMAK` sabiti: `Agirlik`, `Oran`, `BirimFiyat` | S5, S9 |
| Net ağırlığın zamanı | İki aşama (K35): tartım neti kantarda, kesin net kalite analizi girilince hesaplanıp saklanır; ödemede yeniden hesaplanmaz | `KantarTartimi`, `NetAgirlikHesaplayici` | S4 |
| Düşüm tabanı | Nem ve yabancı madde düşümleri (brüt − dara) üzerinden, zincirleme değil; eşik yok | `NetAgirlikHesaplayici` | S4 |
| Ağırlık yuvarlama | Her düşüm grama, yarım yukarı | `Agirlik.YUVARLAMA_KURALI` | S4, S5 |
| Oran aralığı | 0–100 (ikisi dahil) | `Oran.yuzde` | S6, S8 |
| Birim fiyat aralığı | Sıfırdan büyük | `BirimFiyat.tlKg` | S7 |
| Avans > net alacak | Net ödeme 0; kalan avans açık kalır, sonraki ödemede mahsup edilir | `OdemeHesaplayici` | S10 |
| Avans mahsup sırası | En eski avanstan başlanır; kısmen mahsup edilen avansın kalanı açık kalır | `OdemeHesaplayici` | S10 |
| Kesinti matrahı | Kesintiler avanstan önce, ödeme brütü üzerinden; avans kesinti tutarını azaltmaz | `KesintiHesaplayici` | S8, S10 |
| Nakit avans | Avans yalnızca nakit TL tutarı; ayni avans yok | `YeniAvans`, `AvansKaydi` | S18 |
| Avans tarihi | Veriliş tarihi bugünden sonra olamaz; geçmişe sınır yok | `AvansKaydi` | S27 |
| Kesinti türü eşitliği | Tür serbest metin; büyük/küçük harf ve kenar boşluğu farkı yok sayılır | `KesintiParametresiGirisi` | S8 |
| Kesinti düzeltme | Kayıt düzeltilemez; yalnızca süresiz kayda bir kez "Bitir" | `KesintiParametresiGirisi` | S27 |
| Kesintiler herkese aynı | Kesinti oranı üreticinin durumuna (ÇKS, borsa kaydı) göre değişmez | `KesintiHesaplayici` | S8 |
| Kesinti > brüt | Kesintiler toplamı brütü aşarsa hesap yapılmaz | `KesintiHesaplayici` | S8 |
| Para girişi | Ondalık ayırıcı "," ya da "."; binlik ayırıcı yok; en fazla 2 ondalık | `MetinCevirici.para` | S1 |
| Ödeme kapsamı | Üreticinin "Fiyatlandı" durumundaki fişlerinin hepsi tek seferde ödenir; net ödeme 0 olsa da ödeme kaydı oluşur ve fişler kapanır | `UreticiOdemesi` | S10, S11 |
| Ödeme tarihi | Ödeme tarihi bugün (sunucu saati); geçmiş tarihli ödeme yok | `UreticiOdemesi` | S14 |
| Ödeme durumu | Fişler "Ödemeye Hazır" olur; ödemenin tek durumu "hesaplandı"; ödeme değiştirilemez/iptal edilemez | `UreticiOdemesi`, `OdemeController` | S20, S28 |
| Aynı gün avanslar | Aynı gün verilen avanslarda küçük avans no önce mahsup edilir | `OdemeHesaplayici` | S10 |
| HTTPS yönlendirmesi | Yok; API düz HTTP ile de çağrılabilir | `api/.../ApiUygulamasi.java` (K29) | S2 |
| Dara girişi | Dara toplam kg olarak girilir (çuval sayısı × birim dara hesabı yok) | `NetAgirlikHesaplayici` (girdi) | S4 |
| "Fire" anlamı | Fire = üreticiden düşülen yabancı madde; depo firesi ayrı kavram | `NetAgirlikHesaplayici`, sözlük | S17 |
| Depo giriş anı | Kalite analizi kaydedilince, kesin net ve sınıfla; tarih = teslim (tartım) günü | `KaliteSiniflandirma` | S4, S12 |
| Stok ayrımı | Tek depo, kalite sınıfına göre; çıkış ve depo firesi yok (stok yalnızca artar) | `StokHesaplayici` | S12, S17 |
| Rapor listesi | Üç rapor; ekran + yazdırma + CSV (`;`, ondalık virgül, BOM); PDF dosyası yok | `RaporHazirlama`, `RaporSayfasi`, `arayuz/src/csv.ts` | S13 |
| Rapor dönemi tarihi | Fiş teslim günü, avans veriliş günü, ödeme/kesinti ödeme günü; uç günler dahil | `UreticiDokumuHesaplayici`, `GunlukAlimHesaplayici`, `KesintiOzetiHesaplayici` | S30 |
| Varsayılan dönem | Dönem verilmezse ayın ilk günü – bugün | `RaporController` | S30 |
| Üretici güncelleme | Kimlik no değişmez; eski değerler kalıcı tutulmaz (yalnızca işlem özeti) | `UreticiKaydi.guncelle`, `UreticiDegisikligi` | S3 |
| Olmayan kayıt | Adresteki kayıt yoksa 404, istekteki numaranın kaydı yoksa 422; ikisinde de gövdede kod | `KayitBulunamadi`, `HataYakalayici` | S31 |
| Depo düzeltme | Analiz ve depo girişi değiştirilemez; düzeltme akışı AÇIK | `KaliteSiniflandirma` | S29 |
| Net 0 kg | Net tam 0 kg olan fiş de geçersiz | `NetAgirlikHesaplayici` (`NET_AGIRLIK_SIFIR_VEYA_EKSI`) | S4 |
| İhlal bildirimi | Yalnızca ilk çiğnenen kural bildirilir | `NetAgirlikHesaplayici` (denetim sırası) | S1 |
| Üretici kimliği | Üreticiyi TC kimlik no (gerçek kişi) ya da vergi no (tüzel kişi) tanımlar ve benzersizdir | `KimlikNo`, `UreticiKaydi` (`KIMLIK_NO_ZATEN_KAYITLI`) | S3 |
| Kayıt türleri | Üretici / Tüccar / Ortak; hesaba etkisi yok, yalnız etiket | `KayitTuru` | S3 |
| İsteğe bağlı alanlar | Telefon, köy/bölge, IBAN zorunlu değil | `Uretici`, `UreticiKaydi` | S21 |
| Telefon | Yalnız cep (5 ile başlayan 10 hane) | `Telefon.ayristir` | S21 |
| IBAN | Yalnız TR IBAN'ı | `Iban.ayristir` | S21 |
| Maskeleme | Kimlik no ve IBAN api'den her zaman maskeli çıkar | `UreticiYaniti` | S21 |
| Saklama | Kayıtlar yerel SQLite dosyasında (tek kullanıcı); İşlem Günlüğü bellekte | `Yapilandirma.veritabani`, `IslemGunlugu` | — (K33, K43) |
| Aynı gün birden fazla tartım | Serbest; her tartım ayrı fiş, birleştirilmez; ekranda "müşteri onayına tabi" notu | `KantarTartimi` | S15 |
| Tartım zamanı | Sunucu saatinden otomatik, Türkiye saati, saniyeye kırpılır; elle ya da geçmiş tarihli girilemez | `Yapilandirma.saat`, `KantarTartimi` | S16 |
| Fiş durumları | Dört durum; kayıtta otomatik "Kalite Bekliyor"; yalnızca ileri, tek adım; iptal/düzeltme yok | `FisDurumu`, `FisDurumGecisi`, `KantarTartimi` | S24 |
| Plaka / parti no | Tek serbest metin alanı, isteğe bağlı, biçim denetimi yok | `KantarFisi.plakaVeyaPartiNo` | S25 |
| Ağırlık girişi | Ondalık ayırıcı "," ya da "."; binlik ayırıcı yok; en fazla 3 ondalık | `api/.../ortak/MetinCevirici` | S1, S5 |
| Oran girişi | Ondalık ayırıcı "," ya da "."; 0–100, en fazla 2 ondalık; boş bırakılamaz (yoksa 0) | `MetinCevirici.oran` | S1, S4 |
| Kalite sınıfları | Liste TASLAK parametre (1. Sınıf Ana Çıtlak, 2. Sınıf, Kavlak, İç Fıstık); yalnızca okunur | `TaslakKalite`, `KaliteSinifi` | S6 |
| Tek sınıf | Bir teslimat tek sınıf alır; sınıflara bölme yok | `KaliteAnalizi` | S6 (Gİ-08) |
| Boş / çürük | Boş kabuk ve çürük yabancı madde oranına dahil; ayrı düşüm yok | `KaliteAnalizi`, kalite ekranı | S17 |
| Kalite Belirlendi | Analiz girilince fiş bu duruma geçer; analiz bir kez girilir, düzeltilemez | `FisDurumu`, `KaliteSiniflandirma` | S24 |
| Günde tek fiyat | Bir gün + sınıf için ikinci fiyat reddedilir; girilen fiyat düzeltilemez; geçmiş/gelecek güne giriş serbest | `FiyatGirisi` | S16, S26 |
| Fiyat sabitlenir | Fiş tutarı fiyatlandırma anında `FisFiyati`'na yazılır; sonradan değişmez | `FisFiyatlandirma`, `FisFiyati` | S26 |
| Birim fiyat girişi | Ondalık ayırıcı "," ya da "."; binlik ayırıcı yok; > 0, en fazla 2 ondalık | `MetinCevirici.birimFiyat` | S1, S9 |
| Roller ve yetkiler | 5 rol; kim hangi kayıt işlemini yapar tablosu; okuma herkese açık | `YetkiKurali` | S22 |
| Yetki denetimi | Varsayılan kapalı (API oturumsuz çağrılır); paketlenmiş uygulamada açık | `YetkiDenetimi` (`siirtfistik.yetki-denetimi`), `araclar/paketle.mjs` | S35 |
| Oturum süresi | 12 saat; oturumlar bellekte | `Oturumlar.OMUR` | S22 |
| Kullanıcı ve parola kuralları | Ad 3–32 karakter (harf, rakam, . _ -); parola ≥ 8 ve addan farklı; silme yok, pasifleştirme; son yönetici korunur | `KullaniciYonetimi` | S22 |
| Giriş denemesi | Aynı ada 5 yanlış → 5 dakika bekleme | `GirisDenemeleri` | S22 |
| Günlük yazımı | İş kaydından sonra ayrı işlemde; günlük yazılamazsa iş kaydı geri alınmaz | `IslemGunlugu` | S36 |
| Yedek saklama | Günde bir yedek, en yeni 7 dosya, veritabanının yanında `yedekler/` | `Yedekleme` | S37 |

## Açık Sorular

Tüm belirsizlikler, türleri, senaryo soruları ve durumlarıyla
[BELIRSIZLIK_KAYDI.md](BELIRSIZLIK_KAYDI.md)'de tutulur (S1–S23). Bu dosyada
kopyası tutulmaz (K25).
