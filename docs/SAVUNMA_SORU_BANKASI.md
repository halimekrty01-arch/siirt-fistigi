# Savunma Soru Bankası

Sözlü savunmada sorulması en olası 20 soru, örnek cevaplarıyla. Sorular
dersin Hafta 3–9 konularına ve Brooks'un zorluklarına göre gruplandı.

Bu belge [Savunma Rehberi](SAVUNMA_REHBERI.md)'nin tamamlayıcısıdır. Rehber
bir **harita**dır: her kural nerede, hangi test onu koruyor. Bu belge ise
o haritayla **nasıl konuşulacağını** gösterir.

> **Ezberlemeyin.** Naur'a göre programın teorisi kodu yazanın kafasındadır;
> hoca o teorinin sizde olup olmadığını sınar. Örnek cevaplar bir
> **iskelet**tir: sırayı, dayanak noktalarını (K/S numarası, test adı) ve
> ölçülmüş sayıları aklınızda tutun; cümleleri kendiniz kurun.

---

## Nasıl çalışılır?

1. **Oku, kapat, söyle.** Soruyu okuyun, cevabı kapatın, sesli ve kendi
   cümlelerinizle cevaplayın. Sonra karşılaştırın: hangi dayanak noktasını
   unuttunuz?
2. **Kanıtı aç.** Her cevabın altındaki "Kanıt" satırındaki testi ya da
   belgeyi gerçekten açın. Hoca "gösterin" diyecek.
3. **Canlı prova.** Soru 18 ve 19'daki değişiklikleri bir kez kendi elinizle
   yapın: satırı değiştirin, `.\mvnw.cmd verify` çalıştırın, kırılan testleri
   okuyun, `git checkout -- <dosya>` ile geri alın.

Her soruda dört parça var:

| Parça | Ne işe yarar? |
|---|---|
| **Kısa cevap** | 30 saniyede söylenecek özet. Zaman azsa yalnızca bu. |
| **Ayrıntılı cevap** | 1–2 dakikalık tam cevap: gerekçe, örnek, sınır. |
| **Kanıt** | Gösterilecek dosya, test, karar (K) ya da belirsizlik (S) kaydı. |
| **Ek soru** | Hocanın büyük olasılıkla soracağı devam sorusu ve cevabı. |

**Tarih notu:** Sayılar (kırılan test sayıları, test toplamları)
2026-12-18'de ölçüldü. Kod değiştikçe değişebilir; savunmadan önce
`.\mvnw.cmd verify` ile güncel test sayısına bakın.

---

## İçindekiler

