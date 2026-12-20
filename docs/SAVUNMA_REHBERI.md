# Sözlü Savunma Rehberi

Bu belge ezberlenecek bir metin değildir; bir **harita**dır. Her kuralın kodda
nerede durduğunu, onu hangi testin koruduğunu ve değişirse nelerin
etkileneceğini gösterir. Cevapları kendi cümlelerinizle kurun; bu rehber
yalnızca nereye bakacağınızı söyler (Naur: programın "teorisi" kodu yazanın
kafasındadır, belge ona giden yoldur).

Kod konumları satır numarasıyla değil **sınıf + metot adıyla** verilir; satır
numarası her değişiklikte kayar, metot adı kaymaz. Kısaltmalar: `cekirdek/…` =
`cekirdek/src/main/java/siirtfistik/cekirdek/…`.

İçindekiler:

1. [Bir isteğin yolculuğu](#1-bir-isteğin-yolculuğu)
2. [Kural haritası](#2-kural-haritası)
3. [Değişiklik provaları](#3-değişiklik-provaları)
4. [Brooks'un beş zorluğu: kanıt nerede?](#4-brooksun-beş-zorluğu-kanıt-nerede)
5. [Komut kartı](#5-komut-kartı)
6. [Kendini sınama soruları](#6-kendini-sınama-soruları)
7. [Ara teslim kontrol listesi ve puanlama](#7-ara-teslim-kontrol-listesi-ve-puanlama)

---

## 1. Bir isteğin yolculuğu

Örnek: Ödeme ekranında "Ödemeyi kaydet" düğmesine basıldı.

| Durak | Dosya | Ne yapar | Ne **yapmaz** |
|---|---|---|---|
| 1. Arayüz | `arayuz/src/sayfalar/OdemeSayfasi.tsx` → `src/api.ts` | Üretici numarasını `POST /api/odemeler` ile gönderir, dönen dökümü gösterir | Hiçbir tutarı hesaplamaz ([K32](KARARLAR.md#k32)) |
| 2. Uç nokta | `api/…/odeme/OdemeController` | JSON'u okur, iş akışını çağırır, sonucu ve `IslemOzeti`'ni döner; hatayı `{kod, mesaj, alan}` yapar | İş kararı vermez ([K9](KARARLAR.md#k9), [K29](KARARLAR.md#k29)) |
| 3. İş akışı | `cekirdek/…/isakislari/UreticiOdemesi.kaydet` | Tek işlem açar (`ICalismaBirimi.tekIslemde`), fişleri ve avansları okur, hesaplayıcıyı çağırır, ödemeyi yazar, fişleri "Ödemeye Hazır"a geçirir | SQL bilmez; yalnızca `I...Kayitlari` arayüzlerini tanır ([K12](KARARLAR.md#k12)) |
| 4. Hesaplayıcı | `cekirdek/…/hesaplayicilar/OdemeHesaplayici.hesapla` | Brüt → kesinti → avans mahsubu → net ödeme ([K16](KARARLAR.md#k16)) | Okuma/yazma yapmaz, saat okumaz ([K23](KARARLAR.md#k23)) |
| 5. Kayıtlar | `veri/…/sqlite/SqliteOdemeKayitlari` | Ödemeyi, fişlerini, kesinti ve mahsup satırlarını tam sayı sütunlara yazar | Hesap yapmaz; değerleri `Para.kurus()` ile çevirir ([K43](KARARLAR.md#k43)) |
| 6. Veritabanı | `siirtfistik.db`, şema `veri/src/main/resources/siirtfistik/veri/sema.sql` | `odeme_fisi.fis_id UNIQUE`: bir fiş iki ödemeye giremez | — |

Bağımlılık yönü tek yönlüdür: `arayuz ──HTTP──▶ api → veri → cekirdek`.
`cekirdek` Spring'i, SQLite'ı ve HTTP'yi tanımaz; bu yüzden bütün iş kuralları
veritabanı ve sunucu olmadan, saniyeler içinde test edilebilir.

Birleştirme noktası: `api/…/ortak/Yapilandirma`. Hangi kayıt sınıfının
kullanılacağı, veritabanının yeri ve saat (`Clock`, [K7](KARARLAR.md#k7)) yalnızca
burada seçilir.

---

## 2. Kural haritası

"Etki" sütunu, kural değişirse dokunulacak başka yerleri gösterir.

| Kural | Kaynak | Kodda tek yeri | Koruyan test | Etki |
|---|---|---|---|---|
| Para `double` değil, `BigDecimal`; en fazla 2 ondalık | [K1](KARARLAR.md#k1), [K20](KARARLAR.md#k20) | `degerler/Para` (yapıcı, `tl`) | `ParaTest.toplamaKayanNoktaHatasiYapmaz`, `tl_ikidenFazlaOndalikliTutardaHataVerir` | Yok — tüm para bu tipten geçer |
| Yuvarlama yarım kuruşta yukarı (`HALF_UP`), tek yerde | [S9](BELIRSIZLIK_KAYDI.md#s9) | `Para.YUVARLAMA_KURALI`, `Para.yuvarla` | `ParaTest.yuvarla_yarimKurusuSifirdanUzagaYuvarlar` | Fiş tutarı, kesinti satırları (bkz. Prova 2) |
| Net ağırlık: düşümler aynı tabandan, zincirleme değil | [K16](KARARLAR.md#k16), [S4](BELIRSIZLIK_KAYDI.md#s4) | `NetAgirlikHesaplayici.hesapla` | `NetAgirlikHesaplayiciTest.dusumlerAyniTabandan_zincirlemeDegil`, `kabulOrnegi_gi05` | Kalite ekranı, depo girişi |
| Düşüm (kg) ≠ kesinti (TL) | Sözlük, [K16](KARARLAR.md#k16) | `Agirlik` / `Para` ayrı tipler | Derleyici: `Agirlik` ile `Para` toplanamaz | — |
| Dara brütten büyükse fiş yok | Gİ-22 | `NetAgirlikHesaplayici.tartimNeti` | `KantarTartimiTest.gi22_daraBruttenBuyukseFisKaydedilmez` | — |
| Fiyat: teslim (tartım) gününün, sınıfın fiyatı; yoksa hesap yok | [S7](BELIRSIZLIK_KAYDI.md#s7), Gİ-10 | `FiyatBelirlemeKurali.fiyatGunu`, `sec` | `FiyatBelirlemeKuraliTest.kabulOrnegi_gi10_…`, `teslimGunuFiyatYoksa_hesapYapilmaz_oncekiGuneBakilmaz` | TASLAK VERİ de bu kurala göre (bkz. Prova 3) |
| Fiş tutarı bir kez yuvarlanır, sonra sabit | [K37](KARARLAR.md#k37), Gİ-11 | `BirimFiyat.tutar`, `FisFiyatlandirma` | `FisFiyatlandirmaTest.kabulOrnegi_gi11_…` | — |
| Kesinti brüt üzerinden, tür başına bir kez, ödeme gününün oranı | [S8](BELIRSIZLIK_KAYDI.md#s8), [S14](BELIRSIZLIK_KAYDI.md#s14), Gİ-14 | `KesintiHesaplayici.hesapla` | `KesintiHesaplayiciTest.kabulOrnegi_gi14_…`, `herKesintiBruttenHesaplanir_zincirlemeDegil` | Ödeme, kesinti özeti raporu |
| Kesinti türü/oranı koda yazılmaz | [K14](KARARLAR.md#k14) | `KesintiParametresiGirisi` (kayıttan okunur) | `AvansKesintiControllerTest.kabulOrnegi_gi13_…` | Bkz. Prova 4 |
| Kesinti avanstan **önce** | [S10](BELIRSIZLIK_KAYDI.md#s10) | `OdemeHesaplayici.hesapla` (sıra) | `OdemeHesaplayiciTest.kesintiAvanstanOnce_brutUzerinden` | Bkz. Prova 1 |
| Avans en eskisinden mahsup; aynı gün küçük numara önce | [S10](BELIRSIZLIK_KAYDI.md#s10) | `OdemeHesaplayici.hesapla` (sıralama) | `OdemeHesaplayiciTest.kabulOrnegi_gi16_…`, `ayniGunAvanslar_kucukNumaraOnce`, `avansSirasiTariheGore_tutaraGoreDegil` | Bkz. Prova 6 |
| Net ödeme eksi olmaz; kalan avans sonraki ödemeye kalır | [S10](BELIRSIZLIK_KAYDI.md#s10), Gİ-16 | `OdemeHesaplayici.hesapla` | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_…` | — |
| Bir fiş iki kez ödenmez | Gİ-17 | `UreticiOdemesi` + `odeme_fisi.fis_id UNIQUE` | `UreticiOdemesiTest.kabulOrnegi_gi17_…`, `KayitlarSozlesmeTest` | — |
| Fiş durumları yalnızca tablodaki geçişler | [K35](KARARLAR.md#k35), [K44](KARARLAR.md#k44), [S24](BELIRSIZLIK_KAYDI.md#s24) | `FisDurumGecisi.GECISLER`, `gecir` | `FisDurumGecisiTest.gecersizGecisReddedilir`, `gecisTablosu`, `herDurumunGecisSatiriVar` | Bkz. Prova 5 |
| "Kantarda bekliyor mu?", "Fiyat bekliyor mu?" | [K44](KARARLAR.md#k44) | `FisDurumu.kantardaBekliyor`, `fiyatBekliyor` | `FisDurumuTest.durumSorulari`, `UreticiOdemesiTest.odemeyeGirmeyenFisler_yalnizcaFiyatBekleyenler` | Stok ekranı, ödeme ekranı |
| Depoya giriş: kalite kaydında, kesin net, tarih = teslim günü | [K40](KARARLAR.md#k40), [S4](BELIRSIZLIK_KAYDI.md#s4) | `KaliteSiniflandirma.kaydet` | `KaliteSiniflandirmaTest.depoGirisTarihi_analizGunuDegilTeslimGunu` | Stok ekranı, günlük alım raporu |
| Çok kayda yazan iş tek işlemde | [K43](KARARLAR.md#k43) | `ICalismaBirimi.tekIslemde` (3 iş akışı) | `IslemSayaci` kontrolleri, `KayitlarSozlesmeTest` (yarım ödeme geri alınır) | — |
| Rapor: kayıt kendi günüyle döneme girer; "yok" ≠ 0 | [S30](BELIRSIZLIK_KAYDI.md#s30), [K41](KARARLAR.md#k41) | `Donem`, `…Hesaplayici` (rapor) | `RaporHesaplayicilariTest.alimToplami_olmayanDegerSifirSayilmaz_ayriSayilir` | — |
| TC kimlik no kontrol haneleri, IBAN mod-97 | [K34](KARARLAR.md#k34), [S21](BELIRSIZLIK_KAYDI.md#s21) | `KimlikNo.ayristir`, `Iban.ayristir` | `KimlikNoTest`, `IbanTest` | Dışarıya maskeli (`UreticiYaniti`) |
| Saat tek yerden (Türkiye saati) | [K7](KARARLAR.md#k7), [S16](BELIRSIZLIK_KAYDI.md#s16) | `Yapilandirma.saat` | Testler sabit `Clock` verir | — |
| Örnek veri yalnızca boş veritabanına | [K43](KARARLAR.md#k43) | `api/…/ortak/TaslakVeriKarari` | `KaliciVeritabaniTest` | — |

Bütün bekleyen varsayımlar ve tek yerleri:
[Kararlar → Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde).

---

## 3. Değişiklik provaları

Her prova **gerçekten uygulandı**, tüm testler (`mvnw verify`) çalıştırıldı,
kırılanlar aşağıya yazıldı ve değişiklik geri alındı (2026-12-18). Bu yüzden
"hangi testler kırılır?" sorusunun cevabı tahmin değil, ölçümdür.

**Önemli fikir:** Bir değişiklikten sonra kırılan test bir hata değildir; eski
kararın yazılı kanıtıdır. Kural değişince o test, karar kaydı (K) ve
belirsizlik kaydı (S) **birlikte** güncellenir. Hiçbir testin kırılmaması ise
bazen iyi değil, tehlikeli bir işarettir (bkz. Prova 5).

Her provada izlenecek sıra:

1. Talebi Belirsizlik Kaydı'ndaki ilgili S kaydıyla eşleştir (hangi VARSAYIM değişiyor?).
2. Karar haritasından tek yeri bul, yalnızca orayı değiştir.
3. `mvnw verify` çalıştır; kırılan testleri oku, yeni kurala göre güncelle (kabul örneğini değiştirmek için müşteriden yeni örnek iste).
4. `KARARLAR.md` (yeni K ya da eskisine not) ve S kaydının durumunu güncelle.

### Prova 1 — "Kesinti, avans düşüldükten sonraki tutardan alınsın"

- **Değişen VARSAYIM:** [S10](BELIRSIZLIK_KAYDI.md#s10) (kesinti matrahı ve sıra).
- **Dokunulan yer:** yalnızca `OdemeHesaplayici.hesapla`. `KesintiHesaplayici.hesapla(brut, …)` çağrısı mahsuptan sonraya taşınır ve `kalanAlacak` ile çağrılır.
- **Kırılan testler (2):**
  - `OdemeHesaplayiciTest.kesintiAvanstanOnce_brutUzerinden`
  - `OdemeHesaplayiciTest.kabulOrnegi_gi15_zincir_satirlarToplamiNetOdemeyeKurusuKurusunaEsit`
- **Kırılmayan ama dikkat:** `KesintiHesaplayiciTest` kırılmaz, çünkü hesaplayıcının kendisi değişmedi, yalnızca ona verilen taban değişti. Kesinti özeti raporu yeni tabanı kendiliğinden kullanır.
- **Sorulacak:** Avans net alacaktan büyükse kesinti sıfır mı olur? (Stopaj yasal olarak brütten olabilir — müşteriye/mali müşavire danışılmalı.)

### Prova 2 — "Yuvarlama aşağı (kuruş kesilerek) yapılsın"

- **Değişen VARSAYIM:** [S9](BELIRSIZLIK_KAYDI.md#s9).
- **Dokunulan yer:** tek satır: `Para.YUVARLAMA_KURALI = RoundingMode.DOWN`.
- **Kırılan testler (9 durum, 4 test):**
  - `ParaTest.yuvarla_yarimKurusuSifirdanUzagaYuvarlar` (4 örnek)
  - `ParaTest.yuzdesi_oranKadariniKurusaYuvarlar` (2 örnek)
  - `BirimFiyatTest.tutar_fisTutariniKurusaBirKezYuvarlar` (2 örnek; örn. 35246,69 → 35246,68)
  - `FisFiyatlandirmaTest.kabulOrnegi_gi11_…`
- **Neden bu kadar kolay:** Yuvarlama tek yerde ([K5](KARARLAR.md#k5), [K20](KARARLAR.md#k20)). Parayı yuvarlayan başka satır yok. (`Agirlik`'ın kilogram için kendi yuvarlaması var: `Agirlik.YUVARLAMA_KURALI`, [S5](BELIRSIZLIK_KAYDI.md#s5); para kuralı değişse de o etkilenmez.)

### Prova 3 — "Fiyat teslim gününe değil, fiyatlandırma gününe göre alınsın"

- **Değişen VARSAYIM:** [S7](BELIRSIZLIK_KAYDI.md#s7) (Gİ-10'u tersine çevirir).
- **Dokunulan yerler:** `FiyatBelirlemeKurali.fiyatGunu`/`sec` ve `FisFiyatlandirma` (hangi günün fiyatlarının okunacağı).
- **Kırılan testler:** cekirdek'te 7 (`FiyatBelirlemeKuraliTest` 3, `FisFiyatlandirmaTest` 4) ve **API'nin 37 testinin tamamı**.
- **Neden API'nin hepsi?** Uygulama açılırken `api/…/fiyat/TaslakFiyatlar` örnek fişleri geçmiş günlerin fiyatlarıyla fiyatlandırıyor. Yeni kuralda bugünün fiyatı aranır, bulunamaz, açılış durur. Ders: **örnek veri de iş kuralına bağlıdır**; kural değişince TASLAK VERİ de güncellenir.
- **Sorulacak:** Fiyatı girilmemiş günde fiyatlandırma yapılırsa ne olur? Daha önce fiyatlanmış fişler yeniden hesaplanır mı? ([S26](BELIRSIZLIK_KAYDI.md#s26): fiyat sabitlenir.)

### Prova 4 — "Yeni bir kesinti türü eklensin (örn. Bağ-Kur %1,5)"

- **Kod değişikliği: yok.** Kesinti türleri parametre kayıtlarıdır ([K14](KARARLAR.md#k14)). Avans ve Kesinti ekranındaki "Kesinti oranları" formundan tür, oran ve başlangıç tarihi girilir.
- **Kanıt:** `AvansKesintiControllerTest.kabulOrnegi_gi13_cakismaReddedilir_bitirSonraYeniOran` tam olarak bunu yapar: Bağ-Kur'u ekler, 1000 TL'lik önizlemede toplam kesintinin 38,00 TL olduğunu görür.
- **Savunmada söylenecek:** Değişkenlik zorluğu için tasarımın kazancı budur; en sık değişecek şey (oranlar) koddan çıkarıldı.

### Prova 5 — "Fiş iptal edilebilsin"

> **Giderildi — [K44](KARARLAR.md#k44) (2026-12-18).** Aşağıdaki ilk ölçüm,
> zayıflığı nasıl bulduğumuzu anlatmak için korunuyor. Prova K44'ten sonra
> tekrarlandı:
> - `IPTAL(false, false)` eklenip geçiş tablosuna yazılmayınca
>   `FisDurumGecisiTest.herDurumunGecisSatiriVar` kırılıyor.
> - `IPTAL` iki soruyu cevaplamadan (`IPTAL,`) eklenince derleme duruyor.
>
> İptalin kendisi (hangi durumdan, ödeme ve depoya etkisi) hâlâ **AÇIK**
> ([S24](BELIRSIZLIK_KAYDI.md#s24)).

- **Denenen (K44'ten önce):** `FisDurumu` sonuna `IPTAL` eklendi.
- **Kırılan test: hiçbiri** (224 + 18 + 37 geçti). Bu iyi haber değil:
  - `FisDurumGecisi.gecir` "yalnızca bir sonraki durum" kuralını sıra numarasıyla (`ordinal() + 1`) uygular. `IPTAL` sona eklenince **"Ödemeye Hazır" → "İptal" geçişi kendiliğinden geçerli olur**; ödenmiş bir fiş iptal edilebilir hâle gelir. Başka durumlardan iptal ise mümkün olmaz.
  - `UreticiOdemesi.odemeyeGirmeyenFisler` ve `StokHesaplayici` durumları sırayla karşılaştırır (`compareTo`); iptal fişi "Fiyatlandı"dan ileride sayılır.
  - Depoya girmiş fıstık stoktan düşmez.
  - Arayüzde `arayuz/src/tipler.ts` (`FisDurumu`) ve `bilesenler/FisDurumAkisi.tsx` (`SIRA`) bu durumu bilmez.
  - Veritabanında `fis_durum_kaydi.durum` serbest metindir; kısıt yok, sorun çıkmaz.
- **Yapılması gereken (iptal istenirse, K44'ten sonra):** Önce sorular: Hangi durumlardan iptal edilebilir? Ödenmiş fiş iptal edilirse ödeme ne olur? Depo girişi geri alınır mı? Sonra `FisDurumu`'na `IPTAL(…, …)` (iki soru cevaplanır), `FisDurumGecisi.GECISLER`'e iptalin geçiş satırları, testleri, arayüz tipleri (`tipler.ts`, `FisDurumAkisi.tsx`).
- **Savunmada söylenecek:** "Testler geçti" değişikliğin doğru olduğunu göstermez; yeni davranışı kimse test etmiyordur. Görünmezlik zorluğunun canlı örneği.

### Prova 6 — "Avans mahsubu en büyük avanstan başlasın"

- **Tek dokunulan yer:** `OdemeHesaplayici.hesapla` içindeki sıralama (`Comparator.comparing(AcikAvans::verilisTarihi)…`); ilk ölçüt `AcikAvans::kalan` (büyükten küçüğe) yapılır. VARSAYIM'ın kaydı: [S10](BELIRSIZLIK_KAYDI.md#s10).
- **İlk ölçüm (2026-12-18): hiçbir test kırılmadı (320/320 geçti).** Neden: mevcut bütün testlerde en eski avans aynı zamanda en büyüğüydü (Mart 6.000 > Mayıs 4.000; aynı gün ikisi de 80). Testler iki kuralı **ayırt etmiyordu** — "hatalı sürüm yakalama" açısından bir boşluk.
- **Kapatıldı:** `OdemeHesaplayiciTest.avansSirasiTariheGore_tutaraGoreDegil` (Mart 1.000 küçük, Mayıs 5.000 büyük; alacak 3.000 → Mart 1.000 + Mayıs 2.000) eklendi; `ayniGunAvanslar_kucukNumaraOnce` tutarları farklılaştırıldı (3: 50, 7: 80). **İkinci ölçüm:** aynı değişiklik bu 2 testi kırar.
- **Değişiklik gerçekten istenirse önce sorulacak:** "En büyük" kalan tutar mı, ilk verilen tutar mı? Eşit tutarlarda hangisi önce? Sonra: sıralama satırı, kırılan 2 test yeni kurala göre güncellenir, S10 ve K39 güncellenir, GEREKSINIMLER Gİ-16 örneği yeniden hesaplanır (8.000 TL örneğinde iki kural aynı sonucu verir).
- **Savunmada söylenecek:** Bir testin kırılmaması değişikliğin zararsız olduğunu değil, testin o kuralı ayırt etmediğini gösterebilir; ölçmeden "testler korur" denmez.

### Kural bozma taraması (Prova 6'nın sistemli hâli)

Prova 6 tek bir kuralda boşluk bulunca soru genelleşti: **hangi kurallar
bozulursa testler fark etmez?** Bunu elle tek tek denemek yerine bir araç
yapıyor: `araclar/kural_bozma_taramasi.py`. Her satırı bir kuralı bilerek
bozar (kaynak kodda ya da şemada tek bir ifadeyi değiştirir), o modülün ve ona
bağlı modüllerin testlerini çalıştırır (cekirdek → cekirdek; veri → veri + api;
api → api) ve dosyayı **her durumda** geri yükler. Literatürdeki adı
*mutasyon testi*dir; burada hazır araç kurmadan, kurallara göre seçilmiş
**66 bozmayla**: 43 çekirdek, 12 API, 6 veri, 5 şema.

- **Ne bozuldu?** Para ve ağırlık yuvarlaması; oran, IBAN, TC kimlik ve cep
  telefonu kuralları; dönem ve kesinti tarihlerinin uç günleri; kesinti =
  brüt sınırı; dara, brüt ve net sıfır sınırları; avans mahsubu ve tarihleri;
  stok tarih süzgeçleri; fiyatın gün ve sınıf eşleşmesi; fiş durum
  denetimleri; pasif sınıf; kesinti aralıklarının çakışması; bir fişin iki
  kez ödenmesi.
- **İlk ölçüm (2026-12-18): 43 bozmanın 40'ı yakalandı, 3'ü yakalanmadı.**
  Üçü de gerçek test boşluğuydu (davranışı değiştiren bozmalardı):

  | # | Bozma | Neden yakalanmadı? | Eklenen denetim |
  |---|---|---|---|
  | 6 | TC kimlik no **0 ile başlayabilir** | Testteki `00000000146` kontrol hanelerinden de geçemiyordu; reddediliyordu ama sıfır kuralı yüzünden değil. | `KimlikNoTest.gecersizNumaralarReddedilir`: `01234567840` (kontrol haneleri tutar, yalnız sıfır kuralı reddeder) |
  | 22 | Kalanı 0 olan avans için **"0 TL mahsup" satırı** yazılır | Test yalnızca net ödemeye bakıyordu. | `OdemeHesaplayiciTest.sinir_kalaniEksiAvansReddedilir_sifirKabul`: mahsup listesi boş |
  | 30 | **Kapanmış avans** açık avans listesinde 0 TL ile kalır | Testler yalnızca açık avans **toplamına** bakıyordu; 0 eklemek toplamı değiştirmez. | `UreticiOdemesiTest.kabulOrnegi_gi16_ucundanUca_ikinciOdemedeKalanAvansDusulur`: liste önce yalnız Mayıs 2.000, sonra boş |

- **İkinci ölçüm: 43 / 43 yakalanıyor.**
- **API, veri ve şema (2026-12-19): 23 bozmanın 20'si yakalandı.** Ne
  bozuldu: HTTP durum kodları (422, 404, 409, 400), hata `alan`ı, kimlik no
  ve IBAN maskesi, güncellemede kimlik no ve IBAN kuralları, liste sırası,
  tek işlem (ya hep ya hiç), sütun okuma/yazma, yabancı anahtar denetimi,
  şemadaki beş `UNIQUE` kısıtı. Yakalanmayan üçü:

  | # | Bozma | Değerlendirme | Sonuç |
  |---|---|---|---|
  | 46 | Bozuk JSON gövdesi 400 yerine 422 | Gerçek boşluk: K33'te yazılı ama HTTP'den sınanmıyordu. | `HataYanitlariTest.bozukJsonGovdesi_400_hicbirSeyKaydedilmez` |
  | 64 | Şemada `depo_girisi.fis_id UNIQUE` kaldırılır | Gerçek boşluk: analiz, fiyat, ödeme için vardı; depo girişi için yoktu. | `KayitlarSozlesmeTest.depoGirisi_fisinGirisiBulunur_eklenmeSirasi` |
  | 54 | Ödeme listesi en eski başta | **Bilinçli:** API Sözleşmesi ödeme listesinin sırasını söz vermiyor ([Mimari §10.2](MIMARI.md), Hyrum). Test eklemek belgede olmayan bir sözü sessizce vermek olurdu. | Araçta `BILINCLI` olarak işaretli; sıra kararı verilirse (K kaydı) test eklenir. |

- **Bugün: 66 bozmanın 65'i yakalanıyor; kalan 1'i bilinçli.**
- **Kara kutu ölçümü (2026-12-20):** hocanın hatalı sürümleri sistemi
  dışarıdan, HTTP ile çağıracak; o zaman soru "yalnızca HTTP testlerim
  yanlış bir sürümü fark eder mi?" olur. Araç bu soruyu `kara-kutu` kipiyle
  ölçer: aynı 66 bozma, ama yalnızca `KaraKutuKabulTest`,
  `KaraKutuSinirTest` ve `ZamanaBagliKabulTest` çalışır.

  | Ölçüm | Yakalanan (65 bozma, 1 bilinçli hariç) |
  |---|---|
  | İlk kara kutu ölçümü | **17** — iç testler (çekirdek, veri, controller) güçlü, HTTP paketi zayıftı |
  | Dışarıdan görülebilen 31 bozmaya HTTP testi yazıldıktan sonra | **48** |
  | Kalan 17 | hepsi **dışarıdan görülemez**: başka bir katman aynı kuralı ayrıca korur (ör. şemadaki `UNIQUE` silinse de iş akışı ikinci analizi reddeder) ya da durum HTTP'den üretilemez (eşzamanlı yazma, yarıda kalan işlem, pasif sınıf). Araçta `GORULEMEZ` diye gerekçesiyle işaretli; tam taramada hepsini iç testler yakalar. |

  Yeni sınır testleri `KaraKutuSinirTest`'te: TC 10. hane ve 0 ile başlama,
  maske, güncelleme sözleri, dara 0, net 0, yarım kuruş/gram yuvarlaması,
  başka sınıfın fiyatı, avans 0/bugün/yarın, kesinti parametresi uç günleri,
  kesinti = brüt / brütü aşar, ters rapor tarihi. **Ders:** "tüm testlerle
  65/66" doğru ama yanıltıcıydı; hatalı sürüm yakalama puanını taşıyan
  kara kutu paketiydi ve onu ayrıca ölçmek gerekiyordu.
- **Bağımsız paket ölçümü (2026-12-20, `dis-paket`, [K50](KARARLAR.md#k50)).**
  Java HTTP testleri bizim test altyapımıza bağlı (bellek içi veritabanı,
  TASLAK VERİ); hocanın hatalı sürümleri ise gerçek bir sunucu olarak
  gelecek. Bu yüzden ayrı bir paket yazıldı: `dogrulama/` (Node, ek paket
  yok, yalnız HTTP, kendi kâhini, belgelerden türetilmiş). Araç her bozmayı
  **jar'a derler, gerçek sunucuyu boş veritabanıyla açar ve yalnız bu paketi
  çalıştırır** — Java test kodu hiç kullanılmaz.

  | Ölçüm | Yakalanan (dışarıdan görülebilen 48) |
  |---|---|
  | İlk (60 test) | **42** |
  | 6 boşluğa test eklendikten sonra (64 test) | **48** |

  Kapanan 6 boşluk: tam yarım gram yuvarlaması, yalnız 10. hanesi yanlış TC,
  kesinti toplamı tam = brüt, dünün "kantarda bekleyen"i, başka günde fişi
  olan üreticide "bugünkü tartım sayısı", kaydedilen ödemenin sonradan
  okunması (veritabanına yanlış sütun yazılması). Bir bozma (#56, fiş
  okunurken dara yerine brüt) sunucuyu hiç açtırmadı; bu da yakalanmış sayılır.
- **Paketin bulduğu gerçek hatalar (2026-12-20, K50).** İlk çalıştırmada 57
  testin 43'ü kırıldı; nedeni paket değil sistemdi:
  1. TASLAK VERİ, web sunucusu istek almaya başladıktan sonra yazılıyordu;
     o anda gelen istek SQLite'ta kilit çakışması doğurdu ve **uygulama
     açılırken çöktü**. Düzeltme: örnek veriler web sunucusundan önce.
  2. **Aynı anda iki yazma** isteğinde ikincisi beklemeden hata alıyordu
     (500). Düzeltme: işlemler `BEGIN IMMEDIATE`; aynı üreticiye aynı anda 6
     ödemeden tam 1'i kaydedilir.
  Her iki düzeltme geri alınınca yeni Java testleri (`EszamanliIstekTest`,
  `SqliteAltyapiTest`) kırıldı; yani testler gerçekten bu hataları görüyor.
  **Ders:** bellek içi, tek bağlantılı testler eşzamanlılığı ve açılış
  sırasını hiç göremez; gerçek sunucuya karşı çalışan bir paket gerekir.
- **Yan bulgu: gece yarısı hatası (2026-12-20).** Gece 01:00–02:00 arasında
  başlayan tam derlemede `KantarControllerTest`'in "bugün iki fiş" testleri
  kırıldı; gündüz geçiyorlardı. Neden: TASLAK'taki bugünkü iki fiş
  "açılıştan 2 ve 1 saat önce" yazılıyordu, gece 02:00'den önce açılışta
  düne düşüyordu. Düzeltme `TaslakFisler.bugunkuIkiAn` (gün başı ile açılış
  arasına konur); test `GeceYarisiTaslakTest` (test saati 00:30; eski kodda
  sayı 0, yenisinde 2). Ders: zamana bağlı her şey günün saatine göre de
  sınanmalı. Saat enjekte edildiği için (K7) bu bir testle yakalanabildi.
- **Saat taraması (2026-12-20, K49):** ayar `siirtfistik.saat-baslangici`
  bütün API testlerini istenen anda çalıştırır. Beş zor anda 80/80 geçti:
  00:30, 23:58, yılbaşı 2027-01-01 00:10, ay dönümü 2026-03-01 00:10, artık
  gün 2028-02-29. Ayarın gerçekten işlediğinin kanıtı: gece düzeltmesi
  geçici olarak kapatılınca 01:30'da `KantarControllerTest` gecenin aynı
  hatasıyla kırıldı (2 beklenirken 1), ayarsız çalıştırmada kırılmadı.
- **Sınırı (dürüst):** liste elle seçildi, her olası bozmayı kapsamaz; arayüz
  (`arayuz/`) taranmaz (otomatik testi yok). Kod değişip aranan metin
  bulunamazsa araç "EŞLEŞMEDİ" der ve liste güncellenir.
- **Savunmada söylenecek:** "Testlerim kaç kuralı koruyor?" sorusuna sayıyla
  cevap: 66 bilinçli bozmanın 65'ini en az bir test yakalıyor; koddan
  bağımsız, yalnız HTTP'li paket dışarıdan görülebilen 48'in 48'ini; ilk ölçümde
  yakalanmayan 6 bozmanın 5'i gerçek boşluktu ve kapatıldı, 1'i söz
  verilmemiş bir davranış. Puanlamadaki "hatalı sürüm yakalama" (%20) tam
  olarak budur; "bilerek test etmediğim davranış" ayrımı da Hyrum yasasının
  uygulamasıdır.

---

## 4. Brooks'un beş zorluğu: kanıt nerede?

Kendi cümlelerinizle anlatmak için işaretler:

- **Karmaşıklık** (gereksinim çıkarma)
  - [Gereksinimler](GEREKSINIMLER.md): Gİ kabul örnekleri, her biri bir testin adında (`kabulOrnegi_gi…`).
  - [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md): 6 türde S kayıtları, senaryo soruları.
  - Hesap zinciri tek akışa bölündü ([K16](KARARLAR.md#k16)); her halka ayrı hesaplayıcı.
- **Uyum** (dış kurallar, sabit sözleşme)
  - Değer tipleri dış kuralları içine alır: `KimlikNo` (TC kontrol haneleri), `Iban` (mod-97), `Telefon`.
  - Hata sözleşmesi: `{kod, mesaj, alan}`, 422/400 ([K33](KARARLAR.md#k33)); kodlar sabit `IsKuraliKodu`. K45'te ölçülen istisnalar K46 ile giderildi; artık parametre hataları ve 404'ler de bu biçimde ([API Sözleşmesi → Bilinen tutarsızlıklar](API_SOZLESMESI.md#5-bilinen-tutarsızlıklar), [K46](KARARLAR.md#k46)).
  - [API Sözleşmesi](API_SOZLESMESI.md): 36 uç nokta ve 28 hata kodu tek yerde; `ApiSozlesmesiTest` belgeyle kodun ayrışmasını engeller ([K45](KARARLAR.md#k45)). Resmî sözleşme gelince karşılaştırma tabanı.
  - `KayitlarSozlesmeTest`: arayüz sözleşmesini her uygulamaya dayatır.
- **Değişkenlik** (Hafta 11)
  - Varsayımlar tek yerde: [Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde).
  - Parametreler koddan dışarıda: kesinti oranları, kalite sınıfları, günlük fiyat.
  - Bölüm 3'teki provalar: tek satırdan (Prova 2) sıfır satıra (Prova 4).
  - Bellekten SQLite'a geçişte `cekirdek`'in iş kuralları hiç değişmedi ([K43](KARARLAR.md#k43)).
- **Görünmezlik** (gizli kabul testleri)
  - Her ekranın "Kurallar / Parametreler" paneli: uygulanan kuralı ve VARSAYIM/AÇIK etiketini gösterir.
  - Kayıt yapan her işlem `IslemOzeti` döner, İşlem Günlüğü'ne düşer.
  - "Yok" ≠ 0 kuralı: veri olmayan yerde "—", sıfır değil.
  - Fiş durum akışı (`FisDurumAkisi`) ve bu belgeler uygulamanın içinde.
- **Sorumluluk** (Naur, canlı değişiklik)
  - Her karar gerekçesiyle ve tarihiyle [Kararlar](KARARLAR.md)'da.
  - Kural bozma denemeleri: her adımda kuralları bilerek bozup testlerin yakaladığı gösterildi.
  - Bu rehber: canlı değişiklikte nereye dokunulacağı.
  - [Prompt Kaydı](PROMPT_KAYDI.md): yapay zekâ asistanına ne söylendi, hangi karar hangi istemden çıktı; "sen cevapla" denen iş soruları VARSAYIM olarak kaldı (34 belirsizliğin 34'ü AÇIK). "Bunu yapay zekâ mı yazdı?" sorusunun cevabı: evet, kayıtlı; ama her kararın gerekçesi ve sınaması burada.

---

## 5. Komut kartı

Proje kökünde (PowerShell), Maven kurulu olmasa da çalışır:

Tüm modülleri derle, tüm testleri çalıştır:

```powershell
.\mvnw.cmd verify
```

Yalnızca iş kuralları (en hızlısı, canlı değişiklikte bunu kullanın):

```powershell
.\mvnw.cmd -pl cekirdek test
```

Kural bozma taraması (önce `taban`: temiz kodda testler geçmeli; tamamı ~25 dk, yalnız numara verilirse o bozmalar; JAVA_HOME tanımlı olmalı):

```powershell
python araclar/kural_bozma_taramasi.py taban
```

```powershell
python araclar/kural_bozma_taramasi.py
```

Yalnız kara kutu (HTTP) testleriyle (~35 dk):

```powershell
python araclar/kural_bozma_taramasi.py kara-kutu
```

Bağımsız kara kutu doğrulama paketi (K50; Node, yalnız HTTP; önce `install`). Bizim sunucuyu boş veritabanıyla açar, paketi çalıştırır, kapatır:

```powershell
npm run dogrula
```

Aynı paket başka bir sunucuya (ör. Hafta 10'da öbür ekibin sistemi; yalnız deneme veritabanı!):

```powershell
$env:HEDEF_ADRES = "http://localhost:8080"; npm run dogrula
```

Bozmalar jar'a derlenip gerçek sunucuda yalnız bağımsız paketle (~70 dk):

```powershell
python araclar/kural_bozma_taramasi.py dis-paket
```

Bütün API testleri günün zor bir anında (K49; örnek: yıl sonu):

```powershell
.\mvnw.cmd -pl api test "-Dsiirtfistik.saat-baslangici=2026-12-31T23:58"
```

Tek test sınıfı:

```powershell
.\mvnw.cmd -pl cekirdek test "-Dtest=OdemeHesaplayiciTest"
```

API belgesi kodla aynı mı (yeni uç nokta ya da hata kodu ekledikten sonra):

```powershell
.\mvnw.cmd -pl api -am test "-Dtest=ApiSozlesmesiTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

API'nin tek test sınıfı (önce `cekirdek` ve `veri` derlenir):

```powershell
.\mvnw.cmd -pl api -am test "-Dtest=OdemeControllerTest" "-Dsurefire.failIfNoSpecifiedTests=false"
```

Uygulamayı başlat (api 8080 + arayüz http://localhost:5173):

```powershell
npm run gelistir
```

Veritabanını sıfırla (uygulama kapalıyken; açılışta TASLAK VERİ yeniden yüklenir):

```powershell
Remove-Item siirtfistik.db*
```

Son değişiklikleri geri al (commit edilmemiş her şeyi siler — dikkat):

```powershell
git checkout -- .
```

---

## 6. Kendini sınama soruları

Burada cevaplar yazılı değil; yalnızca cevabın nerede bulunacağı gösterilir.
Örnek cevaplı 20 soru (Hafta 3–9, ek sorular, ölçülmüş sayılar kartı):
[Savunma Soru Bankası](SAVUNMA_SORU_BANKASI.md).

| # | Soru | Bakılacak yer |
|---|---|---|
| 1 | Para neden `double` değil? Örnek verebilir misiniz? | `ParaTest.toplamaKayanNoktaHatasiYapmaz`, [K1](KARARLAR.md#k1) |
| 2 | Yuvarlama kaç yerde yapılıyor, neden? | `Para.yuvarla`, [K20](KARARLAR.md#k20), [S9](BELIRSIZLIK_KAYDI.md#s9) |
| 3 | Düşüm ile kesinti farkı ne? Kodda nasıl karıştırılmaz? | Sözlük (CLAUDE.md), `Agirlik` / `Para` |
| 4 | Nem ve yabancı madde neden zincirleme düşülmüyor? | `NetAgirlikHesaplayiciTest.dusumlerAyniTabandan_zincirlemeDegil`, [S4](BELIRSIZLIK_KAYDI.md#s4) |
| 5 | Gece tartılıp ertesi gün analiz edilen fişe hangi günün fiyatı uygulanır? | `FiyatBelirlemeKuraliTest.geceTartilipErtesiGunAnalizEdilen_tartimGunununFiyatiniAlir` |
| 6 | Avans net alacaktan büyükse ne olur? | `OdemeHesaplayiciTest.kabulOrnegi_gi16_…`, [S10](BELIRSIZLIK_KAYDI.md#s10) |
| 7 | Bir fiş iki kez ödenebilir mi? Kaç katmanda engelleniyor? | `UreticiOdemesi`, `sema.sql` (`odeme_fisi`), `KayitlarSozlesmeTest` |
| 8 | Ödeme kaydı yarıda hata verirse veritabanında ne kalır? | `ICalismaBirimi`, `KayitlarSozlesmeTest` (yarım ödeme), [K43](KARARLAR.md#k43) |
| 9 | Testler neden `LocalDate.now()` kullanmıyor? | [K7](KARARLAR.md#k7), `Yapilandirma.saat` |
| 10 | `cekirdek` neden Spring'i tanımıyor? Ne kazandırıyor? | Bölüm 1, [K12](KARARLAR.md#k12) |
| 11 | Arayüz bir toplamı kendisi hesaplasaydı ne sorun olurdu? | [K32](KARARLAR.md#k32) |
| 12 | VARSAYIM ile AÇIK farkı ne? Birer örnek gösterin. | [K26](KARARLAR.md#k26), [S12](BELIRSIZLIK_KAYDI.md#s12), [S17](BELIRSIZLIK_KAYDI.md#s17) |
| 13 | Günlük alım raporunda fiyatı olmayan gün neden "0,00 TL" değil? | [K41](KARARLAR.md#k41), `RaporHesaplayicilariTest.alimToplami_…` |
| 14 | Yeni kesinti türü için kaç satır kod gerekir? | Prova 4 |
| 15 | Fiş iptali eklense K44'ten önce testler neden geçiyordu, şimdi ne durduruyor? | Prova 5, [K44](KARARLAR.md#k44) |

---

## 7. Ara teslim kontrol listesi ve puanlama

Dersin ara teslim kontrol listesi (Hafta 9) altı parçadan oluşur. Her parçanın
yanında dersin sorduğu "kendinize sorun" sorusu ve bizim cevabımız var.

| Parça (hafta) | Kendinize sorun | Cevabımız ve yeri |
|---|---|---|
| Kapsam diyagramı ve belirsizlik kaydı (4–5) | Her dış varlık ve ok etiketli mi? Açık belirsizlikler "AÇIK" diye işaretli mi? | Diyagram ve ok tablosu: [Kapsam ve Senaryolar §2](KAPSAM_VE_SENARYOLAR.md). 34 belirsizlik altı türle, her biri AÇIK ya da VARSAYIM (DOĞRULANMALI): [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md). |
| Kabul kriterleri (5) | Verilen/Olduğunda/O zaman; somut değerler; sınır örnekleri; dışarıdan gözlenebilir mi? | [Kabul Kriterleri](KABUL_KRITERLERI.md): her kriterin yanında onu çalıştıran test; sınır tabloları. |
| Durum makineleri ve sözleşmeler (6) | Geçiş tablosundaki "?" hücreleri soruldu mu? Değişmezler yazıldı mı? | [Durumlar ve Sözleşmeler](DURUM_VE_SOZLESMELER.md): 11 "?" hücresi S24/S28/S20'ye bağlı (müşteriye sorulacak); 16 değişmez, her birinin testi. |
| Modül listesi ve C4 çizimleri (7–9) | Her modülün gizlediği karar tek cümleyle yazılı mı? | [Mimari §2](MIMARI.md) (modül + gizlediği karar), §5 (C4 bağlam ve kapsayıcı). |
| Karar kayıtları (9) | En az üç kayıt; seçenekler, gerekçe ve olumsuz sonuçlar var mı? | Altı ADR (ADR-001…006) ve 48 K kaydı: [Kararlar](KARARLAR.md#mimari-karar-kayıtları-adr). Gerekçesi kayıtta olmayan bir red uydurulmadı, "(gerekçe kayıtta yok)" diye işaretlendi. |
| Kara kutu doğrulama paketi (5–6) | Testler arayüz sözleşmesi üzerinden, kabul kriterleri ve durum makinelerinden türetildi mi? | api testleri sistemi yalnızca HTTP'den çağırır (MockMvc); `ApiSozlesmesiTest` belgeyle kodu eşit tutar; durum tablosundaki her hücrenin testi [Durumlar §4](DURUM_VE_SOZLESMELER.md). |

**Puanlama (Hafta 3) ve hazırlığımız:**

| Bileşen | Pay | Sorduğu soru | Hazırlık |
|---|---|---|---|
| Gizli kabul testleri | %30 | Belirsizlikleri doğru sorularla giderdiniz mi? | Her belirsizliğin senaryo sorusu yazılı; cevap gelene kadar kural kodda tek yerde ([Kararlar → Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)). |
| Değişiklik talebi | %15 | Yapınız değişime dayanıklı mı? | Bölüm 3'teki ölçülmüş provalar; [Mimari §3](MIMARI.md) etki tablosu. |
| Hatalı sürümleri yakalama | %20 | Testleriniz yanlış bir sistemi fark edebiliyor mu? | Her adımda kural bozma denemeleri (kural bilerek bozulup testlerin kırıldığı görüldü); durum tablosundan türetilmiş olumsuz testler. |
| Spesifikasyon ve karar kayıtları | %15 | Teorinin yazıya dökülebilen kısmı ne kadar iyi? | Gereksinimler, kabul kriterleri, sözleşmeler, ADR'ler; hepsi uygulamanın Belgeler ekranında. |
| Sözlü savunma | %20 | Teori sizde mi? | Bu rehber (bölüm 1–6) ve [Savunma Soru Bankası](SAVUNMA_SORU_BANKASI.md). |
