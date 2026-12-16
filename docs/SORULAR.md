# Gereksinim Soruları — Siirt Fıstığı Alım ve Üretici Ödeme Sistemi

Aşağıdaki sorular, kodlamaya başlamadan önce netleşmesi gereken noktalardır.
Her sorunun altında **neden önemli olduğu** ve cevap gelene kadar
**ne varsaydığımız** yazılıdır. Cevaplandıkça "Cevap" satırı doldurulur ve
ilgili karar [KARARLAR.md](KARARLAR.md) dosyasına eklenir.

## A. Arayüz ve testler

**S1. Arayüz sözleşmesi ne zaman ve hangi biçimde verilecek?**
REST API tanımı mı (uç noktalar, JSON alan adları, HTTP durum kodları),
yoksa başka bir biçim mi? Alan adları Türkçe mi İngilizce mi, tarih ve para
hangi formatta (ör. `"2026-09-15"`, `"125.50"` metin mi, `125.5` sayı mı)?
- *Neden önemli:* Sözleşmeye birebir uymak değerlendirme ölçütü; formatı
  bilmeden yazılan API kodu sonradan yeniden yazılır.
- *Şimdilik:* API katmanını ince tutuyoruz, iş kurallarını ondan ayırıyoruz.
- *Cevap:*

**S2. Gizli kabul testleri sistemi nasıl çağıracak?**
HTTP istekleriyle mi (hangi adres/port?), yoksa başka bir yolla mı?
Testler boş bir veritabanıyla mı başlayacak, yoksa hazır veri mi yüklenecek?
- *Neden önemli:* Uygulamanın nasıl başlatılacağını ve test verisinin nasıl
  kurulacağını belirler.
- *Cevap:*

## B. Üretici kaydı

**S3. Bir üreticiyi benzersiz ne tanımlar?**
TC kimlik numarası mı, üretici numarası mı? TC kimlik numarası doğrulaması
(algoritma kontrolü) yapılmalı mı? Üretici silinebilir mi, yoksa yalnızca
pasif mi yapılır?
- *Cevap:*

## C. Kantar tartımı

**S4. Net ağırlık nasıl hesaplanır ve ne zaman kesinleşir?**
Net = brüt − dara mı? Çuval darası sabit mi (çuval başına kg), yoksa tartılarak
mı belirlenir? Nem veya yabancı madde için ağırlıktan düşüm (fire) yapılır mı?
Yapılıyorsa:
- Ölçülen oranın tamamı mı düşülür, yoksa yalnızca bir standardı aşan kısım mı
  (ör. "%7 nemin üstü")?
- Nem ve yabancı madde düşümleri aynı tabandan (brüt − dara) mı hesaplanır,
  yoksa birbirinin ardından mı (önce nem düşülür, kalan üzerinden yabancı madde)?
- Nem/yabancı madde ölçümü tartımla aynı anda mı yapılır, yoksa sonradan mı
  gelir? Net ağırlık fiş kesilirken mi kesinleşir?
- *Neden önemli:* Düşüm sırası ve tabanı kg farkı, dolayısıyla para farkı
  yaratır. Net ağırlığın ne zaman kesinleştiği depo stokunun ne zaman
  artacağını belirler.
- *Şimdilik (VARSAYIM, K16):* Net = brüt − dara − nem düşümü − yabancı madde
  düşümü. İki düşüm de (brüt − dara) üzerinden, zincirleme değil; ölçülen
  oranın tamamı düşülür, eşik yok; her düşüm grama yuvarlanır. Ölçümler
  tartımla birlikte girilir; net ağırlık fiş oluşurken hesaplanıp fişte
  saklanır, ödemede yeniden hesaplanmaz. Kural tek yerde
  (`NetAgirlikHesaplayici`) duruyor.
- *Cevap:*

**S5. Ağırlık hangi hassasiyetle tutulur?**
Tam kg mı, 0,1 kg mı, gram mı?
- *Şimdilik (VARSAYIM, K10):* kg cinsinden, 3 ondalık (gram).
- *Cevap:*

