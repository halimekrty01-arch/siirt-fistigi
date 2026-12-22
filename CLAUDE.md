# Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bir alım firması/kooperatifin üreticilerden fıstık teslim alıp ödeme yaptığı
sistem: üretici kaydı, kantar tartımı, kalite sınıflandırması, günlük fiyat,
avans ve kesintiler, ödeme, depo stoku, raporlama.

Ders projesi; Brooks'un özsel zorluklarına göre değerlendirilir: Karmaşıklık
(gereksinim çıkarma), Uyum (sabit arayüz sözleşmesi ve dış kurallar),
Değişkenlik (Hafta 11'de habersiz değişiklik talebi), Görünmezlik (gizli kabul
testleri), Sorumluluk (Naur; sözlü savunmada kodu canlı değiştirip açıklamak).

## Çalışma kuralları

- Kullanıcıyla Türkçe konuş; hiç bilmeyen birine anlatır gibi adım adım anlat.
- Belirsiz noktada kendin varsayım yapma: önce sor ya da açıkça işaretle (K26):
  - **VARSAYIM (DOĞRULANMALI)** — geçici seçim yapıldı; kodda tek yerde durur,
    bir belirsizlik kaydına (Sxx) bağlanır.
  - **AÇIK** — geçici seçim yok; bu konuya dayanan kod yazılmaz.
- Kod yazarken her dosyanın ne işe yaradığını ve neden öyle tasarlandığını açıkla.
- Bir seferde tek bir adım yap, sonra kullanıcının onayını bekle.
- Kod yazmadan önce yapıyı açıkla ve onay al.
- Kararlar hafızada değil, bu repoda tutulur:
  - Yeni karar → `docs/KARARLAR.md` (numara, karar, gerekçe, tarih, Brooks
    zorluğu) ve aşağıdaki özet tablo.
  - Yeni belirsizlik → `docs/BELIRSIZLIK_KAYDI.md` (sonraki S numarası; tür,
    olası yorumlar, senaryo sorusu, durum, karar/kaynak).
  - Gereksinim belgeleri `docs/` altında tek kaynaktır; arayüz onları okur (K25).

## Karar özeti

Ayrıntı ve gerekçeler: [docs/KARARLAR.md](docs/KARARLAR.md)

