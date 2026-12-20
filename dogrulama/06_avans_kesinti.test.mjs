// Gİ-12 / Gİ-13 / Gİ-14: avans kaydı ve tarihli kesinti oranları.
// Kesinti oranları uzak bir gelecek yılında ve bu çalıştırmaya özgü tür
// adıyla girilir: bugünkü ödemeleri ve başka testleri etkilemez.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, kaydet, hataBekle, yeniUretici, sunucuBugunu, gunEkle, ETIKET } from './istemci.mjs';
import { kesintiler, gecerliOranlar, kurus, tlYaz, bazPuan } from './kahin.mjs';

const YIL = 2200 + Math.floor(Math.random() * 600);
const TUR = `Doğrulama fonu ${ETIKET}`;

test('Gİ-12: avans > 0 ve tarihi bugünden sonra değil; açık toplam görünür', async () => {
  const u = await yeniUretici();
  const bugun = await sunucuBugunu();
  const avans = (tutar, verilisTarihi = bugun) => gonder('/api/avanslar', { ureticiId: u, verilisTarihi, tutar });
  hataBekle(await avans('0'), 422, 'AVANS_TUTARI_GECERSIZ', 'tutar');
  hataBekle(await avans('-5'), 422, 'AVANS_TUTARI_GECERSIZ', 'tutar');
  hataBekle(await avans('10', gunEkle(bugun, 1)), 422, 'AVANS_TARIHI_GELECEKTE', 'verilisTarihi');
  hataBekle(await gonder('/api/avanslar', { ureticiId: 987654321, verilisTarihi: bugun, tutar: '10' }), 422, 'URETICI_BULUNAMADI', 'ureticiId');
  hataBekle(await avans('10,005'), 400, 'GECERSIZ_ISTEK', 'tutar');
  assert.deepEqual(await oku(`/api/avanslar?ureticiId=${u}`), []);

  assert.equal((await avans('1500,50')).durum, 201);   // bugün: sınırın geçerli yanı
  assert.equal((await avans('0,01', gunEkle(bugun, -30))).durum, 201);
  const d = await oku(`/api/ureticiler/${u}/avans-durumu`);
  assert.equal(d.avansSayisi, 2);
  assert.equal(d.acikAvansToplami, '1500.51');
});

test('Gİ-13 / D14: aynı tür için tarihler çakışamaz (uç günler dahil, büyük/küçük harf farksız)', async () => {
  const p = (ek) => gonder('/api/parametreler/kesintiler', { tur: TUR, oran: '1', baslangic: `${YIL}-01-01`, bitis: `${YIL}-06-30`, ...ek });
  const ilk = await p();
  assert.equal(ilk.durum, 201);
  assert.equal(ilk.govde.parametre.oran, '1.00');

  hataBekle(await p({ baslangic: `${YIL}-06-30`, bitis: null }), 422, 'KESINTI_TARIH_CAKISMASI', 'baslangic');
  // Türkçe büyük harf: i → İ (toUpperCase() "I" yapardı; Türkçede I'nın küçüğü ı'dır).
  hataBekle(await p({ tur: TUR.toLocaleUpperCase('tr-TR'), baslangic: `${YIL}-03-01`, bitis: `${YIL}-03-02` }), 422, 'KESINTI_TARIH_CAKISMASI', 'baslangic');
  hataBekle(await p({ baslangic: `${YIL}-09-01`, bitis: `${YIL}-08-31` }), 422, 'KESINTI_TARIHLERI_GECERSIZ', 'bitis');
  hataBekle(await p({ tur: '  ', baslangic: `${YIL + 1}-01-01` }), 422, 'KESINTI_TURU_BOS', 'tur');
  hataBekle(await p({ oran: '100.01', baslangic: `${YIL + 1}-01-01` }), 400, 'GECERSIZ_ISTEK', 'oran');

  const tekGun = await p({ baslangic: `${YIL}-07-01`, bitis: `${YIL}-07-01`, oran: '2' });   // bitişikte, çakışmaz
  assert.equal(tekGun.durum, 201);
  const suresiz = await p({ baslangic: `${YIL}-07-02`, bitis: null, oran: '3' });
  assert.equal(suresiz.durum, 201);
  assert.ok(suresiz.govde.parametre.bitis == null);

  // bitir
  const id = suresiz.govde.parametre.id;
  hataBekle(await gonder(`/api/parametreler/kesintiler/${id}/bitir`, { bitis: `${YIL}-07-01` }), 422, 'KESINTI_TARIHLERI_GECERSIZ', 'bitis');
  const bitti = await kaydet(`/api/parametreler/kesintiler/${id}/bitir`, { bitis: `${YIL}-12-31` }, 200);
  assert.equal(bitti.parametre.bitis, `${YIL}-12-31`);
  assert.equal(bitti.islem.islem, 'GUNCELLENDI');
  hataBekle(await gonder(`/api/parametreler/kesintiler/${id}/bitir`, { bitis: `${YIL}-12-31` }), 422, 'KESINTI_ZATEN_BITMIS', 'bitis');
  hataBekle(await gonder('/api/parametreler/kesintiler/987654321/bitir', { bitis: `${YIL}-12-31` }), 422, 'KESINTI_PARAMETRESI_BULUNAMADI', null);
  // bitirilen aralıktan sonrası artık boş
  assert.equal((await p({ baslangic: `${YIL + 1}-01-01`, bitis: null, oran: '4' })).durum, 201);
});

