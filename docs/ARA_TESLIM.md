# Ara Teslim (Hafta 9) — tek sayfada

Bu sayfa ara teslimin **giriş kapısıdır**. Dersin kontrol listesindeki her
parça için cevabımızı ve kanıtın yerini gösterir. Hiçbir şeyi burada
yeniden anlatmaz; her satır asıl belgeye bağlanır (tek kaynak, [K25](KARARLAR.md#k25)).
Aynı içeriğin basılı özeti, uygulamadan ayrı **proje raporu**dur:
`rapor/Siirt_Fistigi_Proje_Raporu.pdf` ([K58](KARARLAR.md#k58)).

> Ders (Hafta 3): *"Ara teslimde (H9): kapsam diyagramı, kabul kriterleri,
> durum makineleri, karar kayıtları ve kara kutu doğrulama paketi."*
> Hafta 8 listesi buna **modül listesini** ekler; Hafta 9 kontrol listesi altı
> parçayı sayar.

İçindekiler:

1. [Kontrol listesi (Hafta 9, Ders 2)](#1-kontrol-listesi-hafta-9-ders-2)
2. [Haftalara göre: ders konusu → projedeki karşılığı](#2-haftalara-göre-ders-konusu--projedeki-karşılığı)
3. [Puanlama ve hazırlık](#3-puanlama-ve-hazırlık)
4. [Kendiniz doğrulayın: komutlar](#4-kendiniz-doğrulayın-komutlar)
5. [Bekleyenler (dürüst liste)](#5-bekleyenler-dürüst-liste)

---

## 1. Kontrol listesi (Hafta 9, Ders 2)

| Parça (hafta) | Dersin sorusu: "Kendinize sorun" | Cevabımız (ölçülmüş) | Nerede |
|---|---|---|---|
| **Kapsam diyagramı ve belirsizlik kaydı** (4–5) | Her dış varlık ve ok etiketli mi? Açık belirsizlikler "AÇIK" diye işaretli mi? | Evet. 13 dış varlık; her ok yönlü ve üzerinde ne aktığı yazılı; kesikli ok = sistem dışı ya da AÇIK. Diyagramın tablo hâli de var. 37 belirsizlik, 6 türle; **37'si de AÇIK** (müşteri cevabı gelmedi); geçici seçim yapılanlar ayrıca VARSAYIM (DOĞRULANMALI). Her kaydın senaryo sorusu ve "LLM'in sessiz varsayımı" satırı var. | [Kapsam ve Senaryolar §2](KAPSAM_VE_SENARYOLAR.md#2-kapsam-diyagramı) (çizim), [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md), [ilk üç soru](BELIRSIZLIK_KAYDI.md#müşteriye-ilk-üç-soru-önem-sırasıyla) |
| **Kabul kriterleri** (5) | Given-When-Then; somut değerler; sınır örnekleri; dışarıdan gözlenebilir mi? | 84 kriter, Verilen / Olduğunda / O zaman biçiminde, somut sayılarla; sınır tabloları sınırın iki yanını verir. **84'ünün 84'ü testli**; her kural en az bir kez yalnız HTTP'den sınanır. | [Kabul Kriterleri](KABUL_KRITERLERI.md) |
| **Durum makineleri ve sözleşmeler** (6) | Geçiş tablosundaki "?" hücreleri soruldu mu? Değişmezler yazıldı mı? | Fiş durum makinesi (çizim + 5 durum × 7 olay = 35 hücrelik tablo). **11 "?" hücresi** müşteri sorusuna bağlı (S24, S28, S20). 8 işlemin ön/son koşulu; **16 değişmez**, her birinin testi. Tip tasarımı ("geçersiz durum yazılamaz"). | [Durumlar ve Sözleşmeler](DURUM_VE_SOZLESMELER.md) §2 (çizim), §3 (tablo), §6 (sözleşmeler), §7 (değişmezler) |
| **Modül listesi ve C4 çizimleri** (7–9) | Her modülün gizlediği karar tek cümleyle yazılı mı? | Evet: her modülün yanında gizlediği karar ve "değişirse ne değişir" tablosu. C4 bağlam ve kapsayıcı düzeyi çizimli; bileşen düzeyi modül listesidir. | [Mimari](MIMARI.md) §2 (modüller), §3 (değişiklik etki tablosu), §5 (C4 çizimleri) |
| **Karar kayıtları** (9) | En az üç kayıt; seçenekler, gerekçe ve olumsuz sonuçlar var mı? | **6 ADR** (Nygard biçimi: bağlam, seçenekler, karar, olumsuz sonuçlar) ve 58 numaralı karar (K1–K58), her biri tarih, gerekçe ve Brooks zorluğuyla. Gerekçesi kayıtta olmayan bir red uydurulmadı. | [Kararlar → ADR](KARARLAR.md#mimari-karar-kayıtları-adr), [Kararlar](KARARLAR.md) |
| **Kara kutu doğrulama paketi** (5–6) | Testler arayüz sözleşmesi üzerinden, kabul kriterleri ve durum makinelerinden türetildi mi? | Evet. `dogrulama/`: Java'dan ve koddan bağımsız, **yalnız HTTP**, 73 test (11 dosya); her test adı kaynağını (Gİ / D / S numarası) söyler. **Her istek ve her hata kodu makinece okunabilir sözleşmeye (`docs/openapi.json`) karşı denetlenir.** Beklenen sayılar ayrı bir kâhinden gelir. Ölçüm: bilerek bozulmuş sürümlerin dışarıdan görülebilen **48'inin 48'ini** yakalar; ilk çalıştırmada sistemde **2 gerçek hata** buldu. | [Kabul Kriterleri](KABUL_KRITERLERI.md) (son bölüm), [API Sözleşmesi](API_SOZLESMESI.md) (+ "openapi.json indir"), [K50](KARARLAR.md#k50), [Savunma Rehberi §3](SAVUNMA_REHBERI.md) |

---

## 2. Haftalara göre: ders konusu → projedeki karşılığı

| Hafta | Konu | Projede | Nerede |
|---|---|---|---|
| 1 | Öz ve araz; dört özsel zorluk; LLM ile kod | Her karar bir Brooks zorluğuna bağlı; "kodu agent yazar, testleri de yazarsa varsayımı paylaşır" uyarısına karşı bağımsız paket | [Kararlar](KARARLAR.md) (Brooks sütunu), [K50](KARARLAR.md#k50) |
| 2 | Program bir teoridir (Naur); otobüs faktörü; Lehman | Kararlar konuşmada değil repoda; savunma rehberi ve soru bankası; yapay zekâya verilen istemlerin kaydı | [Savunma Rehberi](SAVUNMA_REHBERI.md), [Savunma Soru Bankası](SAVUNMA_SORU_BANKASI.md), [Prompt Kaydı](PROMPT_KAYDI.md) |
| 3 | Süreç; Royce; spiral; çevik | Riskli olan önce (para tipi, hesap zinciri), adım adım onaylı ilerleme; süreç anlatısı | [Soru Bankası → Soru 1](SAVUNMA_SORU_BANKASI.md#soru-1-süreç), [Prompt Kaydı §2](PROMPT_KAYDI.md#2-zaman-çizelgesi) |
| 4 | Gereksinim mühendisliği; paydaşlar; Kano, MoSCoW; 6 tür belirsizlik | 23 işlevsel, 9 işlevsel olmayan, 9 kısıt; 3 katman paydaş ve çatışmalar; Kano + MoSCoW; 37 belirsizlik | [Gereksinimler](GEREKSINIMLER.md), [Paydaşlar](PAYDASLAR.md), [Önceliklendirme](ONCELIKLENDIRME.md), [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md) |
| 5 | Sistem sınırı, kapsam diyagramı, kullanım senaryosu, kabul kriteri, kalite senaryosu | Kapsam diyagramı (çizim), 4 kullanım senaryosu, 7 kalite senaryosu, 84 kabul kriteri | [Kapsam ve Senaryolar](KAPSAM_VE_SENARYOLAR.md), [Kabul Kriterleri](KABUL_KRITERLERI.md) |
| 6 | Durum makinesi, geçiş tablosu, test türetme; ön/son koşul; değişmez; tip tasarımı | Fiş durum makinesi (çizim), 35 hücre, her `—` hücresinin olumsuz testi; 8 sözleşme; 16 değişmez; değer tipleri | [Durumlar ve Sözleşmeler](DURUM_VE_SOZLESMELER.md) |
| 7 | Modülerlik; bilgi gizleme; bağlaşım/uyum; derin modül | Modül + gizlediği karar; değişiklik etki tablosu; SOLID değerlendirmesi | [Mimari](MIMARI.md) §2–§4 |
| 8 | Mimari stiller; ISO 25010; ödünleşim | Modüler monolit, içi hexagonal (seçilmeyenler gerekçeli); kalite → karar → risk zincirleri; ödünleşim tablosu | [Mimari](MIMARI.md) §1, §6–§8, [K48](KARARLAR.md#k48) |
| 9 | ADR; C4; arayüz sözleşmesi (makinece okunabilir); Hyrum; tasarım kalıpları | 6 ADR; C4 çizimleri; API sözleşmesi + **OpenAPI** (`openapi.json`); söz verilen / yalnız görünen davranışlar; kalıp sözlüğü | [Kararlar → ADR](KARARLAR.md#mimari-karar-kayıtları-adr), [Mimari](MIMARI.md) §5, §9, §10, [API Sözleşmesi](API_SOZLESMESI.md) |

---

## 3. Puanlama ve hazırlık

Puanlama Hafta 3'te açıklandı. Her bileşenin sorusu ve onu karşılayan kanıt:

| Bileşen | Pay | Sorduğu soru | Hazırlık (ölçülmüş) |
|---|---|---|---|
| Gizli kabul testleri | %30 | Belirsizlikleri doğru sorularla giderdiniz mi? | Her belirsizliğin senaryo sorusu yazılı; cevap gelene kadar kural kodda **tek yerde** ([Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)). API her hatada aynı gövdeyi döner; sözleşme makinece okunabilir. |
| Değişiklik talebi | %15 | Yapınız değişime dayanıklı mı? | Ölçülmüş provalar: yeni kesinti türü **0 dosya**, yuvarlama **1 sabit**, fiyat günü kuralı **3 dosya** ([Savunma Rehberi §3](SAVUNMA_REHBERI.md)); [Mimari §3](MIMARI.md) etki tablosu. |
| Hatalı sürümleri yakalama | %20 | Testleriniz yanlış bir sistemi fark edebiliyor mu? | 66 bilinçli bozma: tüm testlerle **65 / 66** (1'i bilinçli, Hyrum); bağımsız HTTP paketiyle dışarıdan görülebilen **48 / 48**. Paket sistemde 2 gerçek hata buldu ([K50](KARARLAR.md#k50)). |
| Spesifikasyon ve karar kayıtları | %15 | Teorinin yazıya dökülebilen kısmı ne kadar iyi? | Bu sayfadaki her belge uygulamanın içinde, bağlantılı; ADR'ler; prompt kaydı. |
| Sözlü savunma | %20 | Teori sizde mi? | [Savunma Rehberi](SAVUNMA_REHBERI.md) (kural haritası, canlı değişiklik provaları, komut kartı), [Savunma Soru Bankası](SAVUNMA_SORU_BANKASI.md) (20 soru, örnek cevaplı). |

---

## 4. Kendiniz doğrulayın: komutlar

Proje kökünde (PowerShell). Hepsi Maven kurulu olmasa da çalışır.

| Ne | Komut | Beklenen |
|---|---|---|
| Uygulamayı aç (geliştirme) | `npm run gelistir` → http://localhost:5173 | Pano; "API çalışıyor" |
| Başka bilgisayarda göstermek için paket | `npm run paketle` → `dagitim/SiirtFistik-Windows.zip` | Zip'i açıp `SiirtFistik.exe`; Java gerekmez ([Çalıştırma ve Dağıtım](CALISTIRMA_VE_DAGITIM.md)) |
| Bütün Java testleri | `.\mvnw.cmd verify` | `BUILD SUCCESS` |
| Arayüz testleri | `npm run test:arayuz` | hepsi geçer |
| Bağımsız kara kutu paketi | `.\mvnw.cmd install -DskipTests` sonra `npm run dogrula` | 73 test, 0 başarısız (verinin durumuna göre 1 test atlanabilir); önce `openapi.json güncel` |
| Paketi başka bir sisteme yönelt | `$env:HEDEF_ADRES="http://…"; npm run dogrula` | o sistemin sözleşmeye uyup uymadığı |
| Makinece okunabilir sözleşmeyi yeniden üret | `npm run openapi` | `docs/openapi.json` |
| Hocaya verilecek PDF rapor | `npm run rapor` → `rapor/Siirt_Fistigi_Proje_Raporu.pdf` | 34 sayfa; ekler ve kod parçaları `docs/`'tan ve kaynak koddan okunur ([K58](KARARLAR.md#k58)) |
| Hatalı sürüm taraması | `python araclar/kural_bozma_taramasi.py` (tümü) / `kara-kutu` / `dis-paket` | 65 / 66; 48; 48 / 48 |

---

## 5. Bekleyenler (dürüst liste)

Ara teslimde **bilerek yapılmamış** ya da bizim elimizde olmayanlar:

- **Resmî arayüz sözleşmesi henüz verilmedi** ([K3](KARARLAR.md#k3),
  [S1](BELIRSIZLIK_KAYDI.md#s1)). `openapi.json` bizim API'mizin bugünkü
  hâlidir; resmî sözleşme gelince ikisi yan yana konup farklar listelenecek.
  Bağımsız paket o sözleşmeye `SOZLESME` ortam değişkeniyle yöneltilebilir.
- **Müşteri cevapları gelmedi:** 37 belirsizliğin 37'si AÇIK. Geçici seçimler
  VARSAYIM (DOĞRULANMALI) ve kodda tek yerde; cevap gelince yalnızca orası
  değişir.
- **Problem tanımı belgesinin kendisi** repoda yok; gereksinimler dersin
  sekiz konu başlığından ve slaytlardaki örnek belirsizliklerden çıkarıldı.
- **Hafta 11 değişiklik talebi** henüz gelmedi; hazırlık provaları ölçülmüş
  durumda.
- Kodun ve belgelerin yapay zekâ asistanıyla yazıldığı açıkça kayıtlı
  ([Prompt Kaydı](PROMPT_KAYDI.md)); ders kuralı "AI kullanımı serbest".
