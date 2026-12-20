// Gİ-04 / Gİ-22: kantar tartımı (KABUL_KRITERLERI, DURUM_VE_SOZLESMELER §4.3
// "brüt > 0", "dara ≥ 0", "dara < brüt", "üretici kayıtlı": sınırın iki yanı).

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, kaydet, hataBekle, yeniUretici, sunucuBugunu } from './istemci.mjs';

test('Gİ-04: tartım neti = brüt − dara; durum Kalite Bekliyor; geçmiş TARTILDI → KALITE_BEKLIYOR', async () => {
  const u = await yeniUretici();
  const y = await kaydet('/api/kantar-fisleri', { ureticiId: u, brut: '1250,500', dara: '15,933', plakaVeyaPartiNo: '56 AB 123' });
  const f = y.fis;
  assert.equal(f.ureticiId, u);
  assert.equal(f.tartimNeti, '1234.567');
  assert.equal(f.plakaVeyaPartiNo, '56 AB 123');
  assert.equal(f.durum, 'KALITE_BEKLIYOR');
  assert.deepEqual(f.durumGecmisi.map((d) => d.durum), ['TARTILDI', 'KALITE_BEKLIYOR']);
  assert.equal(f.tartimZamani.slice(0, 10), await sunucuBugunu());
  assert.deepEqual(await oku(`/api/kantar-fisleri/${f.id}`), f);
});

test('Gİ-04 / D5: sınırların iki yanı — brüt > 0, dara ≥ 0, dara < brüt', async () => {
  const u = await yeniUretici();
  const fis = (brut, dara) => gonder('/api/kantar-fisleri', { ureticiId: u, brut, dara });
  hataBekle(await fis('0', '0'), 422, 'BRUT_SIFIR_VEYA_EKSI', 'brut');
  hataBekle(await fis('-1', '0'), 422, 'BRUT_SIFIR_VEYA_EKSI', 'brut');
  hataBekle(await fis('100', '-0.001'), 422, 'DARA_EKSI', 'dara');
  hataBekle(await fis('100', '100'), 422, 'DARA_BRUTTEN_BUYUK_VEYA_ESIT', 'dara');
  hataBekle(await fis('100', '150'), 422, 'DARA_BRUTTEN_BUYUK_VEYA_ESIT', 'dara');
  assert.deepEqual(await oku(`/api/kantar-fisleri?ureticiId=${u}`), [], 'reddedilen tartım yazılmamalı');

  const enKucuk = await fis('0.001', '0');
  assert.equal(enKucuk.durum, 201);
  assert.equal(enKucuk.govde.fis.tartimNeti, '0.001');
  const birGramAz = await fis('100', '99.999');
  assert.equal(birGramAz.durum, 201);
  assert.equal(birGramAz.govde.fis.tartimNeti, '0.001');
  assert.equal((await fis('100', '0')).durum, 201, 'dara 0 kabul edilmeli');
});

test('Gİ-22: ilk çiğnenen kural bildirilir (brüt hem 0 hem dara eksi → brüt)', async () => {
  hataBekle(await gonder('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '0', dara: '-1' }), 422, 'BRUT_SIFIR_VEYA_EKSI', 'brut');
});

test('Gİ-04: kayıtsız üreticiye fiş kesilmez', async () => {
  hataBekle(await gonder('/api/kantar-fisleri', { ureticiId: 987654321, brut: '100', dara: '1' }), 422, 'URETICI_BULUNAMADI', 'ureticiId');
});

test('Gİ-04 / S15: aynı gün ikinci tartım yeni fiştir; yanıt aynı gün önceki tartım sayısını verir', async () => {
  const u = await yeniUretici();
  const a = await kaydet('/api/kantar-fisleri', { ureticiId: u, brut: '100', dara: '1' });
  const b = await kaydet('/api/kantar-fisleri', { ureticiId: u, brut: '200', dara: '2' });
  assert.equal(a.ayniGunOncekiTartimSayisi, 0);
  assert.equal(b.ayniGunOncekiTartimSayisi, 1);
  assert.notEqual(a.fis.id, b.fis.id);
  const liste = await oku(`/api/kantar-fisleri?ureticiId=${u}`);
  assert.deepEqual(liste.map((f) => f.id), [b.fis.id, a.fis.id], 'liste en yeni başta olmalı');
});

test('Gİ-04 / S15: "bugünkü tartım sayısı" yalnız bugünün fişlerini sayar (başka gündeki fişi olan üreticide)', async (t) => {
  const bugun = await sunucuBugunu();
  const fisler = await oku('/api/kantar-fisleri');
  const eski = fisler.find((f) => f.tartimZamani.slice(0, 10) !== bugun);
  if (!eski) { t.skip('başka günde fişi olan üretici yok (veritabanı boş başladı)'); return; }
  const u = eski.ureticiId;
  const bugunku = (await oku(`/api/kantar-fisleri?ureticiId=${u}`)).filter((f) => f.tartimZamani.slice(0, 10) === bugun).length;
  const on = await gonder('/api/kantar-fisleri/onizleme', { ureticiId: u, brut: '10', dara: '1' });
  assert.equal(on.durum, 200);
  assert.equal(on.govde.bugunkuTartimSayisi, bugunku);
  const y = await kaydet('/api/kantar-fisleri', { ureticiId: u, brut: '10', dara: '1' });
  assert.equal(y.ayniGunOncekiTartimSayisi, bugunku);
});

test('Gİ-04: önizleme hesaplar ama yazmaz; boş brüt/dara → tartimNeti null', async () => {
  const u = await yeniUretici();
  const y = await gonder('/api/kantar-fisleri/onizleme', { ureticiId: u, brut: '500', dara: '4,5' });
  assert.equal(y.durum, 200);
  assert.equal(y.govde.tartimNeti, '495.500');
  assert.equal(y.govde.bugunkuTartimSayisi, 0);
  const bos = await gonder('/api/kantar-fisleri/onizleme', { ureticiId: u });
  assert.equal(bos.durum, 200);
  assert.equal(bos.govde.tartimNeti, null);
  hataBekle(await gonder('/api/kantar-fisleri/onizleme', { ureticiId: u, brut: '5', dara: '5' }), 422, 'DARA_BRUTTEN_BUYUK_VEYA_ESIT', 'dara');
  assert.deepEqual(await oku(`/api/kantar-fisleri?ureticiId=${u}`), []);
});
