# Veri Modeli — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Sistemin sakladığı kayıtlar ve alanları. Bu belge modellerin **tek
açıklamasıdır** (K25); kod iki yerde aynı adlarla durur:

- Java: `cekirdek/src/main/java/siirtfistik/cekirdek/model/` (`record`, iş mantığı yok)
- TypeScript: `arayuz/src/tipler.ts` (API yanıtlarının tipleri)

Bir alan eklenir ya da çıkarılırsa üçü birlikte değişir.

## Kurallar

1. **Değer tipleri kullanılır** (K10, K28): ağırlık `Agirlik`, para `Para`,
   oran `Oran`, birim fiyat `BirimFiyat`. Derleyici kg ile TL'nin karışmasını engeller.
2. **AÇIK alan modele girmez** (K26): bilinmeyen bir alan "şimdilik" eklenmez;
   aşağıdaki tablolarda "Bilerek eksik" sütununda S numarasıyla durur.
3. **Zorunlu alan boş olamaz:** her `record` null alanı reddeder; listeler
   değiştirilemez kopya olarak saklanır (`ModelTest`).
4. **Modeller hesap yapmaz** (K12, K32): düşüm, net, tutar, kesinti, mahsup
   hesaplayıcılarda üretilir; modeller sonucu taşır.
5. **JSON'da ondalıklar metindir:** `"1055.555"`, sayı değil. JavaScript
   sayıları `double` tuttuğu için (KS-01). VARSAYIM (DOĞRULANMALI) — S1.
6. **`id` teknik numaradır:** sistemin verdiği sıra numarası; üreticiyi iş
   anlamında neyin tanımladığı AÇIK (S3).

## İngilizce → Türkçe eşleme

| İstekteki ad | Model | Not |
|--------------|-------|-----|
| Producer | `Uretici` | |
| WeighingTicket | `KantarFisi` | |
| QualityGrade | `KaliteSinifi` + `KaliteAnalizi` | Sınıf parametre, analiz fişe bağlı (K36) |
| DailyPrice | `GunlukFiyat` + `FisFiyati` | Fiyat parametre, fiş tutarı ayrı kayıt (K37) |
| AdvanceDeduction | `Avans` + `KesintiParametresi` | İkiye ayrıldı: avans üreticiye verilen para, kesinti yasal oran; zincirde ayrı adımlar (K16, K32). |
| Payment | `Odeme` | İç tipler: `KesintiSatiri`, `AvansMahsubu` |
| WarehouseStock | `DepoGirisi` | Yalnızca giriş; stok = girişlerin toplamı. "Hareket" değil, çünkü çıkışlar AÇIK (S12). |
| UncertaintyLog | — | Model değil. Tek kaynak [BELIRSIZLIK_KAYDI.md](BELIRSIZLIK_KAYDI.md) (K25, K32). |

## Modeller

### `Uretici` — Gİ-01
| Alan | Tip | Açıklama |
|------|-----|----------|
| `id` | `long` | Teknik numara |
| `adSoyad` | `String` | Ad-soyad ya da ünvan |
| `kimlikNo` | `KimlikNo` | `TcKimlikNo` (11 hane, kontrol haneli) ya da `VergiNo` (10 hane); benzersiz — VARSAYIM (S3) |
| `kayitTuru` | `KayitTuru` | `URETICI` / `TUCCAR` / `ORTAK` — VARSAYIM (S3), hesaba etkisi yok |
| `telefon` | `Optional<Telefon>` | Cep, isteğe bağlı — VARSAYIM (S21) |
| `koyBolge` | `Optional<String>` | Serbest metin, isteğe bağlı |
| `iban` | `Optional<Iban>` | TR IBAN, mod-97, isteğe bağlı — VARSAYIM (S21) |

api dışarıya kimlik no ve IBAN'ı yalnız maskeli verir (`kimlikNoMaskeli`,
`ibanMaskeli`; K34).

**Bilerek eksik (AÇIK):** ortak bahçede ödemenin bölünmesi, kaydın silinmesi
(S3); adres, kimin tam veriyi göreceği, saklama süresi (S21).

### `KaliteSinifi` — Gİ-07
| Alan | Tip | Açıklama |
|------|-----|----------|
| `kod` | `String` | Sabit, Türkçe karaktersiz, ör. `ANA_CITLAK_1` |
| `ad` | `String` | Ekranda görünen, ör. "1. Sınıf Ana Çıtlak" |
| `aktif` | `boolean` | false: yeni analizde seçilemez, eskilerde görünür |

Parametre kaydıdır, koda yazılmaz (K36). **AÇIK (S6):** gerçek sınıf listesi,
ölçütleri, fiyat çarpanı, sınıfa özgü fire — çarpan ve fire bilerek alan
olarak eklenmedi. Örnek sınıflar TASLAK VERİ.

### `KaliteAnalizi` — Gİ-05, Gİ-07
Fiş başına en fazla bir analiz, tek sınıf (K36; bölme AÇIK, Gİ-08).

| Alan | Tip | Açıklama |
|------|-----|----------|
| `fisId` | `long` | Analiz edilen kantar fişi |
| `zaman` | `LocalDateTime` | Analizin girildiği an (sunucu saati) |
| `kaliteSinifiKodu` | `String` | Aktif bir `KaliteSinifi` |
| `nemOrani`, `yabanciMaddeOrani` | `Oran` | Yabancı maddeye boş kabuk ve çürük dahil — VARSAYIM (S17) |
| `nemDusumu`, `yabanciMaddeDusumu`, `net` | `Agirlik` | `NetAgirlikHesaplayici`; girilirken hesaplanıp saklanır — VARSAYIM (S4) |

