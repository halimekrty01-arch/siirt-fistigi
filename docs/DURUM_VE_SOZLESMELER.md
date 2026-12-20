# Durumlar ve Sözleşmeler — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Ders: **Hafta 6 — Formale Doğru.** Bu belge, sistemin bugün **kodda ne yaptığını**
üç biçimsel araçla yazar: **durum makinesi** (bir kantar fişi hangi sırayla
hangi hâllere girer), **sözleşmeler** (her önemli işlem neyi ister, neyi söz
verir, neye dokunmaz) ve **sistem değişmezleri** (her an doğru olması
gerekenler).

**Kural:** Burada yazan her şey koddan okunmuştur; yeni kural uydurulmamıştır.
Kodda olmayan ya da müşteriye sorulmamış her şey **AÇIK** ya da
**VARSAYIM (DOĞRULANMALI)** olarak işaretlenir ve bir belirsizlik kaydına (Sxx)
bağlanır ([K26](KARARLAR.md#k26)). Kod değişirse bu belge de değişir. Test
adları `grep` ile tek tek doğrulanmıştır (2026-12-18); testi olmayan yer
**"yok — eksik"** diye açıkça yazılmıştır, gizlenmemiştir.

Kısaltma: `cekirdek/…` = `cekirdek/src/main/java/siirtfistik/cekirdek/…`.
Testler aynı paketin `src/test/java` klasöründedir.

---

## 1. Nasıl okunur?

Bir kantar fişi, kantardan çıktığı andan ödemeye girene kadar birkaç
**hâlden** geçer. Bu hâllerin her birine **durum** denir (ör. "Kalite
Bekliyor"). Fişi bir durumdan ötekine geçiren şeye **olay** denir (ör. "kalite
analizi kaydedildi"). Bazı olaylar ancak bir şart sağlanırsa geçişe yol açar;
bu şarta **koşul** (bekçi) denir ve köşeli parantezle yazılır:

```
olay [koşul]
fiyatlandır [teslim gününde sınıfın fiyatı var]
```

Okunuşu: "*fiyatlandır* olayı geldiğinde, **eğer** teslim gününde sınıfın
fiyatı varsa, fiş bir sonraki duruma geçer; yoksa hiçbir şey değişmez ve
sistem bir hata kodu söyler."

Gösterim:

| İşaret | Anlamı |
|--------|--------|
| `●` | Başlangıç: fiş henüz yok. |
| `◉` | Son durum: bu durumdan bugün hiçbir yere gidilmez. |
| `[koşul]` | Geçişin olması için doğru olması gereken şart. |
| `—` | Bu durumda bu olay **bilinçli olarak yok sayılır**: sistem reddeder ya da görmezden gelir, hiçbir kayıt değişmez. |
| `?` | **Kimse karar vermemiş.** Müşteriye sorulacak; S numarası yanında. |

**Neden diyagram yetmez, tablo gerekir?** Diyagram yalnızca **aklımıza gelen**
geçişleri gösterir: oku çizmediğimiz bir olay diyagramda hiç görünmez, eksik
olduğunu da fark etmeyiz. Tablo ise her **durum × olay** çiftine bir hücre
ayırır; boş hücre bırakılamaz. Böylece "Ödemeye Hazır bir fiş için iptal
isteği gelirse ne olur?" gibi **hiç düşünmediğimiz** sorular kendiliğinden
ortaya çıkar. Bu belgedeki `?` hücrelerinin hepsi böyle bulundu.

---

## 2. Kantar fişi durum makinesi

### 2.1 Durumlar

Durumlar `cekirdek/model/FisDurumu.java` enum'undadır; hangi durumdan hangisine
gidileceği ise `cekirdek/kurallar/FisDurumGecisi.java` içindeki **açık
tablodadır** (`GECISLER`). Enum'daki yazılış sırasının hiçbir anlamı yoktur
([K44](KARARLAR.md#k44)).

| Durum (kodda) | Ekrandaki adı | Ne demek? | Kantarda bekliyor mu? (`kantardaBekliyor`) | Fiyat bekliyor mu? (`fiyatBekliyor`) |
|---|---|---|---|---|
| `TARTILDI` | Tartıldı | Kantarda brüt ve dara alındı. **Ara durum:** aynı anda "Kalite Bekliyor"a geçilir; kayıtta hiçbir fiş bu durumda kalmaz, yalnızca geçmişinde görünür. | evet | evet |
| `KALITE_BEKLIYOR` | Kalite Bekliyor | Nem, yabancı madde ve sınıf girilmesini bekliyor. | evet | evet |
| `KALITE_BELIRLENDI` | Kalite Belirlendi | Kalite analizi girildi, kesin net hesaplandı, fıstık depoya girdi ([K36](KARARLAR.md#k36), [K40](KARARLAR.md#k40)). | hayır | evet |
| `FIYATLANDI` | Fiyatlandı | Birim fiyat uygulandı, fiş tutarı sabitlendi ([K37](KARARLAR.md#k37)). Ödemeye girebilir. | hayır | hayır |
| `ODEMEYE_HAZIR` | Ödemeye Hazır | Bir ödeme kaydına girdi ([K39](KARARLAR.md#k39)). **Son durum** (`◉`). | hayır | hayır |

Son iki sütun, stok ekranının ve ödemenin sorduğu iki iş sorusunun
cevabıdır; her durum bunu kendi yapıcısında açıkça söyler. Test:
`FisDurumuTest.durumSorulari`.

> **VARSAYIM (DOĞRULANMALI) — [S24](BELIRSIZLIK_KAYDI.md#s24):** Durum listesi
> kullanıcı isteğinden alındı; "Kalite Belirlendi" sonradan eklendi (K36).
> **İptal, düzeltme ve "ödendi" durumu yoktur.**

### 2.2 Olaylar

Bir olay, bir iş akışının (`cekirdek/isakislari/…`) çağrılmasıdır. Fişin
durumunu değiştiren her iş akışı bunu **yalnızca**
`FisDurumGecisi.gecir(fis, hedef, zaman)` ile yapar; tablo dışı bir geçiş
istenirse `gecir` `DURUM_GECISI_GECERSIZ` fırlatır.

| Olay | Kodda | API | Fişe etkisi |
|---|---|---|---|
| **fiş kes** | `KantarTartimi.tart` | `POST /api/kantar-fisleri` | Yeni fiş: `●` → `TARTILDI` |
| **kaliteye geçiş (otomatik)** | `KantarTartimi.tart` içinde, aynı anda | — (kullanıcı tetiklemez) | `TARTILDI` → `KALITE_BEKLIYOR` |
| **kalite analizi kaydet** | `KaliteSiniflandirma.kaydet` | `POST /api/kalite-analizleri` | `KALITE_BEKLIYOR` → `KALITE_BELIRLENDI` (+ analiz + depo girişi) |
| **fiyatlandır** | `FisFiyatlandirma.fiyatlandir` | `POST /api/fis-fiyatlari` | `KALITE_BELIRLENDI` → `FIYATLANDI` (+ fiş fiyatı) |
| **ödeme kaydet** | `UreticiOdemesi.kaydet` | `POST /api/odemeler` | Üreticinin **bütün** `FIYATLANDI` fişleri → `ODEMEYE_HAZIR` (+ ödeme kaydı) |

Kodda **olmayan** ama sorulması kaçınılmaz üç olay da tabloya alındı (bkz.
§3): **iptal isteği**, **düzeltme (brüt/dara yanlış)**, **ödeme iptali**.

### 2.3 Diyagram

```mermaid
stateDiagram-v2
    [*] --> TARTILDI : fiş kes [üretici kayıtlı ve brüt > 0 ve 0 ≤ dara < brüt]
    TARTILDI --> KALITE_BEKLIYOR : kaliteye geçiş (otomatik, aynı anda)
    KALITE_BEKLIYOR --> KALITE_BELIRLENDI : kalite analizi kaydet [sınıf var ve aktif ve kesin net > 0]
    KALITE_BELIRLENDI --> FIYATLANDI : fiyatlandır [teslim gününde sınıfın fiyatı var]
    FIYATLANDI --> ODEMEYE_HAZIR : ödeme kaydet [kesintiler toplamı ≤ ödeme brütü]
    ODEMEYE_HAZIR --> [*]
```

Aynı makine düz metinle (Mermaid çizilmeyen ekranlar için):

```
  ●  (fiş yok)
  │
  │  fiş kes [üretici kayıtlı ve brüt > 0 ve 0 ≤ dara < brüt]
  ▼
TARTILDI
  │
  │  kaliteye geçiş (otomatik, aynı anda)
  ▼
KALITE_BEKLIYOR
  │
  │  kalite analizi kaydet [sınıf var ve aktif ve kesin net > 0]
  ▼
KALITE_BELIRLENDI
  │
  │  fiyatlandır [teslim gününde sınıfın fiyatı var]
  ▼
FIYATLANDI
  │
  │  ödeme kaydet [kesintiler toplamı ≤ ödeme brütü]
  ▼
ODEMEYE_HAZIR
  │
  ▼
  ◉  (bugünkü son durum; "ödendi" / iptal AÇIK — S20, S24, S28)
```

Koşullar, iş akışının hangi sırayla denetlediğine göre yazıldı; ilk çiğnenen
koşulun kodu bildirilir ([K22](KARARLAR.md#k22)). Bir koşul çiğnenirse **hiçbir
kayıt yazılmaz** ve fiş olduğu durumda kalır.

| Geçiş | Koşul (denetim sırasıyla) | Çiğnenirse kod | Koşulun kodda yeri |
|---|---|---|---|
| `●` → `TARTILDI` | üretici kayıtlı | `URETICI_BULUNAMADI` | `KantarTartimi.tart` |
| | brüt > 0 | `BRUT_SIFIR_VEYA_EKSI` | `NetAgirlikHesaplayici.tartimNeti` |
| | dara ≥ 0 | `DARA_EKSI` | aynı yer |
| | dara < brüt | `DARA_BRUTTEN_BUYUK_VEYA_ESIT` | aynı yer |
| `TARTILDI` → `KALITE_BEKLIYOR` | koşulsuz (aynı çağrıda) | — | `KantarTartimi.tart` |
| `KALITE_BEKLIYOR` → `KALITE_BELIRLENDI` | fiş var | `FIS_BULUNAMADI` | `KaliteSiniflandirma.kaydetIslemde` |
| | fiş `KALITE_BEKLIYOR` | `FIS_KALITE_BEKLEMIYOR` | aynı yer |
| | sınıf var ve aktif | `KALITE_SINIFI_BULUNAMADI` | aynı yer |
| | kesin net > 0 (net tam 0 da geçersiz — VARSAYIM, [S4](BELIRSIZLIK_KAYDI.md#s4)) | `NET_AGIRLIK_SIFIR_VEYA_EKSI` | `NetAgirlikHesaplayici.hesapla` |
| `KALITE_BELIRLENDI` → `FIYATLANDI` | fiş var | `FIS_BULUNAMADI` | `FisFiyatlandirma` |
| | fiş `KALITE_BELIRLENDI` | `FIS_FIYAT_BEKLEMIYOR` | `FisFiyatlandirma.hesapla` |
| | teslim (tartım) gününde fişin sınıfının fiyatı var (önceki güne bakılmaz — VARSAYIM, [S7](BELIRSIZLIK_KAYDI.md#s7)) | `FIYAT_BULUNAMADI` | `FiyatBelirlemeKurali.sec` |
| `FIYATLANDI` → `ODEMEYE_HAZIR` | üretici kayıtlı | `URETICI_BULUNAMADI` | `UreticiOdemesi.ureticiKayitli` |
| | üreticinin en az bir `FIYATLANDI` fişi var | `ODENECEK_FIS_YOK` | `UreticiOdemesi.odenecek` |
| | kesintiler toplamı ≤ ödeme brütü | `KESINTI_TOPLAMI_BRUTU_ASIYOR` | `KesintiHesaplayici.hesapla` |

---

## 3. Geçiş tablosu

Satırlar durumlar, sütunlar olaylardır. "fiş kes" sütunu yoktur, çünkü bu olay
var olan bir fişe değil, **yeni** bir fişe olur (her tartım yeni fiştir —
VARSAYIM, [S15](BELIRSIZLIK_KAYDI.md#s15)); onun geçişi `●` → `TARTILDI`
olarak §2.3'te yazılıdır.

Hücrelerde yalnızca üç tür vardır:
- **durum adı** = karar verilmiş geçiş (varsa `[koşul]` ile);
- **—** = bilinçli olarak yok sayılır: sistem reddeder ya da görmezden gelir,
  hiçbir şey değişmez (varsa bildirilen `IsKuraliKodu` yanında);
- **?** = kimse karar vermemiş → müşteri sorusu (S numarasıyla).

| Durum \ Olay | A. kaliteye geçiş (otomatik) | B. kalite analizi kaydet | C. fiyatlandır | D. ödeme kaydet | E. iptal isteği | F. düzeltme (brüt/dara yanlış) | G. ödeme iptali |
|---|---|---|---|---|---|---|---|
| `TARTILDI` | `KALITE_BEKLIYOR` (koşulsuz, aynı anda) | — `FIS_KALITE_BEKLEMIYOR` | — `FIS_FIYAT_BEKLEMIYOR` | — yok sayılır: ödemeye girmez, durumu değişmez | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | — fiş hiçbir ödemede değil; iptal uç noktası yok |
| `KALITE_BEKLIYOR` | — `DURUM_GECISI_GECERSIZ` | `KALITE_BELIRLENDI` [sınıf var ve aktif ve kesin net > 0] | — `FIS_FIYAT_BEKLEMIYOR` | — yok sayılır: ödemeye girmez | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | — fiş hiçbir ödemede değil |
| `KALITE_BELIRLENDI` | — `DURUM_GECISI_GECERSIZ` | — `FIS_KALITE_BEKLEMIYOR` (analiz bir kez girilir) | `FIYATLANDI` [teslim gününde sınıfın fiyatı var] | — yok sayılır: ödemeye girmez | ? [S24](BELIRSIZLIK_KAYDI.md#s24) (depo girişi ne olur: [S29](BELIRSIZLIK_KAYDI.md#s29)) | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | — fiş hiçbir ödemede değil |
| `FIYATLANDI` | — `DURUM_GECISI_GECERSIZ` | — `FIS_KALITE_BEKLEMIYOR` | — `FIS_FIYAT_BEKLEMIYOR` (fiyat bir kez uygulanır) | `ODEMEYE_HAZIR` [kesintiler toplamı ≤ ödeme brütü] | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | ? [S24](BELIRSIZLIK_KAYDI.md#s24) | — fiş hiçbir ödemede değil |
| `ODEMEYE_HAZIR` ◉ | — `DURUM_GECISI_GECERSIZ` | — `FIS_KALITE_BEKLEMIYOR` | — `FIS_FIYAT_BEKLEMIYOR` | — yok sayılır: ikinci kez ödenmez (başka ödenecek fiş yoksa `ODENECEK_FIS_YOK`) | ? [S24](BELIRSIZLIK_KAYDI.md#s24), [S28](BELIRSIZLIK_KAYDI.md#s28) | ? [S24](BELIRSIZLIK_KAYDI.md#s24), [S28](BELIRSIZLIK_KAYDI.md#s28) | ? [S28](BELIRSIZLIK_KAYDI.md#s28), [S20](BELIRSIZLIK_KAYDI.md#s20) |

**Sayım (5 durum × 7 olay = 35 hücre):**
- Karar verilmiş geçiş: **4** hücre (A, B, C, D sütunlarında birer tane) +
  tablonun dışında başlangıç geçişi `●` → `TARTILDI` = toplam **5 geçiş**.
- `—` hücresi: **20** (A: 4, B: 4, C: 4, D: 4, G: 4).
- **Geçiş tablosunda 11 adet ? hücresi var** (E: 5, F: 5, G: 1).

**Tablonun notları:**
1. **A sütunu** kullanıcıya açık bir olay değildir; yalnızca `KantarTartimi`
   tetikler. Diğer satırlardaki `—` hücrelerini doğrudan
   `FisDurumGecisi.gecir` reddeder (`DURUM_GECISI_GECERSIZ`).
2. **B ve C sütunlarında** iş akışı durumu `gecir`'den **önce** kendisi
   denetler ve kendi kodunu bildirir (`FIS_KALITE_BEKLEMIYOR`,
   `FIS_FIYAT_BEKLEMIYOR`); bu yüzden kullanıcı bu hücrelerde
   `DURUM_GECISI_GECERSIZ` görmez.
3. **D sütunu** üretici başına çalışır, fiş başına değil: `FIYATLANDI`
   olmayan fişler reddedilmez, **seçilmez**; durumları değişmez. Hiç
   `FIYATLANDI` fiş yoksa ödeme `ODENECEK_FIS_YOK` ile durur.
4. **G sütunundaki dört `—`**: ödemede olmayan bir fişin ödemesini iptal etmek
   anlamsızdır; ayrıca sistemde hiçbir iptal uç noktası yoktur. Bu bir
   müşteri kararı değil, olayın bu fişe ulaşamamasıdır.
5. **TARTILDI satırı** kuramsaldır: kayıtta hiçbir fiş bu durumda kalmaz
   (§2.1). Hücreler yine de doldurulur; durum ileride ara durum olmaktan
   çıkarsa (ör. "kaliteye gönder" elle yapılırsa, S24 yorum 2) davranış hazırdır.
6. Tabloya alınmayan ama **aynı türden** iki soru daha var: kalite analizi
   yanlış girildiyse düzeltme ([S29](BELIRSIZLIK_KAYDI.md#s29)) ve günlük
   fiyat yanlış girildiyse fiyatlanmış fişlerin tutarı
   ([S26](BELIRSIZLIK_KAYDI.md#s26)). İkisinde de bugünkü VARSAYIM:
   "değiştirilemez; düzeltme akışı AÇIK".

**`?` hücreleri için müşteri soruları** (senaryo soruları kayıtta tam hâliyle):
- **E / F ([S24](BELIRSIZLIK_KAYDI.md#s24)):** "Kantar görevlisi brütü 1.250
  yerine 12.500 yazdı ve fişi kaydetti. Fiş silinir mi, iptal edilip yenisi mi
  kesilir, yoksa düzeltilir mi? Bunu kim yapabilir, eski değer görünmeli mi?"
  Fiş kaliteden geçip depoya girdiyse ([S29](BELIRSIZLIK_KAYDI.md#s29)) ya da
  ödendiyse ([S28](BELIRSIZLIK_KAYDI.md#s28)) cevap değişir mi?
- **G ([S28](BELIRSIZLIK_KAYDI.md#s28), [S20](BELIRSIZLIK_KAYDI.md#s20)):**
  "Ödeme kaydedildi, avanslar mahsup edildi; ertesi gün bir fişin fiyatının
  yanlış olduğu anlaşıldı. Ödemeyi geri mi alırsınız, farkı sonraki ödemede mi
  düşersiniz? Havale yapılmışsa ne değişir?"

Bugün bu olayların hiçbiri kodda yoktur. Bir durum (ör. `IPTAL`) eklenirse
derleyici iki iş sorusunun cevabını ister, `FisDurumGecisiTest.herDurumunGecisSatiriVar`
da geçiş satırını ister ([K44](KARARLAR.md#k44); [Savunma Rehberi, Prova 5](SAVUNMA_REHBERI.md)).

---

## 4. Makineden türetilen testler

Ders kuralı: **her geçiş için en az bir olumlu test; her `—` hücresi için bir
olumsuz test; her koşul için sınırın iki yanında birer test.** `?` hücreleri
test edilmez — test edilecek bir karar yoktur.

Test adları `Sınıf.metot` biçimindedir. "Dolaylı" = hücreyi tek başına değil,
daha genel bir testle kanıtlıyor.

### 4.1 Geçişler (olumlu testler)

| Hücre | Tür | Test |
|---|---|---|
| `●` → `TARTILDI` (fiş kes) | olumlu | `KantarTartimiTest.kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir` |
| A: `TARTILDI` → `KALITE_BEKLIYOR` | olumlu | `FisDurumGecisiTest.sonrakiDurumaGecer_gecmisKorunur`, `KantarTartimiTest.kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir` |
| B: `KALITE_BEKLIYOR` → `KALITE_BELIRLENDI` | olumlu | `KaliteSiniflandirmaTest.kabulOrnegi_gi05_kesinNetVeKaliteBelirlendi` |
| C: `KALITE_BELIRLENDI` → `FIYATLANDI` | olumlu | `FisFiyatlandirmaTest.kabulOrnegi_gi11_tutarKurusaBirKezYuvarlanir_fisFiyatlandiyaGecer` |
| D: `FIYATLANDI` → `ODEMEYE_HAZIR` | olumlu | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`, `OdemeControllerTest.odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez` |
| Tablonun tamamı (izinli hedefler kümesi) | olumlu + olumsuz | `FisDurumGecisiTest.gecisTablosu`, bekçi: `FisDurumGecisiTest.herDurumunGecisSatiriVar` |

**5 geçişin 5'inin de olumlu testi var.**

### 4.2 `—` hücreleri (olumsuz testler)

| Hücre | Tür | Test |
|---|---|---|
| A × `KALITE_BEKLIYOR` | olumsuz | `FisDurumGecisiTest.gecersizGecisReddedilir` (`KALITE_BEKLIYOR, KALITE_BEKLIYOR`) |
| A × `KALITE_BELIRLENDI` | olumsuz | `FisDurumGecisiTest.gecersizGecisReddedilir` (`KALITE_BELIRLENDI, KALITE_BEKLIYOR`) |
| A × `FIYATLANDI` | olumsuz | `FisDurumGecisiTest.gecersizGecisReddedilir` (`FIYATLANDI, KALITE_BEKLIYOR`) |
| A × `ODEMEYE_HAZIR` | olumsuz | `FisDurumGecisiTest.gecersizGecisReddedilir` (`ODEMEYE_HAZIR, KALITE_BEKLIYOR`) |
| B × `TARTILDI` | olumsuz | `KaliteSiniflandirmaTest.tartildiFiyatlandiVeOdemeyeHazirFiseAnalizGirilemez_hicbirSeyYazilmaz` |
| B × `KALITE_BELIRLENDI` | olumsuz | `KaliteSiniflandirmaTest.ikinciAnalizGirilemez` |
| B × `FIYATLANDI` | olumsuz | `KaliteSiniflandirmaTest.tartildiFiyatlandiVeOdemeyeHazirFiseAnalizGirilemez_hicbirSeyYazilmaz` |
| B × `ODEMEYE_HAZIR` | olumsuz | `KaliteSiniflandirmaTest.tartildiFiyatlandiVeOdemeyeHazirFiseAnalizGirilemez_hicbirSeyYazilmaz` |
| C × `TARTILDI` | olumsuz | `FisFiyatlandirmaTest.tartildiKaliteBekliyorVeOdemeyeHazirFisFiyatlandirilamaz_hicbirSeyYazilmaz` |
| C × `KALITE_BEKLIYOR` | olumsuz | `FisFiyatlandirmaTest.kalitesiBelirlenmemisFis_fiyatlandirilamaz` (`onizle` üzerinden) ve `FisFiyatlandirmaTest.tartildiKaliteBekliyorVeOdemeyeHazirFisFiyatlandirilamaz_hicbirSeyYazilmaz` (`fiyatlandir` üzerinden) |
| C × `FIYATLANDI` | olumsuz | `FisFiyatlandirmaTest.ikinciKezFiyatlandirilamaz` |
| C × `ODEMEYE_HAZIR` | olumsuz | `FisFiyatlandirmaTest.tartildiKaliteBekliyorVeOdemeyeHazirFisFiyatlandirilamaz_hicbirSeyYazilmaz` |
| D × `TARTILDI` | olumsuz | `UreticiOdemesiTest.fiyatlanmamisFisler_odemeyeGirmez` (fiş 2) |
| D × `KALITE_BEKLIYOR` | olumsuz | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur` (fiş 3 `KALITE_BEKLIYOR` kalır) |
| D × `KALITE_BELIRLENDI` | olumsuz | `UreticiOdemesiTest.fiyatlanmamisFisler_odemeyeGirmez` (fiş 1) |
| D × `ODEMEYE_HAZIR` | olumsuz | `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur`, veritabanı: `KayitlarSozlesmeTest.sqlite_ayniFisIkiOdemeyeGiremez` |
| G × `TARTILDI`, `KALITE_BEKLIYOR`, `KALITE_BELIRLENDI`, `FIYATLANDI` (4 hücre) | olumsuz | dolaylı: `ApiSozlesmesiTest.herUcNoktaBelgede_belgedekiHerUcNoktaKodda` (koddaki her uç nokta belgede; belgede iptal uç noktası yok) |

**Özet: 20 `—` hücresinin 16'sının doğrudan testi var; 4'ü (G sütunu)
dolaylı kanıtlı**, çünkü sistemde iptal uç noktası yoktur ve olay fişe hiç
ulaşamaz. İlk yazımda A sütununun üç hücresi yalnızca dolaylı, B × `TARTILDI`,
B × `FIYATLANDI`, B × `ODEMEYE_HAZIR`, C × `TARTILDI`, C × `ODEMEYE_HAZIR`
hiç test edilmemişti; hepsi sonradan eklendi. B, C ve D sütunlarının
hücreleri ayrıca yalnızca HTTP üzerinden, koddan bağımsız olarak da sınanır:
`dogrulama/04_durum_makinesi.test.mjs` ([K50](KARARLAR.md#k50)).

### 4.3 Koşullar (sınırın iki yanı)

| Koşul | Tür | Sınırın geçersiz yanı | Sınırın geçerli yanı |
|---|---|---|---|
| üretici kayıtlı | sınır | `KantarTartimiTest.kayitsizUreticiyeFisKesilmez` | `KantarTartimiTest.kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir` |
| brüt > 0 | sınır | brüt 0: `NetAgirlikHesaplayiciTest.tartimNeti_ayniKurallar`, `kuralIhlalleri` | brüt 0,003 kg: `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| dara ≥ 0 | sınır | dara −1: `NetAgirlikHesaplayiciTest.kuralIhlalleri` | dara 0: `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| dara < brüt | sınır | dara = brüt (100/100): `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `tartimNeti_ayniKurallar`; iş akışında dara > brüt: `KantarTartimiTest.gi22_daraBruttenBuyukseFisKaydedilmez` | dara brütten 1 g az (100/99,999): `NetAgirlikHesaplayiciTest.gecerliOlcumler` |
| sınıf var ve aktif | sınır | `KaliteSiniflandirmaTest.pasifYaDaOlmayanSinifSecilemez_hicbirSeyYazilmaz` | `KaliteSiniflandirmaTest.kabulOrnegi_gi05_kesinNetVeKaliteBelirlendi` |
| kesin net > 0 | sınır | net tam 0: `KaliteSiniflandirmaTest.netSifirsaHicbirSeyYazilmaz`, `NetAgirlikHesaplayiciTest.kuralIhlalleri` | net 0,001 kg: `NetAgirlikHesaplayiciTest.gecerliOlcumler` (hesaplayıcı düzeyinde; iş akışı düzeyinde yok — eksik) |
| teslim gününde sınıfın fiyatı var | sınır | önceki günün fiyatı var, teslim gününün yok: `FisFiyatlandirmaTest.fiyatYoksa_hicbirSeyYazilmaz`, `FiyatBelirlemeKuraliTest.teslimGunuFiyatYoksa_hesapYapilmaz_oncekiGuneBakilmaz` | `FisFiyatlandirmaTest.kabulOrnegi_gi10_teslimGunuFiyati_odemeGunuFiyatiDegil`; gece yarısı sınırı: `FiyatBelirlemeKuraliTest.geceTartilipErtesiGunAnalizEdilen_tartimGunununFiyatiniAlir` |
| ödemede üretici kayıtlı | sınır | `UreticiOdemesiTest.olmayanUretici` (`onizle` üzerinden; `kaydet` aynı denetimi çağırır) | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur` |
| en az bir `FIYATLANDI` fiş | sınır | 0 fiş: `UreticiOdemesiTest.fiyatlanmamisFisler_odemeyeGirmez` | 1 fiş: `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur` |
| kesintiler toplamı ≤ ödeme brütü | sınır | %110: `UreticiOdemesiTest.kesintilerBrutuAsarsa_hicbirSeyYazilmaz`, `KesintiHesaplayiciTest.toplamBrutuAsarsa_hesapYapilmaz` | tam eşit (%100, net alacak 0): `KesintiHesaplayiciTest.sinir_toplamTamBruteEsitse_hesaplanir_kalanSifir`; eşitliğin altı (%2): `UreticiOdemesiTest.onizleme_kaydetmez_durumDegismez` |

**10 koşulun 10'unda da sınırın iki yanı test edilmiş.** İlk yazımda
"kesintiler toplamı ≤ brüt" koşulunun tam sınırı (= brüt) eksikti; sonradan
eklendi (tablodaki `sinir_toplamTamBruteEsitse_hesaplanir_kalanSifir`).

---

## 5. Ödeme durumu

Ödeme kaydının (`cekirdek/model/Odeme.java`) bir durum alanı **yoktur**:
kaydın var olması "hesaplandı" demektir. API bunu sabit `"HESAPLANDI"` olarak
gösterir (`OdemeController`, test: `OdemeControllerTest.odeme_avansMahsupEdilir_fisKapanir_ikinciKezOdenmez`).
Fiş akışı "Ödemeye Hazır"la biter; ödeme yaşamı ileride ödeme kaydına
eklenecek, fiş akışı değişmeyecek ([K39](KARARLAR.md#k39)).

| Ödeme durumu | Bugün | Kaynak |
|---|---|---|
| hesaplandı | **Var.** Tek durum; ödeme kaydedilince oluşur, değiştirilemez, silinemez. | [K39](KARARLAR.md#k39), VARSAYIM (DOĞRULANMALI) [S20](BELIRSIZLIK_KAYDI.md#s20) |
| onaylandı | ? — kim onaylar (muhasebe, yönetim)? | **AÇIK** [S20](BELIRSIZLIK_KAYDI.md#s20) |
| ödendi (havale yapıldı) | ? — havale sisteme nasıl girilir? | **AÇIK** [S20](BELIRSIZLIK_KAYDI.md#s20) |
| iptal edildi | ? — fişler "Fiyatlandı"ya, avanslar açığa döner mi; yoksa düzeltme ödemesi mi? | **AÇIK** [S28](BELIRSIZLIK_KAYDI.md#s28) |

| "hesaplandı" durumunda olay | Davranış |
|---|---|
| onayla | ? [S20](BELIRSIZLIK_KAYDI.md#s20) — uç nokta yok |
| ödendi olarak işaretle | ? [S20](BELIRSIZLIK_KAYDI.md#s20) — uç nokta yok |
| iptal et / düzelt | ? [S28](BELIRSIZLIK_KAYDI.md#s28) — uç nokta yok; `IOdemeKayitlari`'nda güncelleme ya da silme metodu yok |

---

## 6. Sözleşmeler

### 6.0 Nasıl okunur?

**Hoare üçlüsü:** `{Ön koşul} işlem {Son koşul}` — "Ön koşul doğruysa ve işlem
biterse, son koşul doğrudur." **Meyer, sözleşmeyle tasarım:** bir işlemi
çağıran ile işlemin kendisi arasında bir anlaşma vardır:

- **Çağıranın yükümlülüğü:** ön koşulu sağlamak (ya da sağlanmadığını
  sistemin söylemesini kabul etmek). Bu sistemde çağıran api katmanı ve
  onun arkasındaki kullanıcıdır.
- **Çağrılanın yükümlülüğü:** ön koşul sağlandıysa son koşulu ve
  değişmezleri sağlamak; sağlanmadıysa **hiçbir şeyi değiştirmeden**
  `IsKuraliIhlali` + kod bildirmek ([K22](KARARLAR.md#k22)).

Her sözleşmenin dört alanı vardır:
- **Ön koşul** — işlem başlamadan doğru olması gerekenler; çiğnenirse bildirilen kod.
- **Son koşul** — işlem bitince doğru olan.
- **Değişmezler** — işlemden önce de sonra da doğru kalan.
- **Dokunulmayanlar** — işlemin **değiştirmemesi gereken** veriler. En sık
  unutulan alan budur: "ödeme yaptım" demek, "başka üreticinin avansına
  dokunmadım" demeyi içermez.

**Programlama hatası ≠ iş kuralı ihlali.** `null` girdi ya da 3 ondalıklı para
gibi durumlar kullanıcının düzeltebileceği veri sorunu değildir;
`NullPointerException` / `IllegalArgumentException` olur, `IsKuraliKodu`
taşımaz. "Veri bozuk" durumları (ör. "Fiyatlandı" fişin fiyat kaydı yok)
`IllegalStateException` olur.

**"Ya hep ya hiç" güvencesi.** Birden çok kayıt yazan iş akışları, yazmaları
`ICalismaBirimi.tekIslemde(...)` içinde yapar: biri başarısız olursa hepsi geri
alınır ([K43](KARARLAR.md#k43)). Kodda bunu çağıran **üç iş akışı** vardır:
`KaliteSiniflandirma.kaydet`, `FisFiyatlandirma.fiyatlandir`,
`UreticiOdemesi.kaydet`. Ayrıca bütün iş akışları **önce hesaplar ve
denetler, sonra yazar**; böylece kural ihlalinde yazma hiç başlamaz. SQLite
uygulaması `SqliteCalismaBirimi` (Spring `TransactionTemplate`); iç içe çağrı
dıştaki işleme katılır. Kanıt: `SqliteAltyapiTest.tekIslem_hatadaHepsiGeriAlinir_basariliysaKalir_icIceKatilir`,
`KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz`;
cekirdek testlerinde işlem sayısı `IslemSayaci` ile denetlenir.

### 6.1 Fiş kes — `KantarTartimi.tart(YeniTartim)`

`{üretici kayıtlı ∧ brüt > 0 ∧ 0 ≤ dara < brüt} tart {yeni fiş KALITE_BEKLIYOR, tartım neti = brüt − dara}`

- **Ön koşul** (denetim sırasıyla):
  1. üretici kayıtlı → değilse `URETICI_BULUNAMADI`;
  2. brüt > 0 → değilse `BRUT_SIFIR_VEYA_EKSI`;
  3. dara ≥ 0 → değilse `DARA_EKSI`;
  4. dara < brüt → değilse `DARA_BRUTTEN_BUYUK_VEYA_ESIT`.
  Brüt ve dara `Agirlik` tipindedir: en fazla 3 ondalık **tipin kendisi**
  tarafından zorlanır.
- **Son koşul:**
  - yeni numaralı bir `KantarFisi` eklendi;
  - tartım zamanı = enjekte edilen saatin şimdiki ânı, saniyeye kırpılmış
    (elle girilmez — VARSAYIM, [S16](BELIRSIZLIK_KAYDI.md#s16));
  - tartım neti = brüt − dara (> 0);
  - durum geçmişi = [`TARTILDI`@t, `KALITE_BEKLIYOR`@t]; şu anki durum `KALITE_BEKLIYOR`;
  - plaka/parti no boşsa yok, doluysa kırpılmış ([S25](BELIRSIZLIK_KAYDI.md#s25));
  - sonuçta bu üreticinin **aynı gün önceki** tartım sayısı döner (yalnızca
    uyarı; engel değil — VARSAYIM, [S15](BELIRSIZLIK_KAYDI.md#s15)).
- **Değişmezler:** fişin en az bir durum kaydı var; şu anki durum geçmişin son
  kaydıdır; tartım neti > 0.
- **Dokunulmayanlar:** diğer fişler (aynı gün aynı üreticinin fişleri dahil;
  birleştirilmez), üretici kaydı, depo stoku (fıstık henüz depoya girmedi;
  "kantarda bekleyen" sayılır — [K40](KARARLAR.md#k40)), kalite, fiyat, avans
  ve ödeme kayıtları.
- **Çağıranın yükümlülüğü:** var olan bir üretici numarası ve ölçülmüş brüt/dara
  göndermek. **Çağrılanın yükümlülüğü:** kural çiğnenirse fişi hiç yazmamak.
- **Ya hep ya hiç:** iş akışı `tekIslemde` çağırmaz, çünkü tek bir
  `fisler.ekle` çağrısı vardır; SQLite tarafında `SqliteKantarFisiKayitlari.ekle`
  fiş satırını ve durum satırlarını kendi `tekIslemde`'sinde yazar.
- **Testler:** `KantarTartimiTest.kabulOrnegi_tartimNetiHesaplanirKaliteBekliyorOlarakKaydedilir`,
  `ayniGunIkinciTartimAyriFisOlurVeSayilir`, `kayitsizUreticiyeFisKesilmez`
  (hiçbir şey yazılmaz), `gi22_daraBruttenBuyukseFisKaydedilmez` (hiçbir şey yazılmaz).

### 6.2 Kalite analizi kaydet — `KaliteSiniflandirma.kaydet(YeniKaliteAnalizi)`

- **Ön koşul** (denetim sırasıyla):
  1. fiş var → değilse `FIS_BULUNAMADI`;
  2. fiş `KALITE_BEKLIYOR` → değilse `FIS_KALITE_BEKLEMIYOR`;
  3. sınıf kodu (kırpılmış) parametrelerde var ve aktif → değilse `KALITE_SINIFI_BULUNAMADI`;
  4. kesin net > 0 → değilse `NET_AGIRLIK_SIFIR_VEYA_EKSI`.
  Nem ve yabancı madde oranları `Oran` tipindedir: 0–100 ve en fazla 2 ondalık
  **tip tarafından** zorlanır.
- **Son koşul:**
  - `KaliteAnalizi` eklendi: sınıf, oranlar, nem düşümü, yabancı madde düşümü,
    kesin net. Düşümler aynı tabandan (tartım neti) ayrı ayrı hesaplanır ve
    grama ayrı ayrı yuvarlanır — VARSAYIM, [S4](BELIRSIZLIK_KAYDI.md#s4);
  - fiş `KALITE_BELIRLENDI` oldu (geçmişe eklendi);
  - `DepoGirisi` eklendi: miktar = kesin net, sınıf = analizin sınıfı, tarih =
    fişin **teslim (tartım) günü**, analiz günü değil ([K40](KARARLAR.md#k40)).
- **Değişmezler:** bir fişin en fazla bir analizi ve en fazla bir depo girişi
  var; depo girişindeki miktar analizin netine eşit; 0 < kesin net ≤ tartım neti.
- **Dokunulmayanlar:** fişin brüt, dara, tartım neti, tartım zamanı, üreticisi
  ve eski durum kayıtları (`gecir` bunları kopyalar); diğer fişler; günlük
  fiyatlar; ödemeler. Yanlış analizin düzeltilmesi **AÇIK**
  ([S29](BELIRSIZLIK_KAYDI.md#s29)).
- **Çağıranın yükümlülüğü:** "Kalite Bekliyor" bir fiş ve aktif bir sınıf
  seçmek. **Çağrılanın yükümlülüğü:** üç kaydı birlikte yazmak ya da hiçbirini
  yazmamak.
- **Ya hep ya hiç:** `tekIslemde` ile (analiz + fiş durumu + depo girişi).
  Savunma amaçlı ek denetim: fişin depo girişi zaten varsa `IllegalStateException`
  (veri bozuk).
- **Testler:** `KaliteSiniflandirmaTest.kabulOrnegi_gi05_kesinNetVeKaliteBelirlendi`
  (tek işlem), `kabulOrnegi_gi19_stok0iken1055_555kgFisDepoyaGirer`,
  `depoGirisTarihi_analizGunuDegilTeslimGunu`, `ayniFisIkinciKezDepoyaGirmez`,
  `onizlemeHesaplarAmaKaydetmez`, `ikinciAnalizGirilemez`,
  `pasifYaDaOlmayanSinifSecilemez_hicbirSeyYazilmaz`, `netSifirsaHicbirSeyYazilmaz`,
  `olmayanFis`.

### 6.3 Fiyatlandır — `FisFiyatlandirma.fiyatlandir(fisId)`

- **Ön koşul** (denetim sırasıyla):
  1. fiş var → değilse `FIS_BULUNAMADI`;
  2. fiş `KALITE_BELIRLENDI` → değilse `FIS_FIYAT_BEKLEMIYOR`;
  3. fişin teslim (tartım) gününde, analizdeki sınıf için günlük fiyat var →
     değilse `FIYAT_BULUNAMADI` (önceki güne bakılmaz — VARSAYIM,
     [S7](BELIRSIZLIK_KAYDI.md#s7), [S6](BELIRSIZLIK_KAYDI.md#s6)).
  "Kalite Belirlendi" fişin analizi yoksa `IllegalStateException` (veri bozuk).
- **Son koşul:**
  - `FisFiyati` eklendi: fiyat tarihi = teslim günü, sınıf, net = analizin
    kesin neti, birim fiyat, **tutar = net × birim fiyat, kuruşa bir kez
    yuvarlanmış** (`BirimFiyat.tutar`, `HALF_UP` — VARSAYIM, [S9](BELIRSIZLIK_KAYDI.md#s9));
  - fiş `FIYATLANDI` oldu.
- **Değişmezler:** bir fişin en fazla bir fiş fiyatı var; fiş tutarı bir kez
  belirlenir, sonra değişmez (`IFisFiyatiKayitlari`'nda güncelleme metodu yok).
- **Dokunulmayanlar:** günlük fiyat (yalnızca okunur); kalite analizi; depo
  girişi; aynı gün aynı sınıfın **diğer** fişleri (kendiliğinden fiyatlanmaz —
  [K37](KARARLAR.md#k37)); ödemeler.
- **Çağıranın yükümlülüğü:** önce günlük fiyatı girmek, sonra fiş başına
  fiyatlandırmayı istemek. **Çağrılanın yükümlülüğü:** tutarı tek yerde, bir
  kez yuvarlamak; fiyat yoksa tahmin etmemek.
- **Ya hep ya hiç:** `tekIslemde` ile (fiş fiyatı + fiş durumu).
- **Testler:** `FisFiyatlandirmaTest.kabulOrnegi_gi11_tutarKurusaBirKezYuvarlanir_fisFiyatlandiyaGecer`
  (tek işlem), `kabulOrnegi_gi10_teslimGunuFiyati_odemeGunuFiyatiDegil`,
  `onizleme_kaydetmez_durumDegismez`, `fiyatYoksa_hicbirSeyYazilmaz`,
  `ikinciKezFiyatlandirilamaz`, `kalitesiBelirlenmemisFis_fiyatlandirilamaz`, `olmayanFis`.

### 6.4 Avans kaydet — `AvansKaydi.kaydet(YeniAvans)`

- **Ön koşul** (denetim sırasıyla):
  1. üretici kayıtlı → değilse `URETICI_BULUNAMADI`;
  2. tutar > 0 → değilse `AVANS_TUTARI_GECERSIZ`;
  3. veriliş tarihi ≤ bugün → değilse `AVANS_TARIHI_GELECEKTE` (VARSAYIM,
     [S27](BELIRSIZLIK_KAYDI.md#s27): geçmişe serbest, geleceğe yasak).
  Tutar `Para` tipindedir: en fazla 2 ondalık **tip tarafından** zorlanır.
  Avans yalnızca nakit TL'dir — VARSAYIM, [S18](BELIRSIZLIK_KAYDI.md#s18).
- **Son koşul:** yeni numaralı bir `Avans` eklendi; üreticinin açık avans
  toplamı bu tutar kadar arttı. (Açık avans saklanmaz; her seferinde
  `AvansDurumu` hesaplar: tutar − önceki ödemelerde mahsup edilenler.)
- **Değişmezler:** açık avans ≥ 0.
- **Dokunulmayanlar:** geçmiş ödemeler ve onların mahsup satırları (yeniden
  hesaplanmaz); üreticinin diğer avansları; başka üreticilerin avansları;
  fişler. Avans düzeltme/iptal **AÇIK** ([S27](BELIRSIZLIK_KAYDI.md#s27)).
- **Ya hep ya hiç:** tek bir `INSERT`; `tekIslemde` gerekmez. Kural ihlalinde
  yazma başlamaz.
- **Testler:** `AvansKaydiTest.kabulOrnegi_gi12_avansKaydedilir_acikToplamGorunur`
  (bugün tarihli avans kabul), `kurallar_hicbirSeyYazilmaz` (0 TL, −5 TL,
  yarın tarihli ve kayıtsız üretici reddedilir, hiçbir şey yazılmaz),
  `olmayanUreticininAvansDurumuSorulamaz`.

### 6.5 Ödeme kaydet — `UreticiOdemesi.kaydet(ureticiId)`

- **Ön koşul** (denetim sırasıyla):
  1. üretici kayıtlı → değilse `URETICI_BULUNAMADI`;
  2. üreticinin en az bir `FIYATLANDI` fişi var → değilse `ODENECEK_FIS_YOK`;
  3. kesintiler toplamı ≤ ödeme brütü → değilse `KESINTI_TOPLAMI_BRUTU_ASIYOR`.
  Veri bozuksa (fiyatı olmayan "Fiyatlandı" fiş; aynı tür için o gün iki
  geçerli oran) `IllegalStateException`.
- **Son koşul:**
  - yeni bir `Odeme` eklendi; ödeme tarihi = bugün (geçmiş tarihli ödeme yok —
    VARSAYIM, [S11](BELIRSIZLIK_KAYDI.md#s11));
  - kapsam = üreticinin **bütün** `FIYATLANDI` fişleri, tartım sırasıyla
    ([S11](BELIRSIZLIK_KAYDI.md#s11));
  - ödeme brütü = bu fişlerin sabit tutarlarının toplamı;
  - kesinti satırları: ödeme gününde geçerli oranla, **brüt üzerinden**, tür
    başına bir kez yuvarlanmış ([S8](BELIRSIZLIK_KAYDI.md#s8),
    [S9](BELIRSIZLIK_KAYDI.md#s9), [S14](BELIRSIZLIK_KAYDI.md#s14));
  - avans mahsupları: **en eski avanstan** başlanarak, kısmi olabilir
    ([S10](BELIRSIZLIK_KAYDI.md#s10));
  - net ödeme = brüt − kesintiler − mahsuplar, ve **net ≥ 0**; 0 olsa da kayıt
    oluşur (Gİ-17);
  - kapsanan fişlerin hepsi `ODEMEYE_HAZIR` oldu.
- **Değişmezler:** net ödeme ≥ 0; her avansın mahsup edilen toplamı kendi
  tutarını aşmaz (açık avans ≥ 0); bir fiş en fazla bir ödemede; döküm
  satırlarının toplamı net ödemeye kuruşu kuruşuna eşit.
- **Dokunulmayanlar:**
  - `FIYATLANDI` **olmayan** fişler — durumları değişmez (test: `fiyatlanmamisFisler_odemeyeGirmez`, `kabulOrnegi_gi16_…` fiş 3);
  - fiş tutarları (`FisFiyati` yalnızca okunur);
  - **geçmiş ödemeler** (`IOdemeKayitlari`'nda güncelleme/silme yok);
  - avans kayıtlarının kendisi (mahsup avansta değil, ödemede saklanır);
  - kesinti parametreleri;
  - **başka üreticilerin** fişleri, avansları ve ödemeleri — kod yalnızca bu
    üreticinin kayıtlarını okur/yazar (test: `OdemeControllerTest.odeme_baskaUreticininKayitlarinaDokunmaz`).
- **Çağıranın yükümlülüğü:** önce `onizle` ile dökümü göstermek (önizleme ve
  kayıt aynı hesabı çağırır). **Çağrılanın yükümlülüğü:** ödemeyi ve fiş
  durumlarını birlikte yazmak; net ödemeyi asla eksiye düşürmemek.
- **Ya hep ya hiç:** `tekIslemde` ile (ödeme + bütün fişlerin durumu). Ödemenin
  kendi alt satırları (`odeme_fisi`, `odeme_kesintisi`, `odeme_avans_mahsubu`)
  `SqliteOdemeKayitlari.ekle` içinde aynı işleme katılır.
- **Testler:** `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`,
  `kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur` (tek
  işlem), `onizleme_kaydetmez_durumDegismez`, `kesintilerBrutuAsarsa_hicbirSeyYazilmaz`,
  `fiyatlanmamisFisler_odemeyeGirmez`, `odemeyeGirmeyenFisler_yalnizcaFiyatBekleyenler`,
  `olmayanUretici`; hesap: `OdemeHesaplayiciTest.*`; veritabanı:
  `KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz`,
  `sqlite_ayniFisIkiOdemeyeGiremez`.

### 6.6 Üretici güncelle — `UreticiKaydi.guncelle(id, UreticiDegisikligi)`

- **Ön koşul** (denetim sırasıyla):
  1. üretici var → değilse `URETICI_BULUNAMADI` (API'de 404 — [K46](KARARLAR.md#k46));
  2. ad-soyad / ünvan boş değil → değilse `AD_SOYAD_BOS`;
  3. telefon boş ya da 10 haneli cep telefonu → değilse `TELEFON_GECERSIZ`;
  4. IBAN değişecekse: boş ya da geçerli (mod-97) → değilse `IBAN_GECERSIZ`.
- **Son koşul:** aynı numaralı üretici; ad-soyad (kırpılmış), kayıt türü,
  telefon, köy/bölge yeni değerleri aldı (boş gönderilen alan silinir); IBAN:
  `ibanDegisir = false` → aynen kalır, `true` + boş → silinir, `true` + dolu →
  yeni değer. Sonuçta eski ve yeni hâl birlikte döner.
- **Değişmezler:** kimlik numarası benzersiz (hiç değişmediği için korunur).
- **Dokunulmayanlar:**
  - **üretici numarası ve kimlik numarası** (VARSAYIM, [S3](BELIRSIZLIK_KAYDI.md#s3));
  - geçmiş fişler, avanslar ve ödemeler — bunlar üreticiyi yalnızca
    numarasıyla gösterir, içlerinde ad ya da IBAN kopyası yoktur (yapı gereği);
  - diğer üreticiler (test: `UreticiControllerTest.gi02_guncellemeBaskaUreticilereDokunmaz`).
- **Not (risk, AÇIK):** ödeme kaydı hangi IBAN'a ödendiğini saklamaz; IBAN
  sonradan değişirse eski ödemenin hangi hesaba gittiği sistemden okunamaz.
  Banka havalesi akışı zaten **AÇIK** ([S20](BELIRSIZLIK_KAYDI.md#s20)).
- **Ya hep ya hiç:** tek bir `UPDATE`; kural ihlalinde yazma başlamaz.
- **Testler:** `UreticiKaydiTest.gi02_guncellenenBilgiKaydedilir_kimlikVeNumaraDegismez`,
  `gi02_ibanDegismezIseAynenKalir`, `gi02_ibanDegisirVeBosIseSilinir`,
  `gi02_olmayanUreticiGuncellenemez`, `gi02_kuralCignenirseHicbirSeyDegismez`.

### 6.7 Kesinti oranı ekle / bitir — `KesintiParametresiGirisi.gir` ve `bitir`

**Ekle — `gir(YeniKesintiParametresi)`**

- **Ön koşul** (denetim sırasıyla):
  1. tür boş değil → değilse `KESINTI_TURU_BOS`;
  2. bitiş yoksa (süresiz) ya da bitiş ≥ başlangıç → değilse `KESINTI_TARIHLERI_GECERSIZ`;
  3. aynı tür için (büyük/küçük harf ve baştaki/sondaki boşluk farkı yok
     sayılır) tarih aralıkları **kesişmez**, uç günler dahil → değilse
     `KESINTI_TARIH_CAKISMASI`.
  Oran `Oran` tipindedir (0–100, en fazla 2 ondalık — tip zorlar).
- **Son koşul:** yeni numaralı parametre eklendi; tür kırpılmış.
- **Değişmezler:** aynı tür için hiçbir gün iki geçerli oran yok.
- **Dokunulmayanlar:** var olan parametreler (eski oran **kendiliğinden
  kapanmaz** — kullanıcı önce "Bitir" der, [K38](KARARLAR.md#k38)); geçmiş
  ödemelerdeki kesinti satırları (oran ödemede kopya olarak saklanır:
  `odeme_kesintisi.oran_baz_puan`).

**Bitir — `bitir(id, bitis)`**

- **Ön koşul:**
  1. parametre var → değilse `KESINTI_PARAMETRESI_BULUNAMADI`;
  2. henüz bitişi yok → değilse `KESINTI_ZATEN_BITMIS`;
  3. bitiş ≥ başlangıç → değilse `KESINTI_TARIHLERI_GECERSIZ`.
- **Son koşul:** yalnızca bitiş tarihi doldu (dahil).
- **Değişmezler:** aralığı kısaltmak çakışma yaratamaz, bu yüzden çakışma
  yeniden denetlenmez.
- **Dokunulmayanlar:** tür, oran ve başlangıç; diğer parametreler; geçmiş
  ödemeler. Girilmiş oranın düzeltilmesi **AÇIK** ([S27](BELIRSIZLIK_KAYDI.md#s27)).

- **Ya hep ya hiç (ikisi için):** tek bir `INSERT` / `UPDATE`; kural ihlalinde
  yazma başlamaz.
- **Testler:** `KesintiParametresiGirisiTest.kabulOrnegi_gi13_oranDegisimi_bitirSonraYeniOran`,
  `ucGunlerDahil_ayniGundeBitenVeBaslayanCakisir`, `turKarsilastirmasi_buyukKucukHarfeDuyarsiz`,
  `farkliTurler_ayniTarihteBirlikteOlabilir`, `bosTurVeTersTarihler_reddedilir_hicbirSeyYazilmaz`,
  `bitir_yalnizcaSuresizKayda_birKez_baslangictanSonra`.

### 6.8 Günlük fiyat gir — `FiyatGirisi.gir(YeniGunlukFiyat)`

- **Ön koşul:** sınıf var ve aktif → değilse `KALITE_SINIFI_BULUNAMADI`; o gün o
  sınıfın fiyatı henüz yok → değilse `FIYAT_ZATEN_GIRILMIS` (günde tek fiyat —
  VARSAYIM, [S16](BELIRSIZLIK_KAYDI.md#s16)). Birim fiyat `BirimFiyat`
  tipindedir: sıfırdan büyük olması ve en fazla 2 ondalık **tip tarafından**
  zorlanır.
- **Son koşul:** `GunlukFiyat` (gün + sınıf + birim fiyat) eklendi.
- **Değişmezler:** gün + sınıf başına en fazla bir fiyat.
- **Dokunulmayanlar:** aynı gün aynı sınıfın ilk fiyatı (ikinci giriş onu
  değiştirmez); daha önce fiyatlandırılmış fişlerin tutarları; bekleyen fişler
  (kendiliğinden fiyatlanmaz). Fiyat düzeltme ve geçmiş/gelecek güne fiyat
  **AÇIK** / serbest ([S26](BELIRSIZLIK_KAYDI.md#s26)).
- **Testler:** `FiyatGirisiTest.kabulOrnegi_gi09_fiyatKaydedilir_sinifKoduKirpilir`,
  `ayniGunAyniSinifaIkinciFiyat_reddedilir_ilkiKalir`, `ertesiGuneAyniSinif_girilebilir`,
  `pasifYaDaOlmayanSinifa_fiyatGirilmez`.

---

## 7. Sistem değişmezleri

Bir **değişmez**, sistemin **her an** doğru olması gereken bir cümlesidir;
hangi işlem çalışırsa çalışsın bozulmamalıdır. İki yolla korunabilir:

- **Tip ile** (Minsky: *geçersiz durumu temsil edilemez kılmak*): yanlış değer
  hiç oluşturulamaz; derleyici ya da yapıcı engeller. En güçlü korumadır.
- **Çalışma anı denetimi ile:** bir iş akışı yazmadan önce kontrol eder;
  ihlalde `IsKuraliIhlali`. Bazılarını veritabanı da (UNIQUE / PRIMARY KEY)
  ikinci kez korur ("emniyet ağı"; iş kuralının yerine geçmez — `sema.sql`).

| # | Değişmez | Nasıl korunuyor | Kodda yeri | Kanıtlayan test |
|---|---|---|---|---|
| D1 | Para en fazla 2 ondalık; `double`/`float` yok | **Tip:** `Para` yapıcısı `private`, ölçek `setScale(2, UNNECESSARY)`; giriş yalnızca `Para.tl` (katı) / `Para.yuvarla` | `degerler/Para` | `ParaTest.tl_ikidenFazlaOndalikliTutardaHataVerir`, `tl_enFazlaIkiOndalikliTutariKabulEder`, `toplamaKayanNoktaHatasiYapmaz` |
| D2 | Ağırlık en fazla 3 ondalık; oran 0–100 ve en fazla 2 ondalık; birim fiyat > 0 | **Tip:** `Agirlik`, `Oran`, `BirimFiyat` (`private` yapıcı) | `degerler/…` | `AgirlikTest.kg_uctenFazlaOndaliktaHataVerir`, `OranTest.yuzde_sifirIleYuzArasiDisindaHataVerir`, `OranTest.yuzde_sinirDegerleriVeAraDegerleriKabulEder`, `BirimFiyatTest.tlKg_sifirVeyaEksiFiyattaHataVerir` |
| D3 | Fişin durumu her zaman tanımlı ve geçmişiyle çelişmez | **Tip:** `FisDurumu` tek enum (bayrak yok); şu anki durum ayrı alan değil, `durumGecmisi`'nin son kaydı; geçmiş boş olamaz | `model/KantarFisi`, `model/FisDurumu` | `ModelTest.kantarFisi_durumGecmisinSonKaydidir`, `ModelTest.kantarFisi_tartimNetiBosOlamaz_durumGecmisiBosOlamaz` |
| D4 | Fiş yalnızca tablodaki geçişleri yapar; her durumun satırı var | Çalışma anı: `FisDurumGecisi.gecir`; derleme: her durum iki iş sorusunu yapıcıda cevaplar | `kurallar/FisDurumGecisi` | `FisDurumGecisiTest.gecisTablosu`, `gecersizGecisReddedilir`, `herDurumunGecisSatiriVar` |
| D5 | dara < brüt (ve brüt > 0, dara ≥ 0) | **Çalışma anı** (tip değil: `KantarFisi` kaydı bunu denetlemez, veritabanında `CHECK` yok) | `NetAgirlikHesaplayici.tartimNeti` | `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `gecerliOlcumler`, `KantarTartimiTest.gi22_daraBruttenBuyukseFisKaydedilmez` |
| D6 | Bir fişin en fazla bir kalite analizi ve bir depo girişi var | Çalışma anı: "Kalite Bekliyor" denetimi; emniyet ağı: `kalite_analizi.fis_id UNIQUE`, `depo_girisi.fis_id UNIQUE` | `KaliteSiniflandirma.kaydetIslemde` | `KaliteSiniflandirmaTest.ikinciAnalizGirilemez`, `ayniFisIkinciKezDepoyaGirmez`, `SqliteAltyapiTest.veritabani_olmayanUreticiyeFis_ayniFiseIkinciAnaliz_ayniKimlikNo_reddedilir`, `KayitlarSozlesmeTest.kaliteAnalizi_girisSirasi_fisBasinaBir` |
| D7 | Bir fiş en fazla bir kez fiyatlanır; tutarı sonra değişmez | Çalışma anı: "Kalite Belirlendi" denetimi; **arayüz ile:** `IFisFiyatiKayitlari`'nda güncelleme metodu yok; emniyet ağı: `fis_fiyati.fis_id UNIQUE` | `FisFiyatlandirma.hesapla` | `FisFiyatlandirmaTest.ikinciKezFiyatlandirilamaz`, `KayitlarSozlesmeTest.fisFiyati_tutarAynenSaklanir_girisSirasi_fisBasinaBir` |
| D8 | Gün + sınıf başına tek fiyat | Çalışma anı; emniyet ağı: `gunluk_fiyat` PRIMARY KEY (tarih, sınıf) | `FiyatGirisi.gir` | `FiyatGirisiTest.ayniGunAyniSinifaIkinciFiyat_reddedilir_ilkiKalir`, `ertesiGuneAyniSinif_girilebilir`, `KayitlarSozlesmeTest.gunlukFiyat_tariheSonraGiriseGoreSirali_gunVeSinifBasinaBir` |
| D9 | Bir fiş en fazla bir kez ödenir | Çalışma anı: ödeme yalnızca `FIYATLANDI` fişleri seçer, fişi `ODEMEYE_HAZIR` yapar; emniyet ağı: `odeme_fisi.fis_id UNIQUE` | `UreticiOdemesi.odenecekFisler` | `UreticiOdemesiTest.kabulOrnegi_gi17_odenenFisIkinciKezOdenmez_netSifirdaDaKayitOlusur`, `KayitlarSozlesmeTest.sqlite_ayniFisIkiOdemeyeGiremez` |
| D10 | Net ödeme ≥ 0 | **Çalışma anı** (tip değil: `Para` eksiye izin verir, [K20](KARARLAR.md#k20)): mahsup = min(avans kalanı, kalan alacak) | `OdemeHesaplayici.hesapla` | `OdemeHesaplayiciTest.kabulOrnegi_gi16_enEskiAvansOnce_netSifir_mayisAvansindan2000Kalir`, `avansAlacaktanKucukse_tamamiMahsup_kalanOdenir` |
| D11 | Kesintiler toplamı ≤ ödeme brütü | Çalışma anı | `KesintiHesaplayici.hesapla` | `KesintiHesaplayiciTest.toplamBrutuAsarsa_hesapYapilmaz`, `UreticiOdemesiTest.kesintilerBrutuAsarsa_hicbirSeyYazilmaz`; tam eşitlik: `KesintiHesaplayiciTest.sinir_toplamTamBruteEsitse_hesaplanir_kalanSifir` |
| D12 | Açık avans ≥ 0 (bir avanstan tutarından fazlası mahsup edilmez) | Çalışma anı: mahsup ≤ kalan; eksi kalan gelirse `IllegalArgumentException`; `AvansDurumu` yalnızca kalanı > 0 olanları açık sayar. Tip değil. | `OdemeHesaplayici.hesapla`, `AvansDurumu.acikAvanslar` | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur` (2.000 → 0); eksi kalan denetimi: `OdemeHesaplayiciTest.sinir_kalaniEksiAvansReddedilir_sifirKabul` |
| D13 | Avans tutarı > 0 ve tarihi bugünden sonra değil | Çalışma anı (`Para` eksiye izin verdiği için tip değil) | `AvansKaydi.kaydet` | `AvansKaydiTest.kurallar_hicbirSeyYazilmaz`, `kabulOrnegi_gi12_avansKaydedilir_acikToplamGorunur` |
| D14 | Aynı tür için kesinti oranı aralıkları çakışmaz | Çalışma anı; ödeme anında savunma: aynı gün iki geçerli oran → `IllegalStateException`. **Veritabanında kısıt yok.** | `KesintiParametresiGirisi.gir`, `KesintiHesaplayici.hesapla` | `KesintiParametresiGirisiTest.ucGunlerDahil_ayniGundeBitenVeBaslayanCakisir`, `turKarsilastirmasi_buyukKucukHarfeDuyarsiz`, `KesintiHesaplayiciTest.ayniTurIcinIkiGecerliOran_tutarsizVeri` |
| D15 | Kimlik numarası benzersiz; geçerli TC/VKN | Tip: `KimlikNo.ayristir` (kontrol haneleri); çalışma anı: `UreticiKaydi.kaydet`; emniyet ağı: `uretici.kimlik_no UNIQUE` | `degerler/KimlikNo`, `UreticiKaydi` | `UreticiKaydiTest.ayniKimlikIkinciKezKaydedilemez`, `KimlikNoTest` |
| D16 | Düşüm (kg) ile kesinti (TL) karışmaz | **Tip:** `Agirlik` ve `Para` ayrı sınıflar; birbiriyle toplanamaz (derleyici reddeder) | `degerler/…` | Derleyici (test gerekmez) |

**Özet:** 16 değişmezin 5'i (D1, D2, D3, D15'in biçim kısmı, D16) doğrudan
**tip** ile, 1'i (D7'nin "sonra değişmez" kısmı) **arayüzde metot olmaması**
ile, geri kalanı **çalışma anı denetimi** ile korunuyor. D6, D7, D8, D9 ve
D15'te veritabanı ikinci bir emniyet ağıdır. İlk yazımda testi eksik olan iki
yer (D11'in tam sınırı, D12'deki eksi kalan denetimi) sonradan test edildi.

---

## 8. Tip tasarımı

**Neden `FisDurumu` tek bir enum, birkaç `boolean` bayrak değil?** Fişin
durumunu `tartildiMi`, `kaliteVarMi`, `fiyatlandiMi`, `odendiMi` gibi dört
ayrı doğru/yanlış alanla tutsaydık 2⁴ = **16 kombinasyon** olurdu; bunların
yalnızca 5'i anlamlıdır. "Fiyatlandı ama kalitesi yok" gibi saçma bir
kombinasyonu derleyici engellemezdi, her okuma "bu bayraklar birbiriyle
tutarlı mı?" diye sormak zorunda kalırdı. Tek enum'da yalnızca **5 değer**
vardır; geçersiz kombinasyon **yazılamaz** (Minsky: geçersiz durumu temsil
edilemez kıl). Ayrıca şu anki durum ayrı bir alan değil, durum geçmişinin son
kaydıdır: "geçmiş başka, durum başka" çelişkisi de oluşamaz
([K35](KARARLAR.md#k35)). Durumdan türeyen iki soru (`kantardaBekliyor`,
`fiyatBekliyor`) her durumun yapıcısında açıkça cevaplanır; yeni durum
eklenirse derleme bu cevapları ister ([K44](KARARLAR.md#k44)).

**Neden `Para`, `Agirlik`, `Oran`, `BirimFiyat` `private` yapıcılı `final`
sınıflar?** ([K20](KARARLAR.md#k20), [K21](KARARLAR.md#k21), [K28](KARARLAR.md#k28))
- **`private` yapıcı:** dışarıdan `new Para(...)` yazılamaz; değer yalnızca
  kuralı denetleyen fabrika metotlarıyla (`Para.tl`, `Para.yuvarla`,
  `Agirlik.kg`, `Oran.yuzde`, `BirimFiyat.tlKg`) oluşur. Yani 3 ondalıklı bir
  `Para` ya da %120'lik bir `Oran` **hiç var olamaz**.
- **`final` + değişmez alan:** bir kez oluşan değer sonradan bozulamaz.
- **`record` değil:** Java `record`'unun yapıcısı her zaman dışarıya açıktır;
  kuralı atlayıp değer üretmek mümkün olurdu.
- **İçeride `BigDecimal`, ölçek sabit, `HALF_UP` tek yerde:** kayan nokta
  hatası yok; yuvarlama kuralı değişirse tek satır değişir
  ([S9](BELIRSIZLIK_KAYDI.md#s9)).
- **Ayrı tipler:** kilogram ile lirayı toplamak derleme hatasıdır (D16).
  Çarpımlar yalnızca anlamlı yollardan yapılır: `agirlik.yuzdesi(oran)`,
  `para.yuzdesi(oran)`, `birimFiyat.tutar(agirlik)` ([K21](KARARLAR.md#k21)).

**Tipin korumadığı yerler (bilerek):** `Para` ve `Agirlik` eksi değere izin
verir ([K20](KARARLAR.md#k20), [K21](KARARLAR.md#k21)); çünkü hesap ara
sonuçlarında eksi gerekebilir. Bu yüzden "net ödeme ≥ 0", "avans > 0", "dara <
brüt" gibi kurallar tipte değil, iş akışında (çalışma anında) denetlenir.

---

## 9. Eşzamanlılık

Bir iş akışı üç adımda çalışır: **oku → kontrol et → yaz.** Örneğin ödeme önce
"Fiyatlandı" fişleri ve açık avansları okur, kesintiyi kontrol eder, sonra
ödemeyi yazar. İki istek **aynı anda** gelirse, ikisi de aynı eski veriyi
okuyup ikisi de "uygun" kararı verebilir (yarış durumu).

**Bugünkü durum (koddan okundu):**
- Sistem tek kullanıcılı, yerel çalışan bir uygulama olarak kuruldu
  (rol ve kullanıcı sayısı **AÇIK** — [S22](BELIRSIZLIK_KAYDI.md#s22)). Ama
  api bir Spring Boot sunucusudur ve aynı anda gelen iki isteği iki ayrı iş
  parçacığında çalıştırabilir.
- Veritabanı dosyadaki SQLite'tır; `SqliteVeritabani.dosya` **WAL** günlük
  kipini, **5 saniyelik bekleme** (`busy_timeout`) ayarını ve
  **`BEGIN IMMEDIATE`** işlem kipini açar ([K50](KARARLAR.md#k50)). Her
  `getConnection` yeni bir bağlantı verir. Bir işlem yazma kilidini en başta
  alır; aynı anda gelen ikinci işlem birincinin bitmesini bekler ve onun
  yazdığını görür. Böylece tek işlemde çalışan iş akışlarında (kalite,
  fiyatlandırma, ödeme, kesinti oranı) "oku → kontrol et → yaz" araya kimse
  girmeden çalışır. Okumalar beklemez (WAL).
- **Önceki hâl ve nasıl bulundu:** varsayılan (DEFERRED) kipte iki işlem aynı
  anda okuyup yazmaya geçince ikincisi beklemeden `SQLITE_BUSY` alıyor,
  kullanıcıya 500 dönüyordu; açılışta TASLAK VERİ yazılırken gelen istek
  uygulamayı düşürüyordu. İkisini de bağımsız doğrulama paketi (`dogrulama/`)
  canlı sunucuda buldu; bellek içi, tek bağlantılı API testleri göremezdi.
- Çok kayıt yazan üç iş akışı tek işlemde çalışır (§6.0); bu "yarım kayıt"
  sorununu çözer, **eşzamanlılık sorununu çözmez**.
- Kayıt numaraları güvenlidir: `KimlikSayaci.sonraki` tek bir
  `UPDATE … RETURNING` komutudur.
- Veritabanındaki UNIQUE / PRIMARY KEY kısıtları (`odeme_fisi.fis_id`,
  `kalite_analizi.fis_id`, `fis_fiyati.fis_id`, `depo_girisi.fis_id`,
  `gunluk_fiyat`, `uretici.kimlik_no`) ikinci yazmayı reddeder; bu durumda
  `DataIntegrityViolationException` oluşur. `HataYakalayici` bunu tek hata
  biçiminde **409 `KAYIT_CAKISMASI`** olarak döndürür; işlem geri alındığı için
  hiçbir şey yazılmaz (`HataYakalayiciTest.kisitIhlali409VeTekBicim`).
- **Kesinti oranı çakışması** (D14) için veritabanında kısıt yoktur.
  `KesintiParametresiGirisi.gir` ve `bitir` artık tek işlemde çalışır
  (`KesintiParametresiGirisiTest.girVeBitirTekIslemde`); SQLite WAL kipinde
  aynı anda yalnızca bir yazma işlemi ilerler. Eşzamanlı giriş yine de test
  edilmedi; çakışan iki kayıt bir şekilde yazılırsa sonraki ödeme
  `IllegalStateException` ile durur (son savunma).

**Ölçülen (K50):**

| Durum | Sonuç | Test |
|---|---|---|
| Aynı üreticiye aynı anda 6 ödeme isteği | Tam 1 ödeme (201), 5'i `ODENECEK_FIS_YOK` (422); fiş bir kez ödenir | `EszamanliIstekTest.ayniUreticiyeAyniAndaAltiOdeme_yalnizcaBiriKaydedilir`, `dogrulama/09_eszamanlilik.test.mjs` |
| Aynı fişe aynı anda 5 kalite analizi | Tam 1 analiz, tek depo girişi | `dogrulama/09_eszamanlilik.test.mjs` |
| Aynı anda 20 tartım | 20'si kaydedilir, numaralar farklı | `EszamanliIstekTest.ayniAndaYirmiTartim_hepsiKaydedilir_numaralarFarkli`, `dogrulama/09_eszamanlilik.test.mjs` |
| İki "oku → yaz" işlemi aynı anda (veritabanı düzeyi) | İkisi de başarılı, sırayla | `SqliteAltyapiTest.dosyadakiVeritabani_ayniAndaIkiOkuYazIslemi_siraylaCalisir_hataYok` |

> **Kalan AÇIK — [S32](BELIRSIZLIK_KAYDI.md#s32).** Tek işlemde çalışmayan
> akışlar (üretici kaydı, tartım, avans, günlük fiyat) "oku → yaz"ı iki ayrı
> komutla yapar; aynı kimlik noyla aynı anda iki üretici gibi bir yarışta
> ikinci yazmayı veritabanı kısıtı durdurur (409 `KAYIT_CAKISMASI`). Aynı
> tür için aynı anda iki kesinti oranı tek işlemde ve sırayla çalışır, ama
> ayrıca test edilmedi. Bir yazma 5 saniyeden uzun sürerse bekleyen istek 500
> `BEKLENMEYEN_HATA` alır. Müşteriye sorulacak soru: "Kantar,
> kalite ve kasa aynı anda farklı bilgisayarlardan mı çalışacak?" — cevap
> "evet" ise SQLite yerine çok kullanıcılı bir veritabanı ve kullanıcı/rol
> kararı (S22) gerekir; ödeme için eşzamanlı test artık var.

---

## 10. Bilinen boşluklar (tek listede)

Testi olmayan ya da yalnızca dolaylı kanıtı olan yerler:

1. ~~`—` hücreleri, testi yok~~ — beş hücre için olumsuz testler eklendi (§4.2).
2. `—` hücreleri, yalnızca **dolaylı**: A × `KALITE_BELIRLENDI` / `FIYATLANDI` /
   `ODEMEYE_HAZIR` (`gecisTablosu`), G sütunundaki dört hücre (`ApiSozlesmesiTest`).
3. ~~Sınır: kesintiler toplamı tam brüte eşit~~ — test eklendi (§4.3, D11).
4. Sınır: kesin net 0,001 kg **iş akışı** düzeyinde (hesaplayıcıda var).
5. ~~D12: eksi avans kalanı~~ — test eklendi.
6. ~~Dokunulmayanlar: başka üreticiler~~ — ödeme ve güncelleme için API testleri eklendi (§6.5, §6.6).
7. Eşzamanlılık: hiç test yok (§9, [S32](BELIRSIZLIK_KAYDI.md#s32)).

Kimse karar vermemiş konular: tablodaki **11 `?` hücresi** (S24, S28, S20),
ödeme durumları (S20, S28), kalite ve fiyat düzeltme (S29, S26), eşzamanlılık
([S32](BELIRSIZLIK_KAYDI.md#s32)); ödemenin hangi IBAN'a yapıldığı ([S33](BELIRSIZLIK_KAYDI.md#s33)).
