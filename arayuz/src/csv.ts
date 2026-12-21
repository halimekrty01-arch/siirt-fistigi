// Raporları CSV dosyasına çevirme (K57; S13 VARSAYIM). HESAP DEĞİL (K32):
// API'nin verdiği rakam metinleri yalnızca biçimlenir — sayıya çevrilmez,
// toplanmaz. Biçim Türkçe Excel'in açacağı gibidir — VARSAYIM (DOĞRULANMALI):
//   - ayırıcı ";" (Türkçe Excel virgülü ondalık sayar),
//   - ondalık virgül, binlik ayırıcı yok ("1234.567" → "1234,567"),
//   - tarih GG.AA.YYYY, satır sonu CRLF, başta UTF-8 BOM (Türkçe harfler için).
// "Yok" ≠ 0 (K41): değeri olmayan hücre boş bırakılır, kaç fişten geldiği
// ayrı sütunda yazar.

import type { AlimToplami, GunlukAlimOzeti, KesintiOzeti, UreticiDokumu } from './tipler';

export const AYIRICI = ';';
const BOM = '\uFEFF';

/** "1234.567" → "1234,567"; "-0.01" → "-0,01". Karakterle, sayıya çevirmeden. */
export function csvSayi(metin: string): string {
  return metin.replace('.', ',');
}

/** "2026-09-10" → "10.09.2026". */
export function csvTarih(metin: string): string {
  const [y, a, g] = metin.split('-');
  return `${g}.${a}.${y}`;
}

/**
 * Bir hücre: ayırıcı, tırnak ya da satır sonu varsa tırnağa alınır.
 * Metin "=", "+", "-", "@" ile başlıyorsa başına ' konur: Excel onu formül
 * diye çalıştırmasın (CSV formül enjeksiyonu; üretici adı gibi serbest metin).
 */
export function csvHucre(deger: string | number | null | undefined, metinMi = true): string {
  if (deger === null || deger === undefined) return '';
  let s = String(deger);
  if (metinMi && /^[=+\-@\t\r]/.test(s)) s = `'${s}`;
  return /[";\r\n]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s;
}

/** Hücre ya metin ya da { sayi } (biçimlenmiş, formül korumasız). */
export type Hucre = string | number | null | { sayi: string | null };

export function csvOlustur(satirlar: Hucre[][]): string {
  const satir = (s: Hucre[]) =>
    s.map((h) => (h !== null && typeof h === 'object' ? csvHucre(h.sayi === null ? null : csvSayi(h.sayi), false) : csvHucre(h))).join(AYIRICI);
  return BOM + satirlar.map(satir).join('\r\n') + '\r\n';
}

const sayi = (m: string | null | undefined): Hucre => ({ sayi: m ?? null });

/** Kesin net ve tutar yalnız değeri olan fişlerden; hiç yoksa boş (0 değil). */
function toplamHucreleri(t: AlimToplami): Hucre[] {
  return [
    t.fisSayisi,
    sayi(t.tartimNeti),
    sayi(t.kaliteliFisSayisi === 0 ? null : t.kesinNet),
    t.kaliteliFisSayisi,
    sayi(t.fiyatliFisSayisi === 0 ? null : t.tutar),
    t.fiyatliFisSayisi,
  ];
}
const TOPLAM_BASLIKLARI = ['Fiş', 'Tartım neti (kg)', 'Kesin net (kg)', 'Kalitesi belli fiş', 'Fiş tutarları (TL)', 'Fiyatı belli fiş'];

const donemSatiri = (d: { baslangic: string; bitis: string }): Hucre[] => ['Dönem', csvTarih(d.baslangic), csvTarih(d.bitis)];

export function gunlukAlimCsv(o: GunlukAlimOzeti): Hucre[][] {
  return [
    ['Günlük alım özeti'],
    donemSatiri(o.donem),
    [],
    ['Teslim günü', ...TOPLAM_BASLIKLARI],
    ...o.gunler.map((g) => [csvTarih(g.gun), ...toplamHucreleri(g.toplam)]),
    ['Dönem toplamı', ...toplamHucreleri(o.toplam)],
  ];
}

export function kesintiOzetiCsv(o: KesintiOzeti): Hucre[][] {
  return [
    ['Dönemsel kesinti özeti'],
    donemSatiri(o.donem),
    ['Ödeme sayısı', o.odemeSayisi],
    ['Ödeme brütü toplamı (TL)', sayi(o.odemeBrutuToplami)],
    [],
    ['Kesinti türü', 'Uygulandığı ödeme', 'Toplam (TL)'],
    ...o.turler.map((t) => [t.tur, t.odemeSayisi, sayi(t.tutar)]),
    ['Toplam kesinti', null, sayi(o.kesintiToplami)],
  ];
}

export function ureticiDokumuCsv(d: UreticiDokumu, ureticiAdi: string, durumAdi: (kod: string) => string = (k) => k): Hucre[][] {
  return [
    ['Üretici hesap dökümü', ureticiAdi, `#${d.ureticiId}`],
    donemSatiri(d.donem),
    [],
    ['Teslimatlar'],
    ['Fiş', 'Teslim günü', 'Durum', 'Sınıf', 'Tartım neti (kg)', 'Kesin net (kg)', 'Tutar (TL)'],
    ...d.teslimatlar.map((t) => [t.fisId, csvTarih(t.teslimGunu), durumAdi(t.durum), t.kaliteSinifiKodu, sayi(t.tartimNeti), sayi(t.kesinNet), sayi(t.tutar)]),
    ['Toplam', ...TOPLAM_BASLIKLARI],
    ['', ...toplamHucreleri(d.teslimatToplami)],
    [],
    ['Avanslar'],
    ['Avans', 'Veriliş günü', 'Tutar (TL)'],
    ...d.avanslar.map((a) => [a.id, csvTarih(a.verilisTarihi), sayi(a.tutar)]),
    ['Verilen avans', null, sayi(d.avansToplami)],
    [],
    ['Ödemeler'],
    ['Ödeme', 'Tarih', 'Fişler', 'Brüt (TL)', 'Kesinti (TL)', 'Avans mahsubu (TL)', 'Net (TL)'],
    ...d.odemeler.map((o) => [o.id, csvTarih(o.odemeTarihi), o.fisIdleri.map((f) => `#${f}`).join(' '),
      sayi(o.odemeBrutu), sayi(o.kesintiToplami), sayi(o.mahsupToplami), sayi(o.netOdeme)]),
    ['Toplam', null, null, sayi(d.odemeBrutuToplami), sayi(d.kesintiToplami), sayi(d.mahsupToplami), sayi(d.netOdemeToplami)],
  ];
}

/** Tarayıcıda dosya olarak indirir (yalnız arayüz; testte çağrılmaz). */
export function csvIndir(dosyaAdi: string, satirlar: Hucre[][]): void {
  const blob = new Blob([csvOlustur(satirlar)], { type: 'text/csv;charset=utf-8' });
  const adres = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = adres;
  a.download = dosyaAdi;
  document.body.appendChild(a);
  a.click();
  a.remove();
  URL.revokeObjectURL(adres);
}
