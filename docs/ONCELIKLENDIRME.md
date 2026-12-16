# Önceliklendirme — Kano ve MoSCoW

Her gereksinim aynı değerde değildir. Önceliklendirme iki soruyu cevaplar:
**önce neyi yapalım** ve **zaman yetmezse neyi bırakalım?** İki yöntem
birlikte kullanılır, çünkü farklı şeyleri ölçerler:

- **Kano** — *müşteri gözünden*: bu özellik olmazsa ya da iyi olursa müşteri
  ne hisseder?
- **MoSCoW** — *proje gözünden*: bu sürümde bu özellik olmak zorunda mı?

> **Bu belgedeki tüm sınıflandırmalar ekip önerisidir — VARSAYIM
> (DOĞRULANMALI).** Önceliği müşteri belirler; Müşteri Saati'nde bu tablo
> müşteriyle birlikte gözden geçirilir. Gereksinim numaraları
> [GEREKSINIMLER.md](GEREKSINIMLER.md)'dedir.

## Yöntemler

### Kano kategorileri

| Kategori | Anlamı | Yoksa | Varsa | Fıstık örneği |
|----------|--------|-------|-------|---------------|
| **Temel** (must-be) | Müşterinin söylemeye gerek bile duymadığı beklenti | Büyük memnuniyetsizlik | Memnuniyet artmaz, "zaten olmalı" | Net ağırlığın doğru hesaplanması |
| **Performans** (one-dimensional) | Ne kadar iyiyse o kadar memnuniyet | Memnuniyetsizlik | Orantılı memnuniyet | Fişin kaç saniyede kesildiği |
| **Heyecan** (attractive) | Beklenmeyen artı değer | Fark edilmez | Büyük memnuniyet | Üreticiye fişin SMS ile gelmesi |
| **Kayıtsız** (indifferent) | Müşterinin fark etmediği nitelik | Fark edilmez | Fark edilmez | Kodun test edilebilirliği |

Kayıtsız bir nitelik değersiz demek değildir: müşteri görmez ama **proje**
için zorunlu olabilir (ör. Hafta 11 değişikliği için değiştirilebilirlik).
MoSCoW bu yüzden ayrıca uygulanır.

### MoSCoW kategorileri

| Kategori | Anlamı |
|----------|--------|
| **Must** | Bu sürümde olmazsa sistem amacına ulaşmaz ya da teslim kabul edilmez. |
| **Should** | Önemli ama olmadan da sistem çalışır; geçici bir yol bulunabilir. |
| **Could** | Zaman kalırsa yapılır. |
| **Won't (bu sürüm)** | Bilerek kapsam dışı; ileride değerlendirilebilir. |

### AÇIK gereksinimlerin önceliği

İki durum ayrılır:
- **İhtiyacın varlığı kesin, içeriği bilinmiyor** (ör. Gİ-01: üretici kaydı
  modül listesinde var ama alanları bilinmiyor) → öncelik verilir; içerik
  S kaydıyla sorulur.
- **İhtiyacın kendisi belirsiz** (ör. Gİ-08: teslimat sınıflara bölünür mü?)
  → öncelik **Sorulacak** olarak bırakılır; kafadan bir sınıf verilmez.

---

## 1. İşlevsel gereksinimler

| ID | Kısa ad | Kano | MoSCoW | Gerekçe |
|----|---------|------|--------|---------|
| Gİ-01 | Üretici oluşturma | Temel | Must | Fiş ve ödeme üreticisiz kesilemez. İçerik AÇIK (S3). |
| Gİ-02 | Üretici güncelleme | Temel | Must | Telefon ya da IBAN değişince ödeme yanlış yere gider. Silme/pasife alma AÇIK (S3). |
| Gİ-03 | Üretici arama | Performans | Should | Az üreticide liste yeter; sezonda yüzlerce üretici olunca kantarı hızlandırır. |
| Gİ-04 | Kantar fişi | Temel | Must | Sistemin girişi; her hesap buradan başlar. |
| Gİ-05 | Net ağırlık | Temel | Must | Üreticinin parası doğrudan buna bağlı. |
| Gİ-06 | Aynı gün çoklu teslimat | — | Sorulacak | Davranış bilinmiyor (S15). |
| Gİ-07 | Kalite sınıfı atama | Temel | Must | Modül listesinde var; fiyat sınıfa bağlı olabilir (S6). |
| Gİ-08 | Teslimatı sınıflara bölme | — | Sorulacak | İhtiyaç belirsiz (S6). |
| Gİ-09 | Günlük fiyat girişi | Temel | Must | Fiyatsız tutar hesaplanamaz. |
| Gİ-10 | Teslim günü fiyatı | Temel | Must | Hangi gün olduğu VARSAYIM (S7); bir kuralın olması zorunlu. |
| Gİ-11 | Fiş tutarı | Temel | Must | Ödemenin temeli. |
| Gİ-12 | Avans kaydı | Temel | Must | Modül listesinde var; mahsup avanssız yapılamaz. Ayni avans AÇIK (S18). |
| Gİ-13 | Parametreli kesinti oranı | Performans | Must | Müşteri için "yazılımcı çağırmadan oran değiştirmek" bir değer; proje için Hafta 11 değişikliğine hazırlık (KS-05). |
| Gİ-14 | Kesinti hesabı | Temel | Must | Yasal zorunluluk; yanlışsa firma cezalı olur. |
| Gİ-15 | Ödeme hesabı ve dökümü | Temel | Must | Sistemin asıl amacı. |
| Gİ-16 | Avans mahsubu | Temel | Must | Mahsup yapılmazsa üreticiye fazla para ödenir. |
| Gİ-17 | Çift ödeme engeli | Temel | Must | Aynı fişin iki kez ödenmesi doğrudan para kaybı. |
| Gİ-18 | Ödeme durumu ve onay | Performans | Should | Hesap + ödeme kaydı onaysız da çalışır; onay akışı kontrolü güçlendirir. Durumlar AÇIK (S20). |
| Gİ-19 | Stoka giriş | Temel | Must | Modül listesinde var; fişten otomatik oluşur. |
| Gİ-20 | Stok ayrımı ve çıkışlar | — | Sorulacak | Bu sistemde tutulup tutulmayacağı belirsiz (S12). |
| Gİ-21 | Raporlar | Performans | Should | En az üretici hesap dökümü beklenir; hangi raporlar AÇIK (S13). |
| Gİ-22 | Kural ihlalinde kayıt yok | Temel | Must | Yarım kayıt, yanlış ödeme demek. |
| Gİ-23 | Arayüz sözleşmesine uyum | Kayıtsız | Must | Müşterinin son kullanıcısı fark etmez; ders değerlendirmesi buna bağlı (KS-03). |

