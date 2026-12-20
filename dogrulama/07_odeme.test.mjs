// Gİ-14…Gİ-17: ödeme zinciri uçtan uca (K16). Her beklenen sayı kâhinden:
// fiş tutarları → ödeme brütü → bugünün kesinti oranları → net alacak →
// avans mahsubu (en eskiden) → net ödeme.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, kaydet, hataBekle, yeniUretici, aktifSinif, fiyatlanmisFis, sunucuBugunu, gunEkle, bugunkuOranlar } from './istemci.mjs';
import { odeme, kurus, tlYaz } from './kahin.mjs';

/** Sunucunun ödeme dökümünü kâhinin sonucuyla karşılaştırır. */
function dokumKahinleAyni(d, k, mesaj) {
  assert.equal(d.odemeBrutu, tlYaz(k.brut), `${mesaj}: brüt`);
  const gelen = Object.fromEntries(d.kesintiler.map((s) => [s.tur, s.tutar]));
  const bek = Object.fromEntries(k.kesintiler.map((s) => [s.tur, tlYaz(s.tutar)]));
  assert.deepEqual(gelen, bek, `${mesaj}: kesintiler`);
  if ('kesintiToplami' in d) assert.equal(d.kesintiToplami, tlYaz(k.kesintiToplami), `${mesaj}: kesinti toplamı`);
  if ('netAlacak' in d) assert.equal(d.netAlacak, tlYaz(k.netAlacak), `${mesaj}: net alacak`);
  assert.deepEqual(d.avansMahsuplari.map((m) => [m.avansId, m.tutar]), k.mahsuplar.map((m) => [m.avansId, tlYaz(m.tutar)]), `${mesaj}: mahsuplar`);
  assert.equal(d.netOdeme, tlYaz(k.netOdeme), `${mesaj}: net ödeme`);
}

test('Gİ-14…17: iki fiş + iki avans; en eski avans önce (numara sırası değil); net 0; kalan avans ikinci ödemede', async (t) => {
  const oranlar = await bugunkuOranlar();
  const bugun = await sunucuBugunu();
  const sinif = await aktifSinif();
  const u = await yeniUretici();

  const a = await fiyatlanmisFis(u, sinif, '1250.5', '15.933', '12.5', '2');
  const b = await fiyatlanmisFis(u, sinif, '333.333', '3.333', '7.77', '1.23');
  const tutarlar = [kurus(a.fiyat.tutar), kurus(b.fiyat.tutar)];
  const brut = tutarlar.reduce((x, y) => x + y, 0n);
  if (odeme(tutarlar, oranlar, []) === null) { t.skip('bugünkü kesinti oranları brütü aşıyor'); return; }

  // Önce YENİ tarihli avans girilir (küçük numara), sonra ESKİ tarihli (büyük numara):
  // "en eski" numara sırasıyla karıştırılırsa test yakalar.
  const yeni = (await kaydet('/api/avanslar', { ureticiId: u, verilisTarihi: gunEkle(bugun, -5), tutar: tlYaz(brut) })).avans;
  const eski = (await kaydet('/api/avanslar', { ureticiId: u, verilisTarihi: gunEkle(bugun, -10), tutar: '1000.00' })).avans;
  assert.ok(yeni.id < eski.id);
  const avanslar = [{ id: yeni.id, tarih: yeni.verilisTarihi, kalan: kurus(yeni.tutar) }, { id: eski.id, tarih: eski.verilisTarihi, kalan: kurus(eski.tutar) }];

  const k1 = odeme(tutarlar, oranlar, avanslar);
  assert.equal(k1.mahsuplar[0].avansId, eski.id, 'kâhin: en eski avans önce');

  const on = await oku(`/api/odemeler/onizleme?ureticiId=${u}`);
  assert.equal(on.odemeTarihi, bugun);
  assert.deepEqual(on.fisler.map((f) => f.fisId).sort((x, y) => x - y), [a.fis.id, b.fis.id].sort((x, y) => x - y));
  dokumKahinleAyni(on, k1, 'önizleme');
  assert.equal(on.netOdeme, '0.00', 'avans alacaktan büyük: net 0 (0\'ın altına düşmez)');
  assert.equal((await oku(`/api/ureticiler/${u}/hesap-ozeti`)).netOdeme, on.netOdeme);

  const kayit = (await kaydet('/api/odemeler', { ureticiId: u })).odeme;
  dokumKahinleAyni(kayit, k1, 'kayıt');
  assert.equal(kayit.odemeTarihi, bugun);

  const acik = avanslar.reduce((t2, x) => t2 + x.kalan, 0n) - k1.mahsupToplami;
  assert.equal((await oku(`/api/ureticiler/${u}/avans-durumu`)).acikAvansToplami, tlYaz(acik));
  hataBekle(await gonder('/api/odemeler', { ureticiId: u }), 422, 'ODENECEK_FIS_YOK', 'ureticiId');
  const ozet = await oku(`/api/ureticiler/${u}/hesap-ozeti`);
  assert.equal(ozet.netOdeme, null, '"yok" ≠ 0');

  // İkinci ödeme: yalnızca yeni fiş; kalan avans düşülür.
  const c = await fiyatlanmisFis(u, sinif, '50', '1', '0', '0');
  for (const m of k1.mahsuplar) avanslar.find((x) => x.id === m.avansId).kalan -= m.tutar;
  const k2 = odeme([kurus(c.fiyat.tutar)], oranlar, avanslar);
  const ikinci = (await kaydet('/api/odemeler', { ureticiId: u })).odeme;
  assert.deepEqual(ikinci.fisler.map((f) => f.fisId), [c.fis.id]);
  dokumKahinleAyni(ikinci, k2, 'ikinci ödeme');
  const odemeler = await oku(`/api/odemeler?ureticiId=${u}`);
  assert.equal(odemeler.length, 2);
  // Kaydedilen, sonradan okununca da aynı (veritabanına doğru sütunlar yazıldı mı?).
  dokumKahinleAyni(odemeler.find((o) => o.id === ikinci.id), k2, 'okunan ikinci ödeme');
  dokumKahinleAyni(odemeler.find((o) => o.id !== ikinci.id), k1, 'okunan ilk ödeme');
});

