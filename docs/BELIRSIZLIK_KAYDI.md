# Belirsizlik Kaydı — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bu kayıt, problem tanımındaki ve tasarım sırasında ortaya çıkan her belirsizliği
**görünür** tutar (Brooks: Karmaşıklık; Hafta 4: Belirsizlik Avı). Belirsiz bir
kural kafadan uydurulmaz: ya burada **AÇIK** olarak durur ya da kodda tek bir
yerde **VARSAYIM (DOĞRULANMALI)** olarak işaretlenir ve buraya bağlanır.

> **Kaynak durumu:** Problem tanımı belgesi ve Müşteri Saati yanıtları henüz bu
> kayda eklenmedi. Aşağıdaki kayıtların tümü ekip analizinden çıkmıştır ve
> **AÇIK** durumdadır. Yanıt geldikçe ilgili kaydın "Durum" ve "Karar / Kaynak"
> alanları güncellenir.

## Nasıl okunur?

**Alanlar:** `ID` · `İlgili ifade / kural` · `Belirsizlik türü` · `Olası yorumlar`
· `LLM'in sessiz varsayımı` (soru sorulmazsa bir yapay zekâ ajanının
kendiliğinden seçebileceği, yanlış olabilecek yorum) · `Senaryo sorusu` (müşteriye sorulacak, somut sayılarla) · `Durum`
(AÇIK / ÇÖZÜLDÜ) · `Karar / Kaynak` · `Etkilediği yer` (kod, ekran, karar).

Ders şablonundaki sütunlarla eşleşme (Hafta 4): **No** = `ID` · **Cümle** =
`İlgili ifade / kural` · **Tür** = `Belirsizlik türü` · **Olası yorumlar** =
`Olası yorumlar` · **Soru** = `Senaryo sorusu` · **Karar** ve **Kaynak** =
`Karar / Kaynak` (M1…M8 = kullanıcıyla yapılan karar oturumları; müşteri
cevabı gelince "Müşteri saati N" yazılır). Cevapsız kalan her kayıt **AÇIK**
kalır; asla gizli bir varsayıma dönüşmez.

**Neden "LLM'in sessiz varsayımı"?** Hafta 3 ödevi her belirsizlik için bir
LLM'in sessizce yapabileceği varsayımı ister. Bu satır belirsizliğin neden
tehlikeli olduğunu gösterir: kod çalışır, testleri geçer, ama müşterinin
istemediği bir kuralı uygular (Hafta 1: sessiz hata). Bizim cevabımız her
kayıtta aynıdır: varsayım ya **AÇIK** kalır ya da **VARSAYIM (DOĞRULANMALI)**
olarak tek yerde durur ve müşteriye sorulur.

**Etiketler (K26):**
- **AÇIK** — cevap yok ve geçici bir karar da verilmedi; bu konuya dayanan kod
  yazılmaz.
- **VARSAYIM (DOĞRULANMALI)** — cevap yok ama ilerleyebilmek için geçici bir
  seçim yapıldı; seçim kodda tek bir yerde durur, cevap gelince yalnızca orası
  değişir.

**Altı belirsizlik türü:**

| Tür | Ne demek? | Örnek |
|-----|-----------|-------|
| Sözcüksel | Bir sözcüğün birden fazla anlamı var | "fire" = yabancı madde mi, kuruma kaybı mı? |
| Yapısal | Cümlenin dizilişi iki farklı okumaya izin veriyor | "nem ve yabancı madde oranı kadar düşülür" — toplamı mı, ayrı ayrı mı? |
| Kapsam | Bir niceleyicinin ("her", "bir", "tüm") neyi kapsadığı belirsiz | "kesintiler uygulanır" — her fişe mi, ödemenin toplamına mı? |
| Gönderim | Bir ifadenin neyi işaret ettiği belirsiz | "günün fiyatı" — teslim günü mü, ödeme günü mü? |
| Muğlaklık | Sınırı belirsiz, ölçülemeyen nitelik | "hızlı", "zamanında", "kullanıcı dostu" |
| Eksiklik | Gerekli bilgi hiç verilmemiş | kesinti oranları, ödeme durumları |

**Bir kayıt ÇÖZÜLDÜ olunca:** "Karar / Kaynak" alanına cevap ve kaynağı
(ör. "Müşteri Saati 2, 2026-12-20") yazılır; `docs/KARARLAR.md`'ye karar
eklenir; koddaki ilgili `VARSAYIM (DOĞRULANMALI)` etiketi kaldırılır ya da
kural değiştirilir ve testi güncellenir.

## Özet

| ID | Konu | Tür | Durum | Geçici seçim | Etkilediği yer |
|----|------|-----|-------|--------------|----------------|
| S1 | Arayüz sözleşmesinin biçimi | Eksiklik | AÇIK | — | Api, DTO'lar (K3) |
| S2 | Gizli testlerin sistemi çağırma biçimi | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): HTTPS yönlendirmesi yok | `api/.../ApiUygulamasi.java` (K29) |
| S3 | Üreticiyi ne tanımlar? | Eksiklik, Sözcüksel | AÇIK | VARSAYIM (DOĞRULANMALI): TC/VKN benzersiz anahtar; güncellemede kimlik no sabit (K47); silme AÇIK | `UreticiKaydi` (K34, K47) |
| S4 | Net ağırlık ve düşüm kuralları | Sözcüksel, Yapısal | AÇIK | VARSAYIM (DOĞRULANMALI) | `NetAgirlikHesaplayici` (K16) |
| S5 | Ağırlık hassasiyeti | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): 3 ondalık | `Agirlik` (K13, K21) |
| S6 | Kalite sınıfının fiyata etkisi | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): sınıf başına fiyat | `FiyatBelirlemeKurali` |
| S7 | Hangi günün fiyatı? (S14 ile birlikte) | Gönderim | AÇIK | VARSAYIM (DOĞRULANMALI): teslim günü | `FiyatBelirlemeKurali` |
| S8 | Kesinti türleri ve oranları | Eksiklik, Sözcüksel | AÇIK | Oranlar parametre (K14) | `KesintiHesaplayici` |
| S9 | Yuvarlama kuralı ve seviyesi | Kapsam, Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI) | `Para`, `OdemeHesaplayici`, `KesintiHesaplayici` |
| S10 | Avans alacaktan büyükse | Eksiklik, Kapsam | AÇIK | VARSAYIM (DOĞRULANMALI) | `OdemeHesaplayici` |
| S11 | Ödeme ne zaman, hangi fişleri kapsar? | Kapsam | AÇIK | VARSAYIM (DOĞRULANMALI): tüm açık fişler | `UreticiOdemesi` (K39) |
| S12 | Depo stoku nasıl izlenir? | Sözcüksel, Kapsam | AÇIK | VARSAYIM (DOĞRULANMALI): tek depo, sınıfa göre; çıkış ve depo firesi AÇIK | Depo stoku |
| S13 | Hangi raporlar? | Muğlaklık | AÇIK | VARSAYIM (DOĞRULANMALI): 3 rapor, ekran + yazdırma + CSV (K57); PDF dosyası AÇIK | Raporlama, `csv.ts` |
| S14 | Kesinti oranında hangi tarih? (S7 ile birlikte) | Gönderim | AÇIK | VARSAYIM (DOĞRULANMALI): ödeme günü | `KesintiHesaplayici` (K14) |
| S15 | Aynı gün birden fazla teslimat | Kapsam, Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): her tartım ayrı fiş | `KantarTartimi` |
| S16 | Gün içinde fiyat değişimi ve tartım anı | Gönderim | AÇIK | VARSAYIM (DOĞRULANMALI): tartım zamanı saklanır, fiyat günde tek | `FiyatBelirlemeKurali` |
| S17 | "Fire" sözcüğünün anlamı | Sözcüksel | AÇIK | VARSAYIM (DOĞRULANMALI): fire = yabancı madde | `NetAgirlikHesaplayici` |
| S18 | "Avans" nakit mi, ayni mi? | Sözcüksel, Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): yalnız nakit TL (K38) | `AvansKaydi` |
| S19 | Muğlak nitelik ifadeleri | Muğlaklık | AÇIK | Ölçülebilir öneriler | İşlevsel olmayan gereksinimler |
| S20 | Ödeme durumları ve onay | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): tek durum "hesaplandı"; fişler "Ödemeye Hazır" | Ödeme |
| S21 | Üreticinin kişisel ve ödeme bilgileri (KVKK) | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): kimlik ve IBAN dışarıya maskeli; saklama süresi AÇIK | `UreticiYaniti` (K34) |
| S22 | Kullanıcı rolleri ve sorumlulukları | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): PAYDASLAR.md'deki 5 rol, işlem × rol tablosu (K54) | `YetkiKurali`, giriş ekranı |
| S23 | Müstahsil makbuzu düzenlenecek mi? | Eksiklik | AÇIK | — | Ödeme, raporlama |
| S24 | Fişin durumları, iptal ve düzeltme | Yapısal, Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): ileri yönlü durumlar (K44); iptal/düzeltme AÇIK | `FisDurumu`, `FisDurumGecisi` |
| S25 | Araç plakası / parti numarası | Sözcüksel, Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): tek serbest metin alanı | `KantarFisi` |
| S26 | Fiyat düzeltme, geçmiş/gelecek güne fiyat | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): girilen fiyat değişmez (K37) | `FiyatGirisi` |
| S27 | Avans ve kesinti oranının düzeltilmesi / iptali | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): yalnız "Bitir" ile kapatma (K38) | `AvansKaydi`, `KesintiParametresiGirisi` |
| S28 | Kaydedilmiş ödemenin iptali ve düzeltilmesi | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): kaydedilmiş ödeme değişmez (K39) | `UreticiOdemesi` |
| S29 | Kalite analizi düzeltilirse depo girişi | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): analiz bir kez girilir (K40) | `KaliteSiniflandirma` |
| S30 | Rapor dönemine hangi tarih esas alınır? | Muğlaklık | AÇIK | VARSAYIM (DOĞRULANMALI): kayıt kendi günüyle (K41) | Rapor hesaplayıcıları |
| S31 | Olmayan kayıt için 404 mü, 422 mi? | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): adresteki kayıt 404, istekteki 422 (K46) | `KayitBulunamadi`, `HataYakalayici` |
| S32 | Aynı anda iki kullanıcı yazarsa? | Eksiklik, Kapsam | AÇIK | VARSAYIM (DOĞRULANMALI): tek kullanıcı (K43); akışlar tek işlemde ve sırayla (`BEGIN IMMEDIATE`, K50), kısıt ihlali 409 | `SqliteCalismaBirimi`, `HataYakalayici` |
| S33 | Ödeme hangi IBAN'a yapıldı? | Eksiklik | AÇIK | — (ödeme IBAN saklamıyor) | `Odeme`, `UreticiOdemesi` |
| S34 | Birim fiyatın üst sınırı var mı? | Eksiklik | AÇIK | — (yalnızca > 0 ve ≤ 2 ondalık) | `BirimFiyat`, `FiyatGirisi` |
| S35 | Gizli testler ve dış sistemler oturum açabilecek mi? | Eksiklik, Uyum | AÇIK | VARSAYIM (DOĞRULANMALI): yetki denetimi varsayılan kapalı, pakette açık (K54) | `YetkiDenetimi` |
| S36 | İşlem Günlüğü yazılamazsa iş kaydı da geri alınmalı mı? | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): günlük ayrı işlemde; iş kaydı kalır (K55) | `IslemGunlugu` |
| S37 | Yedek ne sıklıkla alınır, kaç gün saklanır, nerede durur? | Eksiklik | AÇIK | VARSAYIM (DOĞRULANMALI): günde bir, 7 gün, veritabanının yanında (K56) | `Yedekleme` |


