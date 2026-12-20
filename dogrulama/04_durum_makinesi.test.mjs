// docs/DURUM_VE_SOZLESMELER.md §3 geçiş tablosu, dışarıdan (yalnız HTTP).
//
// Ders kuralı (§4): her geçiş için bir olumlu test, her "—" hücresi için bir
// olumsuz test. Burada HTTP'den ulaşılabilen B (kalite analizi), C (fiyatlandır)
// ve D (ödeme) sütunlarının tamamı sınanır. A sütunu (otomatik kaliteye geçiş)
// kullanıcıya açık değildir; G sütununun (ödeme iptali) uç noktası yoktur.
// Reddedilen her olaydan sonra "hiçbir şey değişmez" de denetlenir.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, kaydet, hataBekle, yeniUretici, aktifSinif, bugununFiyati, tart, analizEt } from './istemci.mjs';

/** Bir üreticinin dört durumda birer fişi: {bekliyor, belirlendi, fiyatlandi, odemeyeHazir}. */
async function dortDurum() {
  const sinif = await aktifSinif();
  await bugununFiyati(sinif);
  const u = await yeniUretici();

  const hazir = await tart(u, '101', '1');
  await analizEt(hazir.id, sinif);
  await kaydet('/api/fis-fiyatlari', { fisId: hazir.id });
  await kaydet('/api/odemeler', { ureticiId: u });   // hazir → ODEMEYE_HAZIR

  const fiyatlandi = await tart(u, '102', '2');
  await analizEt(fiyatlandi.id, sinif);
  await kaydet('/api/fis-fiyatlari', { fisId: fiyatlandi.id });

  const belirlendi = await tart(u, '103', '3');
  await analizEt(belirlendi.id, sinif);

  const bekliyor = await tart(u, '104', '4');
  return { u, sinif, bekliyor: bekliyor.id, belirlendi: belirlendi.id, fiyatlandi: fiyatlandi.id, odemeyeHazir: hazir.id };
}

const durumu = async (id) => (await oku(`/api/kantar-fisleri/${id}`)).durum;

test('§3: dört fiş beklenen durumlarda; tam geçmiş sırayla tutulur', async () => {
  const f = await dortDurum();
  assert.equal(await durumu(f.bekliyor), 'KALITE_BEKLIYOR');
  assert.equal(await durumu(f.belirlendi), 'KALITE_BELIRLENDI');
  assert.equal(await durumu(f.fiyatlandi), 'FIYATLANDI');
  assert.equal(await durumu(f.odemeyeHazir), 'ODEMEYE_HAZIR');
  const gecmis = (await oku(`/api/kantar-fisleri/${f.odemeyeHazir}`)).durumGecmisi;
  assert.deepEqual(gecmis.map((d) => d.durum), ['TARTILDI', 'KALITE_BEKLIYOR', 'KALITE_BELIRLENDI', 'FIYATLANDI', 'ODEMEYE_HAZIR']);
  const zamanlar = gecmis.map((d) => d.zaman);
  assert.deepEqual([...zamanlar].sort(), zamanlar, 'geçmiş en eski başta olmalı');
});

test('§3 B sütunu: analiz yalnızca Kalite Bekliyor fişe; diğer 3 durumda FIS_KALITE_BEKLEMIYOR, hiçbir şey değişmez', async () => {
  const f = await dortDurum();
  for (const id of [f.belirlendi, f.fiyatlandi, f.odemeyeHazir]) {
    const fisOnce = await oku(`/api/kantar-fisleri/${id}`);
    const analizOnce = await oku(`/api/kalite-analizleri?fisId=${id}`);
    const depoOnce = await oku(`/api/depo/girisler?fisId=${id}`);
    const y = await gonder('/api/kalite-analizleri', { fisId: id, kaliteSinifiKodu: f.sinif, nemOrani: '1', yabanciMaddeOrani: '1' });
    hataBekle(y, 422, 'FIS_KALITE_BEKLEMIYOR', 'fisId');
    assert.deepEqual(await oku(`/api/kantar-fisleri/${id}`), fisOnce);
    assert.deepEqual(await oku(`/api/kalite-analizleri?fisId=${id}`), analizOnce);
    assert.deepEqual(await oku(`/api/depo/girisler?fisId=${id}`), depoOnce, 'ikinci depo girişi oluşmamalı');
  }
  // olumlu hücre
  const y = await kaydet('/api/kalite-analizleri', { fisId: f.bekliyor, kaliteSinifiKodu: f.sinif, nemOrani: '1', yabanciMaddeOrani: '1' });
  assert.equal(y.fisDurumu, 'KALITE_BELIRLENDI');
});

