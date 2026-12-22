# Prompt (İstem) Kaydı

Bu projenin kodu ve belgeleri bir yapay zekâ kodlama asistanıyla (Claude
Code, Anthropic) birlikte yazıldı. Bu belge, asistana **ne söylendiğini**,
**ne üretildiğini** ve **istemin söylemediği şeylerin nasıl kapatıldığını**
kayda geçirir.

**Neden var?**

- Hafta 2'nin yanılgılarından biri: *"İstem (prompt) zaten spesifikasyondur."*
  Bu belge bunun neden yanlış olduğunu bu projenin kendi verisiyle gösterir.
  Bölüm 4'te istemlerin hiç söylemediği 34 belirsizlik var.
- Naur (Hafta 2), Sorumluluk: kodu kim yazmış olursa olsun, savunmada her
  kararı açıklayacak olan öğrencidir. Hangi kararın bir istemden, hangisinin
  asistanın önerisinden geldiği burada izlenebilir.
- Hafta 1 uyarısı: *testleri kodu üreten kaynak yazarsa varsayımı doğrular.*
  Bölüm 5 buna karşı alınan önlemleri sayar.

**Kaynak:** asistanın konuşma kaydı. Saatler Türkiye saatidir (UTC+3).
Uygulamanın kendi ürettiği iki "Siz çalışırken bir sorun oluştu" iletisi ve
bir kesinti satırı istem sayılmadı. Kişisel bilgi (e-posta vb.) bu belgeye
yazılmadı.

---

## 1. Sayılarla

| | Sayı |
|---|---|
| Toplam istem (12–20 Aralık 2026) | **131** |
| Uzun, yönlendirici istem (kural, mimari, kapsam veren) | **10** (+1 aynı metnin tekrarı) |
| Onay / sonraki adım ("Onaylıyorum", "Evet, M2", "Evet, yapıyı hazırla" …) | 53 |
| Commit onayı ("Evet, commit et") | 26 |
| "Devam et" | 21 |
| Yetki devri ("sen cevapla", "sen yap", "en güzel şekilde sen yap" …) | 14 |
| Diğer (teknoloji değişikliği, savunma provası, soru …) | 6 |
| Ortaya çıkan commit | 48 |
| Ortaya çıkan karar (K1–K50) | 50 |
| İstemlerin söylemediği, kayda geçen belirsizlik (S1–S34) | 34; **34'ü de AÇIK** |

**Okuma:** 131 istemin yalnızca 10'u içerik veriyor; kalanların çoğu "onay"
ya da "devam". Asıl spesifikasyon istemlerde değil, onların sonucunda yazılan
belgelerdedir: [Gereksinimler](GEREKSINIMLER.md),
[Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md), [Kararlar](KARARLAR.md),
[Kabul Kriterleri](KABUL_KRITERLERI.md).

---

## 2. Zaman çizelgesi

