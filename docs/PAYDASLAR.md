# Paydaş Analizi — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Paydaş, sistemden **etkilenen** ya da sistemi **etkileyebilen** her kişi,
grup veya kurumdur. Paydaşları bilmek iki soruyu cevaplar: gereksinimleri
**kime** soracağız ve bir gereksinim çeliştiğinde **kimin** sözü geçer?
(Brooks: Karmaşıklık; Hafta 4.)

> **Kaynak durumu:** Firmanın gerçek organizasyonu (kaç kişi, hangi roller)
> henüz bilinmiyor. Aşağıdaki roller modül listesinden ve alandan çıkarıldı;
> rollerin varlığı ve sorumlulukları **VARSAYIM (DOĞRULANMALI)** — bkz. S22.

## Üç katman

Paydaşlar sisteme uzaklıklarına göre üç katmanda (soğan modeli) toplanır:

```
┌─────────────────────────────────────────────────────────┐
│ 3. Dış çevre: GİB / vergi dairesi, ticaret borsası,     │
│    KVKK Kurumu, banka                                   │
│  ┌───────────────────────────────────────────────────┐  │
│  │ 2. Etkilenenler ve sahipler: üretici, firma       │  │
│  │    yönetimi, müşteri temsilcisi                   │  │
│  │  ┌─────────────────────────────────────────────┐  │  │
│  │  │ 1. Doğrudan kullanıcılar: kantar görevlisi, │  │  │
│  │  │    kalite kontrolcü, muhasebe, depo         │  │  │
│  │  │    sorumlusu, sistem yöneticisi             │  │  │
│  │  └─────────────────────────────────────────────┘  │  │
│  └───────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

**Etki / ilgi** sütunu paydaşın gereksinimler üzerindeki gücünü (Etki) ve
sistemin sonucuyla ne kadar ilgilendiğini (İlgi) Yüksek / Orta / Düşük olarak
gösterir. Bu değerlendirme ekip önerisidir — VARSAYIM (DOĞRULANMALI).

---

## 1. Katman — Doğrudan kullanıcılar

Sistemi her gün eliyle kullananlar. Kullanılabilirlik (GİO-04) ve hız (GİO-02)
en çok bu katmanı ilgilendirir.

| Paydaş | Sistemdeki işi | Beklentisi | Etki / İlgi | İlgili gereksinimler | Ona sorulacak |
|--------|----------------|-----------|-------------|----------------------|---------------|
| **Kantar görevlisi** | Üreticiyi seçer, brüt ve darayı girer, fişi keser. | Kuyruk oluşmasın; az alan, hızlı fiş; yanlış girişte anında uyarı. | Orta / Yüksek | Gİ-03, Gİ-04, Gİ-06, GİO-02, GİO-04 | S4 (dara nasıl girilir), S5 (kantar adımı), S15 (aynı gün iki yük) |
| **Kalite kontrolcü** (numune alan) | Nem ve yabancı madde oranını ölçer, kalite sınıfını belirler. | Ölçümü fişe kolayca bağlamak; sınıf kurallarının net olması. | Orta / Orta | Gİ-05, Gİ-07, Gİ-08 | S4 (ölçüm ne zaman), S6 (sınıflar), S17 ("fire" ne demek) |
| **Muhasebe** | Günlük fiyatı girer, kesinti parametrelerini tutar, avans verir, ödemeyi hesaplar ve öder. | Kuruşu kuruşuna doğru hesap; ödemenin dökümü; yasal kesintilerin doğru oranı. | Yüksek / Yüksek | Gİ-09–Gİ-18, Gİ-21, GİO-01, GİO-03, GİO-08 | S7, S8, S9, S10, S11, S14, S16, S18, S20 |
| **Depo sorumlusu** | Teslim alınan fıstığın stoğunu izler. | Stok rakamının gerçek ambarla tutması. | Orta / Orta | Gİ-19, Gİ-20 | S12 (stok ayrımı, çıkışlar), S17 (depo firesi) |
| **Sistem yöneticisi** | Kullanıcı ve yetki tanımlar, yedek alır. | Yedekten geri dönebilmek; kimin neyi gördüğünü yönetmek. | Düşük / Orta | GİO-05, GİO-09 | S21 (kim neyi görür), S22 (roller) |

> Küçük bir kooperatifte bu rollerin birkaçını aynı kişi üstlenebilir (ör.
> kantar görevlisi kaliteyi de ölçer). Bu, ekran ve yetki tasarımını değiştirir
> — S22.

## 2. Katman — Etkilenenler ve sahipler

Sistemi kullanmasalar da sonucundan doğrudan etkilenen ya da sistem hakkında
karar verenler.

| Paydaş | Sistemle ilişkisi | Beklentisi | Etki / İlgi | İlgili gereksinimler | Ona sorulacak |
|--------|-------------------|-----------|-------------|----------------------|---------------|
| **Üretici** (fıstık getiren çiftçi) | Sistemi kullanmaz; fişini ve ödeme dökümünü alır, parasını alır. | Doğru tartım, adil düşüm, zamanında ve doğru ödeme; dökümü anlayabilmek; kişisel bilgilerinin korunması. | Düşük / Yüksek | Gİ-05, Gİ-10, Gİ-15, Gİ-16, GİO-01, GİO-03, GİO-08, GİO-09 | S3 (ortak bahçe, ödeme kime), S10 (avans fazlası), S21 (IBAN) |
| **Firma / kooperatif yönetimi** | Sistemin sahibi; fiyat politikasını ve kuralları belirler, raporları okur. | Güncel stok ve borç görünümü; yasal risk olmaması; kuralın yazılımcı çağırmadan değişebilmesi. | Yüksek / Yüksek | Gİ-13, Gİ-18, Gİ-21, GİO-07, KS-07 | S6 (sınıf fiyatı), S13 (raporlar), S20 (onay) |
| **Müşteri temsilcisi** (dersteki "müşteri"; Müşteri Saati'nde soruları cevaplayan) | Gereksinimlerin tek resmî kaynağı; gizli testleri ve Hafta 11 değişikliğini o belirler. | Sözleşmeye birebir uyum; belirsizliklerin sorulması, kafadan çözülmemesi. | Yüksek / Yüksek | Gİ-23, KS-03, KS-04, KS-05 | S1, S2 ve tüm AÇIK kayıtlar |

## 3. Katman — Dış çevre

Sistemle doğrudan konuşmayan ama kuralları sistemin dışından koyan kurumlar.
Bu katmandan gelen kurallar pazarlık konusu değildir (Brooks: **Uyum**) ve
zamanla değişir (Brooks: **Değişkenlik**) — bu yüzden oranlar koda yazılmaz (K14).

| Paydaş | Sisteme etkisi | Etki / İlgi | İlgili gereksinimler | İlgili kayıt |
|--------|----------------|-------------|----------------------|--------------|
| **Gelir İdaresi Başkanlığı / vergi dairesi** | Gelir vergisi stopajı oranı ve beyanı; tarım ürünü alımında düzenlenecek belge (müstahsil makbuzu). | Yüksek / Düşük | Gİ-13, Gİ-14, Gİ-21 | S8, S14, S23 |
| **Ticaret borsası** | Borsa tescil ücreti; alımın borsaya tescili. | Orta / Düşük | Gİ-13, Gİ-14 | S8, S14 |
| **KVKK Kurumu** (6698 sayılı Kanun) | Kişisel verinin işlenmesi, saklama süresi, aydınlatma yükümlülüğü. | Yüksek / Düşük | GİO-09, KS-07 | S21 |
| **Banka** | Ödemenin üreticinin IBAN'ına havalesi; havalenin gerçekleştiğinin bilgisi. | Düşük / Düşük | Gİ-18 | S20, S21 |

> Bu katmandaki kuralların **ayrıntısını** (oranlar, belge biçimleri) ekip
> uydurmaz; müşteri temsilcisi aracılığıyla öğrenilir. Örneğin stopaj oranı
> yazılımda bir parametre kaydıdır, değeri müşteriden gelir (Gİ-13).

---

## Çatışan beklentiler

Paydaşların istekleri her zaman uyuşmaz. Görünür tutulmaları, karar
gerektiğinde kime sorulacağını belli eder.

| Çatışma | Taraflar | Ne zaman çözülür? |
|---------|----------|-------------------|
| Kantar görevlisi **az alan** ister (GİO-04); muhasebe ve yönetim fişte **ayrıntılı ölçüm** ister (GİO-08). | Kantar görevlisi ↔ muhasebe | S4, S6 cevaplanınca: hangi ölçüm zorunlu? |
| Üretici **hızlı ödeme** ister (GİO-03); muhasebe **onaylı ödeme** ister (Gİ-18). | Üretici ↔ muhasebe / yönetim | S11, S20 cevaplanınca. |
| Muhasebe üreticinin **IBAN'ını** görmeli; KVKK **en az erişim** ister. | Muhasebe ↔ KVKK | S21 cevaplanınca: rol bazlı yetki. |
| Yönetim **fiyatı ödeme günü** belirlemek isteyebilir; üretici **teslim günü** fiyatını bekler. | Yönetim ↔ üretici | S7 cevaplanınca. |
