// Gİ-05…Gİ-11: kalite analizi, kesin net, günlük fiyat ve fiş tutarı.
// Beklenen sayılar kâhinden (kahin.mjs) gelir, sistemden değil.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { gonder, oku, kaydet, hataBekle, yeniUretici, aktifSinif, bugununFiyati, tart, analizEt, sunucuBugunu, gunEkle } from './istemci.mjs';
import { kesinNet, fisTutari, kgYaz, tlYaz, gram } from './kahin.mjs';

test('Gİ-05.1: 1.250,500 / 15,933 / %12,50 / %2 → kâhinle aynı düşümler; Kalite Belirlendi; depoya teslim günüyle girer', async () => {
  const sinif = await aktifSinif();
  const fis = await tart(await yeniUretici(), '1250,500', '15,933');
  const k = kesinNet('1250.500', '15.933', '12.50', '2');

  const on = await gonder('/api/kalite-analizleri/onizleme', { fisId: fis.id, kaliteSinifiKodu: sinif, nemOrani: '12,50', yabanciMaddeOrani: '2' });
  assert.equal(on.durum, 200);
  assert.equal(on.govde.net, kgYaz(k.net));
  assert.equal((await oku(`/api/kantar-fisleri/${fis.id}`)).durum, 'KALITE_BEKLIYOR', 'önizleme yazmamalı');
  assert.deepEqual(await oku(`/api/depo/girisler?fisId=${fis.id}`), []);

  const y = await kaydet('/api/kalite-analizleri', { fisId: fis.id, kaliteSinifiKodu: sinif, nemOrani: '12,50', yabanciMaddeOrani: '2' });
  assert.equal(y.analiz.nemDusumu, kgYaz(k.nemDusumu));
  assert.equal(y.analiz.yabanciMaddeDusumu, kgYaz(k.yabanciMaddeDusumu));
  assert.equal(y.analiz.net, '1055.555');
  assert.equal(y.fisDurumu, 'KALITE_BELIRLENDI');

  const giris = await oku(`/api/depo/girisler?fisId=${fis.id}`);
  assert.equal(giris.length, 1);
  assert.equal(giris[0].miktar, '1055.555');
  assert.equal(giris[0].kaliteSinifiKodu, sinif);
  assert.equal(giris[0].tarih, fis.tartimZamani.slice(0, 10), 'depo girişi teslim günüyle (K40)');
});

test('Gİ-05 / K21: tam yarım gram yukarı yuvarlanır (100,100 kg × %0,50 = 0,5005 kg → 0,501)', async () => {
  const sinif = await aktifSinif();
  const fis = await tart(await yeniUretici(), '110.100', '10');
  const k = kesinNet('110.100', '10', '0.50', '0');
  assert.equal(kgYaz(k.nemDusumu), '0.501', 'kâhin: yarım yukarı');
  const y = await gonder('/api/kalite-analizleri/onizleme', { fisId: fis.id, kaliteSinifiKodu: sinif, nemOrani: '0,50', yabanciMaddeOrani: '0' });
  assert.equal(y.durum, 200);
  assert.equal(y.govde.nemDusumu, '0.501');
  assert.equal(y.govde.net, kgYaz(k.net));
});

test('Gİ-05: rastgele ölçümlerde sunucu ve kâhin aynı (yarım yukarı, aynı taban)', async () => {
  const sinif = await aktifSinif();
  const u = await yeniUretici();
  for (let i = 0; i < 8; i++) {
    const brut = (100 + Math.random() * 3000).toFixed(3);
    const dara = (Math.random() * 50).toFixed(3);
    const nem = (Math.random() * 20).toFixed(2);
    const ym = (Math.random() * 10).toFixed(2);
    const fis = await tart(u, brut, dara);
    const a = await analizEt(fis.id, sinif, nem, ym);
    const k = kesinNet(brut, dara, nem, ym);
    assert.deepEqual([a.nemDusumu, a.yabanciMaddeDusumu, a.net], [kgYaz(k.nemDusumu), kgYaz(k.yabanciMaddeDusumu), kgYaz(k.net)],
      `brüt ${brut}, dara ${dara}, nem %${nem}, y.m. %${ym}`);
  }
});

test('Gİ-06 / §4.3: kesin net > 0 sınırı; olmayan sınıf; oran 100\'ü aşamaz', async () => {
  const sinif = await aktifSinif();
  const fis = await tart(await yeniUretici(), '100', '0');
  const analiz = (ek) => gonder('/api/kalite-analizleri', { fisId: fis.id, kaliteSinifiKodu: sinif, nemOrani: '60', yabanciMaddeOrani: '40', ...ek });
  hataBekle(await analiz(), 422, 'NET_AGIRLIK_SIFIR_VEYA_EKSI', null);
  hataBekle(await analiz({ kaliteSinifiKodu: 'YOK_BOYLE_SINIF' }), 422, 'KALITE_SINIFI_BULUNAMADI', 'kaliteSinifiKodu');
  hataBekle(await analiz({ nemOrani: '100.01' }), 400, 'GECERSIZ_ISTEK', 'nemOrani');
  assert.equal((await oku(`/api/kantar-fisleri/${fis.id}`)).durum, 'KALITE_BEKLIYOR');
  // sınırın geçerli yanı: net 0,001 kg
  const y = await analiz({ nemOrani: '59.99', yabanciMaddeOrani: '40' });   // 100 kg × %99,99 → 0,010 kg kalır
  assert.equal(y.durum, 201);
  assert.equal(y.govde.analiz.net, kgYaz(kesinNet('100', '0', '59.99', '40').net));
});

