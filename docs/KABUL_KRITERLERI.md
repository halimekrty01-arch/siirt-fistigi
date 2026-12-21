# Kabul Kriterleri — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bu belge, [GEREKSINIMLER.md](GEREKSINIMLER.md)'deki işlevsel gereksinimleri
**dışarıdan denetlenebilir** kabul kriterlerine çevirir ve her kriteri onu
doğrulayan teste bağlar. Kriterler ile testler birlikte sistemin **kara kutu
doğrulama paketi**dir (Hafta 5).

Kaynaklar: gereksinimler ve örnek sayılar [GEREKSINIMLER.md](GEREKSINIMLER.md)
(bölüm 1 ve 4), HTTP durumları ve hata kodları
[API_SOZLESMESI.md](API_SOZLESMESI.md), bilinmeyenler
[BELIRSIZLIK_KAYDI.md](BELIRSIZLIK_KAYDI.md). Burada yeni iş kuralı ya da yeni
sayı **yoktur**; yalnızca o belgelerde ve testlerde yazılı olan vardır.

---

## Nasıl okunur?

Her kriter üç satırdan oluşan küçük bir senaryodur:

- **Verilen** — başlangıç durumu: sistemde ne kayıtlı, hangi parametreler var.
- **Olduğunda** — **tek bir olay**: çoğunlukla bir HTTP isteği
  (ör. `POST /api/kantar-fisleri` ve gövdesi).
- **O zaman** — dışarıdan görülen sonuç: HTTP durum kodu, hata `kod`u ve `alan`ı,
  yanıttaki değerler; ve **neyin değişmediği** ("hiçbir kayıt eklenmez" gibi —
  bu da bir `GET` isteğiyle dışarıdan görülür).
- **Test:** — kriteri doğrulayan test metodu (`SinifAdi.metotAdi`). Hiç yoksa
  "**Test:** yok — eksik" yazılır.

### İyi bir kriterin dört kuralı

| Kural | Anlamı | Bu belgede nasıl uygulandı |
|---|---|---|
| **Somut değerler** | "Doğru hesaplanır" değil, "1.055,555 kg olur". | Örnek sayılar GEREKSINIMLER'den ya da testin kendisinden alındı. |
| **Test edilebilir** | Bir program çalıştırıp evet/hayır diyebilmeli. | Her kriterin yanında testi var ya da "eksik" diye işaretli. |
| **Dışarıdan gözlenebilir** | Veritabanı satırına bakılmaz; HTTP yanıtına ya da ekrana bakılır. | "Fiş eklenmez" = `GET /api/kantar-fisleri` yine 7 kayıt döner. |
| **Tek olay** | Bir kriter bir şeyi sınar; başarısız olunca neyin bozulduğu belli olur. | Birden fazla olayı olan durumlar ayrı kriterlere bölündü (aynı test metodu birkaç kriteri sınayabilir). |

### İki test seviyesi

| Seviye | Nerede | Sistemi nasıl çağırır |
|---|---|---|
| **api** (kara kutu) | `api/src/test/java` — `...ControllerTest` (MockMvc) | Yalnızca HTTP sözleşmesi üzerinden; içeriye bakmaz. Bellek içi SQLite, TASLAK VERİ ile başlar. |
| **cekirdek** | `cekirdek/src/test/java` | Aynı iş kuralını veritabanı olmadan, doğrudan hesaplayıcı/iş akışı üzerinden sınar. |
| veri | `veri/src/test/java` | SQLite kayıt sınıflarının sözleşmesi (iç test; kara kutu değil). |

Bir kriterin testi yalnızca cekirdek'teyse "(yalnız cekirdek)" diye
belirtildi: kural doğrulanmış ama HTTP üzerinden aynı sayılarla
denenmemiştir.

### Yazım biçimi

