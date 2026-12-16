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
| K1 | C# + .NET (ASP.NET Core Web API); para her yerde `decimal` | Uyum, Görünmezlik | 2026-12-12 | Geçerli |
| K2 | Kod isimleri Türkçe, Türkçe karakter yok | Sorumluluk, Karmaşıklık | 2026-12-12 | Geçerli |
| K3 | Arayüz sözleşmesi henüz verilmedi | Uyum | 2026-12-12 | Açık risk |
| K4 | Proje kullanıcının bilgisayarında yerel klasörde | Sorumluluk | 2026-12-12 | Geçerli |
| K5 | Hesaplar C#'ta `decimal`; DB'de para kuruş cinsinden tam sayı | Değişkenlik, Görünmezlik | 2026-12-12 | Geçerli |
| K6 | API testleri bellek içi SQLite kullanır (EF InMemory değil) | Görünmezlik | 2026-12-12 | Geçerli |
| K7 | `DateTime.Now` yasak; `TimeProvider` kullanılır | Görünmezlik | 2026-12-12 | Geçerli |
| K8 | `global.json` ile SDK .NET 10.0'a sabitlenir | Uyum | 2026-12-12 | Geçerli |
| K9 | API uç noktalarında hesap/iş kararı yok; her iş kuralı Cekirdek testiyle doğrulanabilir | Değişkenlik, Görünmezlik, Uyum | 2026-12-12 | Geçerli |
| K10 | Para tutarları Cekirdek'te `Para` (readonly record struct); kuruş converter yalnızca `Para`'ya | Görünmezlik, Sorumluluk | 2026-12-12 | Geçerli |
| K11 | Adım 4'te `git init` + `.gitignore`; her adım sonunda commit önerisi, onay kullanıcıda | Sorumluluk, Değişkenlik | 2026-12-12 | Geçerli |
| K12 | İş akışları Cekirdek/IsAkislari'nda; veri erişimi Cekirdek'teki `I...Kayitlari` arayüzleriyle, Veri uygular; saf hesaplar ayrı sınıflar | Değişkenlik, Görünmezlik | 2026-12-12 | Geçerli |
| K13 | `Agirlik` (kg, 3 ondalık → DB'de gram `long`) ve `Oran` (yüzde, 2 ondalık → DB'de ×100 `long`) ayrı tipler; her tipin kendi converter'ı | Görünmezlik, Uyum | 2026-12-12 | Geçerli |
| K14 | Kesinti türleri ve oranları koda sabit yazılmaz; geçerlilik tarihli parametre kayıtlarından okunur | Değişkenlik, Uyum | 2026-12-12 | Geçerli |
| K15 | `BirimFiyat` tipi (TL/kg, 2 ondalık → DB'de kuruş/kg `long`); `Agirlik × BirimFiyat → Para` ve yuvarlama tipin içinde | Görünmezlik, Değişkenlik | 2026-12-12 | Geçerli |
| K16 | Hesap zinciri sabit; ağırlık düşümleri (`Agirlik`) ve para kesintileri (`Para`) ayrı kavramlar, ayrı hesaplayıcılar | Karmaşıklık, Görünmezlik, Değişkenlik | 2026-12-12 | Geçerli |
| K17 | Çözüm dosyası klasik `.sln` formatında (`.slnx` değil) | Uyum | 2026-12-16 | Geçerli |
| K18 | API minimal API stilinde (controller yok) | Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K19 | Ortak derleme ayarları `Directory.Build.props`'ta (uyarılar hata sayılır); satır sonları `.gitattributes` ile sabit | Görünmezlik, Uyum | 2026-12-16 | Geçerli |
| K20 | `Para` en fazla 2 ondalıklı; giriş `TL` (katı) veya `Yuvarla` (hesap sonucu); otomatik dönüşüm yok; negatif serbest; kültürden bağımsız `ToString` | Görünmezlik, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K21 | `Agirlik` (≤3 ondalık, negatif serbest, `Kg`/`Yuvarla`), `Oran` (≤2 ondalık, 0–100, yalnız katı kapı), `BirimFiyat` (≤2 ondalık, >0, yalnız katı kapı); çarpımlar sonucu kendi tipine çevirip bir kez yuvarlar | Görünmezlik, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K22 | (önerildi, Adım 7 ile birlikte bekliyor) İş kuralı ihlali için `IsKuraliIhlali` + `IsKuraliKodu` | — | — | Bekliyor |
| K23 | (önerildi, Adım 7 ile birlikte bekliyor) Hesaplayıcılar `static`, girdi/sonuç `sealed record` | — | — | Bekliyor |
| K24 | Prototip arayüz ayrı Razor Pages projesi (`SiirtFistik.Arayuz`), yalnız Cekirdek'e bağlı, hesapları Cekirdek'ten alır, taslak veri bellekte | Uyum, Değişkenlik, Sorumluluk | 2026-12-16 | Geçerli |
| K25 | Gereksinim belgelerinin tek kaynağı `docs/*.md`; arayüz okuyup gösterir | Görünmezlik, Sorumluluk | 2026-12-16 | Geçerli |
| K26 | Etiketler `VARSAYIM (DOĞRULANMALI)` / `AÇIK`; SORULAR.md → BELIRSIZLIK_KAYDI.md (6 tür), S-numaraları korunur | Karmaşıklık, Görünmezlik | 2026-12-16 | Geçerli |

## Ayrıntılar

### K1 — Dil, çatı ve para tipi
- **Karar:** C# + .NET, ASP.NET Core Web API. Para tutarları her yerde
  `decimal`; `double` ve `float` hiç kullanılmaz.
- **Gerekçe:** `double` ikili kayan noktadır; 0,1 + 0,2 tam 0,3 etmez, kuruş
  farkları birikir. `decimal` onluk tabanda tam çalışır.
- **Brooks:** Uyum (ödeme tutarı dış kurallara kuruşu kuruşuna uymalı),
  Görünmezlik (kuruş farkı gizli testte yakalanır).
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
- **Tarih:** 2026-12-12

### K6 — Test veritabanı
- **Karar:** API testleri EF InMemory sağlayıcısını değil, bellek içi SQLite
  (`DataSource=:memory:`) kullanır.
- **Gerekçe:** EF InMemory gerçek bir veritabanı değildir; kısıtları,
  benzersizlik kurallarını ve SQL çevirisini denetlemez. Bellek içi SQLite,
  üretimdekiyle aynı motoru kullanır, testler gerçeği yansıtır.
- **Brooks:** Görünmezlik.
- **Tarih:** 2026-12-12

### K7 — Zaman
- **Karar:** Kod `DateTime.Now` / `DateTime.UtcNow` çağırmaz; .NET'in
  `TimeProvider` sınıfı enjekte edilir.
- **Gerekçe:** Günlük fiyat, teslim tarihi ve raporlar tarihe bağlıdır.
  Testlerde tarih sabitlenebilmelidir, yoksa testler güne göre değişir.
- **Brooks:** Görünmezlik.
- **Tarih:** 2026-12-12

### K8 — SDK sürümü
- **Karar:** Proje kökündeki `global.json` SDK'yı `10.0.100` ve üzeri
  10.0.x sürümlerine sabitler (`rollForward: latestFeature`); .NET 11
  gibi başka bir ana sürüme kaymaz.
- **Gerekçe:** .NET 8 desteği Kasım 2026'da bitti; .NET 10 güncel uzun destekli
  sürüm. Hocanın bilgisayarında farklı SDK ile derlenip farklı davranması
  engellenir.
- **Brooks:** Uyum.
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
- **Tarih:** 2026-12-12

### K11 — Sürüm kontrolü
- **Karar:** Adım 4'te projeler oluşturulmadan önce `git init` yapılır ve
  `.gitignore` eklenir (`bin/`, `obj/`, `*.db`, `.vs/`). Her adımın sonunda
  anlamlı mesajlı bir commit önerilir; commit'i kullanıcı onaylar.
- **Gerekçe:** Her kararın kodda ne zaman ve neden yapıldığı geçmişte görünür;
  Hafta 11 değişikliğinin farkı (diff) tek commit olarak gösterilebilir.
  Veritabanı dosyası ve derleme çıktıları repoya girmez.
- **Brooks:** Sorumluluk, Değişkenlik.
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

## Bekleyen VARSAYIMlar (kodda tek yerde)

| Konu | VARSAYIM (DOĞRULANMALI) | Kodda yeri | Kayıt |
|------|----------|-----------|------|
| Yuvarlama yöntemi | 2 ondalık, yarım yukarı (`AwayFromZero`) | `Para.YuvarlamaKurali` | S9 |
| Yuvarlama seviyesi | Her fişin brüt tutarı ayrı yuvarlanır; ödeme brütü = yuvarlanmış fiş tutarlarının toplamı | `OdemeHesaplayici` | S9 |
| Kesinti seviyesi | Kesintiler ödeme brüt toplamı üzerinden, her tür için bir kez hesaplanıp yuvarlanır | `KesintiHesaplayici` | S9 |
| Fiyat tarihi | Fişin teslim (tartım) tarihindeki fiyat uygulanır | `FiyatBelirlemeKurali` | S7 (S14 ile birlikte) |
| Fiyat ve kalite | Her kalite sınıfının o gün için ayrı birim fiyatı vardır (tarih + sınıf → fiyat) | `FiyatBelirlemeKurali` | S6 |
| Kesinti oranı tarihi | Ödeme tarihinde geçerli oran | `KesintiHesaplayici` | S14 (S7 ile birlikte) |
| Hassasiyet | Ağırlık 3, oran 2, birim fiyat 2 ondalık | `OndalikBasamak` sabiti: `Agirlik`, `Oran`, `BirimFiyat` | S5, S9 |
| Net ağırlığın zamanı | Fiş oluşurken hesaplanır ve fişte saklanır; ödemede yeniden hesaplanmaz | `NetAgirlikHesaplayici` (fiş oluşturma akışında) | S4 |
| Düşüm tabanı | Nem ve yabancı madde düşümleri (brüt − dara) üzerinden, zincirleme değil; eşik yok | `NetAgirlikHesaplayici` | S4 |
| Ağırlık yuvarlama | Her düşüm grama, yarım yukarı | `Agirlik.YuvarlamaKurali` | S4, S5 |
| Oran aralığı | 0–100 (ikisi dahil) | `Oran.Yuzde` | S6, S8 |
| Birim fiyat aralığı | Sıfırdan büyük | `BirimFiyat.TLKg` | S7 |
| Avans > net alacak | Net ödeme 0; kalan avans açık kalır, sonraki ödemede mahsup edilir | `OdemeHesaplayici` | S10 |
| Avans mahsup sırası | En eski avanstan başlanır; kısmen mahsup edilen avansın kalanı açık kalır | `OdemeHesaplayici` | S10 |
| Kesinti matrahı | Kesintiler avanstan önce, ödeme brütü üzerinden; avans kesinti tutarını azaltmaz | `KesintiHesaplayici` | S8, S10 |
| Ödeme kapsamı | Üreticinin ödenmemiş fişlerinin hepsi tek seferde ödenir; net ödeme 0 olsa da ödeme kaydı oluşur ve fişler kapanır | `OdemeServisi` | S10, S11 |
| HTTPS yönlendirmesi | Yok; API düz HTTP ile de çağrılabilir | `Api/Program.cs` | S2 |
| Dara girişi | Dara toplam kg olarak girilir (çuval sayısı × birim dara hesabı yok) | `NetAgirlikHesaplayici` (girdi) | S4 |
| "Fire" anlamı | Fire = üreticiden düşülen yabancı madde; depo firesi ayrı kavram | `NetAgirlikHesaplayici`, sözlük | S17 |

## Açık Sorular

Tüm belirsizlikler, türleri, senaryo soruları ve durumlarıyla
[BELIRSIZLIK_KAYDI.md](BELIRSIZLIK_KAYDI.md)'de tutulur (S1–S21). Bu dosyada
kopyası tutulmaz (K25).