## D. Kalite sınıflandırması

**S6. Kalite sınıfları neye göre belirlenir ve fiyatı nasıl etkiler?**
Ölçütler neler (randıman, nem, iri/ufak, çürük/kurtlu oranı)? Kaç sınıf var?
Her sınıfın kendi günlük fiyatı mı var, yoksa baz fiyata bir çarpan
(ör. %90) mı uygulanır, yoksa kalite fiyatı hiç etkilemez mi? Bir teslimat
birden fazla sınıfa bölünebilir mi?
- *Neden önemli:* Fiyat sorgusunun anahtarını belirler (yalnızca tarih mi,
  tarih + sınıf mı).
- *Şimdilik (VARSAYIM):* Her kalite sınıfının o gün için ayrı birim fiyatı
  vardır. Seçim tek bir yerde (`FiyatBelirlemeKurali`) duruyor.
- *Cevap:*

## E. Günlük fiyat ve esas tarihler

> **S7 ve S14 birlikte sorulmalı.** Teslim ile ödeme arasında iki şey
> değişebilir: fıstık fiyatı ve kesinti oranı. Şu anki varsayımlarımızda
> fiyat **teslim** tarihine, kesinti oranı **ödeme** tarihine göre alınıyor.
> Bu bilinçli bir seçim mi olmalı, yoksa ikisi de aynı tarihe mi bağlanmalı?

**S7. Hangi günün fiyatı uygulanır?** (→ S14 ile birlikte)
Fiyat teslim (kantar fişi) tarihine göre mi, ödeme tarihine göre mi alınır?
O gün için fiyat girilmemişse ne olur (önceki günün fiyatı mı geçerli, yoksa
teslim alınamaz mı)? Gün içinde fiyat değişebilir mi?
- *Neden önemli:* Teslim ile ödeme arasında fiyat değişirse üreticiye ödenen
  tutar değişir.
- *Şimdilik (VARSAYIM):* Fişin teslim tarihindeki fiyat uygulanır; o gün fiyat
  yoksa ödeme hata verir. Seçim tek bir yerde (`FiyatBelirlemeKurali`) duruyor.
- *Cevap:*

**S14. Kesinti oranında hangi tarih esas alınır?** (→ S7 ile birlikte)
Bir oran değiştiğinde (ör. 1 Ocak'ta), değişiklikten önce teslim edilip
sonra ödenen fıstığa eski oran mı, yeni oran mı uygulanır? Yani teslim tarihi
mi, ödeme tarihi mi esas?
- *Şimdilik (VARSAYIM, K14):* Ödeme tarihinde geçerli oran uygulanır.
  Geçerlilik başlangıç ve bitiş tarihleri dahildir. Seçim tek bir yerde
  (`KesintiHesaplayici`) duruyor.
- *Cevap:*

## F. Avans ve kesintiler

**S8. Hangi yasal kesintiler (ör. stopaj, borsa tescil ücreti) ve firma
kesintileri uygulanacak, oranları ne, neye göre hesaplanır?**
Örneğin gelir vergisi stopajı, borsa tescil ücreti, Bağ-Kur kesintisi,
kooperatif aidatı. Üreticinin borsa/ÇKS kaydına göre oran değişir mi?
Kesintiler hangi sırayla uygulanır (hepsi brüt tutar üzerinden mi, birbirinin
ardından mı)? Bir oranın 2'den fazla ondalığı olabilir mi (ör. %0,125)?
- *Neden önemli:* Yasal oranları biz uydurmamalıyız; yanlış oran her ödemeyi
  yanlış yapar.
- *Şimdilik:* Oranlar koda yazılmıyor; geçerlilik tarihli parametre
  kayıtlarından okunuyor (K14). Oran 2 ondalıklı yüzde varsayılıyor (K13).
- *Cevap:*

**S9. Yuvarlama kuralı nedir, hangi seviyede yapılır?**
Yarım kuruş yukarı mı yuvarlanır, yoksa "banker yuvarlaması" mı
(yarımda çift sayıya)? Birim fiyat (TL/kg) kaç ondalık olabilir?
Tutar **fiş başına** mı yuvarlanır, yoksa yalnızca **ödeme toplamında** mı?
Kesintiler her fiş için ayrı mı hesaplanır, yoksa ödemenin brüt toplamı
üzerinden bir kez mi?
- *Neden önemli:* Seviye seçimi kuruş farkı yaratır. Örnek: %2 kesinti,
  iki fiş 10,25 TL ve 10,25 TL. Fiş başına: 0,205 → 0,21 + 0,21 = 0,42 TL.
  Toplamda: 20,50 × %2 = 0,41 TL.
- *Şimdilik (VARSAYIM, K5 ve K10):* Her tutar 2 ondalığa, yarım değerler
  yukarı (sıfırdan uzağa) yuvarlanır; kural tek bir yerde (`Para` tipi)
  tutuluyor. Birim fiyat 2 ondalık (TL/kg, `BirimFiyat` tipi, K15), oranlar
  yüzde cinsinden 2 ondalık. Ağırlık × fiyat ara sonucu yuvarlanmaz,
  yalnızca tutar `Para`'ya dönüşürken bir kez yuvarlanır (çarpım
  `BirimFiyat` içinde).
