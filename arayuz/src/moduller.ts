// Navigasyondaki sekmelerin TEK listesi. Menü, pano kartları ve sayfa
// yönlendirmeleri bu listeden üretilir; yeni bir modül yalnızca buraya eklenir.
//
// Bilerek YOK: ilgili gereksinim (Gİ) ve belirsizlik (S) numaraları. Onların tek
// kaynağı docs/*.md (K25); "Gereksinim ve Belirsizlik Kaydı" sekmesi
// (KayitSayfasi, K42) belgeleri okuyup gösterir. Burada kopyalamak, belge değişince ekranın
// eskimesine yol açardı.

import type { IslemKodu } from './oturum';

export interface Modul {
  /** Adres çubuğundaki yol, ör. "/kantar". */
  yol: string;
  /** Menüde ve sayfa başlığında görünen ad. */
  baslik: string;
  /** Panodaki kartta görünen tek cümlelik açıklama. */
  aciklama: string;
  /**
   * Bu sekmedeki kayıt işlemleri (K54): menüde "yalnız okuma" işareti ve
   * panodaki "sizin işleriniz" için. Kimin yapabileceği burada değil, API'de.
   */
  islemler?: readonly IslemKodu[];
  /** Doluysa sekme yalnızca bu işlemi yapabilene görünür (ör. Kullanıcılar → Yönetici). */
  gerekli?: IslemKodu;
}

/** Ders kapsamındaki 8 modül + yönetim (İşlem Günlüğü, Kullanıcılar) + gereksinim ve belirsizlik kaydı. */
export const MODULLER: readonly Modul[] = [
  { yol: '/uretici', baslik: 'Üretici Kaydı', aciklama: 'Üretici ekleme, arama, filtreleme ve detay kartı.', islemler: ['URETICI_KAYDI'] },
  { yol: '/kantar', baslik: 'Kantar Tartımı', aciklama: 'Brüt ve dara ile tartım neti; fişin durum akışı.', islemler: ['KANTAR_TARTIMI'] },
  { yol: '/kalite', baslik: 'Kalite Sınıflandırması', aciklama: 'Bekleyen fişlere sınıf, nem ve yabancı madde; kesin net ağırlık.', islemler: ['KALITE_ANALIZI'] },
  { yol: '/fiyat', baslik: 'Günlük Fiyat', aciklama: 'Gün ve sınıfa göre TL/kg; fişe teslim gününün fiyatı, fiş tutarı.', islemler: ['FIYAT_GIRISI', 'FIS_FIYATLANDIRMA'] },
  { yol: '/avans-kesinti', baslik: 'Avans ve Kesintiler', aciklama: 'Nakit avanslar, tarihli kesinti oranları ve kesinti önizlemesi.', islemler: ['AVANS_KAYDI', 'KESINTI_PARAMETRESI'] },
  { yol: '/odeme', baslik: 'Ödeme', aciklama: 'Fiyatlanan fişlerin dökümü: brüt, kesintiler, avans mahsubu, net ödeme.', islemler: ['ODEME_KAYDI'] },
  { yol: '/depo', baslik: 'Depo Stoku', aciklama: 'Kalite sınıfına göre ambardaki fıstık; giriş hareketleri, tarihteki stok.' },
  { yol: '/rapor', baslik: 'Raporlama', aciklama: 'Üretici hesap dökümü, günlük alım özeti, dönemsel kesinti özeti; yazdırılabilir.' },
  { yol: '/islem-gunlugu', baslik: 'İşlem Günlüğü', aciklama: 'Kim, ne zaman, hangi kaydı yaptı: kalıcı denetim izi; kişiye ve modele göre süzülür.' },
  { yol: '/kullanicilar', baslik: 'Kullanıcılar', aciklama: 'Kullanıcı ekleme, rol değiştirme, pasifleştirme, parola sıfırlama; rol × işlem tablosu.', islemler: ['KULLANICI_YONETIMI'], gerekli: 'KULLANICI_YONETIMI' },
  { yol: '/yedekleme', baslik: 'Yedekleme', aciklama: 'Günlük otomatik yedekler, anlık yedek indirme ve geri yükleme adımları.', islemler: ['YEDEKLEME'], gerekli: 'YEDEKLEME' },
  { yol: '/kayit', baslik: 'Gereksinim ve Belirsizlik Kaydı', aciklama: 'Ara teslim (Hafta 9), gereksinimler, belirsizlikler, kabul kriterleri, durum makinesi, mimari, kararlar, API sözleşmesi.' },
];

/** Kenar çubuğundaki gruplar; sayfa başlığındaki üst satır da buradan gelir. */
export const GRUPLAR: { ad: string; yollar: string[] }[] = [
  { ad: 'Teslim alma', yollar: ['/uretici', '/kantar', '/kalite'] },
  { ad: 'Para', yollar: ['/fiyat', '/avans-kesinti', '/odeme'] },
  { ad: 'Depo ve rapor', yollar: ['/depo', '/rapor'] },
  { ad: 'Yönetim', yollar: ['/islem-gunlugu', '/kullanicilar', '/yedekleme'] },
  { ad: 'Ders teslimi', yollar: ['/kayit'] },
];

export function grupAdi(yol: string): string | undefined {
  return GRUPLAR.find((g) => g.yollar.some((y) => yol.startsWith(y)))?.ad;
}