| No | Karar |
|----|-------|
| K1 | ~~C# + .NET~~ → K27, K28. Para her yerde `BigDecimal`; `double`/`float` yasak. |
| K2 | Kod isimleri Türkçe, Türkçe karakter yok (`Uretici`, `KantarFisi`, `GunlukFiyat`). |
| K3 | Arayüz sözleşmesi henüz yok; API katmanı ince, iş kuralları ondan bağımsız. |
| K4 | Proje kullanıcının bilgisayarında yerel klasörde. |
| K5 | Hesaplar `BigDecimal`; DB'de para kuruş cinsinden `long`/`INTEGER` (dönüşüm `Para.kurus`/`kurustan`; K43). Yuvarlama tek yerde — kural VARSAYIM (DOĞRULANMALI). |
| K6 | API testleri bellek içi SQLite (`:memory:`), sahte veritabanı değil. |
| K7 | `LocalDate.now()`/`Instant.now()` argümansız yasak; `java.time.Clock` enjekte edilir. |
| K8 | ~~global.json~~ → K27. |
| K9 | API uç noktalarında hesap/iş kararı yok; her iş kuralı bir cekirdek testiyle doğrulanabilir. |
| K10 | Para tutarları cekirdek'te `Para` tipiyle; kuruş converter yalnızca `Para`'ya. Ağırlık, oran, birim fiyat `Para` değil — hassasiyetleri VARSAYIM (DOĞRULANMALI). |
| K11 | `git init` + `.gitignore` (`target/`, `*.db`, IDE). Her adım sonunda commit öner; commit'i kullanıcı onaylar, kendiliğinden commit yok. |
| K12 | İş akışları `cekirdek/.../isakislari`; veri erişimi cekirdek'teki `I...Kayitlari` arayüzleriyle, veri modülü uygular. Saf hesaplar ve kurallar (`...Hesaplayici`, `FiyatBelirlemeKurali`) G/Ç yapmaz. |
| K13 | `Agirlik` (kg, 3 ondalık → DB gram `long`), `Oran` (yüzde, 2 ondalık → DB ×100 `long`). Her tipin kendi katı dönüşümü (`gram`/`gramdan`, `bazPuan`/`bazPuandan`; K43). |
| K14 | Kesinti türü/oranı koda yazılmaz; geçerlilik tarihli parametre kayıtlarından (oran, başlangıç, bitiş) okunur. |
| K15 | `BirimFiyat` (TL/kg, 2 ondalık → DB kuruş/kg `long`); `birimFiyat.tutar(agirlik) → Para`, yuvarlama tipin içinde. |
| K16 | Hesap zinciri: brüt kg → düşümler (`NetAgirlikHesaplayici`) → net kg × `BirimFiyat` → fiş tutarı → kesintiler (`KesintiHesaplayici`) → avans mahsubu → net ödeme. Düşüm ≠ kesinti. |
| K17 | ~~.sln~~ → K27. |
| K18 | ~~Minimal API~~ → K29. |
| K19 | ~~Directory.Build.props~~ → K27. |
| K20 | `Para` ≤ 2 ondalık; giriş `Para.tl` (katı) / `Para.yuvarla` (hesap sonucu, yuvarlamanın tek yeri); `BigDecimal`'den otomatik dönüşüm yok; negatif serbest; `toString` yerel ayardan bağımsız. Değer tipleri `cekirdek/.../degerler/`. |
| K21 | `Agirlik` (≤3 ondalık, `kg`/`yuvarla`, negatif serbest), `Oran` (≤2 ondalık, 0–100, yalnız `yuzde`), `BirimFiyat` (≤2 ondalık, >0, yalnız `tlKg`). Çarpımlar: `agirlik.yuzdesi(oran)`, `para.yuzdesi(oran)`, `birimFiyat.tutar(agirlik)`; yuvarlama dönüşümde bir kez. |
| K22 | Kural ihlali: `IsKuraliIhlali` + sabit `IsKuraliKodu` (enum); ilk çiğnenen bildirilir, sonuç üretilmez (`cekirdek/.../kurallar/`). |
| K23 | Hesaplayıcılar örneklenemez `final class` + `static` metot, durum ve G/Ç yok; girdi/sonuç `record` (`cekirdek/.../hesaplayicilar/`). |
| K24 | Prototip arayüz: uydurma hesap yok, "TASLAK VERİ" bellekte (teknoloji ve bağlantı: K31, K32). |
| K25 | Gereksinim belgelerinin tek kaynağı `docs/*.md`; arayüz okuyup gösterir, kopyalamaz. |
| K26 | Etiketler `VARSAYIM (DOĞRULANMALI)` / `AÇIK`. Belirsizlikler `docs/BELIRSIZLIK_KAYDI.md`'de, 6 türle; S-numaraları korunur. |
| K27 | Java 21 + Spring Boot 4.2.0 + Maven çok modüllü; Maven Wrapper (3.9.16), enforcer (Java ≥ 21), `-Xlint:all -Werror`; `.gitattributes` LF (`*.cmd` CRLF). |
| K28 | Değer tipleri `private` yapıcılı `final class` (record değil), içinde `BigDecimal`, ölçek sabit; `HALF_UP`; null reddedilir; operatör yerine `topla`/`cikar`/`kucuktur`…; C#→Java karşılık tablosu KARARLAR'da. |
| K29 | Uç noktalar ince `@RestController` sınıflarında. HTTPS yönlendirmesi yok — VARSAYIM (DOĞRULANMALI), S2. |
| K30 | ~~Thymeleaf~~ → K31. |
| K31 | Arayüz `arayuz/`: React + TypeScript + Tailwind (Vite), veriyi Spring Boot api'den (`/api`) alır. `npm run gelistir` ikisini birden başlatır. |
| K32 | Arayüzde iş hesabı yok; hesaplanmış her sayı api → cekirdek'ten. Model adları Türkçe (İngilizce eşleme belgede); `AdvanceDeduction` → `Avans` + `KesintiParametresi`. |
| K33 | ~~Kayıtlar bellekte~~ → K43 (seçim `api/.../ortak/Yapilandirma`). Kayıt yapan uç nokta `IslemOzeti` döner, İşlem Günlüğü'ne yazar. Hata `{kod, mesaj, alan}`: iş kuralı 422, okunamayan istek 400. |
| K34 | `KimlikNo` (`TcKimlikNo` kontrol haneli / `VergiNo`), `Iban` (mod-97), `Telefon` (cep); `ayristir` → `IsKuraliIhlali`; api dışarıya maskeli verir. |
| K35 | Net iki aşamalı: `KantarFisi` (brüt, dara, tartım neti) → kalitede ayrı kayıt (kesin net). Fiş `durumGecmisi` tutar; yalnızca sonraki duruma (`FisDurumGecisi`). Otomatik net = api önizlemesi. |
| K36 | `KaliteAnalizi` (fiş başına bir, tek sınıf); sınıf listesi parametre (`KaliteSinifi` kod/ad/aktif); fiyat çarpanı ve sınıf firesi modelde yok, ekranda AÇIK. Yeni durum `KALITE_BELIRLENDI`. |
| K37 | `GunlukFiyat` (gün + sınıf, günde tek); `FiyatBelirlemeKurali` (teslim günü, sınıfın fiyatı; yoksa hesap yok); `FisFiyati` ayrı kayıt (tutar bir kez yuvarlanır, sonra sabit); fiyatlandırma fiş başına düğmeyle → `FIYATLANDI`. |
| K38 | Avans yalnızca nakit TL (`AvansKaydi`, açık toplam `AvansDurumu`); kesinti oranları `KesintiParametresiGirisi` (aynı tür çakışamaz, eski kayıt "Bitir" ile kapatılır); `KesintiHesaplayici` (brüt üzerinden, tür başına bir kez, ödeme günü oranı). |
| K39 | Ödeme: `OdemeHesaplayici` (K16 zinciri, avans en eskisinden, net ≥ 0); `UreticiOdemesi` ("Fiyatlandı" fişlerin hepsi, bugün; önizle/kaydet) → fişler `ODEMEYE_HAZIR`; ödemenin tek durumu "hesaplandı", onay/iptal AÇIK (S20, S28). |
| K40 | Depo girişi kalite analizi kaydedilince (`KaliteSiniflandirma`): kesin net + sınıf, tarih = teslim günü; `StokHesaplayici` (sınıfa göre, tarihteki stok, kantarda bekleyen); çıkış ve depo firesi AÇIK (S12, S17). |
| K41 | Raporlar: üretici hesap dökümü, günlük alım özeti, dönemsel kesinti özeti (saf hesaplayıcılar, `RaporHazirlama`, yazma yok); kayıt kendi günüyle döneme girer (S30); "yok" ≠ 0; ekran + yazdırma, CSV/PDF AÇIK. |
| K42 | Belge ekranı (`KayitSayfasi`): `docs/*.md` Vite ile okunur (kopya yok), `react-markdown` + `remark-gfm`; etiketler rozet, `#s30` gibi kısa adresler. |
| K43 | Veri katmanı SQLite + açık SQL (`JdbcClient`), JPA yok; sütunlar tam sayı (kuruş/gram/baz puan/kuruş-kg) değer tiplerinin dönüşümleriyle; `sema.sql`; `ICalismaBirimi` tek işlem; `kimlik_sayaci`. |
| K44 | Fiş durum geçişleri açık tablo (`FisDurumGecisi`); iş soruları `FisDurumu`'nda (`kantardaBekliyor`, `fiyatBekliyor`); sıraya (`ordinal`/`compareTo`) dayanan karar yok; bekçi test eksik satırı yakalar. |
| K45 | API'nin bugünkü hâli `docs/API_SOZLESMESI.md` (resmî sözleşme değil, K3); `ApiSozlesmesiTest` uç noktaları ve hata kodlarını belgeyle eşit tutar; üç ölçülmüş tutarsızlık belgede. |
| K47 | Üretici güncelleme (Gİ-02): kimlik no sabit; IBAN `null` değişmez / `""` silinir; eski değer yalnızca işlem özetinde; `PUT /api/ureticiler/{id}`. |
| K48 | Mimari stil: modüler monolit, içi hexagonal; mikroservis/olay güdümlü seçilmedi. ADR-001…006 biçimi KARARLAR'da. |
| K46 | Hata gövdesi her yerde `{kod, mesaj, alan}`: parametre hatası 400 `GECERSIZ_ISTEK`; detayda olmayan kayıt 404 + kod (S31); tek üretici hesabı olmayan üreticide 422, liste süzgeci boş liste. |
| K49 | Saat başlangıcı ayarlanabilir: `siirtfistik.saat-baslangici` (boşsa gerçek saat; doluysa o andan akar); testler "bugünü" uygulamanın saatinden okur. |
| K50 | Bağımsız kara kutu paketi `dogrulama/` (Node, yalnız HTTP, belgelerden türetilmiş, kendi kâhini; `npm run dogrula`, `HEDEF_ADRES`). Bulduğu hatalar düzeltildi: işlemler `BEGIN IMMEDIATE`; TASLAK VERİ web sunucusundan önce (`TaslakVeriYukleyici`); beklenmeyen hata 500 `BEKLENMEYEN_HATA`. |
| K51 | Ara teslim eksiksiz: `mermaid` çizimleri (tam ekran); `docs/openapi.json` API Sözleşmesi belgesinden üretilir, üç bekçi (`ApiSozlesmesiTest`, `--denetle`, paket her isteği ona göre denetler); giriş sayfası `ARA_TESLIM.md`. |
| K52 | Görsel kimlik: fıstık teması tek yerde (`arayuz/src/index.css`: renkler, Inter, `kart`/`dugme-ana`/`sayfa-basligi`); gruplu kenar çubuğu ve simgeler (`Gorsel.tsx`); Pano'nun sayıları yalnızca API'den. |
| K53 | Dağıtım: arayüz jar'ın içinde, tek adres (`ArayuzSunucusu`); `npm run paketle` → gömülü Java'lı `dagitim/SiirtFistik.exe` + zip (port 8765, tarayıcıyı açar, `TarayiciAcici`); bulut için `Dockerfile` (denenmedi). Rehber `docs/CALISTIRMA_VE_DAGITIM.md`. |
| K54 | Giriş ve yetki: 5 rol, `YetkiKurali` tablosu (S22), `ParolaOzeti` (PBKDF2), çerezli oturum `/api/oturum`, `@Yetki` + `YetkiDenetimi` (401/403); `siirtfistik.yetki-denetimi` varsayılan kapalı, pakette açık (S35); arayüzde giriş ekranı. |
| K55 | Kullanıcı yönetimi (`KullaniciYonetimi`: ekle, rol/aktiflik, parola; silme yok; son yönetici korunur; S22), `@Yetki(herZaman)`; kalıcı İşlem Günlüğü (`islem_kaydi`, `?yapan`/`?model`; S36); giriş denemesi sınırı 429; arayüzde Kullanıcılar, İşlem Günlüğü, Hesabım. |
| K56 | Yedek (GİO-05): günlük otomatik `yedekler/siirtfistik-YYYY-AA-GG.db` (en yeni 7; S37), Yönetici anlık indirir (`VACUUM INTO`, `SqliteYedekleme`), `/api/yedekler` her zaman denetlenir; geri yükleme uygulama kapalıyken dosya değiştirerek. |
| K57 | Raporlar CSV indirilir (`arayuz/src/csv.ts`, hesap yok): `;` ayırıcı, ondalık virgül, UTF-8 BOM, "yok" boş hücre, formül enjeksiyonu koruması; PDF AÇIK (S13). |
| K58 | Proje raporu uygulamadan ayrı: `rapor/rapor.html` → `npm run rapor` → `rapor/Siirt_Fistigi_Proje_Raporu.pdf` (Chrome/Edge headless); docs'u özetler (K25), ekleri (kriterler, belirsizlikler, uç noktalar) docs'tan, kod parçalarını (bölüm 12) kaynak dosyalardan her üretimde okur, Hafta 9 kontrol listesi sırasıyla; kapsam diyagramı elle SVG, ER `sema.sql`'den. |