- Sayılar Türkçe biçimde yazılır: **1.250,75 TL**, **1.055,555 kg**.
  JSON'daki değerler ise API'nin gönderdiği gibi yazılır: `"1055.555"`
  ([S1](BELIRSIZLIK_KAYDI.md#s1), VARSAYIM: ondalıklar metin, nokta ile).
- "TASLAK" = boş veritabanına yüklenen örnek kayıtlar (K33): 5 üretici, 7 fiş,
  4 kalite sınıfı; testler bunlarla başlar.
- "bugün", "dün", "3 gün önce" = testin çalıştığı güne göre (Europe/Istanbul).
- Etiketler: **VARSAYIM (DOĞRULANMALI)** = geçici seçim, müşteriye
  doğrulatılacak; **AÇIK** = karar yok, kod da yok ([K26](KARARLAR.md#k26)).

---

## 1. Üretici kaydı

### Gİ-01 — Yeni üretici kaydı

**VARSAYIM (DOĞRULANMALI)** — zorunlu alanlar ve benzersizlik
([S3](BELIRSIZLIK_KAYDI.md#s3), [S21](BELIRSIZLIK_KAYDI.md#s21), [K34](KARARLAR.md#k34)).

**Kriter Gİ-01.1 · Geçerli üretici eklenir ve işlem özeti döner**
- **Verilen** TASLAK'ta 5 üretici kayıtlı **ve** `10000000528` kimlik numarası kayıtlı değil
- **Olduğunda** `POST /api/ureticiler` gövdesi `{"adSoyad":"Test Üretici","kimlikNo":"10000000528","kayitTuru":"URETICI","telefon":"0532 111 22 33","koyBolge":"Şirvan","iban":null}`
- **O zaman** yanıt **201** **ve** `uretici.id` = 6, `uretici.telefon` = `"0532 111 22 33"` **ve** `islem.model` = `"Uretici"`, `islem.islem` = `"EKLENDI"` **ve** `GET /api/islemler` ilk satırın `kayitId`'si 6
- **Test:** `UreticiControllerTest.gecerliUreticiEklenirVeIslemOzetiDoner`, `UreticiKaydiTest.gecerliKayitEklenir`

**Kriter Gİ-01.2 · Kontrol hanesi tutmayan TC kimlik no reddedilir**
- **Verilen** TASLAK'ta 5 üretici kayıtlı
- **Olduğunda** aynı gövde `kimlikNo` = `"10000000147"` ile gönderilir
- **O zaman** yanıt **422** **ve** `kod` = `TC_KIMLIK_NO_GECERSIZ`, `alan` = `kimlikNo` **ve** hiçbir üretici eklenmez
- **Test:** `UreticiControllerTest.hataliTcAlanAdiyla422Doner` (durum + kod + alan), `UreticiKaydiTest.hataliAlandaHicbirSeyEklenmez`, HTTP: `KaraKutuKabulTest.gi01_kontrolHanesiTutmayanTc_422VeEklenmez` ("eklenmez" kısmı: liste 5'te kalır), `KimlikNoTest.gecersizNumaralarReddedilir`

**Kriter Gİ-01.3 · Aynı kimlik numarası ikinci kez kaydedilemez**
- **Verilen** TASLAK üretici "Ahmet Yılmaz" `10000000146` kimlik numarasıyla kayıtlı
- **Olduğunda** `POST /api/ureticiler` gövdesi `kimlikNo` = `"10000000146"` ile gönderilir
- **O zaman** yanıt **422** **ve** `kod` = `KIMLIK_NO_ZATEN_KAYITLI` **ve** üretici sayısı değişmez (cekirdek'te boşluklu yazım `"100 0000 0146"` de aynı numara sayılır, kayıt sayısı 1 kalır)
- **Test:** `UreticiControllerTest.kayitliKimlikIkinciKezEklenemez`, `UreticiKaydiTest.ayniKimlikIkinciKezKaydedilemez`

**Kriter Gİ-01.4 · Bilinmeyen kayıt türü okunamayan istektir**
- **Verilen** kayıt türleri `URETICI` / `TUCCAR` / `ORTAK`
- **Olduğunda** gövde `kayitTuru` = `"KOMISYONCU"` ile gönderilir
- **O zaman** yanıt **400** **ve** `alan` = `kayitTuru`
- **Test:** `UreticiControllerTest.bilinmeyenKayitTuru400Doner`

**Kriter Gİ-01.5 · IBAN ve cep telefonu denetlenir**
- **Verilen** TASLAK'ta 5 üretici
- **Olduğunda** gövde mod-97 tutmayan bir IBAN ya da cep olmayan bir telefon (`"0212 000 00 00"`) ile gönderilir
- **O zaman** yanıt **422** **ve** `kod` = `IBAN_GECERSIZ` (`alan` = `iban`) ya da `TELEFON_GECERSIZ` (`alan` = `telefon`) **ve** hiçbir üretici eklenmez
- **Test:** `KaraKutuKabulTest.gi01_bozukIbanVeSabitTelefon_422AlanAdiyla` (HTTP), `IbanTest.gecersizIbanReddedilir`, `TelefonTest.cepOlmayanNumaraReddedilir`

### Gİ-02 — Üretici bilgilerini güncelleme

**VARSAYIM (DOĞRULANMALI)** — kimlik no sabit, diğer alanlar değişir; silme /
pasife alma **AÇIK** ([S3](BELIRSIZLIK_KAYDI.md#s3), [K47](KARARLAR.md#k47)).

**Kriter Gİ-02.1 · Güncelleme kaydedilir, özet yalnızca değişeni "eski → yeni" verir**
- **Verilen** TASLAK üretici 1 "Ahmet Yılmaz", kimlik `100******46`, IBAN `TR46 **** 1001`
- **Olduğunda** `PUT /api/ureticiler/1` gövdesi `{"adSoyad":"Ahmet Yılmaz Kaya","kayitTuru":"ORTAK","telefon":"0533 000 00 02","koyBolge":"Baykan","iban":"TR199999900000000000001002"}`
- **O zaman** yanıt **200** **ve** `uretici.adSoyad` = `"Ahmet Yılmaz Kaya"`, `uretici.kimlikNoMaskeli` = `"100******46"` (değişmedi), `uretici.ibanMaskeli` = `"TR19 **** 1002"` **ve** `islem.islem` = `"GUNCELLENDI"`, `islem.alanlar[0]` = `adSoyad: "Ahmet Yılmaz → Ahmet Yılmaz Kaya"` **ve** `GET /api/ureticiler/1` `kayitTuru` = `ORTAK` döner
- **Test:** `UreticiControllerTest.gi02_guncellemeKaydedilirVeEskiYeniOzetDoner`, `UreticiKaydiTest.gi02_guncellenenBilgiKaydedilir_kimlikVeNumaraDegismez`

**Kriter Gİ-02.2 · IBAN gönderilmezse değişmez, boş gönderilirse silinir**
- **Verilen** üretici 1'in IBAN'ı `TR46 **** 1001`
- **Olduğunda** `PUT /api/ureticiler/1` `"iban": null` ile gönderilir (ikinci olay: `"iban": ""`)
- **O zaman** birincide `uretici.ibanMaskeli` = `"TR46 **** 1001"` kalır; ikincide yanıt **200** ve `ibanMaskeli` alanı yanıtta yoktur
- **Test:** `UreticiControllerTest.gi02_ibanGonderilmezseDegismez_bosGonderilirseSilinir`, `UreticiKaydiTest.gi02_ibanDegismezIseAynenKalir`, `UreticiKaydiTest.gi02_ibanDegisirVeBosIseSilinir`

**Kriter Gİ-02.3 · Olmayan üretici güncellenemez**
- **Verilen** 999 numaralı üretici yok
- **Olduğunda** `PUT /api/ureticiler/999`
- **O zaman** yanıt **404** **ve** `kod` = `URETICI_BULUNAMADI` ([S31](BELIRSIZLIK_KAYDI.md#s31): adresteki kayıt yoksa 404)
- **Test:** `UreticiControllerTest.gi02_olmayanUretici404_kuralIhlali422_kimlikNo400`, `UreticiKaydiTest.gi02_olmayanUreticiGuncellenemez`

**Kriter Gİ-02.4 · Kural çiğnenirse hiçbir alan değişmez**
- **Verilen** üretici 1'in adı "Ahmet Yılmaz"
- **Olduğunda** `PUT /api/ureticiler/1` `adSoyad` = `"Ahmet"`, `iban` = `"TR479999900000000000001001"` (mod-97 tutmuyor) ile gönderilir
- **O zaman** yanıt **422** **ve** `alan` = `iban` **ve** `GET /api/ureticiler/1` `adSoyad` = `"Ahmet Yılmaz"` (ad da değişmedi)
- **Test:** `UreticiControllerTest.gi02_olmayanUretici404_kuralIhlali422_kimlikNo400`, `UreticiKaydiTest.gi02_kuralCignenirseHicbirSeyDegismez`

**Kriter Gİ-02.5 · Kimlik no değiştirilemez**
- **Verilen** üretici 1 kayıtlı
- **Olduğunda** `PUT /api/ureticiler/1` gövdesine `"kimlikNo":"10000000528"` eklenir
- **O zaman** yanıt **400** **ve** `kod` = `GECERSIZ_ISTEK`, `alan` = `kimlikNo` **ve** üretici değişmez
- **Test:** `UreticiControllerTest.gi02_olmayanUretici404_kuralIhlali422_kimlikNo400`

**Kriter Gİ-02.6 · Güncelleme başka üreticilere dokunmaz**
- **Verilen** TASLAK üreticiler 2, 3, 4, 5'in `GET` yanıtları kaydedilmiş
- **Olduğunda** `PUT /api/ureticiler/1` (ad "Ahmet Yılmaz Kaya", IBAN `""`)
- **O zaman** yanıt **200** **ve** `GET /api/ureticiler/2` … `/5` yanıtları karakteri karakterine öncekiyle aynı
- **Test:** `UreticiControllerTest.gi02_guncellemeBaskaUreticilereDokunmaz`

**Kriter Gİ-02.7 · Geçmiş fişler ve ödemeler değişmez**
- **Verilen** üretici 1'in fişleri var; `GET /api/kantar-fisleri?ureticiId=1` ve `GET /api/odemeler?ureticiId=1` yanıtları kaydedilmiş
- **Olduğunda** `PUT /api/ureticiler/1` ile ad ve IBAN değiştirilir
- **O zaman** iki liste yanıtı da öncekiyle aynı
- **Test:** `KaraKutuKabulTest.gi02_guncellemeGecmisFisVeFiyatlariDegistirmez` (HTTP: fişler ve fiş fiyatları güncellemeden önce ve sonra aynı; sonraki fiş yeni bilgiyle kesilir)

### Gİ-03 — Listeleme ve arama

**Kriter Gİ-03.1 · Üreticiler kimlik ve IBAN maskeli listelenir**
- **Verilen** boş veritabanına TASLAK yüklendi (5 üretici)
- **Olduğunda** `GET /api/ureticiler`
- **O zaman** yanıt **200** **ve** 5 satır **ve** ilk satırda `kimlikNoMaskeli` = `"100******46"`, `ibanMaskeli` = `"TR46 **** 1001"` ([S21](BELIRSIZLIK_KAYDI.md#s21))
- **Test:** `UreticiControllerTest.taslakUreticilerYuklenirVeMaskeliListelenir`

**Kriter Gİ-03.2 · Adın bir parçasıyla arama**
- **Verilen** Üretici ekranında TASLAK üreticiler listeli
- **Olduğunda** arama kutusuna kayıtlı bir adın bir parçası yazılır
- **O zaman** listede yalnızca eşleşen üreticiler kalır
- **Test:** `arayuz/test/arama.test.ts` (Gİ-03.1–03.5: no tam eşleşir, Türkçe harf duyarsız ad/köy, maskeli kimliğin başı, tür süzgeci; `npm run test:arayuz`). Arama yalnızca **arayüzde** (`arayuz/src/arama.ts`, saf fonksiyon); API'de arama parametresi yok, bu yüzden kara kutu (HTTP) paketi bu kriteri sınayamaz.

---

## 2. Kantar tartımı

### Gİ-04 — Kantar fişi oluşturma

**VARSAYIM (DOĞRULANMALI)** — dara toplam kg; tartım zamanı sistem saatinden
([S4](BELIRSIZLIK_KAYDI.md#s4), [S16](BELIRSIZLIK_KAYDI.md#s16), [K35](KARARLAR.md#k35)).

**Kriter Gİ-04.1 · Geçerli fiş "Kalite Bekliyor" olarak kaydedilir**
- **Verilen** TASLAK'ta 7 fiş; üretici 1'in 1 fişi var
- **Olduğunda** `POST /api/kantar-fisleri` gövdesi `{"ureticiId":1,"brut":"1250,500","dara":"15.933","plakaVeyaPartiNo":"56 ZZ 999"}`
- **O zaman** yanıt **201** **ve** `fis.id` = 8, `fis.tartimNeti` = `"1234.567"` (1.250,500 − 15,933 = 1.234,567 kg), `fis.durum` = `KALITE_BEKLIYOR`, `fis.durumGecmisi` 2 satır, `islem.model` = `"KantarFisi"` **ve** `GET /api/kantar-fisleri?ureticiId=1` 2 fiş döner, en yenisi (8) başta
- **Test:** `KantarControllerTest.kabulOrnegi_fisKaliteBekliyorOlarakKaydedilir`, `KantarTartimiTest.kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir`, `NetAgirlikHesaplayiciTest.tartimNeti_kabulOrnegi`

**Kriter Gİ-04.2 · Kayıtsız üreticiye fiş kesilmez**
- **Verilen** 99 numaralı üretici yok
- **Olduğunda** `POST /api/kantar-fisleri` `ureticiId` = 99, brüt `"100"`, dara `"1"`
- **O zaman** yanıt **422** **ve** `alan` = `ureticiId` (`kod` = `URETICI_BULUNAMADI`) **ve** hiçbir fiş eklenmez
- **Test:** `KantarControllerTest.kayitsizUretici422` (durum + alan), `KantarTartimiTest.kayitsizUreticiyeFisKesilmez` (kod + "eklenmez")

**Kriter Gİ-04.3 · Brüt sıfır ya da dara eksi ise fiş kaydedilmez**
- **Verilen** üretici 1 kayıtlı
- **Olduğunda** `POST /api/kantar-fisleri` brüt `"0"`, dara `"0"` ile gönderilir
- **O zaman** yanıt **422** **ve** `kod` = `BRUT_SIFIR_VEYA_EKSI`, `alan` = `brut` (dara `"-1"` ise `DARA_EKSI`, `alan` = `dara`) **ve** hiçbir fiş eklenmez
- **Test:** `KaraKutuKabulTest.gi04_gi22_tartimKurallari_422VeFisEklenmez` (HTTP; dara = brüt − 0,001 kabul sınırı dahil), `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `NetAgirlikHesaplayiciTest.tartimNeti_ayniKurallar`

**Kriter Gİ-04.4 · Ağırlık biçimi bozuksa istek okunmaz**
- **Verilen** üretici 1 kayıtlı
- **Olduğunda** `POST /api/kantar-fisleri` brüt `"1.250,5"` (binlik ayıraçlı) ile gönderilir
- **O zaman** yanıt **400** **ve** `alan` = `brut` (brüt `"100.1234"` — 4 ondalık, gramdan ince — için de aynı)
- **Test:** `KantarControllerTest.sayiOlmayanAgirlik400`

**Kriter Gİ-04.5 · Önizleme hesaplar ama kaydetmez**
- **Verilen** TASLAK'ta 7 fiş; üretici 2'nin bugün 2 tartımı var
- **Olduğunda** `POST /api/kantar-fisleri/onizleme` `ureticiId` = 2, brüt `"1250.5"`, dara `"15.933"`
- **O zaman** yanıt **200** **ve** `tartimNeti` = `"1234.567"`, `bugunkuTartimSayisi` = 2 **ve** `GET /api/kantar-fisleri` yine 7 fiş döner
- **Test:** `KantarControllerTest.onizlemeHesaplarAmaKaydetmez`

### Gİ-05 — Net ağırlık (nem ve yabancı madde düşümü)

**VARSAYIM (DOĞRULANMALI)** — düşümler (brüt − dara) üzerinden, zincirleme
değil; her düşüm grama yuvarlanır ([S4](BELIRSIZLIK_KAYDI.md#s4),
[S5](BELIRSIZLIK_KAYDI.md#s5), [S17](BELIRSIZLIK_KAYDI.md#s17), [K16](KARARLAR.md#k16)).

**Kriter Gİ-05.1 · Kabul örneği: net 1.055,555 kg**
- **Verilen** TASLAK fiş #1: brüt 1.250,500 kg, dara 15,933 kg (tartım neti 1.234,567 kg), durum `KALITE_BEKLIYOR`
- **Olduğunda** `POST /api/kalite-analizleri` `{"fisId":1,"kaliteSinifiKodu":"ANA_CITLAK_1","nemOrani":"12,50","yabanciMaddeOrani":"2"}`
- **O zaman** yanıt **201** **ve** `analiz.nemDusumu` = `"154.321"`, `analiz.yabanciMaddeDusumu` = `"24.691"`, `analiz.net` = `"1055.555"`, `fisDurumu` = `KALITE_BELIRLENDI` **ve** `GET /api/kantar-fisleri/1` `durum` = `KALITE_BELIRLENDI`
- **Test:** `KaliteControllerTest.kabulOrnegi_gi05_ucundanUca`, `NetAgirlikHesaplayiciTest.kabulOrnegi_gi05`, `KaliteSiniflandirmaTest.kabulOrnegi_gi05_kesinNetVeKaliteBelirlendi`

**Kriter Gİ-05.2 · Düşümler zincirleme değil**
- **Verilen** aynı ölçüm (1.250,500 / 15,933 / %12,50 / %2)
- **Olduğunda** net hesaplanır
- **O zaman** net 1.055,555 kg; "önce nem, kalan üzerinden yabancı madde" yorumunun sonucu olan **1.058,641 kg değil**
- **Test:** `NetAgirlikHesaplayiciTest.dusumlerAyniTabandan_zincirlemeDegil`; HTTP: `KaraKutuKabulTest.gi05_dusumlerZincirlemeDegil_850kg` (1.000 − 100 − 50 = 850; zincirleme 855 olurdu)

**Kriter Gİ-05.3 · Önizleme kaydetmez**
- **Verilen** fiş #1 `KALITE_BEKLIYOR`
- **Olduğunda** `POST /api/kalite-analizleri/onizleme` aynı oranlarla
- **O zaman** yanıt **200** **ve** `tartimNeti` = `"1234.567"`, `net` = `"1055.555"` **ve** analiz yazılmaz, depo girişi olmaz, fiş `KALITE_BEKLIYOR` kalır
- **Test:** `KaliteControllerTest.kabulOrnegi_gi05_ucundanUca` (önizleme değerleri), `KaliteSiniflandirmaTest.onizlemeHesaplarAmaKaydetmez` ("kaydetmez" kısmı)

**Kriter Gİ-05.4 · Oran 0–100 dışındaysa istek okunmaz**
- **Verilen** fiş #1 bekliyor; TASLAK'ta 3 analiz var
- **Olduğunda** `POST /api/kalite-analizleri` `nemOrani` = `"120"`
- **O zaman** yanıt **400** **ve** `alan` = `nemOrani` **ve** `GET /api/kalite-analizleri` yine 3 kayıt
- **Test:** `KaliteControllerTest.bilinmeyenSinif422_vesinirDisiOran400`

### Gİ-06 — Aynı gün birden fazla teslimat

**VARSAYIM (DOĞRULANMALI)** — her tartım ayrı fiş ([S15](BELIRSIZLIK_KAYDI.md#s15)).

**Kriter Gİ-06.1 · Aynı gün üçüncü tartım ayrı fiş olur ve sayılır**
- **Verilen** TASLAK üretici 2'nin bugün 2 fişi var
- **Olduğunda** `POST /api/kantar-fisleri` `ureticiId` = 2, brüt `"100"`, dara `"1"`
- **O zaman** yanıt **201** (yeni fiş) **ve** `ayniGunOncekiTartimSayisi` = 2
- **Test:** `KantarControllerTest.ayniGunUcuncuTartimSayilir`, `KantarTartimiTest.ayniGunIkinciTartimAyriFisOlurVeSayilir`

---

## 3. Kalite sınıflandırması

### Gİ-07 — Fişe kalite sınıfı atama

**VARSAYIM (DOĞRULANMALI)** — sınıf listesi parametre, fiş başına tek sınıf;
ölçütler, fiyat çarpanı ve sınıf firesi **AÇIK** ([S6](BELIRSIZLIK_KAYDI.md#s6), [K36](KARARLAR.md#k36)).

**Kriter Gİ-07.1 · Sınıf listesi parametreden gelir, çarpan AÇIK görünür**
- **Verilen** TASLAK'ta 4 kalite sınıfı
- **Olduğunda** `GET /api/parametreler/kalite-siniflari`
- **O zaman** yanıt **200** **ve** 4 satır, ilk satır `ad` = `"1. Sınıf Ana Çıtlak"`, `fiyatCarpani` = `"ACIK"`
- **Test:** `KaliteControllerTest.parametreler_siniflarVeAcikCarpan`

**Kriter Gİ-07.2 · Bilinmeyen sınıf atanamaz**
- **Verilen** fiş #1 bekliyor; `A_PLUS` diye bir sınıf yok; TASLAK'ta 3 analiz var
- **Olduğunda** `POST /api/kalite-analizleri` `kaliteSinifiKodu` = `"A_PLUS"`
- **O zaman** yanıt **422** **ve** `alan` = `kaliteSinifiKodu` (`kod` = `KALITE_SINIFI_BULUNAMADI`) **ve** analiz sayısı 3 kalır
- **Test:** `KaliteControllerTest.bilinmeyenSinif422_vesinirDisiOran400`, `KaliteSiniflandirmaTest.pasifYaDaOlmayanSinifSecilemez_hicbirSeyYazilmaz`

**Kriter Gİ-07.3 · Analiz bir kez girilir**
- **Verilen** TASLAK fiş #2'nin analizi var
- **Olduğunda** `POST /api/kalite-analizleri` `fisId` = 2, sınıf `SINIF_2`
- **O zaman** yanıt **422** **ve** `kod` = `FIS_KALITE_BEKLEMIYOR`, `alan` = `fisId`
- **Test:** `KaliteControllerTest.analizliFiseIkinciAnaliz422`, `KaliteSiniflandirmaTest.ikinciAnalizGirilemez`

---

## 4. Günlük fiyat

### Gİ-09 — Tarih ve sınıf için birim fiyat girişi

**VARSAYIM (DOĞRULANMALI)** — fiyat > 0, en fazla 2 ondalık; gün + sınıf
başına tek fiyat, girilen fiyat değişmez ([S6](BELIRSIZLIK_KAYDI.md#s6),
[S9](BELIRSIZLIK_KAYDI.md#s9), [S26](BELIRSIZLIK_KAYDI.md#s26), [K21](KARARLAR.md#k21)).

**Kriter Gİ-09.1 · Geçerli fiyat kaydedilir (virgüllü yazım kabul)**
- **Verilen** bugün için `ANA_CITLAK_1` fiyatı girilmemiş
- **Olduğunda** `POST /api/gunluk-fiyatlar` `{"tarih":"<bugün>","kaliteSinifiKodu":"ANA_CITLAK_1","birimFiyat":"287,25"}`
- **O zaman** yanıt **201** **ve** `fiyat.birimFiyat` = `"287.25"`, `islem.model` = `"GunlukFiyat"`
- **Test:** `FiyatControllerTest.fiyatGir_virgulluKabul_ikinciFiyatReddedilir`, `FiyatGirisiTest.kabulOrnegi_gi09_fiyatKaydedilir_sinifKoduKirpilir`

**Kriter Gİ-09.2 · Sıfır, eksi ve 3 ondalıklı fiyat reddedilir**
- **Verilen** bugün için `ANA_CITLAK_1` fiyatı girilmemiş
- **Olduğunda** `POST /api/gunluk-fiyatlar` `birimFiyat` = `"285,505"` ile gönderilir (`"0"`, `"-0,01"`, `"1.250,50"`, `""` için de aynı)
- **O zaman** yanıt **400** **ve** `alan` = `birimFiyat`
- **Test:** `FiyatControllerTest.gi09_fiyatBicimi_400AlaninaDoner`, `BirimFiyatTest.tlKg_ikidenFazlaOndaliktaHataVerir`, `BirimFiyatTest.tlKg_sifirVeyaEksiFiyattaHataVerir`

**Kriter Gİ-09.3 · Aynı gün aynı sınıfa ikinci fiyat girilemez**
- **Verilen** bugün `ANA_CITLAK_1` için 287,25 TL/kg kayıtlı
- **Olduğunda** aynı gün ve sınıf için `birimFiyat` = `"290"` gönderilir
- **O zaman** yanıt **422** **ve** `kod` = `FIYAT_ZATEN_GIRILMIS`, `alan` = `tarih` **ve** `GET /api/gunluk-fiyatlar?tarih=<bugün>` 1 kayıt, `birimFiyat` = `"287.25"` (ilki kalır)
- **Test:** `FiyatControllerTest.fiyatGir_virgulluKabul_ikinciFiyatReddedilir`, `FiyatGirisiTest.ayniGunAyniSinifaIkinciFiyat_reddedilir_ilkiKalir`

**Kriter Gİ-09.4 · Tarih biçimi YYYY-AA-GG**
- **Verilen** —
- **Olduğunda** `POST /api/gunluk-fiyatlar` `tarih` = `"18.12.2026"`, `birimFiyat` = `"285,50"`
- **O zaman** yanıt **400** **ve** `alan` = `tarih`
- **Test:** `FiyatControllerTest.gi09_fiyatBicimi_400AlaninaDoner`

### Gİ-10 — Teslim gününün fiyatı uygulanır

**VARSAYIM (DOĞRULANMALI)** — teslim günü esas, günde tek fiyat
([S7](BELIRSIZLIK_KAYDI.md#s7), [S16](BELIRSIZLIK_KAYDI.md#s16), [K37](KARARLAR.md#k37)).

**Kriter Gİ-10.1 · Kabul örneği: 10 Eylül teslim → 280 TL/kg**
- **Verilen** fiş 10 Eylül'de tartıldı, sınıfı A, durumu `KALITE_BELIRLENDI` **ve** günlük fiyatlar: 10 Eylül A = 280,00 TL/kg, 20 Eylül A = 300,00 TL/kg
- **Olduğunda** fiş 20 Eylül'de fiyatlandırılır (`POST /api/fis-fiyatlari` `{"fisId":…}`)
- **O zaman** uygulanan birim fiyat **280,00 TL/kg**, `fiyatTarihi` = 10 Eylül
- **Test:** `FiyatBelirlemeKuraliTest.kabulOrnegi_gi10_teslimGunununFiyatiUygulanir_odemeGunununDegil`, `FisFiyatlandirmaTest.kabulOrnegi_gi10_teslimGunuFiyati_odemeGunuFiyatiDegil`; HTTP: `ZamanaBagliKabulTest.teslim10Eylul_islemler11Eylul_tarihKurallari` (test saati: teslim 10 Eylül, fiyatlandırma 11 Eylül; 10 Eylül 280,00, 11 Eylül 300,00 → 280.000,00 TL); api'de TASLAK fiş #3 için `fiyatTarihi` = teslim günü (2 gün önce) doğrulanır: `FiyatControllerTest.fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4`

**Kriter Gİ-10.2 · Teslim günü fiyatı yoksa hesap yapılmaz**
- **Verilen** TASLAK fiş #4 (KAVLAK, dün teslim) **ve** dün için KAVLAK fiyatı girilmemiş
- **Olduğunda** `POST /api/fis-fiyatlari` `{"fisId":4}`
- **O zaman** yanıt **422** **ve** `kod` = `FIYAT_BULUNAMADI`, `alan` = `fisId` **ve** fiş fiyatlanmaz (fiyat kaydı yazılmaz)
- **Test:** `FiyatControllerTest.fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4`, `FisFiyatlandirmaTest.fiyatYoksa_hicbirSeyYazilmaz`

**Kriter Gİ-10.3 · Önceki günün fiyatına bakılmaz**
- **Verilen** fiş 10 Eylül A sınıfı **ve** fiyatlar yalnızca 9 Eylül A = 275,00 ve 10 Eylül B = 250,00
- **Olduğunda** fiş fiyatlandırılır
- **O zaman** `FIYAT_BULUNAMADI`; 275,00 (önceki gün) ya da 250,00 (başka sınıf) uygulanmaz
- **Test:** `FiyatBelirlemeKuraliTest.teslimGunuFiyatYoksa_hesapYapilmaz_oncekiGuneBakilmaz`; HTTP: `KaraKutuKabulTest.gi11_ucundanUca_123_456kg_x_285_50_35246_69` (TASLAK'ta dünün ANA_CITLAK_1 fiyatı var, bugününki yok → `FIYAT_BULUNAMADI`)

**Kriter Gİ-10.4 · Bekleyen fişler listesi fiyatı olmayanı gösterir**
- **Verilen** TASLAK: fiş #3 fiyat bekliyor (teslim gününde fiyat var), fiş #4 bekliyor (fiyat yok)
- **Olduğunda** `GET /api/fis-fiyatlari/bekleyenler`
- **O zaman** yanıt **200** **ve** 2 satır: fiş 3 `onizleme.birimFiyat` = `"250.50"`, `hata` yok; fiş 4 `onizleme` yok, `hata.kod` = `FIYAT_BULUNAMADI`
- **Test:** `FiyatControllerTest.bekleyenler_onizlemeVeFiyatYok`

**Kriter Gİ-10.5 · Fiyat sonradan girilince fiş fiyatlanır**
- **Verilen** Gİ-10.2'den sonra **ve** dün için KAVLAK 211,00 TL/kg girildi
- **Olduğunda** `POST /api/fis-fiyatlari` `{"fisId":4}`
- **O zaman** yanıt **201** **ve** `fiyat.birimFiyat` = `"211.00"` **ve** `GET /api/fis-fiyatlari/bekleyenler` boş liste
- **Test:** `FiyatControllerTest.fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4`

### Gİ-11 — Fiş tutarı kuruşa bir kez yuvarlanır

**VARSAYIM (DOĞRULANMALI)** — yarım kuruş yukarı, fiş başına
([S9](BELIRSIZLIK_KAYDI.md#s9), [K15](KARARLAR.md#k15), [K16](KARARLAR.md#k16)).

**Kriter Gİ-11.1 · Kabul örneği: 123,456 kg × 285,50 TL/kg = 35.246,69 TL**
- **Verilen** fiş kesin neti 123,456 kg, sınıfı `ANA_CITLAK_1`, durumu `KALITE_BELIRLENDI` **ve** teslim günü `ANA_CITLAK_1` fiyatı 285,50 TL/kg
- **Olduğunda** fiş fiyatlandırılır (`POST /api/fis-fiyatlari`)
- **O zaman** `fiyat.tutar` = **35.246,69 TL** (35.246,688 bir kez yuvarlandı) **ve** `fisDurumu` = `FIYATLANDI`
- **Test:** `FisFiyatlandirmaTest.kabulOrnegi_gi11_tutarKurusaBirKezYuvarlanir_fisFiyatlandiyaGecer`, `BirimFiyatTest.tutar_fisTutariniKurusaBirKezYuvarlar` ve bu sayılarla **uçtan uca yalnız HTTP**: `KaraKutuKabulTest.gi11_ucundanUca_123_456kg_x_285_50_35246_69` (fiş → analiz → fiyat yokken `FIYAT_BULUNAMADI` → teslim gününe fiyat → 35.246,69 TL); api'de ayrıca TASLAK fiş #3 ile `fisDurumu` = `FIYATLANDI` ve `GET /api/kantar-fisleri/3` durumu: `FiyatControllerTest.fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4`

**Kriter Gİ-11.2 · Yarım kuruş yukarı yuvarlanır**
- **Verilen** net 0,5 kg, birim fiyat 0,01 TL/kg
- **Olduğunda** tutar hesaplanır
- **O zaman** 0,005 → **0,01 TL** (0,001 kg × 0,01 TL/kg = 0,00001 → **0,00 TL**)
- **Test:** `BirimFiyatTest.tutar_fisTutariniKurusaBirKezYuvarlar`, `KaraKutuKabulTest.gi11_ucundanUca_123_456kg_x_285_50_35246_69` (HTTP)

**Kriter Gİ-11.3 · Fiş ikinci kez fiyatlandırılamaz**
- **Verilen** TASLAK fiş #3 az önce fiyatlandırıldı (`FIYATLANDI`)
- **Olduğunda** `POST /api/fis-fiyatlari` `{"fisId":3}` tekrar
- **O zaman** yanıt **422** **ve** `kod` = `FIS_FIYAT_BEKLEMIYOR` (ilk tutar sabit kalır)
- **Test:** `FiyatControllerTest.fiyatlandir_ucundanUca_sonraFiyatGirilinceFis4`, `FisFiyatlandirmaTest.ikinciKezFiyatlandirilamaz`

---

## 5. Avans ve kesintiler

### Gİ-12 — Avans kaydı

**VARSAYIM (DOĞRULANMALI)** — yalnızca nakit TL; düzeltme/iptal yok
([S18](BELIRSIZLIK_KAYDI.md#s18), [S27](BELIRSIZLIK_KAYDI.md#s27), [K38](KARARLAR.md#k38)).

**Kriter Gİ-12.1 · Avans kaydedilir, açık avans toplamı artar**
- **Verilen** TASLAK üretici 1'in iki avansı (6.000 + 4.000), `GET /api/ureticiler/1/avans-durumu` `acikAvansToplami` = `"10000.00"`
- **Olduğunda** `POST /api/avanslar` `{"ureticiId":1,"verilisTarihi":"<bugün>","tutar":"1500,25"}`
- **O zaman** yanıt **201** **ve** `avans.tutar` = `"1500.25"`, `islem.model` = `"Avans"` **ve** avans durumu `acikAvansToplami` = `"11500.25"`, `avansSayisi` = 3
- **Test:** `AvansKesintiControllerTest.avans_kaydedilir_acikToplamArtar_kurallar422ve400`, `AvansKaydiTest.kabulOrnegi_gi12_avansKaydedilir_acikToplamGorunur`

**Kriter Gİ-12.2 · Gelecek tarihli avans reddedilir**
- **Verilen** üretici 1 kayıtlı
- **Olduğunda** `POST /api/avanslar` `verilisTarihi` = yarın, `tutar` = `"100"`
- **O zaman** yanıt **422** **ve** `kod` = `AVANS_TARIHI_GELECEKTE`, `alan` = `verilisTarihi` **ve** avans eklenmez
- **Test:** `AvansKesintiControllerTest.avans_kaydedilir_acikToplamArtar_kurallar422ve400`, `AvansKaydiTest.kurallar_hicbirSeyYazilmaz`

**Kriter Gİ-12.3 · Sıfır tutar iş kuralı, 3 ondalık okunamayan istek**
- **Verilen** üretici 1 kayıtlı
- **Olduğunda** `POST /api/avanslar` `tutar` = `"0"`
- **O zaman** yanıt **422** **ve** `alan` = `tutar` (`kod` = `AVANS_TUTARI_GECERSIZ`) **ve** avans eklenmez; `tutar` = `"10,505"` ise **400**, `alan` = `tutar`
- **Test:** `AvansKesintiControllerTest.avans_kaydedilir_acikToplamArtar_kurallar422ve400`, `AvansKaydiTest.kurallar_hicbirSeyYazilmaz`

**Kriter Gİ-12.4 · Mahsuptan sonra açık avans azalır**
- **Verilen** TASLAK üretici 3'ün 2.500,50 TL avansı **ve** fiş #3 fiyatlandı
- **Olduğunda** `POST /api/odemeler` `{"ureticiId":3}`
- **O zaman** `GET /api/ureticiler/3/avans-durumu` `acikAvansToplami` = `"0.00"`, `mahsupEdilen` = `"2500.50"`
- **Test:** `OdemeControllerTest.odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez`

**Kriter Gİ-12.5 · Olmayan üreticinin avans durumu "0 TL" değil, hata**
- **Verilen** 999 numaralı üretici yok
- **Olduğunda** `GET /api/ureticiler/999/avans-durumu`
- **O zaman** yanıt **422** **ve** `kod` = `URETICI_BULUNAMADI` ("yok" ≠ 0; [K46](KARARLAR.md#k46))
- **Test:** `HataYanitlariTest.olmayanUreticiIcinHesap_422`, `AvansKaydiTest.olmayanUreticininAvansDurumuSorulamaz`

### Gİ-13 — Geçerlilik tarihli kesinti parametreleri

**VARSAYIM (DOĞRULANMALI)** — tür serbest metin (harf farkı yok sayılır),
uç günler dahil, bitiş boşsa süresiz; TASLAK oranlar kurgusal
([S8](BELIRSIZLIK_KAYDI.md#s8), [S27](BELIRSIZLIK_KAYDI.md#s27), [K14](KARARLAR.md#k14), [K38](KARARLAR.md#k38)).

**Kriter Gİ-13.1 · Aynı tür için çakışan aralık reddedilir (harf farkı önemsiz)**
- **Verilen** TASLAK'ta süresiz "Bağ-Kur" %1 oranı (parametre 4)
- **Olduğunda** `POST /api/parametreler/kesintiler` `{"tur":"bağ-kur","oran":"1,5","baslangic":"<bugün>","bitis":""}`
- **O zaman** yanıt **422** **ve** `kod` = `KESINTI_TARIH_CAKISMASI`, `alan` = `baslangic` **ve** parametre eklenmez
- **Test:** `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran`, `KesintiParametresiGirisiTest.turKarsilastirmasi_buyukKucukHarfeDuyarsiz`

**Kriter Gİ-13.2 · Süresiz oran "Bitir" ile kapatılır, ikinci kez kapatılamaz**
- **Verilen** parametre 4 süresiz
- **Olduğunda** `POST /api/parametreler/kesintiler/4/bitir` `{"bitis":"<dün>"}`
- **O zaman** yanıt **200** **ve** `parametre.bitis` = dün, `islem.islem` = `"GUNCELLENDI"`; aynı istek ikinci kez gönderilirse **422** `KESINTI_ZATEN_BITMIS`
- **Test:** `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran`, `KesintiParametresiGirisiTest.bitir_yalnizcaSuresizKayda_birKez_baslangictanSonra`

**Kriter Gİ-13.3 · Kapatıldıktan sonra yeni oran kod değiştirmeden girilir**
- **Verilen** "Bağ-Kur" %1 dün bitirildi; TASLAK'ta 4 parametre
- **Olduğunda** `POST /api/parametreler/kesintiler` `{"tur":"Bağ-Kur","oran":"1,5","baslangic":"<bugün>","bitis":null}`
- **O zaman** yanıt **201** **ve** `parametre.oran` = `"1.50"`, `bitis` yok **ve** parametre listesi 5 satır **ve** `POST /api/kesintiler/onizleme` brüt `"1000"`, bugün → `toplam` = `"38.00"` (stopaj %2 + borsa %0,30 + Bağ-Kur %1,50)
- **Test:** `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran`, `KesintiParametresiGirisiTest.kabulOrnegi_gi13_oranDegisimi_bitirSonraYeniOran`

**Kriter Gİ-13.4 · Bitiş başlangıçtan önce olamaz**
- **Verilen** kesinti türü "A" kayıtlı değil
- **Olduğunda** "A" %1, başlangıç 1 Ocak 2027, bitiş 31 Aralık 2026 girilir
- **O zaman** **422** `KESINTI_TARIHLERI_GECERSIZ` (`alan` = `bitis`) **ve** hiçbir parametre yazılmaz
- **Test:** `KesintiParametresiGirisiTest.bosTurVeTersTarihler_reddedilir_hicbirSeyYazilmaz`; HTTP: `KaraKutuKabulTest.gi13_bitisBaslangictanOnce_422VeEklenmez`

### Gİ-14 — Kesinti hesabı

**VARSAYIM (DOĞRULANMALI)** — ödeme brütü üzerinden, tür başına bir kez,
ödeme günündeki oranla ([S8](BELIRSIZLIK_KAYDI.md#s8), [S9](BELIRSIZLIK_KAYDI.md#s9), [S14](BELIRSIZLIK_KAYDI.md#s14)).

**Kriter Gİ-14.1 · Kabul örneği: 20,50 × %2 = 0,41 TL (0,42 değil)**
- **Verilen** iki fiş 10,25 + 10,25 TL (ödeme brütü 20,50 TL) **ve** Stopaj %2 geçerli
- **Olduğunda** kesintiler hesaplanır
- **O zaman** tek Stopaj satırı **0,41 TL** (fiş başına hesaplansaydı 0,21 + 0,21 = 0,42), kalan **20,09 TL**
- **Test:** `KesintiHesaplayiciTest.kabulOrnegi_gi14_brutUzerindenBirKezYuvarlanir`, `ParaTest.yuzdesi_oranKadariniKurusaYuvarlar`; HTTP: `KaraKutuKabulTest.gi14_kabulOrnegi_ikiFis10_25_stopaj0_41` (aynı sayılarla: iki fiş 1 kg × 10,25, ödeme önizlemesinde stopaj 0,41)

**Kriter Gİ-14.2 · Ödeme gününün oranı uygulanır**
- **Verilen** "Borsa tescil" %0,20 (1 Ocak 2026 – 31 Aralık 2026) ve %0,30 (1 Ocak 2027'den süresiz) **ve** ödeme brütü 100.000 TL
- **Olduğunda** ödeme 5 Ocak 2027'de hesaplanır
- **O zaman** kesinti **300,00 TL** (aynı brüt 28 Aralık 2026'da: **200,00 TL**)
- **Test:** `KesintiHesaplayiciTest.kabulOrnegi_gi14_odemeGunununOraniUygulanir`; HTTP: `ZamanaBagliKabulTest.teslim10Eylul_islemler11Eylul_tarihKurallari` ("Test fonu" 10 Eylül'e kadar %1, 11 Eylül'den %2; 11 Eylül ödemesinde %2 → 5.600,00 TL)

**Kriter Gİ-14.3 · API önizlemesi: tür başına satır, toplam ve kalan**
- **Verilen** TASLAK oranları bugün: stopaj %2, borsa tescil %0,30 (30 gün önce %0,20'den çıktı), Bağ-Kur %1
- **Olduğunda** `POST /api/kesintiler/onizleme` `{"brut":"100000","tarih":"<bugün>"}`
- **O zaman** yanıt **200** **ve** 3 satır, `satirlar[1]` = "Borsa tescil ücreti" `"300.00"`, `toplam` = `"3300.00"`, `kalan` = `"96700.00"` (31 gün önceki tarihle borsa satırı `"200.00"`)
- **Test:** `AvansKesintiControllerTest.kabulOrnegi_gi14_onizleme_brutUzerindenVeOdemeGunuOrani`

**Kriter Gİ-14.4 · Her kesinti brütten, zincirleme değil**
- **Verilen** brüt 1.000 TL, A %10 ve B %10
- **Olduğunda** kesintiler hesaplanır
- **O zaman** B satırı **100,00 TL** (zincirleme olsaydı 90,00), kalan **800,00 TL**
- **Test:** `KesintiHesaplayiciTest.herKesintiBruttenHesaplanir_zincirlemeDegil`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (3 kesinti brütten: 1.999,80 + 299,97 + 999,90)

---

## 6. Ödeme

### Gİ-15 — Ödeme hesabı ve ayrıntılı döküm

**VARSAYIM (DOĞRULANMALI)** — "Fiyatlandı" fişlerin hepsi, bugün
([S11](BELIRSIZLIK_KAYDI.md#s11), [K16](KARARLAR.md#k16), [K39](KARARLAR.md#k39)).

**Kriter Gİ-15.1 · Zincir: satırların toplamı net ödemeye kuruşu kuruşuna eşit**
- **Verilen** fişler 10,25 + 10,25 TL, Stopaj %2, Mart'tan 5,00 TL açık avans
- **Olduğunda** ödeme hesaplanır
- **O zaman** ödeme brütü **20,50**, Stopaj **0,41**, net alacak **20,09**, mahsup **5,00**, net ödeme **15,09 TL** **ve** 20,50 − 0,41 − 5,00 = 15,09
- **Test:** `OdemeHesaplayiciTest.kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (kural aynı, sayılar farklı: 99.990,00 − 3.299,67 − 96.690,33 = 0,00)

**Kriter Gİ-15.2 · Önizleme dökümü gösterir ama kaydetmez**
- **Verilen** TASLAK üretici 2'nin fiş #2'si fiyatlandı; avansı yok; hiç ödeme kaydı yok
- **Olduğunda** `GET /api/odemeler/onizleme?ureticiId=2`
- **O zaman** `odemeBrutu` = fiş #2'nin tutarı, 3 kesinti satırı, 0 mahsup satırı, `netOdeme` = `odemeBrutu` − `kesintiToplami` − `mahsupToplami` **ve** `GET /api/odemeler` yine 0 kayıt
- **Test:** `OdemeControllerTest.onizleme_kaydetmez_dokumSatirlariNetOdemeyeEsit`, `UreticiOdemesiTest.onizleme_kaydetmez_durumDegismez`

**Kriter Gİ-15.3 · Ödemeye girmeyen fişler nedeniyle listelenir**
- **Verilen** TASLAK üretici 2'nin fiyat bekleyen 2 fişi var
- **Olduğunda** `GET /api/odemeler/bekleyen-fisler?ureticiId=2`
- **O zaman** 2 satır **ve** ilkinin `neden` = `"Kalite analizi yapılmadı (Kalite ekranı)"`
- **Test:** `OdemeControllerTest.onizleme_kaydetmez_dokumSatirlariNetOdemeyeEsit`, `UreticiOdemesiTest.odemeyeGirmeyenFisler_yalnizcaFiyatBekleyenler`

**Kriter Gİ-15.4 · Ödeme kaydedilir, avans mahsup edilir**
- **Verilen** TASLAK üretici 3: fiş #3 fiyatlandı, 2.500,50 TL açık avans
- **Olduğunda** `POST /api/odemeler` `{"ureticiId":3}`
- **O zaman** yanıt **201** **ve** `odeme.durum` = `HESAPLANDI`, `odeme.fisler[0].fisId` = 3, `odeme.avansMahsuplari[0].tutar` = `"2500.50"`, `islem.model` = `"Odeme"` **ve** `netOdeme` = `odemeBrutu` − kesintiler − 2.500,50
- **Test:** `OdemeControllerTest.odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez`

**Kriter Gİ-15.5 · Kesinti avanstan önce, brüt üzerinden**
- **Verilen** fiş 1.000 TL, kesinti %10, açık avans 500 TL
- **Olduğunda** ödeme hesaplanır
- **O zaman** kesinti **100,00 TL** (avans düşülmüş tutarın %10'u olan 50 değil), net ödeme **400,00 TL**
- **Test:** `OdemeHesaplayiciTest.kesintiAvanstanOnce_brutUzerinden`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans`

**Kriter Gİ-15.6 · Ödeme başka üreticinin kayıtlarına dokunmaz**
- **Verilen** üretici 3'ün fiş, avans, hesap özeti, bekleyen fiş ve üretici yanıtları kaydedilmiş
- **Olduğunda** `POST /api/odemeler` `{"ureticiId":2}`
- **O zaman** yanıt **201** **ve** üretici 3'ün beş yanıtı da öncekiyle aynı
- **Test:** `OdemeControllerTest.odeme_baskaUreticininKayitlarinaDokunmaz`

**Kriter Gİ-15.7 · Üretici numarası olmadan istek okunmaz**
- **Verilen** —
- **Olduğunda** `POST /api/odemeler` gövdesi `{}`
- **O zaman** yanıt **400** **ve** `alan` = `ureticiId`
- **Test:** `OdemeControllerTest.ureticisizIstek_400`

### Gİ-16 — Avans en eskisinden mahsup, net ödeme ≥ 0

**VARSAYIM (DOĞRULANMALI)** — faiz yok, kalan avans açık kalır
([S10](BELIRSIZLIK_KAYDI.md#s10), [K39](KARARLAR.md#k39)).

**Kriter Gİ-16.1 · Kabul örneği: 8.000 TL alacak, 6.000 + 4.000 TL avans → net 0**
- **Verilen** kesintiler sonrası alacak **8.000 TL** **ve** açık avanslar: Mart **6.000 TL**, Mayıs **4.000 TL**
- **Olduğunda** ödeme hesaplanır
- **O zaman** mahsuplar: Mart 6.000, Mayıs 2.000 (toplam 8.000) **ve** net ödeme **0 TL** **ve** Mayıs avansından **2.000 TL** açık kalır
- **Test:** `OdemeHesaplayiciTest.kabulOrnegi_gi16_enEskiAvansOnce_netSifir_mayisAvansindan2000Kalir`, `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (kural aynı, sayılar farklı: eski 10.000 önce, yeniden 3.309,67 kalır)

**Kriter Gİ-16.2 · Kalan avans sonraki ödemede düşülür**
- **Verilen** Gİ-16.1'deki ödemeden sonra açık avans 2.000 TL **ve** yeni fiyatlanmış fiş 2.500 TL
- **Olduğunda** ikinci ödeme kaydedilir
- **O zaman** tek mahsup satırı Mayıs avansından **2.000 TL**, net ödeme **500 TL** **ve** açık avans **0 TL**
- **Test:** `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (kalan 3.309,67 ikinci ödemede düşülür, net 6.359,36)

**Kriter Gİ-16.3 · Avans alacaktan küçükse tamamı düşülür**
- **Verilen** alacak 12.000 TL, avanslar 6.000 + 4.000 TL
- **Olduğunda** ödeme hesaplanır
- **O zaman** mahsup **10.000 TL**, net ödeme **2.000 TL**
- **Test:** `OdemeHesaplayiciTest.avansAlacaktanKucukse_tamamiMahsup_kalanOdenir`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (eski avans 10.000 tamamen mahsup)

**Kriter Gİ-16.4 · Aynı gün verilen avanslarda küçük numara önce**
- **Verilen** alacak 100 TL; aynı gün (Mart) verilmiş avans #7 = 80 TL ve avans #3 = 80 TL
- **Olduğunda** ödeme hesaplanır
- **O zaman** önce #3'ten 80 TL, sonra #7'den 20 TL mahsup edilir
- **Test:** `OdemeHesaplayiciTest.ayniGunAvanslar_kucukNumaraOnce`; HTTP: `KaraKutuKabulTest.gi16_ayniGunAvanslar_kucukNumaraOnce` (sıra kuralı VARSAYIM, [S10](BELIRSIZLIK_KAYDI.md#s10))

### Gİ-17 — Ödenmiş fiş ikinci kez ödenmez

**VARSAYIM (DOĞRULANMALI)** ([S10](BELIRSIZLIK_KAYDI.md#s10),
[S11](BELIRSIZLIK_KAYDI.md#s11), [S20](BELIRSIZLIK_KAYDI.md#s20)).

**Kriter Gİ-17.1 · İkinci ödeme isteği reddedilir**
- **Verilen** üretici 3'ün ödemesi kaydedildi (Gİ-15.4), başka "Fiyatlandı" fişi yok
- **Olduğunda** `POST /api/odemeler` `{"ureticiId":3}` tekrar
- **O zaman** yanıt **422** **ve** `kod` = `ODENECEK_FIS_YOK`, `alan` = `ureticiId` **ve** `GET /api/odemeler?ureticiId=3` yine **1** kayıt
- **Test:** `OdemeControllerTest.odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez`, `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur`, `KayitlarSozlesmeTest.sqlite_ayniFisIkiOdemeyeGiremez` (veri)

**Kriter Gİ-17.2 · Net 0'da da ödeme kaydı oluşur ve fişler kapanır**
- **Verilen** 100 TL'lik "Fiyatlandı" fiş **ve** 500 TL açık avans
- **Olduğunda** ödeme kaydedilir
- **O zaman** ödeme kaydı oluşur, net ödeme **0,00 TL** **ve** aynı üretici için yeni önizleme ya da kayıt `ODENECEK_FIS_YOK`
- **Test:** `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur`; HTTP: `KaraKutuKabulTest.gi14_gi17_odemeZinciri_kesintiBruttenAvansEnEskidenIkinciOdemedeKalanAvans` (net 0,00'da ödeme kaydı; ikinci ödeme 422 `ODENECEK_FIS_YOK`)

**Kriter Gİ-17.3 · Ödenen fiş "Ödemeye Hazır" görünür**
- **Verilen** üretici 3'ün fiş #3'ü ödendi
- **Olduğunda** `GET /api/raporlar/uretici-dokumu?ureticiId=3&baslangic=<30 gün önce>&bitis=<bugün>`
- **O zaman** `teslimatlar[0].durum` = `ODEMEYE_HAZIR`
- **Test:** `RaporControllerTest.ureticiDokumu_ve_kesintiOzeti_odemedenSonra`, `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`

---

## 7. Depo stoku

### Gİ-19 — Kalite analizinde depo girişi

**VARSAYIM (DOĞRULANMALI)** — giriş fiş kaydında değil **kalite analizinde**,
kesin net + sınıf, tarih = teslim günü; tek depo, sınıfa göre stok
([S4](BELIRSIZLIK_KAYDI.md#s4), [S12](BELIRSIZLIK_KAYDI.md#s12), [K40](KARARLAR.md#k40)).

**Kriter Gİ-19.1 · Kabul örneği: stok 0 iken 1.055,555 kg girer**
- **Verilen** depo stoku **0 kg** **ve** fiş #1 bekliyor (tartım neti 1.234,567 kg)
- **Olduğunda** fiş #1'e `ANA_CITLAK_1`, nem %12,50, yabancı madde %2 analizi kaydedilir
- **O zaman** stok toplamı **1.055,555 kg**, `ANA_CITLAK_1` sınıfında 1 giriş 1.055,555 kg
- **Test:** `StokHesaplayiciTest.kabulOrnegi_gi19_bosStoga1055_555kgGirince`, `KaliteSiniflandirmaTest.kabulOrnegi_gi19_stok0iken1055_555kgFisDepoyaGirer`; HTTP: `ZamanaBagliKabulTest.gi19_kabulOrnegi_bosStoga1055_555kgGirer` (test saati TASLAK'tan önceki boş bir güne — 10 Mart 2020 — alınır; o günün stoku 0'dan 1.055,555 kg'ye çıkar)

**Kriter Gİ-19.2 · API: analiz kaydı stoku kesin net kadar artırır**
- **Verilen** TASLAK: 3 depo girişi, 4 fiş kantarda bekliyor; `GET /api/depo/stok` yanıtı kaydedilmiş
- **Olduğunda** `POST /api/kalite-analizleri` `{"fisId":1,"kaliteSinifiKodu":"ANA_CITLAK_1","nemOrani":"12,50","yabanciMaddeOrani":"2"}`
- **O zaman** yanıt **201** ve `islem.alanlar` içinde `DepoGirisi.miktar` = `"1055.555 kg"` **ve** `GET /api/depo/stok`: `toplam` = önceki + 1.055,555, `kantardaBekleyen` = önceki − 1.234,567, `bekleyenFisSayisi` = 3 **ve** `GET /api/depo/girisler?fisId=1` 1 satır, `miktar` = `"1055.555"`, `ureticiId` = 1, `tarih` = teslim günü (3 gün önce)
- **Test:** `DepoControllerTest.kabulOrnegi_gi19_kaliteAnaliziKesinNetiDepoyaEkler`

**Kriter Gİ-19.3 · Giriş tarihi analiz günü değil teslim günü**
- **Verilen** fiş 9 Eylül 2026 23:50'de tartıldı
- **Olduğunda** analiz ertesi gün kaydedilir
- **O zaman** depo girişinin tarihi **9 Eylül 2026**
- **Test:** `KaliteSiniflandirmaTest.depoGirisTarihi_analizGunuDegilTeslimGunu`; HTTP: `ZamanaBagliKabulTest.teslim10Eylul_islemler11Eylul_tarihKurallari` (analiz 11 Eylül, depo girişi 2026-09-10)

**Kriter Gİ-19.4 · Fiş depoya bir kez girer**
- **Verilen** fişin analizi ve depo girişi kayıtlı
- **Olduğunda** aynı fişe ikinci analiz gönderilir
- **O zaman** **422** `FIS_KALITE_BEKLEMIYOR` **ve** depo girişi sayısı 1 kalır
- **Test:** `KaliteSiniflandirmaTest.ayniFisIkinciKezDepoyaGirmez`, `KaliteControllerTest.analizliFiseIkinciAnaliz422` (api: kod)

**Kriter Gİ-19.5 · Kalitesi belirlenmemiş fiş stoka girmez, "kantarda bekleyen" sayılır**
- **Verilen** "Kalite Bekliyor" ve "Tartıldı" durumunda fişler
- **Olduğunda** stok sorulur
- **O zaman** bu fişler stok toplamına girmez; tartım netleri "kantarda bekleyen" olarak ayrı gösterilir
- **Test:** `StokHesaplayiciTest.kalitesiBelirlenmemisFisler_kantardaBekleyen_stokaGirmez`; HTTP: `KaraKutuKabulTest.gi19_kalitesizFisStokaGirmez_kantardaBekleyenArtar`; azalışı 19.2'de

**Kriter Gİ-19.6 · Geçmiş tarihteki stok ve sınıf süzgeci**
- **Verilen** TASLAK depo girişleri (3 gün önce 1 giriş, `ANA_CITLAK_1`; KAVLAK girişi fiş #4'ten)
- **Olduğunda** `GET /api/depo/stok?tarih=<3 gün önce>`
- **O zaman** `girisSayisi` = 1, `siniflar[0].kod` = `ANA_CITLAK_1`, `ad` = `"1. Sınıf Ana Çıtlak"`, `bekleyenFisSayisi` = 1 **ve** `GET /api/depo/girisler?sinif=KAVLAK` 1 satır, `fisId` = 4
- **Test:** `DepoControllerTest.gecmisTarihtekiStok_veSinifSuzgeci`, `StokHesaplayiciTest.tarihtekiStok_oGunDahil_sonrakilerYok`

**Kriter Gİ-19.7 · Geçersiz tarih okunmaz**
- **Verilen** —
- **Olduğunda** `GET /api/depo/stok?tarih=2026-13-01`
- **O zaman** yanıt **400** **ve** `alan` = `tarih`
- **Test:** `DepoControllerTest.gecersizTarih_400`

---

## 8. Raporlama

### Gİ-21 — Raporlar

**Kısmen VARSAYIM (DOĞRULANMALI)** — üç rapor (üretici dökümü, günlük alım,
kesinti özeti), ekran + yazdırma; CSV/PDF **AÇIK**; her kayıt kendi günüyle
döneme girer ([S13](BELIRSIZLIK_KAYDI.md#s13), [S30](BELIRSIZLIK_KAYDI.md#s30), [K41](KARARLAR.md#k41)).
Örnek sayılar müşteriden değil, testin VARSAYIM örnekleridir.

**Kriter Gİ-21.1 · Günlük alım özeti teslim günlerine göre**
- **Verilen** TASLAK: 7 fiş (3 gün önce … bugün), 3'ü kaliteli
- **Olduğunda** `GET /api/raporlar/gunluk-alim?baslangic=<3 gün önce>&bitis=<bugün>`
- **O zaman** yanıt **200** **ve** 4 gün satırı; ilk gün 3 gün önce, `fisSayisi` = 2, `kaliteliFisSayisi` = 1, `fiyatliFisSayisi` = 1 **ve** toplam `fisSayisi` = 7, `kaliteliFisSayisi` = 3
- **Test:** `RaporControllerTest.gunlukAlim_teslimGunlerine_kalitesizFisKesinNeteGirmez`, `RaporHesaplayicilariTest.gunlukAlim_teslimGununeGore_donemDisiGirmez_bosGunYok`

**Kriter Gİ-21.2 · Değeri olmayan fiş toplama 0 olarak girmez ("yok" ≠ 0)**
- **Verilen** aynı gün 3 fiş: (tartım 100,500 kg, kesin 90,250 kg, 2.000,10 TL), (50 kg, 45,001 kg, fiyatsız), (10,001 kg, kalitesiz, fiyatsız)
- **Olduğunda** alım toplamı hesaplanır
- **O zaman** fiş 3, tartım neti 160,501 kg; kaliteli fiş 2, kesin net 135,251 kg; fiyatlı fiş 1, tutar 2.000,10 TL
- **Test:** `RaporHesaplayicilariTest.alimToplami_olmayanDegerSifirSayilmaz_ayriSayilir`; HTTP: `ZamanaBagliKabulTest.gi21_degeriOlmayanFisToplamaSifirOlarakGirmez` (kendi sayılarıyla: 3 fiş, 160 kg; kaliteli 2, 135 kg; fiyatlı 1, 1.999,80 TL)

**Kriter Gİ-21.3 · Üretici dökümü ödemeden sonra**
- **Verilen** üretici 3'ün fiş #3'ü fiyatlandı ve ödendi; 10 gün önce verilmiş 2.500,50 TL avansı mahsup edildi
- **Olduğunda** `GET /api/raporlar/uretici-dokumu?ureticiId=3&baslangic=<30 gün önce>&bitis=<bugün>`
- **O zaman** yanıt **200** **ve** 1 teslimat (`ODEMEYE_HAZIR`), `avansToplami` = `"2500.50"`, 1 ödeme, `mahsupToplami` = `"2500.50"`
- **Test:** `RaporControllerTest.ureticiDokumu_ve_kesintiOzeti_odemedenSonra`, `RaporHesaplayicilariTest.ureticiDokumu_donemdekiKayitlar_toplamlar_sirali`

**Kriter Gİ-21.4 · Kesinti özeti ödeme gününe göre**
- **Verilen** bugün üretici 3'e 1 ödeme yapıldı (3 kesinti türü)
- **Olduğunda** `GET /api/raporlar/kesinti-ozeti?baslangic=<bugün>&bitis=<bugün>`
- **O zaman** `odemeSayisi` = 1, 3 tür satırı, her türün `odemeSayisi` = 1 **ve** 5 gün önce – dün dönemi için `odemeSayisi` = 0, `kesintiToplami` = `"0.00"`
- **Test:** `RaporControllerTest.ureticiDokumu_ve_kesintiOzeti_odemedenSonra`, `RaporHesaplayicilariTest.kesintiOzeti_turBasinaToplam_odemeGununeGore_harfFarkiBirlesir`

**Kriter Gİ-21.5 · Ters dönem reddedilir**
- **Verilen** —
- **Olduğunda** `GET /api/raporlar/gunluk-alim?baslangic=<bugün>&bitis=<dün>`
- **O zaman** yanıt **422** **ve** `kod` = `RAPOR_TARIHLERI_GECERSIZ`, `alan` = `bitis`
- **Test:** `RaporControllerTest.donemTersse_422_bitisAlaninda_olmayanUretici422`, `RaporHesaplayicilariTest.donem_baslangicBitistenSonraOlamaz_ucGunlerDahil`

**Kriter Gİ-21.6 · Olmayan üreticinin dökümü yok**
- **Verilen** 99 numaralı üretici yok
- **Olduğunda** `GET /api/raporlar/uretici-dokumu?ureticiId=99`
- **O zaman** yanıt **422** **ve** `kod` = `URETICI_BULUNAMADI`
- **Test:** `RaporControllerTest.donemTersse_422_bitisAlaninda_olmayanUretici422`, `RaporHesaplayicilariTest.ureticiDokumu_baskaUreticininKaydiReddedilir`

---

## 9. Ortak

### Gİ-22 — Kural ihlalinde kayıt yok, kural adıyla bildirim

**VARSAYIM (DOĞRULANMALI)** — dış biçim 422 + `{kod, mesaj, alan}`; resmî
sözleşme gelince değişebilir ([S1](BELIRSIZLIK_KAYDI.md#s1), [K22](KARARLAR.md#k22), [K46](KARARLAR.md#k46)).

**Kriter Gİ-22.1 · Dara brütten büyükse fiş eklenmez, kural adıyla bildirilir**
- **Verilen** TASLAK'ta 7 fiş **ve** üretici 1 kayıtlı
- **Olduğunda** `POST /api/kantar-fisleri` `{"ureticiId":1,"brut":"100","dara":"150","plakaVeyaPartiNo":"56 ZZ 999"}`
- **O zaman** yanıt **422** **ve** `kod` = `DARA_BRUTTEN_BUYUK_VEYA_ESIT`, `alan` = `dara` **ve** `GET /api/kantar-fisleri` yine **7** fiş döner
- **Test:** `KantarControllerTest.gi22_daraBruttenBuyukse422VeFisEklenmez`, `KantarTartimiTest.gi22_daraBruttenBuyukseFisKaydedilmez`

**Kriter Gİ-22.2 · Eksik ya da sayı olmayan parametre tek biçimde 400**
- **Verilen** —
- **Olduğunda** `GET /api/odemeler/onizleme` (`ureticiId` yok)
- **O zaman** yanıt **400** **ve** `kod` = `GECERSIZ_ISTEK`, `alan` = `ureticiId` (`?ureticiId=abc` için de aynı; `GET /api/ureticiler/abc` → `alan` = `id`)
- **Test:** `HataYanitlariTest.eksikSorguParametresi_400_alanParametreAdi`, `HataYanitlariTest.sayiOlmayanParametre_400_alanParametreAdi`

**Kriter Gİ-22.3 · Adresteki kayıt yoksa 404 ve kod**
- **Verilen** 999 numaralı üretici ve fiş yok
- **Olduğunda** `GET /api/ureticiler/999`
- **O zaman** yanıt **404** **ve** `kod` = `URETICI_BULUNAMADI`, `alan` yok (`GET /api/kantar-fisleri/999` → 404 `FIS_BULUNAMADI`) — VARSAYIM, [S31](BELIRSIZLIK_KAYDI.md#s31)
- **Test:** `HataYanitlariTest.detaydaOlmayanKayit_404_koduyla`, `UreticiControllerTest.olmayanUretici404Doner`

**Kriter Gİ-22.4 · Her hata kodu belgede, durum ve alanıyla aynı**
- **Verilen** [API_SOZLESMESI.md](API_SOZLESMESI.md) bölüm 4'teki hata kodu tablosu
- **Olduğunda** test paketi çalışır
- **O zaman** koddaki her `IsKuraliKodu` belgede, HTTP durumu ve `alan`ı belgedekiyle aynı; her uç nokta belgede ve belgedeki her uç nokta kodda
- **Test:** `ApiSozlesmesiTest.herHataKoduBelgede_alanVeDurumKodlaAyni`, `ApiSozlesmesiTest.herUcNoktaBelgede_belgedekiHerUcNoktaKodda`

**Kriter Gİ-22.5 · Veritabanı kısıtı ihlali tek biçimde 409**
- **Verilen** iş kuralları denetimi geçmiş ama veritabanı kısıtına takılan bir yazma (aynı kayıt aynı anda iki kez; [S32](BELIRSIZLIK_KAYDI.md#s32))
- **Olduğunda** yazma denenir
- **O zaman** yanıt **409** **ve** `kod` = `KAYIT_CAKISMASI`, `alan` = null **ve** hiçbir şey yazılmaz
- **Test:** `HataYakalayiciTest.kisitIhlali409VeTekBicim`, `KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz` (veri; "yarı yolda kalmaz" iç testtir, kara kutu değil)

---

## 10. Sınır örnekleri

Sınır değerler hataların en sık saklandığı yerdir (Hafta 5). Bir değerin hemen
altı, kendisi ve hemen üstü denenir. Sonucu belgelerde yazılı olmayan satırda
"**?**" ve ilgili belirsizlik kaydı vardır: bu bir **müşteri sorusudur**.

### 10.1 Dara ve brüt (kantar fişi)

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| Brüt 1.000, dara 0 | Geçerli; net 1.000 kg (dara sıfır olabilir) | `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| Brüt 100, dara 99,999 (1 gram az) | Geçerli; tartım neti 0,001 kg | `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| Brüt 100, dara 100 (eşit) | 422 `DARA_BRUTTEN_BUYUK_VEYA_ESIT` | `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `NetAgirlikHesaplayiciTest.tartimNeti_ayniKurallar` (api'de eşitlik denenmedi) |
| Brüt 100, dara 150 | 422 `DARA_BRUTTEN_BUYUK_VEYA_ESIT`, fiş eklenmez | `KantarControllerTest.gi22_daraBruttenBuyukse422VeFisEklenmez` |
| Brüt 100, dara −1 | 422 `DARA_EKSI` | `NetAgirlikHesaplayiciTest.kuralIhlalleri` |
| Brüt 0 / brüt −5 | 422 `BRUT_SIFIR_VEYA_EKSI` | `NetAgirlikHesaplayiciTest.kuralIhlalleri` |
| Brüt 0, dara −1 (ikisi de hatalı) | İlk çiğnenen kural bildirilir: `BRUT_SIFIR_VEYA_EKSI` | `NetAgirlikHesaplayiciTest.ilkCignenenKuralBildirilir` |
| Brüt `"100.1234"` (4 ondalık) | 400, `alan` = `brut` | `KantarControllerTest.sayiOlmayanAgirlik400` |
| Brüt 0,003, dara 0, nem %50 | Düşüm 0,0015 → 0,002 kg (yarım gram yukarı); net 0,001 kg | `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| Brüt 100, dara 0, nem %100 (net tam 0) | 422 `NET_AGIRLIK_SIFIR_VEYA_EKSI` — **VARSAYIM (DOĞRULANMALI)**, [S4](BELIRSIZLIK_KAYDI.md#s4) | `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `KaliteSiniflandirmaTest.netSifirsaHicbirSeyYazilmaz` |

### 10.2 Birim fiyat (TL/kg)

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| 0 | 400, `alan` = `birimFiyat` | `FiyatControllerTest.gi09_fiyatBicimi_400AlaninaDoner`, `BirimFiyatTest.tlKg_sifirVeyaEksiFiyattaHataVerir` |
| 0,01 (en küçük geçerli) | Kabul; 1 kuruş/kg olarak saklanır | `BirimFiyatTest.kurusKg_gidisDonusKayipsizdir` (yalnız cekirdek; api'de 0,01 girişi denenmedi) |
| 285,50 | Kabul | `BirimFiyatTest.kurusKg_gidisDonusKayipsizdir` (api'de kabul örneği 287,25: `FiyatControllerTest.fiyatGir_virgulluKabul_ikinciFiyatReddedilir`) |
| 285,505 (3 ondalık) | 400, `alan` = `birimFiyat` | `FiyatControllerTest.gi09_fiyatBicimi_400AlaninaDoner`, `BirimFiyatTest.tlKg_ikidenFazlaOndaliktaHataVerir` |
| −0,01 | 400, `alan` = `birimFiyat` | `FiyatControllerTest.gi09_fiyatBicimi_400AlaninaDoner`, `BirimFiyatTest.tlKg_sifirVeyaEksiFiyattaHataVerir` |
| Çok büyük fiyat (ör. 1.000.000,00) | **?** — üst sınır hiçbir belgede yok; kod sınırsız kabul eder. Müşteriye sorulacak: [S34](BELIRSIZLIK_KAYDI.md#s34) | — |

### 10.3 Net ödeme ve avans

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| Alacak 12.000; avans 6.000 + 4.000 | Mahsup 10.000; net **2.000** | `OdemeHesaplayiciTest.avansAlacaktanKucukse_tamamiMahsup_kalanOdenir` |
| Alacak 8.000; avans 6.000 + 4.000 | Mahsup 8.000; net **tam 0**; Mayıs'tan 2.000 açık | `OdemeHesaplayiciTest.kabulOrnegi_gi16_enEskiAvansOnce_netSifir_mayisAvansindan2000Kalir` |
| Fiş 100; avans 500 | Net **0,00**; ödeme kaydı yine oluşur, fiş kapanır | `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur` |
| Alacak 1.000; avans kalanı 0,00 | Net **1.000** | `OdemeHesaplayiciTest.sinir_kalaniEksiAvansReddedilir_sifirKabul` |
| Avans kalanı −0,01 (bozuk veri) | Hesap yapılmaz ("Avans #7 kalanı eksi") — iç güvenlik ağı; API'den oluşturulamaz | `OdemeHesaplayiciTest.sinir_kalaniEksiAvansReddedilir_sifirKabul` |
| Net ödeme **eksi** | Hiçbir girdiyle oluşmaz (üretici borçlu gösterilmez) — **VARSAYIM (DOĞRULANMALI)**, [S10](BELIRSIZLIK_KAYDI.md#s10) yorum 2 seçilmedi | `OdemeHesaplayiciTest.kabulOrnegi_gi16_enEskiAvansOnce_netSifir_mayisAvansindan2000Kalir` |
| Kesintiler brütü tam tüketir (net alacak 0) ve açık avans var | Mahsup yok, net 0, avans açık kalır | `OdemeHesaplayiciTest.sinir_kesintilerBrutuTamTuketir_avansAcikKalir_netSifir` |

### 10.4 Kesinti toplamı ve brüt

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| Brüt 150,75; kesinti yok | Toplam 0; kalan 150,75 | `KesintiHesaplayiciTest.kesintiYoksaKalanBrutEsit` |
| Brüt 100; A %60 + B %40 (toplam = brüt) | Hesaplanır; toplam 100; kalan **0** | `KesintiHesaplayiciTest.sinir_toplamTamBruteEsitse_hesaplanir_kalanSifir` |
| Brüt 100; A %60 + B %50 (toplam > brüt) | 422 `KESINTI_TOPLAMI_BRUTU_ASIYOR`, `alan` = `brut` | `KesintiHesaplayiciTest.toplamBrutuAsarsa_hesapYapilmaz` |
| Aynı durum ödemede | 422; ödeme yazılmaz, fişler durum değiştirmez | `UreticiOdemesiTest.kesintilerBrutuAsarsa_hicbirSeyYazilmaz` |
| Brüt −0,01 | Reddedilir (api'de brüt `"-1"` → 400, `alan` = `brut`) | `KesintiHesaplayiciTest.eksiBrut_reddedilir`, `AvansKesintiControllerTest.kabulOrnegi_gi14_onizleme_brutUzerindenVeOdemeGunuOrani` |
| Toplam > brüt gerçekte olursa iş ne yapmalı (reddetmek mi, kesintileri sınırlamak mı)? | **?** — kod reddediyor; doğrusu müşteriye sorulacak, [S8](BELIRSIZLIK_KAYDI.md#s8) | — |

### 10.5 Kesinti geçerlilik aralığı (uç günler dahil)

Oran A %1, 20 Eylül 2026 – 30 Eylül 2026:

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| Ödeme 19 Eylül (başlangıçtan 1 gün önce) | A satırı **yok** | `KesintiHesaplayiciTest.baslangicVeBitisGunleriDahil` |
| Ödeme 20 Eylül (başlangıç günü) | A satırı **var** | `KesintiHesaplayiciTest.baslangicVeBitisGunleriDahil` |
| Ödeme 30 Eylül (bitiş günü) | A satırı **var** (bitiş dahil) | `KesintiHesaplayiciTest.baslangicVeBitisGunleriDahil` |
| Ödeme 1 Ekim (bitişten 1 gün sonra) | A satırı **yok** | `KesintiHesaplayiciTest.baslangicVeBitisGunleriDahil` |

Parametre girişinde (A %1, 1 Ocak 2026 – 31 Aralık 2026 kayıtlı):

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| A %2, başlangıç 31 Aralık 2026 (aynı günde biten ve başlayan) | 422 `KESINTI_TARIH_CAKISMASI` | `KesintiParametresiGirisiTest.ucGunlerDahil_ayniGundeBitenVeBaslayanCakisir` |
| A %2, başlangıç 1 Ocak 2027 | Kabul | `KesintiParametresiGirisiTest.ucGunlerDahil_ayniGundeBitenVeBaslayanCakisir` |
| Süresiz oranı başlangıç gününde bitirmek (tek günlük oran) | Kabul | `KesintiParametresiGirisiTest.bitir_yalnizcaSuresizKayda_birKez_baslangictanSonra` |
| Süresiz oranı başlangıçtan 1 gün önce bitirmek | 422 `KESINTI_TARIHLERI_GECERSIZ` | `KesintiParametresiGirisiTest.bitir_yalnizcaSuresizKayda_birKez_baslangictanSonra` |
| Aynı türün aynı gün iki geçerli oranı (bozuk veri) | Hesap yapılmaz (tutarsız veri) — giriş kuralı bunu önler | `KesintiHesaplayiciTest.ayniTurIcinIkiGecerliOran_tutarsizVeri` |

### 10.6 Rapor dönemi uç günleri

Dönem 1 Mart 2026 – 31 Mart 2026:

| Girdi | Beklenen sonuç | Test |
|---|---|---|
| 28 Şubat'ta teslim edilen fiş | Döneme **girmez** | `RaporHesaplayicilariTest.gunlukAlim_teslimGununeGore_donemDisiGirmez_bosGunYok` |
| 1 Mart'ta teslim (ilk gün) | Döneme **girer** | `RaporHesaplayicilariTest.donem_baslangicBitistenSonraOlamaz_ucGunlerDahil` |
| 31 Mart'ta ödeme (son gün) | Kesinti özetine **girer** | `RaporHesaplayicilariTest.kesintiOzeti_turBasinaToplam_odemeGununeGore_harfFarkiBirlesir` |
| 1 Nisan'da teslim / ödeme | Döneme **girmez** | `RaporHesaplayicilariTest.gunlukAlim_teslimGununeGore_donemDisiGirmez_bosGunYok`, `RaporHesaplayicilariTest.kesintiOzeti_turBasinaToplam_odemeGununeGore_harfFarkiBirlesir` |
| Dönem 1 Mart – 1 Mart (tek gün) | Geçerli; 1 Mart'ı içerir | `RaporHesaplayicilariTest.donem_baslangicBitistenSonraOlamaz_ucGunlerDahil` |
| Dönem 31 Mart – 1 Mart (ters) | 422 `RAPOR_TARIHLERI_GECERSIZ`, `alan` = `bitis` | `RaporHesaplayicilariTest.donem_baslangicBitistenSonraOlamaz_ucGunlerDahil`, `RaporControllerTest.donemTersse_422_bitisAlaninda_olmayanUretici422` |
| 31 Mart teslim, 2 Nisan ödeme: Mart raporunda ne var? | Teslimat Mart'ta, ödeme ve kesinti Nisan'da — **VARSAYIM (DOĞRULANMALI)**; doğrusu **?**, [S30](BELIRSIZLIK_KAYDI.md#s30) | `RaporHesaplayicilariTest.kesintiOzeti_turBasinaToplam_odemeGununeGore_harfFarkiBirlesir` (varsayımın kendisi) |

---

## 11. Kriteri yazılamayanlar

Bu gereksinimlerde beklenen davranış bilinmediği için **somut, test edilebilir**
bir kriter yazılamaz. Kriter uydurmak yerine müşteriye sorulacak soru yazıldı.

| Gereksinim | Neden yazılamıyor | Kayıt | Müşteriye soru |
|---|---|---|---|
| **Gİ-08** — Bir teslimat birden fazla sınıfa bölünebilir mi? | **AÇIK**; kod fiş başına tek sınıf tutuyor (K36). | [S6](BELIRSIZLIK_KAYDI.md#s6) | "1.000 kg'lık bir teslimatın 700 kg'ı A, 300 kg'ı B çıktı. Bunu tek fişte iki satır olarak mı, iki ayrı fiş olarak mı kaydedersiniz? Fiyat ve stok her parça için ayrı mı?" |
| **Gİ-18** — Ödeme durumları (hesaplandı → onaylandı → ödendi; iptal) | Tek durum "hesaplandı" VARSAYIM; onay, "ödendi", iptal ve düzeltme **AÇIK**. "Onaylandığında …" diye bir kriterin "O zaman" satırı yazılamaz. | [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28) | "Muhasebe 12.450,75 TL'lik bir ödemeyi hesapladı ama üretici fişteki nem oranına itiraz etti. Ödeme hangi durumda bekler, kim düzeltir, düzeltmenin izi nasıl kalır?" / "Ödeme kaydedildikten sonra bir fişin fiyatının yanlış girildiği anlaşıldı. Ödemeyi geri mi alırsınız, farkı sonraki ödemede mi düşersiniz? Havale yapılmışsa ne değişir?" |
| **Gİ-20** — Stok ayrımı ve çıkışlar (satış, depo firesi) | Tek depo + sınıfa göre stok VARSAYIM ve Gİ-19'da sınandı; **çıkış ve depo firesi AÇIK**, kodu yok. | [S12](BELIRSIZLIK_KAYDI.md#s12), [S17](BELIRSIZLIK_KAYDI.md#s17) | "Depoda 12 ton A, 5 ton B sınıfı fıstık var. Bir tüccara 4 ton A satıldı ve kurumadan dolayı 150 kg kayıp oluştu. Bunlar bu sistemde mi kaydedilir, başka bir yazılımda mı? Stok eksiye düşebilir mi?" |
| **Gİ-23** — Verilen arayüz sözleşmesine birebir uyum | Sözleşme henüz verilmedi (**AÇIK**). Bugünkü API yalnızca kendi belgesine eşit tutuluyor (Gİ-22.4); resmî sözleşmeye uyum ölçülemez. | [S1](BELIRSIZLIK_KAYDI.md#s1), [K3](KARARLAR.md#k3) | "Sistem bir ödemenin net tutarını dışarıya bildirirken 125 lira 50 kuruşu nasıl yazmalı: `125.5`, `"125.50"` ya da `12550`? Dara brütten büyük olduğunda hangi HTTP kodu ve hangi gövde bekleniyor?" |

---

## 12. Kapsam tablosu

"Testli" = en az bir otomatik testi olan kriter (api, cekirdek ya da arayüz).
"Testsiz" = "**Test:** yok — eksik" yazan kriter.

| Gereksinim | Kriter sayısı | Testli | Testsiz |
|---|---|---|---|
| Gİ-01 | 5 | 5 | 0 |
| Gİ-02 | 7 | 7 | 0 |
| Gİ-03 | 2 | 2 | 0 |
| Gİ-04 | 5 | 5 | 0 |
| Gİ-05 | 4 | 4 | 0 |
| Gİ-06 | 1 | 1 | 0 |
| Gİ-07 | 3 | 3 | 0 |
| Gİ-09 | 4 | 4 | 0 |
| Gİ-10 | 5 | 5 | 0 |
| Gİ-11 | 3 | 3 | 0 |
| Gİ-12 | 5 | 5 | 0 |
| Gİ-13 | 4 | 4 | 0 |
| Gİ-14 | 4 | 4 | 0 |
| Gİ-15 | 7 | 7 | 0 |
| Gİ-16 | 4 | 4 | 0 |
| Gİ-17 | 3 | 3 | 0 |
| Gİ-19 | 7 | 7 | 0 |
| Gİ-21 | 6 | 6 | 0 |
| Gİ-22 | 5 | 5 | 0 |
| Gİ-08, Gİ-18, Gİ-20, Gİ-23 | 0 (bkz. bölüm 11) | — | — |
| **Toplam** | **84** | **84** | **0** |

**Toplam:** 19 gereksinim için 84 kriter; hepsi testli. Gİ-03.2 (arama)
yalnızca arayüzde olduğu için testi Java'da değil, `arayuz/test/arama.test.ts`
içinde (Node'un kendi test aracı, ek paket yok). Sınır
tablolarında testsiz satır kalmadı; 3 müşteri sorusu var ("?": 10.2, 10.4, 10.6).
**"Yalnız cekirdek" kriter kalmadı** (ilk yazımda 19'du). Her kural kriteri en
az bir kez HTTP üzerinden, yani gizli kabul testlerinin göreceği yoldan
sınanıyor: `KaraKutuKabulTest` (tartım kuralları, IBAN/telefon, Gİ-11 uçtan
uca, ödeme zinciri Gİ-14…17), `KaraKutuSinirTest` (sınır değerleri ve API sözleri) ve `ZamanaBagliKabulTest`. İkincisi
uygulamanın saatini (K7) elle ileri/geri alan test saatiyle (`AyarlanabilirSaat`)
çalışır: "teslim 10 Eylül, işlem 11 Eylül" kuralları ve TASLAK verilerinden
önceki boş bir günde (10 Mart 2020) "stok 0'dan başlar" örneği. Bazı HTTP
testleri kriterle aynı sayıları değil, aynı kuralı kendi sayılarıyla sınar;
test satırında belirtilir.

**Bağımsız kara kutu doğrulama paketi ([K50](KARARLAR.md#k50)).** Yukarıdaki
HTTP testleri bizim Java test altyapımızı (bellek içi veritabanı, TASLAK VERİ)
kullanır. Ayrıca `dogrulama/` klasöründe Java'dan ve koddan bağımsız bir paket
var: Node'un test aracı, ek paket yok; sistemi yalnızca HTTP adresiyle görür,
kendi verisini kurar, beklenen sayıları kendi kâhininden (`kahin.mjs`) alır.
Testler bu belgeden, [Durum ve Sözleşmeler](DURUM_VE_SOZLESMELER.md)'deki geçiş
tablosundan ve [API Sözleşmesi](API_SOZLESMESI.md)'nden türetildi; her test adı
kaynağını (Gİ/D/S numarası) söyler. 73 test, 11 dosya:

| Dosya | Kaynak |
|---|---|
| `00_kahin` | Kâhin kabul örnekleriyle aynı mı (Gİ-05, 11, 14, 16) |
| `01_sozlesme` | API Sözleşmesi §1–§3: hata gövdesi, 400/404/422, sayı biçimi, maske, işlem özeti |
| `02_uretici` … `08_depo_rapor` | Gİ-01 … Gİ-21 kriterleri ve sınırları |
| `04_durum_makinesi` | Geçiş tablosunun B, C, D sütunları (yasak geçişler) |
| `09_eszamanlilik` | S32: aynı anda ödeme, analiz, tartım |
| `10_oturum` | K54, K55: giriş, 401/403, rol kısıtları, kullanıcı yönetimi (yetki denetimi açık sunucuda) |

Çalıştırma: `npm run dogrula` (bizim sunucu, boş veritabanı) ya da
`$env:HEDEF_ADRES="http://…"; npm run dogrula` (başka bir sistem). Paketin
ilk çalıştırmada bulduğu iki gerçek hata K50'de. Hatalı sürümlere karşı
ölçüldü: dışarıdan görülebilen 48 bilinçli bozmanın 48'ini yakalıyor
(Savunma Rehberi §3, "Kural bozma taraması").

Yeni bir kriter ya da test eklendiğinde bu tablo ve
[GEREKSINIMLER.md](GEREKSINIMLER.md) bölüm 4 birlikte güncellenir.
