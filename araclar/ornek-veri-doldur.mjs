#!/usr/bin/env node
// Sunum için ekranları dolduran KURGUSAL örnek kayıtlar (TASLAK VERİ, K24).
//
//   npm run ornek-veri                       → geliştirme sunucusu (8080)
//   $env:HEDEF_ADRES="http://localhost:8765"; npm run ornek-veri   → .exe paketi
//
// Neden betik, neden kodda değil? Kayıtlar yalnızca HTTP üzerinden, gerçek
// iş akışlarıyla girilir (tartım → kalite → fiyat → fiyatlandırma → avans →
// ödeme): her kural API'de denetlenir, hesapları sunucu yapar, her kayıt
// İşlem Günlüğü'ne düşer. Bu betik hiçbir şey HESAPLAMAZ (K32); yalnızca
// istek gönderir. "Bugün" sunucunun saatinden okunur (K7, K49) — sunum
// günü yeniden çalıştırılınca Pano'nun "bugün" kartları yine dolar.
//
// Tekrar çalıştırılabilir: o gün zaten örnek tartım varsa yeni tartım
// eklenmez; aynı fiyat/üretici/avans ikinci kez girilmez; ödenecek fiş yoksa
// ödeme atlanır. Giriş: örnek yönetici hesabı (yetki denetimi açık pakette de
// çalışır); başka hesap için $env:KULLANICI / $env:PAROLA.

const ADRES = (process.env.HEDEF_ADRES ?? 'http://127.0.0.1:8080').replace(/\/$/, '');
const KULLANICI = process.env.KULLANICI ?? 'yonetici';
const PAROLA = process.env.PAROLA ?? 'yonetici';
let cerez = '';

async function istek(yontem, yol, govde) {
  const y = await fetch(ADRES + yol, {
    method: yontem,
    headers: { 'Content-Type': 'application/json', ...(cerez ? { Cookie: cerez } : {}) },
    body: govde === undefined ? undefined : JSON.stringify(govde),
  });
  const metin = await y.text();
  let veri = null;
  try { veri = metin ? JSON.parse(metin) : null; } catch { veri = metin; }
  return { durum: y.status, veri, basliklar: y.headers };
}
const oku = async (yol) => {
  const y = await istek('GET', yol);
  if (y.durum !== 200) throw new Error(`${yol}: ${y.durum} ${JSON.stringify(y.veri)}`);
  return y.veri;
};
/** Kayıt; "zaten var" türü iş kuralı hatalarını (422) atlar, ötekilerde durur. */
async function kaydet(yol, govde, atlanabilir = []) {
  const y = await istek('POST', yol, govde);
  if (y.durum === 200 || y.durum === 201) return y.veri;
  if (y.durum === 422 && atlanabilir.includes(y.veri?.kod)) return null;
  throw new Error(`${yol} ${JSON.stringify(govde)} → ${y.durum} ${JSON.stringify(y.veri)}`);
}

/** Kontrol haneleri doğru TC (ilk dokuz hane sabit: tekrar çalıştırmada aynı numara). */
function tc(dokuz) {
  const d = dokuz.split('').map(Number);
  const tek = d[0] + d[2] + d[4] + d[6] + d[8];
  const cift = d[1] + d[3] + d[5] + d[7];
  d.push((((tek * 7 - cift) % 10) + 10) % 10);
  d.push(d.reduce((t, x) => t + x, 0) % 10);
  return d.join('');
}
/** mod-97'si tutan TR IBAN (hesap kısmı sabit). */
function iban(hesap16) {
  const bban = '000100' + hesap16;                      // 5 hane banka + 1 rezerv + 16 hesap
  const kontrol = String(98n - (BigInt(bban + '292700') % 97n)).padStart(2, '0');
  return 'TR' + kontrol + bban;
}
const gunEkle = (tarih, gun) => {
  const t = new Date(tarih + 'T00:00:00Z');
  t.setUTCDate(t.getUTCDate() + gun);
  return t.toISOString().slice(0, 10);
};

