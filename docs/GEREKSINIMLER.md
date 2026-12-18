# Gereksinimler — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bu belge sistemin **ne yapması gerektiğini** (işlevsel), **ne kadar iyi
yapması gerektiğini** (işlevsel olmayan) ve **hangi sınırlar içinde
yapılacağını** (kısıt) tek yerde tutar (Hafta 4: Gereksinim Mühendisliği;
K25: tek kaynak `docs/`).

> **Kaynak durumu:** Problem tanımı belgesi ve Müşteri Saati yanıtları henüz
> eklenmedi. Gereksinimler 8 modülün adlarından, ders isteğinden ve
> [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md)'ndaki ekip analizinden çıkarıldı.
> Müşteri bir gereksinimi onayladığında, değiştirdiğinde ya da reddettiğinde bu
> belge ve ilgili S kaydı birlikte güncellenir.

## Nasıl okunur?

**Kimlikler:**

| Önek | Tür | Soru |
|------|-----|------|
| `Gİ-xx` | İşlevsel gereksinim | Sistem **ne** yapmalı? |
| `GİO-xx` | İşlevsel olmayan gereksinim | **Ne kadar iyi** yapmalı? (her biri ölçülebilir bir hedefle) |
| `KS-xx` | Kısıt | Hangi **sınırlar** içinde yapılmalı? (çözüm seçeneklerini daraltır) |

Numaralar kalıcıdır: bir gereksinim kaldırılırsa numarası başkasına verilmez,
"Kaldırıldı" diye işaretlenir.

**Her satırda:**
- **Kabul ölçütü** — gereksinimin karşılandığını gösteren somut, test edilebilir
  durum. Mümkün olduğunda gerçek sayılarla yazılır; gizli kabul testlerinin
  (Görünmezlik) bizdeki karşılığı bunlardır.
- **Durum** (K26):
  - *(boş)* — gereksinim modül tanımından doğrudan çıkıyor; içinde geçici seçim yok.
  - **VARSAYIM (DOĞRULANMALI)** — içinde geçici bir seçim var; seçim bağlı S
    kaydında ve kodda tek yerde durur.
  - **AÇIK** — içeriği bilinmiyor; bu gereksinime dayanan kod yazılmaz.
- **Bağlantı** — ilgili belirsizlik (`Sxx`) ve karar (`Kxx`) kayıtları.

---

## 1. İşlevsel gereksinimler

### 1.1 Üretici kaydı

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-01 | Sistem yeni bir üretici kaydı oluşturabilmelidir. | Kaydedilen üretici listede görünür ve fiş kesiminde seçilebilir. Hangi alanların zorunlu olduğu ve üreticiyi neyin benzersiz kıldığı (TC kimlik no mu, üretici no mu) bilinmiyor. | VARSAYIM (DOĞRULANMALI): zorunlu ad-soyad, kimlik no (TC/VKN, benzersiz), kayıt türü; isteğe bağlı telefon, köy/bölge, IBAN (K34) | S3, S21 |
| Gİ-02 | Sistem bir üreticinin bilgilerini güncelleyebilmelidir. | Güncellenen bilgi sonraki işlemlerde kullanılır; geçmiş fişler ve ödemeler değişmez. Silme mi, pasife alma mı? bilinmiyor. | VARSAYIM (DOĞRULANMALI): kimlik no sabit, diğer alanlar değişir, eski değer yalnızca işlem özetinde (K47); silme/pasife alma AÇIK | S3 |
| Gİ-03 | Sistem üreticileri listeleyip ada ya da numaraya göre arayabilmelidir. | Kayıtlı bir üretici adının bir parçası yazılarak bulunur. | | S3 |

### 1.2 Kantar tartımı

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-04 | Sistem bir teslimat için kantar fişi oluşturabilmelidir: üretici, teslim tarihi, brüt kg, dara kg. Teslim tarihi elle girilmez; tartım zamanı sunucu saatinden alınır (K7, K35). | Brüt > 0, dara ≥ 0 ve dara < brüt olmalı; aksi hâlde fiş kaydedilmez ve hangi kuralın ihlal edildiği gösterilir. Dara **toplam kg** olarak girilir (çuval sayısı × birim dara hesabı yok). | VARSAYIM (DOĞRULANMALI) | S4, K22 |
| Gİ-05 | Sistem fişe girilen nem ve yabancı madde oranlarına göre net ağırlığı hesaplayıp fişte saklamalıdır. | Brüt 1.250,500 kg, dara 15,933 kg, nem %12,50, yabancı madde %2 → nem düşümü 154,321 kg, yabancı madde düşümü 24,691 kg, **net 1.055,555 kg**. Düşümler (brüt − dara) üzerinden, zincirleme değil; her düşüm grama yuvarlanır; net ağırlık ödeme sırasında yeniden hesaplanmaz. | VARSAYIM (DOĞRULANMALI) | S4, S5, S17, K16 |
| Gİ-06 | Aynı üreticinin aynı gün yaptığı birden fazla teslimatın nasıl kaydedileceği. | Ayrı fiş mi, tek fiş mi? bilinmiyor. | VARSAYIM (DOĞRULANMALI): her tartım ayrı fiş; ekranda "müşteri onayına tabi" notu (K35) | S15 |