| Tarih | İstem(ler) | Ne üretildi | Kayıt |
|---|---|---|---|
| 12 Ara 20:41 | **İ1** proje tanımı ve çalışma kuralları | Çalışma kuralları, `CLAUDE.md` | K26'nın kökü |
| 12 Ara 20:44–21:18 | **İ2–İ6** teknoloji, para tipi, test, katmanlar, hesap zinciri | İlk kararlar ve soru listesi | K1–K16; S4, S6, S7, S9, S10, S14 |
| 16 Ara 13:35–13:53 | "Ben tanımlayacağım", "Evet, Adım 4–6", "Onaylıyorum" | C# iskeleti, `Para` tipi (26 test) | `b4cc094` … `2280402`; K20 |
| 16 Ara 15:57 | **İ7** ders ilkeleri (Hafta 1–4) ve 8 modül | Gereksinimler, paydaşlar, Belirsizlik Kaydı (6 tür) | `2537974`, `001f960`, `48e3279`; K24–K26; S1–S23 |
| 16 Ara 16:07 | **İ8** "bundan önce kodları java diliyle yaz" | C# → Java 21 + Spring Boot (J1–J4) | `6d690a3` … `a063ad6`; K27–K30 |
| 16 Ara 17:21 | **İ9** React arayüzü, belirsizlik ve karar modülü | Arayüz iskeleti, veri modelleri | `aa11839`, `8572ebc`; K31, K32 |
| 16 Ara 18:02 | **İ10** ilk üç modül etkileşimli | Üretici, kantar, kalite (M1–M3) | `f6c3a4a`, `414bbdf`, `5b8775e`; K33–K36 |
| 18 Ara 11:43–15:51 | "Evet, yapıyı hazırla" / "Onaylıyorum" / "Evet, commit et" döngüsü | Fiyat, avans/kesinti, ödeme, depo, rapor (M4–M8); SQLite (V1–V3) | `a1ed9bb` … `f9f59d6`; K37–K43 |
| 18 Ara 15:52–19:35 | "sen yap", "Evet, sor", **"bu soruları hepsini mantıklı bir şekilde sen cevapla"**, "A seçeneği" | Savunma rehberi, fiş durum tablosu, API belgesi | `f737b8c`, `1c9818b`, `ab50190`; K44, K45 |
| 18 Ara 19:37 | **İ11** ders slaytları (Hafta 3–9): "ödevim bunları da desteklesin kusursuz olsun" | Kapsam ve senaryolar, durumlar ve sözleşmeler, mimari, ADR, kabul kriterleri | `851ef86`, `ffbcd0d`; K46–K48; S24–S34 |
| 18 Ara 22:56 | "Savunma provası yap", "sen cevapla" (×8) | Savunma soru bankası; "en büyük avans önce" boşluğu bulundu | `e27ab4c`, `2a5d790` |
| 19–20 Ara | "devam et" (×12), "ben devam et demeden sen devam et" | Kural bozma taraması (66 bozma), kara kutu testleri, test saati | `d998f8b` … `7a759e2`; K49 |
| 20 Ara 17:44 | "ne eklenebilirse ekle ödev çok güzel ve eksiksiz olsun" | Bağımsız doğrulama paketi; **iki gerçek hata bulundu ve düzeltildi** | `d451162`; K50 |
| 20 Ara 19:16 | "buna promptlar ekle", "en güzel şekilde sen yap" | Bu belge | — |
| 20–21 Ara | "site eksiksiz … pdflere uygun", "daha göz alıcı …", "hocaya çalışır bir uygulama olarak göstermem için yardımcı ol" | Ara teslim sayfası, OpenAPI, tema, Windows `.exe` paketi | `cece579`, `391f191`, `a865af5`; K51–K53 |
| 21 Ara | "sitenin bizim giriş yapacağımız kısımları geliştir", "ikisi birden", "daha kapsamlı ve donanımlı olsun" | Giriş ve roller; kullanıcı yönetimi, kalıcı İşlem Günlüğü, giriş sınırı | `added95`, `2d847b8`; K54, K55; S35, S36 |
| 21 Ara | "tasarımını biraz daha özenli yap … abartı durmasın", "gece modu oluşturmak istemiyorum ama … oranlı olsun" | Ortak sayfa başlığı, eşit yan sütun, taşmayan tablolar | `52c09c5`, `3bc8876` |
| 21 Ara | "giriş yaparken parola yanlış diyo", "kendimi yönetici olarak giriş yapamıyorum" | Giriş ekranı yol gösterir; sunucu yokken açık uyarı (neden: sunucu kapanmıştı) | `2b98f44`, `5ebec3b` |
| 21 Ara | "ödevin özellik açısından kusursuz olması için son özellikleri ekle" → asistan AÇIK konuları listeledi, **"Yalnız CSV ekle"** | Günlük yedek (GİO-05, karar gerektirmiyordu); raporların CSV'si; öteki AÇIK konular bilerek bırakıldı | `5ebec3b`, `996f009`; K56, K57; S37 |
| 21 Ara | "giriş ekranları çok eksik projenin tasarımını tamamla" | Giriş ekranı: kart içinde form, simgeli alanlar, "Parolamı unuttum" yönlendirmesi, API göstergesi, fıstığın yolu ve güvenceler, yönetici kartı öne çıkar; iş kuralı değişmedi | K52 devamı |
| 21 Ara | "sitenin görünümünde de değişiklikler yap" | Sığan kenar çubuğu (etkin sayfa şeridi), ayrışan "Kurallar / Parametreler" panelleri, tablo başlık zemini, ince kaydırma çubukları, sayfa alt bilgisi; iş kuralı değişmedi | K52 devamı |
| 21 Ara | "giriş … parola yanlış … benim bilgilerimle yönetici yap" | Kullanıcılar ekranından öğrencinin kendi yönetici hesabı açıldı (parolayı kendisi seçti); örnek hesaplar ve kod değişmedi | — |
| 21 Ara | "sıfır yazan yerler … dolu dolu gözüksün değerler gir" | `npm run ornek-veri`: kurgusal kayıtları gerçek iş akışlarıyla (HTTP) giren, tekrar çalıştırılabilir betik; hesap yok (K32) | K24 |
| 21 Ara | "zeynep aslanı yönetici yapmışsın beni yapar mısın" | Örnek yönetici hesabının (`yonetici`) adı öğrencinin adı oldu (`TaslakKullanicilar`); giriş bilgisi aynı | — |
| 21 Ara | "yönetim kısmı ana ekranda yok ki" | Pano'ya yalnız Yöneticiye görünen Yönetim bölümü: kullanıcılar, son işlem, son yedek (API'den) | K55, K56 |
| 21 Ara | "programın çalışmayan bir kısmı kalmasın" | Uçtan uca tarama: Maven testleri, kara kutu paketi (72/73, 1 bilerek atlanır), arayüz testleri, 16 belge, her sayfa, her form ekrandan, rol kısıtları, .exe (denetim açık). Düzeltilen: örnek veri betiği boş veritabanında bugünkü tartımları atlıyordu; "Bitir" ileri tarihli oranda hatalı tarih öneriyordu; olmayan adres için düzgün sayfa | — |
| 22 Ara | "kabul kriterleri, er diyagramları ve kapsam diyagramı kullanarak bi de pdf te istenilenlere göre rapor hazırla" + "güzel bir raporum olsun hocaya göstericem" + "uygulamadan ayrı rapor olcak" | Ders slaytlarından Hafta 9 ara teslim kontrol listesi çıkarıldı; ona göre 12 bölümlük, 22 sayfalık PDF rapor (kapsam diyagramı, 84 kriterden seçilmiş Verilen/Olduğunda/O zaman kartları, sınır tabloları, `sema.sql`'den ER diyagramları, durum makinesi, C4, ADR, belirsizlik, doğrulama sonuçları); yazarken eskimiş üç belge satırı düzeltildi | K58 |
| 22 Ara | "yeşil temalı olmasın tam biraz düzenle" | Rapor lacivert-gri resmî temaya geçti (kapak beyaz zemin, solda lacivert şerit); çizim boyutları ayarlandı, yarım boş sayfa ve bölünen tablo kalmadı (21 sayfa) | K58 |
| 22 Ara | "raporda eksik bir şey kalmasın en güzel şekilde hazırla yeşil fıstık temalı olsun ya" | Rapor yeşil fıstık temasına döndü (logolu kapak, özet sayılar); eklenenler: 35 hücreli geçiş tablosu, C4 bağlam çizimi, rol-yetki tablosu, 6 ekran görüntüsü, Ek A–C (docs'tan her üretimde okunur: 84 kriter, 37 belirsizlik, 48 uç nokta), Ek D kaynakça; MİMARİ'de eskimiş iki satır (bağlamda Yönetici yok, "yetki AÇIK") düzeltildi | K58 |
| 22 Ara | "projeyi son kez kontrol et ve eksiksiz tamamla" | Son tarama: Java 325 test metodu, `dogrula` 73 test (0 başarısız), arayüz 17/17, derleme, paket ve `.exe` duman testi (401/403 dahil) geçti. Eskimiş sayılar düzeltildi (ARA_TESLIM, Savunma Rehberi, Soru Bankası, KARARLAR: S1–S37, 48 uç nokta, 73 test); kök `README.md` eklendi | K58 |
| 22 Ara | "bana rapor hazırladın ya onu hocaya sunmam için 10 dakıkalık bir pdf ver ki çalışayım" | Sunum çalışma notu `rapor/Siirt_Fistigi_Sunum_Notu.pdf` (8 sayfa; `npm run sunum`): 9 bölümlük 10 dakikalık plan, konuşma metinleri, ezber sayıları, demo adımları, 12 soru-cevap | K58 |
| 22 Ara | "gerekli kodların önemli kısımlarını rapora ekleyip bi daha at" | Rapora 12. bölüm: 9 başlıkta önemli kod parçaları, her üretimde kaynak dosyalardan okunur (34 sayfa); sunum notunun sayfa numaraları güncellendi | K58 devamı |
| 22 Ara | "10 dakikada sunabileceğim bir sunum … hoca sunumu da görücek ona göre" | Yansıtılan 10 slayt `rapor/Siirt_Fistigi_Slaytlar.pdf` (`npm run slayt`); konuşma metni ve yedek plan ayrı notta kaldı, not slayt numaralarına bağlandı | K58 devamı |
| 22 Ara | "ödevime uygun açıklayabileceğim güzel bir slayt yap" + "slayta mutlaka kapsam ve durum diyagramları ekle yaklaşık bir 15 sayfa olsun" + "konuşma biçimimi slaytta gösterme" | Slaytlar baştan yapıldı (konuşma dili yalnız notta): 15 slayt, düzenlenebilir PowerPoint + PDF, tek fişin kantardan ödemeye yolu; kapsam, durum ve ER diyagramları; konuşma notu yeni numaralara bağlandı | K58 devamı |
| 22 Ara | "hoca bana dedi ki … projenin github linkini at" + "Evet, eşitle" | Proje GitHub'a yüklendi; rapor ve slaytlardaki kapsam diyagramı belgelerle aynı 13 dış varlığa getirildi ("fiyat belirleyen" ayrı gösterildi, S22) | K58 devamı |

---

## 3. Yönlendirici istemler (metinleri)

Metinler kısaltılmadan, yazıldığı gibi alıntılanmıştır; yalnız
biçimlendirme (madde işaretleri) korundu. Her birinin altında **ne
üretildiği** ve **istemde ne eksik kaldığı** yazar.

### İ1 — Proje tanımı ve çalışma kuralları (12 Ara 20:41)

> PROJE: Siirt Fıstığı Alım ve Üretici Ödeme Sistemi.
> Bir alım firması ya da kooperatif, üreticilerden fıstık teslim alıyor ve
> onlara ödeme yapıyor. Sistemin kapsadığı konular: 1. Üretici kaydı
> 2. Kantar tartımı 3. Kalite sınıflandırması 4. Günlük fiyat 5. Avans ve
> kesintiler 6. Ödeme 7. Depo stoku 8. Raporlama
>
> DERSİN DEĞERLENDİRDİĞİ ŞEYLER (Brooks'un özsel zorlukları):
> - Karmaşıklık: Belirsiz problem tanımından doğru soruları sorup gereksinim çıkarmak
> - Uyum: Bize verilen sabit arayüz sözleşmesine ve dış kurallara birebir uymak
> - Değişkenlik: Hafta 11'de habersiz bir değişiklik talebi gelecek; yapı buna dayanıklı olmalı
> - Görünmezlik: Gizli kabul testleri olacak; doğruluğu testlerle kanıtlamalıyız
> - Sorumluluk (Naur): Sözlü savunmada kodu canlı değiştirip her kararı açıklayabilmeliyim
>
> ÇALIŞMA KURALLARI:
> - Her şeyi hiç bilmeyen birine anlatır gibi, adım adım anlat.
> - Belirsiz bir nokta görürsen KENDİN VARSAYIM YAPMA. Önce bana sor ya da
>   varsayımı açıkça "VARSAYIM:" diye işaretle.
> - Kod yazarken her dosyanın ne işe yaradığını ve neden öyle tasarlandığını açıkla.
> - Bir seferde tek bir adım yap, sonra benim onayımı bekle.
> - Para hesaplarında float kullanma (kuruş hatası olur), Decimal ya da tam sayı kuruş kullan.

- **Üretilen:** `CLAUDE.md`'deki çalışma kuralları; bütün proje boyunca her
  belirsiz nokta için etiket kuralı ([K26](KARARLAR.md#k26)).
- **İstemde yoktu:** sekiz konunun hiçbirinin kuralı. "Ödeme"nin ne zaman
  yapıldığı, neyin düşüldüğü, fiyatın hangi günden alındığı yazmıyor; bunlar
  [S7](BELIRSIZLIK_KAYDI.md#s7), [S9](BELIRSIZLIK_KAYDI.md#s9),
  [S11](BELIRSIZLIK_KAYDI.md#s11) vb. oldu.

### İ2 — Teknoloji ve ilk kararlar (12 Ara 20:44)

> TEKNOLOJİ: C# + .NET (ASP.NET Core Web API), veritabanı ve test aracı Adım 2'de seçilecek
>
> ALINAN KARARLAR:
> - K1: Dil ve çatı C# + .NET. Para tutarları her yerde `decimal` tipinde
>   tutulacak, `double` ve `float` hiç kullanılmayacak.
> - K2: Kod içindeki isimler Türkçe olacak (Uretici, KantarFisi, GunlukFiyat...).
>   Türkçe karakter kullanılmayacak (ı→i, ş→s, ğ→g, ü→u, ö→o, ç→c).
> - K3: Arayüz sözleşmesi henüz verilmedi.
> - K4: Proje kullanıcının bilgisayarındaki bir klasörde duracak.

- **Üretilen:** [K1](KARARLAR.md#k1)–[K4](KARARLAR.md#k4). K1'in dil kısmı
  sonra İ8 ile değişti (Java); "para `double` değil" kısmı hiç değişmedi.

### İ3 — Para saklama, test, saat, karar dosyaları (12 Ara 20:46)

> Adım 2 değerlendirmem:
>
> 1. Sürüm: .NET 10 SDK'yı kuracağım. (Dersin sürüm şartı yok.)
>    Projeye global.json ekle ve SDK sürümünü 10.0'a sabitle; hocanın
>    bilgisayarında farklı sürümle derlenmesin. Kurulumdan sonra
>    `dotnet --list-sdks` çıktısını sana vereceğim.
>
> 2. K5'i şu değişiklikle kabul ediyorum:
>    K5: İş kuralları ve tüm para hesapları C# kodunda `decimal` ile yapılır.
>    Veritabanında para alanları kuruş cinsinden tam sayı (long/INTEGER)
>    saklanır; dönüşümü EF Core value converter yapar. Böylece SQLite'ta
>    toplama/sıralama da çalışır. Yuvarlama kuralı henüz belirsiz;
>    VARSAYIM olarak işaretle ve tek bir yerde (bir yardımcı sınıfta) topla.
>
> 3. Test: xUnit + WebApplicationFactory kabul. Ek kurallar:
>    K6: API testleri EF InMemory değil, bellek içi SQLite
>    ("DataSource=:memory:") kullanır.
>    K7: Kod DateTime.Now'u doğrudan çağırmaz, TimeProvider kullanır;
>    testlerde tarih sabitlenebilir.
>
> 4. Kararları hafızada değil dosyada tut: proje kökünde CLAUDE.md
>    (çalışma kuralları + karar özeti) ve docs/KARARLAR.md oluştur.
>    Her karar için: numara, karar, gerekçe, tarih, hangi Brooks
>    zorluğuyla ilgili olduğu. Açık sorular da ayrı bir bölümde dursun.
>
> 5. Adım 1'deki iş kuralı soru listesini docs/SORULAR.md dosyasına yaz
>    (henüz yazmadıysan), hocaya iletebileyim.
>
> Bunlardan sonra Adım 3'e (klasör ve proje yapısı) geçebilirsin.
> Kodu yazmadan önce yapıyı açıkla ve onayımı bekle.

- **Üretilen:** [K5](KARARLAR.md#k5)–[K8](KARARLAR.md#k8), `docs/KARARLAR.md`.
  K7 (saat dışarıdan verilir) sonradan iki hatanın bulunmasını sağladı: gece
  yarısı hatası ve [K49](KARARLAR.md#k49)'daki saat taraması.
- **İstemde yoktu:** yuvarlamanın *hangi seviyede* yapılacağı (fiş başına mı,
  toplamda mı) → [S9](BELIRSIZLIK_KAYDI.md#s9).

### İ4 — İş akışlarının yeri, `Para` tipi, git (12 Ara 20:49)

> Adım 3 değerlendirmem:
>
> 1. Proje adları Türkçe kalsın, Veri katmanı ayrı kalsın. Onaylıyorum.
>
> 2. Eksik olan şu: Birden çok adımlı iş akışları (örn. "ödeme yap": fişleri
>    oku → avansları bul → hesapla → kaydet → avansları kapat) hangi projede
>    duracak? Yazmadan önce "ödeme yap" akışını örnek alıp hangi sınıfın hangi
>    projede ne yaptığını göster. Kural:
>    K9: API uç noktalarında hiçbir hesap veya iş kararı bulunmaz; her iş kuralı
>    bir Cekirdek testiyle doğrulanabilir olmalıdır.
>
> 3. K10: Para tutarları düz decimal değil, Cekirdek'te `Para` adlı
>    readonly record struct ile temsil edilir (içinde decimal; yuvarlama ve
>    toplama bu tipte). Kuruş converter'ı YALNIZCA Para tipine uygulanır.
>    Ağırlık, oranlar (nem, fire %) ve birim fiyat (TL/kg) Para değildir;
>    bunların ondalık hassasiyeti S9 cevaplanana kadar VARSAYIM olarak
>    işaretlensin.
>
> 4. K11: Adım 4'te projeleri oluşturmadan önce git init yap ve .gitignore ekle
>    (bin/, obj/, *.db, .vs/). Her adım sonunda anlamlı mesajla commit önerisi
>    yap; commit'i ben onaylayacağım.
>
> 5. K9–K11'i docs/KARARLAR.md ve CLAUDE.md'ye ekle.
>
> Bunları güncelledikten sonra 2. maddedeki akış açıklamasını göster,
> onayımdan sonra Adım 4'e geç.

- **Üretilen:** [K9](KARARLAR.md#k9)–[K11](KARARLAR.md#k11). K9 ("API'de hesap
  yok") projenin en çok sınanan kuralı oldu; mimarinin ([K48](KARARLAR.md#k48))
  temeli.

### İ5 — Fiyat kuralının yeri, `Agirlik`, sözlük, kesinti parametreleri (12 Ara 20:52)

> Akış tasarımını ve K12'yi onaylıyorum. Dördüncü katman gerekmez, katılıyorum.
> K12'yi işlemeden önce şu düzeltmeleri yap:
>
> 1. Akışın 3. adımı (FiyatlariGetir(fis tarihleri)) iki iş kararını sessizce
>    veriyor. Bunları VARSAYIM olarak işaretle ve SORULAR.md'ye ekle:
>    - Fiyat teslim (fiş) tarihine mi, ödeme tarihine mi göre alınır?
>    - Fiyat kalite sınıfına göre değişir mi? (sınıf başına fiyat / katsayı / yok)
>    Kodda bu seçim tek bir yerde (bir "fiyat belirleme" kuralında) dursun ki
>    cevap gelince yalnızca orası değişsin.
>
> 2. K13: Para gibi ağırlık da ayrı bir tip olsun: Agirlik (readonly record
>    struct, kg, 3 ondalık). Veritabanında gram cinsinden long saklanır.
>    Sebep: depo stoku bir kg toplamı; decimal SQLite'ta metin olarak
>    saklanırsa Sum() hata verir. Oranlar da veritabanında ölçeklenmiş tam
>    sayı olarak saklansın (2 ondalıklı yüzde → ×100 long). Her tipin
>    kendi converter'ı olsun.
>
> 3. Yuvarlamanın hangi seviyede yapıldığını netleştir: fiş başına mı,
>    ödeme toplamında mı? Kesintiler fiş başına mı, toplamda mı? Seçtiğin
>    şeyi VARSAYIM olarak yaz ve S9'a ekle. Bu ikisi kuruş farkı yaratır.
>
> 4. İsim çakışması: alan dilinde "depo" fıstık ambarı demek (depo stoku).
>    Veri erişim arayüzlerinde "Deposu" ekini kullanma; "...Kayitlari"
>    kullan (örn. IKantarFisiKayitlari). Sözlüğü CLAUDE.md'ye ekle:
>    depo = ambar, kayitlar = veri erişimi.
>
> 5. K14: Kesinti türleri ve oranları koda sabit yazılmaz; geçerlilik
>    tarihli bir parametre yapısından okunur (oran, başlangıç tarihi,
>    bitiş tarihi). SORULAR.md'ye ekle: "Hangi yasal kesintiler (ör.
>    stopaj, borsa tescil ücreti) ve firma kesintileri uygulanacak,
>    oranları ne, neye göre hesaplanır?"
>
> Bunları dosyalara işle, değişen akış şemasını kısaca göster, sonra
> Adım 4'e geç.

- **Üretilen:** [K12](KARARLAR.md#k12)–[K14](KARARLAR.md#k14), sözlük
  (depo / kayitlar), `FiyatBelirlemeKurali` (fiyat seçimi tek yerde).
  Belirsizlikler: [S6](BELIRSIZLIK_KAYDI.md#s6), [S7](BELIRSIZLIK_KAYDI.md#s7),
  [S8](BELIRSIZLIK_KAYDI.md#s8).
- **Not:** Bu istem, asistanın önerdiği akışta **sessizce verilmiş iki iş
  kararını** yakaladı. Kararlar dosyaya yazılmasaydı bu farkındalık
  kaybolurdu. Ölçülmüş karşılığı: fiyatın gün kuralı değişirse 3 dosya
  değişir ([Savunma Rehberi](SAVUNMA_REHBERI.md), Prova 3).

### İ6 — Hesap zinciri, `BirimFiyat`, avans fazlası (12 Ara 21:12; 21:18'de aynı metin tekrar gönderildi)

> .gitignore eklerini, main dal adını ve commit mesajını onaylıyorum.
> Commit'ten önce şunları işle:
>
> 1. Akışta ağırlık düşümleri eksik. Hesap zinciri şöyle olmalı:
>    brüt kg → (dara, nem, yabancı madde/fire düşümleri) → net kg
>    → net kg × birim fiyat → fiş brüt tutarı → para kesintileri
>    → avans mahsubu → net ödeme.
>    Ağırlık düşümleri (Agirlik üzerinde) ve para kesintileri (Para üzerinde)
>    ayrı kavramlar ve ayrı hesaplayıcılar olsun (örn. NetAgirlikHesaplayici,
>    KesintiHesaplayici). Net ağırlık fiş oluşurken mi, ödeme sırasında mı
>    hesaplanıp saklanıyor? Önerini VARSAYIM olarak yaz; düşüm kurallarını
>    SORULAR.md'deki ilgili soruya bağla (yoksa yeni soru aç).
>
> 2. BirimFiyat tipini ekle (TL/kg, 2 ondalık VARSAYIMı, veritabanında
>    kuruş/kg long). Agirlik × BirimFiyat → Para çarpımı ve yuvarlama tipin
>    içinde tanımlansın. K13'teki açık noktayı kapat.
>
> 3. S6 ile S14 iki farklı tarih kullanıyor (fiyat: teslim, kesinti: ödeme).
>    Birbirlerine referans versinler, hocaya birlikte sorulsun.
>
> 4. "Avans net alacaktan büyükse" durumu için VARSAYIM yaz (önerim: net
>    ödeme 0, kalan avans açık kalır ve sonraki ödemede mahsup edilir) ve
>    bekleyen VARSAYIMlar tablosuna ekle.
>
> Bunlardan sonra commit'i yap. .NET 10'u kurduğumda list-sdks çıktısını
> göndereceğim, Adım 4'e oradan devam ederiz.

- **Üretilen:** [K15](KARARLAR.md#k15), [K16](KARARLAR.md#k16) (hesap
  zinciri; sözlükteki **düşüm ≠ kesinti** ayrımı),
  [S10](BELIRSIZLIK_KAYDI.md#s10), [S14](BELIRSIZLIK_KAYDI.md#s14) ↔
  [S7](BELIRSIZLIK_KAYDI.md#s7) bağı.
- **Not:** K16 zinciri, bağımsız doğrulama paketinin kâhininde
  (`dogrulama/kahin.mjs`) ayrıca, Java'dan bağımsız olarak yeniden yazıldı
  ([K50](KARARLAR.md#k50)).

### İ7 — Ders ilkeleri ve sekiz modül (16 Ara 15:58)

> BMH-405 Yazılım Mühendisliği dersi (Hafta 1–4) kapsamındaki "Siirt Fıstığı
> Alım ve Üretici Ödeme Sistemi" dönem projesi için bir web uygulaması (ve
> dokümantasyon/çalışma arayüzü) inşa et.
>
> **1. Ders ve Mühendislik Prensipleri (Hafta 1–4)**
> - Öz vs. Araz (Brooks): Kod yazmanın ucuzladığını, asıl değerin kavramsal
>   yapıyı doğru kurmak, belirsizlikleri gidermek ve varsayımları görünür
>   kılmak olduğunu merkeze al. Belirsiz kuralları kafandan uydurup sessizce
>   varsayıma dönüştürme; eksik/muğlak yerleri "AÇIK" veya "VARSAYIM
>   (DOĞRULANMALI)" olarak açıkça işaretle.
> - Teori ve İzlenebilirlik (Naur / Lehman): Her iş kuralının ve
>   ekranın/modülün gerçek dünyadaki karşılığını ("dünyayla eşleme") ve
>   gerekçesini ("neden") net biçimde göster. Sistemin E-türü (değişime açık)
>   bir yapı olduğunu göz önünde bulundur.
> - Gereksinim Mühendisliği (Hafta 4): İşlevsel / İşlevsel Olmayan / Kısıt
>   ayrımı; katmanlı paydaş analizi (Sistem İşletenler, Doğrudan
>   Etkilenenler, Geniş Çevre) ve çatışmalar; Kano ve MoSCoW; 6 türde
>   Belirsizlik Avı (Sözcüksel, Yapısal, Kapsam, Gönderim, Muğlaklık,
>   Eksiklik) ve her kayıt için ID, ilgili ifade, tür, olası yorumlar,
>   senaryo sorusu, durum, karar/kaynak; muğlak ifadeleri ("hızlı", "uygun",
>   "kullanıcı dostu") ölçülebilir hâle getirme.
>
> **2. Proje Alanı Modülleri:** Üretici Kaydı, Kantar Tartımı, Kalite
> Sınıflandırması, Günlük Fiyat, Avans ve Kesintiler, Ödeme ("henüz
> netleşmemiş kurallar açıkça işaretlenmeli"), Depo Stoku, Raporlama.
>
> **3. İstenen Çıktı:** önce mimari ve modül planı; uygulama içinde hem
> operasyonel ekranlar hem Gereksinim & Belirsizlik Kaydı görünümü;
> "Emin olmadığın iş kurallarını uydurmak yerine Belirsizlik Kaydı'na
> ekleyerek müşteriye sorulacak güçlü, senaryo temelli soruları listele."
>
> **4. Ek Girdiler:** [Problem tanımı belgesindeki maddeleri / notları buraya
> ekle] [Müşteri Saati 1 ve devamında alınan yanıtları/kararları buraya ekle]

*(2. bölümdeki modül açıklamaları kısaltıldı; listenin kendisi tamdır.)*

- **Üretilen:** [Gereksinimler](GEREKSINIMLER.md) (23 işlevsel, 9 işlevsel
  olmayan, 9 kısıt), [Paydaşlar](PAYDASLAR.md),
  [Önceliklendirme](ONCELIKLENDIRME.md), [Belirsizlik Kaydı](BELIRSIZLIK_KAYDI.md)
  (S1–S21, 6 tür), etiket kuralı ([K24](KARARLAR.md#k24)–[K26](KARARLAR.md#k26)).
- **İstemde yoktu:** 4. bölümdeki iki yer tutucu **boş kaldı**: problem
  tanımı belgesi ve müşteri cevapları hiç gelmedi. Bu yüzden belirsizliklerin
  tamamı bugün de AÇIK (Bölüm 4).

### İ8 — Dil değişikliği (16 Ara 16:07)

> bundan önce kodları java diliyle yaz

- **Üretilen:** C# projeleri kaldırıldı; Java 21 + Spring Boot + Maven
  (J1–J4), C#→Java karşılık tablosu ([K27](KARARLAR.md#k27)–[K30](KARARLAR.md#k30)).
- **Not:** Yedi kelimelik bir istem, o güne kadarki bütün kodu değiştirdi.
  Kararlar ise **dosyada** tutulduğu için (İ3, 4. madde) hiçbiri kaybolmadı:
  `decimal` → `BigDecimal`, `TimeProvider` → `Clock`, EF converter → değer
  tipinin kendi dönüşümü olarak taşındı. Hafta 11 değişiklik talebine
  hazırlığın ilk canlı provası buydu.

### İ9 — Arayüz iskeleti (16 Ara 17:21)

> "Siirt Fıstığı Alım ve Üretici Ödeme Sistemi" için modern, modüler bir web
> uygulaması geliştireceğiz (React + TypeScript + Tailwind CSS frontend ve
> yerel çalışabilir mock/SQLite veya JSON tabanlı bir API katmanı; kurulumu
> hızlı ve tek komutla ayağa kalkacak şekilde tasarla).
>
> Ancak kod yazmaya başlamadan önce şu mühendislik kurallarına kesinlikle uy:
> 1. Eksik veya belirsiz iş kurallarını (ör. aynı üreticinin aynı gün iki
>    kez teslimat yapması, tartımdan sonra günlük fiyatın değişmesi, avans
>    mahsuplaşma sırası, kalite fire/kesinti oranları vb.) kafandan uydurup
>    sessizce koda gömme.
> 2. Her belirsiz kuralı sistem içinde görünür bir "Belirsizlik & Karar
>    Kaydı (Specification & ADR)" modülünde tut. Varsayılan olarak
>    çalıştırdığın her kuralı UI'da `[VARSAYIM]` veya `[AÇIK KARAR]`
>    etiketiyle işaretle ve hangi parametrenin ileride değişebileceğini
>    (Lehman E-türü sistem prensibi) yapılandırma (config/rule engine)
>    katmanına ayır.
>
> İlk adım olarak:
> - Klasör yapısını ve veri modellerini (Producer, WeighingTicket,
>   QualityGrade, DailyPrice, AdvanceDeduction, Payment, WarehouseStock,
>   UncertaintyLog) oluştur.
> - PDF/ders kapsamındaki 8 ana modül + "Gereksinim & Belirsizlik Kaydı"
>   sekmesini içeren ana Dashboard ve navigasyon yapısını ayağa kaldır.
> - Henüz karmaşık iş mantığını tahmin etme; önce temiz arayüz iskeletini,
>   tip tanımlarını ve gerçekçi Siirt fıstığı alım senaryolarına uygun örnek
>   verileri hazırla.

- **Üretilen:** `arayuz/` (React + TypeScript + Tailwind), 9 sekme,
  `npm run gelistir` ([K31](KARARLAR.md#k31)); veri modelleri
  ([Veri Modeli](VERI_MODELI.md)).
- **İstemle çelişen ve kayda geçen iki nokta** ([K32](KARARLAR.md#k32)):
  - İngilizce model adları K2 (Türkçe isimler) ile çelişiyordu; Türkçe
    kaldı, eşleme belgede.
  - `AdvanceDeduction` iki ayrı kavramı birleştiriyordu: avans (üreticiye
    verilen para) ve kesinti (yasal oran). İkiye ayrıldı (`Avans`,
    `KesintiParametresi`).
  - "Mock" veri yerine her hesap gerçek iş kuralından ([K24](KARARLAR.md#k24)).

### İ10 — İlk üç modül (16 Ara 18:02)

> Şimdi uygulamanın ilk 3 operasyonel modülünü etkileşimli hale getir:
>
> 1. Üretici Kaydı (`/producers`): Üretici ekleme, arama, filtreleme ve
>    detay görüntüleme. Alanlar: Ad-Soyad / Ünvan, TC/Vergi No, Telefon,
>    Köy/Bölge, IBAN, Kayıt Türü (Üretici / Tüccar / Ortak vb. — belirsizse
>    `[VARSAYIM]` notuyla seçilebilir yap). Üreticinin geçmiş teslimatları,
>    toplam avans borcu ve net alacak özeti tek kartta görünsün.
> 2. Kantar Tartımı (`/weighing`): Üretici seçimi, araç plakası/parti no,
>    Brüt Ağırlık (kg), Dara (kg) girişi ile otomatik Net Ağırlık (kg)
>    hesaplama. Tarih-saat damgası ve durum akışı (`Tartıldı` -> `Kalite
>    Bekliyor` -> `Fiyatlandı` -> `Ödemeye Hazır`). Dikkat: Aynı üreticinin
>    aynı gün birden fazla tartım yapması durumunu destekle ve bu kuralın
>    müşteri onayına tabi olduğunu ekranda bilgi notu olarak göster.
> 3. Kalite Sınıflandırması (`/quality`): Bekleyen kantar fişlerine kalite
>    sınıfı atama (ör. 1. Sınıf Ana Çıtlak, 2. Sınıf, Kavlak, İç Fıstık,
>    Boş/Çürük oranı, Nem oranı vb.). Kalite kriterlerinin ağırlık/fiyat
>    çarpanlarını veya fire kesintisini sabit kodlamak yerine `Kurallar /
>    Parametreler` üzerinden okunabilir yap.
>
> Her modülde form doğrulamalarını ekle ve yapılan her işlemin hangi veri
> modelini nasıl güncellediğini kullanıcıya açıkça göster.

- **Üretilen:** M1–M3; `KimlikNo`/`Iban`/`Telefon` kuralları
  ([K34](KARARLAR.md#k34)); iki aşamalı net ve fiş durum geçmişi
  ([K35](KARARLAR.md#k35)); `IslemOzeti` ("hangi model nasıl güncellendi",
  [K33](KARARLAR.md#k33)).
- **İstemde eksik ya da çelişkili olan, kapatılan:**
  - Durum akışında kalite ile fiyat arasında bir durum yoktu; kalite analizi
    bitmiş ama fiyatlanmamış fiş için `KALITE_BELIRLENDI` eklendi
    ([K36](KARARLAR.md#k36)), geçişler açık tabloya bağlandı
    ([K44](KARARLAR.md#k44)).
  - "Fiyat çarpanı / fire kesintisi" müşteri bilgisi olmadan uydurulmadı:
    modelde yok, ekranda AÇIK ([S6](BELIRSIZLIK_KAYDI.md#s6),
    [S17](BELIRSIZLIK_KAYDI.md#s17)).
  - Aynı gün birden çok tartım → [S15](BELIRSIZLIK_KAYDI.md#s15); plaka/parti
    no → [S25](BELIRSIZLIK_KAYDI.md#s25).

### İ11 — Ders slaytları (18 Ara 19:37)

> (Hafta 3–9 sunumlarının yedi dosyası eklendi)
> bunlar pdfler. ödevim bunları da desteklesin kusursuz olsun

- **Üretilen:** her haftanın teslim parçası ayrı belge oldu:
  [Kapsam ve Senaryolar](KAPSAM_VE_SENARYOLAR.md) (Hafta 5),
  [Kabul Kriterleri](KABUL_KRITERLERI.md) (Hafta 5),
  [Durumlar ve Sözleşmeler](DURUM_VE_SOZLESMELER.md) (Hafta 6),
  [Mimari](MIMARI.md) (Hafta 7–8), ADR-001…006 (Hafta 9, [K48](KARARLAR.md#k48)).
  Belgeleri yazarken çıkan yeni belirsizlikler S24–S34 oldu.
- **Not:** "kusursuz" ölçülebilir bir hedef değil (Hafta 4, Muğlaklık
  türü). Ölçülebilir karşılıkları seçildi: 84 kabul kriterinin 84'ü testli;
  66 bilinçli bozmanın 65'i yakalanıyor; dışarıdan görülebilen 48 bozmanın
  48'ini bağımsız paket yakalıyor.

---

## 4. "Sen cevapla": yetki devredilen sorular

On dört istemde iş sorularının cevabı asistana bırakıldı:

- "bu soruları hepsini mantıklı bir şekilde sen cevapla"
- "bu soruları doğru şekilde sen cevapla"
- savunma provasında sekiz kez "sen cevapla"

**Risk:** Asistan bir iş kuralını "cevaplarsa" bu bir müşteri kararı gibi
görünür, ama değildir. Hafta 3'ün uyarısıyla: LLM belirsizliği **sessizce**
kapatır.

**Uygulanan kural:**

- Asistanın verdiği her iş cevabı **VARSAYIM (DOĞRULANMALI)** etiketiyle
  ve tek bir yerde koda girdi ([Bekleyen VARSAYIMlar](KARARLAR.md#bekleyen-varsayimlar-kodda-tek-yerde)).
- İlgili S kaydı **AÇIK** kaldı; hiçbiri "ÇÖZÜLDÜ" yapılmadı.
- Her S kaydına bir "LLM'in sessiz varsayımı" satırı eklendi (`497e631`).
  Bu satır, bir yapay zekânın bu konuda sormadan ne yapacağını yazar, ki
  kabul testleri tam o noktayı sınasın.

**Ölçüm (20 Ara 2026):** Belirsizlik Kaydı'nda 34 kayıt var; **34'ü de
AÇIK**. Müşteri ya da hoca cevabı gelince ilgili kayıt "ÇÖZÜLDÜ" olur,
kaynağı yazılır ve VARSAYIM'ın durduğu tek yer değişir.

Savunma provasındaki "sen cevapla" cevapları ise iş kuralı değil, sözlü
savunma için örnek anlatımdır. Bunlar [Savunma Soru Bankası](SAVUNMA_SORU_BANKASI.md)'na
girdi; öğrencinin kendi cümleleriyle tekrar anlatması beklenir (Naur).

---

## 5. Asistanın ürettiğine nasıl güvenildi?

Kodu ve testleri aynı kaynak (asistan) yazdı. Hafta 1 bunun tehlikesini
söyler: testler kodun yanlış yorumunu paylaşabilir. Alınan önlemler ve
sonuçları:

| Önlem | Ne yakaladı? |
|---|---|
| Kabul örnekleri gereksinimlerden, sayısıyla yazıldı; testin adı kriterin numarasını taşır (`kabulOrnegi_gi…`) | Kriter–test eşlemesi denetlenebilir: 84 / 84 ([Kabul Kriterleri](KABUL_KRITERLERI.md)) |
| Kural bozma taraması: kodda bilerek 66 kural bozuldu | İlk ölçümde 6 bozma yakalanmadı; 5'i gerçek test boşluğuydu, kapatıldı ([Savunma Rehberi](SAVUNMA_REHBERI.md) §3) |
| Saatin dışarıdan verilmesi (İ3'teki K7) ve saat taraması | Gece 01:00–02:00 arası kırılan testler: gerçek bir hata ([K49](KARARLAR.md#k49)) |
| Bağımsız doğrulama paketi: başka dil (Node), ayrı hesap yöntemi (kâhin), yalnız HTTP, gerçek sunucu | İki gerçek hata: **açılışta çökme** ve **aynı anda iki yazmada 500**; ikisi de düzeltildi ([K50](KARARLAR.md#k50)) |
| Belge ile kodun eşitliğini bekleyen testler (`ApiSozlesmesiTest`) | Belge–kod farkları: [API Sözleşmesi](API_SOZLESMESI.md) §5 |

**Ders:** asistan hızlı yazar, ama hataları da aynı hızla ve emin bir dille
yazar. Her iki gerçek hata da (açılışta çökme, eşzamanlı yazma) asistanın
yazdığı 350'den fazla test geçerken vardı. Onları ancak koddan bağımsız
kurulmuş bir paket gördü.

---

## 6. Bu projeden istem yazımı için çıkarılan dersler

1. **İstem kısa, spesifikasyon uzundur.** 131 istemden 10'u içerik verdi.
   Ortaya 13 gereksinim belgesi, 50 karar ve 34 belirsizlik çıktı. İstem
   bir başlangıçtır, spesifikasyon değil.
2. **En değerli istemler düzeltme istemleriydi.** İ5 ve İ6, asistanın
   önerdiği akışta sessizce verilmiş kararları yakaladı ("fiyat hangi
   günün?", "düşüm ≠ kesinti"). Onay vermeden önce okumak, istem
   yazmaktan daha çok iş gördü.
3. **Kararlar dosyada tutulmalı, konuşmada değil.** İ3'teki "kararları
   hafızada değil dosyada tut" kuralı sayesinde dil değişikliği (İ8),
   arayüz değişikliği (Thymeleaf → React) ve veri katmanı değişikliği
   (bellek → SQLite) kayıpsız geçti.
4. **"Kusursuz", "en güzel", "eksiksiz" ölçülebilir değildir.** Asistan
   bunları sayıya çevirdiğinde işe yaradı: kriter kapsamı, bozma taraması,
   bağımsız paket.
5. **Yetki devri ≠ karar.** "Sen cevapla" ile gelen her iş cevabı VARSAYIM
   olarak kaldı. Karar, müşteriden ya da hocadan gelir (Bölüm 4).
6. **Asistana kendi işini sınatma; bağımsız bir yol kur.** Bölüm 5'teki iki
   gerçek hata, ancak koddan bağımsız bir test yoluyla bulundu.

---

## 7. Bu belge nasıl güncellenir?

Yeni bir yönlendirici istem verildiğinde:

1. Bölüm 2'ye bir satır eklenir: tarih, istem, ne üretildiği, commit ve K/S
   numaraları.
2. İstem uzunsa ya da kural veriyorsa metni Bölüm 3'e alıntılanır.
   Altına "Üretilen" ve "İstemde yoktu" yazılır.
3. İstem bir iş sorusunu asistana bırakıyorsa Bölüm 4'ün kuralı uygulanır:
   cevap VARSAYIM olur, S kaydı AÇIK kalır.

Hafta 11 değişiklik talebi ve müşteri cevapları geldiğinde de buraya
işlenir; böylece "hangi kod hangi isteğe cevap" sorusu savunmada tek
belgeden cevaplanır.
