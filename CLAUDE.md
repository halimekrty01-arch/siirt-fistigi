# Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Bir alım firması/kooperatifin üreticilerden fıstık teslim alıp ödeme yaptığı
sistem: üretici kaydı, kantar tartımı, kalite sınıflandırması, günlük fiyat,
avans ve kesintiler, ödeme, depo stoku, raporlama.

Ders projesi; Brooks'un özsel zorluklarına göre değerlendirilir: Karmaşıklık
(gereksinim çıkarma), Uyum (sabit arayüz sözleşmesi ve dış kurallar),
Değişkenlik (Hafta 11'de habersiz değişiklik talebi), Görünmezlik (gizli kabul
testleri), Sorumluluk (Naur; sözlü savunmada kodu canlı değiştirip açıklamak).

## Çalışma kuralları

- Kullanıcıyla Türkçe konuş; hiç bilmeyen birine anlatır gibi adım adım anlat.
- Belirsiz noktada kendin varsayım yapma: önce sor ya da açıkça işaretle (K26):
  - **VARSAYIM (DOĞRULANMALI)** — geçici seçim yapıldı; kodda tek yerde durur,
    bir belirsizlik kaydına (Sxx) bağlanır.
  - **AÇIK** — geçici seçim yok; bu konuya dayanan kod yazılmaz.
- Kod yazarken her dosyanın ne işe yaradığını ve neden öyle tasarlandığını açıkla.
- Bir seferde tek bir adım yap, sonra kullanıcının onayını bekle.
- Kod yazmadan önce yapıyı açıkla ve onay al.
- Kararlar hafızada değil, bu repoda tutulur:
  - Yeni karar → `docs/KARARLAR.md` (numara, karar, gerekçe, tarih, Brooks
    zorluğu) ve aşağıdaki özet tablo.
  - Yeni belirsizlik → `docs/BELIRSIZLIK_KAYDI.md` (sonraki S numarası; tür,
    olası yorumlar, senaryo sorusu, durum, karar/kaynak).
  - Gereksinim belgeleri `docs/` altında tek kaynaktır; arayüz onları okur (K25).

## Karar özeti

Ayrıntı ve gerekçeler: [docs/KARARLAR.md](docs/KARARLAR.md)

| No | Karar |
|----|-------|
| K1 | C# + .NET (ASP.NET Core Web API). Para her yerde `decimal`; `double`/`float` yasak. |
| K2 | Kod isimleri Türkçe, Türkçe karakter yok (`Uretici`, `KantarFisi`, `GunlukFiyat`). |
| K3 | Arayüz sözleşmesi henüz yok; API katmanı ince, iş kuralları ondan bağımsız. |
| K4 | Proje kullanıcının bilgisayarında yerel klasörde. |
| K5 | Hesaplar C#'ta `decimal`; DB'de para kuruş cinsinden `long`/`INTEGER` (EF value converter). Yuvarlama tek yardımcı sınıfta — kural VARSAYIM (DOĞRULANMALI). |
| K6 | API testleri bellek içi SQLite (`DataSource=:memory:`), EF InMemory değil. |
| K7 | `DateTime.Now`/`UtcNow` yasak; `TimeProvider` enjekte edilir. |
| K8 | `global.json` SDK'yı .NET 10.0.x'e sabitler. |
| K9 | API uç noktalarında hesap/iş kararı yok; her iş kuralı bir Cekirdek testiyle doğrulanabilir. |
| K10 | Para tutarları Cekirdek'te `Para` (readonly record struct, içinde decimal); kuruş converter yalnızca `Para`'ya. Ağırlık, oran, birim fiyat `Para` değil — hassasiyetleri VARSAYIM (DOĞRULANMALI). |
| K11 | `git init` + `.gitignore` (bin/, obj/, *.db, .vs/). Her adım sonunda commit öner; commit'i kullanıcı onaylar, kendiliğinden commit yok. |
| K12 | İş akışları `Cekirdek/IsAkislari`; veri erişimi Cekirdek'teki `I...Kayitlari` arayüzleriyle, Veri uygular. Saf hesaplar ve kurallar (`...Hesaplayici`, `FiyatBelirlemeKurali`) G/Ç yapmaz. |
| K13 | `Agirlik` (kg, 3 ondalık → DB gram `long`), `Oran` (yüzde, 2 ondalık → DB ×100 `long`). Her tipin kendi katı converter'ı. |
| K14 | Kesinti türü/oranı koda yazılmaz; geçerlilik tarihli parametre kayıtlarından (oran, başlangıç, bitiş) okunur. |
| K15 | `BirimFiyat` (TL/kg, 2 ondalık → DB kuruş/kg `long`); `Agirlik × BirimFiyat → Para` ve yuvarlama tipin içinde. |
| K16 | Hesap zinciri: brüt kg → düşümler (`NetAgirlikHesaplayici`) → net kg × `BirimFiyat` → fiş tutarı → kesintiler (`KesintiHesaplayici`) → avans mahsubu → net ödeme. Düşüm ≠ kesinti. |
| K17 | Çözüm dosyası klasik `.sln` (`.slnx` değil). |
| K18 | Minimal API (controller yok). HTTPS yönlendirmesi kaldırıldı — VARSAYIM (DOĞRULANMALI), S2. |
| K19 | `Directory.Build.props`: net10.0, Nullable, ImplicitUsings, uyarılar = hata. `.csproj`'da bu ayarlar tekrarlanmaz. `.gitattributes`: LF (`.sln` CRLF). |
| K20 | `Para` ≤ 2 ondalık; giriş `Para.TL` (katı) / `Para.Yuvarla` (hesap sonucu, yuvarlamanın tek yeri); `decimal`'den otomatik dönüşüm yok; negatif serbest; `ToString` kültürden bağımsız. Değer tipleri `Cekirdek/Degerler/`. |
| K21 | `Agirlik` (≤3 ondalık, `Kg`/`Yuvarla`, negatif serbest), `Oran` (≤2 ondalık, 0–100, yalnız `Yuzde`), `BirimFiyat` (≤2 ondalık, >0, yalnız `TLKg`). Çarpımlar: `Agirlik.Yuzdesi(Oran)`, `Para.Yuzdesi(Oran)`, `Agirlik * BirimFiyat → Para`; yuvarlama dönüşümde bir kez. |
| K22–K23 | Önerildi, Adım 7 (`NetAgirlikHesaplayici`) ile birlikte bekliyor: `IsKuraliIhlali` + `IsKuraliKodu`; hesaplayıcılar `static`, girdi/sonuç `sealed record`. |
| K24 | Prototip arayüz: `src/SiirtFistik.Arayuz` (Razor Pages), yalnız Cekirdek'e bağlı, hesapları Cekirdek'ten alır, uydurma hesap yok, "TASLAK VERİ" bellekte. Api'ye dokunmaz. |
| K25 | Gereksinim belgelerinin tek kaynağı `docs/*.md`; arayüz okuyup gösterir, kopyalamaz. |
| K26 | Etiketler `VARSAYIM (DOĞRULANMALI)` / `AÇIK`. Belirsizlikler `docs/BELIRSIZLIK_KAYDI.md`'de, 6 türle; S-numaraları korunur. |