// ------------------------------------------------------------------ veriler
const YENI_URETICILER = [
  { adSoyad: 'Zeki Aslan', kimlikNo: tc('317452869'), kayitTuru: 'URETICI', telefon: '0532 111 22 33', koyBolge: 'Şirvan', iban: iban('0000000000001006') },
  { adSoyad: 'Gülsüm Kaplan', kimlikNo: tc('230456781'), kayitTuru: 'URETICI', telefon: '0544 222 33 44', koyBolge: 'Tillo', iban: iban('0000000000001007') },
  { adSoyad: 'Yusuf Er', kimlikNo: tc('250789123'), kayitTuru: 'URETICI', telefon: '0505 333 44 55', koyBolge: 'Kurtalan' },
];

/** Sınıf fiyatı (TL/kg), güne göre küçük artışla; yalnız girdi metni, hesap değil. */
const FIYAT = { ANA_CITLAK_1: ['286.50', '287.00', '288.00'], SINIF_2: ['251.00', '251.50', '252.50'], KAVLAK: ['210.50', '211.00', '212.00'], IC_FISTIK: ['521.00', '522.00', '524.00'] };

/** Bugünkü tartımlar: [üretici adı, brüt, dara, plaka, sınıf, nem, yabancı madde] — sınıf boşsa kalitede bekler. */
const BUGUN_TARTIMLAR = [
  ['Ahmet Yılmaz', '1180.400', '14.200', '56 AB 101', 'ANA_CITLAK_1', '8.50', '1.20'],
  ['Mehmet Demir', '742.300', '9.600', 'Parti 2026-044', 'SINIF_2', '10.20', '2.40'],
  ['Zeki Aslan', '1563.900', '21.300', '56 ZA 606', 'ANA_CITLAK_1', '7.80', '0.90'],
  ['Gülsüm Kaplan', '488.250', '6.400', '56 GK 707', 'IC_FISTIK', '6.50', '0.40'],
  ['Çelik Kardeşler (Hasan ve Ali Çelik)', '2214.600', '30.150', '56 CK 404', 'KAVLAK', '11.40', '3.20'],
  ['Yusuf Er', '655.700', '8.900', '56 YE 808', null, null, null],
  ['Botan Fıstık Ticaret', '3120.000', '41.800', '21 BT 505', null, null, null],
];

/** Kalitede bekleyen eski fişlere sonuç: üretici adına göre sınıf, nem, yabancı madde. */
const BEKLEYEN_KALITE = { 'Fatma Kaya': ['ANA_CITLAK_1', '9.10', '1.30'], 'Botan Fıstık Ticaret': ['SINIF_2', '10.80', '2.10'] };

/** Avanslar: [üretici adı, gün farkı (bugünden geri), tutar]. */
const AVANSLAR = [
  ['Fatma Kaya', -12, '15000.00'],
  ['Çelik Kardeşler (Hasan ve Ali Çelik)', -20, '40000.00'],
  ['Zeki Aslan', -5, '25000.00'],
  ['Yusuf Er', -2, '7500.00'],
];

/** Ödenecekler (ödenmeyenler "Ödenecek" listesinde kalsın diye hepsi değil). */
const ODEMELER = ['Fatma Kaya', 'Çelik Kardeşler (Hasan ve Ali Çelik)', 'Zeki Aslan', 'Ahmet Yılmaz'];