| # | Soru | Konu | Hafta |
|---|---|---|---|
| 1 | [Royce şelaleyi savundu mu? Hangi süreci izlediniz?](#soru-1-süreç) | Süreç | 3 |
| 2 | [Gönderim belirsizliği örneği ve çözümü](#soru-2-belirsizlik-türleri) | Belirsizlik | 4 |
| 3 | [Bir kabul kriterini okuyun; neden dışarıdan gözlenebilir?](#soru-3-kabul-kriteri) | Kabul kriterleri | 5 |
| 4 | ["Doğru hesaplamalı" bir kalite gereksinimi mi?](#soru-4-kalite-senaryosu) | Kalite senaryosu | 5 |
| 5 | [Fişin durumları ve "?" hücresi](#soru-5-durum-makinesi) | Durum makinesi | 6 |
| 6 | ["Ödeme kaydet"in sözleşmesi](#soru-6-işlem-sözleşmesi) | Sözleşmeler | 6 |
| 7 | [Değişmez nerede zorlanır: tip, çalışma anı, veritabanı?](#soru-7-değişmezler) | Değişmezler | 6 |
| 8 | [Para neden `double` değil?](#soru-8-para-ve-kayan-nokta) | Tip tasarımı | 6 |
| 9 | [Kodda `LocalDate.now()` neden yok?](#soru-9-zaman) | Test edilebilirlik | 6 |
| 10 | [`cekirdek` hangi kararı gizliyor? Yeni kesinti türü kaç dosya?](#soru-10-modülerlik) | Modülerlik | 7 |
| 11 | [Neden mikroservis değil?](#soru-11-mimari-stil-ve-ödünleşim) | Mimari stil | 8 |
| 12 | [TC kimlik no ve IBAN: KVKK için ne yaptınız?](#soru-12-kişisel-veri) | Güvenlik | 8 |
| 13 | [ADR-003: seçenekler, gerekçe, olumsuz sonuç](#soru-13-mimari-karar-kaydı) | Karar kayıtları | 9 |
| 14 | [Hyrum yasası ve API'niz](#soru-14-hyrum-yasası) | Arayüz sözleşmesi | 9 |
| 15 | ["Düşüm" ile "kesinti" farkı](#soru-15-ortak-dil) | Ortak dil | 9 |
| 16 | [C4 bağlam ve kapsayıcı; `cekirdek` kapsayıcı mı?](#soru-16-c4-modeli) | C4 | 9 |
| 17 | [Hangi tasarım kalıpları, neden?](#soru-17-tasarım-kalıpları) | Kalıplar | 9 |
| 18 | ["Avans en büyükten mahsup edilsin" talebi](#soru-18-değişiklik-talebi) | Değişkenlik | 11 |
| 19 | [Canlı değişiklik: dara brüte eşit olabilsin](#soru-19-canlı-değişiklik) | Sorumluluk | savunma |
| 20 | [Brooks'un hangi zorluğu sizi en çok zorladı?](#soru-20-brooks) | Büyük resim | 1–2 |

---

## A. Süreç ve belirsizlik

### Soru 1: Süreç

> "Royce 1970'te şelale modelini mi savundu? Siz bu projede hangi süreci
> izlediniz?"

**Kısa cevap:** Hayır. Royce "şelale" kelimesini hiç kullanmaz; testin en
sonda olduğu tek geçişli modeli riskli diye eleştirir ve "iki kez yap" der.
Ben artımlı, riske göre sıralanmış bir süreç izledim: en riskli şey (para)
önce, test koddan önce, pilot sürüm sonra atıldı.

**Ayrıntılı cevap:**
- **Royce'un uyarısı:** Test en sondaysa bir gereksinim hatası en pahalı anda
  ortaya çıkar. Çözümü: önce bir pilot sürüm. Brooks da aynısını söyler:
  "İlk sistem zaten atılacak; atılmak üzere planla."
- **Riskli olan önce (Boehm'in spiral modeline yakın):** İlk iş ekran değil,
  `Para` tipiydi. Para hatası en pahalı hataydı; ondalık ve yuvarlama
  kuralları en başta testlerle sabitlendi ([K20](KARARLAR.md#k20),
  [K21](KARARLAR.md#k21)).
- **Pilot gerçekten atıldı:** İlk sürümde kayıtlar bellekteydi, arayüzde
  "TASLAK VERİ" vardı ([K24](KARARLAR.md#k24), [K33](KARARLAR.md#k33)).
  Sonra bellek kayıtları atıldı, SQLite'a geçildi ([K43](KARARLAR.md#k43));
  çekirdeğin iş kuralları bu geçişte hiç değişmedi.
- **Test başta:** Her adımda önce gereksinim belgesindeki kabul örneği teste
  yazıldı (adı `kabulOrnegi_…` ile başlayan testler), sonra kod.
- **Küçük, kapalı adımlar:** M1–M8; her adımın sonunda bütün testler ve
  onaylı bir commit ([K11](KARARLAR.md#k11)).

**Kanıt:** `git log --oneline` (adım adım commit'ler);
[Kararlar](KARARLAR.md) K20 → K33 → K43 sırası.

**Ek soru:** "Çevik manifesto belgeyi reddetmez mi? Sizin bu kadar belgeniz
var." → Reddetmez; "kapsamlı belgeye **göre** çalışan yazılım" der, yani
öncelik sırasıdır. Bizde belgeler kodla birlikte yaşıyor ve bekçi testlerle
kodla eşit tutuluyor (`ApiSozlesmesiTest`); belge kodun yerine geçmiyor,
kodun teorisini taşıyor.

### Soru 2: Belirsizlik türleri

> "Belirsizlik kaydınızda kaç tür var? Bir gönderim belirsizliği örneği verin
> ve onu nasıl çözdüğünüzü gösterin."

**Kısa cevap:** Altı tür: sözcüksel, yapısal, kapsam, gönderim, muğlaklık,
eksiklik. Gönderim örneği "günün fiyatı" (S7): hangi gün? Müşteriye senaryo
sordum; cevap gelene kadar teslim günü VARSAYIM (DOĞRULANMALI), kodda tek
yerde.

**Ayrıntılı cevap:**
- **Altı tür:** sözcüksel (kelimenin iki anlamı: "fire"), yapısal (cümlenin
  dizilişi), kapsam ("her", "tüm" neyi kapsıyor), gönderim (ifade neyi
  işaret ediyor), muğlaklık (ölçülemeyen: "hızlı"), eksiklik (bilgi hiç yok).
- **Örnek, [S7](BELIRSIZLIK_KAYDI.md#s7):** "Günün fiyatı uygulanır" — teslim
  günü mü, fiyatlandırma günü mü, ödeme günü mü? Fiyat her gün değiştiği için
  cevap paranın kendisini değiştirir.
- **Soyut değil, senaryo sorusu:** "Üretici 10 Eylül'de teslim etti, o gün
  fiyat 280 TL; ödeme 20 Eylül'de, o gün 300 TL. Hangisi uygulanır?"
- **Geçici seçim:** teslim günü; **VARSAYIM (DOĞRULANMALI)**, kodda tek yerde:
  `FiyatBelirlemeKurali.fiyatGunu`.
- **Cevap farklı gelirse:** Prova 3'te ölçüldü — 3 dosya değişir; çekirdekte
  7, API'de 37 test kırılır ([Savunma Rehberi §3](SAVUNMA_REHBERI.md)).

**Kanıt:** `FiyatBelirlemeKuraliTest.kabulOrnegi_gi10_teslimGunununFiyatiUygulanir_odemeGunununDegil`;
[Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md) (S1–S37).

**Ek soru:** "VARSAYIM ile AÇIK farkı ne?" → VARSAYIM: geçici bir seçim
yaptım, kodda tek yerde duruyor, doğrulanmalı (ör. S7 teslim günü). AÇIK:
geçici seçim bile yok, o konuya dayanan kod yazılmadı (ör.
[S20](BELIRSIZLIK_KAYDI.md#s20) ödeme onayı, [S24](BELIRSIZLIK_KAYDI.md#s24)
fiş iptali) ([K26](KARARLAR.md#k26)).

---

## B. Kabul kriterleri ve kalite

### Soru 3: Kabul kriteri

> "Fiş fiyatlandırmanın kabul kriterini Verilen / Olduğunda / O zaman
> biçiminde okuyun. Neden dışarıdan gözlenebilir, testi sistemi nasıl
> çağırıyor?"

**Kısa cevap:** Verilen 123,456 kg ve teslim günü 285,50 TL/kg; Olduğunda
`POST /api/fis-fiyatlari`; O zaman yanıtta 35.246,69 TL ve durum
"Fiyatlandı". Sonuç veritabanından değil, HTTP yanıtından okunuyor; test
sistemi yalnızca HTTP ile çağırıyor.

**Ayrıntılı cevap:**
- **Kriter Gİ-11.1:** Verilen: kesin net 123,456 kg, sınıf 1. Sınıf Ana
  Çıtlak, durum Kalite Belirlendi, teslim günü fiyatı 285,50 TL/kg.
  Olduğunda: fiş fiyatlandırılır. O zaman: tutar **35.246,69 TL**
  (35.246,688 kuruşa bir kez, yarım yukarı yuvarlandı), durum **Fiyatlandı**.
- **Dört kural:** somut değer (35.246,68 gelirse yakalar), tek olay, test
  edilebilir, dışarıdan gözlenebilir. "Hiçbir şey değişmez" türü sonuçlar da
  bir `GET` isteğiyle dışarıdan doğrulanır.
- **Neden önemli:** Gizli kabul testleri sistemin içini göremez; yalnızca
  HTTP'yi görür. Veritabanı değişse de kriter aynı kalır.
- **Test, yalnızca HTTP:** fiş kes (133,456 − 10 = 123,456) → analiz (nem ve
  yabancı madde %0) → fiyat yokken `FIYAT_BULUNAMADI` (422) → teslim gününe
  285,50 gir → fiyatlandır → 35246.69 ve `FIYATLANDI`.
- **Testin işe yaradığının kanıtı:** yuvarlama bilerek `HALF_UP`'tan `DOWN`'a
  çevrildi; test "35246.69 beklendi, 35246.68 geldi" diye kırıldı.

**Kanıt:** `KaraKutuKabulTest.gi11_ucundanUca_123_456kg_x_285_50_35246_69`,
`FisFiyatlandirmaTest.kabulOrnegi_gi11_tutarKurusaBirKezYuvarlanir_fisFiyatlandiyaGecer`;
[Kabul Kriterleri](KABUL_KRITERLERI.md) (84 kriter, hepsi testli; arama Gİ-03 arayüz testinde).

**Ek soru:** "Neden 123,456 gibi garip bir sayı?" → Bilerek: üç ondalık
ağırlığın en ince hassasiyeti; çarpım yarım kuruşun üstüne (0,688) düşüyor.
Böylece yuvarlama kuralı ve **kaç kez** yuvarlandığı sınanıyor. 100 kg × 300
TL bu hatayı asla yakalamazdı.

### Soru 4: Kalite senaryosu

> "'Sistem doğru hesaplamalı' bir kalite gereksinimi mi? Değilse nasıl
> ölçülebilir hâle getirdiniz?"

**Kısa cevap:** Hayır, "doğru" bir muğlaklık. Dört soruluk kalite
senaryosuna çevirdim (KAL-1): ne zaman, ne olunca, sistem ne yapmalı, ne
kadar iyi. "Ne kadar iyi" = elle hesapla fark 0 kuruş; artık bir test.

**Ayrıntılı cevap:**
- **Ne zaman?** Muhasebe bir ödemeyi hesaplarken.
- **Ne olunca?** İki fiş 10,25 TL + 10,25 TL; stopaj %2; 5,00 TL açık avans.
- **Sistem ne yapmalı?** Brüt 20,50; stopaj 0,41; net alacak 20,09; mahsup
  5,00; net ödeme 15,09 TL; satırların toplamı net ödemeye eşit.
- **Ne kadar iyi?** Elle hesapla fark **0 kuruş** — VARSAYIM (DOĞRULANMALI).
- **ISO 25010:** işlevsel uygunluk → işlevsel doğruluk.

**Kanıt:** `OdemeHesaplayiciTest.kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit`;
[Kapsam ve Senaryolar §4](KAPSAM_VE_SENARYOLAR.md) (KAL-1…KAL-7).

**Ek soru:** "Yazamadığınız bir kalite senaryosu var mı?" → Var: performans
(GİO-02, "kantarda kuyruk oluşmaz") için ölçüm yapılmadı; eşik VARSAYIM ve
testi yok. Müşterinin elle hesaplanmış örnek fiş seti de istendi, gelmedi
([S19](BELIRSIZLIK_KAYDI.md#s19), AÇIK). Bunları "yapıldı" gibi göstermedim.

---

## C. Durumlar, sözleşmeler ve tipler

### Soru 5: Durum makinesi

> "Kantar fişinin durumlarını sırayla söyleyin. Geçiş tablonuzdaki bir '?'
> hücresini açıklayın: ne anlama geliyor, sistem bugün ne yapıyor, neden
> kendiniz karar vermediniz?"

**Kısa cevap:** Tartıldı → Kalite Bekliyor → Kalite Belirlendi → Fiyatlandı
→ Ödemeye Hazır. "?" kimsenin karar vermediği hücre, yani müşteri sorusu.
Örnek: fiyatlanmış fişe "düzeltme" — bugün mümkün değil; bu bir iş kararı,
S24'e yazıldı.

**Ayrıntılı cevap:**
- **Tartıldı ara durumdur:** fiş kaydedildiği an aynı zamanla Kalite
  Bekliyor'a geçer; yalnızca durum geçmişinde görünür.
- **Geçişler açık tabloda:** `FisDurumGecisi.GECISLER`; her iş akışı durumu
  yalnızca `gecir` ile değiştirir; tablo dışı geçiş `DURUM_GECISI_GECERSIZ`.
  Enum sırasına dayanan karar yok ([K44](KARARLAR.md#k44)).
- **Hücre türleri:** durum adı = karar verilmiş geçiş; "—" = gerekçeli red,
  hiçbir şey değişmez (her birinin olumsuz testi var); "?" = karar yok.
- **Sayım:** 5 durum × 7 olay = 35 hücre; 11 "?" — hepsi kodda olmayan üç
  olayda: iptal isteği, düzeltme, ödeme iptali.
- **Örnek "?":** Görevli brütü 1.250 yerine 12.500 yazdı, fiş fiyatlandı.
  Fiş silinir mi, iptal edilip yenisi mi kesilir, düzeltilip eski değer mi
  saklanır? Kim yapabilir? Depoya girdiyse stok ([S29](BELIRSIZLIK_KAYDI.md#s29)),
  ödendiyse para ([S28](BELIRSIZLIK_KAYDI.md#s28)) da düzelmeli. Ben birini
  seçseydim gizli testler başkasını bekliyorsa sistem sessizce yanlış
  davranırdı → [S24](BELIRSIZLIK_KAYDI.md#s24), AÇIK.
- **Güvence:** yeni bir durum (ör. `IPTAL`) eklenirse derleyici iki iş
  sorusunu ister, bekçi test geçiş satırını ister.

**Kanıt:** [Durumlar ve Sözleşmeler §3](DURUM_VE_SOZLESMELER.md);
`FisDurumGecisiTest.herDurumunGecisSatiriVar`; Savunma Rehberi Prova 5.

**Ek soru:** "'—' de bir 'hayır' değil mi?" → "—" benim verdiğim, gerekçesi
olan bir hayır (ör. fiş iki kez fiyatlandırılamaz, tutar bir kez sabitlenir —
[K37](KARARLAR.md#k37)) ve testi var. "?"de ne evet ne hayır dedim; bu bir
karar değil, bir eksiklik.

### Soru 6: İşlem sözleşmesi

> "'Ödeme kaydet' işleminin sözleşmesini söyleyin: ön koşul, son koşul,
> değişmezler, dokunulmayanlar."

**Kısa cevap:** Ön koşul: üretici var, en az bir "Fiyatlandı" fiş var,
kesintiler brütü aşmıyor. Son koşul: ödeme kaydı ve bütün "Fiyatlandı" fişler
"Ödemeye Hazır". Değişmez: net ≥ 0. Dokunulmayan: başka üreticilerin
kayıtları. Hepsi tek işlemde.

**Ayrıntılı cevap:**
- **Ön koşul (denetim sırasıyla):** `URETICI_BULUNAMADI` →
  `ODENECEK_FIS_YOK` → `KESINTI_TOPLAMI_BRUTU_ASIYOR`.
- **Son koşul:** yeni ödeme, tarihi bugün; üreticinin **bütün** "Fiyatlandı"
  fişleri girdi ve "Ödemeye Hazır" oldu; kesintiler ödeme gününün oranıyla,
  brüt üzerinden, tür başına bir kez; avanslar en eskisinden mahsup; net =
  brüt − kesintiler − mahsuplar.
- **Değişmezler:** net ödeme ≥ 0; bir avanstan düşülen toplam o avansı aşmaz;
  bir fiş en fazla bir ödemede; döküm satırlarının toplamı net ödemeye kuruşu
  kuruşuna eşit.
- **Dokunulmayanlar:** "Fiyatlandı" olmayan fişler, fiş tutarları, geçmiş
  ödemeler, avans kayıtlarının kendisi, kesinti oranları, **başka
  üreticilerin** kayıtları.
- **Ya hep ya hiç:** ödeme ve bütün fiş durumları `ICalismaBirimi.tekIslemde`
  içinde.

**Kanıt:** `OdemeControllerTest.odeme_baskaUreticininKayitlarinaDokunmaz`
(2 numaralı üreticiye ödeme; 3 numaralının beş listesi aynı kalır),
`KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz`;
[Durumlar ve Sözleşmeler §6.5](DURUM_VE_SOZLESMELER.md).

**Ek soru:** "'Dokunulmayanlar' neden ayrıca yazılıyor? Son koşul yetmez mi?"
→ Son koşul neyin **değiştiğini** söyler; hatalı bir sürüm söylenenleri doğru
yapıp **başka bir şeyi de** bozabilir (ör. yanlış üreticinin fişlerini
kapatmak). Dokunulmayanlar o yan etkiyi yakalayan testlerin kaynağıdır.

### Soru 7: Değişmezler

> "Bir değişmezi nerede zorlarsınız: tipte mi, çalışma anında mı,
> veritabanında mı? Örnek verin."

**Kısa cevap:** Üç seviye, mümkünse en erkeni: "para ≤ 2 ondalık" tipte
(öyle bir para var olamaz); "dara < brüt" çalışma anında; "fişin tek
analizi" iş akışında ve veritabanında `UNIQUE` kısıtıyla.

**Ayrıntılı cevap:**
- **Tipte (en güçlü), D1:** `Para`'nın yapıcısı `private`; giriş yalnızca
  `Para.tl` (katı) ya da `Para.yuvarla`. Denetlemeyi unutmak mümkün değil.
- **Çalışma anında, D5:** dara < brüt iki değer arasındaki ilişki; tek tip
  ifade edemez. `NetAgirlikHesaplayici.tartimNeti` denetler, `IsKuraliIhlali`
  fırlatır ([K22](KARARLAR.md#k22)).
- **Veritabanında (emniyet ağı), D6:** önce iş akışı "fiş Kalite Bekliyor
  mu?" diye bakar; iki kişi aynı anda yazarsa `kalite_analizi.fis_id UNIQUE`
  ikinciyi reddeder → 409 `KAYIT_CAKISMASI`, hiçbir şey yazılmaz.
- **Dürüst not:** D5 için veritabanında `CHECK` yok; bugün yalnızca bizim
  kodumuz yazdığı için yeterli, belgede açıkça yazılı.

**Kanıt:** [Durumlar ve Sözleşmeler §7](DURUM_VE_SOZLESMELER.md) (D1–D16);
`HataYakalayiciTest.kisitIhlali409VeTekBicim`,
`SqliteAltyapiTest.veritabani_olmayanUreticiyeFis_ayniFiseIkinciAnaliz_ayniKimlikNo_reddedilir`.

**Ek soru:** "Aynı anda iki kullanıcı olursa?" → Tek kullanıcı bir VARSAYIM
(DOĞRULANMALI), [S32](BELIRSIZLIK_KAYDI.md#s32). Çok adımlı iş akışları tek
işlemde; SQLite WAL kipinde aynı anda bir yazma ilerler; kısıt ihlali 409.
Yarışın kendisi test edilmedi — bunu da yazdım.

### Soru 8: Para ve kayan nokta

> "Neden parayı `double` ile tutmadınız?"

**Kısa cevap:** `double` 0,1'i tam tutamaz; 0,1 + 0,2 = 0,30000000000000004.
Binlerce fişte kuruş farkı birikir. Para `BigDecimal` içeren kendi `Para`
tipinde, en fazla 2 ondalık, yuvarlama tek yerde, veritabanında kuruş `long`.

**Ayrıntılı cevap:**
- Hesaplar `BigDecimal` ([K1](KARARLAR.md#k1)); `Para` ≤ 2 ondalık, yuvarlama
  yalnızca `Para.yuvarla` ([K20](KARARLAR.md#k20)).
- Veritabanında para kuruş, ağırlık gram, oran baz puan, birim fiyat
  kuruş/kg olarak **tam sayı** ([K43](KARARLAR.md#k43)); dönüşümü her tipin
  kendi katı metodu yapar (`Para.kurus` / `Para.kurustan`).
- `Para` ile `Agirlik` ayrı tipler: derleyici kg ile TL'yi toplamaya izin
  vermez. Çarpımlar adlı metotlarla: `birimFiyat.tutar(agirlik)` → `Para`
  ([K21](KARARLAR.md#k21)).

**Kanıt:** `ParaTest.toplamaKayanNoktaHatasiYapmaz`;
`cekirdek/…/degerler/Para.java`.

**Ek soru:** "Yarım kuruş neden yukarı?" → Bu bir VARSAYIM (DOĞRULANMALI),
[S9](BELIRSIZLIK_KAYDI.md#s9). Kural tek sabitte: `Para.YUVARLAMA_KURALI`.
Değişirse tek satır; Prova 2'de ölçüldü: 4 test güncellenir.

### Soru 9: Zaman

> "Kodunuzda `LocalDate.now()` neden yok?"

**Kısa cevap:** Argümansız `now()` her çalıştırmada farklıdır; test sonucu
günün tarihine bağlı olur. Bizde zaman iş kuralı. `java.time.Clock` dışarıdan
verilir: uygulamada Türkiye saati, testte sabit saat.

**Ayrıntılı cevap:**
- Zamana bağlı kurallar: fiyat teslim gününe göre seçilir; avans tarihi
  gelecekte olamaz (`AVANS_TARIHI_GELECEKTE`); kesinti oranı ödeme gününe göre
  seçilir.
- [K7](KARARLAR.md#k7): `Clock` enjekte edilir; uygulamada tek saat
  (`Yapilandirma.saat`), testlerde sabit saat → her bilgisayarda, her gün
  aynı sonuç.
- Saat tek yerden geldiği için saat dilimi sorusu da tek yere bağlı
  ([S16](BELIRSIZLIK_KAYDI.md#s16)).

**Kanıt:** `api/…/ortak/Yapilandirma.java` (`saat`); çekirdek testlerindeki
sabit `Clock` kullanımı.

**Ek soru:** "Gece 23:50'de tartılan fişin analizi ertesi gün girilirse depo
girişi hangi güne yazılır?" → Analiz gününe değil **teslim gününe**
([K40](KARARLAR.md#k40)); test:
`KaliteSiniflandirmaTest.depoGirisTarihi_analizGunuDegilTeslimGunu`.

---

## D. Modülerlik ve mimari

### Soru 10: Modülerlik

> "`cekirdek` modülü hangi kararı gizliyor? Yarın yeni bir kesinti türü
> (Ziraat Odası aidatı) eklense kaç dosya değişir?"

**Kısa cevap:** `cekirdek` işin kurallarını gizler ve onları teknolojiden
ayırır; hiçbir çatıyı tanımaz (Maven ile zorlanır). Yeni kesinti türü:
**sıfır dosya** — türler parametre kaydı (K14). Ölçüldü (Prova 4).

**Ayrıntılı cevap:**
- **Parnas:** modül işin adımlarına göre değil, değişmesi muhtemel bir karara
  göre ayrılır.
- `cekirdek/pom.xml`'de yalnızca JUnit var; içeride bir veritabanı sınıfı
  kullanılırsa derleme kırılır.
- İçeride her parça kendi kararını gizler: `Para` (ondalık, yuvarlama),
  `KesintiHesaplayici` (taban, seviye, oran günü), `OdemeHesaplayici` (zincir
  ve mahsup sırası), `FisDurumGecisi` (geçişler).
- **Etki tablosu (adımlara göre A / bizim B):** yeni kesinti türü 2 / **0**;
  yuvarlama 4 / **1**; veritabanı değişimi 7 / **2**.
- **Dürüst satır:** "fiyat fiyatlandırma gününe göre" değişikliğinde bizim
  tasarım daha kötü: 3 dosya; çekirdekte 7, API'de 37 test kırıldı. Her
  ayrıştırma bazı değişiklikleri ucuzlatır, bazılarını pahalılaştırır.

**Kanıt:** `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran`
(Bağ-Kur %1,5 eklenir, 1.000 TL'de toplam kesinti 38,00 TL);
[Mimari §2–3](MIMARI.md).

**Ek soru:** "Kesinti net üzerinden alınsın derse?" → Bu oran değil **kural**
değişikliği: yalnızca `KesintiHesaplayici` değişir
([S8](BELIRSIZLIK_KAYDI.md#s8), [S14](BELIRSIZLIK_KAYDI.md#s14)). Sık
değişecek veriyi parametreye, seyrek değişecek ama belirsiz kuralı tek
sınıfa koydum; önce `KesintiHesaplayiciTest.herKesintiBruttenHesaplanir_zincirlemeDegil`
kırılır.

### Soru 11: Mimari stil ve ödünleşim

> "Neden mikroservis kullanmadınız? Modern değil mi?"

**Kısa cevap:** Stil modaya değil kalite önceliğine göre seçilir. En önemli
niteliğimiz doğruluk ve tutarlılık: ödeme, fiş durumları ve mahsuplar tek
veritabanı işleminde. Bedeli: bir parça çökerse hepsi durur — bilerek kabul
edildi.

**Ayrıntılı cevap:**
- **Modüler monolit, içi hexagonal** ([K48](KARARLAR.md#k48), ADR-001).
- **Ödünleşim tablosu:** monolit performansta (+ süreç içi), tutarlılıkta
  (+ tek işlem), bakımda (+ tek derleme), işletim yükünde (+ tek süreç),
  iki kişilik geliştirmede (+) önde; **güvenilirlikte (−)**: hepsi birden
  durur, mikroservis kısmen ayakta kalabilirdi (±).
- Tek kooperatifte yarım kalmış bir ödeme, birkaç dakikalık kesintiden çok
  daha pahalı.
- Olay güdümlü stil de seçilmedi; gerekçesi aynı kayıtta.
- İçerideki portlar sayesinde ileride bir parça ayrılacaksa sınırlar çizili.

**Kanıt:** [Mimari §1, §8](MIMARI.md); [Kararlar → ADR-001](KARARLAR.md#mimari-karar-kayıtları-adr).

**Ek soru:** "Hexagonal ne demek, kodda gösterin." → Merkez `cekirdek`;
giden portlar `cekirdek/…/kayitlar/I...Kayitlari` ve `ICalismaBirimi`;
bağdaştırıcılar `veri/…/sqlite/Sqlite...Kayitlari`; gelen taraf
`api`'deki controller'lar. Testlerde sahte bağdaştırıcılar (ör.
`ListeKayitlari`) aynı portu uygular; çekirdek testleri veritabanı olmadan
çalışır.

### Soru 12: Kişisel veri

> "TC kimlik numarası ve IBAN tutuyorsunuz. KVKK için ne yaptınız?"

**Kısa cevap:** API kimlik no ve IBAN'ı dışarıya her zaman maskeli verir;
kimlik no kayıttan sonra değiştirilemez; girişte TC kontrol haneleri ve IBAN
mod-97 denetlenir. Yetkilendirme, HTTPS ve dosya şifreleme yok — AÇIK olarak
kayıtlı.

**Ayrıntılı cevap:**
- **Yapılan** (ADR-006, [K34](KARARLAR.md#k34)): maskeli çıktı
  `"100******46"`, `"TR46 **** 1001"`; arayüz tam değeri hiç görmüyor.
  Güncellemede kimlik no gönderilirse 400 ([K47](KARARLAR.md#k47)).
- **Yapılmayan:** kullanıcı girişi ve yetki ([S21](BELIRSIZLIK_KAYDI.md#s21)),
  HTTPS yönlendirmesi ([S2](BELIRSIZLIK_KAYDI.md#s2)), veritabanı şifreleme.
- Maskeleme tek başına KVKK uyumu değil; eldeki bilgiyle en güvenli
  varsayılan. ISO 25010: güvenlik → gizlilik (en önemli üç nitelikten biri).

**Kanıt:** `UreticiControllerTest` (maskeli çıktı),
`UreticiControllerTest.gi02_olmayanUretici404_kuralIhlali422_kimlikNo400`;
[Mimari §6](MIMARI.md).

**Ek soru:** "Ödeme hangi IBAN'a yapıldı, sonradan bulunabilir mi?" → Hayır;
ödeme kaydı IBAN saklamıyor ve IBAN güncellenebiliyor. Bu bir AÇIK soru:
[S33](BELIRSIZLIK_KAYDI.md#s33).

---

## E. Kararlar ve ortak dil

### Soru 13: Mimari karar kaydı

> "ADR-003'ü anlatın: hangi seçenekleri reddettiniz, neden? Olumsuz sonucu
> ne, nasıl izliyorsunuz?"

**Kısa cevap:** Üç seçenek: bellek, SQLite + JPA, SQLite + açık SQL. Bellek
veriyi kaybeder; JPA `record` modellerle çalışmaz ve SQLite'ı resmî
desteklemez. Açık SQL seçildi. Olumsuz: şema göç aracı yok, çok kullanıcı
VARSAYIM (S32), yedekleme AÇIK.

**Ayrıntılı cevap:**
- **Bağlam:** veri uygulama kapanınca kaybolmamalı (GİO-05); modeller
  değiştirilemez `record`; savunmada yazım canlı açıklanabilmeli.
- **(a) bellek:** reddedildi, GİO-05'i çiğner (yalnız prototipti,
  [K33](KARARLAR.md#k33)).
- **(b) JPA/Hibernate:** her model için ikinci bir varlık sınıfı ve eşleme
  (≈20 dosya); SQLite yalnızca topluluk lehçesiyle; SQL arka planda üretilir.
- **(c) `JdbcClient` + açık SQL:** seçildi ([K43](KARARLAR.md#k43)); para ve
  ağırlık tam sayı sütunlarda; çok kayda yazan akışlar tek işlemde; çekirdek
  veritabanından habersiz.
- **Olumsuz sonuçlar (kayıtta açıkça):** şema göç aracı yok; bağlantı havuzu
  yok; çok kullanıcı VARSAYIM ([S32](BELIRSIZLIK_KAYDI.md#s32)); yedekleme
  AÇIK; İşlem Günlüğü hâlâ bellekte.

**Kanıt:** `KaliciVeritabaniTest` (kapat-aç kalıcılığı), `KayitlarSozlesmeTest`;
[Kararlar → ADR-003](KARARLAR.md#mimari-karar-kayıtları-adr).

**Ek soru:** "Beş görevli aynı anda çalışacak derse?" → S32 kapanır, K43'e
ek kayıt. Değişen yalnızca `veri` modülü: yeni `...Kayitlari` sınıfları
yazılır; çekirdek ve iş kuralı testleri aynı kalır; `KayitlarSozlesmeTest`
yeni veritabanına karşı çalıştırılır.

### Soru 14: Hyrum yasası

> "Hyrum yasası nedir? API'nizde belgede olmadığı hâlde birinin bağımlı hâle
> gelebileceği bir davranış örneği verin. Buna karşı ne yaptınız?"

**Kısa cevap:** Yeterince kullanıcı varsa söz verdiğiniz değil, gözlenebilen
her davranışa birileri bağlanır; gizli testler bizim kullanıcımız. Örnek:
liste sırası — söz verilmedi, `/api/avanslar` süzgeçle tersine dönüyor.
Söz verilenleri bekçi testle koruyorum; söz verilmeyenleri listeledim.

**Ayrıntılı cevap:**
- **Söz verilen ve korunan:** uç nokta listesi ve hata kodları (bekçi test),
  hata gövdesi `{kod, mesaj, alan}`, maskeleme biçimi.
- **Yalnızca görünen:** liste sırası ("en yeni" aslında en büyük numara;
  geçmiş tarihli avans başa çıkar; `?ureticiId=` ile sıra tersine döner),
  hata mesajı metni, `null` mu alan yok mu, ardışık numaralar.
- **Önceden alınmış önlem:** sabit hata kodu, serbest mesaj
  ([K22](KARARLAR.md#k22)) — testler metne değil koda bağlanır.
- **Yapılmayan (dürüst):** liste sırası için karar verilmedi; iki seçenek
  belgede yazılı, ayrı bir K kaydı gerektiriyor.

**Kanıt:** `ApiSozlesmesiTest.herUcNoktaBelgede_belgedekiHerUcNoktaKodda`,
`ApiSozlesmesiTest.herHataKoduBelgede_alanVeDurumKodlaAyni`, `HataYanitlariTest`;
[Mimari §10](MIMARI.md).

**Ölçülmüş örnek:** kural bozma taramasında "ödeme listesi en eski başta"
bozması hiçbir testi kırmıyor. Bu bir boşluk değil, bilinçli: sıra söz
verilmedi; test eklemek sözü sessizce vermek olurdu. Söz verilen "fiş listesi
en yeni başta" bozulunca ise `KantarControllerTest` kırılıyor.

**Ek soru:** "Bekçi test yanıt alan adlarını da denetliyor mu?" → Hayır;
yalnızca uç noktaları ve hata kodlarını. Alan adları controller testleri
kadar dolaylı korunuyor; bir sonraki adım olarak kayıtta duruyor.

### Soru 15: Ortak dil

> "Projenizde 'düşüm' ile 'kesinti' farkı ne? Bu ayrım neden önemli?"

**Kısa cevap:** Düşüm ağırlıktan (kg, `Agirlik`), kesinti paradan (TL,
`Para`) düşülür. Karışırsa hesap zinciri yanlış kurulur. Sözlük belgede,
kodda ve ekranda aynı anlamı zorlar (Evans'ın ortak dili).

**Ayrıntılı cevap:**
- **Düşüm:** dara, nem, yabancı madde → `NetAgirlikHesaplayici`.
- **Kesinti:** stopaj, borsa tescil → `KesintiHesaplayici`.
- Zincirde yerleri farklı ([K16](KARARLAR.md#k16)): düşümler net kg'ye,
  kesintiler ödeme brütüne uygulanır.
- **İkinci örnek, "depo":** yazılımda "repository" genelde depo diye
  çevrilir; bizde depo fıstık ambarı. Veri erişim arayüzleri bu yüzden
  `I...Kayitlari`, `...Deposu` değil.

**Kanıt:** CLAUDE.md "Sözlük" tablosu; `NetAgirlikHesaplayici` ile
`KesintiHesaplayici` imzaları (`Agirlik` / `Para`).

**Ek soru:** "'Fire' ne demek?" → Bugün üreticiden düşülen yabancı madde
(VARSAYIM, [S17](BELIRSIZLIK_KAYDI.md#s17)); depoda oluşan kayıp "depo
firesi" diye ayrı anılır ve kodlanmadı (AÇIK). Sözcüksel belirsizliğin tam
örneği.

### Soru 16: C4 modeli

> "C4'ün bağlam ve kapsayıcı seviyelerini anlatın. `cekirdek` bir kapsayıcı
> mı?"

**Kısa cevap:** Bağlam: ortada sistem, çevresinde görevliler, muhasebe,
üretici (dolaylı), banka ve kurumlar (bağlantısız). Kapsayıcı: React arayüz,
Spring Boot API, SQLite dosyası. `cekirdek` kapsayıcı değil, bileşen — aynı
Java sürecinde çalışır.

**Ayrıntılı cevap:**
- **Kişiler:** kantar görevlisi, kalite kontrolcü, muhasebe, depo sorumlusu;
  üretici sistemi kullanmaz, fiş ve döküm alır.
- **Dış sistemler:** banka (bağlantı yok, [S20](BELIRSIZLIK_KAYDI.md#s20));
  vergi kurumu ve ticaret borsası oranları belirler, oranlar elle parametre
  girilir ([K14](KARARLAR.md#k14)).
- **Kapsayıcı = ayrı çalışan süreç ya da ayrı veri deposu:** tarayıcıdaki
  arayüz, API süreci, veritabanı dosyası.
- `cekirdek`, `veri`, `api` Maven modülleri tek süreçte → bileşen seviyesi.
  Modüler monolitle tutarlı: kodda ayrı, çalışırken tek.

**Kanıt:** [Mimari §5](MIMARI.md) (diyagram + tablolar).

**Ek soru:** "Arayüz neden hesap yapmıyor?" → İki yerde hesap, iki farklı
sonuç riski demek. Hesaplanmış her sayı API → çekirdek'ten gelir
([K32](KARARLAR.md#k32)); önizlemeler bile API'ye sorulur.

### Soru 17: Tasarım kalıpları

> "Hangi tasarım kalıplarını kullandınız? Birini çözdüğü problemle anlatın."

**Kısa cevap:** Değer nesnesi (`Para`), bağdaştırıcı (`Sqlite...Kayitlari`),
birim iş (`ICalismaBirimi`), tablo güdümlü durum makinesi, statik fabrika
metodu, DTO. Kalıp adı için değil, problem için.

**Ayrıntılı cevap:**
- **Tablo güdümlü durum makinesi:** GoF "Durum" kalıbında her durum bir sınıf
  olurdu; bizim durumların davranışı yok, yalnızca "buradan nereye" bilgisi
  var. Beş sınıf yerine tek tablo: kurallar tek bakışta, bekçi test eksik
  satırı yakalar.
- **Değer nesnesi:** değişmez, değeriyle eşit küçük tipler; birim karışmasını
  derlemede engeller.
- **Bağdaştırıcı:** JDBC/SQL'i çekirdeğin portuna uydurur (hexagonal'in
  bağdaştırıcı tarafı).
- **Dürüst notlar:** bizim birim işimiz Fowler'ınki gibi değişiklikleri
  izlemez, yalnızca işlem sınırını çizer. Kullanılmayan kalıplar da
  gerekçesiyle yazılı; gereksiz kalıp da bir tasarım hatası.

**Kanıt:** [Mimari §9](MIMARI.md); `FisDurumGecisi.GECISLER`.

**Ek soru:** "Repository kalıbı neden `...Kayitlari` adında?" → Alan dilinde
"depo" fıstık ambarı; ortak dil kalıp adından önce gelir (Soru 15).

---

## F. Değişiklik ve sorumluluk

### Soru 18: Değişiklik talebi

> "Hafta 11'de habersiz bir talep geldi: 'Avans mahsubu en eski avanstan
> değil, en büyük avanstan başlasın.' Adım adım ne yaparsınız?"

**Kısa cevap:** Önce soru: "en büyük" ilk tutar mı, kalan mı; eşitlikte ne
olur? Sonra tek satır: `OdemeHesaplayici.hesapla`'daki sıralama. Ölçtüm:
ilk denemede **hiçbir test kırılmadı** — testler iki kuralı ayırt
etmiyordu; boşluğu kapattım, artık 2 test kırılıyor.

**Ayrıntılı cevap:**
- **Netleştir:** kural [S10](BELIRSIZLIK_KAYDI.md#s10)'da VARSAYIM; cevabı
  oraya yaz.
- **Tek yer:** sıralama ölçütü `AcikAvans::verilisTarihi` → kalan tutar
  (büyükten küçüğe). Veritabanı, API, arayüz değişmez.
- **Ölçüm 1:** 320 testin hepsi geçti. Neden: bütün örneklerde en eski avans
  aynı zamanda en büyüğüydü (Mart 6.000 > Mayıs 4.000; aynı gün ikisi de
  80). Hatalı sürüm yakalama (%20) açısından gerçek bir açık.
- **Kapatıldı:** eski-küçük / yeni-büyük örneği (Mart 1.000, Mayıs 5.000,
  alacak 3.000 → Mart 1.000 + Mayıs 2.000); aynı gün testi 50 / 80 tutarla.
  **Ölçüm 2:** aynı değişiklik 2 testi kırıyor.
- **Talep gerçekten gelirse:** S10 ve K39 güncellenir; sıralama satırı
  değişir; kırılan 2 test bilinçli güncellenir; iki kuralı ayıran yeni kabul
  örneği yazılır (8.000 TL örneğinde iki kural aynı sonucu verir); `verify`;
  tek commit.

**Kanıt:** `OdemeHesaplayiciTest.avansSirasiTariheGore_tutaraGoreDegil`,
`OdemeHesaplayiciTest.ayniGunAvanslar_kucukNumaraOnce`; Savunma Rehberi
Prova 6.

**Ek soru:** "Bunu neden önceden fark etmediniz?" → Örnekler gerçekçi
senaryodan alınmıştı; ama testin görevi gerçekçi olmak değil, iki olası
kuralı **ayırmak**. Artık her kural için "en yakın yanlış hâli ne, testim
onu yakalar mı?" diye soruyorum.

> **Ana cümle:** Bir testin kırılmaması değişikliğin zararsız olduğunu
> değil, testin o kuralı ayırt etmediğini de gösterebilir.

### Soru 19: Canlı değişiklik

> "Hoca bilgisayarı alıyor: 'Dara brüte eşit olabilsin, net 0 kg'lık fiş
> kaydedilsin.' Hangi dosya, hangi testler, doğru mu?"

**Kısa cevap:** `NetAgirlikHesaplayici.tartimNeti`, tek kelime:
`buyukVeyaEsittir` → `buyuktur`. Ölçtüm: 3 test kırılır. Ama net 0'lık fiş
kalite analizinde hep reddedilir → fiş Kalite Bekliyor'da sonsuza kadar
takılır. Önce "net 0'lık fişin işi ne?" sorusu.

**Ayrıntılı cevap:**
- **İz sürme:** `DARA_BRUTTEN_BUYUK_VEYA_ESIT` kodunu ara → fırlatıldığı tek
  yer `tartimNeti`.
- **Kırılan 3 test (ölçüldü):** `NetAgirlikHesaplayiciTest.kuralIhlalleri`,
  `NetAgirlikHesaplayiciTest.tartimNeti_ayniKurallar` (çekirdek),
  `KaraKutuKabulTest.gi04_gi22_tartimKurallari_422VeFisEklenmez` (HTTP; 422
  beklendi, 201 geldi). HTTP'deki eski test "brüt 100, dara 150" kullandığı
  için bunu yakalayamazdı — sınır örneği tam sınırda seçilmeli.
- **Sistemin geri kalanı:** net 0 fiş → eksper analiz girer → 0 kg'dan düşüm
  yine 0 → `NET_AGIRLIK_SIFIR_VEYA_EKSI` → fiş hiç ilerleyemez; iptal de yok
  ([S24](BELIRSIZLIK_KAYDI.md#s24)). Geçiş tablosunda karar verilmemiş yeni
  bir "?" doğar.
- **Doğru yol:** "boş çuval tartımı" gibi bir anlamı varsa fiş kaliteye
  gitmemeli, doğrudan kapanmalı → yeni durum ve geçiş; [S4](BELIRSIZLIK_KAYDI.md#s4)
  güncellenir; 3 test bilinçli değişir; yeni kabul kriteri yazılır.

**Kanıt:** Bu soruda gösterilecek olan canlı denemenin kendisi.

**Ek soru:** "Kalite aşaması zaten reddediyor; kantarda neden ayrıca?" →
Hatayı en erken yerde yakalamak: görevli kamyon kantardayken öğrenmeli.
İki kontrol farklı şeyi korur: kantar **tartım netini** (brüt − dara),
kalite **kesin neti** (düşümlerden sonra; nem %100 de net 0 yapar).

> **Ana cümle:** Kodu değiştirmek bir satır; o satırın sistemin geri
> kalanında neye dokunduğunu bilmek benim işim.

### Soru 20: Brooks

> "Brooks'un özsel zorluklarından hangisi sizi en çok zorladı? Somut örnek ve
> aldığınız önlem."

**Kısa cevap:** Görünmezlik. Üç kez "testler geçiyor, demek doğru"
sandığım anda yanıldığımı ölçerek gördüm: avans sırası, fiş iptali, dara =
brüt. Önlemim görünmeyeni görünür yapmak: kural bozma denemeleri, tam
sınırda örnekler, durum tablosu, bekçi testler, belirsizlik kaydı.

**Ayrıntılı cevap:**
- **Görünmezlik:** yazılımın gözle görülecek bir şekli yok; ancak test,
  belge ve diyagramla, o da bakmayı düşündüğünüz kadar görünür.
- **Üç örnek:** Prova 6 (0 test kırıldı), Prova 5 (iptal durumu eklenince
  testler geçiyordu → K44), Soru 19 (dara = brüt HTTP'de yalnızca yeni
  kara kutu testiyle görüldü).
- **İki kat ağır:** kabul testleri gizli → gizli testler %30, hatalı sürüm
  yakalama %20.
- **Önlemler:** her önemli kural bilerek bozuldu ("testler geçti"ye değil
  "bozunca kırılıyor"a güven) — sistemli hâli `araclar/kural_bozma_taramasi.py`:
  66 bozmanın (çekirdek, API, veri, şema) ilk ölçümde 6'sı yakalanmıyordu;
  5 gerçek boşluk kapatıldı, kalan 1'i bilinçli → 65 / 66; sınır tabloları kuralın iki yanını sınar;
  35 hücreli geçiş tablosu düşünülmemiş durumu "?" olarak gösterir; bekçi
  testler (`ApiSozlesmesiTest`, `herDurumunGecisSatiriVar`); 37 belirsizlik,
  her varsayım kodda tek yerde.
- **Diğer zorluklarla bağı:** değişkenlikte neyin kırılacağını testler
  gösterir; sorumlulukta (Naur) teori yalnızca kafada kalırsa başkası onu
  göremez.

**Kanıt:** [Savunma Rehberi §3](SAVUNMA_REHBERI.md) (Prova 1–6),
[§4](SAVUNMA_REHBERI.md) (beş zorluğun kanıtları).

**Ek soru:** "Neden karmaşıklık değil?" → Karmaşıklığa karşı yapısal bir
araç var: ayrıştırma. Hesap zinciri her biri tek kararı gizleyen saf
hesaplayıcılara bölündü ([K16](KARARLAR.md#k16), [K23](KARARLAR.md#k23)).
Görünmezliğe karşı yapısal çözüm yok; yalnızca disiplin: ölçmek, bozmak,
sınırdan sınamak.

> **Ana cümle:** Bir şeyin doğru olduğunu görmek için, yanlış hâlinin
> yakalandığını görmek gerekir.

---

## Ölçülmüş sayılar kartı

Savunmada sayı söylerken yanılmak, hiç söylememekten kötüdür. Bunlar
ölçüldü (2026-12-18):

| Ne denendi? | Sonuç | Nerede |
|---|---|---|
| Yuvarlama `HALF_UP` → `DOWN` | Uçtan uca test: 35.246,69 yerine **35.246,68** | Soru 3 |
| Yuvarlama yöntemi değişir (S9) | 1 sabit; **4 test** güncellenir | Prova 2 |
| Fiyat fiyatlandırma gününe göre (S7) | **3 dosya**; çekirdek **7**, API **37** test kırılır | Prova 3 |
| Yeni kesinti türü | **0 dosya** (parametre kaydı) | Prova 4 |
| Avans "en büyük önce" | İlk ölçüm **0**, boşluk kapatıldıktan sonra **2** test | Prova 6, Soru 18 |
| Dara = brüt kabul edilsin | **3 test** (2 çekirdek, 1 HTTP) | Soru 19 |
| Kural bozma taraması | 66 bozma (çekirdek, API, veri, şema): ilk ölçümde 6 yakalanmadı; 5 boşluk kapatıldı → **65 / 66**, kalan 1 bilinçli (ödeme listesi sırası, Hyrum). Yalnız kara kutu (HTTP) testleriyle: önce 17, şimdi **48 / 65**; kalan 17 dışarıdan görülemez | Soru 14, 20; Rehber §3 |
| Geçiş tablosu | 5 durum × 7 olay = **35** hücre, **11** "?" | Soru 5 |
| Kabul kriterleri | **84** kriter, **84**'ü testli | Soru 3 |
| Bağımsız doğrulama paketi (`dogrulama/`, yalnız HTTP) | **73** test (11 dosya); gerçek sunucuda hatalı sürümler: dışarıdan görülebilen **48 / 48** (ilk ölçüm 42); ilk çalıştırmada **2 gerçek hata** buldu (açılışta çökme, aynı anda iki yazma) | Rehber §3, K50 |
| Belirsizlikler | **37** (S1–S37), 6 tür | Soru 2 |
| API | **48** uç nokta; 35 iş kuralı + 7 ortak hata kodu | Soru 14 |

## Yapılmaması gerekenler

| Yapmayın | Bunun yerine |
|---|---|
| "Testler geçiyor, demek doğru." | "Kuralı bozunca şu test kırılıyor." |
| VARSAYIM'ı karar gibi anlatmak. | "Geçici seçim; S10'da kayıtlı, müşteriye sorulacak." |
| AÇIK konuda bir cevap uydurmak. | "Bunu bilerek kodlamadım; soru S24'te." |
| Satır numarasıyla yer tarif etmek. | Sınıf + metot adı (`OdemeHesaplayici.hesapla`). |
| Bilmediğiniz yerde susmak. | "Bilmiyorum; şu kayda / teste bakarım" — ve açıp bakın. |
| Tasarımın zayıf yanını saklamak. | Etki tablosundaki "B daha kötü" satırını kendiniz söyleyin. |
