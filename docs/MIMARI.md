# Mimari — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

## Nasıl okunur?

Bu belge "sistem hangi parçalardan oluşuyor, parçalar neden böyle ayrıldı ve
bu ayrımın bedeli ne?" sorularını cevaplar (ders Hafta 7: modülerlik, Hafta 8:
mimari ve kalite, Hafta 9: kararlar ve ortak dil).

- Kararların kendisi ve gerekçeleri [KARARLAR.md](KARARLAR.md)'dedir; burada
  yalnızca numarayla anılır ([K12](KARARLAR.md#k12) gibi). En önemli kararların
  ADR biçimindeki özü: [Kararlar → Mimari karar kayıtları (ADR)](KARARLAR.md#mimari-karar-kayıtları-adr).
- Belirsizlikler [BELIRSIZLIK_KAYDI.md](BELIRSIZLIK_KAYDI.md)'dedir
  ([S9](BELIRSIZLIK_KAYDI.md#s9) gibi).
- Kod yolları kısaltılmıştır: `cekirdek/…` =
  `cekirdek/src/main/java/siirtfistik/cekirdek/…`. Sınıf adları kodla birebir
  aynıdır.
- Sayılar iki türlüdür: **ölçüldü** (değişiklik gerçekten yapılıp testler
  çalıştırıldı, [Savunma Rehberi → Değişiklik provaları](SAVUNMA_REHBERI.md#3-değişiklik-provaları))
  ya da **tahmin** (yapılmadı, kod okunarak sayıldı). Her sayının yanında hangisi
  olduğu yazar.
- Bu belgede ilk kez yazılan gerekçeler (mikroservis ve olay güdümlü yapının
  neden seçilmediği) sonradan [K48](KARARLAR.md#k48) olarak kayda geçirildi.

İçindekiler:

1. [Mimari stil](#1-mimari-stil)
2. [Modül listesi ve gizlediği karar](#2-modül-listesi-ve-gizlediği-karar)
3. [Değişiklik etki tablosu](#3-değişiklik-etki-tablosu)
4. [Bağlaşım, uyum, derin modül, SOLID](#4-bağlaşım-uyum-derin-modül-solid)
5. [C4 çizimleri](#5-c4-çizimleri)
6. [Kalite nitelikleri (ISO/IEC 25010)](#6-kalite-nitelikleri-isoiec-25010)
7. [Kalite senaryosu → karar → risk → yeni senaryo](#7-kalite-senaryosu--karar--risk--yeni-senaryo)
8. [Ödünleşim tablosu](#8-ödünleşim-tablosu)
9. [Tasarım kalıpları sözlüğü](#9-tasarım-kalıpları-sözlüğü)
10. [Hyrum yasası: söz verilen ve yalnızca görünen](#10-hyrum-yasası-söz-verilen-ve-yalnızca-görünen)

---

## 1. Mimari stil

**Projenizin mimari stili ne? Gerekçesi?** — Sistem bir **modüler monolittir**
(tek uygulama, içinde sınırları Maven'la çizilmiş modüller); iş kurallarını
taşıyan çekirdeğin içi **hexagonal (portlar ve bağdaştırıcılar)** biçimindedir,
çünkü en sık değişecek ve gizli testlerle ölçülecek şey iş kurallarıdır ve
bunların veritabanı ve HTTP olmadan, tek yerde test edilip değiştirilebilmesi
gerekir ([K9](KARARLAR.md#k9), [K12](KARARLAR.md#k12), GİO-06, GİO-07).

### 1.1 Hexagonal: merkez, portlar, bağdaştırıcılar

| Parça | Projede nerede | Ne yapar |
|---|---|---|
| **Merkez** (iş kuralları) | `cekirdek` modülü: `degerler/` (`Para`, `Agirlik` …), `hesaplayicilar/` (`NetAgirlikHesaplayici`, `OdemeHesaplayici` …), `kurallar/` (`FisDurumGecisi`, `FiyatBelirlemeKurali`, `IsKuraliIhlali`), `isakislari/` (`UreticiOdemesi`, `KantarTartimi` …), `model/` | Hesaplar, kuralları denetler, iş akışını yürütür. Spring'i, SQLite'ı, HTTP'yi tanımaz. |
| **Giden portlar** (merkezin dışarıdan istediği) | `cekirdek/…/kayitlar/`: 10 `I...Kayitlari` arayüzü (`IUreticiKayitlari`, `IKantarFisiKayitlari`, `IOdemeKayitlari` …) ve `ICalismaBirimi` (tek işlem); ayrıca `java.time.Clock` ([K7](KARARLAR.md#k7)) | "Bana kayıt ver / kaydet / bunları tek işlemde yap / saat kaç?" sorularının **biçimini** merkez belirler. |
| **Giden bağdaştırıcılar** | `veri/…/sqlite/`: 10 `Sqlite...Kayitlari` sınıfı, `SqliteCalismaBirimi` (Spring işlem yöneticisiyle), `SqliteVeritabani`; saat: `api/…/ortak/Yapilandirma.saat` (`Clock.system(Europe/Istanbul)`) | Portları SQLite ve açık SQL ile uygular ([K43](KARARLAR.md#k43)). |
| **Gelen bağdaştırıcılar** | `api/…`: modül başına `@RestController` (`UreticiController`, `KantarController`, `OdemeController` …), istek/yanıt DTO'ları, `ortak/MetinCevirici`, `ortak/HataYakalayici` | HTTP isteğini okur, iş akışını çağırır, sonucu JSON'a çevirir; iş kararı vermez ([K9](KARARLAR.md#k9), [K29](KARARLAR.md#k29)). |
| **Sahte bağdaştırıcılar** (yalnız testte) | `cekirdek/src/test/…/isakislari/`: `ListeKayitlari` (`UreticiKaydiTest`), `TekUretici` (`AvansKaydiTest`, `KantarTartimiTest`, `UreticiOdemesiTest`), `FisListesi`, `AnalizListesi`, `GirisListesi` (`KaliteSiniflandirmaTest`), `FiyatTestKayitlari` (beş iç sınıf), `IslemSayaci` (`ICalismaBirimi`); üretim kodunda `ICalismaBirimi.dogrudan()` | Aynı portları listeyle uygular; iş akışları veritabanı olmadan test edilir. |
| **Birleştirme noktası** | `api/…/ortak/Yapilandirma` | Hangi portun hangi bağdaştırıcıyla çalışacağı yalnızca burada seçilir. `api` modülünde `siirtfistik.veri` paketini içe aktaran tek dosya budur (grep ile ölçüldü). |

Port sözleşmesini bağdaştırıcıya dayatan test: `KayitlarSozlesmeTest` (veri
modülü). Bellekteki ilk uygulamalarla SQLite uygulamaları aynı testlerden
geçti; geçişte `cekirdek`'in iş kuralları hiç değişmedi ([K43](KARARLAR.md#k43)).

### 1.2 Modül düzeyinde katmanlı

Dışarıdan bakınca sistem katmanlıdır ve bağımlılık tek yönlüdür:

```
arayuz ──HTTP──▶ api ──▶ veri ──▶ cekirdek
                  └──────────────▶ cekirdek
```

- `cekirdek` hiçbir modülü ve hiçbir çatıyı tanımaz.
- Bu yön **Maven bağımlılık listeleriyle zorlanır**: `cekirdek/pom.xml`'de
  yalnızca `junit-jupiter` (test) vardır; `veri/pom.xml` → `siirtfistik-cekirdek`,
  `spring-jdbc`, `sqlite-jdbc`; `api/pom.xml` → `siirtfistik-cekirdek`,
  `siirtfistik-veri`, `spring-boot-starter-webmvc`. `cekirdek` içinden bir
  Spring ya da SQLite sınıfı içe aktarılırsa derleme durur.
- Dürüst not: `maven-enforcer-plugin` ([K27](KARARLAR.md#k27)) bağımlılık
  yönünü değil, yalnızca Java (≥ 21) ve Maven (≥ 3.9) sürümünü denetler.
  "`api`'de veri sınıflarını yalnızca `Yapilandirma` kullanır" kuralı ise bir
  alışkanlıktır; derleyici zorlamaz (bugün grep ile doğru).
- `arayuz` bir Maven modülü değildir ([K31](KARARLAR.md#k31)); api'ye yalnızca
  HTTP (`/api`) ile bağlanır.

### 1.3 Seçilmeyen: olay güdümlü mimari (ve mikroservis)

Olay güdümlü (event-driven) yapı seçilmedi ([K48](KARARLAR.md#k48)). Bugün "ödeme kaydedilince ne oluyor?" sorusunun cevabı tek
metotta, yukarıdan aşağı okunur (`UreticiOdemesi.kaydet`: oku → hesapla →
ödemeyi yaz → fişleri "Ödemeye Hazır"a geçir, hepsi `ICalismaBirimi.tekIslemde`
içinde). Depo girişi de kalite analiziyle **aynı adımda** yazılır
(`KaliteSiniflandirma`, [K40](KARARLAR.md#k40)), bir olayın ardından değil.
Olaylarla bu sıra birkaç dinleyiciye dağılırdı: akış koddan okunamaz hâle gelir
(**Görünmezlik**), "ya hepsi ya hiçbiri" kuralı (GİO-05) dağıtık bir soruna
dönüşür ve sözlü savunmada canlı değiştirmek zorlaşır (**Sorumluluk**).
Mikroservis için bkz. [8. Ödünleşim tablosu](#8-ödünleşim-tablosu).

---

## 2. Modül listesi ve gizlediği karar

Parnas'ın (1972) ölçütü: her modül **değişmesi muhtemel tek bir kararı** gizler;
modülü kullanan taraf o kararı bilmez. Değişmesi muhtemel kararların listesi
[Kararlar → Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)
tablosudur; aşağıdaki "Değişirse dokunulan yer" sütunu o tablonun "Kodda yeri"
sütunuyla aynıdır.

Bu tablo aynı zamanda C4 modelinin **bileşen düzeyidir** (bkz. bölüm 5).

| Modül / paket | Gizlediği karar (tek cümle) | Arayüzü | Değişirse dokunulan yer |
|---|---|---|---|
| `degerler/Para` | Paranın kaç ondalıkla tutulduğu, nasıl yuvarlandığı (`HALF_UP`, [S9](BELIRSIZLIK_KAYDI.md#s9)) ve veritabanında kuruşa nasıl çevrildiği. | `Para.tl`, `Para.yuvarla`, `Para.kurustan`/`kurus()`, `topla`, `cikar`, `yuzdesi`, `Para.hepsiniTopla` | `Para.YUVARLAMA_KURALI` (1 sabit; Prova 2, ölçüldü) |
| `degerler/Agirlik`, `Oran`, `BirimFiyat` | Ağırlığın (3), oranın (2), birim fiyatın (2) hassasiyeti, aralığı ve veritabanı tam sayı karşılığı (gram, baz puan, kuruş/kg) ([S5](BELIRSIZLIK_KAYDI.md#s5)). | `Agirlik.kg`/`yuvarla`/`gramdan`, `Oran.yuzde`/`bazPuandan`, `BirimFiyat.tlKg`/`kurusKgdan`, `birimFiyat.tutar(agirlik)` | Her tipin `ONDALIK_BASAMAK` sabiti; `Agirlik.YUVARLAMA_KURALI` |
| `degerler/KimlikNo` (`TcKimlikNo`, `VergiNo`), `Iban`, `Telefon` | Kimlik no, IBAN ve telefonun hangi dış kurala göre doğrulandığı (TC kontrol haneleri, mod-97, cep) ve maskeli hâlinin biçimi ([K34](KARARLAR.md#k34), [S21](BELIRSIZLIK_KAYDI.md#s21)). | `ayristir(metin)`, `maskeli()` | `KimlikNo.ayristir`, `Iban.ayristir`, `Telefon.ayristir` |
| `hesaplayicilar/NetAgirlikHesaplayici` | Düşüm formülü: nem ve yabancı madde aynı tabandan (brüt − dara), zincirleme değil, eşik yok ([S4](BELIRSIZLIK_KAYDI.md#s4)). | `hesapla(TartimOlcumu)`, `tartimNeti(brut, dara)` | Yalnızca bu sınıf |
| `kurallar/FiyatBelirlemeKurali` | Bir fişe hangi günün (teslim günü, [S7](BELIRSIZLIK_KAYDI.md#s7)) ve hangi sınıfın ([S6](BELIRSIZLIK_KAYDI.md#s6)) fiyatının uygulanacağı. | `fiyatGunu(fis)`, `sec(fis, analiz, fiyatlar)` | Bu sınıf + `FisFiyatlandirma` (hangi günün fiyatlarını okuduğu) + TASLAK VERİ (Prova 3, ölçüldü) |
| `hesaplayicilar/KesintiHesaplayici` | Kesintinin tabanı (ödeme brütü), seviyesi (tür başına bir kez) ve oran tarihi (ödeme günü) ([S8](BELIRSIZLIK_KAYDI.md#s8), [S14](BELIRSIZLIK_KAYDI.md#s14)). | `hesapla(brut, tarih, parametreler)`, `gecerliMi` | Yalnızca bu sınıf |
| `hesaplayicilar/OdemeHesaplayici` | Zincirin sırası (kesinti avanstan önce) ve avans mahsup sırası (en eski önce, aynı gün küçük no önce; net ≥ 0) ([S10](BELIRSIZLIK_KAYDI.md#s10)). | `hesapla(fisler, odemeTarihi, parametreler, avanslar)` → `OdemeDokumu` | Yalnızca bu sınıf (Prova 1, ölçüldü) |
| `kurallar/FisDurumGecisi` + `model/FisDurumu` | Fişin hangi durumdan hangisine geçebileceği ve her durumun iki iş sorusunun cevabı ([S24](BELIRSIZLIK_KAYDI.md#s24), [K44](KARARLAR.md#k44)). | `gecir(fis, hedef, zaman)`, `gecilebilecekler`, `kantardaBekliyor()`, `fiyatBekliyor()` | `FisDurumGecisi.GECISLER`, `FisDurumu` yapıcısı |
| `hesaplayicilar/StokHesaplayici` | Stokun nasıl sayıldığı: sınıfa göre, tarihe kadarki girişler, "kantarda bekleyen" ayrı; çıkış ve depo firesi yok ([S12](BELIRSIZLIK_KAYDI.md#s12), [S17](BELIRSIZLIK_KAYDI.md#s17)). | `hesapla(…)` → `StokDurumu` | Yalnızca bu sınıf (çıkış gelirse ayrıca yeni kayıt, bkz. bölüm 3) |
| Rapor hesaplayıcıları: `Donem`, `GunlukAlimHesaplayici`, `KesintiOzetiHesaplayici`, `UreticiDokumuHesaplayici` | Bir kaydın hangi güne göre döneme girdiği ve "yok" ile "0"ın ayrı tutulması ([S30](BELIRSIZLIK_KAYDI.md#s30), [K41](KARARLAR.md#k41)). | Her biri `hesapla(…)`; `Donem` (kayıt) | İlgili hesaplayıcı |
| `isakislari/` (`UreticiOdemesi`, `KaliteSiniflandirma`, `FisFiyatlandirma` …) | Bir işin adımlarının sırası, hangi kayıtların okunup yazıldığı ve hangilerinin tek işlemde olduğu ([K12](KARARLAR.md#k12), [K43](KARARLAR.md#k43)). | Örn. `UreticiOdemesi.onizle`/`kaydet`, `KaliteSiniflandirma.kaydet` | İlgili iş akışı (ör. ödeme kapsamı [S11](BELIRSIZLIK_KAYDI.md#s11): `UreticiOdemesi`) |
| `veri/…/sqlite/` | Saklama biçimi: SQLite, açık SQL, tam sayı sütunlar, alt tablolar, kimlik sayacı, liste sırası (`ORDER BY id`/`rowid`) ([K43](KARARLAR.md#k43)). | `cekirdek/…/kayitlar/` portları | `veri` modülü + `sema.sql`; bağlama `Yapilandirma` |
| `api/` | HTTP biçimi: adresler, JSON alan adları, sayıların metin olarak yazılması, maskeli çıktı, hata gövdesi `{kod, mesaj, alan}` ve durum kodları ([K33](KARARLAR.md#k33), [K46](KARARLAR.md#k46)). | [API Sözleşmesi](API_SOZLESMESI.md) | Controller ve DTO'lar; hata eşlemesi tek yerde `HataYakalayici`; metin okuma `MetinCevirici` |
| `arayuz/` | Gösterim: sayıların Türkçe biçimi (`bicim.ts`), sekmeler (`moduller.ts`), ekran düzeni; hiçbir hesap ([K32](KARARLAR.md#k32)). | Tarayıcı ekranları | `bicim.ts`, `sayfalar/…` |

---

## 3. Değişiklik etki tablosu

Parnas'ın sorusu: "Bu değişiklik kaç modüle dokunur?" İki ayrıştırma
karşılaştırılıyor:

- **A — adımlara göre ayrıştırma (varsayımsal, yazılmadı):** iş akışının her
  adımı bir modül: 1 Kantar, 2 Kalite, 3 Fiyatlandırma, 4 Kesinti, 5 Ödeme,
  6 Depo, 7 Rapor. Her adım kendi ekranını, kendi hesabını ve kendi SQL'ini
  içerir. A sütunundaki sayılar **tahmindir**; böyle bir kod yok.
- **B — bizim ayrıştırmamız (kararlara göre):** bölüm 2'deki modüller. Sayı =
  dokunulan bölüm-2 modülü (test ve belge hariç); dosyalar yanında yazılı.

| # | Değişiklik (ilgili kayıt) | A: adımlara göre (tahmin) | B: bizim ayrıştırmamız |
|---|---|---|---|
| 1 | Yuvarlama yöntemi değişir, ör. kuruş kesilsin ([S9](BELIRSIZLIK_KAYDI.md#s9)) | **4** — Fiyatlandırma, Kesinti, Ödeme, Rapor ayrı ayrı yuvarlar | **1** — `Para.YUVARLAMA_KURALI` tek sabit. **Ölçüldü** (Prova 2): 4 test güncellenir. |
| 2 | Yeni kesinti türü ya da oranı (Bağ-Kur %1,5) ([K14](KARARLAR.md#k14)) | **2** — Kesinti adımı (tür listesi) + Rapor (kesinti özeti) | **0** — kod yok, parametre kaydı girilir. **Ölçüldü** (Prova 4, `AvansKesintiControllerTest.kabulOrnegi_gi13_…`). Not: kazancın kaynağı ayrıştırma değil, parametre kararı (K14). |
| 3 | Kesinti avanstan sonra alınsın ([S10](BELIRSIZLIK_KAYDI.md#s10)) | **1** — Ödeme adımı | **1** — `OdemeHesaplayici.hesapla`. **Ölçüldü** (Prova 1): 2 test kırıldı. Eşit. |
| 4 | Fiyat teslim gününe değil fiyatlandırma gününe göre ([S7](BELIRSIZLIK_KAYDI.md#s7)) | **1** — Fiyatlandırma adımı | **3** — `FiyatBelirlemeKurali`, `FisFiyatlandirma`, `api/…/fiyat/TaslakFiyatlar`. **Ölçüldü** (Prova 3): cekirdek'te 7, API'de 37 test kırıldı. **B daha kötü** (aşağıya bakın). |
| 5 | Ağırlık hassasiyeti değişir ([S5](BELIRSIZLIK_KAYDI.md#s5)) | **4** — Kantar, Kalite, Depo, Rapor | **2** — `Agirlik.ONDALIK_BASAMAK` + `MetinCevirici.agirlik`'teki "en fazla 3 ondalık" mesaj metni (tahmin). 3'ten fazlaya çıkarsa gram sütunu yetmez, veri göçü de gerekir. |
| 6 | Veritabanı değişir (SQLite → sunucu veritabanı) ([K43](KARARLAR.md#k43)) | **7** — her adım kendi SQL'ini yazar | **2** — `veri` modülü (10 `Sqlite...Kayitlari`, `SqliteCalismaBirimi`, `SqliteVeritabani`, `sema.sql`) + bağlama (`Yapilandirma`); `cekirdek` 0. **Kanıt:** bellekten SQLite'a geçişte cekirdek kuralları değişmedi (K43). |
| 7 | Banka entegrasyonu: havale ve "ödendi" ([S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28), AÇIK) | **1** — Ödeme adımı | **4** (tahmin) — yeni giden port (`cekirdek`), yeni bağdaştırıcı, ödeme durumu (`Odeme` + iş akışı), `Yapilandirma`. **B daha kötü** (dosya sayısında); kazancı: banka olmadan sahte portla test. |
| 8 | Yeni rapor ([S13](BELIRSIZLIK_KAYDI.md#s13)) | **1** — Rapor adımı | **4** (tahmin) — yeni rapor hesaplayıcısı + sonuç kaydı, `RaporHazirlama`, `RaporController` (+ `API_SOZLESMESI.md` satırı; bekçi test ister), `RaporSayfasi.tsx`. **B daha kötü** (dosya sayısında); kazancı: rapor hesabı saf, testli, hesap tekrarı yok. |
| 9 | Fiş iptal edilebilsin ([S24](BELIRSIZLIK_KAYDI.md#s24), AÇIK) | **7** — her adım fişin durumunu kendisi denetler | **6+** — `FisDurumu` ve `FisDurumGecisi.GECISLER` (derleme ve `herDurumunGecisSatiriVar` zorlar; Prova 5, ölçüldü), ödenmiş fiş için `UreticiOdemesi`/`Odeme`, depo için yeni çıkış kaydı + `StokHesaplayici` + port + bağdaştırıcı + `sema.sql`, `api`, `arayuz` (`tipler.ts`, `FisDurumAkisi.tsx`). **İkisi de kötü.** |
| 10 | Resmî API sözleşmesi gelir, alan adları değişir ([K3](KARARLAR.md#k3), [S1](BELIRSIZLIK_KAYDI.md#s1)) | **7** — her adım kendi HTTP'sini yazar | **2** — `api` (DTO'lar, `HataYaniti`) + `arayuz` (`tipler.ts`, `api.ts`); `cekirdek` 0, `veri` 0. |
| | **Toplam (10 değişiklik)** | **35** | **25** |

**Dürüst okuma:**

- B, değişikliği **bir karara** bağlı olanlarda açıkça kazanır (satır 1, 2, 5,
  6, 10): karar tek modülde gizli.
- B, **yeni bir özellik eklemekte** (satır 7, 8) daha çok dosyaya dokunur:
  portlar ve katmanlar her yeni şey için birkaç küçük dosya ister. Bu bilerek
  ödenen bedeldir (bkz. bölüm 7, zincir 2).
- Satır 4'te B kaybeder: "hangi günün fiyatı" kuralı `FiyatBelirlemeKurali`'nde
  ama "hangi günün fiyatlarını oku" iş akışında; ayrıca TASLAK VERİ kurala bağlı.
- Satır 9 (fiş iptali) **kesişen** bir değişikliktir: fişin durumu ödemeyi,
  stoku, raporu ve ekranı birlikte etkiler. Hiçbir ayrıştırma her değişikliğe
  karşı en iyisi değildir; bizim kazancımız yalnızca iptalin **güvenle**
  eklenebilmesidir (yeni durum derleme ve bekçi testle yakalanır, K44).

---

## 4. Bağlaşım, uyum, derin modül, SOLID

### 4.1 Bağlaşım (coupling)

- **Gevşek:** `cekirdek` hiçbir şeye bağlı değil (bölüm 1.2). `api` veri
  sınıflarını yalnızca `Yapilandirma`'da görür. `arayuz` api'yi yalnızca HTTP
  ile görür. Hesaplayıcılar birbirini doğrudan çağırır ama tek yönde:
  `OdemeHesaplayici` → `KesintiHesaplayici` (tersi yok).
- **Bilinen sıkı nokta:** API'nin JSON biçimi ile `arayuz/src/tipler.ts` elle
  eşlenir; ikisini birlikte tutan bir test yok (bkz. bölüm 10).
- **Sahte bağdaştırıcıların bedeli:** bir porta metot eklemek, o portu uygulayan
  her test sahtesini de değiştirir. Ölçüm: K47'de `IUreticiKayitlari`'na metot
  eklenince `TekUretici` üç ayrı testte (`AvansKaydiTest`, `KantarTartimiTest`,
  `UreticiOdemesiTest`) birer satır değişti (commit `5f033da`).

### 4.2 Uyum (cohesion)

- **İşlevsel uyum yüksek:** her hesaplayıcı tek kuralı taşır; her değer tipi
  tek ölçüyü. `Para`, `Agirlik`, `Oran`, `BirimFiyat`'ın ondalık denetimleri
  **bilerek** ortak bir yardımcıya toplanmadı: "her dosya tek başına okunur,
  kurallar bağımsız değişebilir" ([K21](KARARLAR.md#k21)).
- **Dürüst not:** `cekirdek` paketleri **teknik role** göre ayrılmış
  (`degerler`, `hesaplayicilar`, `kurallar`, `isakislari`, `kayitlar`,
  `model`); `api` ise **özelliğe** göre (`odeme/`, `kantar/` …). Bu yüzden
  "ödeme" özelliği cekirdek'te dört pakete dağılır: `model/Odeme`,
  `kayitlar/IOdemeKayitlari`, `hesaplayicilar/OdemeHesaplayici`,
  `isakislari/UreticiOdemesi`.

### 4.3 Derin modül (Ousterhout)

Derin modül: **küçük arayüz, arkasında çok iş**.

1. **`OdemeHesaplayici.hesapla`** — tek public metot, dört girdi. Arkasında:
   fiş tutarlarının toplanması, `KesintiHesaplayici` çağrısı, avansların
   tarihe ve numaraya göre sıralanması, kısmi mahsup, net ödemenin 0'ın altına
   inmemesi, tek bir `OdemeDokumu` sonucu. Çağıran taraf mahsup sırasını
   bilmez.
2. **`UreticiOdemesi.kaydet(ureticiId)`** — tek girdi. Arkasında: üretici var
   mı, "Fiyatlandı" fişleri hangileri, fiş fiyatlarının okunması, bugünün
   tarihi (`Clock`), kesinti parametreleri, açık avanslar (`AvansDurumu`),
   hesap, ödemenin yazılması, fişlerin `FisDurumGecisi` ile ilerletilmesi —
   hepsi `ICalismaBirimi.tekIslemde` içinde. `OdemeController` bunların
   hiçbirini bilmez.
3. **`Para`** — birkaç metot (`tl`, `yuvarla`, `topla` …); arkasında ölçek
   sabitleme, yuvarlama kuralı, kuruş dönüşümü ve null reddi.

**Sığ ama bilerek sığ:** controller metotları çoğunlukla "oku → çağır →
çevir"dir (Ousterhout'un "geçiş metodu" uyarısı). Bu, K9'un istediği şeydir:
iş kararı HTTP katmanına sızmasın.

**"Ortak" / "yardımcı" sızıntısı önlendi mi?** `api/…/ortak/` paketinde yalnızca
HTTP'ye ve uygulamanın kurulmasına ait sınıflar var: `HataYakalayici`,
`HataYaniti`, `GecersizIstek`, `KayitBulunamadi` (hata → HTTP), `MetinCevirici`
(formdaki metni değer tipine çevirir; "bu bir iş kuralı değil, okuma işidir"),
`IslemOzeti`, `IslemGunlugu`, `IslemController` (işlem özeti), `Yapilandirma`
(birleştirme), `TaslakVeriKarari` (örnek veri yalnızca boş veritabanına).
İş kuralı yok. Projede `Util`, `Helper` ya da `Yardimci` adlı sınıf yok (dosya
adlarında arandı).

### 4.4 SOLID

| İlke | Projede nerede |
|---|---|
| **S** — Tek sorumluluk | Her hesaplayıcı tek kural (`NetAgirlikHesaplayici` düşüm, `KesintiHesaplayici` kesinti); controller yalnızca HTTP; hata eşlemesi tek sınıfta (`HataYakalayici`). |
| **O** — Değişime kapalı, genişlemeye açık | Yeni kesinti türü kod değiştirmeden eklenir ([K14](KARARLAR.md#k14)). Dürüst not: yeni fiş durumu `FisDurumu`'nu **değiştirir**; kapalılık değil, güvenlik sağlanır (derleme + bekçi test, [K44](KARARLAR.md#k44)). |
| **L** — Yerine geçebilme | Aynı `KayitlarSozlesmeTest` önce bellek, sonra SQLite uygulamalarında geçti ([K43](KARARLAR.md#k43)); `ICalismaBirimi`'nin üç uygulaması (`SqliteCalismaBirimi`, `ICalismaBirimi.dogrudan()`, test `IslemSayaci`) iş akışını değiştirmeden takılır. |
| **I** — Arayüz ayırma | Tek dev "veri erişimi" arayüzü yerine kayıt türü başına 10 küçük port; her iş akışı yalnızca ihtiyacı olanı alır (ör. `KantarTartimi`: `IKantarFisiKayitlari`, `IUreticiKayitlari`, `Clock`). |
| **D** — Bağımlılığı tersine çevirme | Portları `cekirdek` tanımlar, `veri` uygular; `cekirdek` `veri`'yi tanımaz. Bağlama yalnızca `Yapilandirma`'da ([K12](KARARLAR.md#k12)). |

---

## 5. C4 çizimleri

C4 modeli (Simon Brown) sistemi dört yakınlıkta çizer: **Bağlam → Kapsayıcı →
Bileşen → Kod**. Burada ilk ikisi çizildi; **bileşen düzeyi** bölüm 2'deki
modül tablosudur, **kod düzeyi** kodun kendisidir.

> **Kapsayıcı ≠ Docker.** C4'te "kapsayıcı" (container) ayrı çalışan ya da
> veri tutan bir parçadır: bir web uygulaması, bir API süreci, bir veritabanı
> dosyası. Projede Docker kullanılmıyor.

### 5.1 Bağlam düzeyi

Sistemin sınırı, onu kullanan kişiler ve dış sistemler. Rollerin varlığı
VARSAYIM (DOĞRULANMALI), [S22](BELIRSIZLIK_KAYDI.md#s22)
([Paydaşlar](PAYDASLAR.md)). Bu çizim kapsam diyagramıyla aynı sınırı çizer.

```mermaid
flowchart TB
    kantar(["Kantar görevlisi"])
    kalite(["Kalite kontrolcü"])
    muhasebe(["Muhasebe"])
    depo(["Depo sorumlusu"])
    yonetici(["Yönetici"])
    uretici(["Üretici<br/>(sistemi kullanmaz)"])
    sistem["Siirt Fıstığı Alım ve<br/>Üretici Ödeme Sistemi"]
    banka["Banka<br/>(AÇIK)"]
    gib["GİB / vergi dairesi"]
    borsa["Ticaret borsası"]

    kantar -- "üretici, brüt, dara" --> sistem
    kalite -- "nem, yabancı madde, sınıf" --> sistem
    muhasebe -- "günlük fiyat, avans, kesinti oranı, ödeme" --> sistem
    depo -- "stok sorgusu" --> sistem
    yonetici -- "kullanıcılar, yedek, işlem günlüğü" --> sistem
    sistem -- "fiş, ödeme dökümü (yazdırma)" --> uretici
    sistem -. "havale — bağlantı yok, AÇIK (S20, S28)" .-> banka
    gib -. "stopaj oranı — muhasebe elle girer" .-> muhasebe
    borsa -. "tescil oranı — muhasebe elle girer" .-> muhasebe
```

| Öğe | Tür | Sistemle ilişkisi | Kaynak |
|---|---|---|---|
| Kantar görevlisi | Kişi | Üreticiyi seçer, brüt ve darayı girer | Gİ-03 – Gİ-06, [K35](KARARLAR.md#k35) |
| Kalite kontrolcü | Kişi | Nem, yabancı madde, sınıf girer | [K36](KARARLAR.md#k36) |
| Muhasebe | Kişi | Fiyat, avans, kesinti oranı, ödeme | [K37](KARARLAR.md#k37) – [K39](KARARLAR.md#k39) |
| Depo sorumlusu | Kişi | Stoku izler (yalnızca okur) | [K40](KARARLAR.md#k40) |
| Yönetici | Kişi | Bütün işlemler; kullanıcı ekler, yedek indirir, İşlem Günlüğü'nü izler | [K54](KARARLAR.md#k54) – [K56](KARARLAR.md#k56), [S22](BELIRSIZLIK_KAYDI.md#s22) |
| Üretici | Kişi (dolaylı) | Sistemi kullanmaz; fişi ve dökümü alır | [K41](KARARLAR.md#k41), [S22](BELIRSIZLIK_KAYDI.md#s22) |
| Banka | Dış sistem | Bağlantı yok; havale ve "ödendi" AÇIK | [S20](BELIRSIZLIK_KAYDI.md#s20), [S28](BELIRSIZLIK_KAYDI.md#s28) |
| GİB, ticaret borsası | Dış kurum | Oranları belirler; sisteme otomatik bağlantı yok, oran parametre olarak girilir | [K14](KARARLAR.md#k14), [S8](BELIRSIZLIK_KAYDI.md#s8), [S23](BELIRSIZLIK_KAYDI.md#s23) |

### 5.2 Kapsayıcı düzeyi

```mermaid
flowchart LR
    kullanici(["Kullanıcılar"])
    subgraph tarayici["Tarayıcı"]
        react["Tek sayfalık arayüz<br/>React + TypeScript + Tailwind<br/>(Vite geliştirme sunucusu, 5173)"]
    end
    subgraph jvm["Tek JVM süreci (modüler monolit)"]
        api["Spring Boot API, 8080<br/>api + veri + cekirdek modülleri"]
    end
    db[("siirtfistik.db<br/>SQLite dosyası")]
    docs["docs/*.md<br/>(gereksinim belgeleri)"]
    banka["Banka (AÇIK)"]

    kullanici --> react
    react -- "JSON / HTTP, /api/…" --> api
    api -- "JDBC (sqlite-jdbc), açık SQL" --> db
    react -. "derleme anında okur (K42)" .-> docs
    api -. "bağlantı yok (S20, S28)" .-> banka
```

| Kapsayıcı | Teknoloji | Sorumluluğu | Konuştuğu | Kaynak |
|---|---|---|---|---|
| Tek sayfalık arayüz | React 19, TypeScript, Tailwind, Vite (geliştirmede 5173; `/api` istekleri 8080'e iletilir) | Ekranlar, veri girişi, gösterim; hesap yok | API (HTTP/JSON) | [K31](KARARLAR.md#k31), [K32](KARARLAR.md#k32) |
| Spring Boot API | Java 21, Spring Boot 4.2 (Spring MVC); `api`, `veri`, `cekirdek` modülleri **aynı süreçte** | İş kuralları, iş akışları, kayıt | SQLite dosyası (JDBC) | [K27](KARARLAR.md#k27), [K29](KARARLAR.md#k29) |
| SQLite dosyası | `siirtfistik.db` (proje kökü), WAL günlüğü, 5 sn meşgul bekleme (`SqliteVeritabani`) | Kalıcı kayıt; tam sayı sütunlar | — | [K43](KARARLAR.md#k43) |
| Gereksinim belgeleri | `docs/*.md` | Tek kaynak; arayüz derlemede okur | — | [K25](KARARLAR.md#k25), [K42](KARARLAR.md#k42) |
| Banka | — | AÇIK | — | [S20](BELIRSIZLIK_KAYDI.md#s20) |

İşlem Günlüğü ayrı bir kapsayıcı değildir: aynı SQLite dosyasında
(`islem_kaydi` tabloları) kalıcı tutulur ([K55](KARARLAR.md#k55)); yedekler
`yedekler/` klasöründe aynı biçimde birer `.db` dosyasıdır ([K56](KARARLAR.md#k56)).

---

## 6. Kalite nitelikleri (ISO/IEC 25010)

### 6.1 En önemli üç kalite niteliği ve neden

1. **İşlevsel uygunluk → işlevsel doğruluk** (GİO-01). Sistem üreticiye para
   öder; tek kuruşluk fark bile güveni bozar ve elle hesapla karşılaştırılır.
   Gizli kabul testleri büyük olasılıkla tutarları kuruşu kuruşuna denetler.
   Kararlar: `Para`, `BigDecimal`, kuruş `long`, tek yuvarlama yeri
   ([K1](KARARLAR.md#k1), [K5](KARARLAR.md#k5), [K20](KARARLAR.md#k20)).
2. **Bakım yapılabilirlik → değiştirilebilirlik ve test edilebilirlik**
   (GİO-06, GİO-07). Hafta 11'de habersiz bir değişiklik talebi gelecek
   (KS-05); sözlü savunmada kod canlı değiştirilecek (KS-09). Kararlar:
   portlar ve bağdaştırıcılar, saf hesaplayıcılar, varsayımların tek yerde
   durması ([K12](KARARLAR.md#k12), [K23](KARARLAR.md#k23)).
3. **Güvenlik → gizlilik** (GİO-09, KS-07). Sistem TC kimlik no ve IBAN tutar;
   KVKK yasal bir zorunluluktur ve yanlış kişiye açılan veri geri alınamaz.
   Kimlik ve IBAN dışarıya maskeli ([K34](KARARLAR.md#k34)); giriş, rol
   tabanlı yetki ve kalıcı İşlem Günlüğü var ([K54](KARARLAR.md#k54),
   [K55](KARARLAR.md#k55)); rol tablosu VARSAYIM (DOĞRULANMALI),
   [S22](BELIRSIZLIK_KAYDI.md#s22); saklama süresi AÇIK ([S21](BELIRSIZLIK_KAYDI.md#s21)).

Dördüncü aday **Uyumluluk → birlikte çalışabilirlik** idi: sistem verilecek
sabit sözleşmeye uymalı (KS-03). Sözleşme henüz yok ([K3](KARARLAR.md#k3));
bugün yapılabilen, API'yi belgelemek ve belgeyi testle kodla eşit tutmaktır
([K45](KARARLAR.md#k45)).

### 6.2 Her GİO satırının ISO 25010 karşılığı

| GİO | Nitelik (bizim adımız) | ISO/IEC 25010 ana nitelik → alt nitelik | Durum | Mimarideki karşılığı |
|---|---|---|---|---|
| GİO-01 | Doğruluk | İşlevsel uygunluk → işlevsel doğruluk | VARSAYIM (DOĞRULANMALI) | `Para` ve değer tipleri; `ParaTest.toplamaKayanNoktaHatasiYapmaz` |
| GİO-02 | Performans | Performans verimliliği → zaman davranışı | VARSAYIM (DOĞRULANMALI) | Tek süreç, süreç içi çağrılar; ölçüm yok (test yok) |
| GİO-03 | Zamanlılık | İşlevsel uygunluk → işlevsel tamlık (ödeme süresi bir iş kuralıdır; 25010'a tam oturmaz) | AÇIK | Kod yok (N bilinmiyor, [S11](BELIRSIZLIK_KAYDI.md#s11)) |
| GİO-04 | Kullanılabilirlik | Kullanılabilirlik → öğrenilebilirlik, işletilebilirlik | VARSAYIM (DOĞRULANMALI) | Arayüz: otomatik net önizlemesi, alan altında hata (`alan`) |
| GİO-05 | Güvenilirlik | Güvenilirlik → hata toleransı, kurtarılabilirlik | VARSAYIM (DOĞRULANMALI) | `ICalismaBirimi` tek işlem, SQLite dosyası; günlük otomatik yedek + anlık indirme, geri yükleme adımları ([K56](KARARLAR.md#k56)) |
| GİO-06 | Test edilebilirlik | Bakım yapılabilirlik → test edilebilirlik | Geçerli | `cekirdek` bağımsız; `Clock` enjekte; yerel ayardan bağımsız `toString` |
| GİO-07 | Değiştirilebilirlik | Bakım yapılabilirlik → değiştirilebilirlik | Geçerli | Varsayımlar tek yerde; kesinti oranları parametre |
| GİO-08 | İzlenebilirlik | Güvenlik → hesap verebilirlik (ayrıca işlevsel doğruluğu destekler) | VARSAYIM (DOĞRULANMALI) | `OdemeDokumu` her fişe ve avansa bağlı; `IslemOzeti`; kalıcı İşlem Günlüğü, kim yaptı ([K55](KARARLAR.md#k55), [S36](BELIRSIZLIK_KAYDI.md#s36)); düzeltmenin izi AÇIK ([S20](BELIRSIZLIK_KAYDI.md#s20)) |
| GİO-09 | Gizlilik / yetki | Güvenlik → gizlilik | AÇIK | Maskeleme (`UreticiYaniti`); giriş ve rol tablosu ([K54](KARARLAR.md#k54), VARSAYIM S22, S35); kim neyi görür AÇIK ([S21](BELIRSIZLIK_KAYDI.md#s21)) |

---

## 7. Kalite senaryosu → karar → risk → yeni senaryo

Her zincir dört adımdır: **1 · Kalite senaryosu** (ölçülebilir), **2 · Mimari
karar** (onu karşılamak için), **3 · Yeni risk** (kararın kendisinin getirdiği),
**4 · Yeni senaryo** (o riski ölçülebilir kılan). Mimari bir kez verilip biten
bir şey değildir; her karar yeni bir soru açar.

### Zincir 1 — Doğruluk (GİO-01)

1. **Kalite senaryosu:** Muhasebe, üç fişi fiyatlanmış bir üreticinin ödemesini
   kaydeder. Döküm satırlarının (fiş tutarları − kesintiler − mahsuplar) toplamı,
   kaydedilen net ödemeye **kuruşu kuruşuna** eşittir; elle hesapla fark 0 kuruş.
2. **Mimari karar:** Para `BigDecimal` içeren `Para` tipiyle, en fazla 2
   ondalık; yuvarlamanın tek kapısı `Para.yuvarla`; veritabanında kuruş
   `INTEGER` ([K5](KARARLAR.md#k5), [K20](KARARLAR.md#k20),
   [K43](KARARLAR.md#k43)). Fiş tutarı fiyatlandırmada bir kez yuvarlanır ve
   sabitlenir ([K37](KARARLAR.md#k37)).
3. **Yeni risk:** Yuvarlama **seviyesi** ([S9](BELIRSIZLIK_KAYDI.md#s9)). Biz her
   fişi ayrı yuvarlıyoruz; müşteri elle hesapta önce kg'ları toplayıp bir kez
   yuvarlıyorsa iki sonuç fiş sayısına bağlı olarak birkaç kuruş ayrışabilir.
   Kesintiler de tür başına bir kez yuvarlanır.
4. **Yeni senaryo:** "Aynı üreticinin aynı gün, aynı sınıf ve aynı fiyattan iki
   fişi var. Sistemin ödeme brütü ile 'kg'ları topla, fiyatla çarp, bir kez
   yuvarla' sonucu arasındaki fark ≤ fiş sayısı × 0,5 kuruştur ve bu fark
   müşteriye gösterilip onaylanmıştır." Bugünkü kanıt yalnızca iç tutarlılık:
   `OdemeHesaplayiciTest.kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit`.

### Zincir 2 — Değiştirilebilirlik (GİO-07)

1. **Kalite senaryosu:** Hafta 11'de "yuvarlama aşağı yapılsın" talebi gelir.
   Tek sabit değişir, ilgili testler güncellenir, `.\mvnw.cmd verify` geçer;
   iş bir saatten kısa sürer.
2. **Mimari karar:** Portlar ve bağdaştırıcılar; saf hesaplayıcılar; her
   VARSAYIM kodda tek yerde ([K12](KARARLAR.md#k12), [K23](KARARLAR.md#k23),
   [K26](KARARLAR.md#k26)). Ölçüm: Prova 2'de tek satır değişti.
3. **Yeni risk:** Soyutlamanın bedeli. Bir alan ya da sorgu eklemek birkaç
   yerde eşleme ister: model `record`'u, port, `Sqlite...Kayitlari`,
   `sema.sql`, DTO, `tipler.ts`, ve portu uygulayan her test sahtesi. Ölçüm:
   K47 (üretici güncelleme) 22 dosyaya dokundu; bunların üçü yalnızca test
   sahtesine eklenen birer satırdı.
4. **Yeni senaryo:** "Bir porta yeni metot eklenince değişen üretim dosyası
   sayısı ≤ 4 (port, bağdaştırıcı, iş akışı, `Yapilandirma`) ve yeni metot
   `KayitlarSozlesmeTest`'te SQLite üzerinde denetlenir." Test sahtelerinin
   kopyalanması (`TekUretici` üç testte ayrı ayrı yazılı) bu sayıyı büyütür;
   ortak bir test sahtesi düşünülebilir.

### Zincir 3 — Güvenilirlik (GİO-05)

1. **Kalite senaryosu:** Ödeme kaydedilirken fişleri "Ödemeye Hazır"a geçirme
   adımında hata olur. Veritabanında ne ödeme ne de yarım değişiklik kalır;
   aynı fiş iki ödemeye giremez.
2. **Mimari karar:** Tek SQLite dosyası; çok kayda yazan iş akışları
   `ICalismaBirimi.tekIslemde` içinde; `odeme_fisi.fis_id UNIQUE` ikinci
   savunma ([K43](KARARLAR.md#k43)). Kanıt:
   `KayitlarSozlesmeTest.sqlite_odemeYariYoldaHataVerirse_hicbirParcasiKalmaz`,
   `sqlite_ayniFisIkiOdemeyeGiremez`.
3. **Yeni risk:** Tek dosya, tek yazar. İki kantar bilgisayarı aynı anda yazarsa
   SQLite yazmaları sıraya koyar; `SqliteVeritabani` WAL günlüğü ve 5 saniye
   meşgul beklemesi kullanır, bağlantı havuzu yoktur. Dosya bozulursa yedek
   yoktur; GİO-05'teki "günlük yedek, ≤ 1 saatte geri yükleme" karşılanmıyor
   (K43: çok kullanıcılı kurulum ve yedekleme AÇIK).
4. **Yeni senaryo:** "İki kullanıcı aynı saniyede tartım kaydeder: iki fiş de
   kaydedilir ya da biri anlaşılır bir hata alıp yeniden dener; hiçbir kayıt
   kaybolmaz." ve "Veritabanı dosyası silinirse son günlük yedekten ≤ 1 saatte
   geri dönülür." İkisi de bugün test edilmiyor.

### Zincir 4 — Gizlilik (GİO-09, KS-07)

1. **Kalite senaryosu:** Üretici listesi istendiğinde hiçbir yanıtta tam TC
   kimlik no ya da tam IBAN bulunmaz.
2. **Mimari karar:** Değer tipleri maskeli hâli kendisi üretir
   (`KimlikNo.maskeli`, `Iban.maskeli`); API dışarıya yalnızca maskeli hâli
   verir (`UreticiYaniti`) ([K34](KARARLAR.md#k34)). Kanıt:
   `UreticiControllerTest.taslakUreticilerYuklenirVeMaskeliListelenir`.
3. **Yeni risk:** Maskeleme yetki değildir. API'de kimlik doğrulama yok; tam
   değerler `siirtfistik.db` dosyasında şifresiz durur; telefon maskelenmez.
   Ayrıca form, maskeli IBAN'ı geri dolduramaz (K47'de "IBAN `null` → değişmez,
   `""` → silinir" kuralı bu yüzden gerekti).
4. **Yeni senaryo:** "Kantar görevlisi rolüyle giriş yapan kullanıcı IBAN'ı
   hiçbir ekranda ve hiçbir API yanıtında göremez; muhasebe görür." Roller
   bilinmediği için AÇIK ([S21](BELIRSIZLIK_KAYDI.md#s21),
   [S22](BELIRSIZLIK_KAYDI.md#s22)).

---

## 8. Ödünleşim tablosu

Her hücre: **+** (iyi), **−** (kötü), **±** (duruma bağlı) ve tek kelimelik neden.

| Nitelik | Modüler monolit (seçilen) | Mikroservis |
|---|---|---|
| Performans | + süreç-içi | − ağ |
| Güvenilirlik (bir parça çökerse) | − hepsi-durur | ± kısmen-ayakta |
| Tutarlılık (ödeme + fiş durumu birlikte) | + tek-işlem | − dağıtık |
| Bakım yapılabilirlik | + tek-derleme | ± sürümleme |
| İşletim yükü | + tek-süreç | − çok-süreç |
| Geliştirme hızı (iki kişi) | + tek-depo | − altyapı |
| Ölçeklenebilirlik | − tek-dosya | + bağımsız |

**Hangi ödünleşimi bilerek kabul ediyoruz?** Tek bir JVM süreci ve tek bir
SQLite dosyası seçtik. Bu yüzden süreç çökerse bütün ekranlar durur ve sistem
çok kullanıcıya ölçeklenmez. Bunu kabul ediyoruz, çünkü ekip küçük, süre bir
dönem, sistem tek bir kooperatifin tek bilgisayarında çalışacak (K43,
VARSAYIM (DOĞRULANMALI)) ve gizli kabul testleri tek bir adresi çağırır
(KS-04). Karşılığında ödeme ve fiş durumu tek işlemde yazılır, tek komut
(`.\mvnw.cmd verify`) her şeyi derleyip test eder ve modül sınırları yine de
Maven'la korunur. Ölçek gerekirse önce `veri` bağdaştırıcısı sunucu
veritabanına çevrilir (bölüm 3, satır 6); `cekirdek` değişmez. Mikroservis
seçeneğinin KARARLAR'da kayıtlı bir reddi yoktur — bu paragraf
([K48](KARARLAR.md#k48)).

---

## 9. Tasarım kalıpları sözlüğü

Yalnızca kodda **gerçekten bulunan** kalıplar yazıldı.

| Kalıp | Grup | Hangi problemi çözer? | Projede nerede? |
|---|---|---|---|
| Bağdaştırıcı (Adapter) | Yapısal (GoF) | Uyumsuz bir arayüzü (JDBC/SQL) beklenen arayüze (port) uydurur. | `veri/…/sqlite/Sqlite...Kayitlari` → `I...Kayitlari`; `SqliteCalismaBirimi` → `ICalismaBirimi` (Spring `TransactionTemplate`) |
| Cephe (Facade) | Yapısal (GoF) | Birçok parçayı tek, basit bir giriş arkasına saklar. | İş akışları: `UreticiOdemesi` (`onizle`, `kaydet`) beş kayıt portuna, `ICalismaBirimi`'ne, `Clock`'a, `AvansDurumu`'na ve `OdemeHesaplayici`'ya tek kapı; `RaporHazirlama` üç rapor hesaplayıcısına. Controller'lar cephe değil, ince bağdaştırıcıdır. |
| Durum makinesi — **tablo güdümlü** | Davranışsal (GoF Durum'un yerine) | Bir nesnenin hangi durumdan hangisine geçebileceğini tek yerde tutar. | `FisDurumu` (enum) + `FisDurumGecisi.GECISLER` (geçiş tablosu). **Dürüst not:** GoF "Durum" kalıbı (her durum için ayrı sınıf, davranış durumun içinde) **değildir**; durumların davranışı yok, yalnızca iki iş sorusu var, bu yüzden tablo yeterli ([K44](KARARLAR.md#k44)). |
| Değer nesnesi (Value Object) | Alan güdümlü tasarım (Fowler, Evans) | Kimliği olmayan, değeriyle eşit, değişmez küçük tipler; birim karışmasını derlemede engeller. | `Para`, `Agirlik`, `Oran`, `BirimFiyat`, `KimlikNo`, `Iban`, `Telefon` ([K20](KARARLAR.md#k20), [K28](KARARLAR.md#k28)) |
| Depo (Repository) | Kurumsal uygulama (Fowler) | Kayıtlara bir koleksiyon gibi erişim; saklama biçimini gizler. | `cekirdek/…/kayitlar/I...Kayitlari`. Alan dilinde "depo" fıstık ambarı olduğu için ad `...Kayitlari` ([K12](KARARLAR.md#k12)). |
| Birim iş (Unit of Work) | Kurumsal uygulama (Fowler) | Bir işin bütün yazmalarını tek işlemde toplar. | `ICalismaBirimi.tekIslemde`. **Dürüst not:** Fowler'ın birim işi değişiklikleri kendisi izler; bizimki yalnızca işlem sınırını çizer. |
| Statik fabrika metodu | Yaratımsal (Bloch, *Effective Java*) | Nesneyi yapıcı yerine adlı, denetimli bir kapıdan üretir. | `Para.tl`/`yuvarla`/`kurustan`, `Agirlik.kg`, `KimlikNo.ayristir` (uzunluğa göre `TcKimlikNo` ya da `VergiNo` döner). GoF Fabrika Metodu / Soyut Fabrika değildir. |
| Veri aktarım nesnesi (DTO) | Kurumsal uygulama (Fowler) | HTTP biçimini alan modelinden ayırır. | `api/…/*Istegi`, `*Yaniti`, `*Yanitlari` |

**Kullanılmayanlar ve nedeni** — tek kuralı olan yerde kalıp gereksiz
karmaşıklıktır:

| Kalıp | Neden yok |
|---|---|
| Strateji (Strategy) | Her kuralın bugün tek bir hâli var (ör. `FiyatBelirlemeKurali`); kural değişirse yerinde değişir. Aynı anda birden çok kural geçerli olursa (ör. üreticiye göre farklı fiyat günü) düşünülür. |
| Gözlemci (Observer) | Olay yayını yok; adımlar sırayla tek metotta (bölüm 1.3). |
| Komut (Command) | Geri alma, kuyruk ya da ertelenmiş iş yok; iptal/düzeltme AÇIK ([S24](BELIRSIZLIK_KAYDI.md#s24)). |
| Dekoratör (Decorator) | Bir nesneye çalışırken davranış ekleme ihtiyacı yok. |
| Fabrika Metodu / Soyut Fabrika (GoF) | Nesne aileleri yok; bağlama tek yerde (`Yapilandirma`), Spring yapar. |

---

## 10. Hyrum yasası: söz verilen ve yalnızca görünen

Hyrum yasası: "Yeterince kullanıcı varsa, söz verdiğiniz değil, **gözlenebilen
her davranışınıza** birileri bağlanır." Gizli kabul testleri API'nin
kullanıcısıdır; söz vermediğimiz bir davranışa bağlanabilirler.

### 10.1 Söz verilen (yazılı ve testle korunan)

| Davranış | Nerede yazılı | Testle korunuyor mu? |
|---|---|---|
| Uç nokta listesi (yöntem + adres) | [API Sözleşmesi](API_SOZLESMESI.md) Bölüm 2 | Evet: `ApiSozlesmesiTest.herUcNoktaBelgede_belgedekiHerUcNoktaKodda` |
| Hata kodları, HTTP durumu (422), `alan` değeri | Bölüm 4 | Evet: `ApiSozlesmesiTest.herHataKoduBelgede_alanVeDurumKodlaAyni` |
| Hata gövdesi `{kod, mesaj, alan}`, 400/404 biçimi | Bölüm 1 | Evet: `HataYanitlariTest` |
| Sayıların metin ve nokta ayırıcıyla yazılması | Bölüm 1 | Kısmen: controller testleri örnek değerleri denetler |
| Maskeleme biçimi (`"100******46"`, `"TR46 **** 1001"`) | Bölüm 1 | Evet: `UreticiControllerTest` |
| Yanıt alan adları | Bölüm 3 | **Hayır**: bekçi test alan adlarını karşılaştırmaz; yalnızca controller testlerinin kullandığı alanlar dolaylı korunur |

### 10.2 Yalnızca görünen (söz verilmemiş)

| Gözlenebilen davranış | Bugün ne oluyor (kod) | Belge ne diyor | Bir test sabitliyor mu? |
|---|---|---|---|
| **Liste sırası** | SQL `ORDER BY id` ya da `rowid` (`veri/…/sqlite/`), controller'da `.reversed()`. "En yeni" = **en büyük numara**, tarih değil: geçmiş tarihli girilen avans listenin başına gelir. | Yalnızca `kantar-fisleri` ve `depo/girisler` için "en yeni başta"; `durumGecmisi` "en eski başta". Diğer listeler için yalnızca controller yorumu. | `KantarControllerTest` (`$[0].id` = 8, "en yeni başta"); port düzeyinde `KayitlarSozlesmeTest` (`…_sirali`, `…eklenmeSirasi`). Diğerleri hayır. |
| `/api/avanslar` sırası süzgece göre **ters döner** | Süzgeçsiz: en yeni başta; `?ureticiId=` ile: veriliş tarihine göre **en eski** başta (`AvansController.liste`) | Yazılı değil | Hayır |
| `/api/ureticiler` sırası | Eklenme sırası (en eski başta), diğer listelerin tersi | Yazılı değil | Dolaylı (`$[0]` ilk TASLAK üretici) |
| Hata **mesajı** metni | Türkçe cümle | Yazılı değil; [K22](KARARLAR.md#k22): "sabit kod, gizli testlerin ve arayüzün mesaj metnine bağlanmasını önler" | Hayır. Ama bir **açıklama** metni sabit: `OdemeControllerTest` `bekleyen-fisler`'deki `neden` cümlesini birebir denetler. |
| Boş alan: `null` mu, alan hiç yok mu? | Jackson varsayılanı: alan `null` olarak yazılır (`api/src/main/resources`'ta ayar yok); ör. `KesintiParametresiYaniti.bitis` | `bitis` için "yok/`null`" — ikisi birden | Hayır; `FiyatControllerTest`'teki `doesNotExist()` `null` ile "alan yok"u ayırt etmez |
| Kayıt numaraları ardışık | `kimlik_sayaci` tablosu (K43) | Yazılı değil | Dolaylı (testler belirli numaraları bekler, ör. `kayitId` = 6) |
| Yanıt süresi | Ölçülmedi | GİO-02 (≤ 2 sn), VARSAYIM (DOĞRULANMALI) | Hayır |
| JSON'daki alan sırası | `record` bileşen sırası | Yazılı değil | Hayır |
| Var olmayan adres | Spring'in gövdesiz 404'ü | Bölüm 5'te "bilerek bırakılan" | Hayır |

**Ölçüm (kural bozma taraması, 2026-12-19):** "fiş listesi en eski başta"
bozması `KantarControllerTest`'i kırıyor (söz verilmiş); "ödeme listesi en
eski başta" bozması hiçbir testi kırmıyor (söz verilmemiş). İkincisi bilinçli
olarak testsiz bırakıldı ve araçta `BILINCLI` diye işaretli
([Savunma Rehberi §3](SAVUNMA_REHBERI.md)).

### 10.3 Öneri (bu belge yalnızca kayda geçirir; API Sözleşmesi değiştirilmedi)

1. **Liste sırası için karar verilmeli** ve [API Sözleşmesi](API_SOZLESMESI.md)
   Bölüm 1'e tek cümleyle yazılmalı. İki seçenek:
   (a) "Bütün listeler en yeni kayıt başta (numaraya göre); süzgeç sırayı
   değiştirmez" — o zaman `/api/avanslar?ureticiId=` farkı giderilir;
   (b) "Liste sırası söz verilmez; istemci kendisi sıralar" — o zaman
   `KantarControllerTest`'teki sıra beklentisi bir sözleşme değil, bir gözlem
   olarak işaretlenir.
2. **Mesaj metni söz verilmez** cümlesi Bölüm 1'e eklenmeli; testler metin
   yerine `kod`'a bakmalı (`OdemeControllerTest`'teki `neden` denetimi bu
   açıdan gözden geçirilmeli).
3. **Boş alan kuralı** tek cümleyle yazılmalı ("değeri olmayan alan `null`
   gelir"); `KesintiParametresiYaniti` satırındaki "yok/`null`" ikiliği
   kaldırılmalı.
4. Bekçi test (`ApiSozlesmesiTest`) ileride **yanıt alan adlarını** da Bölüm 3
   ile karşılaştırabilir; bugün denetlemiyor.

Bu kararlar API davranışını ya da sözleşme belgesini değiştirdiği için ayrı bir
K kaydı ister ([K45](KARARLAR.md#k45), [K46](KARARLAR.md#k46) gibi).