### 1.3 Kalite sınıflandırması

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-07 | Sistem her fişe bir kalite sınıfı atayabilmelidir. | Sınıf sayısı, adları ve sınıfı belirleyen ölçütler (randıman, iri/ufak, çürük oranı …) bilinmiyor. | VARSAYIM (DOĞRULANMALI): sınıf listesi parametre (TASLAK), fiş başına tek sınıf; ölçütler AÇIK (K36) | S6 |
| Gİ-08 | Bir teslimatın birden fazla kalite sınıfına bölünüp bölünemeyeceği. | 700 kg A + 300 kg B gibi bir teslimatın nasıl kaydedileceği bilinmiyor. | AÇIK | S6 |

### 1.4 Günlük fiyat

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-09 | Sistem bir tarih ve kalite sınıfı için birim fiyat (TL/kg) girilmesine izin vermelidir. | Fiyat sıfırdan büyük ve en fazla 2 ondalıklı olmalı: 285,50 kabul; 0, −0,01 ve 285,505 reddedilir. Her kalite sınıfının o gün için ayrı fiyatı vardır. | VARSAYIM (DOĞRULANMALI) | S6, S9, K15, K21 |
| Gİ-10 | Sistem bir fişe, fişin teslim günündeki fiyatı uygulamalıdır. | 10 Eylül teslim (280 TL/kg), 20 Eylül ödeme (300 TL/kg) → 280 TL/kg uygulanır. Teslim günü için fiyat girilmemişse hesap yapılmaz, hata gösterilir. Gün içinde fiyat değişimi kapsam dışı (günde tek fiyat). | VARSAYIM (DOĞRULANMALI) | S7, S16 |
| Gİ-11 | Sistem fiş tutarını net kg × birim fiyat olarak hesaplamalı ve kuruşa **bir kez** yuvarlamalıdır. | 123,456 kg × 285,50 TL/kg = 35.246,688 → **35.246,69 TL**; 0,5 kg × 0,01 TL/kg = 0,005 → 0,01 TL. | VARSAYIM (DOĞRULANMALI) | S9, K15, K16 |

### 1.5 Avans ve kesintiler

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-12 | Sistem bir üreticiye verilen avansı (tarih, tutar) kaydedebilmelidir. | Kaydedilen avans üreticinin açık avansları arasında görünür ve sonraki ödemede mahsup edilir. Ayni avansın (gübre, ilaç) olup olmadığı bilinmiyor. | VARSAYIM (DOĞRULANMALI): yalnızca nakit TL; mahsup Ödeme modülünde (K38) | S18 |
| Gİ-13 | Sistem kesinti türlerini ve oranlarını geçerlilik tarihli parametre olarak tutmalıdır (tür, oran, başlangıç, bitiş). | Yeni bir oran kod değiştirmeden girilir. Aynı tür için tarih aralıkları çakışırsa kayıt reddedilir. Başlangıç ve bitiş günleri dahildir; bitiş boşsa süresizdir. Hangi kesinti türlerinin olduğu bilinmiyor. | VARSAYIM (DOĞRULANMALI) | S8, K14 |
| Gİ-14 | Sistem kesintileri ödeme brütü üzerinden, her tür için bir kez, ödeme günündeki oranla hesaplamalıdır. | 10,25 + 10,25 TL'lik iki fiş, %2 kesinti → 20,50 × %2 = **0,41 TL** (fiş başına hesaplansaydı 0,42 olurdu). Oran 1 Ocak'ta %0,20'den %0,30'a çıktıysa 5 Ocak'taki ödemede %0,30 uygulanır. | VARSAYIM (DOĞRULANMALI) | S8, S9, S14 |

