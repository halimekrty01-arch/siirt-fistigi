// Gİ-18…Gİ-21: depo stoku ve raporlar. Veritabanında başka kayıtlar da
// olabileceği için mutlak sayı değil, işlemden önce/sonra farkı denetlenir.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { getir, oku, kaydet, hataBekle, yeniUretici, aktifSinif, tart, analizEt, fiyatlanmisFis, sunucuBugunu, gunEkle, bugunkuOranlar } from './istemci.mjs';
import { gram, kurus, kgYaz, tlYaz, odeme } from './kahin.mjs';

const sinifMiktari = (stok, kod) => gram(stok.siniflar.find((s) => s.kod === kod)?.miktar ?? '0');

test('Gİ-18/19: tartım kantarda bekleyeni artırır; analiz stoğa kesin neti ekler, bekleyenden düşer', async () => {
  const sinif = await aktifSinif();
  const bugun = await sunucuBugunu();
  const s0 = await oku(`/api/depo/stok?tarih=${bugun}`);

  const fis = await tart(await yeniUretici(), '500.250', '5.250');
  const s1 = await oku(`/api/depo/stok?tarih=${bugun}`);
  assert.equal(kgYaz(gram(s1.kantardaBekleyen) - gram(s0.kantardaBekleyen)), '495.000');
  assert.equal(s1.bekleyenFisSayisi - s0.bekleyenFisSayisi, 1);
  assert.equal(s1.toplam, s0.toplam, 'kalitesiz fiş stoğa girmez (Gİ-19)');

  const a = await analizEt(fis.id, sinif, '4', '1');
  const s2 = await oku(`/api/depo/stok?tarih=${bugun}`);
  assert.equal(kgYaz(gram(s2.toplam) - gram(s0.toplam)), a.net);
  assert.equal(kgYaz(sinifMiktari(s2, sinif) - sinifMiktari(s0, sinif)), a.net);
  assert.equal(s2.girisSayisi - s0.girisSayisi, 1);
  assert.equal(s2.kantardaBekleyen, s0.kantardaBekleyen);
  assert.equal(s2.bekleyenFisSayisi, s0.bekleyenFisSayisi);

  const dun = await oku(`/api/depo/stok?tarih=${gunEkle(bugun, -1)}`);
  const dunOnce = gram(dun.toplam);
  assert.ok(gram(s2.toplam) - dunOnce >= gram(a.net), 'bugünkü giriş dünün stoğunda olmamalı');
});

test('Gİ-18: bugünkü tartım dünün "kantarda bekleyen"ine girmez (stok o tarihteki hâli)', async () => {
  const dun = gunEkle(await sunucuBugunu(), -1);
  const s0 = await oku(`/api/depo/stok?tarih=${dun}`);
  await tart(await yeniUretici(), '300', '3');
  const s1 = await oku(`/api/depo/stok?tarih=${dun}`);
  assert.equal(s1.kantardaBekleyen, s0.kantardaBekleyen);
  assert.equal(s1.bekleyenFisSayisi, s0.bekleyenFisSayisi);
});

test('Gİ-20/21: üretici dökümü — değeri olmayan fiş toplama 0 olarak girmez; fiş satırında null, toplamda sayısıyla', async () => {
  const sinif = await aktifSinif();
  const bugun = await sunucuBugunu();
  const bos = await yeniUretici();
  const db = await oku(`/api/raporlar/uretici-dokumu?ureticiId=${bos}&baslangic=${bugun}&bitis=${bugun}`);
  assert.equal(db.teslimatlar.length, 0);
  assert.equal(db.teslimatToplami.fisSayisi, 0);
  // Sözleşme (API_SOZLESMESI §3): toplam hiçbir zaman null değil; "yok", değerli fiş sayısının 0 olmasından okunur.
  assert.equal(db.teslimatToplami.kaliteliFisSayisi, 0);
  assert.equal(db.teslimatToplami.fiyatliFisSayisi, 0);
  assert.equal(db.teslimatToplami.kesinNet, '0.000');
  assert.equal(db.teslimatToplami.tutar, '0.00');

  const u = await yeniUretici();
  const fiyatli = await fiyatlanmisFis(u, sinif, '210', '10', '5', '5');
  const kalitesiz = await tart(u, '99', '9');
  const d = await oku(`/api/raporlar/uretici-dokumu?ureticiId=${u}&baslangic=${bugun}&bitis=${bugun}`);
  assert.equal(d.teslimatlar.length, 2);
  const satir = d.teslimatlar.find((x) => x.fisId === kalitesiz.id);
  assert.equal(satir.kesinNet, null);
  assert.equal(satir.tutar, null);
  const t = d.teslimatToplami;
  assert.equal(t.fisSayisi, 2);
  assert.equal(t.tartimNeti, kgYaz(gram(fiyatli.fis.tartimNeti) + gram(kalitesiz.tartimNeti)));
  assert.equal(t.kaliteliFisSayisi, 1);
  assert.equal(t.kesinNet, fiyatli.analiz.net);
  assert.equal(t.fiyatliFisSayisi, 1);
  assert.equal(t.tutar, fiyatli.fiyat.tutar);
});