Bekleyen VARSAYIMlar ve koddaki tek yerleri: [docs/KARARLAR.md](docs/KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)

## Sözlük

| Terim | Anlamı |
|-------|--------|
| depo | Fıstığın saklandığı ambar (depo stoku). Yazılım anlamında **kullanılmaz**. |
| kayitlar | Veri erişimi. Arayüzler `I...Kayitlari` (örn. `IKantarFisiKayitlari`), `...Deposu` değil. |
| calisma birimi | `ICalismaBirimi`: bir iş akışındaki tüm değişiklikleri tek işlemde kaydeder. |
| fis | Kantar fişi: bir teslimatın tartım kaydı. |
| avans | Üreticiye teslimattan önce verilen, ödemeden mahsup edilen para. |
| mahsup | Avansın ödemeden düşülmesi. |
| dara | Çuval/kap ağırlığı; brüt kg'den düşülür. |
| dusum | **Ağırlıktan** (kg) düşülen: dara, nem, yabancı madde/fire. `Agirlik` üzerinde. |
| kesinti | **Paradan** (TL) düşülen: stopaj, borsa tescil vb. `Para` üzerinde. |
| fire | Üreticiden düşülen yabancı madde (taş, dal, boş kabuk) — VARSAYIM (DOĞRULANMALI), S17. Depoda oluşan kayıp **depo firesi** diye ayrı anılır. |

## Proje yapısı

Bağımlılık yönü: `Api → Veri → Cekirdek` (Cekirdek hiçbir projeyi tanımaz).

- `src/SiirtFistik.Cekirdek` — `Para`/`Agirlik`/`Oran`/`BirimFiyat`, iş kuralları, hesaplayıcılar, `IsAkislari/`, `I...Kayitlari` arayüzleri
- `src/SiirtFistik.Veri` — EF Core + SQLite, `I...Kayitlari` uygulamaları, tip converter'ları
- `src/SiirtFistik.Api` — uç noktalar ve DTO'lar (sözleşme katmanı, hesap yok)
- `tests/SiirtFistik.Cekirdek.Testler`, `tests/SiirtFistik.Api.Testler`

Komutlar (kökte): `dotnet build SiirtFistik.sln`, `dotnet test SiirtFistik.sln`

## Teknoloji

- .NET 10 SDK (global.json), C#, ASP.NET Core Web API
- SQLite + Entity Framework Core
- xUnit + WebApplicationFactory (Microsoft.AspNetCore.Mvc.Testing)
