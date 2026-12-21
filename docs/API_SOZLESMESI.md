# API Sözleşmesi (bugünkü hâl)

> **Bu belge resmî arayüz sözleşmesi değildir.** Resmî sözleşme henüz
> verilmedi ([K3](KARARLAR.md#k3)). Burada bizim API'mizin **bugün ne yaptığı**
> yazılıdır ([K45](KARARLAR.md#k45)). Resmî sözleşme gelince bu belgeyle yan
> yana konup farklar listelenecek.
>
> Belge kodla birlikte tutulur: `ApiSozlesmesiTest` (api modülü) kayıtlı her
> uç noktanın ve her hata kodunun burada yazılı olduğunu, burada yazılı olanın
> da kodda bulunduğunu denetler. Tablo satırlarının biçimi o test için
> önemlidir; satır eklerken mevcut satırları örnek alın.
>
> **Makinece okunabilir hâli: `docs/openapi.json`** (OpenAPI 3.1; Hafta 9).
> Bu belgeden üretilir, elle düzenlenmez: belge değişince `npm run openapi`.
> İçinde her uç noktanın parametreleri, başarı kodu, yanıt tipi ve hangi
> durum kodunda hangi hata kodlarının gelebileceği (`x-hata-kodlari`) vardır.
> İki bekçisi var: `ApiSozlesmesiTest` (uç noktalar ve hata kodları kodla
> aynı mı) ve `npm run dogrula` (belgeyle aynı mı; sonra bağımsız doğrulama
> paketi her isteği ve her hata kodunu bu dosyaya karşı denetler, K50).
> Uygulamada bu sayfanın üstündeki "openapi.json indir" düğmesiyle alınır.

İçindekiler:

1. [Ortak kurallar](#1-ortak-kurallar)
2. [Uç noktalar](#2-uç-noktalar)
3. [Yanıt tipleri](#3-yanıt-tipleri)
4. [Hata kodları](#4-hata-kodları)
5. [Bilinen tutarsızlıklar](#5-bilinen-tutarsızlıklar)

---

## 1. Ortak kurallar

**Adres ve biçim.** Tüm uç noktalar `/api` ile başlar. İstek ve yanıt
gövdeleri JSON'dur (UTF-8). Geliştirmede adres `http://localhost:8080`;
arayüz aynı adrese Vite üzerinden gider ([K31](KARARLAR.md#k31)).

**İstekte sayılar metin olarak gönderilir** (`"1250,500"`), JSON sayısı olarak
değil. Böylece kayan nokta hatası gövdeye hiç girmez ([K1](KARARLAR.md#k1)).

| Değer | Örnek | Kural | Kaynak |
|---|---|---|---|
| Ağırlık (kg) | `"1250,500"` ya da `"1250.5"` | En fazla 3 ondalık (gram) | [K21](KARARLAR.md#k21) |
| Oran (%) | `"12,50"` | 0–100, en fazla 2 ondalık | [K21](KARARLAR.md#k21) |
| Birim fiyat (TL/kg) | `"285,50"` | Sıfırdan büyük, en fazla 2 ondalık | [K21](KARARLAR.md#k21) |
| Para (TL) | `"4000,50"` | En fazla 2 ondalık | [K20](KARARLAR.md#k20) |
| Tarih | `"2026-12-18"` | `YYYY-AA-GG` | — |

- Ondalık ayırıcı olarak hem `,` hem `.` kabul edilir. **Binlik ayırıcı kabul
  edilmez:** `"1.250,5"` reddedilir. VARSAYIM (DOĞRULANMALI),
  [S1](BELIRSIZLIK_KAYDI.md#s1).
- Kuralı çiğneyen ya da sayı olmayan değer **400** `GECERSIZ_ISTEK` döner ve
  `alan` o alanın adıdır.

**Yanıtta sayılar da metindir** ve ayırıcı her zaman noktadır, binlik ayırıcı
yoktur:

- ağırlık 3 ondalık: `"1055.555"`
- para 2 ondalık: `"1000.00"`
- oran 2 ondalık: `"12.50"`
- birim fiyat 2 ondalık: `"285.50"`

Biçimlendirme ("1.055,555 kg") arayüzün işidir ([K32](KARARLAR.md#k32)).

**Zaman** Türkiye saatiyle, saat dilimi eki olmadan ISO biçimindedir:
`"2026-12-18T15:14:01"`. Saniye sıfırsa yazılmaz: `"2026-09-10T09:00"`
(Java `LocalDateTime` biçimi). Tartım zamanı saniyeye kırpılır. VARSAYIM
(DOĞRULANMALI), [S16](BELIRSIZLIK_KAYDI.md#s16).

**Kişisel veri maskelidir.** Kimlik no `"100******46"`, IBAN
`"TR46 **** 1001"` biçiminde döner; tam değer API'den hiç çıkmaz
([K34](KARARLAR.md#k34)).

**Kayıt yapan uç noktalar:**

- Başarıda **201** döner (kesinti bitirme ve üretici güncelleme **200**).
- Yanıtta kaydın kendisinin yanında `islem` (İşlem Özeti) bulunur.
- Aynı özet İşlem Günlüğü'ne (`GET /api/islemler`) yazılır
  ([K33](KARARLAR.md#k33)).
- Önizleme uç noktaları hiçbir şey kaydetmez ve **200** döner.

**Hata yanıtı:** `{"kod": "...", "mesaj": "...", "alan": "..." | null}`.

| Durum | Ne zaman | `kod` |
|---|---|---|
| 422 | İstek okundu, veri bir iş kuralına uymuyor | Bölüm 4'teki kodlardan biri |
| 400 | Gövde okunamadı, bir alan eksik/biçimsiz, ya da sorgu/yol parametresi eksik veya sayı değil (`alan` = parametre adı) | `GECERSIZ_ISTEK` |
| 409 | Veritabanı kısıtı ihlali (aynı kayıt aynı anda iki kez yazılmak istendi); iş kuralları önce denetlediği için normalde görülmez; hiçbir şey yazılmaz; `alan: null` ([S32](BELIRSIZLIK_KAYDI.md#s32)) | `KAYIT_CAKISMASI` |
| 404 | Adresteki numarayla kayıt yok (yalnızca detay ve güncelleme uç noktaları); `alan: null` | `URETICI_BULUNAMADI`, `FIS_BULUNAMADI`, `KULLANICI_BULUNAMADI`, `YEDEK_BULUNAMADI` ([S31](BELIRSIZLIK_KAYDI.md#s31)) |
| 500 | Beklenmeyen hata (yazılım hatası ya da veritabanı 5 saniye içinde yanıt vermedi); ayrıntı yalnızca sunucu günlüğünde; işlem içindeki yazmalar geri alınır; `alan: null` ([K50](KARARLAR.md#k50)) | `BEKLENMEYEN_HATA` |

**Oturum ve yetki** ([K54](KARARLAR.md#k54)). Giriş `POST /api/oturum` ile
yapılır; oturum anahtarı `SIIRTFISTIK_OTURUM` adlı `HttpOnly`,
`SameSite=Strict` çerezdedir (12 saat). Yetki denetimi bir ayardır:
`siirtfistik.yetki-denetimi` — **varsayılan kapalı**, paketlenmiş uygulamada
açık ([K53](KARARLAR.md#k53)). VARSAYIM (DOĞRULANMALI),
[S35](BELIRSIZLIK_KAYDI.md#s35): gizli testlerin oturum açıp açmayacağı
bilinmiyor; kapalıyken API eskisi gibi oturumsuz çağrılır.

| Durum | Ne zaman (yalnızca denetim açıkken) | `kod` |
|---|---|---|
| 401 | Oturum yok ya da süresi dolmuş (`/api/durum` ve `/api/oturum...` hariç her uç nokta) | `OTURUM_GEREKLI` |
| 403 | Rol bu kayıt işlemini yapamaz; okuma (GET) giriş yapan herkese açık | `YETKI_YOK` |
| 401 | `POST /api/oturum`: kullanıcı adı ya da parola yanlış (denetim kapalıyken de); `alan: "parola"` | `GIRIS_BASARISIZ` |
| 429 | `POST /api/oturum`: aynı kullanıcı adına üst üste 5 yanlış parola → 5 dakika bekleme (denetim kapalıyken de; [K55](KARARLAR.md#k55)); `alan: "kullaniciAdi"` | `COK_FAZLA_DENEME` |

**Her zaman denetlenen uç noktalar** ([K55](KARARLAR.md#k55), [K56](KARARLAR.md#k56)): kullanıcı
yönetimi (`/api/kullanicilar...`, okuma dahil), yedekler (`/api/yedekler...`)
ve kişinin kendi parolasını değiştirmesi (`POST /api/oturum/parola`) ayar
kapalıyken de oturum ister (401 `OTURUM_GEREKLI`); kullanıcı yönetimi ve
yedekler ayrıca Yönetici ister (403 `YETKI_YOK`). Bunlar yeni uç noktalardır; eski uç noktaların davranışı
değişmez.

Hangi kayıt uç noktasının hangi işlem olduğu (kodda `@Yetki`) ve işlemi
yapabilen roller (cekirdek `YetkiKurali`, VARSAYIM (DOĞRULANMALI),
[S22](BELIRSIZLIK_KAYDI.md#s22)):

| İşlem | Uç noktalar (GET dışı) | Yapabilen roller |
|---|---|---|
| Üretici ekleme ve güncelleme | `/api/ureticiler`, `/api/ureticiler/{id}` | Kantar görevlisi, Muhasebe, Yönetici |
| Kantar tartımı | `/api/kantar-fisleri`, `.../onizleme` | Kantar görevlisi, Yönetici |
| Kalite analizi | `/api/kalite-analizleri`, `.../onizleme` | Kalite kontrolcü, Yönetici |
| Günlük fiyat girişi | `/api/gunluk-fiyatlar` | Muhasebe, Yönetici |
| Fiş fiyatlandırma | `/api/fis-fiyatlari` | Muhasebe, Yönetici |
| Avans verme | `/api/avanslar` | Muhasebe, Yönetici |
| Kesinti oranları | `/api/parametreler/kesintiler`, `.../{id}/bitir`, `/api/kesintiler/onizleme` | Muhasebe, Yönetici |
| Ödeme kaydı | `/api/odemeler` | Muhasebe, Yönetici |
| Kullanıcı yönetimi | `/api/kullanicilar` (GET dahil), `/api/kullanicilar/{kullaniciAdi}`, `.../parola` | Yönetici |
| Veritabanı yedeği | `/api/yedekler` (hepsi GET) | Yönetici |

Depo sorumlusu yalnızca okur. Kayıt yapan her yanıtın `islem.yapan` alanı
işlemi yapan kullanıcının adıdır (oturumsuz istekte `null`).

**Olmayan üretici: liste süzgeci mi, hesap mı?** ([K46](KARARLAR.md#k46))
`?ureticiId=` ile süzülen listeler ("bu üreticinin fişleri") olmayan üretici
için boş liste döner. Tek bir üretici için hesap yapan uç noktalar
(`avans-durumu`, `hesap-ozeti`, `odemeler/onizleme`, `odemeler/bekleyen-fisler`)
`URETICI_BULUNAMADI` (422) döner: "yok" ≠ 0.

`alan` mesajın ekranda hangi form alanının altında gösterileceğidir; bir
alana ait olmayan hatalarda `null` gelir. Bir istekte birden çok kural
çiğnenmişse **yalnızca ilki** bildirilir ([K22](KARARLAR.md#k22),
[S1](BELIRSIZLIK_KAYDI.md#s1)).

---

## 2. Uç noktalar

Sütunlar: **İstek** (gövde alanları ya da `?sorgu` parametreleri; `?` ile
bitenler isteğe bağlı), **Yanıt** (Bölüm 3'teki tip), **Hatalar** (422
kodları; 400 her uç noktada olabilir).

### Genel

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/durum` | — | `{"durum": "calisiyor"}` | — | — |
| GET | `/api/islemler` | `?yapan?`, `?model?`, `?enFazla?` (1–5000, varsayılan 500) | `IslemOzeti[]`, en yeni başta; kalıcı (uygulama kapanıp açılınca da durur); `enFazla` sayı değilse ya da aralık dışındaysa 400 | — | [K33](KARARLAR.md#k33), [K55](KARARLAR.md#k55) |

### Oturum

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/oturum` | — | `OturumYaniti`; giriş yoksa `kullanici: null` | — | [K54](KARARLAR.md#k54) |
| POST | `/api/oturum` | `kullaniciAdi`, `parola` | 200 `OturumYaniti` + `Set-Cookie`; yanlışsa 401 `GIRIS_BASARISIZ` | — | [K54](KARARLAR.md#k54), [S22](BELIRSIZLIK_KAYDI.md#s22) |
| DELETE | `/api/oturum` | — | 200 `OturumYaniti` (`kullanici: null`), çerez silinir | — | [K54](KARARLAR.md#k54) |
| GET | `/api/oturum/ornek-hesaplar` | — | `[{kullaniciAdi, adSoyad, rol, rolAdi}]`: parolası hâlâ kullanıcı adıyla aynı olan aktif TASLAK hesaplar; parola dönmez | — | [K54](KARARLAR.md#k54) |
| POST | `/api/oturum/parola` | `eskiParola`, `parola` | 200 `{islem}` (`islem.islem = "PAROLA_DEGISTI"`); kişinin öteki oturumları kapanır; oturum yoksa 401 `OTURUM_GEREKLI` | `PAROLA_YANLIS`, `PAROLA_ZAYIF` | [K55](KARARLAR.md#k55) |

### Kullanıcılar

Hepsi oturum ve Yönetici ister (ayar kapalıyken de). Parola hiçbir yanıtta
ve işlem özetinde yer almaz; kullanıcıların sayı kimliği olmadığı için
`islem.kayitId = 0`, kim olduğu `islem.alanlar`'daki `kullaniciAdi`'ndadır.

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/kullanicilar` | — | `KullaniciBilgisi[]`, eklenme sırasıyla | — | [K55](KARARLAR.md#k55) |
| POST | `/api/kullanicilar` | `kullaniciAdi`, `adSoyad`, `rol` (`Rol` kodu; bilinmeyen 400), `parola` | 201 `{kullanici: KullaniciBilgisi, islem}` | `KULLANICI_ADI_GECERSIZ`, `KULLANICI_ADI_ZATEN_KAYITLI`, `AD_SOYAD_BOS`, `PAROLA_ZAYIF` | [K55](KARARLAR.md#k55), [S22](BELIRSIZLIK_KAYDI.md#s22) |
| PUT | `/api/kullanicilar/{kullaniciAdi}` | `adSoyad`, `rol`, `aktif` (true/false; eksikse 400) | 200 `{kullanici, islem}`; `islem.alanlar` değişenler (`"eski → yeni"`); pasifleşen kullanıcının oturumu kapanır; yoksa 404 `KULLANICI_BULUNAMADI` | `AD_SOYAD_BOS`, `SON_YONETICI` | [K55](KARARLAR.md#k55) |
| POST | `/api/kullanicilar/{kullaniciAdi}/parola` | `parola` | 200 `{kullanici, islem}` (`PAROLA_SIFIRLANDI`); kullanıcının bütün oturumları kapanır; yoksa 404 `KULLANICI_BULUNAMADI` | `PAROLA_ZAYIF` | [K55](KARARLAR.md#k55) |

### Üretici

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/ureticiler` | — | `UreticiYaniti[]` | — | [K34](KARARLAR.md#k34) |
| GET | `/api/ureticiler/{id}` | — | `UreticiYaniti`; yoksa 404 `URETICI_BULUNAMADI` | — | [K34](KARARLAR.md#k34) |
| POST | `/api/ureticiler` | `adSoyad`, `kimlikNo`, `kayitTuru` (`URETICI` / `TUCCAR` / `ORTAK`), `telefon?`, `koyBolge?`, `iban?` | 201 `{uretici: UreticiYaniti, islem}` | `AD_SOYAD_BOS`, `KIMLIK_NO_GECERSIZ`, `TC_KIMLIK_NO_GECERSIZ`, `KIMLIK_NO_ZATEN_KAYITLI`, `TELEFON_GECERSIZ`, `IBAN_GECERSIZ` | [K34](KARARLAR.md#k34), [S3](BELIRSIZLIK_KAYDI.md#s3), [S21](BELIRSIZLIK_KAYDI.md#s21) |
| PUT | `/api/ureticiler/{id}` | `adSoyad`, `kayitTuru`, `telefon?`, `koyBolge?`, `iban?` — `iban`: gönderilmez/`null` → değişmez, `""` → silinir, dolu → yeni; `kimlikNo` gönderilirse 400 (değiştirilemez) | 200 `{uretici: UreticiYaniti, islem}`; `islem.islem = "GUNCELLENDI"`, `islem.alanlar` yalnızca değişenler (`"eski → yeni"`); yoksa 404 `URETICI_BULUNAMADI` | `AD_SOYAD_BOS`, `TELEFON_GECERSIZ`, `IBAN_GECERSIZ` | [K47](KARARLAR.md#k47), [S3](BELIRSIZLIK_KAYDI.md#s3) |

### Kantar

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/kantar-fisleri` | `?ureticiId?` | `KantarFisiYaniti[]`, en yeni başta | — | [K35](KARARLAR.md#k35) |
| GET | `/api/kantar-fisleri/{id}` | — | `KantarFisiYaniti`; yoksa 404 `FIS_BULUNAMADI` | — | [K35](KARARLAR.md#k35) |
| POST | `/api/kantar-fisleri/onizleme` | `ureticiId?`, `brut?`, `dara?`, `plakaVeyaPartiNo?` | `{tartimNeti, bugunkuTartimSayisi}`; brüt ve dara boşsa `tartimNeti: null` | `BRUT_SIFIR_VEYA_EKSI`, `DARA_EKSI`, `DARA_BRUTTEN_BUYUK_VEYA_ESIT` | [K35](KARARLAR.md#k35), [S15](BELIRSIZLIK_KAYDI.md#s15) |
| POST | `/api/kantar-fisleri` | `ureticiId`, `brut`, `dara`, `plakaVeyaPartiNo?` | 201 `{fis: KantarFisiYaniti, ayniGunOncekiTartimSayisi, islem}` | `URETICI_BULUNAMADI`, `BRUT_SIFIR_VEYA_EKSI`, `DARA_EKSI`, `DARA_BRUTTEN_BUYUK_VEYA_ESIT` | [K35](KARARLAR.md#k35), [S16](BELIRSIZLIK_KAYDI.md#s16), [S24](BELIRSIZLIK_KAYDI.md#s24) |

### Kalite

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/parametreler/kalite-siniflari` | — | `[{kod, ad, aktif, fiyatCarpani, sinifaOzguFire}]`; son ikisi her zaman `"ACIK"` | — | [K36](KARARLAR.md#k36) |
| GET | `/api/kalite-analizleri` | `?fisId?` | `KaliteAnaliziYaniti[]` | — | [K36](KARARLAR.md#k36) |
| POST | `/api/kalite-analizleri/onizleme` | `fisId`, `kaliteSinifiKodu`, `nemOrani`, `yabanciMaddeOrani` | `{tartimNeti, nemDusumu, yabanciMaddeDusumu, net}` | `FIS_BULUNAMADI`, `FIS_KALITE_BEKLEMIYOR`, `KALITE_SINIFI_BULUNAMADI`, `NET_AGIRLIK_SIFIR_VEYA_EKSI` | [K36](KARARLAR.md#k36), [S4](BELIRSIZLIK_KAYDI.md#s4) |
| POST | `/api/kalite-analizleri` | önizlemeyle aynı | 201 `{analiz: KaliteAnaliziYaniti, fisDurumu, islem}`; depo girişi de oluşur | önizlemeyle aynı | [K36](KARARLAR.md#k36), [K40](KARARLAR.md#k40) |

### Fiyat

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/gunluk-fiyatlar` | `?tarih?` | `[{tarih, kaliteSinifiKodu, birimFiyat}]` | — | [K37](KARARLAR.md#k37) |
| POST | `/api/gunluk-fiyatlar` | `tarih`, `kaliteSinifiKodu`, `birimFiyat` | 201 `{fiyat, islem}` | `FIYAT_ZATEN_GIRILMIS`, `KALITE_SINIFI_BULUNAMADI` | [K37](KARARLAR.md#k37), [S26](BELIRSIZLIK_KAYDI.md#s26) |
| GET | `/api/fis-fiyatlari` | `?fisId?` | `FisFiyatiYaniti[]` | — | [K37](KARARLAR.md#k37) |
| GET | `/api/fis-fiyatlari/bekleyenler` | — | `[{fisId, ureticiId, tartimZamani, fiyatTarihi, onizleme: FisFiyatiYaniti \| null, hata: {kod, mesaj} \| null}]` | — (fiyatı yoksa satırın `hata` alanında) | [K37](KARARLAR.md#k37), [S7](BELIRSIZLIK_KAYDI.md#s7) |
| POST | `/api/fis-fiyatlari` | `fisId` | 201 `{fiyat: FisFiyatiYaniti, fisDurumu, islem}` | `FIS_BULUNAMADI`, `FIS_FIYAT_BEKLEMIYOR`, `FIYAT_BULUNAMADI` | [K37](KARARLAR.md#k37), [S7](BELIRSIZLIK_KAYDI.md#s7) |

### Avans ve kesinti

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/avanslar` | `?ureticiId?` | `[{id, ureticiId, verilisTarihi, tutar}]` | — | [K38](KARARLAR.md#k38) |
| POST | `/api/avanslar` | `ureticiId`, `verilisTarihi`, `tutar` | 201 `{avans, islem}` | `URETICI_BULUNAMADI`, `AVANS_TUTARI_GECERSIZ`, `AVANS_TARIHI_GELECEKTE` | [K38](KARARLAR.md#k38), [S18](BELIRSIZLIK_KAYDI.md#s18), [S27](BELIRSIZLIK_KAYDI.md#s27) |
| GET | `/api/ureticiler/{id}/avans-durumu` | — | `{ureticiId, avansSayisi, acikAvansToplami, mahsupEdilen}` | `URETICI_BULUNAMADI` | [K38](KARARLAR.md#k38) |
| GET | `/api/parametreler/kesintiler` | — | `KesintiParametresiYaniti[]` | — | [K38](KARARLAR.md#k38), [K14](KARARLAR.md#k14) |
| POST | `/api/parametreler/kesintiler` | `tur`, `oran`, `baslangic`, `bitis?` (boş = süresiz) | 201 `{parametre, islem}` | `KESINTI_TURU_BOS`, `KESINTI_TARIHLERI_GECERSIZ`, `KESINTI_TARIH_CAKISMASI` | [K38](KARARLAR.md#k38), [S8](BELIRSIZLIK_KAYDI.md#s8) |
| POST | `/api/parametreler/kesintiler/{id}/bitir` | `bitis` | 200 `{parametre, islem}` (`islem.islem` = `GUNCELLENDI`) | `KESINTI_PARAMETRESI_BULUNAMADI`, `KESINTI_ZATEN_BITMIS`, `KESINTI_TARIHLERI_GECERSIZ` | [K38](KARARLAR.md#k38), [S27](BELIRSIZLIK_KAYDI.md#s27) |
| POST | `/api/kesintiler/onizleme` | `brut`, `tarih` | `{brut, tarih, satirlar: [{tur, oran, tutar}], toplam, kalan}` | `KESINTI_TOPLAMI_BRUTU_ASIYOR` | [K38](KARARLAR.md#k38), [S14](BELIRSIZLIK_KAYDI.md#s14) |

### Ödeme

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/odemeler` | `?ureticiId?` | `OdemeYaniti[]` | — | [K39](KARARLAR.md#k39) |
| GET | `/api/odemeler/onizleme` | `?ureticiId` | `OdemeDokumuYaniti` (kaydetmez) | `URETICI_BULUNAMADI`, `ODENECEK_FIS_YOK`, `KESINTI_TOPLAMI_BRUTU_ASIYOR` | [K39](KARARLAR.md#k39), [K16](KARARLAR.md#k16) |
| GET | `/api/odemeler/bekleyen-fisler` | `?ureticiId` | `[{fisId, tartimZamani, durum, neden}]`: bu ödemeye girmeyen, fiyat bekleyen fişler | `URETICI_BULUNAMADI` | [K39](KARARLAR.md#k39), [K44](KARARLAR.md#k44) |
| POST | `/api/odemeler` | `ureticiId` | 201 `{odeme: OdemeYaniti, islem}`; fişler `ODEMEYE_HAZIR` olur | `URETICI_BULUNAMADI`, `ODENECEK_FIS_YOK`, `KESINTI_TOPLAMI_BRUTU_ASIYOR` | [K39](KARARLAR.md#k39), [S10](BELIRSIZLIK_KAYDI.md#s10), [S20](BELIRSIZLIK_KAYDI.md#s20) |
| GET | `/api/ureticiler/{id}/hesap-ozeti` | — | `{ureticiId, odenecekFisSayisi, bekleyenFisSayisi, acikAvans, netOdeme \| null, aciklama \| null}`; ödenecek fiş yoksa `netOdeme: null` ve nedeni `aciklama`da | `URETICI_BULUNAMADI` | [K39](KARARLAR.md#k39) |

### Depo

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/depo/stok` | `?tarih?` (boşsa bugün; o günün sonundaki stok) | `StokYaniti` | — | [K40](KARARLAR.md#k40), [S12](BELIRSIZLIK_KAYDI.md#s12) |
| GET | `/api/depo/girisler` | `?sinif?`, `?fisId?` | `[{id, tarih, fisId, ureticiId, kaliteSinifiKodu, miktar}]`, en yeni başta | — | [K40](KARARLAR.md#k40) |

### Raporlar

Dönem verilmezse **ayın ilk günü – bugün** kullanılır. VARSAYIM
(DOĞRULANMALI), [S30](BELIRSIZLIK_KAYDI.md#s30). Raporlar hiçbir şey kaydetmez.

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/raporlar/uretici-dokumu` | `?ureticiId`, `?baslangic?`, `?bitis?` | `UreticiDokumuYaniti` | `URETICI_BULUNAMADI`, `RAPOR_TARIHLERI_GECERSIZ` | [K41](KARARLAR.md#k41) |
| GET | `/api/raporlar/gunluk-alim` | `?baslangic?`, `?bitis?` | `{donem, gunler: [{gun, toplam: AlimToplamiYaniti}], toplam}`; teslimatı olmayan gün listede yok | `RAPOR_TARIHLERI_GECERSIZ` | [K41](KARARLAR.md#k41) |
| GET | `/api/raporlar/kesinti-ozeti` | `?baslangic?`, `?bitis?` | `{donem, odemeSayisi, odemeBrutuToplami, turler: [{tur, tutar, odemeSayisi}], kesintiToplami}` | `RAPOR_TARIHLERI_GECERSIZ` | [K41](KARARLAR.md#k41) |

### Yedekler

Hepsi oturum ve Yönetici ister (ayar kapalıyken de; yedekte kişisel veri
var, [S21](BELIRSIZLIK_KAYDI.md#s21)). İndirme bir SQLite dosyasıdır
(`application/vnd.sqlite3`, `Content-Disposition: attachment`); geri yükleme
uygulama kapalıyken dosya değiştirilerek yapılır
([CALISTIRMA_VE_DAGITIM](CALISTIRMA_VE_DAGITIM.md)). Her indirme İşlem
Günlüğü'ne yazılır (`model = "Yedek"`).

| Yöntem | Adres | İstek | Yanıt | Hatalar | Kaynak |
|---|---|---|---|---|---|
| GET | `/api/yedekler` | — | `{otomatik, klasor, saklanan, yedekler: [{ad, boyutBayt, zaman}]}`: günlük otomatik yedekler, en yeni başta; bellek içi veritabanında `otomatik = false`, liste boş | — | [K56](KARARLAR.md#k56), [S37](BELIRSIZLIK_KAYDI.md#s37) |
| GET | `/api/yedekler/simdi` | — | Dosya: şu anki verinin tutarlı kopyası (`siirtfistik-YYYY-AA-GG-SSddss.db`); `islem = "ANLIK_YEDEK_INDIRILDI"` | — | [K56](KARARLAR.md#k56) |
| GET | `/api/yedekler/{ad}` | — | Dosya: adı verilen günlük yedek (`siirtfistik-YYYY-AA-GG.db` biçimi); yoksa ya da ad biçime uymuyorsa 404 `YEDEK_BULUNAMADI` | — | [K56](KARARLAR.md#k56) |

---

## 3. Yanıt tipleri

Tüm alan adları kodla birebir aynıdır (`api/.../*Yaniti`, `*Yanitlari`).

| Tip | Alanlar |
|---|---|
| `IslemOzeti` | `zaman`, `model` (örn. `"Uretici"`), `islem` (`EKLENDI` / `GUNCELLENDI` …), `kayitId`, `alanlar: [{alan, deger}]`, `kurallar: [metin]`, `yapan` (kullanıcı adı \| null; K54) |
| `OturumYaniti` | `kullanici: {kullaniciAdi, adSoyad, rol, rolAdi} \| null`, `yetkiler: [işlem kodu]`, `islemler: [{kod, ad, roller: [rol adı]}]` (YetkiKurali tablosu), `denetim` (yetki denetimi açık mı) |
| `KullaniciBilgisi` | `kullaniciAdi`, `adSoyad`, `rol` (`KANTAR_GOREVLISI` / `KALITE_KONTROLCU` / `MUHASEBE` / `DEPO_SORUMLUSU` / `YONETICI`), `rolAdi`, `aktif` (K55) |
| `UreticiYaniti` | `id`, `adSoyad`, `kimlikTuru` (`TC` / `VKN`), `kimlikNoMaskeli`, `kayitTuru`, `telefon`, `koyBolge`, `ibanMaskeli` |
| `KantarFisiYaniti` | `id`, `ureticiId`, `tartimZamani`, `plakaVeyaPartiNo`, `brut`, `dara`, `tartimNeti`, `durum`, `durumGecmisi: [{durum, zaman}]` (en eski başta) |
| `KaliteAnaliziYaniti` | `fisId`, `zaman`, `kaliteSinifiKodu`, `nemOrani`, `yabanciMaddeOrani`, `nemDusumu`, `yabanciMaddeDusumu`, `net` (kesin net) |
| `FisFiyatiYaniti` | `fisId`, `zaman`, `fiyatTarihi`, `kaliteSinifiKodu`, `net`, `birimFiyat`, `tutar` |
| `KesintiParametresiYaniti` | `id`, `tur`, `oran`, `baslangic`, `bitis` (süresizse yok/`null`) |
| `OdemeDokumuYaniti` | `ureticiId`, `odemeTarihi`, `fisler: [{fisId, tutar}]`, `odemeBrutu`, `kesintiler: [{tur, oran, tutar}]`, `kesintiToplami`, `netAlacak`, `avansMahsuplari: [{avansId, tutar}]`, `mahsupToplami`, `netOdeme` |
| `OdemeYaniti` | `id`, `ureticiId`, `odemeTarihi`, `durum` (tek değer: hesaplandı; [S28](BELIRSIZLIK_KAYDI.md#s28)), `fisler`, `odemeBrutu`, `kesintiler`, `avansMahsuplari`, `netOdeme` |
| `StokYaniti` | `tarih`, `siniflar: [{kod, ad, miktar, girisSayisi}]`, `toplam`, `girisSayisi`, `kantardaBekleyen`, `bekleyenFisSayisi` |
| `AlimToplamiYaniti` | `fisSayisi`, `tartimNeti`, `kaliteliFisSayisi`, `kesinNet`, `fiyatliFisSayisi`, `tutar`: `kesinNet` yalnızca kalitesi olan, `tutar` yalnızca fiyatı olan fişlerin toplamıdır; değeri olmayan fiş sıfır olarak eklenmez, kaç fişten geldiği `kaliteliFisSayisi` / `fiyatliFisSayisi`'nda yazar. Toplamlar hiçbir zaman `null` değildir: hiç değerli fiş yoksa `"0.000"` / `"0.00"` ve sayı `0` — "yok" sayıdan okunur ([K41](KARARLAR.md#k41)). Tek fiş satırında (`teslimatlar[]`) değeri olmayan alan ise `null`'dır |
| `UreticiDokumuYaniti` | `ureticiId`, `donem: {baslangic, bitis}`, `teslimatlar: [{fisId, teslimGunu, durum, tartimNeti, kaliteSinifiKodu, kesinNet, tutar}]`, `teslimatToplami`, `avanslar: [{id, verilisTarihi, tutar}]`, `avansToplami`, `odemeler: [{id, odemeTarihi, fisIdleri, odemeBrutu, kesintiToplami, mahsupToplami, netOdeme}]`, `odemeBrutuToplami`, `kesintiToplami`, `mahsupToplami`, `netOdemeToplami` |

Fiş durumları (`durum`): `TARTILDI`, `KALITE_BEKLIYOR`, `KALITE_BELIRLENDI`,
`FIYATLANDI`, `ODEMEYE_HAZIR` ([K35](KARARLAR.md#k35),
[K44](KARARLAR.md#k44)).

---

## 4. Hata kodları

Hepsi **422** döner; yalnızca üç kod (`URETICI_BULUNAMADI`, `FIS_BULUNAMADI`,
`KULLANICI_BULUNAMADI`) detay adreslerinde 404 ile de gelir; `YEDEK_BULUNAMADI` yalnızca yedek adresinde, 404 ile kullanılır
(Bölüm 1). `alan` sütunu yanıttaki `alan` değeridir (`HataYakalayici.alan`). Bölüm 1'deki 400 kodu `GECERSIZ_ISTEK` ve 409 kodu
`KAYIT_CAKISMASI` bu tabloda değildir; biri okuma hatası, diğeri veritabanı
kısıtıdır, iş kuralı değil.

| Kod | HTTP | Alan | Anlamı | Atıldığı yer |
|---|---|---|---|---|
| `BRUT_SIFIR_VEYA_EKSI` | 422 | `brut` | Brüt ağırlık sıfırdan büyük olmalı | `NetAgirlikHesaplayici` |
| `DARA_EKSI` | 422 | `dara` | Dara eksi olamaz | `NetAgirlikHesaplayici` |
| `DARA_BRUTTEN_BUYUK_VEYA_ESIT` | 422 | `dara` | Dara brütten küçük olmalı (Gİ-22) | `NetAgirlikHesaplayici` |
| `NET_AGIRLIK_SIFIR_VEYA_EKSI` | 422 | — | Düşümlerden sonra net kalmıyor ([S4](BELIRSIZLIK_KAYDI.md#s4)) | `NetAgirlikHesaplayici` |
| `AD_SOYAD_BOS` | 422 | `adSoyad` | Ad-soyad boş | `UreticiKaydi` |
| `KIMLIK_NO_GECERSIZ` | 422 | `kimlikNo` | Ne 11 haneli TC ne 10 haneli vergi no | `KimlikNo`, `VergiNo` |
| `TC_KIMLIK_NO_GECERSIZ` | 422 | `kimlikNo` | TC kimlik no kontrol haneleri tutmuyor | `TcKimlikNo` |
| `KIMLIK_NO_ZATEN_KAYITLI` | 422 | `kimlikNo` | Bu kimlik no ile üretici var ([S3](BELIRSIZLIK_KAYDI.md#s3)) | `UreticiKaydi` |
| `IBAN_GECERSIZ` | 422 | `iban` | TR IBAN değil ya da mod-97 tutmuyor | `Iban` |
| `TELEFON_GECERSIZ` | 422 | `telefon` | 10 haneli cep numarası değil ([S21](BELIRSIZLIK_KAYDI.md#s21)) | `Telefon` |
| `URETICI_BULUNAMADI` | 422 | `ureticiId` | Bu numarayla üretici yok (detay adresinde 404, `alan: null`) | `KantarTartimi`, `AvansKaydi`, `AvansDurumu`, `UreticiOdemesi`, `RaporHazirlama`; detayda `UreticiController` |
| `DURUM_GECISI_GECERSIZ` | 422 | — | Fiş bu duruma geçemez; iş akışları önce kendi denetimini yaptığı için API'den beklenmez, son güvenlik ağıdır | `FisDurumGecisi` |
| `FIS_BULUNAMADI` | 422 | `fisId` | Bu numarayla fiş yok (detay adresinde 404, `alan: null`) | `KaliteSiniflandirma`, `FisFiyatlandirma`; detayda `KantarController` |
| `FIS_KALITE_BEKLEMIYOR` | 422 | `fisId` | Fiş "Kalite Bekliyor" durumunda değil (analizi zaten var) | `KaliteSiniflandirma` |
| `KALITE_SINIFI_BULUNAMADI` | 422 | `kaliteSinifiKodu` | Sınıf yok ya da pasif | `KaliteSiniflandirma`, `FiyatGirisi` |
| `FIYAT_ZATEN_GIRILMIS` | 422 | `tarih` | O gün o sınıfın fiyatı zaten var ([S26](BELIRSIZLIK_KAYDI.md#s26)) | `FiyatGirisi` |
| `FIS_FIYAT_BEKLEMIYOR` | 422 | `fisId` | Fiş "Kalite Belirlendi" durumunda değil | `FisFiyatlandirma` |
| `FIYAT_BULUNAMADI` | 422 | `fisId` | Teslim gününde o sınıfın fiyatı girilmemiş ([S7](BELIRSIZLIK_KAYDI.md#s7)) | `FiyatBelirlemeKurali` |
| `KESINTI_TURU_BOS` | 422 | `tur` | Kesinti türü boş | `KesintiParametresiGirisi` |
| `KESINTI_TARIHLERI_GECERSIZ` | 422 | `bitis` | Bitiş başlangıçtan önce | `KesintiParametresiGirisi` |
| `KESINTI_TARIH_CAKISMASI` | 422 | `baslangic` | Aynı tür için tarihleri çakışan oran var | `KesintiParametresiGirisi` |
| `KESINTI_PARAMETRESI_BULUNAMADI` | 422 | — | Bu numarayla kesinti oranı yok | `KesintiParametresiGirisi` |
| `KESINTI_ZATEN_BITMIS` | 422 | `bitis` | Oranın bitiş tarihi zaten var | `KesintiParametresiGirisi` |
| `KESINTI_TOPLAMI_BRUTU_ASIYOR` | 422 | `brut` | Kesintiler toplamı brütten büyük ([S8](BELIRSIZLIK_KAYDI.md#s8)) | `KesintiHesaplayici` |
| `AVANS_TUTARI_GECERSIZ` | 422 | `tutar` | Avans sıfırdan büyük olmalı | `AvansKaydi` |
| `AVANS_TARIHI_GELECEKTE` | 422 | `verilisTarihi` | Avans tarihi bugünden sonra olamaz ([S27](BELIRSIZLIK_KAYDI.md#s27)) | `AvansKaydi` |
| `ODENECEK_FIS_YOK` | 422 | `ureticiId` | Üreticinin "Fiyatlandı" durumunda fişi yok | `UreticiOdemesi` |
| `RAPOR_TARIHLERI_GECERSIZ` | 422 | `bitis` | Dönemin bitişi başlangıcından önce | `Donem` |
| `KULLANICI_ADI_GECERSIZ` | 422 | `kullaniciAdi` | 3–32 karakter; harf, rakam, `.` `_` `-`; harf ya da rakamla başlar ([S22](BELIRSIZLIK_KAYDI.md#s22)) | `KullaniciYonetimi` |
| `KULLANICI_ADI_ZATEN_KAYITLI` | 422 | `kullaniciAdi` | Bu ad kayıtlı (pasif kullanıcı dahil; büyük/küçük harf farkı yok) | `KullaniciYonetimi` |
| `KULLANICI_BULUNAMADI` | 422 | — | Adı verilen kullanıcı yok; adresteki kullanıcı yoksa 404 | `KullaniciYonetimi`, `KullaniciController` |
| `PAROLA_ZAYIF` | 422 | `parola` | Yeni parola en az 8 karakter ve kullanıcı adından farklı olmalı ([S22](BELIRSIZLIK_KAYDI.md#s22)) | `KullaniciYonetimi` |
| `PAROLA_YANLIS` | 422 | `eskiParola` | Parola değiştirirken mevcut parola yanlış | `KullaniciYonetimi` |
| `SON_YONETICI` | 422 | — | Son aktif yöneticinin rolü değişmez, pasifleştirilemez | `KullaniciYonetimi` |
| `YEDEK_BULUNAMADI` | 422 | — | Adı verilen yedek dosyası yok; yalnızca `/api/yedekler/{ad}` adresinde kullanılır ve orada 404 döner | `YedekController` |

---

## 5. Bilinen tutarsızlıklar

**Giderildi — [K46](KARARLAR.md#k46) (2026-12-18).** K45 yazılırken ölçülen
üç tutarsızlık ve sonradan bulunan dördüncüsü düzeltildi. Düzeltmeden sonra
hem testte hem çalışan sunucuda yeniden ölçüldü:

| Önce | Şimdi |
|---|---|
| Eksik/biçimsiz sorgu ya da yol parametresi: 400, Spring'in kendi gövdesi (`timestamp`, `status`, `error`, `path`) | 400 `{kod: "GECERSIZ_ISTEK", mesaj, alan: "<parametre>"}` |
| Detayda olmayan kayıt: gövdesiz 404 | 404 `{kod: "URETICI_BULUNAMADI" / "FIS_BULUNAMADI", mesaj, alan: null}` |
| `odemeler/bekleyen-fisler?ureticiId=999`: `200 []` | 422 `URETICI_BULUNAMADI` |
| `ureticiler/999/avans-durumu`: `200`, "0 avans, 0,00 TL" | 422 `URETICI_BULUNAMADI` |

**Giderildi — [K50](KARARLAR.md#k50) (2026-12-20).** Bağımsız doğrulama
paketi (`dogrulama/`) belgeyle sistem arasında bir fark buldu:

| Belge diyordu | Sistem yapıyordu | Karar |
|---|---|---|
| `AlimToplamiYaniti` toplamları "hiç yoksa `null`" | `"0.000"` / `"0.00"` ve değerli fiş sayısı `0` | Belge düzeltildi; davranış korundu: arayüz sayıya bakıyor (Hyrum), Gİ-21.4 boş dönemde `"0.00"` bekliyor |
| Beklenmeyen hata: tanımsız | Spring'in kendi gövdesi (`timestamp`, `status`, `error`), 500 | Kod düzeltildi: 500 `{kod: "BEKLENMEYEN_HATA", mesaj, alan: null}` |

Kalan, bilerek bırakılan:

- **Var olmayan adres** (`GET /api/yok`) Spring'in gövdesiz 404'ünü döner.
  Bu bir kayıt hatası değil, yanlış adres.
- **404 mü 422 mi** kararı resmî sözleşmeye bağlı; VARSAYIM (DOĞRULANMALI),
  [S31](BELIRSIZLIK_KAYDI.md#s31).
