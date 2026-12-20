// Gİ-01 / Gİ-02 / Gİ-03: üretici kaydı ve güncellemesi (docs/KABUL_KRITERLERI.md,
// API_SOZLESMESI.md "Üretici").

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, guncelle, oku, kaydet, hataBekle, gecerliTc, bozukTc, onuncuHanesiBozukTc, gecerliIban, yeniUretici, tart } from './istemci.mjs';

const govde = (ek) => ({ adSoyad: 'Gİ-01 Deneme', kimlikNo: gecerliTc(), kayitTuru: 'URETICI', ...ek });

test('Gİ-01: geçerli TC ile kayıt 201; listede ve detayda görünür', async () => {
  const y = await kaydet('/api/ureticiler', govde({ koyBolge: 'Kurtalan', telefon: '0532 123 45 67' }));
  assert.equal(y.uretici.adSoyad, 'Gİ-01 Deneme');
  assert.equal(y.uretici.kayitTuru, 'URETICI');
  assert.equal(y.uretici.koyBolge, 'Kurtalan');
  assert.equal((await oku(`/api/ureticiler/${y.uretici.id}`)).id, y.uretici.id);
  assert.ok((await oku('/api/ureticiler')).some((u) => u.id === y.uretici.id));
});

test('Gİ-01: kural ihlalleri 422, doğru alan; hiçbiri eklenmez', async () => {
  const once = (await oku('/api/ureticiler')).length;
  hataBekle(await gonder('/api/ureticiler', govde({ adSoyad: '   ' })), 422, 'AD_SOYAD_BOS', 'adSoyad');
  hataBekle(await gonder('/api/ureticiler', govde({ kimlikNo: bozukTc() })), 422, 'TC_KIMLIK_NO_GECERSIZ', 'kimlikNo');
  // Yalnız 10. hane yanlış (11. hane toplamı tutar): iki kontrol hanesi ayrı ayrı denetlenir.
  hataBekle(await gonder('/api/ureticiler', govde({ kimlikNo: onuncuHanesiBozukTc() })), 422, 'TC_KIMLIK_NO_GECERSIZ', 'kimlikNo');
  hataBekle(await gonder('/api/ureticiler', govde({ kimlikNo: '12345' })), 422, 'KIMLIK_NO_GECERSIZ', 'kimlikNo');
  // hane hesabı tutar ama 0 ile başlar
  hataBekle(await gonder('/api/ureticiler', govde({ kimlikNo: gecerliTc(0) })), 422, 'TC_KIMLIK_NO_GECERSIZ', 'kimlikNo');
  hataBekle(await gonder('/api/ureticiler', govde({ iban: 'TR000000000000000000000000' })), 422, 'IBAN_GECERSIZ', 'iban');
  hataBekle(await gonder('/api/ureticiler', govde({ telefon: '0212 000 00 00' })), 422, 'TELEFON_GECERSIZ', 'telefon');
  assert.equal((await oku('/api/ureticiler')).length, once);
});

test('Gİ-01 / S3: aynı kimlik no ikinci kez kaydedilemez', async () => {
  const tc = gecerliTc();
  await kaydet('/api/ureticiler', govde({ kimlikNo: tc }));
  hataBekle(await gonder('/api/ureticiler', govde({ kimlikNo: tc, adSoyad: 'Başka Ad' })), 422, 'KIMLIK_NO_ZATEN_KAYITLI', 'kimlikNo');
});

test('Gİ-01: 10 haneli vergi no kabul edilir, türü VKN', async () => {
  const vkn = String(1000000000 + Math.floor(Math.random() * 8999999999)).slice(0, 10);
  const y = await kaydet('/api/ureticiler', govde({ kimlikNo: vkn, kayitTuru: 'TUCCAR' }));
  assert.equal(y.uretici.kimlikTuru, 'VKN');
  assert.equal(y.uretici.kayitTuru, 'TUCCAR');
});

test('Gİ-02 / K47: PUT — kimlik değişmez (400); iban gönderilmezse değişmez, "" silinir', async () => {
  const iban = gecerliIban();
  const id = (await kaydet('/api/ureticiler', govde({ iban }))).uretici.id;
  const maskeli = (await oku(`/api/ureticiler/${id}`)).ibanMaskeli;
  assert.ok(maskeli);

  const kimlikli = await guncelle(`/api/ureticiler/${id}`, { adSoyad: 'X', kayitTuru: 'URETICI', kimlikNo: gecerliTc() });
  hataBekle(kimlikli, 400, 'GECERSIZ_ISTEK');

  const y1 = await guncelle(`/api/ureticiler/${id}`, { adSoyad: 'Yeni Ad', kayitTuru: 'ORTAK' });
  assert.equal(y1.durum, 200);
  assert.equal(y1.govde.islem.islem, 'GUNCELLENDI');
  assert.equal(y1.govde.uretici.adSoyad, 'Yeni Ad');
  assert.equal(y1.govde.uretici.ibanMaskeli, maskeli, 'iban gönderilmedi, değişmemeli');

  const y2 = await guncelle(`/api/ureticiler/${id}`, { adSoyad: 'Yeni Ad', kayitTuru: 'ORTAK', iban: '' });
  assert.equal(y2.durum, 200);
  assert.ok(!y2.govde.uretici.ibanMaskeli, 'iban "" ile silinmeliydi');

  hataBekle(await guncelle('/api/ureticiler/987654321', { adSoyad: 'X', kayitTuru: 'URETICI' }), 404, 'URETICI_BULUNAMADI', null);
  hataBekle(await guncelle(`/api/ureticiler/${id}`, { adSoyad: '', kayitTuru: 'URETICI' }), 422, 'AD_SOYAD_BOS', 'adSoyad');
});

test('Gİ-02: güncelleme geçmiş fişleri değiştirmez', async () => {
  const id = await yeniUretici();
  await tart(id, '100', '1');
  const once = await oku(`/api/kantar-fisleri?ureticiId=${id}`);
  await guncelle(`/api/ureticiler/${id}`, { adSoyad: 'Ad Değişti', kayitTuru: 'URETICI' });
  assert.deepEqual(await oku(`/api/kantar-fisleri?ureticiId=${id}`), once);
});
