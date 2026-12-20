// Kâhinin kâhini: kahin.mjs, sunucuya hiç gitmeden, docs/KABUL_KRITERLERI.md'deki
// kabul örnekleriyle sınanır. Kâhin yanlışsa sunucuyla "anlaşması" hiçbir şey
// kanıtlamaz; bu yüzden paketin ilk dosyası budur.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { ayristir, kesinNet, fisTutari, kesintiler, mahsup, kgYaz, tlYaz, kurus, gram, gecerliOranlar, odeme } from './kahin.mjs';

test('sayı okuma: virgül ve nokta; binlik ayırıcı ve fazla ondalık reddedilir (S1)', () => {
  assert.equal(ayristir('1250,5', 3), 1250500n);
  assert.equal(ayristir('1250.500', 3), 1250500n);
  assert.throws(() => ayristir('1.250,5', 3));
  assert.throws(() => ayristir('1,2345', 3));
  assert.equal(kgYaz(5n), '0.005');
  assert.equal(tlYaz(-150n), '-1.50');
});

test('Gİ-05.1: 1.250,500 / 15,933 / %12,50 / %2 → 1.055,555 kg (zincirleme 1.058,641 değil)', () => {
  const s = kesinNet('1250.500', '15.933', '12.50', '2');
  assert.equal(kgYaz(s.tartimNeti), '1234.567');
  assert.equal(kgYaz(s.nemDusumu), '154.321');
  assert.equal(kgYaz(s.yabanciMaddeDusumu), '24.691');
  assert.equal(kgYaz(s.net), '1055.555');
});

test('Gİ-05: 1.000 kg, %10 nem, %5 yabancı madde → 850 kg (zincirleme 855 olurdu)', () => {
  assert.equal(kgYaz(kesinNet('1010', '10', '10', '5').net), '850.000');
});

test('Gİ-11.1: 123,456 kg × 285,50 = 35.246,69 TL (bir kez yuvarlanır); 0,5 kg × 0,01 = 0,01', () => {
  assert.equal(tlYaz(fisTutari(gram('123.456'), '285.50')), '35246.69');
  assert.equal(tlYaz(fisTutari(gram('0.5'), '0.01')), '0.01');
  assert.equal(tlYaz(fisTutari(gram('0.001'), '0.01')), '0.00');
});

test('Gİ-14.1: brüt 20,50 × %2 = 0,41 (fiş başına olsaydı 0,42); kalan 20,09', () => {
  const k = kesintiler(kurus('20.50'), [{ tur: 'Stopaj', oran: '2' }]);
  assert.equal(tlYaz(k.toplam), '0.41');
  assert.equal(tlYaz(k.kalan), '20.09');
});

test('Gİ-14: ödeme günü oranı; bitiş günü dahil; toplam brütü aşarsa hesap yok', () => {
  const p = [
    { tur: 'Borsa', oran: '0.20', baslangic: '2026-01-01', bitis: '2026-12-31' },
    { tur: 'Borsa', oran: '0.30', baslangic: '2027-01-01', bitis: null },
  ];
  assert.equal(tlYaz(kesintiler(kurus('100000'), gecerliOranlar(p, '2027-01-05')).toplam), '300.00');
  assert.equal(tlYaz(kesintiler(kurus('100000'), gecerliOranlar(p, '2026-12-31')).toplam), '200.00');
  assert.equal(kesintiler(kurus('100'), [{ tur: 'A', oran: '60' }, { tur: 'B', oran: '50' }]), null);
  assert.equal(tlYaz(kesintiler(kurus('100'), [{ tur: 'A', oran: '100' }]).kalan), '0.00');
});

test('Gİ-16.1/2/3: avans en eskiden; net 0 altına düşmez; kalan sonraki ödemede', () => {
  const avanslar = [{ id: 2, tarih: '2026-05-01', kalan: kurus('4000') }, { id: 1, tarih: '2026-03-01', kalan: kurus('6000') }];
  const m = mahsup(kurus('8000'), avanslar);
  assert.deepEqual(m.satirlar.map((s) => [s.avansId, tlYaz(s.tutar)]), [[1, '6000.00'], [2, '2000.00']]);
  assert.equal(tlYaz(m.netOdeme), '0.00');
  const ikinci = mahsup(kurus('2500'), [{ id: 2, tarih: '2026-05-01', kalan: kurus('2000') }]);
  assert.equal(tlYaz(ikinci.netOdeme), '500.00');
  assert.equal(tlYaz(mahsup(kurus('12000'), avanslar).netOdeme), '2000.00');
});

test('Gİ-16: aynı gün iki avans → küçük numara önce', () => {
  const m = mahsup(kurus('100'), [{ id: 9, tarih: '2026-05-01', kalan: kurus('100') }, { id: 3, tarih: '2026-05-01', kalan: kurus('100') }]);
  assert.deepEqual(m.satirlar.map((s) => s.avansId), [3]);
});

test('K16 zinciri uçtan uca: 238.000 TL, %3,30 kesinti → 230.146,00 TL', () => {
  const o = odeme([kurus('238000')], [{ tur: 'a', oran: '2' }, { tur: 'b', oran: '0.30' }, { tur: 'c', oran: '1' }], []);
  assert.equal(tlYaz(o.kesintiToplami), '7854.00');
  assert.equal(tlYaz(o.netOdeme), '230146.00');
});