test('Gİ-16: aynı gün iki avans → küçük numaralı önce mahsup edilir', async (t) => {
  const oranlar = await bugunkuOranlar();
  const bugun = await sunucuBugunu();
  const sinif = await aktifSinif();
  const u = await yeniUretici();
  const f = await fiyatlanmisFis(u, sinif, '20', '0', '0', '0');
  const k0 = odeme([kurus(f.fiyat.tutar)], oranlar, []);
  if (k0 === null || k0.netAlacak === 0n) { t.skip('net alacak yok'); return; }
  const gun = gunEkle(bugun, -3);
  const ilk = (await kaydet('/api/avanslar', { ureticiId: u, verilisTarihi: gun, tutar: tlYaz(k0.netAlacak) })).avans;
  const ikinci = (await kaydet('/api/avanslar', { ureticiId: u, verilisTarihi: gun, tutar: tlYaz(k0.netAlacak) })).avans;
  const d = await oku(`/api/odemeler/onizleme?ureticiId=${u}`);
  assert.deepEqual(d.avansMahsuplari.map((m) => m.avansId), [ilk.id]);
  assert.notEqual(ilk.id, ikinci.id);
});

test('Gİ-15: avans yoksa net ödeme = net alacak; önizleme hiçbir şey yazmaz', async (t) => {
  const oranlar = await bugunkuOranlar();
  const u = await yeniUretici();
  const f = await fiyatlanmisFis(u, await aktifSinif(), '400', '4', '3', '1');
  const k = odeme([kurus(f.fiyat.tutar)], oranlar, []);
  if (k === null) { t.skip('bugünkü kesinti oranları brütü aşıyor'); return; }
  const d1 = await oku(`/api/odemeler/onizleme?ureticiId=${u}`);
  const d2 = await oku(`/api/odemeler/onizleme?ureticiId=${u}`);
  assert.deepEqual(d1, d2);
  dokumKahinleAyni(d1, k, 'avanssız');
  assert.equal(d1.netOdeme, d1.netAlacak);
  assert.deepEqual(await oku(`/api/odemeler?ureticiId=${u}`), []);
  assert.equal((await oku(`/api/kantar-fisleri/${f.fis.id}`)).durum, 'FIYATLANDI');
});

test('Gİ-17: fiyatlanmış fişi olmayan üretici ödenmez', async () => {
  const u = await yeniUretici();
  hataBekle(await gonder('/api/odemeler', { ureticiId: u }), 422, 'ODENECEK_FIS_YOK', 'ureticiId');
  hataBekle(await gonder('/api/odemeler', { ureticiId: 987654321 }), 422, 'URETICI_BULUNAMADI', 'ureticiId');
  assert.deepEqual(await oku(`/api/odemeler?ureticiId=${u}`), []);
});
