// Gİ-03 kabul kriterleri: üretici arama ve süzme (src/arama.ts).
// Çalıştırma: `npm test` (Node'un kendi test aracı; ek paket yok).
import { test } from 'node:test';
import assert from 'node:assert/strict';
import { ureticiAra } from '../src/arama.ts';
import type { Uretici } from '../src/tipler.ts';

function uretici(id: number, adSoyad: string, koyBolge: string | null, kimlikNoMaskeli: string,
  kayitTuru: Uretici['kayitTuru'] = 'URETICI'): Uretici {
  return { id, adSoyad, kimlikTuru: 'TC', kimlikNoMaskeli, kayitTuru, telefon: null, koyBolge, ibanMaskeli: null };
}

const LISTE: Uretici[] = [
  uretici(3, 'Işık Yılmaz', 'Kurtalan', '100******46'),
  uretici(13, 'Ahmet Kaya', 'Baykan', '200******12', 'TUCCAR'),
  uretici(7, 'Fatma Demir', null, '500******08', 'ORTAK'),
];
const nolar = (l: Uretici[]) => l.map((u) => u.id);

test('Gİ-03.1 boş arama ve boş süzgeç: hepsi, sıra korunur', () => {
  assert.deepEqual(nolar(ureticiAra(LISTE, '', '')), [3, 13, 7]);
  assert.deepEqual(nolar(ureticiAra(LISTE, '   ', '')), [3, 13, 7]);
});

test('Gİ-03.2 numarayla arama tam eşleşir: "3" ve "#3" yalnız 3 (13 değil)', () => {
  assert.deepEqual(nolar(ureticiAra(LISTE, '3', '')), [3]);
  assert.deepEqual(nolar(ureticiAra(LISTE, '#3', '')), [3]);
  assert.deepEqual(nolar(ureticiAra(LISTE, '#13', '')), [13]);
});

test('Gİ-03.3 ad ve köy parçası, Türkçe büyük/küçük harf duyarsız', () => {
  assert.deepEqual(nolar(ureticiAra(LISTE, 'IŞIK', '')), [3]);
  assert.deepEqual(nolar(ureticiAra(LISTE, 'yılmaz', '')), [3]);
  assert.deepEqual(nolar(ureticiAra(LISTE, 'baykan', '')), [13]);
  assert.deepEqual(nolar(ureticiAra(LISTE, 'isik', '')), [], 'ı ile i farklı harflerdir');
});

test('Gİ-03.4 maskeli kimlik numarasının başıyla arama; gizli haneler aranmaz', () => {
  assert.deepEqual(nolar(ureticiAra(LISTE, '200', '')), [13]);
  assert.deepEqual(nolar(ureticiAra(LISTE, '46', '')), [], 'yalnız baştaki açık haneler');
});

test('Gİ-03.5 tür süzgeci aramayla birlikte çalışır; köyü olmayan üretici hata vermez', () => {
  assert.deepEqual(nolar(ureticiAra(LISTE, '', 'ORTAK')), [7]);
  assert.deepEqual(nolar(ureticiAra(LISTE, 'kaya', 'URETICI')), []);
  assert.deepEqual(nolar(ureticiAra(LISTE, 'fatma', 'ORTAK')), [7]);
});