Bekleyen VARSAYIMlar ve koddaki tek yerleri: [docs/KARARLAR.md](docs/KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)

## Sözlük

| Terim | Anlamı |
|-------|--------|
| depo | Fıstığın saklandığı ambar (depo stoku). Yazılım anlamında **kullanılmaz**. |
| kayitlar | Veri erişimi. Arayüzler `I...Kayitlari` (örn. `IKantarFisiKayitlari`), `...Deposu` değil. |
| calisma birimi | `ICalismaBirimi` (`tekIslemde`): bir iş akışındaki tüm değişiklikleri tek işlemde kaydeder; hata olursa hepsi geri alınır. |
| fis | Kantar fişi: bir teslimatın tartım kaydı. |
| avans | Üreticiye teslimattan önce verilen, ödemeden mahsup edilen para. |
| mahsup | Avansın ödemeden düşülmesi. |
| dara | Çuval/kap ağırlığı; brüt kg'den düşülür. |
| dusum | **Ağırlıktan** (kg) düşülen: dara, nem, yabancı madde/fire. `Agirlik` üzerinde. |
| kesinti | **Paradan** (TL) düşülen: stopaj, borsa tescil vb. `Para` üzerinde. |
| fire | Üreticiden düşülen yabancı madde (taş, dal, boş kabuk) — VARSAYIM (DOĞRULANMALI), S17. Depoda oluşan kayıp **depo firesi** diye ayrı anılır. |

