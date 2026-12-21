// API'den gelen kayıtların TypeScript tipleri. Adlar ve alanlar cekirdek'teki
// Java record'larıyla (siirtfistik.cekirdek.model) birebir aynıdır; ayrıntı ve
// eksik alanların gerekçesi: docs/VERI_MODELI.md.
//
// ÖNEMLİ — ondalık sayılar METİN olarak gelir (KS-01): JavaScript her sayıyı
// double tutar (0.1 + 0.2 = 0.30000000000000004). Bu yüzden para, ağırlık, oran
// ve fiyat "1055.555" gibi metinlerdir; arayüz onları yalnızca GÖSTERİR, üzerinde
// aritmetik yapmaz (K32). VARSAYIM (DOĞRULANMALI) — S1: dış sözleşme başka bir
// biçim isteyebilir.

/** TL, en fazla 2 ondalık, nokta ayırıcı: "12450.75". */
export type ParaMetni = string;
/** kg, en fazla 3 ondalık: "1055.555". */
export type AgirlikMetni = string;
/** Yüzde, en fazla 2 ondalık, 0–100: "12.50". */
export type OranMetni = string;
/** TL/kg, en fazla 2 ondalık, > 0: "285.50". */
export type BirimFiyatMetni = string;
/** ISO tarih, saat yok: "2026-09-10". */
export type TarihMetni = string;

/** Kayıt türü — VARSAYIM (S3): seçenekler kullanıcı isteğinden; hesaba etkisi yok. */
export type KayitTuru = 'URETICI' | 'TUCCAR' | 'ORTAK';

/**
 * Producer, API'nin gösterdiği hâliyle. Kimlik no ve IBAN her zaman maskeli
 * gelir — VARSAYIM (S21, KVKK). İsteğe bağlı alanlar girilmediyse null.
 */
export interface Uretici {
  id: number;
  adSoyad: string;
  kimlikTuru: 'TC' | 'VKN';
  kimlikNoMaskeli: string;
  kayitTuru: KayitTuru;
  telefon: string | null;
  koyBolge: string | null;
  ibanMaskeli: string | null;
}

/** POST /api/ureticiler gövdesi: formdaki ham metinler; denetim API'de. */
export interface UreticiIstegi {
  adSoyad: string;
  kimlikNo: string;
  kayitTuru: KayitTuru | '';
  telefon: string;
  koyBolge: string;
  iban: string;
}

/**
 * PUT /api/ureticiler/{id} gövdesi (Gİ-02, K47). Kimlik no yok: değiştirilemez.
 * iban: null → değişmez, '' → silinir, dolu → yeni IBAN.
 */
export interface UreticiGuncellemeIstegi {
  adSoyad: string;
  kayitTuru: KayitTuru;
  telefon: string;
  koyBolge: string;
  iban: string | null;
}

/** Hatalı isteğin yanıtı. alan: hatanın ait olduğu form alanı. */
export interface HataYaniti {
  kod: string;
  mesaj: string;
  alan: string | null;
}

/** Kayıt yapan bir işlemin özeti: hangi model nasıl değişti (İşlem Günlüğü). */
export interface IslemOzeti {
  zaman: string;
  model: string;
  islem: string;
  kayitId: number;
  alanlar: { alan: string; deger: string }[];
  kurallar: string[];
  /** İşlemi yapan kullanıcının adı (K54); oturumsuz istekte null. */
  yapan: string | null;
}

/**
 * QualityGrade — parametre kaydı (K36), GET /api/parametreler/kalite-siniflari.
 * fiyatCarpani ve sinifaOzguFire her zaman "ACIK": kural bilinmiyor (S6), hiçbir
 * hesapta kullanılmıyor.
 */
export interface KaliteSinifi {
  kod: string;
  ad: string;
  aktif: boolean;
  fiyatCarpani: 'ACIK';
  sinifaOzguFire: 'ACIK';
}

