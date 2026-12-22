# Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

BMH-405 Yazılım Mühendisliği dönem projesi. Bir alım firmasının ya da
kooperatifin üreticiden fıstık teslim alıp ödeme yaptığı sistem. Kapsadığı
işler:

- üretici kaydı ve kantar tartımı,
- kalite sınıflandırması ve günlük fiyat,
- avans ve kesintiler, ödeme,
- depo stoku ve raporlar.

Bunlara ek olarak rollere göre giriş, kalıcı işlem günlüğü ve günlük yedek
vardır.

Hazırlayan: Halime Kurtay

![Uygulamanın Pano ekranı](rapor/gorseller/pano.jpg)

## Nereden başlamalı?

| Ne arıyorsunuz? | Nerede? |
|---|---|
| Basılı özet (34 sayfa: kapsam diyagramı, kabul kriterleri, ER, durum makinesi, C4, ADR, önemli kod parçaları, ekran görüntüleri) | [`rapor/Siirt_Fistigi_Proje_Raporu.pdf`](rapor/Siirt_Fistigi_Proje_Raporu.pdf) |
| Sunum (15 slayt) | [`rapor/Siirt_Fistigi_Slaytlar.pdf`](rapor/Siirt_Fistigi_Slaytlar.pdf), [PowerPoint](rapor/Siirt_Fistigi_Slaytlar.pptx) |
| Ara teslim (Hafta 9) kontrol listesi ve kanıtların yeri | [`docs/ARA_TESLIM.md`](docs/ARA_TESLIM.md) |
| Kararlar (K1–K58) ve mimari karar kayıtları (ADR-001…006) | [`docs/KARARLAR.md`](docs/KARARLAR.md) |
| Belirsizlik kaydı (S1–S37) | [`docs/BELIRSIZLIK_KAYDI.md`](docs/BELIRSIZLIK_KAYDI.md) |
| Kabul kriterleri (84; hepsinin testi var) | [`docs/KABUL_KRITERLERI.md`](docs/KABUL_KRITERLERI.md) |
| API sözleşmesi (48 uç nokta) ve makinece okunabilir hâli | [`docs/API_SOZLESMESI.md`](docs/API_SOZLESMESI.md), [`docs/openapi.json`](docs/openapi.json) |
| Sözlü savunma rehberi ve soru bankası | [`docs/SAVUNMA_REHBERI.md`](docs/SAVUNMA_REHBERI.md), [`docs/SAVUNMA_SORU_BANKASI.md`](docs/SAVUNMA_SORU_BANKASI.md) |

## Çalıştırma

**Java kurmadan (Windows):** `npm run paketle` ile üretilen
`dagitim/SiirtFistik-Windows.zip` dosyasını açın ve `SiirtFistik.exe`'yi
çalıştırın. Tarayıcıda http://localhost:8765 açılır. Örnek hesaplar giriş
ekranında listelenir; bu hesapların parolası kullanıcı adıyla aynıdır.
Ayrıntılar: [`docs/CALISTIRMA_VE_DAGITIM.md`](docs/CALISTIRMA_VE_DAGITIM.md).

**Geliştirme (Java 21 + Node.js):**

```powershell
npm install
npm run gelistir        # api :8080 + arayüz http://localhost:5173
```

## Doğrulama

```powershell
.\mvnw.cmd verify                 # tüm Java testleri (325 test metodu)
npm run test:arayuz               # arayüzün saf fonksiyon testleri
.\mvnw.cmd install -DskipTests
npm run dogrula                   # bağımsız kara kutu paketi (73 test, yalnız HTTP)
npm run rapor                     # proje raporunun PDF'ini yeniden üretir
npm run slayt                     # hocaya yansıtılan 15 slayt (PowerPoint → PDF)
```

## Yapı

```
arayuz  ──HTTP──▶  api  →  veri  →  cekirdek
(React)            (Spring Boot)  (SQLite)  (iş kuralları; hiçbir çatıyı tanımaz)
```

- `cekirdek/`: değer tipleri (`Para`, `Agirlik` …), kurallar, hesaplayıcılar
  ve iş akışları.
- `veri/`: SQLite ve açık SQL.
- `api/`: ince HTTP katmanı, oturum ve yetki.
- `arayuz/`: React + TypeScript + Tailwind; ekranda hesap yapılmaz.
- `dogrulama/`: koddan bağımsız kara kutu test paketi.
- `docs/`: gereksinimlerin tek kaynağı.
- `rapor/`: hocaya verilecek rapor.

Teknoloji: Java 21, Spring Boot 4.2, Maven Wrapper; SQLite; React 19,
TypeScript, Tailwind CSS 4, Vite.
