# Kara kutu doğrulama paketi

Sistemi **koda bakmadan, yalnızca davranışıyla** sınayan test paketi
([K50](../docs/KARARLAR.md#k50)). Ders döngüsündeki 4. adım: *"Doğrula: koda
bakmadan, davranışla kanıtla."* Not başlığı: **hatalı sürümleri yakalama
(%20) — "Testleriniz yanlış bir sistemi fark edebiliyor mu?"**

## Dört ilke

1. **Yalnızca HTTP.** Paket hiçbir Java sınıfını, veritabanını ya da kaynak
   dosyasını okumaz. Sunucunun adresi dışında hiçbir şey bilmez; Java, Python
   ya da başka bir dille yazılmış her sistem `docs/API_SOZLESMESI.md`'ye
   uyuyorsa sınanabilir.
2. **Belgelerden türetildi, koddan değil.** Her test bir belge maddesine
   dayanır: kabul kriterleri (`Gİ-xx`, `KABUL_KRITERLERI.md`), geçiş tablosu ve
   değişmezler (`§3`, `D1…D16`, `DURUM_VE_SOZLESMELER.md`), ortak kurallar
   (`§1`, `API_SOZLESMESI.md`). Test adı kaynağını söyler.
3. **Bağımsız kâhin.** Beklenen sayılar sistemden değil, `kahin.mjs`'ten
   gelir: kurallar belgelerden alınıp başka bir dilde, başka bir yöntemle
   (BigInt; gram, kuruş, baz puan) yeniden yazıldı. Kâhinin kendisi
   `00_kahin.test.mjs`'te kabul örnekleriyle sınanır — kâhin yanlışsa sistemle
   "anlaşması" bir şey kanıtlamaz (Hafta 10: test kâhini problemi).
4. **Kendi verisini kurar.** Örnek veriye (TASLAK) dayanmaz; her test kendi
   üreticisini (geçerli rastgele TC), fişini, avansını oluşturur. Sayılar mutlak
   değil, işlemden önce/sonra farkıyla karşılaştırılır. Kesinti oranları uzak
   bir gelecek yılında ve çalıştırmaya özgü tür adıyla girilir; bugünkü
   ödemeleri etkilemez.

## Çalıştırma

```powershell
.\mvnw.cmd install -DskipTests
```

```powershell
npm run dogrula
```

Bizim sunucuyu boş, geçici bir veritabanıyla 8099 portunda açar, paketi
çalıştırır, kapatır (`araclar/dogrula.mjs`). Başka bir sunucuya yöneltmek için:

```powershell
$env:HEDEF_ADRES = "http://localhost:8080"; npm run dogrula
```

Sunucuda yetki denetimi açıksa (ör. `npm run paketle` paketi; K54, S35)
paket bir kez giriş yapar: `$env:SIIRTFISTIK_KULLANICI` /
`$env:SIIRTFISTIK_PAROLA`, verilmezse örnek Yönetici hesabı.

> **Uyarı:** paket kayıt **yazar** (üretici, fiş, ödeme…). Yalnızca deneme
> veritabanı olan bir sunucuya yöneltin, gerçek veriye değil.

## Dosyalar

| Dosya | Kaynak belge | Ne sınar |
|---|---|---|
| `kahin.mjs` | KABUL_KRITERLERI Gİ-05, 11, 14, 16 | Bağımsız hesap: kesin net, fiş tutarı, kesinti, mahsup, ödeme zinciri |
| `istemci.mjs` | API_SOZLESMESI §1 | HTTP, hata biçimi denetimi, geçerli TC/IBAN üretimi, sunucunun "bugün"ü |
| `00_kahin.test.mjs` | KABUL_KRITERLERI kabul örnekleri | Kâhinin kendisi (sunucuya gitmez) |
| `01_sozlesme.test.mjs` | API_SOZLESMESI §1, K33, K34, K46 | Hata gövdesi, 400/404/422, sayı biçimi, maskeleme, işlem özeti |
| `02_uretici.test.mjs` | Gİ-01, Gİ-02, K47 | TC/VKN/IBAN/telefon kuralları, tekil kimlik, PUT anlamı |
| `03_kantar.test.mjs` | Gİ-04, Gİ-22, §4.3 | Brüt/dara sınırlarının iki yanı, aynı gün tartım, önizleme |
| `04_durum_makinesi.test.mjs` | DURUM_VE_SOZLESMELER §3 | B, C, D sütunlarının her hücresi; reddedilen olayda hiçbir şey değişmez |
| `05_kalite_fiyat.test.mjs` | Gİ-05…Gİ-11 | Düşümler (rastgele ölçümler kâhinle), net > 0, günlük fiyat, fiş tutarı, teslim günü fiyatı |
| `06_avans_kesinti.test.mjs` | Gİ-12…Gİ-14, D11, D14 | Avans kuralları, oran çakışması, bitirme, o günün oranı |
| `07_odeme.test.mjs` | Gİ-14…Gİ-17, K16 | Uçtan uca ödeme; avans en eskiden (numara sırası değil); net ≥ 0; ikinci ödeme |
| `08_depo_rapor.test.mjs` | Gİ-18…Gİ-21, K41 | Stok ve kantarda bekleyen; "yok" ≠ 0; günlük alım; kesinti özeti |
| `09_eszamanlilik.test.mjs` | §9, S32, D6, D9 | Aynı anda ödeme/analiz/tartım: tam biri ya da hepsi, hiç 5xx yok |
| `10_oturum.test.mjs` | §1 Oturum ve yetki, §2 Oturum, S35 | Giriş/çıkış, yanlış parola 401, çerez `HttpOnly` + `SameSite=Strict`, örnek hesaplar parola döndürmez; denetim açıksa rol 403 ve oturumsuz 401; kullanıcı yönetimi her zaman 401/403 (K55); İşlem Günlüğü süzgeci |

## Sınırları (bilerek)

- **Saat ileri alınamaz.** "Teslim 10 Eylül, işlem 11 Eylül" gibi gün değişimi
  kuralları burada yalnızca uzak gelecek tarihli oranlarla sınanır; gerçek gün
  geçişini Java tarafındaki `ZamanaBagliKabulTest` sınar (ayarlanabilir saat,
  K49). Sunucu `--siirtfistik.saat-baslangici=…` ile açılırsa paket o "bugün"ü
  kullanır (`sunucuBugunu`).
- **Gece yarısı.** Paket gün değişirken çalıştırılırsa bugüne bağlı testler
  şaşabilir.
- **İçeriden görülemeyen kurallar** (ör. kodda bir sabitin adı, veritabanı
  şeması) dışarıdan sınanamaz; ölçüm: `araclar/kural_bozma_taramasi.py dis-paket`
  (SAVUNMA_REHBERI §3).

## Ölçüm: bu paket hatalı sürümleri yakalıyor mu? (2026-12-20)

66 bilinçli bozma (kodda tek bir kural değiştirilir) jar'a derlendi, gerçek
sunucu açıldı, yalnızca bu paket çalıştı:

| | Sayı |
|---|---|
| İlk ölçüm (60 test) | dışarıdan görülebilen 48 bozmanın **42**'si |
| Yakalanmayan 6'ya test eklendikten sonra (64 test) | **48 / 48** |
| Dışarıdan görülemez (başka katman aynı kuralı korur) | 17 — iç Java testleri yakalar |
| Bilinçli testsiz (söz verilmemiş sıra, Hyrum) | 1 |

Eklenen 6 test: tam yarım gram (100,100 kg × %0,50), yalnız 10. hanesi yanlış
TC, kesinti toplamı tam %100 (= brüt kabul), dünün "kantarda bekleyen"i,
başka günde fişi olan üreticide "bugünkü tartım sayısı", kaydedilen ödemenin
sonradan okununca aynı olması.