test('Gİ-14: önizleme o günün oranlarıyla, brüt üzerinden; bitiş günü dahil (kâhinle aynı)', async () => {
  await kaydet('/api/parametreler/kesintiler', { tur: `${TUR} B`, oran: '0.20', baslangic: `${YIL}-01-01`, bitis: `${YIL}-12-31` });
  await kaydet('/api/parametreler/kesintiler', { tur: `${TUR} B`, oran: '0.30', baslangic: `${YIL + 1}-01-01`, bitis: null });
  const hepsi = await oku('/api/parametreler/kesintiler');
  for (const tarih of [`${YIL}-12-31`, `${YIL + 1}-01-01`, `${YIL}-06-30`, `${YIL}-07-01`]) {
    for (const brut of ['100000', '20.50', '12345.67']) {
      const beklenen = kesintiler(kurus(brut), gecerliOranlar(hepsi, tarih));
      const y = await gonder('/api/kesintiler/onizleme', { brut, tarih });
      if (beklenen === null) { hataBekle(y, 422, 'KESINTI_TOPLAMI_BRUTU_ASIYOR', 'brut'); continue; }
      assert.equal(y.durum, 200, JSON.stringify(y.govde));
      const gelen = Object.fromEntries(y.govde.satirlar.map((s) => [s.tur, s.tutar]));
      const bek = Object.fromEntries(beklenen.satirlar.map((s) => [s.tur, tlYaz(s.tutar)]));
      assert.deepEqual(gelen, bek, `${tarih} / ${brut}`);
      assert.equal(y.govde.toplam, tlYaz(beklenen.toplam));
      assert.equal(y.govde.kalan, tlYaz(beklenen.kalan));
    }
  }
});

test('Gİ-14 / D11: toplam oran tam %100 → kesinti = brüt, kalan 0 (kabul); %100,01 → hesap yok', async (t) => {
  const yil = YIL + 51;
  const gun = `${yil}-03-01`;
  const diger = gecerliOranlar(await oku('/api/parametreler/kesintiler'), gun);
  const digerBazPuan = diger.reduce((s, p) => s + Number(bazPuan(p.oran)), 0);
  if (digerBazPuan >= 9999) { t.skip('o gün başka oranlar zaten %100'); return; }
  const tamamlayan = (10000 - digerBazPuan) / 100;          // diğerleriyle toplam tam %100
  await kaydet('/api/parametreler/kesintiler', { tur: `${TUR} Eşit`, oran: tamamlayan.toFixed(2), baslangic: gun, bitis: gun });
  const esit = await gonder('/api/kesintiler/onizleme', { brut: '1000', tarih: gun });
  assert.equal(esit.durum, 200, 'kesinti toplamı = brüt kabul edilir');
  assert.equal(esit.govde.kalan, '0.00');
  assert.equal(esit.govde.toplam, '1000.00');
  await kaydet('/api/parametreler/kesintiler', { tur: `${TUR} Fazla`, oran: '0.01', baslangic: gun, bitis: gun });
  hataBekle(await gonder('/api/kesintiler/onizleme', { brut: '1000', tarih: gun }), 422, 'KESINTI_TOPLAMI_BRUTU_ASIYOR', 'brut');
});

test('Gİ-14 / D11: kesintiler brütü aşarsa hesap yok; tam eşitse kalan 0', async () => {
  const yil = YIL + 50;
  await kaydet('/api/parametreler/kesintiler', { tur: `${TUR} Tam`, oran: '100', baslangic: `${yil}-03-01`, bitis: `${yil}-03-01` });
  const hepsi = await oku('/api/parametreler/kesintiler');
  const beklenen = kesintiler(kurus('1000'), gecerliOranlar(hepsi, `${yil}-03-01`));
  const y = await gonder('/api/kesintiler/onizleme', { brut: '1000', tarih: `${yil}-03-01` });
  if (beklenen === null) {
    hataBekle(y, 422, 'KESINTI_TOPLAMI_BRUTU_ASIYOR', 'brut');   // başka süresiz oranlar da var: %100'ün üstü
  } else {
    assert.equal(y.durum, 200);
    assert.equal(y.govde.kalan, '0.00');                           // yalnızca %100: tam eşit
  }
});
