// DURUM_VE_SOZLESMELER §9 / S32: aynı anda gelen istekler. Tek kullanıcılı
// kullanımda görünmeyen yarış durumlarını dışarıdan sınar (K50). Bu paketin
// ilk çalıştırması bizim sunucumuzda iki hata buldu: açılışta gelen istek
// uygulamayı düşürüyordu, aynı anda iki ödemeden biri 500 alıyordu.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, yeniUretici, aktifSinif, fiyatlanmisFis } from './istemci.mjs';

/** n isteği aynı anda gönderir; {durum: adet} döner, 5xx görürse düşer. */
async function ayniAnda(n, istek) {
  const yanitlar = await Promise.all(Array.from({ length: n }, istek));
  const sayim = {};
  for (const y of yanitlar) {
    assert.ok(y.durum < 500, `sunucu hatası ${y.durum}: ${JSON.stringify(y.govde)}`);
    sayim[y.durum] = (sayim[y.durum] ?? 0) + 1;
  }
  return { sayim, yanitlar };
}

test('S32 / D9: aynı üreticiye aynı anda 6 ödeme isteği → tam biri kaydedilir, fiş bir kez ödenir', async () => {
  const u = await yeniUretici();
  const f = await fiyatlanmisFis(u, await aktifSinif(), '200', '0', '0', '0');
  const { sayim, yanitlar } = await ayniAnda(6, () => gonder('/api/odemeler', { ureticiId: u }));
  assert.deepEqual(sayim, { 201: 1, 422: 5 });
  for (const y of yanitlar.filter((x) => x.durum === 422)) assert.equal(y.govde.kod, 'ODENECEK_FIS_YOK');
  const odemeler = await oku(`/api/odemeler?ureticiId=${u}`);
  assert.equal(odemeler.length, 1);
  assert.deepEqual(odemeler[0].fisler.map((x) => x.fisId), [f.fis.id]);
});

test('S32 / D6: aynı fişe aynı anda 5 kalite analizi → tam biri kaydedilir, tek depo girişi', async () => {
  const sinif = await aktifSinif();
  const fis = (await gonder('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '100', dara: '1' })).govde.fis;
  const { sayim } = await ayniAnda(5, () => gonder('/api/kalite-analizleri', { fisId: fis.id, kaliteSinifiKodu: sinif, nemOrani: '1', yabanciMaddeOrani: '1' }));
  assert.equal(sayim[201], 1, JSON.stringify(sayim));
  assert.equal((await oku(`/api/kalite-analizleri?fisId=${fis.id}`)).length, 1);
  assert.equal((await oku(`/api/depo/girisler?fisId=${fis.id}`)).length, 1);
});

test('S32: aynı anda 20 tartım → hepsi kaydedilir, numaralar farklı', async () => {
  const u = await yeniUretici();
  const { sayim, yanitlar } = await ayniAnda(20, () => gonder('/api/kantar-fisleri', { ureticiId: u, brut: '10', dara: '1' }));
  assert.deepEqual(sayim, { 201: 20 });
  assert.equal(new Set(yanitlar.map((y) => y.govde.fis.id)).size, 20);
  assert.equal((await oku(`/api/kantar-fisleri?ureticiId=${u}`)).length, 20);
});