/** Fişin kalite analizi (K36): oranlar, sınıf, düşümler ve kesin net. */
export interface KaliteAnalizi {
  fisId: number;
  zaman: ZamanMetni;
  kaliteSinifiKodu: string;
  nemOrani: OranMetni;
  yabanciMaddeOrani: OranMetni;
  nemDusumu: AgirlikMetni;
  yabanciMaddeDusumu: AgirlikMetni;
  net: AgirlikMetni;
}

/** POST /api/kalite-analizleri ve /onizleme gövdesi (oranlar metin). */
export interface KaliteIstegi {
  fisId: number | null;
  kaliteSinifiKodu: string;
  nemOrani: string;
  yabanciMaddeOrani: string;
}

/** Kaydetmeden hesaplanan kesin net. */
export interface KaliteOnizlemesi {
  tartimNeti: AgirlikMetni;
  nemDusumu: AgirlikMetni;
  yabanciMaddeDusumu: AgirlikMetni;
  net: AgirlikMetni;
}

/** Fişin iş akışındaki yeri (K35, K36). Son ikisi henüz AÇIK (Fiyat, Ödeme modülleri). */
export type FisDurumu = 'TARTILDI' | 'KALITE_BEKLIYOR' | 'KALITE_BELIRLENDI' | 'FIYATLANDI' | 'ODEMEYE_HAZIR';

/** ISO tarih-saat, Türkiye saati, saat dilimi eki yok: "2026-09-10T14:30:15". */
export type ZamanMetni = string;

/**
 * WeighingTicket — K35: yalnızca kantarda bilinenler. Nem, yabancı madde,
 * sınıf ve kesin net Kalite adımında ayrı kayıtta (M3). durum = geçmişin sonu.
 */
export interface KantarFisi {
  id: number;
  ureticiId: number;
  tartimZamani: ZamanMetni;
  plakaVeyaPartiNo: string | null;
  brut: AgirlikMetni;
  dara: AgirlikMetni;
  tartimNeti: AgirlikMetni;
  durum: FisDurumu;
  durumGecmisi: { durum: FisDurumu; zaman: ZamanMetni }[];
}

/** POST /api/kantar-fisleri ve /onizleme gövdesi (ağırlıklar metin). */
export interface KantarIstegi {
  ureticiId: number | null;
  brut: string;
  dara: string;
  plakaVeyaPartiNo: string;
}

/** Önizleme: kaydetmeden hesaplanan tartım neti (brüt/dara boşsa null). */
export interface KantarOnizlemesi {
  tartimNeti: AgirlikMetni | null;
  bugunkuTartimSayisi: number;
}

/** DailyPrice. Tarih + sınıf → fiyat — VARSAYIM (S6). */
export interface GunlukFiyat {
  tarih: TarihMetni;
  kaliteSinifiKodu: string;
  birimFiyat: BirimFiyatMetni;
}

/** "Günlük fiyat gir" formu; alanlar metin, API çevirir (K37). */
export interface FiyatIstegi {
  tarih: TarihMetni;
  kaliteSinifiKodu: string;
  birimFiyat: string;
}

/** Bir fişe uygulanan fiyat ve fiş tutarı (K37); tutarı API hesaplar. */
export interface FisFiyati {
  fisId: number;
  zaman: ZamanMetni;
  fiyatTarihi: TarihMetni;
  kaliteSinifiKodu: string;
  net: AgirlikMetni;
  birimFiyat: BirimFiyatMetni;
  tutar: ParaMetni;
}

/** Fiyatlandırılmayı bekleyen fiş: ya önizleme ya da neden fiyatlanamadığı. */
export interface BekleyenFis {
  fisId: number;
  ureticiId: number;
  tartimZamani: ZamanMetni;
  fiyatTarihi: TarihMetni;
  onizleme: FisFiyati | null;
  hata: { kod: string; mesaj: string } | null;
}

/** AdvanceDeduction'ın avans yarısı. Nakit/ayni AÇIK (S18). */
export interface Avans {
  id: number;
  ureticiId: number;
  verilisTarihi: TarihMetni;
  tutar: ParaMetni;
}

/** AdvanceDeduction'ın kesinti yarısı (K14). Tür listesi AÇIK (S8). bitis null = süresiz. */
export interface KesintiParametresi {
  id: number;
  tur: string;
  oran: OranMetni;
  baslangic: TarihMetni;
  bitis: TarihMetni | null;
}

