// Navigasyondaki sekmelerin TEK listesi. Menü, pano kartları ve sayfa
// yönlendirmeleri bu listeden üretilir; yeni bir modül yalnızca buraya eklenir.
//
// Bilerek YOK: ilgili gereksinim (Gİ) ve belirsizlik (S) numaraları. Onların tek
// kaynağı docs/*.md (K25); "Gereksinim ve Belirsizlik Kaydı" sekmesi
// (KayitSayfasi, K42) belgeleri okuyup gösterir. Burada kopyalamak, belge değişince ekranın
// eskimesine yol açardı.

export interface Modul {
  /** Adres çubuğundaki yol, ör. "/kantar". */
  yol: string;
  /** Menüde ve sayfa başlığında görünen ad. */
  baslik: string;
  /** Panodaki kartta görünen tek cümlelik açıklama. */
  aciklama: string;
}

/** Ders kapsamındaki 8 modül + gereksinim ve belirsizlik kaydı. */
export const MODULLER: readonly Modul[] = [
  { yol: '/uretici', baslik: 'Üretici Kaydı', aciklama: 'Üretici ekleme, arama, filtreleme ve detay kartı.' },
  { yol: '/kantar', baslik: 'Kantar Tartımı', aciklama: 'Brüt ve dara ile tartım neti; fişin durum akışı.' },
  { yol: '/kalite', baslik: 'Kalite Sınıflandırması', aciklama: 'Bekleyen fişlere sınıf, nem ve yabancı madde; kesin net ağırlık.' },
  { yol: '/fiyat', baslik: 'Günlük Fiyat', aciklama: 'Gün ve sınıfa göre TL/kg; fişe teslim gününün fiyatı, fiş tutarı.' },
  { yol: '/avans-kesinti', baslik: 'Avans ve Kesintiler', aciklama: 'Nakit avanslar, tarihli kesinti oranları ve kesinti önizlemesi.' },
  { yol: '/odeme', baslik: 'Ödeme', aciklama: 'Fiyatlanan fişlerin dökümü: brüt, kesintiler, avans mahsubu, net ödeme.' },
  { yol: '/depo', baslik: 'Depo Stoku', aciklama: 'Kalite sınıfına göre ambardaki fıstık; giriş hareketleri, tarihteki stok.' },
  { yol: '/rapor', baslik: 'Raporlama', aciklama: 'Üretici hesap dökümü, günlük alım özeti, dönemsel kesinti özeti; yazdırılabilir.' },
  { yol: '/kayit', baslik: 'Gereksinim ve Belirsizlik Kaydı', aciklama: 'Ara teslim (Hafta 9), gereksinimler, belirsizlikler, kabul kriterleri, durum makinesi, mimari, kararlar, API sözleşmesi.' },
];