## 2. İşlevsel olmayan gereksinimler

| ID | Nitelik | Kano | MoSCoW | Gerekçe |
|----|---------|------|--------|---------|
| GİO-01 | Doğruluk (0 kuruş fark) | Temel | Must | Bir kuruş fark bile güveni yok eder; gizli testler büyük olasılıkla kuruş düzeyinde. |
| GİO-02 | Hız (≤ 2 sn, fiş ≤ 30 sn) | Performans | Should | Sezonda kuyruk maliyeti; tek kullanıcılı yerel sistemde zor bir hedef değil. |
| GİO-03 | Zamanında ödeme (N gün) | Performans | Sorulacak | N bilinmiyor; süre yazılımdan çok iş sürecine bağlı olabilir. |
| GİO-04 | Kullanılabilirlik | Performans | Should | Kantar görevlisinin işini kolaylaştırır; prototip ekranlarla (A5–A8) sınanır. |
| GİO-05 | Güvenilirlik | Temel | Must (tek işlemde kayıt) / Should (yedekleme) | Kaydın yarım kalmaması kodun işi (Must); yedekleme kurulumun işi (Should). |
| GİO-06 | Test edilebilirlik | Kayıtsız | Must | Müşteri görmez; gizli testler ve savunma için zorunlu. |
| GİO-07 | Değiştirilebilirlik | Kayıtsız | Must | Müşteri görmez; Hafta 11 değişiklik talebi için zorunlu. |
| GİO-08 | İzlenebilirlik | Performans | Should | Üretici itirazında (S20) fişin ayrıntısı gerekir; temel ölçümler Gİ-05 ile zaten saklanıyor. |
| GİO-09 | Gizlilik / yetki | Temel | Must | Yasal zorunluluk (KS-07); kapsamı AÇIK (S21). |

## 3. Heyecan adayları (gereksinim değil)

Kano'nun "heyecan" kategorisini görünür kılmak için ekibin aklına gelen,
**hiçbir kaynakta istenmemiş** özellikler. Gereksinim numarası almazlar;
müşteri isterse Gİ olarak eklenir.

| Aday | Kano | MoSCoW | Neden şimdi değil? |
|------|------|--------|--------------------|
| ADAY-1: Fiş ve ödeme dökümünün üreticiye SMS ile gönderilmesi | Heyecan | Won't (bu sürüm) | Dış servis, maliyet ve KVKK (S21) soruları doğurur. |
| ADAY-2: Kantar cihazından ağırlığın otomatik okunması | Heyecan | Won't (bu sürüm) | Cihaz ve bağlantı biçimi bilinmiyor; elle giriş yeterli. |
| ADAY-3: Üreticinin kendi hesabını görebileceği bir ekran | Heyecan | Won't (bu sürüm) | Kimlik doğrulama ve dış erişim kapsamı büyütür. |

## Özet

| MoSCoW | İşlevsel | İşlevsel olmayan | Toplam |
|--------|----------|------------------|--------|
| Must | 17 | 5 (GİO-05 dahil) | 22 |
| Should | 3 | 3 | 6 |
| Could | 0 | 0 | 0 |
| Sorulacak | 3 | 1 | 4 |
| Won't | — | — | 3 heyecan adayı |

**Okuma:** "Must" listesi uzun, çünkü 8 modülün çekirdeği (tartım → fiyat →
kesinti → ödeme → stok) birbirine zincirle bağlı: zincirin bir halkası eksikse
ödeme hesaplanamaz (K16). Bu yüzden geliştirme sırası da bu zinciri izler:
değer tipleri (bitti) → `NetAgirlikHesaplayici` (Adım 7) → fiyat → kesinti →
ödeme. "Sorulacak" dört kayıt, Müşteri Saati'nin ilk soruları olmalıdır.