## Müşteriye ilk üç soru (önem sırasıyla)

Hafta 3 ödevi ve Hafta 4 müşteri saati: *"Grubunuzun müşteriye soracağı ilk
üç soru, önem sırasıyla."* Sıralama ölçütü: **yanlış tahmin edilirse kaç
ödemenin kaç kuruşu değişir?** Üçü de her ödemeyi etkiler ve gizli kabul
testleri tutarı kuruşu kuruşuna denetleyecektir. Arayüz sözleşmesinin
biçimi ([S1](#s1)) bu listede değil: o müşteriye değil, hocaya sorulur.

| Sıra | Soru (senaryo) | Kayıt | Neden önce bu? | Yanlış tahminin bedeli (ölçülmüş örnek) |
|---|---|---|---|---|
| 1 | "Ahmet Bey 10 Eylül'de 1.000 kg teslim etti, o gün fiyat 280 TL/kg; ödeme 20 Eylül'de ve o gün fiyat 300 TL/kg. Brüt alacağı 280.000 TL mi, 300.000 TL mi? Kesinti oranı da hangi günün oranı?" | [S7](#s7) + [S14](#s14) | Fiyat, net ağırlıkla çarpılan ana sayıdır; günü yanlışsa **her** fişin tutarı yanlış olur. İki tarih sorusu birlikte sorulur (aynı "hangi gün?" belirsizliği). | Örnekte fiş başına **20.000 TL**. Kodda tek yer: `FiyatBelirlemeKurali.fiyatGunu`; değişirse 3 dosya (Savunma Rehberi, Prova 3). |
| 2 | "Brüt 1.250,500 kg, dara 15,933 kg, nem %12,50, yabancı madde %2. Net kaç kg? Aynı tabandan düşersek 1.055,555, sırayla düşersek 1.058,641 kg." | [S4](#s4) (+ [S17](#s17) "fire") | Net ağırlık her fişin ikinci çarpanıdır; düşüm yöntemi ve "fire"nin anlamı bilinmeden tutar doğru olamaz. | Örnekte **3,086 kg** × 280 TL ≈ **864 TL** tek fişte. Kodda tek yer: `NetAgirlikHesaplayici`. |
| 3 | "%2 kesinti, 10,25 TL'lik iki fiş. Fiş başına hesaplarsak 0,42 TL, toplamdan 0,41 TL. Muhasebeniz hangisini bekliyor? Yarım kuruş yukarı mı yuvarlanır?" | [S9](#s9) | Kuruş farkı küçük görünür ama gizli testler tutarı birebir karşılaştırır; yanlış seviye **her** kesinti satırını bozar. | Örnekte **1 kuruş**; kabul testi düşer. Kodda tek yer: `Para.YUVARLAMA_KURALI` (1 sabit, 4 test; Prova 2). |

Sonraki sıradakiler: ödemenin kapsamı ve zamanı ([S11](#s11)), avans
alacaktan büyükse ne olur ([S10](#s10)), aynı gün birden çok teslimat
([S15](#s15)).

---

## A. Arayüz ve testler

### S1 — Arayüz sözleşmesinin biçimi
- **İlgili ifade / kural:** "Bize verilen sabit arayüz sözleşmesine birebir uymak" (ders değerlendirme ölçütü).
- **Tür:** Eksiklik — sözleşme henüz verilmedi (K3).
- **Olası yorumlar:**
  1. REST API: uç noktalar, JSON alan adları, HTTP durum kodları.
  2. Komut satırı ya da dosya biçimi (CSV giriş/çıkış).
  3. Alan adları Türkçe mi İngilizce mi; tutar `125.5` (sayı), `"125.50"` (metin) ya da `12550` (kuruş) mu?
- **LLM'in sessiz varsayımı:** Uç noktaları İngilizce adlandırır ve tutarları JSON sayısı (`125.5`, kayan nokta) olarak yazar.
- **Senaryo sorusu:** "Sistem bir ödemenin net tutarını dışarıya bildirirken
  125 lira 50 kuruşu tam olarak nasıl yazmalı: `125.5`, `"125.50"` ya da
  `12550`? Bir hata durumunda (ör. dara brütten büyük) hangi HTTP kodu ve hangi
  gövde bekleniyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** — (Şimdilik API katmanı ince tutuluyor, iş kuralları ondan bağımsız: K3, K9.)
  VARSAYIM (DOĞRULANMALI): prototip API'de ondalıklar JSON'da metin (`"125.50"`) olarak
  gönderiliyor (VERI_MODELI.md, kural 5).
- **Etkilediği yer:** `api` modülü, DTO'lar.

### S2 — Gizli testlerin sistemi çağırma biçimi
- **İlgili ifade / kural:** "Gizli kabul testleri olacak."
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. HTTP ile çalışan uygulamaya istek atılır (hangi adres/port?).
  2. Kod derlenip doğrudan çağrılır.
  3. Testler boş veritabanıyla mı başlar, hazır veri mi yüklenir?
- **LLM'in sessiz varsayımı:** Testlerin kendi örnek verisiyle başladığını varsayar ya da HTTP'yi HTTPS'e yönlendirir; test istemcisi bağlanamaz.
- **Senaryo sorusu:** "Kabul testleri başladığında sistemde hiç üretici kayıtlı
  olmayacak mı, yoksa sizin verdiğiniz bir başlangıç verisi mi yüklenecek?
  Testler uygulamaya `http://` ile mi `https://` ile mi bağlanacak?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): HTTP→HTTPS yönlendirmesi yok (K18 → K29); düz HTTP ile de çağrılabilir.
- **Etkilediği yer:** `api/.../ApiUygulamasi.java` (K29).

## B. Üretici kaydı

### S3 — Üreticiyi ne tanımlar?
- **İlgili ifade / kural:** "Üretici kaydı."
- **Tür:** Eksiklik; Sözcüksel ("üretici" bir kişi mi, bir hane mi, bir ortaklık mı?).
- **Olası yorumlar:**
  1. TC kimlik numarası benzersiz anahtardır; kimlik numarası algoritma ile doğrulanır.
  2. Firmanın verdiği üretici numarası anahtardır.
  3. Bir bahçenin birden fazla sahibi (ortak üretim) olabilir; ödeme kime yapılır?
- **LLM'in sessiz varsayımı:** Kimlik numarasını denetlemez, adı soyadı anahtar sayar; aynı kişi iki kez kaydolur.
- **Senaryo sorusu:** "İki kardeş aynı bahçeden fıstık getiriyor ve ödemenin
  ikisi arasında yarı yarıya bölünmesini istiyor. Sistemde bir üretici mi, iki
  üretici mi kaydedilir? Bir üretici kaydı silinebilir mi, yoksa yalnızca pasife mi alınır?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M1: yorum 1'e yakın — üreticiyi
  TC kimlik no ya da (tüccar/şirket için) vergi no tanımlar ve benzersizdir; TC
  kontrol haneleri denetlenir (K34). Kayıt türü Üretici / Tüccar / Ortak olarak
  seçilir ama hesaba etkisi yoktur; ortak bahçede ödemenin bölünmesi ve kaydın
  silinip silinmeyeceği hâlâ AÇIK.
  Güncelleme (Gİ-02, K47) — VARSAYIM (DOĞRULANMALI): kimlik no değiştirilemez;
  kayıt türü değiştirilebilir; eski değerler kalıcı saklanmaz, yalnızca işlem
  özetinde "eski → yeni" görünür. Senaryo sorusu: "Bir üreticinin kimlik
  numarası yanlış girilmiş ve fişleri kesilmiş. Düzeltilir mi, yoksa yeni
  kayıt mı açılır?"
- **Etkilediği yer:** Üretici kaydı modülü.

## C. Kantar tartımı

### S4 — Net ağırlık ve düşüm kuralları
- **İlgili ifade / kural:** "Kantar tartımı"; tasarımdaki zincir: brüt − dara − nem − yabancı madde = net (K16).
- **Tür:** Sözcüksel ("net" = brüt − dara mı, yoksa düşümlerden sonraki mi?);
  Yapısal ("nem ve yabancı madde oranında düşülür" — aynı tabandan mı, sırayla mı?).
- **Olası yorumlar:**
  1. Net = brüt − dara; nem ve yabancı madde ağırlıktan değil fiyattan düşülür.
  2. Nem ve yabancı madde aynı tabandan (brüt − dara) düşülür.
  3. Önce nem düşülür, kalan üzerinden yabancı madde düşülür (zincirleme).
  4. Yalnızca bir standardı aşan kısım düşülür (ör. "%7 nemin üstü").
  5. Dara toplam kg olarak mı girilir, "çuval sayısı × çuval darası" olarak mı hesaplanır?
  6. Nem ölçümü tartımla aynı anda mı yapılır, sonradan mı gelir?
- **LLM'in sessiz varsayımı:** Neti `brüt − dara` alıp nemi ve yabancı maddeyi yok sayar, ya da oranları dara düşülmemiş brüte uygular.
- **Senaryo sorusu:** "Brüt 1.250,500 kg, dara 15,933 kg, nem %12,50, yabancı
  madde %2 olan bir teslimatta net ağırlık kaç kg'dır?
  Aynı tabandan düşersek **1.055,555 kg**, sırayla düşersek **1.058,641 kg**
  çıkıyor. Hangisi doğru? Nem için bir standart (ör. %7) var mı?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — K16: net = brüt − dara − nem
  düşümü − yabancı madde düşümü; iki düşüm de (brüt − dara) üzerinden,
  zincirleme değil; ölçülen oranın tamamı düşülür; her düşüm grama yuvarlanır;
  dara toplam kg olarak girilir; net tam 0 kg olan fiş geçersizdir (K22).
  Soru 6 için (M2, K35): ölçümler **sonradan** gelir — kantarda yalnızca brüt ve
  dara alınır, tartım neti (brüt − dara) fişte saklanır; nem ve yabancı madde
  Kalite adımında girilir, kesin net o zaman hesaplanıp saklanır.
  M7 (K40, kullanıcı kararı 2026-12-18): depo girişi de bu anda, **kesin net**
  ve sınıfla yapılır (Gİ-19'daki "fiş kaydedildiğinde" = kalite analizi
  kaydedildiğinde); girişin tarihi fişin teslim (tartım) günüdür.
- **Etkilediği yer:** `NetAgirlikHesaplayici` (K23), `KaliteSiniflandirma` (depo girişi), `Agirlik.YUVARLAMA_KURALI`, kantar ekranı, Gİ-04, Gİ-05.

### S5 — Ağırlık hassasiyeti
- **İlgili ifade / kural:** Ağırlıkların saklanması.
- **Tür:** Eksiklik.
- **Olası yorumlar:** Tam kg; 0,1 kg; 0,5 kg (kantar adımı); gram.
- **LLM'in sessiz varsayımı:** Ağırlığı `double` tutar ya da tam kg'ye yuvarlar.
- **Senaryo sorusu:** "Kantarınızın göstergesi en küçük kaç kg'lık adımla
  artıyor? Fişte '1.250,5 kg' mı, '1.250 kg' mı, '1.250,500 kg' mı yazıyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — K13, K21: kg cinsinden 3 ondalık (gram).
- **Etkilediği yer:** `Agirlik.ONDALIK_BASAMAK`.

## D. Kalite sınıflandırması

### S6 — Kalite sınıfının fiyata etkisi
- **İlgili ifade / kural:** "Kalite sınıflandırması."
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Her sınıfın kendi günlük fiyatı vardır (tarih + sınıf → fiyat).
  2. Tek bir baz fiyat vardır; sınıfa göre çarpan uygulanır (ör. B sınıfı %90).
  3. Kalite fiyatı etkilemez, yalnızca stokta ayrılır.
  4. Ölçütler: randıman, nem, iri/ufak, çürük/kurtlu oranı — hangileri, kaç sınıf?
  5. Bir teslimat birden fazla sınıfa bölünebilir mi?
- **LLM'in sessiz varsayımı:** Tek bir günlük fiyat kullanır; kalite sınıfını fiyata hiç yansıtmaz.
- **Senaryo sorusu:** "Bir üretici aynı çuvallarda 700 kg A sınıfı ve 300 kg B
  sınıfı fıstık getirdi. Bu iki ayrı fiyatla mı ödenir, yoksa ortalama bir
  sınıf mı verilir? B sınıfının fiyatı A'nın yüzde kaçıdır ve bunu kim belirler?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): her kalite sınıfının o gün için
  ayrı birim fiyatı vardır. Çarpan %100'ü aşarsa `Oran`'ın 0–100 sınırı gevşetilir (K21).
  M3 (K36): sınıf listesi bir parametre kaydıdır; TASLAK sınıflar kullanıcı
  isteğinden (1. Sınıf Ana Çıtlak, 2. Sınıf, Kavlak, İç Fıstık). Bir teslimat
  tek sınıf alır (yorum 5 AÇIK, Gİ-08). Fiyat çarpanı ve sınıfa özgü fire
  modelde yok; ekranda AÇIK — yorum 1 ile 2 arasındaki seçim Fiyat modülünde.
  M4 (K37): müşteri cevabı gelmeden yorum 1 ile ilerlendi — her sınıfın o gün
  için kendi fiyatı (`GunlukFiyat`: tarih + sınıf → TL/kg). Kural kodda yalnızca
  `FiyatBelirlemeKurali.sec`'te; "baz fiyat × çarpan" seçilirse orası değişir.
- **Etkilediği yer:** `FiyatBelirlemeKurali`, `Oran.yuzde`, kalite ve fiyat ekranları, Gİ-07–Gİ-09.

## E. Günlük fiyat ve esas tarihler

> **S7, S14 ve S16 birlikte sorulmalı.** Teslim ile ödeme arasında hem fıstık
> fiyatı hem kesinti oranı değişebilir; fiyat gün içinde de değişebilir.
> Şu anki geçici seçimlerde fiyat **teslim** gününe, kesinti oranı **ödeme**
> gününe bağlı. Bu bilinçli bir fark mı olmalı?

### S7 — Hangi günün fiyatı uygulanır? (→ S14, S16)
- **İlgili ifade / kural:** "Günlük fiyat."
- **Tür:** Gönderim ("günün fiyatı" hangi günü işaret ediyor?).
- **Olası yorumlar:**
  1. Teslim (kantar fişi) gününün fiyatı.
  2. Ödeme gününün fiyatı.
  3. Üreticinin seçtiği bir "fiyat sabitleme" günü.
  4. O gün fiyat girilmemişse: önceki günün fiyatı geçerli / teslim alınmaz / ödeme bekletilir.
- **LLM'in sessiz varsayımı:** Fiyatı ödeme günü ("bugün") alır; tartımla ödeme arasında fiyat değişince üretici farklı tutar alır.
- **Senaryo sorusu:** "Ahmet Bey 10 Eylül'de 1.000 kg net fıstık teslim etti;
  o gün fiyat 280 TL/kg. Ödeme 20 Eylül'de yapılıyor ve o gün fiyat 300 TL/kg.
  Ahmet Bey'in brüt alacağı 280.000 TL mi, 300.000 TL mi? 10 Eylül'de hiç fiyat
  girilmemiş olsaydı ne olurdu?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): fişin teslim günündeki fiyat; o
  gün fiyat yoksa ödeme hata verir. M4 (K37): `FiyatBelirlemeKurali.fiyatGunu` =
  tartım günü; o gün fiyat yoksa önceki güne bakılmaz, fiş fiyatlandırılamaz
  (`FIYAT_BULUNAMADI`). Fiyat fiyatlandırma anında fişe sabitlenir (S26).
- **Etkilediği yer:** `FiyatBelirlemeKurali`, günlük fiyat ve ödeme ekranları.

### S14 — Kesinti oranında hangi tarih esas alınır? (→ S7)
- **İlgili ifade / kural:** Kesinti oranlarının geçerlilik tarihli parametreler olması (K14).
- **Tür:** Gönderim.
- **Olası yorumlar:** Teslim günündeki oran; ödeme günündeki oran.
- **LLM'in sessiz varsayımı:** Kesinti oranını koda sabit yazar; oran değişince geçmiş ödemeler de yeni oranla hesaplanır.
- **Senaryo sorusu:** "Borsa tescil kesintisi 1 Ocak'ta %0,20'den %0,30'a çıktı.
  28 Aralık'ta teslim edilen, 5 Ocak'ta ödenen 100.000 TL'lik fıstıktan 200 TL
  mi, 300 TL mi kesilir?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — K14: ödeme günündeki oran;
  başlangıç ve bitiş tarihleri dahil. M5 (K38): `KesintiHesaplayici.gecerliMi`;
  oran değişince eski kayıt kullanıcı tarafından "Bitir" ile kapatılır, yenisi
  girilir; aynı tür için aralıklar çakışamaz.
- **Etkilediği yer:** `KesintiHesaplayici`.

### S16 — Gün içinde fiyat değişimi ve tartım anı (→ S7)
- **İlgili ifade / kural:** "Günlük fiyat" — fiyatın gün içinde değişip değişmediği belirtilmemiş.
- **Tür:** Gönderim ("teslim anı" tartım anı mı, boşaltma anı mı, fiş kesim anı mı?).
- **Olası yorumlar:**
  1. Fiyat günde bir kez belirlenir, gün içinde değişmez.
  2. Gün içinde değişebilir; tartım anındaki fiyat geçerlidir.
  3. Boşaltma ya da fiş kesim anındaki fiyat geçerlidir.
- **LLM'in sessiz varsayımı:** Gün içinde en son girilen fiyatı o günün önceki tartımlarına da uygular.
- **Senaryo sorusu:** "Saat 14:00'te fiyat 280'den 290 TL/kg'a çıktı. Bir kamyon
  13:55'te tartıldı, 14:10'da boşaltıldı, fişi 14:20'de kesildi. Hangi fiyat
  uygulanır?"
- **Durum:** AÇIK
- **Karar / Kaynak:** Fiyat için geçici seçim yok (S7'nin varsayımı "günde tek
  fiyat" anlamına gelir). VARSAYIM (DOĞRULANMALI), M2: tartım **zamanı**
  kaydedilir — sunucu saatinden, Türkiye saati, elle girilmez (K35); şimdilik
  yalnızca bilgi amaçlı, fiyatı etkilemez. M4 (K37): `GunlukFiyat` saatsiz;
  bir gün + sınıf için ikinci fiyat reddedilir (`FIYAT_ZATEN_GIRILMIS`).
- **Etkilediği yer:** `FiyatBelirlemeKurali`, `GunlukFiyat` modeli (tarih mi, tarih-saat mi?).

## F. Avans ve kesintiler

### S8 — Kesinti türleri ve oranları
- **İlgili ifade / kural:** "Avans ve kesintiler."
- **Tür:** Eksiklik (oranlar verilmedi); Sözcüksel ("kesinti" yasal mı, firma kesintisi mi, ağırlık düşümü mü?).
- **Olası yorumlar:**
  1. Yasal kesintiler: gelir vergisi stopajı, borsa tescil ücreti, Bağ-Kur kesintisi.
  2. Firma kesintileri: kooperatif aidatı, nakliye, çuval bedeli.
  3. Oranlar üreticinin durumuna göre değişir (borsaya/ÇKS'ye kayıtlı mı?).
  4. Hepsi brüt tutardan mı, birbirinin ardından mı hesaplanır? Oranın 2'den fazla ondalığı olabilir mi (%0,125)?
- **LLM'in sessiz varsayımı:** Stopaj ve borsa tescil oranlarını (ör. %2, %0,2) koda yazar ve net tutara uygular.
- **Senaryo sorusu:** "Brüt alacağı 100.000 TL olan, ÇKS kaydı bulunan bir
  üreticiden hangi kesintiler, hangi oranla ve hangi sırayla yapılır? ÇKS kaydı
  olmayan bir üreticide ne değişir?"
- **Durum:** AÇIK
- **Karar / Kaynak:** Oranlar koda yazılmıyor, geçerlilik tarihli parametre
  kayıtlarından okunuyor (K14). VARSAYIM (DOĞRULANMALI): oran 2 ondalıklı yüzde
  (K13); kesintiler ödeme brütü üzerinden, avanstan önce. M5 (K38): tür serbest
  metin (büyük/küçük harf farkı yok sayılarak karşılaştırılır); kesintiler her
  üreticiye aynı uygulanır (yorum 3 — ÇKS/borsa kaydına göre fark — AÇIK);
  TASLAK türler ve oranlar kurgusaldır.
- **Etkilediği yer:** `KesintiHesaplayici`, `Oran`, kesinti ekranı.

### S9 — Yuvarlama kuralı ve seviyesi
- **İlgili ifade / kural:** Para hesapları (K5).
- **Tür:** Kapsam ("yuvarlanır" her fişe mi, toplama mı uygulanır?); Eksiklik (yöntem verilmedi).
- **Olası yorumlar:**
  1. Yarım kuruş yukarı (sıfırdan uzağa) / banker yuvarlaması (yarımda çifte).
  2. Tutar fiş başına yuvarlanır / yalnızca ödeme toplamında.
  3. Kesinti her fişte ayrı / ödeme brütü üzerinden bir kez.
  4. Birim fiyat kaç ondalık olabilir?
- **LLM'in sessiz varsayımı:** Her satırı ayrı `Math.round` ile yuvarlar ya da hiç yuvarlamaz; kuruş farkları birikir.
- **Senaryo sorusu:** "%2 kesinti, 10,25 TL ve 10,25 TL'lik iki fiş. Kesintiyi
  fiş başına hesaplarsak 0,205 → 0,21 + 0,21 = **0,42 TL**, toplamdan
  hesaplarsak 20,50 × %2 = **0,41 TL**. Muhasebeniz hangisini bekliyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — K5, K10, K15, K20: 2 ondalık, yarım
  yukarı; fiş tutarı fiş başına yuvarlanır; kesintiler ödeme brütünden, tür başına
  bir kez; birim fiyat 2 ondalık.
- **Etkilediği yer:** `Para.YUVARLAMA_KURALI`, `BirimFiyat`, `OdemeHesaplayici`, `KesintiHesaplayici`, Gİ-11, Gİ-14.

### S10 — Avans, üreticinin alacağından büyükse
- **İlgili ifade / kural:** "Avans ve kesintiler"; avans mahsubu.
- **Tür:** Eksiklik; Kapsam ("avans mahsup edilir" — hangi avans, ne kadarı?).
- **Olası yorumlar:**
  1. Net ödeme 0; kalan avans açık kalır, sonraki ödemede mahsup edilir.
  2. Üretici firmaya borçlu görünür (eksi bakiye) ve borcu ödemesi istenir.
  3. Avansa faiz veya vade farkı uygulanır.
  4. Birden fazla açık avansta önce en eskisi / en büyüğü mahsup edilir.
  5. Kesinti avans düşülmeden önceki tutardan mı hesaplanır?
- **LLM'in sessiz varsayımı:** Net ödemeyi eksiye düşürür (üreticiyi borçlu yapar) ya da karşılanamayan avansı sessizce siler.
- **Senaryo sorusu:** "Mehmet Bey'in kesintilerden sonraki alacağı 8.000 TL,
  Mart'ta aldığı 6.000 TL ve Mayıs'ta aldığı 4.000 TL olmak üzere toplam 10.000 TL
  açık avansı var. Bugün eline ne geçer? Kalan 2.000 TL hangi avanstan kalmış sayılır?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — K16: kesintiler önce, ödeme brütü
  üzerinden; net ödeme en az 0; kalan avans açık kalır; mahsup en eski avanstan
  başlar; faiz yok; net ödeme 0 olsa da ödeme kaydı oluşur ve fişler kapanır.
  M6 (K39): `OdemeHesaplayici` (aynı gün verilen avanslarda küçük avans no önce);
  avansın kalanı = tutar − önceki ödemelerdeki mahsuplar (`AvansDurumu`).
- **Etkilediği yer:** `OdemeHesaplayici`, `AvansDurumu`, `UreticiOdemesi`.

### S17 — "Fire" sözcüğünün anlamı
- **İlgili ifade / kural:** Tasarımda kullanılan "yabancı madde / fire düşümü" (K16).
- **Tür:** Sözcüksel.
- **Olası yorumlar:**
  1. Yabancı madde: taş, dal, yaprak, boş kabuk.
  2. Kuruma kaybı: fıstık kurudukça kaybettiği ağırlık (nemle örtüşür).
  3. Depo firesi: stokta bekleme süresince oluşan kayıp (üreticiyi değil firmayı ilgilendirir).
- **LLM'in sessiz varsayımı:** "Fire"yi depodaki kuruma kaybı sayar ve üreticiden düşmez (ya da tersini yapar).
- **Senaryo sorusu:** "Bir fişte 'fire %3' yazıyorsa bu neyi ifade eder? Fire
  üreticinin teslim ettiği ağırlıktan mı düşülür, yoksa depoda firmanın kaybı
  olarak mı kaydedilir?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): "fire" üreticiden düşülen yabancı
  madde anlamında kullanılıyor; depo firesi ayrı kavramdır (S12).
  M3 (K36): kullanıcı isteğindeki "boş/çürük oranı" ayrı bir alan değil; boş
  kabuk ve **çürük** yabancı madde oranına dahil sayılır.
- **Ek senaryo sorusu (M3):** "Bir partide %2 taş-dal, %3 çürük çıktı. Çürük
  fıstık da taş gibi ağırlıktan mı düşülür (toplam %5), yoksa ağırlıkta kalıp
  sınıfı mı düşürür (ör. 2. Sınıf)? Çürük için ayrı bir oran mı ölçüyorsunuz?"
  M7 (K40): depo firesi kaydı yok — AÇIK (S12); stok yalnızca artar.
- **Etkilediği yer:** `NetAgirlikHesaplayici`, CLAUDE.md sözlüğü, stok modülü.

### S18 — "Avans" nakit mi, ayni mi?
- **İlgili ifade / kural:** "Avans ve kesintiler."
- **Tür:** Sözcüksel; Eksiklik.
- **Olası yorumlar:**
  1. Yalnızca nakit para avansı.
  2. Ayni avans da var: gübre, ilaç, çuval verilir, TL karşılığı mahsup edilir.
  3. Ayni avansın TL karşılığı verildiği günün mü, mahsup gününün fiyatıyla mı hesaplanır?
- **LLM'in sessiz varsayımı:** Avansı yalnız TL sayar; gübre, ilaç gibi ayni avansın varlığını hiç sormaz.
- **Senaryo sorusu:** "Nisan'da bir üreticiye 20 torba gübre verdiniz. Bu,
  sistemde kaç TL'lik avans olarak görünür ve bu tutarı kim, hangi fiyatla belirler?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M5 (K38, kullanıcı kararı
  2026-12-18): yorum 1 — avans yalnızca nakit TL tutarı olarak kaydedilir; ayni
  avans (gübre, ilaç, çuval) desteklenmez, ekranda not olarak görünür. Ayni
  avans gelirse `Avans` modeline tür ve miktar alanları eklenecek.
- **Etkilediği yer:** Avans modeli, avans ekranı.

## G. Ödeme

### S11 — Ödeme ne zaman, hangi fişleri kapsar?
- **İlgili ifade / kural:** "Üreticilere ödeme yapılır."
- **Tür:** Kapsam ("ödeme" her teslimat için mi, dönem için mi?).
- **Olası yorumlar:**
  1. Her teslimat (fiş) için ayrı ödeme.
  2. Dönemlik (haftalık / sezon sonu) toplu hesap.
  3. Kısmi ödeme: üreticinin bazı fişleri seçilir.
  4. Ödeme yöntemi (nakit / banka) kaydedilir mi; ödeme iptal edilebilir mi?
- **LLM'in sessiz varsayımı:** Her fişi ayrı ve hemen öder, ya da kendiliğinden bir tarih aralığı (ör. aylık) seçer.
- **Senaryo sorusu:** "Bir üretici 1, 5 ve 9 Eylül'de üç kez teslimat yaptı.
  Ödemesini ne zaman, kaç kalem hâlinde alır? 9 Eylül'ün fiyatı henüz kesinleşmediyse
  ilk iki teslimat ödenebilir mi?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): üreticinin ödenmemiş fişlerinin
  hepsi tek seferde ödenir. M6 (K39): "ödenmemiş" = "Fiyatlandı" durumunda;
  kalitesi ya da fiyatı belirlenmemiş fiş bu ödemeye girmez, bekler, ekranda
  nedeniyle gösterilir. Ödeme tarihi bugündür; geçmiş tarihli ödeme yok.
- **Etkilediği yer:** `UreticiOdemesi`, ödeme ekranı.

### S20 — Ödeme durumları ve onay
- **İlgili ifade / kural:** "Ödeme ... durum takibi."
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Durumlar: hesaplandı → onaylandı → ödendi; iptal.
  2. Onayı kim verir (muhasebe, yönetim)? Ödeme yapıldıktan sonra düzeltme nasıl olur (iptal + yeni ödeme mi)?
  3. Banka havalesinin gerçekleştiği sisteme nasıl girilir?
- **LLM'in sessiz varsayımı:** Ödeme kaydedildiği anda "ödendi" sayar; onay ve iptal adımı yoktur.
- **Senaryo sorusu:** "Muhasebe 12.450,75 TL'lik bir ödemeyi hesapladı ama
  üretici fişteki nem oranına itiraz etti. Ödeme hangi durumda bekler, kim
  düzeltir, düzeltmenin izi nasıl kalır?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M6 (K39, kullanıcı kararı
  2026-12-18): ödeme kaydedilince fişler "Ödemeye Hazır" olur; ödeme kaydının
  tek durumu "hesaplandı". Onay, "ödendi", banka havalesi ve iptal AÇIK (→ S28).
  Gelirse durum fişe değil ödeme kaydına eklenir; fiş akışı değişmez.
- **Etkilediği yer:** Ödeme modeli ve ekranı, `UreticiOdemesi`.

## H. Depo stoku

### S12 — Depo stoku nasıl izlenir?
- **İlgili ifade / kural:** "Depo stoku."
- **Tür:** Sözcüksel ("depo" bir bina mı, firmanın toplam stoku mu?); Kapsam (stok neye göre ayrılır?).
- **Olası yorumlar:**
  1. Tek depo, toplam kg.
  2. Kalite sınıfına göre ayrı stok.
  3. Birden fazla depo.
  4. Stoktan çıkışlar (satış, depo firesi) da sistemde tutulur; stok eksiye düşebilir mi?
- **LLM'in sessiz varsayımı:** Stoku fişlerin brütünden toplar; sınıf ayırmaz, çıkış ve depo firesini yok sayar.
- **Senaryo sorusu:** "Depoda 12 ton A, 5 ton B sınıfı fıstık var. Bir tüccara
  4 ton A satıldı ve kurumadan dolayı 150 kg kayıp oluştu. Bunlar bu sistemde mi
  kaydedilir, yoksa başka bir yazılımda mı?"
- **Durum:** AÇIK
- **Karar / Kaynak:** M7 (K40, kullanıcı kararı 2026-12-18) — VARSAYIM (DOĞRULANMALI): yorum 2,
  tek depo, kalite sınıfına göre ayrı stok; stok = girişlerin toplamı.
  Çıkışlar (satış, işleme) ve depo firesi (yorum 4) AÇIK: kodu yok, ekranda
  AÇIK rozetiyle; senaryo sorusu müşteriye sorulacak.
- **Etkilediği yer:** Depo stoku modülü.

## I. Raporlama

### S13 — Hangi raporlar?
- **İlgili ifade / kural:** "Raporlama."
- **Tür:** Muğlaklık.
- **Olası yorumlar:** Üretici hesap dökümü; günlük alım özeti; dönemsel kesinti
  toplamı (vergi beyanı için); depo stok raporu. Biçim: ekran, CSV, PDF.
- **LLM'in sessiz varsayımı:** Kendi seçtiği raporları uydurur ve CSV/PDF çıktısı ekler.
- **Senaryo sorusu:** "Ay sonunda yönetim kuruluna hangi üç rakamı
  gösteriyorsunuz? Vergi dairesine stopaj beyanı için hangi listeyi hazırlıyorsunuz?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M8 (K41, kullanıcı kararı
  2026-12-18): üç rapor — üretici hesap dökümü, günlük alım özeti, dönemsel
  kesinti özeti; depo stok raporu Depo ekranındaki tarihli stok. Biçim: ekran
  ve tarayıcıdan yazdırma; CSV/PDF dosyası AÇIK (sütunlar, ayırıcı, kim açacak
  bilinmiyor).
- **Ek karar (2026-12-21, kullanıcı: "Yalnız CSV ekle"):** CSV dışa aktarma
  VARSAYIM (DOĞRULANMALI) olarak eklendi — [K57](KARARLAR.md#k57): Türkçe
  Excel biçimi (";" ayırıcı, ondalık virgül, UTF-8 BOM), değeri olmayan hücre
  boş. PDF dosyası hâlâ AÇIK (tarayıcının "PDF olarak kaydet"i yeterli
  sayıldı). Müşteriye sorulacak: "Raporları hangi programda açıyorsunuz;
  muhasebe programınız belirli bir CSV düzeni bekliyor mu?"
- **Etkilediği yer:** Raporlama modülü.

## J. Teslimat senaryoları

### S15 — Aynı gün birden fazla teslimat
- **İlgili ifade / kural:** "Kantar tartımı" — bir üreticinin günde kaç teslimat yapabileceği belirtilmemiş.
- **Tür:** Kapsam ("bir teslimat = bir fiş" mi?); Eksiklik.
- **Olası yorumlar:**
  1. Her tartım ayrı fiştir.
  2. Aynı gün aynı üreticinin tartımları tek fişte birleşir.
  3. Kalite analizi her tartım için ayrı mı yapılır?
- **LLM'in sessiz varsayımı:** Aynı gün ikinci teslimatı ilk fişe ekler ya da "bugün zaten teslimat var" diye reddeder.
- **Senaryo sorusu:** "Bir üretici 09:00'da 600 kg, 15:00'te 400 kg getirdi.
  Eline bir fiş mi, iki fiş mi verilir? Öğleden sonraki yükün nemi farklı
  çıkarsa ne olur?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M2: yorum 1 — her tartım ayrı
  fiştir, aynı günün tartımları birleştirilmez; her fişin kalite analizi ayrı
  yapılır. Kantar ekranında "müşteri onayına tabi" bilgi notu gösterilir
  (`KantarTartimi`, K35).
- **Etkilediği yer:** Kantar fişi modeli, kantar ekranı, S16.

## K. Kişisel veri ve nitelik ifadeleri

### S21 — Üreticinin kişisel ve ödeme bilgileri (KVKK)
- **İlgili ifade / kural:** "Üretici bilgileri, kimlik/iletişim/ödeme bilgileri."
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. TC kimlik no, IBAN, telefon, adres saklanır; kimlerin görebileceği sınırlıdır.
  2. 6698 sayılı KVKK kapsamında aydınlatma ve saklama süresi gerekir.
  3. IBAN üreticinin kendisine mi ait olmalı, yoksa başkasının hesabına ödeme yapılabilir mi?
- **LLM'in sessiz varsayımı:** Kimlik no ve IBAN'ı her yanıtta ve her ekranda açık gösterir.
- **Senaryo sorusu:** "Kantar görevlisi üreticinin IBAN'ını görmeli mi?
  Sezon bittikten kaç yıl sonra üretici bilgileri silinir? Bir üretici ödemesinin
  oğlunun hesabına yatırılmasını isterse ne yapılır?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M1: telefon (yalnız cep),
  köy/bölge ve IBAN (yalnız TR, mod-97) saklanır, üçü de isteğe bağlıdır;
  kimlik no ve IBAN api'den yalnız maskeli çıkar (K34). Adres, kimin tam veriyi
  göreceği, saklama süresi ve başkasının hesabına ödeme hâlâ AÇIK.
- **Etkilediği yer:** Üretici kaydı, yetkilendirme, kısıt gereksinimleri.

### S19 — Muğlak nitelik ifadeleri
- **İlgili ifade / kural:** Gereksinimlerde sık geçen nitelik sözcükleri:
  "hızlı", "zamanında", "doğru", "kullanıcı dostu", "güvenilir".
  (Not: problem tanımı belgesi henüz eklenmediği için bu ifadelerin orada geçip
  geçmediği **AÇIK**; liste ders isteğindeki örneklerden ve alandan derlendi.)
- **Tür:** Muğlaklık.
- **Olası yorumlar ve ölçülebilir öneriler:** Önerilerin hepsi
  VARSAYIM (DOĞRULANMALI); hedef değerleri müşteri belirler.

  | İfade | Olası anlamlar | Ölçülebilir öneri |
  |-------|----------------|-------------------|
  | "hızlı" (tartım/fiş) | kantarda kuyruk oluşmasın | Bir fişin kaydı ve yazdırılması ≤ 30 sn; sistem yanıtı ≤ 2 sn (%95'lik dilim) |
  | "zamanında" (ödeme) | teslimden sonra kaç gün? | Ödeme, fiş tarihinden en geç N iş günü sonra yapılır (N müşteriden) |
  | "doğru" (ödeme) | elle hesapla aynı mı? | Örnek fiş setinde elle hesaplanan ile sistem arasındaki fark **0 kuruş** |
  | "kullanıcı dostu" | kantar görevlisi eğitimsiz kullanabilsin | Yeni bir görevli 15 dakikalık tanıtımdan sonra fişi yardımsız keser; bir fiş ≤ 5 alan girişi |
  | "güvenilir" | veri kaybolmasın | Kaydedilen fiş elektrik kesintisinde kaybolmaz; günlük yedek; geri yükleme ≤ 1 saat |

- **LLM'in sessiz varsayımı:** "Hızlı", "güvenilir" gibi ifadeleri ölçüsüz bırakır ya da kendi seçtiği sayıları (ör. "2 saniye") gereksinimmiş gibi yazar.
- **Senaryo sorusu:** "Hasat döneminin en yoğun gününde kantar önünde kaç kamyon
  bekliyor ve bir kamyonun işlemi en fazla kaç dakika sürmeli? Üreticiye 'ödemeniz
  zamanında yapılacak' derken kaç günü kastediyorsunuz?"
- **Durum:** AÇIK
- **Karar / Kaynak:** Öneriler [GEREKSINIMLER.md](GEREKSINIMLER.md)'de GİO-01–GİO-05
  olarak ölçülebilir gereksinimlere aktarıldı (VARSAYIM (DOĞRULANMALI); "zamanında"
  için N AÇIK). Hedefler müşteri onaylayınca ÇÖZÜLDÜ olur.
- **Etkilediği yer:** İşlevsel olmayan gereksinimler, kabul testleri.

## L. Organizasyon ve yasal belgeler (A3 paydaş analizinden)

### S22 — Kullanıcı rolleri ve sorumlulukları
- **İlgili ifade / kural:** Modül listesi işleri sayıyor ama bu işleri **kimin**
  yaptığını söylemiyor.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Ayrı roller: kantar görevlisi, kalite kontrolcü, muhasebe, depo sorumlusu, sistem yöneticisi.
  2. Küçük kooperatif: tek kişi kantarı, kaliteyi ve fiyatı birlikte yürütür.
  3. Günlük fiyatı muhasebe mi, yönetim mi girer? Kesinti oranlarını kim değiştirebilir?
- **LLM'in sessiz varsayımı:** Tek bir "admin" rolü varsayar; herkes her işlemi yapar.
- **Senaryo sorusu:** "Hasat sezonunda kantarda bir gün kaç kişi çalışıyor ve
  her biri ne yapıyor? Bugünün fiyatını sisteme kim girer; aynı kişi bir
  üreticiye avans da verebilir mi?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI): [PAYDASLAR.md](PAYDASLAR.md)'deki
  5 rol ayrı roller olarak düşünüldü. Uygulama ağda çalışınca (K53) yetkisiz
  yazma riski büyüdü; bu yüzden geçici bir tablo kodda **tek yerde** duruyor
  ([K54](KARARLAR.md#k54), `YetkiKurali`):

  | İşlem | Yapabilen roller (VARSAYIM) |
  |---|---|
  | Üretici ekleme/güncelleme | Kantar görevlisi, Muhasebe, Yönetici |
  | Kantar tartımı | Kantar görevlisi, Yönetici |
  | Kalite analizi | Kalite kontrolcü, Yönetici |
  | Günlük fiyat, fiş fiyatlandırma, avans, kesinti oranı, ödeme | Muhasebe, Yönetici |
  | Okuma (listeler, raporlar, stok) | Giriş yapan herkes |

  Küçük kooperatif yorumu (yorum 2) için aynı kişiye Yönetici rolü verilir;
  tabloda tek satır değişir, bekçi testler gerisini denetler.
- **Etkilediği yer:** PAYDASLAR.md, yetkilendirme (GİO-09), ekran tasarımı
  (A5–A8), `YetkiKurali`, `POST /api/oturum`.

### S23 — Müstahsil makbuzu düzenlenecek mi?
- **İlgili ifade / kural:** Tarım ürünü alımında vergi mevzuatının istediği
  belge; modül listesinde geçmiyor.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Sistem her ödeme için müstahsil makbuzu (ya da e-Müstahsil Makbuzu) bilgisini üretir.
  2. Makbuz başka bir muhasebe yazılımında düzenlenir; bu sistem yalnızca stopaj tutarını verir.
  3. Makbuz fiş başına mı, ödeme başına mı düzenlenir?
- **LLM'in sessiz varsayımı:** Makbuzu ya tümüyle yok sayar ya da kendi uydurduğu biçimde üretir.
- **Senaryo sorusu:** "Ahmet Bey'e 12.450,75 TL ödediğinizde vergi dairesi için
  hangi belgeyi, hangi programda düzenliyorsunuz? Bu belgede hangi rakamlar yer alıyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** M8 (K41): kesinti özeti dönemdeki ödemelerden tür başına toplamı verir;
  makbuz/beyan belgesinin kendisi AÇIK, üretilmez.
- **Etkilediği yer:** Ödeme, raporlama (Gİ-21), kesinti (Gİ-14).

## M. Kantar fişi akışı (M2'den)

### S24 — Fişin durumları, iptal ve düzeltme
- **İlgili ifade / kural:** Kullanıcı isteği: "durum akışı (Tartıldı → Kalite
  Bekliyor → Fiyatlandı → Ödemeye Hazır)".
- **Tür:** Yapısal (geçişleri kim, ne zaman tetikler?); Eksiklik (iptal, düzeltme, ödendi).
- **Olası yorumlar:**
  1. "Kalite Bekliyor"a geçiş otomatiktir; fiş kaydedilir kaydedilmez kaliteye düşer.
  2. Kantar görevlisi fişi elle "kaliteye gönderir" (ör. numune alındıktan sonra).
  3. Yanlış tartılan fiş iptal edilebilir ya da düzeltilebilir; bunun izi tutulur.
  4. "Ödendi" ayrı bir durumdur; yoksa ödeme kaydına bakılır.
- **LLM'in sessiz varsayımı:** Fişin her alanını sonradan düzenlenebilir yapar; eski değer ve durum geçmişi kalmaz.
- **Senaryo sorusu:** "Kantar görevlisi brütü 1.250 yerine 12.500 yazdı ve fişi
  kaydetti. Ne olur: fiş silinir mi, iptal edilip yenisi mi kesilir, yoksa
  düzeltilir mi? Bunu kim yapabilir ve eski değer bir yerde görünmeli mi?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M2: yorum 1 — kayıtta "Tartıldı"
  ve aynı anda "Kalite Bekliyor"; fiş yalnızca bir sonraki duruma ilerler
  (`FisDurumGecisi`); iptal, düzeltme ve "ödendi" durumu yok (K35). İptal ve
  düzeltme AÇIK (S20 ile birlikte).
  M3 (K36, kullanıcı kararı 2026-12-18): kullanıcının akışına **"Kalite
  Belirlendi"** durumu eklendi (Kalite Bekliyor → Kalite Belirlendi →
  Fiyatlandı); kalite analizi girilince fiş bu duruma geçer. Analiz bir kez
  girilir; yanlış girilen analizin düzeltilmesi AÇIK.
  K44 (2026-12-18): geçişler artık durum sırasından değil açık tablodan
  okunuyor; yeni bir durum (örn. iptal) eklenirse geçişleri ve stok/ödeme
  anlamı açıkça yazılmak zorunda. İptal ve düzeltme kuralı hâlâ AÇIK.
- **Etkilediği yer:** `FisDurumu`, `FisDurumGecisi`, `KantarTartimi`, kantar ve kalite ekranları, GİO-08.

### S25 — Araç plakası / parti numarası
- **İlgili ifade / kural:** Kullanıcı isteği: "araç plakası/parti no".
- **Tür:** Sözcüksel ("parti" bir yük mü, bir sevkiyat numarası mı?); Eksiklik.
- **Olası yorumlar:**
  1. Kamyonun plakası; Türkiye plaka biçimi denetlenir.
  2. Firmanın verdiği parti/lot numarası (depoda izlenebilirlik için).
  3. İkisi ayrı alandır; biri ya da ikisi zorunludur.
- **LLM'in sessiz varsayımı:** Plakayı zorunlu ve tek biçimli (`34 ABC 123`) yapar; traktörle gelen üretici kaydedilemez.
- **Senaryo sorusu:** "Üretici fıstığı traktörle ya da başkasının kamyonuyla
  getirirse fişe ne yazılır? Depoda bir çuvalın hangi teslimattan geldiğini
  bulmak için hangi numaraya bakıyorsunuz?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M2: tek serbest metin alanı
  (`plakaVeyaPartiNo`), isteğe bağlı, biçim denetimi yok (K35).
- **Etkilediği yer:** `KantarFisi`, kantar ekranı, depo stoku (izlenebilirlik).

## N. Günlük fiyat (M4'ten)

### S26 — Fiyat düzeltme, geçmiş/gelecek güne fiyat (→ S7, S16)
- **İlgili ifade / kural:** "Günlük fiyat"; Gİ-09, Gİ-10.
- **Tür:** Eksiklik (yanlış girilen fiyatın ve sonradan girilen fiyatın akışı tanımlı değil).
- **Olası yorumlar:**
  1. Girilen fiyat değiştirilemez; yanlışsa yönetici düzeltir, iz kalır.
  2. Fiyat aynı gün içinde serbestçe değiştirilir; fiyatlanmış fişler etkilenmez.
  3. Fiyat değişirse o güne ait fiyatlanmış fişler de yeniden hesaplanır.
  4. Geçmiş bir güne fiyat sonradan girilebilir / girilemez; gelecek güne önceden girilebilir / girilemez.
- **LLM'in sessiz varsayımı:** Fiyat düzeltilince o günün daha önce fiyatlanmış fişlerinin tutarını da değiştirir.
- **Senaryo sorusu:** "Sabah 1. Sınıf için yanlışlıkla 258,50 yerine 285,50
  yazıldı ve öğlene kadar 6 fiş bu fiyatla fiyatlandı. Fark edince ne
  yapıyorsunuz: fiyatı mı düzeltiyorsunuz, 6 fişin tutarı da değişiyor mu?
  Dün fiyat girmeyi unuttuysanız bugün dünün fiyatını girebilir misiniz?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M4 (K37): girilen fiyat
  değiştirilemez (ikinci fiyat reddedilir); fiş tutarı fiyatlandırma anında
  `FisFiyati`'na sabitlenir, fiyat değişse bile değişmez; geçmiş ve gelecek
  güne fiyat girmek serbest. Düzeltme akışı AÇIK.
- **Etkilediği yer:** `FiyatGirisi`, `FisFiyati`, fiyat ekranı, ödeme.

## O. Avans ve kesintiler (M5'ten)

### S27 — Avansın ve kesinti oranının düzeltilmesi / iptali (→ S20, S26)
- **İlgili ifade / kural:** "Avans ve kesintiler"; Gİ-12, Gİ-13.
- **Tür:** Eksiklik (yanlış kaydın akışı tanımlı değil).
- **Olası yorumlar:**
  1. Kayıt silinmez; ters kayıt (eksi avans / iptal kaydı) girilir, iz kalır.
  2. Henüz mahsup edilmemiş avans silinebilir; mahsup edilmiş olan değiştirilemez.
  3. Kesinti oranı yanlış girildiyse kayıt düzeltilir; o oranla yapılmış ödemeler yeniden hesaplanır / hesaplanmaz.
  4. Avans tarihi geriye dönük girilebilir mi, kaç gün?
- **LLM'in sessiz varsayımı:** Avansı silinebilir yapar; mahsup edilmiş avans silinince ödeme hesabı bozulur.
- **Senaryo sorusu:** "Kasada 4.000 TL yerine yanlışlıkla 40.000 TL avans
  yazıldı ve fark edilmeden bir hafta geçti. Nasıl düzeltiyorsunuz, eski kayıt
  bir yerde görünmeli mi? Borsa tescil oranı %0,30 yerine %3,00 girildi ve
  iki ödeme bu oranla yapıldıysa ne olur?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M5 (K38): avans ve kesinti
  kaydı düzeltilemez, silinemez; kesinti kaydına yalnızca süresizken bir kez
  bitiş tarihi verilebilir ("Bitir"). Avans tarihi geçmişe serbest, geleceğe
  yasak. Düzeltme/iptal akışı AÇIK.
- **Etkilediği yer:** `AvansKaydi`, `KesintiParametresiGirisi`, ödeme.

## P. Ödeme (M6'dan)

### S28 — Kaydedilmiş ödemenin iptali ve düzeltilmesi (→ S20, S27)
- **İlgili ifade / kural:** "Ödeme ... durum takibi"; Gİ-17, Gİ-18.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Ödeme iptal edilir (iz kalır); fişler "Fiyatlandı"ya, mahsup edilen avanslar açığa döner; yeni ödeme hesaplanır.
  2. Ödeme silinmez; fark için ayrı bir düzeltme ödemesi (eksi/artı) girilir.
  3. Yalnızca "ödendi" olmamış (havalesi yapılmamış) ödeme iptal edilebilir.
  4. Yanlış fiyat/nem nedeniyle değişen fiş tutarı ödemeye nasıl yansır?
- **LLM'in sessiz varsayımı:** Ödemeyi silip yeniden hesaplar; avans mahsupları ve fiş durumları tutarsız kalır.
- **Senaryo sorusu:** "Ahmet Bey'in ödemesi kaydedildi, avansları mahsup
  edildi. Ertesi gün fişlerden birinin fiyatının yanlış girildiği anlaşıldı.
  Ödemeyi geri mi alırsınız, yoksa farkı sonraki ödemede mi düşersiniz? Havale
  yapılmışsa ne değişir?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M6 (K39): kaydedilmiş ödeme
  değiştirilemez, silinemez, iptal edilemez; iptal/düzeltme akışı AÇIK.
- **Etkilediği yer:** `UreticiOdemesi`, `IOdemeKayitlari`, ödeme ekranı.

## Q. Depo stoku (M7'den)

### S29 — Kalite analizi düzeltilirse depo girişi (→ S27, S28)
- **İlgili ifade / kural:** "Depo stoku"; Gİ-05, Gİ-19.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Analiz düzeltilince depo girişi de düzeltilir (stok geriye dönük değişir).
  2. Giriş değişmez; fark için ayrı bir düzeltme hareketi (+/− kg) yazılır.
  3. Fiş ödendiyse analiz hiç düzeltilemez.
- **LLM'in sessiz varsayımı:** Analiz düzeltilince depo girişini güncellemez; stok yanlış kalır.
- **Senaryo sorusu:** "Bir partinin nemi %12,50 yerine %21,50 girildi ve
  depoya 950 kg yerine 1.055 kg girdi. Ertesi gün fark edildi. Depo kaydı
  nasıl düzeltilir; eski rakam bir yerde görünmeli mi?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M7 (K40): analiz ve depo girişi
  değiştirilemez, silinemez; düzeltme akışı AÇIK.
- **Etkilediği yer:** `KaliteSiniflandirma`, `IDepoGirisiKayitlari`, depo ekranı.

## R. Raporlama (M8'den)

### S30 — Rapor dönemine hangi tarih esas alınır? (→ S6, S14)
- **İlgili ifade / kural:** "Raporlama"; Gİ-21.
- **Tür:** Muğlaklık.
- **Olası yorumlar:**
  1. Fiş teslim günüyle, avans veriliş günüyle, ödeme ve kesinti ödeme günüyle döneme girer (her kayıt kendi günüyle).
  2. Her şey ödeme gününe göre (teslim edilip ödenmemiş fiş hiçbir döneme girmez).
  3. Her şey teslim gününe göre (kesintiler teslim edilen fişin ayına yazılır).
- **LLM'in sessiz varsayımı:** Raporu ödeme tarihine göre süzer; avans, teslimat ve ödeme farklı dönemlere düşer.
- **Senaryo sorusu:** "Ahmet Bey 31 Mart'ta fıstık getirdi, Şubat'ta avans
  aldı, ödemesi 2 Nisan'da yapıldı ve avansı o ödemeden düşüldü. Mart raporunda
  ne görünmeli, Nisan raporunda ne? Stopaj Mart beyanına mı girer, Nisan'a mı?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), M8 (K41): yorum 1. Sonuç:
  dönem dışında verilmiş bir avans, dönemdeki ödemede mahsup olarak görünür
  ama "verilen avans" satırında görünmez.
- **Etkilediği yer:** `UreticiDokumuHesaplayici`, `GunlukAlimHesaplayici`, `KesintiOzetiHesaplayici`.

## S. API sözleşmesi (K45'ten)

### S31 — Olmayan kayıt için 404 mü, 422 mi? (→ K3)
- **İlgili ifade / kural:** "Sabit arayüz sözleşmesi" (henüz verilmedi, K3); API Sözleşmesi belgesindeki ölçülen tutarsızlıklar.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Adresteki numarayla kayıt yoksa (`GET /api/ureticiler/999`) 404; istek gövdesindeki ya da sorgudaki numaranın kaydı yoksa (tartımda `ureticiId`) 422. İkisinde de gövde `{kod, mesaj, alan}`.
  2. Olmayan kayıt her yerde 422 ve iş kuralı kodu.
  3. Olmayan kayıt her yerde 404.
- **LLM'in sessiz varsayımı:** Olmayan kayıt için 200 ve boş gövde ya da 500 döner.
- **Senaryo sorusu:** "Kabul testiniz olmayan bir üreticinin bilgisini isterse
  hangi HTTP durumunu bekliyor? Olmayan üreticiye kantar fişi kesilmek
  istendiğinde aynı durumu mu bekliyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), kullanıcı kararı 2026-12-18
  (K46): yorum 1 (A seçeneği). Resmî sözleşme gelince doğrulanacak.
- **Etkilediği yer:** `api/.../ortak/KayitBulunamadi`, `HataYakalayici`, `UreticiController.detay`, `KantarController.detay`.

## T. Eşzamanlılık ve ödemenin hedefi (DURUM_VE_SOZLESMELER'den)

### S32 — Aynı anda iki kullanıcı yazarsa? (→ K43, S22)
- **İlgili ifade / kural:** Gereksinimlerde kullanıcı sayısı geçmiyor; K43
  "tek kullanıcılı yerel dosya" VARSAYIM'ı.
- **Tür:** Eksiklik; Kapsam ("kullanıcı" tek kişi mi, birkaç masa mı?).
- **Olası yorumlar:**
  1. Sistem tek bilgisayarda, tek kişi tarafından kullanılır; eşzamanlılık
     sorunu yoktur.
  2. Kantar ve muhasebe ayrı bilgisayarlardan aynı anda çalışır; aynı
     üreticiye iki ödeme ya da aynı türe iki kesinti oranı aynı anda
     girilebilir ("oku → denetle → yaz" arasına başka yazma girer).
- **LLM'in sessiz varsayımı:** Aynı anda yazmayı düşünmez; bir fiş iki ödemeye girebilir.
- **Senaryo sorusu:** "Sezonun en yoğun günü, kantarda iki görevli ve
  muhasebede bir kişi aynı anda çalışıyor. Muhasebe Ahmet Bey'in ödemesini
  kaydederken kantar ona yeni bir fiş kesiyor. Bu fiş o ödemeye girmeli mi?
  Aynı anda kaç bilgisayar kullanılacak?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI), K43: tek kullanıcı. Bugün çok
  adımlı her iş akışı (kalite analizi, fiyatlandırma, ödeme, kesinti oranı)
  tek işlemde çalışır; SQLite WAL kipinde aynı anda yalnızca bir yazma işlemi
  ilerler. Veritabanının tekil kısıtları (fiş tek ödemede, gün + sınıf tek
  fiyat …) ikinci savunmadır; ihlal 409 `KAYIT_CAKISMASI` döner ve hiçbir şey
  yazılmaz. **Ölçüldü (K50, 2026-12-20):** işlemler `BEGIN IMMEDIATE` ile
  başlar; aynı üreticiye aynı anda 6 ödeme isteğinden tam biri kaydedilir,
  diğerleri `ODENECEK_FIS_YOK` alır (`EszamanliIstekTest`,
  `dogrulama/09_eszamanlilik.test.mjs`). Teknik risk küçüldü; müşteri sorusu
  (kaç bilgisayar, senaryodaki fiş hangi ödemeye girer) yine AÇIK.
- **Etkilediği yer:** `SqliteCalismaBirimi`, `SqliteVeritabani`, `HataYakalayici`, GİO-05.

### S33 — Ödeme hangi IBAN'a yapıldı? (→ S20, S28, K47)
- **İlgili ifade / kural:** "Ödeme" (Gİ-15); Gİ-02 "geçmiş ödemeler değişmez".
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Ödeme kaydı, ödemenin yapıldığı IBAN'ı da saklar; üreticinin IBAN'ı
     sonradan değişse de eski ödemenin hesabı görünür.
  2. Ödeme yalnızca tutarı saklar; para hangi hesaba gittiği banka dekontundan
     izlenir (sistem dışı).
- **LLM'in sessiz varsayımı:** Ödeme dökümünde üreticinin güncel IBAN'ını gösterir; ödeme sonrası değişmişse yanlış hesap görünür.
- **Senaryo sorusu:** "Ahmet Bey'e 10 Kasım'da ödeme yapıldı, 15 Kasım'da IBAN'ı
  değişti. Aralık'ta 'Kasım ödemesi hangi hesaba gitti?' diye sorulursa
  cevabı sistemde mi arayacağız, bankada mı?"
- **Durum:** AÇIK
- **Karar / Kaynak:** Geçici seçim yok. Bugün ödeme kaydı IBAN tutmuyor (yorum
  2 gibi davranıyor); ödeme onayı ve banka aktarımı da AÇIK (S20). Gİ-02
  (K47) ile IBAN değiştirilebildiği için soru önem kazandı.
- **Etkilediği yer:** `Odeme` modeli, `UreticiOdemesi`, `odeme` tablosu.

### S34 — Birim fiyatın üst sınırı var mı? (→ Gİ-09, K21)
- **İlgili ifade / kural:** "Günlük fiyat girilir" (Gİ-09); K21 `BirimFiyat`
  yalnızca > 0 ve en çok 2 ondalık.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Üst sınır yoktur; yanlış girişi kullanıcı kendisi fark eder.
  2. Sabit bir üst sınır vardır (ör. borsa tavan fiyatı); üstü reddedilir.
  3. Önceki günün fiyatından çok sapan giriş (ör. %20) reddedilmez ama uyarı
     verilir.
- **LLM'in sessiz varsayımı:** Fiyata hiç üst sınır koymaz ya da keyfi bir sınır (ör. 1.000 TL/kg) uydurur.
- **Senaryo sorusu:** "Görevli 285,50 yerine yanlışlıkla 28.550,00 yazarsa
  sistem kaydetsin mi, uyarsın mı, reddetsin mi? Reddedecekse sınırı kim
  belirler?"
- **Durum:** AÇIK
- **Karar / Kaynak:** Geçici seçim yok; kod bugün yorum 1 gibi davranıyor
  (sınır denetimi yok). Kabul kriterleri sınır tablosundaki "?" satırı
  ([KABUL_KRITERLERI.md](KABUL_KRITERLERI.md) 10.2) bu soruya bağlıdır.
  Yanlış fiyatın düzeltilememesi (S26) riski büyütür.
- **Etkilediği yer:** `BirimFiyat`, `FiyatGirisi`, `POST /api/gunluk-fiyatlar`.

### S35 — Gizli testler ve dış sistemler oturum açabilecek mi? (→ S2, S22, K54)
- **İlgili ifade / kural:** Ders: "gizli kabul testleri" API'yi çağırır (S2);
  arayüz sözleşmesi verilmedi (K3). K54 kayıt uç noktalarına giriş şartı
  getirebilir.
- **Tür:** Eksiklik, Uyum.
- **Olası yorumlar:**
  1. Testler oturum bilmez; giriş şartı olursa her kayıt isteği 401 alır ve
     testler düşer.
  2. Testler bir hesapla giriş yapar; hangi kullanıcı adı ve parolayla?
  3. Yetki API'de değil, yalnızca ekranda olmalıdır.
- **LLM'in sessiz varsayımı:** Giriş şartını her yere koyar ya da hiç koymaz;
  dış testlerin etkisini düşünmez.
- **Senaryo sorusu:** "Kabul testlerinizi çalıştıran program sisteme bir
  kullanıcı adıyla mı bağlanacak, yoksa doğrudan mı? Bağlanacaksa hangi
  hesabı bekliyor?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — [K54](KARARLAR.md#k54):
  denetim bir ayar (`siirtfistik.yetki-denetimi`); **varsayılan kapalı**
  (testler ve `npm run gelistir` eskisi gibi), `npm run paketle` paketinde
  açık. Kapalıyken de giriş çalışır, işlem özeti kim yaptı'yı yazar. Bağımsız
  doğrulama paketi denetim açık sunucuda kendisi giriş yapar
  (`SIIRTFISTIK_KULLANICI` / `SIIRTFISTIK_PAROLA`).
- **Etkilediği yer:** `YetkiDenetimi`, `araclar/paketle.mjs`,
  `dogrulama/istemci.mjs`, API Sözleşmesi §1.

### S36 — İşlem Günlüğü yazılamazsa iş kaydı da geri alınmalı mı? (→ GİO-08, K55)
- **İlgili ifade / kural:** "Bir ödemenin her kuruşu kaynağına kadar
  izlenebilmelidir" (GİO-08). K55 günlüğü kalıcı yaptı; günlük iş kaydından
  sonra ayrı bir işlemde yazılıyor.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Günlük, iş kaydının parçasıdır: biri yazılamazsa ikisi de geri alınır.
  2. Günlük yardımcıdır: iş kaydı kalır, günlük satırı eksik olabilir.
  3. Günlük ayrı bir sistemde (denetim sunucusu) tutulur.
- **LLM'in sessiz varsayımı:** Günlüğü ya hiç düşünmez ya da her yazmayı
  aynı işleme koyar ve hatada ne olacağını söylemez.
- **Senaryo sorusu:** "Bir ödeme kaydedildi ama 'kim yaptı' kaydı
  yazılamadı. Ödeme geçerli sayılsın mı, yoksa hiç olmamış mı sayılsın?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — [K55](KARARLAR.md#k55):
  yorum 2. İstek 500 döner, iş kaydı kalır. Yorum 1 için uç noktalardaki
  `gunluk.ekle` çağrıları iş akışının işlemine (`ICalismaBirimi`) alınır.
- **Etkilediği yer:** `IslemGunlugu`, kayıt yapan bütün uç noktalar.

### S37 — Yedek ne sıklıkla alınır, kaç gün saklanır, nerede durur? (→ GİO-05, K56)
- **İlgili ifade / kural:** GİO-05 "günlük yedek; geri yükleme ≤ 1 saat"
  (bizim ölçülebilir önerimiz, S19). Saklama süresi, yeri ve kimin
  ulaşabileceği söylenmedi.
- **Tür:** Eksiklik.
- **Olası yorumlar:**
  1. Günde bir, son 7 gün, aynı bilgisayarda.
  2. Her kayıttan sonra; aylarca saklanır; başka bir diske ya da buluta.
  3. Yedek firmanın BT işidir; yazılım yalnızca dışa aktarmayı sağlar.
- **LLM'in sessiz varsayımı:** "Yedek alınır" deyip nereye ve ne kadar
  süre sorusunu atlar ya da kişisel veri taşıdığını düşünmez.
- **Senaryo sorusu:** "Bilgisayarın diski bozuldu. Dünkü veriye mi, geçen
  ayın verisine mi dönebilmeniz gerekir; yedek hangi cihazda olmalı?"
- **Durum:** AÇIK
- **Karar / Kaynak:** VARSAYIM (DOĞRULANMALI) — [K56](KARARLAR.md#k56):
  yorum 1 + Yönetici'nin anlık indirebilmesi (dışarı taşımak için). Kişisel
  veri saklama süresi S21 ile birlikte AÇIK.
- **Etkilediği yer:** `Yedekleme` (`siirtfistik.yedek-sayisi`,
  `siirtfistik.yedek-klasoru`), Yedekleme sayfası.