export interface KesintiSatiri {
  tur: string;
  oran: OranMetni;
  tutar: ParaMetni;
}

/** Üreticinin açık avansı (K38, K39); mahsupEdilen = önceki ödemelerde düşülen toplam. */
export interface AvansDurumu {
  ureticiId: number;
  avansSayisi: number;
  acikAvansToplami: ParaMetni;
  mahsupEdilen: ParaMetni;
}

/** "Avans ver" formu; alanlar metin, API çevirir. */
export interface AvansIstegi {
  ureticiId: number | null;
  verilisTarihi: TarihMetni;
  tutar: string;
}

/** "Kesinti oranı gir" formu; bitis boş = süresiz. */
export interface KesintiIstegi {
  tur: string;
  oran: string;
  baslangic: TarihMetni;
  bitis: string;
}

/** Kesinti önizlemesi: tutarları API (KesintiHesaplayici) hesaplar. */
export interface KesintiOnizlemesi {
  brut: ParaMetni;
  tarih: TarihMetni;
  satirlar: KesintiSatiri[];
  toplam: ParaMetni;
  kalan: ParaMetni;
}

export interface AvansMahsubu {
  avansId: number;
  tutar: ParaMetni;
}

/** Ödemeye giren fiş ve tutarı (fiyatlandırmada bir kez yuvarlandı). */
export interface FisTutari {
  fisId: number;
  tutar: ParaMetni;
}

/**
 * Payment (K39). `durum` her zaman "HESAPLANDI": onay, "ödendi" ve iptal AÇIK
 * (S20, S28). Toplamlar burada hesaplanmaz (K32).
 */
export interface Odeme {
  id: number;
  ureticiId: number;
  odemeTarihi: TarihMetni;
  durum: 'HESAPLANDI';
  fisler: FisTutari[];
  odemeBrutu: ParaMetni;
  kesintiler: KesintiSatiri[];
  avansMahsuplari: AvansMahsubu[];
  netOdeme: ParaMetni;
}

/** Kaydetmeden döküm: K16 zincirinin her halkası, API'den (Gİ-15). */
export interface OdemeDokumu {
  ureticiId: number;
  odemeTarihi: TarihMetni;
  fisler: FisTutari[];
  odemeBrutu: ParaMetni;
  kesintiler: KesintiSatiri[];
  kesintiToplami: ParaMetni;
  netAlacak: ParaMetni;
  avansMahsuplari: AvansMahsubu[];
  mahsupToplami: ParaMetni;
  netOdeme: ParaMetni;
}

/** Ödemeye girmeyen (kalite ya da fiyat bekleyen) fiş. */
export interface BekleyenFis {
  fisId: number;
  tartimZamani: ZamanMetni;
  durum: FisDurumu;
  neden: string;
}

/** Üretici kartı ve Ödeme ekranı için özet; netOdeme hesaplanamıyorsa null, nedeni aciklama'da. */
export interface HesapOzeti {
  ureticiId: number;
  odenecekFisSayisi: number;
  bekleyenFisSayisi: number;
  acikAvans: ParaMetni;
  netOdeme: ParaMetni | null;
  aciklama: string | null;
}

/** WarehouseStock'un giriş hareketi. Çıkışlar AÇIK (S12). */
export interface DepoGirisi {
  id: number;
  /** Fişin teslim (tartım) günü — VARSAYIM (S4). */
  tarih: TarihMetni;
  fisId: number;
  /** Fişin üreticisi; API okurken ekler. */
  ureticiId: number | null;
  kaliteSinifiKodu: string;
  /** Kesin net (kalite analizi), K40. */
  miktar: AgirlikMetni;
}

export interface SinifStoku {
  kod: string;
  ad: string;
  miktar: AgirlikMetni;
  girisSayisi: number;
}

/** Bir gün sonundaki stok; toplamlar API'den (cekirdek StokHesaplayici), K32. */
export interface StokDurumu {
  tarih: TarihMetni;
  siniflar: SinifStoku[];
  toplam: AgirlikMetni;
  girisSayisi: number;
  /** O güne kadar tartılmış, kalitesi belirlenmemiş fişlerin tartım neti toplamı. */
  kantardaBekleyen: AgirlikMetni;
  bekleyenFisSayisi: number;
}

