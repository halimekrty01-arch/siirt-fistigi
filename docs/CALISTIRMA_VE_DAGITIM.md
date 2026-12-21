# Uygulamayı Çalıştırma ve Dağıtım

Bu belge uygulamanın **geliştirici bilgisayarı dışında** nasıl
çalıştırılacağını anlatır: hocaya göstermek, başka bir bilgisayara vermek,
aynı ağdan telefonla açmak, buluta koymak. Kararın gerekçesi:
[K53](KARARLAR.md#k53).

İçindekiler:

1. [Kısaca: hangi yol ne zaman?](#1-kısaca-hangi-yol-ne-zaman)
2. [Windows uygulaması (.exe) — önerilen](#2-windows-uygulaması-exe--önerilen)
3. [Aynı Wi-Fi'dan başka cihazla açmak](#3-aynı-wi-fidan-başka-cihazla-açmak)
4. [Java kurulu bilgisayarda tek dosya (.jar)](#4-java-kurulu-bilgisayarda-tek-dosya-jar)
5. [Bulut (internetten herkese açık adres)](#5-bulut-internetten-herkese-açık-adres)
6. [Nasıl çalışıyor?](#6-nasıl-çalışıyor)
7. [Sorun giderme](#7-sorun-giderme)

---

## 1. Kısaca: hangi yol ne zaman?

| Durum | Yol | Gereken |
|---|---|---|
| Hocanın / sınıfın Windows bilgisayarında göstermek | **SiirtFistik.exe** (§2) | Hiçbir şey; Java bile gerekmez |
| Kendi bilgisayarımda açıp hocanın telefonundan / bilgisayarından göstermek | Aynı Wi-Fi (§3) | İki cihaz aynı ağda |
| Java 21 kurulu herhangi bir bilgisayar (Windows, macOS, Linux) | **SiirtFistik.jar** (§4) | Java 21 |
| İnternetten bir bağlantı (link) vermek | Bulut (§5) | GitHub ve bulut hesabı |

Hepsinde aynı uygulama çalışır: sayfalar ve API **tek adresten** gelir,
`npm`, Vite ya da Maven gerekmez.

---

## 2. Windows uygulaması (.exe) — önerilen

**Hazırlama (bir kez, proje kökünde):**

```powershell
npm run paketle
```

Yaklaşık bir dakika sürer. Sonuç `dagitim/` klasöründedir:

| Dosya | Ne işe yarar |
|---|---|
| `dagitim/SiirtFistik-Windows.zip` | **Hocaya verilecek dosya** (USB bellek, e-posta, Drive). İçinde Java gömülü. |
| `dagitim/SiirtFistik/SiirtFistik.exe` | Aynı uygulamanın açılmış hâli; buradan da çalıştırılabilir. |
| `dagitim/SiirtFistik.jar` | Java kurulu bilgisayar için tek dosya (§4). |

**Hocanın bilgisayarında:**

1. Zip'e sağ tıklayıp **Tümünü ayıkla** deyin (zip'in içinden doğrudan
   çalıştırmayın).
2. Açılan klasördeki **SiirtFistik.exe**'ye çift tıklayın.
3. Siyah bir pencere açılır (sunucu); birkaç saniye sonra tarayıcıda
   uygulama gelir: `http://localhost:8765`.
4. Uygulama önce **giriş ekranını** açar (bu pakette giriş zorunlu, K54).
   Her rolden bir örnek hesap vardır; **parola kullanıcı adıyla aynıdır**
   ve ekrandaki kartlara tıklamak yeter:

   | Kullanıcı adı | Rol | Kaydedebildikleri (VARSAYIM, S22) |
   |---|---|---|
   | `kantar` | Kantar görevlisi | Tartım, üretici kaydı |
   | `kalite` | Kalite kontrolcü | Kalite analizi |
   | `muhasebe` | Muhasebe | Üretici, fiyat, fiyatlandırma, avans, kesinti, ödeme |
   | `depo` | Depo sorumlusu | — (yalnızca okur) |
   | `yonetici` | Yönetici | Hepsi |

   Sunumda rol farkını göstermek için: `kantar` ile girip Fiyat sayfasını
   açın (form kilitli görünür), çıkıp `muhasebe` ile girin.
   Yönetici (`yonetici`) ile **Yönetim → Kullanıcılar** sayfasından yeni
   kullanıcı eklenir, rol değiştirilir, parola sıfırlanır; **İşlem
   Günlüğü** kimin ne yaptığını gösterir. Herkes sağ üstteki adına
   tıklayıp (**Hesabım**) kendi parolasını değiştirebilir. Gerçek kullanımda
   örnek hesapların parolalarını değiştirin (K55).
5. Kapatmak için siyah pencereyi kapatın.

Windows "bilinmeyen yayıncı" uyarısı verirse **Ek bilgi → Yine de çalıştır**
(uygulama imzalı değil; ders projesi). Klasörde bir `BENI_OKU.txt` de vardır.

**Veriler:** Klasördeki `siirtfistik.db` dosyasındadır; uygulama kapanıp
açılınca kayıtlar durur. Dosya silinirse uygulama örnek verilerle
(TASLAK VERİ) yeniden başlar — sunumdan önce "temiz" başlamanın yolu budur.

**Ölçüldü (2026-12-20):** zip başka bir klasöre açılıp `.exe` çalıştırıldı;
sunucu yaklaşık 3 saniyede açıldı; bağımsız doğrulama paketi
(`HEDEF_ADRES=http://localhost:8765 npm run dogrula`) bu `.exe`'ye karşı
**64 / 64** geçti (K53; giriş eklendikten sonraki ölçüm K54'te: paket
giriş zorunlu sunucuda kendisi giriş yapar). Zip ≈ 90 MB, açılmış klasör ≈ 186 MB (gömülü Java dahil).

---

## 3. Aynı Wi-Fi'dan başka cihazla açmak

Uygulama açıldığında siyah pencerede şöyle bir satır görünür:

```
Ayni agdaki cihazlar: http://192.168.1.23:8765
```

Aynı Wi-Fi'daki telefon ya da bilgisayarda bu adres açılır. Arayüz dar
ekrana uyumludur (menü sol üstteki ☰ düğmesiyle). İlk açılışta Windows
Güvenlik Duvarı izin sorarsa **Özel ağlar**'a izin verin. Okul ağları
cihazlar arası bağlantıyı engelleyebilir; o zaman telefonun hotspot'u
kullanılabilir.

---

## 4. Java kurulu bilgisayarda tek dosya (.jar)

```powershell
java -jar SiirtFistik.jar --server.port=8765 --siirtfistik.tarayici-ac=true
```

Veritabanı komutun çalıştırıldığı klasörde `siirtfistik.db` olarak oluşur.
Java 21 gerekir (`java -version`).

---

## 5. Bulut (internetten herkese açık adres)

Kökteki `Dockerfile` aynı jar'ı bir kap (container) içinde üretir ve
çalıştırır; Render, Railway, Fly.io gibi Docker kabul eden her yerde
çalışmalıdır. **Bu bilgisayarda Docker olmadığı için Dockerfile denenmedi —
VARSAYIM (DOĞRULANMALI).**

Render örneği (ücretsiz plan), adımları **siz** yaparsınız (hesap açma ve
kodu GitHub'a koyma sizin kararınız):

1. Projeyi GitHub'a gönderin (özel depo olabilir).
2. render.com'da **New → Web Service**, depoyu seçin; ortam **Docker**.
3. Oluşturun; birkaç dakika sonra `https://….onrender.com` adresi verilir.

Bilinmesi gerekenler:

- Ücretsiz planda disk kalıcı değildir: uygulama uyuyup uyanınca veya yeniden
  başlayınca veritabanı silinir ve TASLAK VERİ ile açılır. Sunum için sorun
  değildir; kalıcı veri için kalıcı disk (`/veri`) bağlanmalıdır.
- İlk açılış (uyanma) 30–60 saniye sürebilir; sunumdan önce bir kez açın.
- Adres herkese açıktır ve giriş/yetki yoktur ([S22](BELIRSIZLIK_KAYDI.md#s22));
  içindeki veriler kurgusaldır, gerçek kişisel veri girmeyin.

---

## 6. Nasıl çalışıyor?

| Parça | Ne yapar |
|---|---|
| `api/pom.xml` | `arayuz/dist` (derlenmiş React) varsa jar'ın içine `static/` olarak koyar. |
| `ArayuzSunucusu` (api/ortak) | Sayfa adreslerine (`/kantar` …) `index.html` verir; `/api/...` ve eksik dosyalar sayfaya düşmez (testi: `ArayuzSunucusuTest`). |
| `TarayiciAcici` (api/ortak) | Yalnızca `siirtfistik.tarayici-ac=true` iken: adresleri pencereye yazar, tarayıcıyı açar. |
| `araclar/paketle.mjs` | Arayüzü ve Java'yı derler, JDK'nın `jpackage` aracıyla gömülü Java'lı `.exe` klasörü yapar, zip'ler. |
| `Dockerfile` | Aynı jar'ı bulut için kap içinde üretir. |

Geliştirme düzeni değişmedi: `npm run gelistir` yine Vite (5173) + api
(8080) ile çalışır.

---

## 5a. Sunumdan önce ekranları doldurmak (örnek kayıtlar)

Pano'nun "bugün" kartları, ödemeler ve kesinti raporu, o gün kayıt yoksa
sıfır gösterir. Sunum günü uygulama açıkken proje kökünde:

```powershell
$env:HEDEF_ADRES="http://localhost:8765"; npm run ornek-veri
```

(`HEDEF_ADRES` verilmezse geliştirme sunucusu, 8080.) Betik
(`araclar/ornek-veri-doldur.mjs`) **kurgusal** kayıtları gerçek iş
akışlarıyla girer: 3 üretici, son üç günün fiyatları, bugün 7 tartım (2'si
kalitede bekler), kalite analizleri, fiyatlandırma, 4 avans, 4 ödeme. Hesap
yapmaz; her kuralı API denetler, her kayıt İşlem Günlüğü'ne düşer. Örnek
yönetici hesabıyla girer (başka hesap: `$env:KULLANICI`, `$env:PAROLA`).
Tekrar çalıştırmak güvenlidir: o gün tartım varsa yenisini eklemez.
Silme yoktur; geri dönmek için önceki yedeği yükleyin (§6a).

## 6a. Yedek ve geri yükleme (K56, GİO-05)

- **Günlük yedek kendiliğinden alınır:** uygulama açıkken saatte bir bakılır;
  o günün yedeği yoksa veritabanının yanındaki `yedekler/` klasörüne
  `siirtfistik-YYYY-AA-GG.db` yazılır. En yeni 7 gün saklanır (VARSAYIM,
  S37). `.exe` için klasör `SiirtFistik/yedekler/`, geliştirmede proje
  kökündeki `yedekler/` (repoya girmez).
- **Anlık yedek:** Yönetici ile **Yönetim → Yedekleme → Yedeği indir**.
- **Ayarlar:** `siirtfistik.otomatik-yedek=false` (kapatır),
  `siirtfistik.yedek-klasoru=…`, `siirtfistik.yedek-sayisi=…`.

**Geri yükleme (≤ 1 saat; birkaç dakika sürer):**

1. Uygulamayı kapatın.
2. `siirtfistik.db` dosyasının adını değiştirin (ör. `siirtfistik-bozuk.db`);
   yanında `siirtfistik.db-wal` / `-shm` varsa onları da aynı şekilde
   kenara alın.
3. Seçtiğiniz yedeği aynı klasöre `siirtfistik.db` adıyla kopyalayın.
4. Uygulamayı açın; veriler yedeğin alındığı andaki hâlindedir.

Çalışırken dosyayı değiştirmeyin: SQLite açık dosyanın altından çekilen
veriyi tutarlı göremez. Bu yüzden geri yükleme ekrandan yapılmaz.

---

## 7. Sorun giderme

| Belirti | Neden / çözüm |
|---|---|
| `.exe`'ye ikinci kez tıkladım | Sorun değil: uygulama zaten açıksa yeni sunucu açılmaz, açık olan tarayıcıda gösterilir. |
| Pencerede "Uygulama baslatilamadi" yazıyor | Başka bir program 8765 portunu kullanıyor. Pencere mesaj okunabilsin diye 60 saniye açık kalır; o programı kapatıp yeniden deneyin. |
| Tarayıcı açılmadı | Adresi elle yazın: `http://localhost:8765`. |
| Telefondan açılmıyor | Aynı ağda mı? Güvenlik duvarı izni verildi mi? Okul ağıysa hotspot deneyin. |
| "Bilinmeyen yayıncı" uyarısı | Ek bilgi → Yine de çalıştır (imzasız uygulama). |
| Eski veriler görünüyor, temiz başlamak istiyorum | Uygulamayı kapatın, klasördeki `siirtfistik.db` dosyasını silin, yeniden açın. |
