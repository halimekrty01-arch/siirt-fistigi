// docs/API_SOZLESMESI.md §1 "Oturum ve yetki" ve §2 "Oturum" (K54).
// Yetki denetimi kapalı da açık da olsa geçerli olan davranış sınanır:
// giriş, yanlış parola, "ben kimim?", örnek hesaplar, çıkış. Rollerin
// 403'ü yalnızca denetim açıkken görülür; o durumda ayrıca sınanır.

import { test } from 'node:test';
import assert from 'node:assert/strict';
import { ADRES, gonder, hataBekle, oku } from './istemci.mjs';

async function giris(kullaniciAdi, parola) {
  const y = await fetch(ADRES + '/api/oturum', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ kullaniciAdi, parola }),
  });
  return { durum: y.status, govde: await y.json(), cerez: y.headers.get('set-cookie') ?? '' };
}

const ornekler = async () => oku('/api/oturum/ornek-hesaplar');

test('§2 Oturum: GET /api/oturum biçimi — kullanici, yetkiler, islemler, denetim', async () => {
  const o = await oku('/api/oturum');
  assert.deepEqual(Object.keys(o).sort(), ['denetim', 'islemler', 'kullanici', 'yetkiler']);
  assert.equal(typeof o.denetim, 'boolean');
  assert.equal(o.islemler.length, 8, 'sekiz kayıt işlemi (§1 tablosu)');
  for (const i of o.islemler) assert.ok(i.roller.includes('Yönetici'), `${i.kod}: Yönetici her işlemi yapar`);
});

test('§2 Oturum: örnek hesaplar parola döndürmez', async (t) => {
  const liste = await ornekler();
  if (!liste.length) return t.skip('örnek hesap yok');
  for (const k of liste) {
    assert.deepEqual(Object.keys(k).sort(), ['adSoyad', 'kullaniciAdi', 'rol', 'rolAdi']);
  }
});

test('§1: yanlış parola → 401 GIRIS_BASARISIZ, alan parola', async (t) => {
  const liste = await ornekler();
  if (!liste.length) return t.skip('örnek hesap yok');
  const y = await gonder('/api/oturum', { kullaniciAdi: liste[0].kullaniciAdi, parola: liste[0].kullaniciAdi + 'x' });
  hataBekle(y, 401, 'GIRIS_BASARISIZ', 'parola');
  const yok = await gonder('/api/oturum', { kullaniciAdi: 'olmayan-kullanici-' + Date.now(), parola: 'x' });
  hataBekle(yok, 401, 'GIRIS_BASARISIZ', 'parola');
});

test('§1: doğru giriş → HttpOnly + SameSite=Strict çerez; çıkışla çerez silinir', async (t) => {
  const liste = await ornekler();
  if (!liste.length) return t.skip('örnek hesap yok');
  const k = liste[0];
  const g = await giris(k.kullaniciAdi.toUpperCase(), k.kullaniciAdi);
  assert.equal(g.durum, 200, 'kullanıcı adı büyük/küçük harf duyarsız');
  assert.equal(g.govde.kullanici.kullaniciAdi, k.kullaniciAdi);
  assert.match(g.cerez, /HttpOnly/i);
  assert.match(g.cerez, /SameSite=Strict/i);
  const cerez = g.cerez.split(';')[0];
  const ben = await (await fetch(ADRES + '/api/oturum', { headers: { Cookie: cerez } })).json();
  assert.equal(ben.kullanici.kullaniciAdi, k.kullaniciAdi);
  const cikis = await fetch(ADRES + '/api/oturum', { method: 'DELETE', headers: { Cookie: cerez } });
  assert.equal(cikis.status, 200);
  assert.match(cikis.headers.get('set-cookie') ?? '', /Max-Age=0/i);
  const sonra = await (await fetch(ADRES + '/api/oturum', { headers: { Cookie: cerez } })).json();
  assert.equal(sonra.kullanici, null, 'çıkıştan sonra oturum geçersiz');
});

test('§1: denetim açıksa — depo sorumlusu tartamaz (403 YETKI_YOK), oturumsuz istek 401', async (t) => {
  const durum = await oku('/api/oturum');
  if (!durum.denetim) return t.skip('yetki denetimi kapalı (varsayılan; S35)');
  const depo = (await ornekler()).find((k) => k.rol === 'DEPO_SORUMLUSU');
  if (!depo) return t.skip('örnek depo hesabı yok');
  const cerez = (await giris(depo.kullaniciAdi, depo.kullaniciAdi)).cerez.split(';')[0];
  const y = await fetch(ADRES + '/api/kantar-fisleri', {
    method: 'POST', headers: { 'Content-Type': 'application/json', Cookie: cerez },
    body: JSON.stringify({ ureticiId: 1, brut: '100', dara: '1' }),
  });
  assert.equal(y.status, 403);
  assert.equal((await y.json()).kod, 'YETKI_YOK');
  const oturumsuz = await fetch(ADRES + '/api/ureticiler');
  assert.equal(oturumsuz.status, 401);
  assert.equal((await oturumsuz.json()).kod, 'OTURUM_GEREKLI');
});