## Proje yapısı

Bağımlılık yönü: `arayuz ──HTTP──▶ api → veri → cekirdek` (cekirdek hiçbir
modülü ve hiçbir çatıyı tanımaz). Java paketleri `siirtfistik.<modul>`.

- `cekirdek` — `degerler/` (`Para`/`Agirlik`/`Oran`/`BirimFiyat`/`KimlikNo`/`Iban`/`Telefon`), `model/` (alan modelleri, hesap yok; bkz. `docs/VERI_MODELI.md`), `kurallar/` (`IsKuraliIhlali`, `FisDurumGecisi`, `FiyatBelirlemeKurali`, `YetkiKurali` + `YetkiliIslem`), `hesaplayicilar/` (`NetAgirlikHesaplayici`, `KesintiHesaplayici`, `OdemeHesaplayici`, `StokHesaplayici`, rapor: `Donem`, `GunlukAlimHesaplayici`, `KesintiOzetiHesaplayici`, `UreticiDokumuHesaplayici`), `isakislari/` (`UreticiKaydi`, `KantarTartimi`, `KaliteSiniflandirma`, `FiyatGirisi`, `FisFiyatlandirma`, `AvansKaydi`, `AvansDurumu`, `KesintiParametresiGirisi`, `UreticiOdemesi`, `RaporHazirlama`, `OturumAcma`, `KullaniciYonetimi`), `kayitlar/` (`I...Kayitlari` arayüzleri)
- `veri` — `sqlite/` (`Sqlite...Kayitlari` ×12 (`SqliteKullaniciKayitlari`, `SqliteIslemKaydiKayitlari` dahil), `SqliteVeritabani` bağlantı + şema, `SqliteYedekleme` (K56), `SqliteCalismaBirimi`, `SqliteZaman`, `KimlikSayaci`; şema `resources/siirtfistik/veri/sema.sql`; K43)
- `api` — Spring Boot uygulaması (`ApiUygulamasi`); `ortak/` (yapılandırma ve veritabanı yeri, `ArayuzSunucusu` (paketlenmiş arayüzü verir) ve `TarayiciAcici` (paket kipi), K53, hata yanıtı, işlem özeti/günlüğü, `TaslakVeriKarari`: örnekler yalnızca boş veritabanına; `TaslakVeriYukleyici`: beş `ITaslakVeri`'yi web sunucusundan önce, K50; `Yedekleme` + `YedekController`: günlük yedek ve indirme, K56), `oturum/` (K54, K55: `OturumController`, `KullaniciController`, `Oturumlar`, `GirisDenemeleri`, `YetkiDenetimi`, `@Yetki`, `TaslakKullanicilar`), modül başına paket (`uretici/`, `kantar/`, `kalite/`, `fiyat/`, `avanskesinti/`, `odeme/`, `depo/`, `rapor/`: controller, istek/yanıt DTO'ları, TASLAK veri)
- `arayuz/` — React + TypeScript + Tailwind (Maven modülü değil): `src/moduller.ts` (sekme listesi), `src/tipler.ts` (model tipleri), `src/api.ts` (API çağrıları, hata biçimi), `src/oturum.tsx` (oturum bağlamı: kim girdi, yetkiler API'den; K54), `src/bicim.ts` (sayı/zaman gösterimi, hesap yok), `src/csv.ts` (raporların CSV'si, K57), `src/index.css` (tema, K52), `src/bilesenler/` (`Yerlesim`, `Gorsel` (logo, simgeler, API göstergesi), `Etiket`, `FormAlani`, `IslemOzetiPaneli`, `FisDurumAkisi`, `MermaidCizim`, `YetkiliAlan` (rolün yapamadığı form kilitli)), `src/sayfalar/` (`GirisSayfasi` (örnek hesap kartları), `UreticiSayfasi`, `KantarSayfasi`, `KaliteSayfasi`, `FiyatSayfasi`, `AvansKesintiSayfasi`, `OdemeSayfasi`, `DepoSayfasi`, `RaporSayfasi`, `KayitSayfasi` (docs/*.md gösterimi, K42) …)
- `docs/` — gereksinim belgeleri (tek kaynak, K25); giriş kapısı `ARA_TESLIM.md` (Hafta 9 kontrol listesi, haftalara göre karşılıklar, puanlama, komutlar); `API_SOZLESMESI.md` (48 uç nokta, 35 iş kuralı + 7 ortak hata kodu; K45, K54, K55, K56) ve ondan üretilen makinece okunabilir `openapi.json` (OpenAPI 3.1; `npm run openapi`, elle düzenlenmez) ve `SAVUNMA_REHBERI.md` (kural haritası, değişiklik provaları, komut kartı), `SAVUNMA_SORU_BANKASI.md` (örnek cevaplı 20 savunma sorusu), `PROMPT_KAYDI.md` (yapay zekâ asistanına verilen 131 istem: zaman çizelgesi, yönlendirici istemlerin metni, ne ürettikleri, "sen cevapla" yetki devrinin VARSAYIM kuralı). Ders teslim parçaları (Hafta 4–9): `BELIRSIZLIK_KAYDI.md` (S1–S37), `KAPSAM_VE_SENARYOLAR.md` (kapsam diyagramı, kullanım ve kalite senaryoları), `KABUL_KRITERLERI.md` (Verilen/Olduğunda/O zaman + test; kara kutu doğrulama paketi), `DURUM_VE_SOZLESMELER.md` (fiş durum makinesi, geçiş tablosu, ön/son koşul, değişmezler), `MIMARI.md` (stil, modül + gizlediği karar, C4, ISO 25010, ödünleşim, Hyrum), `KARARLAR.md` içinde ADR-001…006
- `dogrulama/` — bağımsız kara kutu doğrulama paketi (K50; README içinde): `kahin.mjs` (bağımsız hesap), `istemci.mjs` (HTTP), `00_kahin` … `10_oturum.test.mjs`; Java'ya ve koda bakmaz, kendi verisini kurar
- `araclar/api-baslat.mjs` — `npm run gelistir` için api başlatıcı
- `araclar/paketle.mjs` — `npm run paketle`: arayüz + Java → `dagitim/` (`SiirtFistik.exe` gömülü Java'lı, `SiirtFistik-Windows.zip`, `SiirtFistik.jar`; K53); simge `araclar/paket/siirtfistik.ico`
- `Dockerfile` — bulut için kap (K53; denenmedi)
- `araclar/openapi-uret.mjs` — API Sözleşmesi belgesinden `docs/openapi.json` (`--denetle`: güncel mi)
- `README.md` — repoyu ilk açan için giriş: nereden başlanır, çalıştırma, doğrulama komutları
- `rapor/` — hocaya verilecek proje raporu (K58): `rapor.html` kaynak, `gorseller/` ekran görüntüleri, `Siirt_Fistigi_Proje_Raporu.pdf` çıktı; `araclar/rapor-pdf.mjs` üretir, `araclar/rapor-ekler.mjs` ekleri docs'tan, kod parçalarını kaynak dosyalardan doldurur
- `araclar/dogrula.mjs` — `npm run dogrula`: sunucuyu geçici veritabanıyla açıp `dogrulama/`'yı çalıştırır (ya da `HEDEF_ADRES`'e yöneltir)
- `araclar/kural_bozma_taramasi.py` — kuralları tek tek bozup testlerin yakaladığını ölçer (66 bozma: çekirdek, API, veri, şema; 65 yakalanır, 1 bilinçli; `kara-kutu` kipi yalnız HTTP testleriyle: 48 yakalanır, 17 dışarıdan görülemez; SAVUNMA_REHBERI §3; `dis-paket` kipi: bozuk jar + gerçek sunucu + yalnız `dogrulama/`: 48 / 48)
- Testler her modülün `src/test/java` klasöründe (`ParaTest`, `AgirlikTest` …); `KayitlarSozlesmeTest` kayıt sınıflarının sözleşmesi (SQLite); `KaliciVeritabaniTest` kapat-aç kalıcılığı; `ApiSozlesmesiTest` API belgesi ile kodun eşitliği; `KaraKutuKabulTest` kabul kriterlerini, `KaraKutuSinirTest` sınır değerlerini yalnızca HTTP üzerinden sınar; `ZamanaBagliKabulTest` tarihe bağlı kuralları ileri alınabilen test saatiyle (`AyarlanabilirSaat`, K7) sınar; `EszamanliIstekTest` gerçek sunucu + dosya veritabanıyla aynı anda gelen istekleri (K50)

Komutlar (kökte, Maven kurulu olmasa da çalışır):
- `.\mvnw.cmd verify` — tüm modülleri derler, tüm testleri çalıştırır
- `.\mvnw.cmd -pl cekirdek test` — yalnızca cekirdek testleri
- `npm install` (ilk kez), sonra `npm run gelistir` — api (8080) + arayüz (http://localhost:5173); veriler proje kökündeki `siirtfistik.db`'de (silinirse TASLAK VERİ ile yeniden başlar)
- `npm run derle` — arayüzü tip kontrolüyle derler
- `npm run dogrula` — önce `openapi.json` belgeyle aynı mı, sonra bağımsız kara kutu paketi; her istek ve hata kodu `openapi.json`'a karşı denetlenir (önce `.\mvnw.cmd install -DskipTests`); başka sunucu için `$env:HEDEF_ADRES="http://…"`, başka sözleşme için `$env:SOZLESME="…json"`
- `npm run openapi` — `docs/API_SOZLESMESI.md`'den `docs/openapi.json` üretir
- `npm run paketle` — başka bilgisayarda çalışacak uygulama: `dagitim/SiirtFistik-Windows.zip` (Java gerektirmez; `SiirtFistik.exe` → http://localhost:8765); ayrıntı `docs/CALISTIRMA_VE_DAGITIM.md`
- `npm run ornek-veri` — sunum için ekranları kurgusal kayıtlarla doldurur (gerçek iş akışlarıyla, HTTP; tekrar çalıştırılabilir; `.exe` için `$env:HEDEF_ADRES="http://localhost:8765"`)
- `npm run rapor` — proje raporunun PDF'ini yeniden üretir (`rapor/Siirt_Fistigi_Proje_Raporu.pdf`; Chrome ya da Edge gerekir)
- `npm run slayt` — hocaya yansıtılan 15 slayt; kaynak `rapor/Siirt_Fistigi_Slaytlar.pptx` (PowerPoint'te düzenlenir) → aynı adlı PDF (PowerPoint gerekir)
- `npm run sunum` — sunumun yansıtılmayan çalışma notu, slayt numaralarına bağlı (`rapor/sunum.html` → `rapor/Siirt_Fistigi_Sunum_Notu.pdf`: zaman planı, konuşma metni, ezber sayıları, demo adımları, olası sorular)
- `npm run test:arayuz` — arayüzün saf fonksiyon testleri (`arayuz/test/`: arama Gİ-03, gösterim biçimi, CSV; Node test aracı, ek paket yok)

## Teknoloji

- Java 21 (Temurin), Maven 3.9.16 (Maven Wrapper ile sabit)
- Spring Boot 4.2.0 (Spring MVC)
- Node.js 26 LTS; Vite 8, React 19, TypeScript 7, Tailwind CSS 4, React Router 8, react-markdown + remark-gfm, mermaid, lucide-react, Inter (`@fontsource-variable/inter`)
- SQLite (sqlite-jdbc) + Spring JDBC `JdbcClient`, açık SQL (K43)
- JUnit 5 (`@ParameterizedTest`), Spring Boot Test (MockMvc)
