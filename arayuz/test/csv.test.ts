// Raporların CSV biçimi (src/csv.ts; K57, S13 VARSAYIM). CSV hesap DEĞİLDİR
// (K32): rakamlar API metninden karakterle çevrilir; "yok" boş hücre, 0 değil.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { csvHucre, csvOlustur, csvSayi, gunlukAlimCsv, kesintiOzetiCsv, ureticiDokumuCsv } from '../src/csv.ts';

const SATIR = (csv: string) => csv.replace(/^\uFEFF/, '').split('\r\n');

test('ondalık virgül, binlik yok, sayıya çevrilmez', () => {
  assert.equal(csvSayi('1234.567'), '1234,567');
  assert.equal(csvSayi('-0.01'), '-0,01');
  assert.equal(csvSayi('12345678901234.99'), '12345678901234,99');
  assert.equal(csvSayi('0.30'), '0,30');
});

test('BOM ile başlar, ";" ile ayrılır, CRLF ile biter', () => {
  const csv = csvOlustur([['a', { sayi: '1.50' }], ['b', null]]);
  assert.ok(csv.startsWith('\uFEFF'));
  assert.deepEqual(SATIR(csv), ['a;1,50', 'b;', '']);
});

test('ayırıcı ya da tırnak içeren metin tırnağa alınır', () => {
  assert.equal(csvHucre('Çelik; Kardeşler'), '"Çelik; Kardeşler"');
  assert.equal(csvHucre('Ali "Usta"'), '"Ali ""Usta"""');
});

test('formül gibi başlayan metin çalıştırılamaz (CSV enjeksiyonu)', () => {
  assert.equal(csvHucre('=HYPERLINK("x")'), `"'=HYPERLINK(""x"")"`);
  assert.equal(csvHucre('+90 555'), "'+90 555");
  assert.equal(csvOlustur([[{ sayi: '-5.00' }]]).trim(), '\uFEFF-5,00'.trim());
});

const toplam = (kaliteli: number, fiyatli: number) => ({
  fisSayisi: 2, tartimNeti: '1000.000', kaliteliFisSayisi: kaliteli, kesinNet: '0.000', fiyatliFisSayisi: fiyatli, tutar: '0.00',
});

test('günlük alım: değeri olmayan kesin net/tutar boş, 0 değil (K41)', () => {
  const satirlar = SATIR(csvOlustur(gunlukAlimCsv({
    donem: { baslangic: '2026-12-01', bitis: '2026-12-21' },
    gunler: [{ gun: '2026-12-17', toplam: toplam(0, 0) }],
    toplam: toplam(0, 0),
  })));
  assert.equal(satirlar[1], 'Dönem;01.12.2026;21.12.2026');
  assert.equal(satirlar[4], '17.12.2026;2;1000,000;;0;;0');
});

test('kesinti özeti satırları', () => {
  const satirlar = SATIR(csvOlustur(kesintiOzetiCsv({
    donem: { baslangic: '2026-12-01', bitis: '2026-12-31' }, odemeSayisi: 1, odemeBrutuToplami: '210000.00',
    turler: [{ tur: 'STOPAJ', tutar: '4200.00', odemeSayisi: 1 }], kesintiToplami: '4200.00',
  })));
  assert.ok(satirlar.includes('STOPAJ;1;4200,00'));
  assert.ok(satirlar.includes('Toplam kesinti;;4200,00'));
});

test('üretici dökümü: üç bölüm ve durum adı', () => {
  const satirlar = SATIR(csvOlustur(ureticiDokumuCsv({
    ureticiId: 2, donem: { baslangic: '2026-12-01', bitis: '2026-12-21' },
    teslimatlar: [{ fisId: 7, teslimGunu: '2026-12-20', durum: 'KALITE_BEKLIYOR', tartimNeti: '305.550', kaliteSinifiKodu: null, kesinNet: null, tutar: null }],
    teslimatToplami: toplam(0, 0), avanslar: [], avansToplami: '0.00', odemeler: [],
    odemeBrutuToplami: '0.00', kesintiToplami: '0.00', mahsupToplami: '0.00', netOdemeToplami: '0.00',
  }, 'Fatma Kaya', () => 'Kalite Bekliyor')));
  assert.equal(satirlar[0], 'Üretici hesap dökümü;Fatma Kaya;#2');
  assert.ok(satirlar.includes('7;20.12.2026;Kalite Bekliyor;;305,550;;'));
  assert.ok(satirlar.includes('Avanslar') && satirlar.includes('Ödemeler'));
});