test('Gİ-09 / D8: gün + sınıf başına tek fiyat; birim fiyat > 0 ve en fazla 2 ondalık', async () => {
  const sinif = await aktifSinif();
  const gun = gunEkle(await sunucuBugunu(), 400 + Math.floor(Math.random() * 3000));   // ileri bir gün: başka testle çakışmaz
  await kaydet('/api/gunluk-fiyatlar', { tarih: gun, kaliteSinifiKodu: sinif, birimFiyat: '100,50' });
  hataBekle(await gonder('/api/gunluk-fiyatlar', { tarih: gun, kaliteSinifiKodu: sinif, birimFiyat: '200' }), 422, 'FIYAT_ZATEN_GIRILMIS', 'tarih');
  assert.deepEqual((await oku(`/api/gunluk-fiyatlar?tarih=${gun}`)).filter((f) => f.kaliteSinifiKodu === sinif).map((f) => f.birimFiyat), ['100.50'], 'ilk fiyat kalmalı');
  hataBekle(await gonder('/api/gunluk-fiyatlar', { tarih: gunEkle(gun, 1), kaliteSinifiKodu: 'YOK_BOYLE_SINIF', birimFiyat: '1' }), 422, 'KALITE_SINIFI_BULUNAMADI', 'kaliteSinifiKodu');
  hataBekle(await gonder('/api/gunluk-fiyatlar', { tarih: gunEkle(gun, 1), kaliteSinifiKodu: sinif, birimFiyat: '0' }), 400, 'GECERSIZ_ISTEK', 'birimFiyat');
  hataBekle(await gonder('/api/gunluk-fiyatlar', { tarih: gunEkle(gun, 1), kaliteSinifiKodu: sinif, birimFiyat: '1.005' }), 400, 'GECERSIZ_ISTEK', 'birimFiyat');
});

test('Gİ-11: fiş tutarı = kesin net × teslim günü fiyatı, kuruşa bir kez yuvarlanır (kâhinle aynı)', async () => {
  const sinif = await aktifSinif();
  const birimFiyat = await bugununFiyati(sinif);
  const u = await yeniUretici();
  for (const [brut, dara, nem, ym] of [['1250.5', '15.933', '12.5', '2'], ['123.456', '0', '0', '0'], ['777.777', '7.777', '3.33', '1.11']]) {
    const fis = await tart(u, brut, dara);
    const a = await analizEt(fis.id, sinif, nem, ym);
    const y = await kaydet('/api/fis-fiyatlari', { fisId: fis.id });
    assert.equal(y.fiyat.birimFiyat, birimFiyat);
    assert.equal(y.fiyat.fiyatTarihi, fis.tartimZamani.slice(0, 10), 'teslim (tartım) gününün fiyatı (S7)');
    assert.equal(y.fiyat.tutar, tlYaz(fisTutari(gram(a.net), birimFiyat)), `${a.net} kg × ${birimFiyat}`);
    assert.equal(y.fisDurumu, 'FIYATLANDI');
  }
});

test('Gİ-10: teslim gününde sınıfın fiyatı yoksa fiyatlandırılmaz; önceki günün fiyatına bakılmaz', async (t) => {
  const bugun = await sunucuBugunu();
  const bugunFiyatli = new Set((await oku(`/api/gunluk-fiyatlar?tarih=${bugun}`)).map((f) => f.kaliteSinifiKodu));
  const siniflar = (await oku('/api/parametreler/kalite-siniflari')).filter((s) => s.aktif && !bugunFiyatli.has(s.kod));
  if (siniflar.length === 0) { t.skip('bugün her aktif sınıfın fiyatı var; sınanamaz'); return; }
  const sinif = siniflar[0].kod;
  const dun = await gonder('/api/gunluk-fiyatlar', { tarih: gunEkle(bugun, -1), kaliteSinifiKodu: sinif, birimFiyat: '250' });
  assert.ok([201, 422].includes(dun.durum));

  const fis = await tart(await yeniUretici(), '100', '1');
  await analizEt(fis.id, sinif);
  const bekleyen = (await oku('/api/fis-fiyatlari/bekleyenler')).find((b) => b.fisId === fis.id);
  assert.ok(bekleyen, 'fiş bekleyenler listesinde olmalı');
  assert.equal(bekleyen.onizleme, null);
  assert.equal(bekleyen.hata.kod, 'FIYAT_BULUNAMADI');

  hataBekle(await gonder('/api/fis-fiyatlari', { fisId: fis.id }), 422, 'FIYAT_BULUNAMADI', 'fisId');
  assert.equal((await oku(`/api/kantar-fisleri/${fis.id}`)).durum, 'KALITE_BELIRLENDI');
  assert.deepEqual(await oku(`/api/fis-fiyatlari?fisId=${fis.id}`), []);
});
