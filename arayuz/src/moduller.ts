// Navigasyondaki sekmelerin TEK listesi. Menü, pano kartları ve sayfa
// yönlendirmeleri bu listeden üretilir; yeni bir modül yalnızca buraya eklenir.
//
// Bilerek YOK: ilgili gereksinim (Gİ) ve belirsizlik (S) numaraları. Onların tek
// kaynağı docs/*.md (K25); R4'te "Gereksinim ve Belirsizlik Kaydı" sekmesi
// belgeleri okuyup gösterecek. Burada kopyalamak, belge değişince ekranın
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
  { yol: '/kantar', baslik: 'Kantar Tartımı', aciklama: 'Teslimatın brüt ve darası; nem ve yabancı madde düşümüyle net ağırlık.' },
  { yol: '/kalite', baslik: 'Kalite Sınıflandırması', aciklama: 'Teslim edilen fıstığın kalite sınıfı.' },
  { yol: '/fiyat', baslik: 'Günlük Fiyat', aciklama: 'Tarih ve kalite sınıfına göre birim fiyat (TL/kg).' },
  { yol: '/avans-kesinti', baslik: 'Avans ve Kesintiler', aciklama: 'Üreticiye verilen avanslar ve yasal kesinti oranları.' },
  { yol: '/odeme', baslik: 'Ödeme', aciklama: 'Fiş tutarları, kesintiler, avans mahsubu ve net ödeme.' },
  { yol: '/depo', baslik: 'Depo Stoku', aciklama: 'Teslim alınan fıstığın ambardaki miktarı.' },
  { yol: '/rapor', baslik: 'Raporlama', aciklama: 'Üretici dökümü, günlük alım ve kesinti özetleri.' },
  { yol: '/kayit', baslik: 'Gereksinim ve Belirsizlik Kaydı', aciklama: 'Gereksinimler, kararlar, varsayımlar ve açık sorular.' },
];