- *Şimdilik (VARSAYIM, seviye):* Her fişin brüt tutarı ayrı yuvarlanır; ödeme
  brütü yuvarlanmış fiş tutarlarının toplamıdır. Kesintiler ödeme brüt
  toplamı üzerinden, her kesinti türü için bir kez hesaplanıp yuvarlanır.
  Seçim tek yerde duruyor: fiş seviyesi `OdemeHesaplayici`, kesinti seviyesi
  `KesintiHesaplayici`.
- *Cevap:*

**S10. Avans, üreticinin alacağından büyükse ne olur?**
Ödeme sıfır olup kalan borç sonraki teslimata mı devreder? Ödeme eksiye
düşebilir mi? Avansa faiz veya vade farkı uygulanır mı? Birden fazla açık
avans varsa hangisi önce mahsup edilir? Kesintiler avans düşülmeden önceki
tutar üzerinden mi hesaplanır?
- *Şimdilik (VARSAYIM, K16):*
  - Kesintiler önce, ödeme brütü üzerinden hesaplanır; avans kesinti
    tutarını azaltmaz.
  - Net ödeme = net alacak − açık avanslar, en az 0. Avans net alacaktan
    büyükse net ödeme 0 olur; kalan avans açık kalır ve sonraki ödemede
    mahsup edilir. Ödeme eksiye düşmez, faiz uygulanmaz.
  - Mahsup en eski avanstan başlar; kısmen mahsup edilen avansın kalanı
    açık kalır.
  - Net ödeme 0 olsa da ödeme kaydı oluşur ve fişler ödendi (kapandı) sayılır.
  - Kural tek yerde (`OdemeHesaplayici`) duruyor.
- *Cevap:*

## G. Ödeme

**S11. Ödeme nasıl yapılır?**
Her teslimat için ayrı ödeme mi, yoksa dönemlik toplu hesap mı? Kısmi ödeme
olabilir mi? Ödeme yöntemi (nakit/banka) kaydedilmeli mi? Yapılmış bir ödeme
iptal edilebilir mi?
- *Cevap:*

## H. Depo stoku

**S12. Stok nasıl izlenir?**
Kalite sınıfına göre ayrı ayrı mı? Birden fazla depo var mı? Stoktan çıkış
(satış, fire) da sistemde mi tutulacak? Stok eksiye düşebilir mi?
- *Cevap:*

## I. Raporlama

**S13. Hangi raporlar gerekli?**
Örneğin üretici hesap dökümü, günlük alım özeti, dönemsel kesinti toplamı,
depo stok raporu. Hangi biçimde (JSON yanıt, CSV, PDF)?
- *Cevap:*
