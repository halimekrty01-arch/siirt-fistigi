# Kapsam ve Senaryolar — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bu belge üç soruyu cevaplar (Hafta 5: Sınırlar ve Kabul Kriterleri; Hafta 8:
Mimari ve Kalite):

1. **Sistemin sınırı nerede?** Neyi biz yapıyoruz, neyi başkası yapıyor?
2. **Kim, sistemle hangi adımlarla iş görüyor?** (kullanım senaryoları)
3. **Sistem bu işleri ne kadar iyi yapmalı?** (kalite senaryoları)

Gereksinimlerin tek kaynağı [GEREKSINIMLER.md](GEREKSINIMLER.md)'dir (K25). Bu
belge yeni gereksinim koymaz; var olanları sınır, akış ve kalite açısından
gösterir. Her davranış kodda ve testte olanla aynıdır; olmayan bir şey
yazılmışsa **AÇIK** ya da **VARSAYIM (DOĞRULANMALI)** etiketi ve bir S numarası
taşır ([K26](KARARLAR.md#k26)).

## Nasıl okunur?

Hiç bilmeyen biri için kısaca:

- **Sistem** = bizim yazdığımız program: kantar fişlerini, kalite
  analizlerini, fiyatları, avansları, ödemeleri, depo stokunu ve raporları
  tutar. Ekranı (`arayuz/`) ve arka tarafı (`api` → `veri` → `cekirdek`)
  vardır.
- **Dış varlık** = sistemin dışında duran ama onunla bilgi alışverişi yapan
  kişi, kurum ya da cihaz. Örneğin kantar görevlisi sisteme brüt ağırlığı
  girer; banka ise bugün sistemle hiç konuşmaz.
- **Ok** = bir bilginin hangi yöne aktığı. Oktaki yazı **ne** aktığını
  söyler ("brüt/dara kg →").
- **Kullanım senaryosu** = bir kişinin sistemle bir işi baştan sona nasıl
  yaptığı: önce ne olmalı, hangi adımlar, sonunda ne değişti, bir şey ters
  giderse ne olur.
- **Kalite senaryosu** = "ne kadar iyi?" sorusunun ölçülebilir hâli: ne zaman,
  ne olunca, sistem ne yapmalı, ne kadar iyi yapmalı.
- Hata adları (`DARA_BRUTTEN_BUYUK_VEYA_ESIT` gibi) sistemin verdiği sabit
  koddur; tam listesi [API_SOZLESMESI.md](API_SOZLESMESI.md) Bölüm 4'te.
- Rollerin kendisi bile henüz müşteriyle doğrulanmadı:
  **VARSAYIM (DOĞRULANMALI)** — [S22](BELIRSIZLIK_KAYDI.md#s22). Roller
  [PAYDASLAR.md](PAYDASLAR.md)'den alındı.

---

## 1. Sistem sınırı

**Sistemin içinde olanlar:** üretici kaydı ve güncellemesi
([Gİ-01](GEREKSINIMLER.md), [Gİ-02](GEREKSINIMLER.md)); kantar fişi kesme
(brüt ve dara elle girilir, tartım neti hesaplanır); kalite analizi (nem,
yabancı madde, sınıf, kesin net); günlük fiyat girişi ve fiş fiyatlandırma;
avans ve geçerlilik tarihli kesinti oranları; ödeme hesabı ve ödeme kaydı
(durumu yalnızca "hesaplandı"); kalite analiziyle oluşan depo girişi ve stok;
üç rapor (üretici hesap dökümü, günlük alım özeti, dönemsel kesinti özeti);
İşlem Günlüğü. Bunların hepsi HTTP API'den (`/api/...`) ve ekrandan
kullanılır ([API_SOZLESMESI.md](API_SOZLESMESI.md)).

**Sistemin dışında olanlar** (bugünkü kod ve belgelere göre):

- **Kantar cihazı.** Sisteme bağlı değildir; görevli göstergedeki değeri
  okuyup elle girer. Cihazdan otomatik okuma isteniyor mu? **AÇIK** —
  belirsizlik kaydında bu konunun ayrı bir S'si yok; kantar adımı sorusuyla
  ([S5](BELIRSIZLIK_KAYDI.md#s5)) birlikte sorulmalı.
- **Banka.** Sistem havale yapmaz, havale talimatı üretmez, havalenin
  gerçekleştiğini öğrenmez. Ödeme kaydı yalnızca "ne kadar ödenmeli"yi
  söyler. Banka ile bağ ve "ödendi" durumu **AÇIK** —
  [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28); IBAN
  kimin olabilir **AÇIK** — [S21](BELIRSIZLIK_KAYDI.md#s21).
- **GİB / vergi dairesi.** Sistem stopaj beyanı göndermez, müstahsil makbuzu
  üretmez. Yalnızca dönemsel kesinti özeti raporu verir; beyanı muhasebe
  sistem dışında yapar. Makbuz **AÇIK** — [S23](BELIRSIZLIK_KAYDI.md#s23).
- **Ticaret borsası.** Tescil sistem dışında yapılır. Borsa tescil oranı
  sistemde yalnızca bir kesinti parametresidir; değerini muhasebe girer
  ([K14](KARARLAR.md#k14), [S8](BELIRSIZLIK_KAYDI.md#s8)).
- **Kullanıcı girişi ve yetki artık sistemin içinde** ([K54](KARARLAR.md#k54),
  [K55](KARARLAR.md#k55)): beş rol, parolalı oturum, rolün yapamadığı işlem
  403. Rollerin sorumluluk dağılımı **VARSAYIM (DOĞRULANMALI)** —
  [S22](BELIRSIZLIK_KAYDI.md#s22); dış sistemlerin oturum açması
  [S35](BELIRSIZLIK_KAYDI.md#s35); tam kişisel veriyi kimin göreceği ve
  saklama süresi **AÇIK** — [S21](BELIRSIZLIK_KAYDI.md#s21)
  ([GİO-09](GEREKSINIMLER.md)).
- **Yedek alma sistemin içinde, geri yükleme dışında** ([K56](KARARLAR.md#k56)):
  günlük otomatik yedek ve Yöneticinin anlık indirmesi var; geri yükleme
  uygulama kapalıyken dosya değiştirilerek, elle yapılır. Sıklık ve saklama
  süresi **VARSAYIM (DOĞRULANMALI)** — [S37](BELIRSIZLIK_KAYDI.md#s37).
- **Stok çıkışı ve depo firesi.** Satış ya da kayıp girilmez; stok yalnızca
  artar. **AÇIK** — [S12](BELIRSIZLIK_KAYDI.md#s12),
  [S17](BELIRSIZLIK_KAYDI.md#s17).
- **Kantar fişinin kâğıda basılması.** Ekranda yalnızca raporlar
  yazdırılabilir; kantar fişi için yazdırma yoktur. GİO-02 "kaydı ve
  yazdırılması ≤ 30 sn" der; yazdırmanın sistemde mi olacağı **AÇIK** —
  [S19](BELIRSIZLIK_KAYDI.md#s19).
- **Resmî arayüz sözleşmesi.** Henüz verilmedi; bugünkü API bizim
  tasarımımızdır. **AÇIK** — [S1](BELIRSIZLIK_KAYDI.md#s1),
  [K3](KARARLAR.md#k3).

---

## 2. Kapsam diyagramı

DeMarco'nun kapsam (bağlam) diyagramı: ortada tek kutu sistemdir; çevresinde
dış varlıklar vardır; her ok yönlüdür ve üzerinde ne aktığı yazar.
**Düz ok** bugün kodda olan bir akıştır; **kesikli ok** sistemin dışından
geçen ya da henüz **AÇIK** olan bir akıştır.

```mermaid
flowchart LR
    SIS["SİSTEM<br/>Siirt Fıstığı Alım ve<br/>Üretici Ödeme Sistemi"]

    KG["Kantar görevlisi"]
    KE["Kalite kontrolcü / eksper"]
    FY["Fiyat belirleyen<br/>(muhasebe ya da yönetim — S22)"]
    MU["Muhasebe / ödeme görevlisi"]
    DS["Depo sorumlusu"]
    YO["Firma yönetimi"]
    UR["Üretici"]
    KC["Kantar cihazı"]
    BA["Banka"]
    GIB["GİB / vergi dairesi"]
    BO["Ticaret borsası"]
    SY["Sistem yöneticisi"]
    KT["Gizli kabul testleri<br/>(HTTP istemcisi)"]

    KC -. "gösterge değeri (görevli okur; bağlantı yok — AÇIK)" .-> KG
    KG -- "üretici no, brüt kg, dara kg, plaka/parti no" --> SIS
    SIS -- "tartım neti önizlemesi, bugünkü tartım sayısı, fiş no + işlem özeti" --> KG

    KE -- "fiş no, sınıf kodu, nem %, yabancı madde %" --> SIS
    SIS -- "kalite bekleyen fişler, düşümler, kesin net kg, sınıf listesi" --> KE

    FY -- "tarih + sınıf + birim fiyat TL/kg, fiyatlandır (fiş no)" --> SIS
    SIS -- "fiyat bekleyen fişler, tutar önizlemesi ya da FIYAT_BULUNAMADI" --> FY

    MU -- "avans (üretici, tarih, tutar), kesinti oranı (tür, oran, başlangıç, bitiş), ödeme isteği (üretici)" --> SIS
    SIS -- "açık avans, ödeme dökümü, ödeme kaydı, üretici dökümü, kesinti özeti" --> MU

    DS -- "tarih, sınıf süzgeci" --> SIS
    SIS -- "sınıfa göre stok kg, kantarda bekleyen kg, depo girişleri" --> DS

    YO -- "rapor dönemi" --> SIS
    SIS -- "günlük alım özeti, kesinti özeti" --> YO

    UR -. "ad, kimlik no, telefon, köy, IBAN (bir görevli girer; rol AÇIK — S22)" .-> SIS
    SIS -. "hesap dökümü (rapor ekranından yazdırılır)" .-> UR

    MU -. "havale (sistem dışında; bağlantı AÇIK — S20)" .-> BA
    MU -. "stopaj beyanı / müstahsil makbuzu (sistem dışında — S23)" .-> GIB
    GIB -. "stopaj oranı (muhasebe parametre olarak girer — S8)" .-> MU
    BO -. "borsa tescil oranı (muhasebe parametre olarak girer — S8, S14)" .-> MU

    SY -- "kullanıcı ekle / rol / parola, yedek indir (K54–K56)" --> SIS
    SIS -- "kullanıcı listesi, İşlem Günlüğü, yedek dosyası (.db)" --> SY

    KT -- "JSON istekleri (/api/...)" --> SIS
    SIS -- "JSON yanıtlar; hata gövdesi {kod, mesaj, alan}" --> KT
```

Aynı diyagramın tablo hâli (mermaid çizilemeyen ekranlar için):

| Dış varlık | Sisteme giren | Sistemden çıkan | Not/Kayıt |
|---|---|---|---|
| Kantar görevlisi | Üretici no, brüt kg, dara kg (toplam), plaka/parti no (isteğe bağlı) | Tartım neti önizlemesi, üreticinin bugünkü tartım sayısı, fiş no ve işlem özeti | Dara toplam kg girilir — VARSAYIM (DOĞRULANMALI), [S4](BELIRSIZLIK_KAYDI.md#s4); plaka serbest metin, [S25](BELIRSIZLIK_KAYDI.md#s25); fiş kâğıda basılmaz — AÇIK, [S19](BELIRSIZLIK_KAYDI.md#s19) |
| Kalite kontrolcü / eksper | Fiş no, kalite sınıfı kodu, nem %, yabancı madde % | Kalite bekleyen fişler, nem ve yabancı madde düşümü (kg), kesin net (kg), sınıf listesi | Fiş başına tek sınıf — VARSAYIM (DOĞRULANMALI), [S6](BELIRSIZLIK_KAYDI.md#s6); sınıflara bölme AÇIK ([Gİ-08](GEREKSINIMLER.md)) |
| Fiyat belirleyen (muhasebe ya da yönetim) | Tarih + sınıf + birim fiyat (TL/kg); "fiyatlandır" komutu (fiş no) | Fiyat bekleyen fişler, tutar önizlemesi ya da `FIYAT_BULUNAMADI` | Fiyatı kimin girdiği AÇIK — [S22](BELIRSIZLIK_KAYDI.md#s22); fiyat düzeltme AÇIK — [S26](BELIRSIZLIK_KAYDI.md#s26) |
| Muhasebe / ödeme görevlisi | Avans (üretici, tarih, tutar); kesinti oranı (tür, oran, başlangıç, bitiş) ve "Bitir"; ödeme isteği (üretici) | Açık avans toplamı, ödeme dökümü, ödeme kaydı, üretici hesap dökümü, dönemsel kesinti özeti | Ödemenin tek durumu "hesaplandı"; onay ve iptal AÇIK — [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28) |
| Depo sorumlusu | Tarih, sınıf süzgeci (yalnızca sorgu) | Sınıfa göre stok (kg), kantarda bekleyen (kg), depo girişleri | Depo girişi kalite analiziyle kendiliğinden oluşur ([K40](KARARLAR.md#k40)); çıkış ve depo firesi AÇIK — [S12](BELIRSIZLIK_KAYDI.md#s12), [S17](BELIRSIZLIK_KAYDI.md#s17) |
| Firma yönetimi | Rapor dönemi | Günlük alım özeti, kesinti özeti | Rapor listesi ve biçimi VARSAYIM (DOĞRULANMALI); CSV/PDF AÇIK — [S13](BELIRSIZLIK_KAYDI.md#s13) |
| Üretici | Sistemi kendisi kullanmaz; ad, kimlik no, telefon, köy, IBAN'ı bir görevli girer | Hesap dökümü (rapor ekranından yazdırılır) | Kaydı hangi rolün yaptığı AÇIK — [S22](BELIRSIZLIK_KAYDI.md#s22); kimlik ve IBAN dışarıya maskeli ([K34](KARARLAR.md#k34)) |
| Kantar cihazı | — (bağlantı yok) | — | Görevli göstergeyi okuyup girer. Cihaz bağlantısı **AÇIK** (kayıtta ayrı S yok; [S5](BELIRSIZLIK_KAYDI.md#s5) ile birlikte sorulmalı) |
| Banka | — | — | Havale sistem dışında. Bağlantı ve "ödendi" bilgisi **AÇIK** — [S20](BELIRSIZLIK_KAYDI.md#s20), [S21](BELIRSIZLIK_KAYDI.md#s21) |
| GİB / vergi dairesi | — (stopaj oranını muhasebe girer) | — (kesinti özeti muhasebeye verilir; beyan sistem dışında) | Müstahsil makbuzu **AÇIK** — [S23](BELIRSIZLIK_KAYDI.md#s23); oranlar [S8](BELIRSIZLIK_KAYDI.md#s8) |
| Ticaret borsası | — (borsa tescil oranını muhasebe girer) | — | Oranın tarihi [S14](BELIRSIZLIK_KAYDI.md#s14); tescil sistem dışında |
| Sistem yöneticisi | Kullanıcı ekleme, rol ve aktiflik değişikliği, parola sıfırlama; anlık yedek isteği | Kullanıcı listesi, İşlem Günlüğü, yedek dosyası (`.db`) | [K54](KARARLAR.md#k54)–[K56](KARARLAR.md#k56); rol dağılımı VARSAYIM — [S22](BELIRSIZLIK_KAYDI.md#s22); yedek sıklığı [S37](BELIRSIZLIK_KAYDI.md#s37); geri yükleme sistem dışında |
| Gizli kabul testleri (HTTP istemcisi) | JSON istekleri (`/api/...`, sayılar metin) | JSON yanıtlar; hata gövdesi `{kod, mesaj, alan}` (400/404/422) | Çağırma biçimi VARSAYIM (DOĞRULANMALI) — [S2](BELIRSIZLIK_KAYDI.md#s2); resmî sözleşme AÇIK — [S1](BELIRSIZLIK_KAYDI.md#s1) |

---

## 3. Kullanım senaryoları

Biçim Cockburn şablonudur. **Ana akış** her şeyin yolunda gittiği yoldur.
**Alternatif akışlar** ana akıştaki adımın numarasıyla yazılır: "3a" = 3.
adımda olabilecek ilk sapma. Hata kodlarının hepsi kodda vardır ve testlerle
doğrulanır (bkz. [KABUL_KRITERLERI.md](KABUL_KRITERLERI.md)).

Ortak kural: bir iş kuralı çiğnenirse sistem **hiçbir şey kaydetmez** ve
yalnızca **ilk** çiğnenen kuralı bildirir (422, [Gİ-22](GEREKSINIMLER.md),
[K22](KARARLAR.md#k22)); okunamayan bir değer (ör. binlik ayırıcılı sayı)
400 `GECERSIZ_ISTEK` döner ([K46](KARARLAR.md#k46)).

### SEN-1 · Kantar fişi kesme

- **Birincil aktör:** Kantar görevlisi
- **Kapsam / gereksinim:** [Gİ-04](GEREKSINIMLER.md), [Gİ-06](GEREKSINIMLER.md), [Gİ-22](GEREKSINIMLER.md); [K35](KARARLAR.md#k35)
- **Ön koşul:** Üretici sistemde kayıtlı ([Gİ-01](GEREKSINIMLER.md)). Kamyon kantarda tartılmış, görevli göstergedeki brüt ağırlığı ve toplam darayı biliyor.
- **Ana akış:**
  1. Görevli Kantar ekranında üreticiyi seçer.
  2. Sistem bu üreticinin bugün kaç kez tartıldığını gösterir (önizleme; hiçbir şey kaydetmez).
  3. Görevli brüt kg ve dara kg'ı (toplam) yazar; isteğe bağlı plaka/parti no ekler.
  4. Sistem tartım netini (brüt − dara) önizler; hiçbir şey kaydetmez.
  5. Görevli "Kaydet"e basar.
  6. Sistem kuralları denetler (brüt > 0, dara ≥ 0, dara < brüt), tartım zamanını sunucu saatinden alır (saniyeye kırpılmış, Türkiye saati) ve fişi kaydeder.
  7. Sistem fiş numarasını, tartım netini, durumu "Kalite Bekliyor" ve işlem özetini gösterir; özet İşlem Günlüğü'ne yazılır.
- **Son koşul:** Bir yeni fiş vardır; durum geçmişinde "Tartıldı" ve "Kalite Bekliyor" satırları aynı zamanla durur. Depo stoku değişmez (giriş kalite analizinde olur, [K40](KARARLAR.md#k40)). Hata olduysa hiçbir fiş eklenmemiştir.
- **Alternatif akışlar:**
  - **1a.** Üretici listede yoktur → görevli önce Üretici ekranından kaydeder (KS dışı, [Gİ-01](GEREKSINIMLER.md)). API'ye olmayan bir üretici no gelirse 422 `URETICI_BULUNAMADI`, `alan: "ureticiId"`; fiş yazılmaz.
  - **2a.** Üretici bugün zaten tartılmıştır → sistem önceki tartım sayısını gösterir; yeni tartım **ayrı bir fiş** olur, birleştirilmez. VARSAYIM (DOĞRULANMALI) — [S15](BELIRSIZLIK_KAYDI.md#s15); ekranda "müşteri onayına tabi" notu.
  - **3a.** Brüt 0 ya da eksi → 422 `BRUT_SIFIR_VEYA_EKSI`, `alan: "brut"`; fiş yazılmaz.
  - **3b.** Dara eksi → 422 `DARA_EKSI`, `alan: "dara"`.
  - **3c.** Dara brüte eşit ya da büyük (ör. brüt 100, dara 150) → 422 `DARA_BRUTTEN_BUYUK_VEYA_ESIT`, `alan: "dara"`; fiş sayısı değişmez.
  - **3d.** Brüt binlik ayırıcıyla (`"1.250,5"`) ya da 3'ten fazla ondalıkla (`"100.1234"`) yazılır → 400 `GECERSIZ_ISTEK`, `alan: "brut"`. Ondalık ayırıcı olarak `,` ve `.` kabul edilir. VARSAYIM (DOĞRULANMALI) — [S1](BELIRSIZLIK_KAYDI.md#s1), [S5](BELIRSIZLIK_KAYDI.md#s5).
  - **3e.** Dara "çuval sayısı × çuval darası" olarak bilinmektedir → sistem çarpmaz; görevli toplamı girer. VARSAYIM (DOĞRULANMALI) — [S4](BELIRSIZLIK_KAYDI.md#s4).
  - **3f.** Brüt de dara da hatalıdır (brüt 0, dara −1) → yalnızca ilk kural (`BRUT_SIFIR_VEYA_EKSI`) bildirilir.
  - **7a.** Görevli kaydettikten sonra brütü yanlış yazdığını fark eder (1.250 yerine 12.500) → sistemde fiş iptali ya da düzeltmesi **yoktur**. **AÇIK** — [S24](BELIRSIZLIK_KAYDI.md#s24).
  - **7b.** *Aynı anda:* iki görevli aynı kamyonu yanlışlıkla iki kez kaydeder → sistem bunları aynı gün iki ayrı tartım sayar; mükerrer kaydı ayırt eden bir kural yoktur. **AÇIK** — [S15](BELIRSIZLIK_KAYDI.md#s15), [S24](BELIRSIZLIK_KAYDI.md#s24), [S32](BELIRSIZLIK_KAYDI.md#s32).
  - **7c.** Kantar fişinin üreticiye kâğıt olarak verilmesi istenir → fiş yazdırma yoktur. **AÇIK** — [S19](BELIRSIZLIK_KAYDI.md#s19) (GİO-02).

### SEN-2 · Kalite analizi girme

- **Birincil aktör:** Kalite kontrolcü / eksper
- **Kapsam / gereksinim:** [Gİ-05](GEREKSINIMLER.md), [Gİ-07](GEREKSINIMLER.md), [Gİ-19](GEREKSINIMLER.md); [K36](KARARLAR.md#k36), [K40](KARARLAR.md#k40)
- **Ön koşul:** Fiş "Kalite Bekliyor" durumundadır. Kalite sınıfı listesinde en az bir aktif sınıf vardır (TASLAK: 1. Sınıf Ana Çıtlak, 2. Sınıf, Kavlak, İç Fıstık — VARSAYIM (DOĞRULANMALI), [S6](BELIRSIZLIK_KAYDI.md#s6)).
- **Ana akış:**
  1. Eksper Kalite ekranında kalite bekleyen fişlerden birini seçer.
  2. Eksper numunede ölçtüğü nem oranını (%), yabancı madde oranını (%) ve kalite sınıfını girer.
  3. Sistem nem düşümünü, yabancı madde düşümünü ve kesin neti önizler; hiçbir şey kaydetmez. Örnek: tartım neti 1.234,567 kg, nem %12,50, yabancı madde %2 → düşümler 154,321 kg ve 24,691 kg, **kesin net 1.055,555 kg** (iki düşüm de aynı tabandan, zincirleme değil; her biri grama yuvarlanır — VARSAYIM (DOĞRULANMALI), [S4](BELIRSIZLIK_KAYDI.md#s4)).
  4. Eksper "Kaydet"e basar.
  5. Sistem tek işlemde üç şeyi yazar: kalite analizi, fişin yeni durumu "Kalite Belirlendi", depo girişi (kesin net, sınıf, tarih = fişin teslim günü).
  6. Sistem analizi, fiş durumunu ve işlem özetini (depo girişi miktarı dahil) gösterir.
- **Son koşul:** Fiş "Kalite Belirlendi"; fişin tek bir analizi ve tek bir depo girişi vardır; stok kesin net kadar artmış, "kantarda bekleyen" tartım neti kadar azalmıştır. Hata olduysa üçünden hiçbiri yazılmamıştır.
- **Alternatif akışlar:**
  - **1a.** Fişin analizi zaten var (fiş "Kalite Bekliyor" değil) → 422 `FIS_KALITE_BEKLEMIYOR`, `alan: "fisId"`; ikinci analiz ve ikinci depo girişi oluşmaz.
  - **1b.** Fiş numarası yok → 422 `FIS_BULUNAMADI`, `alan: "fisId"`.
  - **2a.** Sınıf kodu yok ya da pasif (ör. `A_PLUS`) → 422 `KALITE_SINIFI_BULUNAMADI`, `alan: "kaliteSinifiKodu"`; hiçbir şey yazılmaz.
  - **2b.** Oran 0–100 dışında (ör. nem 120) ya da 2'den fazla ondalıklı → 400 `GECERSIZ_ISTEK`, `alan: "nemOrani"` (ya da `yabanciMaddeOrani`).
  - **2c.** Teslimatın bir kısmı bir sınıf, kalanı başka sınıftır (700 kg A + 300 kg B) → sistem bölmeyi desteklemez. **AÇIK** — [Gİ-08](GEREKSINIMLER.md), [S6](BELIRSIZLIK_KAYDI.md#s6).
  - **2d.** Çürük oranı ayrıca ölçülmüştür → ayrı alan yoktur; çürük yabancı madde oranına dahil sayılır. VARSAYIM (DOĞRULANMALI) — [S17](BELIRSIZLIK_KAYDI.md#s17).
  - **3a.** Düşümlerden sonra net 0 ya da eksi kalır (ör. nem %60 + yabancı madde %40) → 422 `NET_AGIRLIK_SIFIR_VEYA_EKSI`; analiz, depo girişi ve durum değişikliği yazılmaz. Net tam 0'ın da geçersiz sayılması VARSAYIM (DOĞRULANMALI) — [S4](BELIRSIZLIK_KAYDI.md#s4).
  - **5a.** Fiş gece (23:50) tartılmış, analiz ertesi gün girilmiştir → depo girişinin tarihi analiz günü değil **tartım günüdür**.
  - **5b.** *Aynı anda:* iki eksper aynı fişin analizini aynı anda kaydeder → iş akışı denetiminden sonra veritabanındaki "fiş başına bir analiz" kısıtı ikinci yazmayı reddeder (`SqliteAltyapiTest.veritabani_olmayanUreticiyeFis_ayniFiseIkinciAnaliz_ayniKimlikNo_reddedilir`). İkinci istek 409 `KAYIT_CAKISMASI` alır ve hiçbir şey yazılmaz (`HataYakalayiciTest.kisitIhlali409VeTekBicim`); yarışın kendisi test edilmedi. **AÇIK** — [S32](BELIRSIZLIK_KAYDI.md#s32).
  - **6a.** Eksper analizi yanlış girdiğini fark eder → analiz ve depo girişi değiştirilemez, silinemez. **AÇIK** — [S29](BELIRSIZLIK_KAYDI.md#s29), [S24](BELIRSIZLIK_KAYDI.md#s24).

### SEN-3 · Fiş fiyatlandırma

- **Birincil aktör:** Fiyat belirleyen kişi (muhasebe ya da yönetim — kim olduğu **AÇIK**, [S22](BELIRSIZLIK_KAYDI.md#s22))
- **Kapsam / gereksinim:** [Gİ-09](GEREKSINIMLER.md), [Gİ-10](GEREKSINIMLER.md), [Gİ-11](GEREKSINIMLER.md); [K37](KARARLAR.md#k37)
- **Ön koşul:** Fiş "Kalite Belirlendi" durumundadır (sınıfı ve kesin neti bellidir). Fişin teslim günü için o sınıfın günlük fiyatı girilmiştir (Gİ-09).
- **Ana akış:**
  1. Kullanıcı Fiyat ekranında "fiyat bekleyen fişler" listesini açar.
  2. Sistem her fiş için **teslim gününün**, fişin **sınıfının** fiyatıyla tutar önizlemesini gösterir; fiyatı olmayan fişte nedeni (`FIYAT_BULUNAMADI`) yazar. Hiçbir şey kaydetmez.
  3. Kullanıcı bir fişin "Fiyatlandır" düğmesine basar.
  4. Sistem tutarı kesin net kg × birim fiyat olarak hesaplar ve kuruşa **bir kez** yuvarlar (123,456 kg × 285,50 TL/kg = 35.246,688 → **35.246,69 TL**; yarım kuruş yukarı — VARSAYIM (DOĞRULANMALI), [S9](BELIRSIZLIK_KAYDI.md#s9)).
  5. Sistem tek işlemde fiş fiyatı kaydını yazar ve fişi "Fiyatlandı" durumuna geçirir.
  6. Sistem fiyat kaydını (fiyat tarihi, sınıf, net, birim fiyat, tutar), yeni durumu ve işlem özetini gösterir.
- **Son koşul:** Fiş "Fiyatlandı"; fişin tutarı sabitlenmiştir — günlük fiyat sonradan değişse bile değişmez ([S26](BELIRSIZLIK_KAYDI.md#s26)). Fiş artık ödemeye girebilir.
- **Alternatif akışlar:**
  - **2a.** Teslim günü için o sınıfın fiyatı yoktur → `FIYAT_BULUNAMADI` (fiyatlandırma isteğinde 422, `alan: "fisId"`); **önceki güne bakılmaz**, fiş "Kalite Belirlendi" kalır. Kullanıcı önce o güne fiyat girer (2b), sonra 3. adıma döner. VARSAYIM (DOĞRULANMALI) — [S7](BELIRSIZLIK_KAYDI.md#s7).
  - **2b.** Kullanıcı günlük fiyat girer: aynı gün ve sınıf için fiyat zaten varsa → 422 `FIYAT_ZATEN_GIRILMIS`, `alan: "tarih"`; ilk fiyat kalır. VARSAYIM (DOĞRULANMALI) — [S16](BELIRSIZLIK_KAYDI.md#s16), [S26](BELIRSIZLIK_KAYDI.md#s26).
  - **2c.** Birim fiyat 0, eksi ya da 2'den fazla ondalıklı (285,505) → 400 `GECERSIZ_ISTEK`, `alan: "birimFiyat"`; tarih `YYYY-AA-GG` değilse `alan: "tarih"`.
  - **2d.** Fiyat girilen sınıf yok ya da pasif → 422 `KALITE_SINIFI_BULUNAMADI`.
  - **3a.** Fiş zaten fiyatlanmıştır → 422 `FIS_FIYAT_BEKLEMIYOR`; ikinci fiyat kaydı oluşmaz.
  - **3b.** Fişin kalitesi henüz belirlenmemiştir → 422 `FIS_FIYAT_BEKLEMIYOR`.
  - **3c.** Fiş numarası yok → 422 `FIS_BULUNAMADI`.
  - **4a.** Fiyat gün içinde değişmiştir (14:00'te 280'den 290'a) → desteklenmez; günde tek fiyat vardır. **AÇIK** — [S16](BELIRSIZLIK_KAYDI.md#s16).
  - **5a.** *Aynı anda:* iki kullanıcı aynı fişi aynı anda fiyatlandırır → veritabanında "fiş başına bir fiyat" kısıtı vardır (`fis_fiyati.fis_id UNIQUE`). İkinci istek 409 `KAYIT_CAKISMASI` alır ve hiçbir şey yazılmaz (`HataYakalayiciTest.kisitIhlali409VeTekBicim`); yarışın kendisi test edilmedi. **AÇIK** — [S32](BELIRSIZLIK_KAYDI.md#s32).
  - **6a.** Yanlış fiyatla (258,50 yerine 285,50) fişler fiyatlandırılmıştır → fiyat ve fiş fiyatı düzeltilemez. **AÇIK** — [S26](BELIRSIZLIK_KAYDI.md#s26).

### SEN-4 · Üretici ödemesini hesaplayıp kaydetme

- **Birincil aktör:** Muhasebe / ödeme görevlisi
- **Kapsam / gereksinim:** [Gİ-12](GEREKSINIMLER.md)–[Gİ-17](GEREKSINIMLER.md), kısmen [Gİ-18](GEREKSINIMLER.md); [K16](KARARLAR.md#k16), [K38](KARARLAR.md#k38), [K39](KARARLAR.md#k39)
- **Ön koşul:** Üretici kayıtlıdır ve "Fiyatlandı" durumunda en az bir fişi vardır. Ödeme gününde geçerli kesinti oranları girilmiştir (girilmemişse kesinti 0 olur). Ödeme tarihi bugündür (sunucu saati; VARSAYIM (DOĞRULANMALI), [S11](BELIRSIZLIK_KAYDI.md#s11)).
- **Ana akış:**
  1. Görevli Ödeme ekranında üreticiyi seçer.
  2. Sistem hesap özetini (ödenecek fiş sayısı, bekleyen fiş sayısı, açık avans) ve bu ödemeye **girmeyen** fişleri nedeniyle (ör. "Kalite analizi yapılmadı") gösterir.
  3. Görevli "Önizle"ye basar.
  4. Sistem dökümü hesaplar, kaydetmez: her fişin tutarı → ödeme brütü → kesintiler (ödeme günündeki oranla, brüt üzerinden, her tür için bir kez) → net alacak → avans mahsubu (en eski avanstan başlayarak) → net ödeme (en az 0).
  5. Görevli "Kaydet"e basar.
  6. Sistem tek işlemde ödeme kaydını (durum "hesaplandı") yazar, ödemeye giren fişleri "Ödemeye Hazır" yapar, mahsup edilen avans tutarlarını kaydeder.
  7. Sistem ödeme kaydını ve işlem özetini gösterir.
- **Son koşul:** Bir ödeme kaydı vardır; dökümündeki satırların toplamı net ödemeye kuruşu kuruşuna eşittir. Ödemeye giren fişler "Ödemeye Hazır"dır ve bir daha ödemeye girmez. Açık avans mahsup kadar azalmıştır. **Para üreticiye aktarılmamıştır**: havale sistem dışındadır.
- **Alternatif akışlar:**
  - **1a.** Üretici numarası yok → 422 `URETICI_BULUNAMADI` (önizleme, hesap özeti, bekleyen fişler ve kayıt için); "0 TL" dönmez ([K46](KARARLAR.md#k46)).
  - **1b.** İstekte üretici numarası hiç yok → 400 `GECERSIZ_ISTEK`, `alan: "ureticiId"`.
  - **2a.** Üreticinin "Fiyatlandı" fişi yoktur → hesap özetinde net ödeme boş, nedeni açıklamada; önizleme ve kayıt 422 `ODENECEK_FIS_YOK`, `alan: "ureticiId"`.
  - **2b.** Bazı fişlerin kalitesi ya da fiyatı belirlenmemiştir → o fişler bu ödemeye girmez, bekler; ekranda nedeniyle listelenir. VARSAYIM (DOĞRULANMALI) — [S11](BELIRSIZLIK_KAYDI.md#s11).
  - **4a.** Kesintilerin toplamı ödeme brütünü aşar → 422 `KESINTI_TOPLAMI_BRUTU_ASIYOR`; ödeme yazılmaz, fişlerin durumu değişmez.
  - **4b.** Açık avans alacaktan büyüktür (alacak 8.000 TL; Mart 6.000 + Mayıs 4.000 TL avans) → net ödeme **0 TL**; Mart avansı kapanır, Mayıs avansından 2.000 TL açık kalır ve sonraki ödemede düşülür. VARSAYIM (DOĞRULANMALI) — [S10](BELIRSIZLIK_KAYDI.md#s10).
  - **4c.** Aynı gün verilmiş iki avans vardır → küçük avans numaralı olan önce mahsup edilir. VARSAYIM (DOĞRULANMALI) — [S10](BELIRSIZLIK_KAYDI.md#s10).
  - **5a.** Görevli bazı fişleri seçip kısmi ödeme yapmak ister → desteklenmez; "Fiyatlandı" fişlerin hepsi tek seferde ödenir. **AÇIK** — [S11](BELIRSIZLIK_KAYDI.md#s11).
  - **6a.** Aynı üretici için hemen ikinci kez "Kaydet" → 422 `ODENECEK_FIS_YOK`; ikinci ödeme oluşmaz.
  - **6b.** Net ödeme 0 TL çıkar → ödeme kaydı yine oluşur ve fişler kapanır. VARSAYIM (DOĞRULANMALI) — [S10](BELIRSIZLIK_KAYDI.md#s10), [S20](BELIRSIZLIK_KAYDI.md#s20).
  - **6c.** *Aynı anda:* iki görevli aynı üreticinin ödemesini aynı anda kaydeder → veri katmanında bir fiş iki ödemeye giremez (`KayitlarSozlesmeTest.sqlite_ayniFisIkiOdemeyeGiremez`). İkinci istek 409 `KAYIT_CAKISMASI` alır ve hiçbir şey yazılmaz (`HataYakalayiciTest.kisitIhlali409VeTekBicim`); yarışın kendisi test edilmedi. **AÇIK** — [S32](BELIRSIZLIK_KAYDI.md#s32).
  - **7a.** Ödeme onaylanmalı, "ödendi" işaretlenmeli ya da iptal edilmelidir → sistemde yoktur; ödemenin tek durumu "hesaplandı"dır. **AÇIK** — [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28).

---

## 4. Kalite senaryoları

Her senaryo dört soruyla yazılır (Hafta 5): **Ne zaman?** (hangi koşulda),
**Ne olunca?** (tetikleyen olay), **Sistem ne yapmalı?**, **Ne kadar iyi?**
(ölçülebilir hedef). Hedef sayılar [GEREKSINIMLER.md](GEREKSINIMLER.md)
Bölüm 2'deki GİO satırlarından alınmıştır; müşteri bu sayıların hiçbirini
henüz vermedi, bu yüzden hepsi **VARSAYIM (DOĞRULANMALI)** ya da **AÇIK**tır
([S19](BELIRSIZLIK_KAYDI.md#s19)). Her satır ISO/IEC 25010 niteliğine
bağlanır ve nasıl doğrulandığı yazılır ("ölçülmedi" = bugün kanıt yok).

### KAL-1 · Ödeme tutarı elle hesapla aynı — [GİO-01](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Muhasebe bir üreticinin ödemesini hesaplarken. |
| Ne olunca? | Üreticinin iki fişi 10,25 TL ve 10,25 TL; stopaj %2; 5,00 TL açık avans var. |
| Sistem ne yapmalı? | Dökümü göstermeli: ödeme brütü 20,50 TL; stopaj 0,41 TL (brüt üzerinden bir kez, fiş başına değil); net alacak 20,09 TL; mahsup 5,00 TL; net ödeme 15,09 TL. Satırların toplamı net ödemeye eşit olmalı. |
| Ne kadar iyi? | Elle hesapla fark **0 kuruş**; para hesabında kayan nokta yok (KS-01). VARSAYIM (DOĞRULANMALI). Müşterinin "örnek fiş seti" henüz yok — **AÇIK** ([S19](BELIRSIZLIK_KAYDI.md#s19)). |
| ISO/IEC 25010 | **İşlevsel uygunluk** (işlevsel doğruluk) |
| Nasıl doğrulanır? | `OdemeHesaplayiciTest.kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit`, `KesintiHesaplayiciTest.kabulOrnegi_gi14_brutUzerindenBirKezYuvarlanir`, `ParaTest.toplamaKayanNoktaHatasiYapmaz`, HTTP üzerinden `OdemeControllerTest.onizleme_kaydetmez_dokumSatirlariNetOdemeyeEsit` |

### KAL-2 · Kantarda kuyruk oluşmaz — [GİO-02](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Hasadın en yoğun gününde, kantar önünde kamyonlar beklerken (kaç kamyon? **AÇIK** — [S19](BELIRSIZLIK_KAYDI.md#s19)). |
| Ne olunca? | Kantar görevlisi brüt ve darayı girip "Kaydet"e basar. |
| Sistem ne yapmalı? | Fişi kaydedip fiş numarasını ve tartım netini göstermeli. |
| Ne kadar iyi? | Sistem yanıtı **≤ 2 sn** (%95'lik dilim, tek kullanıcı, yerel ağ); fişin kaydı ve yazdırılması **≤ 30 sn**. VARSAYIM (DOĞRULANMALI). Fiş yazdırma sistemde yok — **AÇIK**. |
| ISO/IEC 25010 | **Performans verimliliği** (zaman davranışı) |
| Nasıl doğrulanır? | **Ölçülmedi.** Yanıt süresini ölçen bir test ya da yük denemesi yok. |

### KAL-3 · Kaydedilen veri kaybolmaz, yarım kayıt kalmaz — [GİO-05](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Bir ödeme (ödeme + fiş durumları + avans mahsupları) ya da kalite analizi (analiz + fiş durumu + depo girişi) kaydedilirken; ya da uygulama kapatılıp yeniden açılınca. |
| Ne olunca? | Kaydın ortasında bir hata olur (ör. veritabanı bir satırı reddeder) ya da program kapanır. |
| Sistem ne yapmalı? | Bir iş akışının tüm değişikliklerini tek işlemde yazmalı: ya hepsi ya hiçbiri. Kaydı onaylanmış veri yeniden açılışta yerinde olmalı. |
| Ne kadar iyi? | Yarım kalan kayıt **0**; kapat-aç sonrası kayıt kaybı **0**. Günlük yedek ve geri yükleme **≤ 1 saat** — VARSAYIM (DOĞRULANMALI); günlük otomatik yedek ve anlık indirme var ([K56](KARARLAR.md#k56), [S37](BELIRSIZLIK_KAYDI.md#s37)), geri yükleme elle ve ölçülmedi. |
| ISO/IEC 25010 | **Güvenilirlik** (hata toleransı, kurtarılabilirlik) |
| Nasıl doğrulanır? | `KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz`, `SqliteAltyapiTest.tekIslem_hatadaHepsiGeriAlinir_basariliysaKalir_icIceKatilir`, `SqliteAltyapiTest.dosyadakiVeritabani_kapanipAcilincaVeriDurur`, HTTP üzerinden `KaliciVeritabaniTest.ikinciAcilis_kayitDurur_taslakTekrarYuklenmez`. Gerçek elektrik kesintisi ve yedekten dönüş **ölçülmedi**. |

### KAL-4 · Yeni kesinti oranı kod değiştirmeden girilir — [GİO-07](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Borsa tescil oranı 1 Ocak'ta %0,20'den %0,30'a çıktığında (ya da yeni bir kesinti türü geldiğinde). |
| Ne olunca? | Muhasebe eski oranı "Bitir" ile 31 Aralık'ta kapatır, yeni oranı 1 Ocak'tan başlatır. |
| Sistem ne yapmalı? | Ödeme gününde geçerli oranı kullanmalı: 28 Aralık'taki ödemede %0,20, 5 Ocak'takinde %0,30 (100.000 TL'de 200 TL / 300 TL). |
| Ne kadar iyi? | Yeni oran için **0** satır kod değişikliği. Yuvarlama yöntemi değişirse **1** sabit (`Para.YUVARLAMA_KURALI`) değişir. |
| ISO/IEC 25010 | **Bakım yapılabilirlik** (değiştirilebilirlik) |
| Nasıl doğrulanır? | `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran`, `KesintiHesaplayiciTest.kabulOrnegi_gi14_odemeGunununOraniUygulanir`; satır sayıları [SAVUNMA_REHBERI.md](SAVUNMA_REHBERI.md) Prova 4 (yeni kesinti türü) ve Prova 2 (yuvarlama) ile **elle ölçüldü**, otomatik test değil. |

### KAL-5 · Üreticinin kişisel verisi dışarıya tam çıkmaz — [GİO-09](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Herhangi bir ekran ya da istemci üretici bilgisi istediğinde. |
| Ne olunca? | `GET /api/ureticiler` çağrılır. |
| Sistem ne yapmalı? | Kimlik numarasını `100******46`, IBAN'ı `TR46 **** 1001` biçiminde maskeli vermeli; tam değer hiçbir yanıtta yer almamalı. |
| Ne kadar iyi? | Tam kimlik no / IBAN içeren yanıt **0** ([K34](KARARLAR.md#k34), VARSAYIM (DOĞRULANMALI)). Hangi rolün tam veriyi göreceği ve saklama süresi **AÇIK** (kullanıcı girişi K54 ile geldi) — [S21](BELIRSIZLIK_KAYDI.md#s21), [S22](BELIRSIZLIK_KAYDI.md#s22). |
| ISO/IEC 25010 | **Güvenlik** (gizlilik) |
| Nasıl doğrulanır? | `UreticiControllerTest.taslakUreticilerYuklenirVeMaskeliListelenir`, `KimlikNoTest.maskelemeOrtayiGizler`, `IbanTest.maskeleme`. Rol kısıtı (403 `YETKI_YOK`, oturumsuz 401) `OturumVeYetkiTest` ile sınanır ([K54](KARARLAR.md#k54)); tam veriyi hangi rolün göreceği AÇIK ([S21](BELIRSIZLIK_KAYDI.md#s21)). |

### KAL-6 · Sonuç bilgisayarın yerel ayarına bağlı değil — [GİO-06](GEREKSINIMLER.md)

| Soru | Cevap |
|---|---|
| Ne zaman? | Sistem Türkçe (`tr-TR`) yerel ayarlı bir bilgisayarda çalıştığında. |
| Ne olunca? | Bir tutar ya da ağırlık metne çevrilir (ör. 285,5 TL/kg). |
| Sistem ne yapmalı? | Her bilgisayarda aynı metni üretmeli: `"285.50 TL/kg"`; tarih yerine enjekte edilen saat kullanılmalı ([K7](KARARLAR.md#k7)). |
| Ne kadar iyi? | `tr-TR` ile varsayılan ayar arasında fark **0**; `.\mvnw.cmd verify` tüm testleri geçirir. |
| ISO/IEC 25010 | **Taşınabilirlik** (uyarlanabilirlik) ve **Bakım yapılabilirlik** (test edilebilirlik) |
| Nasıl doğrulanır? | `ParaTest.toString_turkceYerelAyardaDaNoktaKullanir`, `AgirlikTest.toString_kulturdenBagimsizVeUcOndalikli`, `BirimFiyatTest.toString_kulturdenBagimsiz` |

### KAL-7 · API, belgelenen sözleşmeden sapmaz — [Gİ-23](GEREKSINIMLER.md), KS-03, KS-04

| Soru | Cevap |
|---|---|
| Ne zaman? | Gizli kabul testleri sistemi HTTP ile çağırdığında. |
| Ne olunca? | Bir uç nokta eklenir, adı değişir ya da yeni bir hata kodu çıkar. |
| Sistem ne yapmalı? | Her uç nokta ve her hata kodu [API_SOZLESMESI.md](API_SOZLESMESI.md)'de yazılı olmalı; hata gövdesi her yerde `{kod, mesaj, alan}` olmalı. |
| Ne kadar iyi? | Belge ile kod arasında fark **0** uç nokta, **0** hata kodu. Resmî sözleşmeyle uyum **AÇIK** — sözleşme verilmedi ([S1](BELIRSIZLIK_KAYDI.md#s1)). |
| ISO/IEC 25010 | **Uyumluluk** (birlikte çalışabilirlik) |
| Nasıl doğrulanır? | `ApiSozlesmesiTest.herUcNoktaBelgede_belgedekiHerUcNoktaKodda`, `ApiSozlesmesiTest.herHataKoduBelgede_alanVeDurumKodlaAyni`, `HataYanitlariTest.eksikSorguParametresi_400_alanParametreAdi` |

### Yazılamayan / ölçülemeyen kalite senaryoları

| Nitelik | GİO | Neden yazılamadı | Kayıt |
|---|---|---|---|
| Zamanlılık ("ödeme zamanında") | GİO-03 | "N iş günü" sayısı verilmedi; sistemde ödeme süresini izleyen bir şey yok. | **AÇIK** — [S19](BELIRSIZLIK_KAYDI.md#s19), [S11](BELIRSIZLIK_KAYDI.md#s11) |
| Kullanılabilirlik ("kullanıcı dostu") — ISO: **Kullanılabilirlik** | GİO-04 | Hedef (15 dakikalık tanıtım, ≤ 5 alan) VARSAYIM (DOĞRULANMALI); kullanıcıyla deneme yapılmadı. Fiş isteğinde 4 alan var (`ureticiId`, `brut`, `dara`, `plakaVeyaPartiNo`), ama ekran sayımı ve eğitim süresi **ölçülmedi**. | [S19](BELIRSIZLIK_KAYDI.md#s19) |
| İzlenebilirlik (ödeme sonrası düzeltmenin izi) | GİO-08 | Düzeltme akışının kendisi yok. | **AÇIK** — [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28) |
| Eşzamanlı kullanım (birden çok görevli aynı kayıt üzerinde) | — | Hiçbir GİO bunu söylemiyor; veritabanı kısıtları son güvenlik ağı; ihlal 409 `KAYIT_CAKISMASI` (SEN-2 5b, SEN-3 5a, SEN-4 6c). Kaç kişinin aynı anda çalışacağı bilinmiyor. | **AÇIK** — [S32](BELIRSIZLIK_KAYDI.md#s32) |