test('§3 C sütunu: fiyat yalnızca Kalite Belirlendi fişe; diğer 3 durumda FIS_FIYAT_BEKLEMIYOR, tutar değişmez', async () => {
  const f = await dortDurum();
  for (const id of [f.bekliyor, f.fiyatlandi, f.odemeyeHazir]) {
    const fisOnce = await oku(`/api/kantar-fisleri/${id}`);
    const fiyatOnce = await oku(`/api/fis-fiyatlari?fisId=${id}`);
    hataBekle(await gonder('/api/fis-fiyatlari', { fisId: id }), 422, 'FIS_FIYAT_BEKLEMIYOR', 'fisId');
    assert.deepEqual(await oku(`/api/kantar-fisleri/${id}`), fisOnce);
    assert.deepEqual(await oku(`/api/fis-fiyatlari?fisId=${id}`), fiyatOnce, 'ilk tutar sabit kalmalı (D7)');
  }
  const y = await kaydet('/api/fis-fiyatlari', { fisId: f.belirlendi });
  assert.equal(y.fisDurumu, 'FIYATLANDI');
});

test('§3 D sütunu: ödeme yalnızca Fiyatlandı fişleri seçer; diğerleri yok sayılır, ödenen ikinci kez ödenmez', async () => {
  const f = await dortDurum();
  const onizleme = await oku(`/api/odemeler/onizleme?ureticiId=${f.u}`);
  assert.deepEqual(onizleme.fisler.map((x) => x.fisId), [f.fiyatlandi]);

  const bekleyen = (await oku(`/api/odemeler/bekleyen-fisler?ureticiId=${f.u}`)).map((x) => x.fisId).sort((a, b) => a - b);
  assert.deepEqual(bekleyen, [f.belirlendi, f.bekliyor].sort((a, b) => a - b));

  const odeme = (await kaydet('/api/odemeler', { ureticiId: f.u })).odeme;
  assert.deepEqual(odeme.fisler.map((x) => x.fisId), [f.fiyatlandi]);
  assert.equal(await durumu(f.fiyatlandi), 'ODEMEYE_HAZIR');
  assert.equal(await durumu(f.bekliyor), 'KALITE_BEKLIYOR');
  assert.equal(await durumu(f.belirlendi), 'KALITE_BELIRLENDI');

  hataBekle(await gonder('/api/odemeler', { ureticiId: f.u }), 422, 'ODENECEK_FIS_YOK', 'ureticiId');
  const odemeler = await oku(`/api/odemeler?ureticiId=${f.u}`);
  const fisSayilari = new Map();
  for (const o of odemeler) for (const x of o.fisler) fisSayilari.set(x.fisId, (fisSayilari.get(x.fisId) ?? 0) + 1);
  for (const [fisId, kac] of fisSayilari) assert.equal(kac, 1, `fiş #${fisId} ${kac} ödemede (D9)`);
});

test('§4.3: olmayan fişe analiz ve fiyat → FIS_BULUNAMADI', async () => {
  const sinif = await aktifSinif();
  hataBekle(await gonder('/api/kalite-analizleri', { fisId: 987654321, kaliteSinifiKodu: sinif, nemOrani: '1', yabanciMaddeOrani: '1' }), 422, 'FIS_BULUNAMADI', 'fisId');
  hataBekle(await gonder('/api/fis-fiyatlari', { fisId: 987654321 }), 422, 'FIS_BULUNAMADI', 'fisId');
});