### 1.6 Ödeme

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-15 | Sistem bir üreticinin ödemesini hesaplayıp ayrıntılı dökümüyle göstermelidir: fiş tutarları → ödeme brütü → kesintiler → avans mahsubu → net ödeme. | Döküm her fişi, her kesinti türünü ve her mahsup edilen avansı ayrı satırda gösterir; satırların toplamı net ödemeye kuruşu kuruşuna eşittir. Üreticinin ödenmemiş fişlerinin hepsi tek seferde ödenir. | VARSAYIM (DOĞRULANMALI) | S11, K16 |
| Gİ-16 | Sistem avansları en eskisinden başlayarak mahsup etmeli; net ödeme sıfırın altına düşmemelidir. | Kesintiler sonrası alacak 8.000 TL; Mart avansı 6.000 TL, Mayıs avansı 4.000 TL → net ödeme **0 TL**; Mart avansı kapanır, Mayıs avansından **2.000 TL** açık kalır ve sonraki ödemede mahsup edilir. Faiz yok. | VARSAYIM (DOĞRULANMALI) | S10 |
| Gİ-17 | Sistem ödenmiş bir fişi ikinci kez ödememelidir. | Ödeme yapıldıktan sonra aynı üretici için yeni ödeme hesaplanırsa önceki fişler dökümde yer almaz. Net ödeme 0 olsa da ödeme kaydı oluşur ve fişler kapanır. | VARSAYIM (DOĞRULANMALI) | S10, S11, S20 |
| Gİ-18 | Sistem ödemenin durumunu (ör. hesaplandı → onaylandı → ödendi; iptal) izlemelidir. | Durumlar, onayı kimin verdiği ve ödeme sonrası düzeltmenin nasıl yapılacağı bilinmiyor. | AÇIK — kısmen VARSAYIM: tek durum "hesaplandı", fişler "Ödemeye Hazır"; onay, "ödendi", iptal AÇIK (K39) | S20, S28 |

### 1.7 Depo stoku

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-19 | Sistem bir fiş kaydedildiğinde fişin net ağırlığını depo stokuna giriş olarak eklemelidir. | Stokta 0 kg varken net 1.055,555 kg'lık fiş kaydedilince stok 1.055,555 kg olur. Giriş, ödemeyi beklemeden teslim anında yapılır. | VARSAYIM (DOĞRULANMALI): giriş kalite analizinde, kesin net + sınıf; tarih = teslim günü (K40) | S4, S12 |
| Gİ-20 | Stokun nasıl ayrılacağı (kalite sınıfı, depo) ve çıkışların (satış, depo firesi) bu sistemde tutulup tutulmayacağı. | Bilinmiyor. | Kısmen VARSAYIM: tek depo, sınıfa göre stok; çıkışlar ve depo firesi AÇIK (K40) | S12, S17 |

### 1.8 Raporlama

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-21 | Sistemin üreteceği raporlar. | Aday raporlar: üretici hesap dökümü, günlük alım özeti, dönemsel kesinti toplamı (vergi beyanı için), depo stok raporu. Hangilerinin istendiği ve biçimi (ekran, CSV, PDF) bilinmiyor. | Kısmen VARSAYIM: üç rapor (üretici dökümü, günlük alım, kesinti özeti), ekran + yazdırma; CSV/PDF AÇIK (K41) | S13, S30 |

### 1.9 Ortak

| ID | Gereksinim | Kabul ölçütü | Durum | Bağlantı |
|----|-----------|--------------|-------|----------|
| Gİ-22 | Sistem bir iş kuralı ihlal edildiğinde hiçbir kayıt yapmamalı ve hangi kuralın ihlal edildiğini bildirmelidir. | Dara brütten büyük bir fiş denendiğinde fiş tablosunda yeni satır oluşmaz ve yanıt ihlal edilen kuralı adıyla belirtir. Yanıtın dış biçimi (HTTP kodu, gövde) sözleşmeye bağlı. | VARSAYIM (DOĞRULANMALI) | S1, K22 |
| Gİ-23 | Sistem işlemlerini verilen arayüz sözleşmesindeki uç noktalar, alan adları ve biçimlerle sunmalıdır. | Sözleşme henüz verilmedi. | AÇIK | S1, K3 |

---

## 2. İşlevsel olmayan gereksinimler

Her biri S19'daki muğlak bir nitelik sözcüğünün ya da kendi kararlarımızın
ölçülebilir hâlidir. Hedef değerleri müşteri belirler; bizim önerdiğimiz
değerler VARSAYIM (DOĞRULANMALI) olarak işaretlidir.