### `KantarFisi` — Gİ-04, Gİ-06
Yalnızca kantarda bilinenler (K35). Nem, yabancı madde, kalite sınıfı ve kesin
net Kalite adımında ayrı kayıtta (M3).

| Alan | Tip | Açıklama |
|------|-----|----------|
| `id` | `long` | |
| `ureticiId` | `long` | Kayıtlı üretici olmalı |
| `tartimZamani` | `LocalDateTime` | Sunucu saatinden, Türkiye saati — VARSAYIM (S16) |
| `plakaVeyaPartiNo` | `Optional<String>` | Serbest metin — VARSAYIM (S25) |
| `brut`, `dara` | `Agirlik` | Dara toplam kg — VARSAYIM (S4) |
| `tartimNeti` | `Agirlik` | brüt − dara; kayıtta hesaplanıp saklanır |
| `durumGecmisi` | `List<DurumKaydi>` | (durum, zaman); boş olamaz; `durum()` = son kayıt — VARSAYIM (S24) |

`FisDurumu`: `TARTILDI`, `KALITE_BEKLIYOR`, `KALITE_BELIRLENDI` (K36), `FIYATLANDI`, `ODEMEYE_HAZIR`.
Her tartım ayrı fiştir — VARSAYIM (S15). "Ödendi mi?" fişte değil,
`Odeme.fisIdleri` içindedir (Gİ-17).
**Bilerek eksik (AÇIK):** iptal ve düzeltme (S24, S20).

### `GunlukFiyat` — Gİ-09
| Alan | Tip | Açıklama |
|------|-----|----------|
| `tarih` | `LocalDate` | Günde tek fiyat (S7); gün içi değişim AÇIK (S16) |
| `kaliteSinifiKodu` | `String` | Fiyat sınıfa bağlı — VARSAYIM (S6) |
| `birimFiyat` | `BirimFiyat` | |

Bir gün + sınıf için tek fiyat; girilen fiyat düzeltilemez — VARSAYIM (S16, S26).

### `FisFiyati` — Gİ-10, Gİ-11
Fişe uygulanan fiyat ve fiş tutarı (K37); fiş başına bir kayıt.

| Alan | Tip | Açıklama |
|------|-----|----------|
| `fisId` | `long` | Fiyatlandırılan kantar fişi |
| `zaman` | `LocalDateTime` | Fiyatlandırma anı (sunucu saati) |
| `fiyatTarihi` | `LocalDate` | Uygulanan fiyatın günü = teslim günü — VARSAYIM (S7) |
| `kaliteSinifiKodu` | `String` | Analizdeki sınıf |
| `net` | `Agirlik` | Analizdeki kesin net |
| `birimFiyat` | `BirimFiyat` | O gün o sınıfın fiyatı |
| `tutar` | `Para` | net × birim fiyat, kuruşa bir kez yuvarlanmış (Gİ-11); sonradan değişmez (S26) |

### `Avans` — Gİ-12
| Alan | Tip | Açıklama |
|------|-----|----------|
| `id`, `ureticiId` | `long` | |
| `verilisTarihi` | `LocalDate` | |
| `tutar` | `Para` | |

Mahsup edilen kısım burada değil, `Odeme.avansMahsuplari`'ndan çıkar.
Yalnızca nakit TL — VARSAYIM (S18, K38); ayni avans (tür, miktar) alanı yok.
Tutar &gt; 0, tarih bugünden sonra olamaz; düzeltme AÇIK (S27).

### `KesintiParametresi` — Gİ-13, K14
| Alan | Tip | Açıklama |
|------|-----|----------|
| `id` | `long` | |
| `tur` | `String` | Enum değil: türler AÇIK (S8) |
| `oran` | `Oran` | |
| `baslangic` | `LocalDate` | Dahil |
| `bitis` | `Optional<LocalDate>` | Dahil; boşsa süresiz — VARSAYIM (K14). Yalnızca süresizken bir kez verilebilir ("Bitir", K38) |

Aynı tür (büyük/küçük harf farkı yok sayılarak) için aralıklar çakışamaz (Gİ-13).

### `Odeme` — Gİ-15, Gİ-16, Gİ-17
| Alan | Tip | Açıklama |
|------|-----|----------|
| `id`, `ureticiId` | `long` | |
| `odemeTarihi` | `LocalDate` | |
| `fisIdleri` | `List<Long>` | Bu ödemenin kapattığı fişler |
| `odemeBrutu` | `Para` | Fiş tutarlarının toplamı |
| `kesintiler` | `List<KesintiSatiri>` | `tur`, `oran`, `tutar` |
| `avansMahsuplari` | `List<AvansMahsubu>` | `avansId`, `tutar` |
| `netOdeme` | `Para` | |

Ödeme değişmez (güncelleme, silme yok). Fişler ödenince "Ödemeye Hazır" olur.
Ödemenin tek durumu "hesaplandı" — VARSAYIM (S20, K39); API `durum` alanında
sabit "HESAPLANDI" verir, modelde alan yok.
**Bilerek eksik (AÇIK):** onay, "ödendi", iptal/düzeltme (S20, S28).

### `DepoGirisi` — Gİ-19
| Alan | Tip | Açıklama |
|------|-----|----------|
| `id`, `fisId` | `long` | |
| `tarih` | `LocalDate` | Teslim anı — VARSAYIM (S4) |
| `kaliteSinifiKodu` | `String` | |
| `miktar` | `Agirlik` | Fişin net ağırlığı |

Kalite analizi kaydedilince oluşur (K40): miktar = kesin net, tarih = fişin
teslim (tartım) günü — VARSAYIM. Fiş başına en fazla bir giriş; değişmez (S29).
Stok tek depoda, sınıfa göre ayrılır — VARSAYIM (S12).
**Bilerek eksik (AÇIK):** çıkışlar (satış), depo firesi (S12, S17).
