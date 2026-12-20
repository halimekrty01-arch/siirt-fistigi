// docs/API_SOZLESMESI.md §1 "Ortak kurallar": her uç noktada geçerli olan
// biçim sözleşmesi. Hyrum yasası: gözlenebilen her davranışa birileri bağımlı
// olur; bu yüzden biçim de sözleşmedir ve test edilir.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { getir, gonder, istek, oku, kaydet, hataBekle, yeniUretici, tart, gecerliTc, gecerliIban } from './istemci.mjs';

const KG = /^-?\d+\.\d{3}$/;
const TL = /^-?\d+\.\d{2}$/;
const ZAMAN = /^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}(:\d{2})?$/;   // saat dilimi eki yok

test('§1: sistem ayakta — GET /api/durum', async () => {
  assert.deepEqual(await oku('/api/durum'), { durum: 'calisiyor' });
});

test('§1: hata gövdesi tam olarak {kod, mesaj, alan}', async () => {
  const y = await gonder('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '0', dara: '0' });
  hataBekle(y, 422, 'BRUT_SIFIR_VEYA_EKSI', 'brut');
  assert.deepEqual(Object.keys(y.govde).sort(), ['alan', 'kod', 'mesaj']);
});

test('§1: okunamayan JSON → 400 GECERSIZ_ISTEK, hiçbir şey yazılmaz', async () => {
  const once = (await oku('/api/kantar-fisleri')).length;
  const y = await istek('POST', '/api/kantar-fisleri', undefined, '{"ureticiId": 1, "brut": ');
  hataBekle(y, 400, 'GECERSIZ_ISTEK');
  assert.equal((await oku('/api/kantar-fisleri')).length, once);
});

test('§1: binlik ayırıcı reddedilir (S1) — "1.250,5" → 400, alan = brut', async () => {
  const y = await gonder('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '1.250,5', dara: '0' });
  hataBekle(y, 400, 'GECERSIZ_ISTEK', 'brut');
});

test('§1: ağırlıkta 3\'ten fazla ondalık → 400, alan = dara', async () => {
  const y = await gonder('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '100', dara: '1,0001' });
  hataBekle(y, 400, 'GECERSIZ_ISTEK', 'dara');
});

test('§1: virgül de nokta da ondalık ayırıcı; yanıtta sayı metindir, ayırıcı nokta', async () => {
  const u = await yeniUretici();
  const a = await tart(u, '1250,5', '15.933');
  assert.equal(a.brut, '1250.500');
  assert.equal(a.dara, '15.933');
  assert.equal(a.tartimNeti, '1234.567');
  for (const alan of ['brut', 'dara', 'tartimNeti']) assert.match(a[alan], KG);
  assert.match(a.tartimZamani, ZAMAN);
});

test('§1: eksik ya da sayı olmayan sorgu parametresi → 400, alan = parametre adı', async () => {
  hataBekle(await getir('/api/odemeler/onizleme'), 400, 'GECERSIZ_ISTEK', 'ureticiId');
  hataBekle(await getir('/api/odemeler/onizleme?ureticiId=abc'), 400, 'GECERSIZ_ISTEK', 'ureticiId');
});

test('§1: detayda olmayan kayıt → 404 + kod, alan null (S31)', async () => {
  hataBekle(await getir('/api/ureticiler/987654321'), 404, 'URETICI_BULUNAMADI', null);
  hataBekle(await getir('/api/kantar-fisleri/987654321'), 404, 'FIS_BULUNAMADI', null);
});

test('§1 / K46: tek üretici için hesap yapan uç noktalar olmayan üreticide 422; liste süzgeci boş liste', async () => {
  for (const yol of ['/api/ureticiler/987654321/avans-durumu', '/api/ureticiler/987654321/hesap-ozeti',
    '/api/odemeler/onizleme?ureticiId=987654321', '/api/odemeler/bekleyen-fisler?ureticiId=987654321']) {
    hataBekle(await getir(yol), 422, 'URETICI_BULUNAMADI');
  }
  assert.deepEqual(await oku('/api/kantar-fisleri?ureticiId=987654321'), []);
  assert.deepEqual(await oku('/api/avanslar?ureticiId=987654321'), []);
});

test('§1 / K34: kimlik ve IBAN maskeli döner; tam değer hiçbir yanıtta yok', async () => {
  const tc = gecerliTc();
  const iban = gecerliIban();
  const y = await kaydet('/api/ureticiler', { adSoyad: 'Maske Deneme', kimlikNo: tc, kayitTuru: 'URETICI', iban });
  const u = y.uretici;
  assert.equal(u.kimlikTuru, 'TC');
  assert.equal(u.kimlikNoMaskeli, `${tc.slice(0, 3)}******${tc.slice(-2)}`);
  assert.equal(u.ibanMaskeli, `${iban.slice(0, 4)} **** ${iban.slice(-4)}`);
  const hepsi = JSON.stringify([y, await oku(`/api/ureticiler/${u.id}`), await oku('/api/ureticiler'), await oku('/api/islemler')]);
  assert.ok(!hepsi.includes(tc), 'tam kimlik no bir yanıtta göründü');
  assert.ok(!hepsi.includes(iban.slice(4)), 'tam IBAN bir yanıtta göründü');
});

test('§1 / K33: kayıt yanıtı işlem özeti taşır; aynı özet İşlem Günlüğü\'nde', async () => {
  const y = await kaydet('/api/kantar-fisleri', { ureticiId: await yeniUretici(), brut: '50', dara: '1' });
  const islem = y.islem;
  for (const alan of ['zaman', 'model', 'islem', 'kayitId', 'alanlar', 'kurallar']) assert.ok(alan in islem, `islem.${alan} yok`);
  assert.equal(islem.kayitId, y.fis.id);
  const gunluk = await oku('/api/islemler');
  assert.ok(gunluk.some((g) => g.model === islem.model && g.kayitId === islem.kayitId && g.zaman === islem.zaman),
    'işlem günlükte bulunamadı');
});

test('§1: para ve oran yanıtlarda 2 ondalık metin', async () => {
  const oranlar = await oku('/api/parametreler/kesintiler');
  for (const p of oranlar) assert.match(p.oran, TL);
  const fiyatlar = await oku('/api/gunluk-fiyatlar');
  for (const f of fiyatlar) assert.match(f.birimFiyat, TL);
});