test('Gİ-20: günlük alım özeti bugünün teslimatlarını sayar (önce/sonra farkı)', async () => {
  const bugun = await sunucuBugunu();
  const yol = `/api/raporlar/gunluk-alim?baslangic=${bugun}&bitis=${bugun}`;
  const once = (await oku(yol)).toplam;
  const fis = await tart(await yeniUretici(), '120', '20');
  const sonra = await oku(yol);
  assert.equal(sonra.toplam.fisSayisi - once.fisSayisi, 1);
  assert.equal(kgYaz(gram(sonra.toplam.tartimNeti) - gram(once.tartimNeti)), fis.tartimNeti);
  assert.equal(sonra.toplam.kaliteliFisSayisi, once.kaliteliFisSayisi, 'kalitesiz fiş kesin nete girmez');
  assert.ok(sonra.gunler.every((g) => g.gun === bugun));
});

test('Gİ-21: kesinti özeti kaydedilen ödemenin kesintilerini ödeme günüyle toplar', async (t) => {
  const bugun = await sunucuBugunu();
  const oranlar = await bugunkuOranlar();
  const yol = `/api/raporlar/kesinti-ozeti?baslangic=${bugun}&bitis=${bugun}`;
  const u = await yeniUretici();
  const f = await fiyatlanmisFis(u, await aktifSinif(), '300', '0', '0', '0');
  const k = odeme([kurus(f.fiyat.tutar)], oranlar, []);
  if (k === null) { t.skip('bugünkü kesinti oranları brütü aşıyor'); return; }
  const once = await oku(yol);
  await kaydet('/api/odemeler', { ureticiId: u });
  const sonra = await oku(yol);
  assert.equal(sonra.odemeSayisi - once.odemeSayisi, 1);
  assert.equal(tlYaz(kurus(sonra.odemeBrutuToplami) - kurus(once.odemeBrutuToplami)), f.fiyat.tutar);
  assert.equal(tlYaz(kurus(sonra.kesintiToplami) - kurus(once.kesintiToplami)), tlYaz(k.kesintiToplami));
});

test('Gİ-20: ters dönem → RAPOR_TARIHLERI_GECERSIZ (alan bitis); olmayan üretici 422', async () => {
  const bugun = await sunucuBugunu();
  const ters = `baslangic=${bugun}&bitis=${gunEkle(bugun, -1)}`;
  hataBekle(await getir(`/api/raporlar/gunluk-alim?${ters}`), 422, 'RAPOR_TARIHLERI_GECERSIZ', 'bitis');
  hataBekle(await getir(`/api/raporlar/kesinti-ozeti?${ters}`), 422, 'RAPOR_TARIHLERI_GECERSIZ', 'bitis');
  hataBekle(await getir(`/api/raporlar/uretici-dokumu?ureticiId=${await yeniUretici()}&${ters}`), 422, 'RAPOR_TARIHLERI_GECERSIZ', 'bitis');
  hataBekle(await getir('/api/raporlar/uretici-dokumu?ureticiId=987654321'), 422, 'URETICI_BULUNAMADI', 'ureticiId');
});