// ------------------------------------------------------------------ akış
async function main() {
  const giris = await istek('POST', '/api/oturum', { kullaniciAdi: KULLANICI, parola: PAROLA });
  if (giris.durum !== 200) throw new Error(`Giriş olmadı (${KULLANICI}): ${JSON.stringify(giris.veri)}`);
  cerez = (giris.basliklar.get('set-cookie') ?? '').split(';')[0];
  const bugun = (await oku('/api/depo/stok')).tarih;
  console.log(`Sunucu: ${ADRES} · bugün ${bugun} · giriş: ${KULLANICI}`);
  const sayac = { uretici: 0, fiyat: 0, tartim: 0, kalite: 0, fiyatlandirma: 0, avans: 0, odeme: 0 };

  // 1) Üreticiler
  let ureticiler = await oku('/api/ureticiler');
  for (const u of YENI_URETICILER) {
    if (ureticiler.some((x) => x.adSoyad === u.adSoyad)) continue;
    if (await kaydet('/api/ureticiler', u, ['KIMLIK_NO_ZATEN_KAYITLI'])) sayac.uretici++;
  }
  ureticiler = await oku('/api/ureticiler');
  const id = (ad) => {
    const u = ureticiler.find((x) => x.adSoyad === ad);
    if (!u) throw new Error(`Üretici yok: ${ad}`);
    return u.id;
  };

  // 2) Günlük fiyatlar: son iki gün ve bugün, her sınıf (girilmişse atlanır)
  const gunler = [gunEkle(bugun, -2), gunEkle(bugun, -1), bugun];
  for (const [sinif, fiyatlar] of Object.entries(FIYAT)) {
    for (const [i, tarih] of gunler.entries()) {
      if (await kaydet('/api/gunluk-fiyatlar', { tarih, kaliteSinifiKodu: sinif, birimFiyat: fiyatlar[i] }, ['FIYAT_ZATEN_GIRILMIS'])) sayac.fiyat++;
    }
  }

  // 3) Bugünkü tartımlar ve kaliteleri — bu betiğin bugünkü tartımları (aynı
  // plaka + brüt) zaten varsa eklenmez. "Bugün hiç tartım yoksa" denmez: boş
  // veritabanının TASLAK verisinde de bugün tarihli fişler var.
  const fisler = await oku('/api/kantar-fisleri');
  const eklenmis = fisler.some((f) => f.tartimZamani.startsWith(bugun)
    && BUGUN_TARTIMLAR.some(([, brut, , plaka]) => f.plakaVeyaPartiNo === plaka && f.brut === brut));
  if (!eklenmis) {
    for (const [ad, brut, dara, plaka, sinif, nem, ym] of BUGUN_TARTIMLAR) {
      const y = await kaydet('/api/kantar-fisleri', { ureticiId: id(ad), brut, dara, plakaVeyaPartiNo: plaka });
      sayac.tartim++;
      if (sinif) {
        await kaydet('/api/kalite-analizleri', { fisId: y.fis.id, kaliteSinifiKodu: sinif, nemOrani: nem, yabanciMaddeOrani: ym });
        sayac.kalite++;
      }
    }
  }

  // 4) Eski günlerden kalitede bekleyenler (bugünküler beklemeye devam eder)
  for (const f of await oku('/api/kantar-fisleri')) {
    if (f.durum !== 'KALITE_BEKLIYOR' || f.tartimZamani.startsWith(bugun)) continue;
    const ad = ureticiler.find((u) => u.id === f.ureticiId)?.adSoyad;
    const [sinif, nem, ym] = BEKLEYEN_KALITE[ad] ?? ['ANA_CITLAK_1', '9.50', '1.50'];
    await kaydet('/api/kalite-analizleri', { fisId: f.id, kaliteSinifiKodu: sinif, nemOrani: nem, yabanciMaddeOrani: ym });
    sayac.kalite++;
  }

  // 5) Kalitesi belli fişleri fiyatlandır (teslim gününün fiyatı yoksa atlanır)
  for (const f of await oku('/api/kantar-fisleri')) {
    if (f.durum !== 'KALITE_BELIRLENDI') continue;
    if (await kaydet('/api/fis-fiyatlari', { fisId: f.id }, ['FIYAT_BULUNAMADI'])) sayac.fiyatlandirma++;
  }

  // 6) Avanslar (aynı üretici + gün + tutar varsa atlanır)
  const avanslar = await oku('/api/avanslar');
  for (const [ad, fark, tutar] of AVANSLAR) {
    const verilisTarihi = gunEkle(bugun, fark);
    const u = id(ad);
    if (avanslar.some((a) => a.ureticiId === u && a.verilisTarihi === verilisTarihi && a.tutar === tutar)) continue;
    await kaydet('/api/avanslar', { ureticiId: u, verilisTarihi, tutar });
    sayac.avans++;
  }

  // 7) Ödemeler (ödenecek fişi olmayan atlanır)
  for (const ad of ODEMELER) {
    if (await kaydet('/api/odemeler', { ureticiId: id(ad) }, ['ODENECEK_FIS_YOK'])) sayac.odeme++;
  }

  console.log('Eklenen:', Object.entries(sayac).map(([k, v]) => `${k} ${v}`).join(', '));
  await istek('DELETE', '/api/oturum');
}

main().catch((e) => {
  console.error('Durdu:', e.message);
  process.exit(1);
});
