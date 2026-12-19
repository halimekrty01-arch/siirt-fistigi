// Ekranda sayı ve tarih gösterimi (src/bicim.ts). Gösterim hesap DEĞİLDİR (K32):
// API'nin metni karakterlerle biçimlenir, sayıya çevrilmez; bu testler bunu ve
// Türkçe biçimi (binlik nokta, ondalık virgül) korur.
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { kgGoster, sayiGoster, tarihGoster, tlGoster, tlKgGoster, yuzdeGoster, zamanGoster } from '../src/bicim.ts';

test('binlik nokta, ondalık virgül; ondalık haneler olduğu gibi', () => {
  assert.equal(sayiGoster('1234.567'), '1.234,567');
  assert.equal(sayiGoster('1000000'), '1.000.000');
  assert.equal(sayiGoster('999.50'), '999,50');
  assert.equal(sayiGoster('0.001'), '0,001');
});

test('eksi sayı gerçek eksi işaretiyle', () => {
  assert.equal(sayiGoster('-0.01'), '−0,01');
  assert.equal(sayiGoster('-1250.00'), '−1.250,00');
});

test('sayıya çevrilmez: kayan nokta hatası ve hane kaybı yok', () => {
  assert.equal(sayiGoster('0.30'), '0,30');                 // 0.1 + 0.2 sorunu burada doğamaz
  assert.equal(sayiGoster('12345678901234.99'), '12.345.678.901.234,99');
});

test('birimli gösterimler (kabul örnekleri)', () => {
  assert.equal(tlGoster('35246.69'), '35.246,69 TL');
  assert.equal(kgGoster('1055.555'), '1.055,555 kg');
  assert.equal(yuzdeGoster('12.50'), '%12,50');
  assert.equal(tlKgGoster('285.50'), '285,50 TL/kg');
});

test('tarih ve zaman gün.ay.yıl; saniye gösterilmez', () => {
  assert.equal(tarihGoster('2026-09-10'), '10.09.2026');
  assert.equal(zamanGoster('2026-09-10T14:30:15'), '10.09.2026 14:30');
});