| ID | Nitelik | Gereksinim | Ölçüm / hedef | Durum | Bağlantı |
|----|---------|-----------|---------------|-------|----------|
| GİO-01 | Doğruluk ("doğru") | Hesaplanan her tutar, aynı kurallarla elle yapılan hesapla aynı olmalıdır. | Örnek fiş setinde fark **0 kuruş**. Para hesaplarında kayan nokta yok (KS-01). | VARSAYIM (DOĞRULANMALI) | S19, K1, K28 |
| GİO-02 | Performans ("hızlı") | Kantarda kuyruk oluşmamalıdır. | Bir fişin kaydı ve yazdırılması **≤ 30 sn**; sistem yanıtı **≤ 2 sn** (%95'lik dilim, tek kullanıcı, yerel ağ). | VARSAYIM (DOĞRULANMALI) | S19 |
| GİO-03 | Zamanlılık ("zamanında") | Ödeme fiş tarihinden belirli bir süre içinde yapılmalıdır. | Fiş tarihinden en geç **N iş günü** sonra; N bilinmiyor. | AÇIK | S19, S11 |
| GİO-04 | Kullanılabilirlik ("kullanıcı dostu") | Kantar görevlisi sistemi eğitimsiz kullanabilmelidir. | Yeni görevli **15 dakikalık** tanıtımdan sonra fişi yardımsız keser; bir fiş için **≤ 5** alan girişi. | VARSAYIM (DOĞRULANMALI) | S19 |
| GİO-05 | Güvenilirlik ("güvenilir") | Kaydedilen veri kaybolmamalıdır. | Bir iş akışının tüm değişiklikleri tek işlemde kaydedilir (ya hepsi ya hiçbiri); kaydı onaylanmış fiş elektrik kesintisinden sonra yerindedir; **günlük** yedek; geri yükleme **≤ 1 saat**. | VARSAYIM (DOĞRULANMALI) | S19, K12 |
| GİO-06 | Test edilebilirlik | Her iş kuralı veritabanı ve web olmadan test edilebilmelidir; testler tarihe ve bilgisayarın yerel ayarına göre değişmemelidir. | `.\mvnw.cmd verify` tüm testleri geçirir; aynı testler Türkçe (`tr-TR`) yerel ayarda da aynı sonucu verir; tarih `Clock` ile sabitlenir. | | K7, K9, K20 |
| GİO-07 | Değiştirilebilirlik | Beklenen değişiklikler (yeni kesinti oranı, yuvarlama kuralı) dar bir alanda kalmalıdır. | Yeni kesinti oranı: **0** kod satırı (parametre kaydı). Yuvarlama yöntemi: **1** sabit değişir (`Para.YUVARLAMA_KURALI`) ve ilgili testler güncellenir. | | K5, K14, K20 |
| GİO-08 | İzlenebilirlik | Bir ödemenin her kuruşu kaynağına kadar izlenebilmelidir. | Fişte brüt, dara, ölçülen oranlar, her düşümün kg'ı ve net kg saklanır; ödeme dökümünden her fişe ve her avansa ulaşılır. Ödeme sonrası düzeltmenin izi: bilinmiyor (S20). | VARSAYIM (DOĞRULANMALI) | K16, S4, S20 |
| GİO-09 | Gizlilik / yetki | Üreticinin kişisel ve ödeme bilgilerini yalnızca yetkili kullanıcılar görmelidir. | Hangi rolün hangi bilgiyi göreceği (ör. kantar görevlisi IBAN'ı görür mü?) bilinmiyor. | AÇIK | S21 |

---

## 3. Kısıtlar

| ID | Kısıt | Kaynak | Durum | Bağlantı |
|----|-------|--------|-------|----------|
| KS-01 | Para hesaplarında `float`/`double` kullanılmaz; hesaplar `BigDecimal`, saklama kuruş cinsinden tam sayı. | Ders isteği | | K1, K5, K28 |
| KS-02 | Sistem Java 21, Spring Boot ve Maven ile geliştirilir; kökte `.\mvnw.cmd verify` ile derlenip test edilir. | Kullanıcı kararı | | K27 |
| KS-03 | Sistem verilen sabit arayüz sözleşmesine birebir uymalıdır. | Ders değerlendirmesi (Uyum) | AÇIK (sözleşme verilmedi) | S1, K3 |
| KS-04 | Sistem gizli kabul testleriyle değerlendirilir; testlerin sistemi nasıl çağıracağına uyulmalıdır. API düz HTTP ile çağrılabilir. | Ders değerlendirmesi (Görünmezlik) | VARSAYIM (DOĞRULANMALI) | S2, K29 |
| KS-05 | Hafta 11'de habersiz bir değişiklik talebi gelecektir; iş kuralları API'de değil cekirdek modülünde, tek yerde durur. | Ders değerlendirmesi (Değişkenlik) | | K9, K12, K14 |
| KS-06 | Veritabanı SQLite; para, ağırlık, oran ve birim fiyat tam sayı olarak saklanır. | Ekip kararı | | K5, K13, K15 |
| KS-07 | Üreticinin kişisel verileri 6698 sayılı KVKK'ya uygun işlenir. | Yasa | AÇIK (saklama süresi, aydınlatma, erişim kapsamı) | S21 |
| KS-08 | Kod isimleri Türkçe, Türkçe karakter içermez. | Ekip kararı | | K2 |
| KS-09 | Sözlü savunmada kod canlı değiştirilip açıklanacaktır; her karar ve belirsizlik repoda yazılıdır. | Ders değerlendirmesi (Sorumluluk) | | K11, K25, K26 |

---

## 4. Şu an testle karşılanan kısımlar

Aşağıdaki tablo her gereksinimi onu kanıtlayan teste bağlar. **Tam** yazan
satırlarda kabul ölçütünün tamamı testle doğrulanır; diğerlerinde yalnızca
yazılı kısım. Testlerin hepsi `.\mvnw.cmd verify` ile çalışır. Kriter kriter, somut
değerlerle Verilen/Olduğunda/O zaman biçimi ve sınır örnekleri:
[KABUL_KRITERLERI.md](KABUL_KRITERLERI.md). Hiç kodlanmamış
gereksinimler (Gİ-18, Gİ-20) AÇIK kayıtlara bağlıdır; bilerek yazılmadı:

| Gereksinim | Kanıtlanan kısım | Test |
|-----------|------------------|------|
| Gİ-01 | Geçerli üretici eklenir; TC kontrol hanesi, IBAN mod-97, cep telefonu denetlenir; aynı kimlik ikinci kez kaydedilemez; hatada hiçbir şey eklenmez | `UreticiKaydiTest`, `KimlikNoTest`, `IbanTest`, `TelefonTest`, `UreticiControllerTest` |
| Gİ-02 | **Tam:** ad, kayıt türü, telefon, köy, IBAN güncellenir; kimlik no ve numara değişmez; IBAN `null` değişmez / `""` silinir; kural çiğnenirse hiçbir şey değişmez; olmayan üretici 404; özet yalnızca değişen alanları "eski → yeni" verir | `UreticiKaydiTest.gi02_…`, `UreticiControllerTest.gi02_…`, `KayitlarSozlesmeTest` |
| Gİ-04 | **Tam:** fiş üretici, tartım zamanı, brüt, dara ile kaydedilir; brüt > 0, dara ≥ 0, dara < brüt; kayıtsız üreticiye fiş kesilmez | `KantarTartimiTest`, `KantarControllerTest`, `NetAgirlikHesaplayiciTest.kuralIhlalleri`, `tartimNeti_*` |
| Gİ-06 | Aynı gün ikinci tartım ayrı fiş olur ve sayılır (VARSAYIM S15) | `KantarTartimiTest.ayniGunIkinciTartimAyriFisOlurVeSayilir`, `KantarControllerTest.ayniGunUcuncuTartimSayilir` |
| Gİ-05 | **Tam, uçtan uca:** 1.250,500 / 15,933 / %12,50 / %2 → net 1.055,555 kg; aynı taban, zincirleme değil; analizde saklanır, fiş "Kalite Belirlendi" | `NetAgirlikHesaplayiciTest.kabulOrnegi_gi05`, `dusumlerAyniTabandan_zincirlemeDegil`, `KaliteSiniflandirmaTest.kabulOrnegi_gi05_…`, `KaliteControllerTest.kabulOrnegi_gi05_ucundanUca` |
| Gİ-07 | Fişe aktif bir sınıf atanır; pasif/olmayan sınıf reddedilir; analiz bir kez girilir | `KaliteSiniflandirmaTest`, `KaliteControllerTest` |
| Gİ-22 | **Tam:** dara > brüt olan fiş kaydedilmez, yanıt kuralı adıyla bildirir (422, `DARA_BRUTTEN_BUYUK_VEYA_ESIT`) | `KantarTartimiTest.gi22_…`, `KantarControllerTest.gi22_…` |
| Gİ-09 | Fiyat > 0 ve ≤ 2 ondalık | `BirimFiyatTest` |
| Gİ-11 | **Tam, uçtan uca:** 123,456 × 285,50 → 35.246,69 TL; fişe yazılır, fiş "Fiyatlandı" | `BirimFiyatTest.tutar_fisTutariniKurusaBirKezYuvarlar`, `FisFiyatlandirmaTest.kabulOrnegi_gi11_…`, `FiyatControllerTest.fiyatlandir_ucundanUca_…` |
| Gİ-10 | **Tam:** 10 Eylül teslim (280), 20 Eylül fiyatı (300) → 280 TL/kg; teslim günü fiyat yoksa hesap yok, önceki güne bakılmaz | `FiyatBelirlemeKuraliTest`, `FisFiyatlandirmaTest.kabulOrnegi_gi10_…`, `fiyatYoksa_hicbirSeyYazilmaz` |
| Gİ-09 | 285,50 kabul; 0, −0,01, 285,505 reddedilir (HTTP 400, alanına); gün + sınıf başına tek fiyat | `FiyatControllerTest.gi09_…`, `FiyatGirisiTest` |
| Gİ-14 | **Tam (hesaplayıcı):** 20,50 × %2 → 0,41 TL, brüt üzerinden, tür başına bir kez; 28 Aralık %0,20 / 5 Ocak %0,30 → 200 / 300 TL | `ParaTest.yuzdesi_oranKadariniKurusaYuvarlar`, `KesintiHesaplayiciTest`, `AvansKesintiControllerTest.kabulOrnegi_gi14_…` |
| Gİ-13 | **Tam:** aynı tür çakışan aralık reddedilir (uç günler dahil, süresiz = sonsuz); "Bitir" sonra yeni oran | `KesintiParametresiGirisiTest`, `AvansKesintiControllerTest.kabulOrnegi_gi13_…` |
| Gİ-12 | Avans kaydedilir, açık avans toplamında görünür; tutar > 0, gelecek tarih yok. Mahsuptan sonra kalanı azalır | `AvansKaydiTest`, `UreticiOdemesiTest`, `AvansKesintiControllerTest.avans_…` |
| Gİ-15 | **Tam:** döküm her fişi, kesinti türünü, mahsup edilen avansı ayrı satırda verir; brüt − kesintiler − mahsuplar = net ödeme | `OdemeHesaplayiciTest.kabulOrnegi_gi15_…`, `OdemeControllerTest` |
| Gİ-16 | **Tam, uçtan uca:** 8.000 TL alacak; 6.000 (Mart) + 4.000 (Mayıs) avans → net 0, Mayıs'tan 2.000 açık; sonraki ödemede 2.000 düşülür | `OdemeHesaplayiciTest.kabulOrnegi_gi16_…`, `UreticiOdemesiTest.kabulOrnegi_gi16_…` |
| Gİ-17 | **Tam:** ödenen fiş ikinci ödemeye girmez (`ODENECEK_FIS_YOK`, 422); net 0'da da kayıt oluşur | `UreticiOdemesiTest.kabulOrnegi_gi17_…`, `OdemeControllerTest` |
| Gİ-19 | **Tam, uçtan uca:** stok 0 iken 1.055,555 kg'lık fiş analiz edilince stok 1.055,555 kg; giriş teslim gününe yazılır; fiş bir kez girer; kural ihlalinde girmez | `KaliteSiniflandirmaTest.kabulOrnegi_gi19_…`, `StokHesaplayiciTest`, `DepoControllerTest` |
| Gİ-21 | **Kısmen (VARSAYIM örnekleri):** üç rapor; dönem uç günleri dahil; dönem dışı kayıt girmez; kalitesi/fiyatı olmayan fiş toplama 0 olarak girmez; tür başına kesinti toplamı; ters dönem 422 | `RaporHesaplayicilariTest`, `RaporControllerTest` |
| GİO-01 | 0,10 + 0,20 = 0,30 (kayan nokta hatası yok) | `ParaTest.toplamaKayanNoktaHatasiYapmaz` |
| GİO-06 | `tr-TR` yerel ayarında aynı çıktı | `ParaTest`, `AgirlikTest`, `BirimFiyatTest` (`toString_…`) |
| GİO-07 | Yuvarlama kuralı tek sabitte; değiştirilince testler kırılıyor | J2/J3 kural bozma denemeleri (K20, K21) |

Yeni bir gereksinim kodlandığında satırı bu tabloya, testiyle birlikte eklenir.