// ---------------------------------------------------------------- raporlar (K41)
// Bütün toplamlar API'den (cekirdek hesaplayıcıları); burada hesap yok (K32).

export interface Donem {
  baslangic: TarihMetni;
  bitis: TarihMetni;
}

/** Bir fiş kümesinin toplamı; kesin net ve tutar yalnızca değeri olan fişlerden. */
export interface AlimToplami {
  fisSayisi: number;
  tartimNeti: AgirlikMetni;
  kaliteliFisSayisi: number;
  kesinNet: AgirlikMetni;
  fiyatliFisSayisi: number;
  tutar: ParaMetni;
}

export interface RaporTeslimati {
  fisId: number;
  teslimGunu: TarihMetni;
  durum: FisDurumu;
  tartimNeti: AgirlikMetni;
  kaliteSinifiKodu: string | null;
  kesinNet: AgirlikMetni | null;
  tutar: ParaMetni | null;
}

export interface UreticiDokumu {
  ureticiId: number;
  donem: Donem;
  teslimatlar: RaporTeslimati[];
  teslimatToplami: AlimToplami;
  avanslar: { id: number; verilisTarihi: TarihMetni; tutar: ParaMetni }[];
  avansToplami: ParaMetni;
  odemeler: {
    id: number;
    odemeTarihi: TarihMetni;
    fisIdleri: number[];
    odemeBrutu: ParaMetni;
    kesintiToplami: ParaMetni;
    mahsupToplami: ParaMetni;
    netOdeme: ParaMetni;
  }[];
  odemeBrutuToplami: ParaMetni;
  kesintiToplami: ParaMetni;
  mahsupToplami: ParaMetni;
  netOdemeToplami: ParaMetni;
}

export interface GunlukAlimOzeti {
  donem: Donem;
  gunler: { gun: TarihMetni; toplam: AlimToplami }[];
  toplam: AlimToplami;
}

export interface KesintiOzeti {
  donem: Donem;
  odemeSayisi: number;
  odemeBrutuToplami: ParaMetni;
  turler: { tur: string; tutar: ParaMetni; odemeSayisi: number }[];
  kesintiToplami: ParaMetni;
}

// ---------------------------------------------------------------- oturum (K54)

/** Giriş yapmış kişi; GET /api/oturum. Rol kodu cekirdek `Rol` enum adı. */
export interface OturumKullanicisi {
  kullaniciAdi: string;
  adSoyad: string;
  rol: string;
  rolAdi: string;
}

/** Kayıt işlemi ve onu yapabilen roller (cekirdek YetkiKurali tablosu). */
export interface IslemYetkisi {
  kod: string;
  ad: string;
  roller: string[];
}

/** GET/POST/DELETE /api/oturum yanıtı. */
export interface OturumBilgisi {
  kullanici: OturumKullanicisi | null;
  /** Kullanıcının yapabileceği işlem kodları. */
  yetkiler: string[];
  islemler: IslemYetkisi[];
  /** API yetkiyi denetliyor mu (siirtfistik.yetki-denetimi). */
  denetim: boolean;
}

/** Kullanıcı rolleri (cekirdek `Rol` enum adları ve ekrandaki adları; K54). */
export const ROLLER: readonly { kod: string; ad: string }[] = [
  { kod: 'KANTAR_GOREVLISI', ad: 'Kantar görevlisi' },
  { kod: 'KALITE_KONTROLCU', ad: 'Kalite kontrolcü' },
  { kod: 'MUHASEBE', ad: 'Muhasebe' },
  { kod: 'DEPO_SORUMLUSU', ad: 'Depo sorumlusu' },
  { kod: 'YONETICI', ad: 'Yönetici' },
];

/** GET /api/kullanicilar satırı (K55). Parola hiçbir yanıtta yok. */
export interface KullaniciBilgisi extends OturumKullanicisi {
  aktif: boolean;
}
