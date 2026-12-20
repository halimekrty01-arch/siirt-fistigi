// Doğrulama paketinin HTTP istemcisi ve test verisi üreticileri.
//
// Paket sistemi YALNIZCA HTTP üzerinden görür: hiçbir Java sınıfını, veritabanını
// ya da kaynak kodu okumaz. Hedef adres HEDEF_ADRES ortam değişkeniyle verilir
// (varsayılan http://localhost:8080); böylece aynı paket başka bir ekibin ya da
// bilerek bozulmuş bir sürümün sunucusuna yöneltilebilir (K50).
//
// Paket örnek veriye (TASLAK VERİ) dayanmaz: her test kendi üreticisini,
// fişini, avansını oluşturur; sayıları mutlak değil, önce/sonra farkıyla
// karşılaştırır. Bu yüzden içinde başka kayıtlar olan bir veritabanında da
// çalışır.

import assert from 'node:assert/strict';
import { readFileSync } from 'node:fs';

export const ADRES = (process.env.HEDEF_ADRES ?? 'http://localhost:8080').replace(/\/$/, '');

// ---------------------------------------------------------------- arayüz sözleşmesi
//
// Hafta 9: "Testler arayüz sözleşmesi üzerinden … türetildi mi?" Her istek,
// makinece okunabilir sözleşmeye (OpenAPI; varsayılan docs/openapi.json,
// başka ekibin sözleşmesi için SOZLESME ortam değişkeni) karşı denetlenir:
//   - istenen yöntem + adres sözleşmede var mı?
//   - gelen durum kodu o işlem için sözleşmede yazılı mı?
//   - hata ise `kod`, o durum kodunun hata kodları listesinde mi?
// Sözleşme dosyası yoksa bu denetim yapılmaz (paket yine çalışır).

const SOZLESME_YOLU = process.env.SOZLESME ?? new URL('../docs/openapi.json', import.meta.url);
let SOZLESME = null;
try { SOZLESME = JSON.parse(readFileSync(SOZLESME_YOLU, 'utf8')); } catch { /* sözleşme yok: denetim kapalı */ }

const ISLEMLER = SOZLESME
  ? Object.entries(SOZLESME.paths).flatMap(([sablon, yontemler]) => Object.entries(yontemler).map(([y, islem]) => ({
    yontem: y.toUpperCase(), sablon,
    desen: new RegExp('^' + sablon.replace(/\{[^}]+\}/g, '[^/]+') + '$'),
    islem,
  })))
  : [];

/** Bir yanıtın sözleşmeye uyduğunu denetler; uymuyorsa testi düşürür. */
function sozlesmeyeUyar(yontem, yol, durum, govde) {
  if (!SOZLESME) return;
  const adres = yol.split('?')[0];
  const islem = ISLEMLER.find((i) => i.yontem === yontem && i.desen.test(adres));
  assert.ok(islem, `SÖZLEŞME: ${yontem} ${adres} sözleşmede yok`);
  const cevap = islem.islem.responses[String(durum)];
  assert.ok(cevap, `SÖZLEŞME: ${yontem} ${islem.sablon} için ${durum} yazılı değil (yazılı: ${Object.keys(islem.islem.responses).join(', ')}); gövde ${JSON.stringify(govde)}`);
  const kodlar = cevap['x-hata-kodlari'];
  if (durum >= 400 && kodlar) {
    assert.ok(kodlar.includes(govde?.kod),
      `SÖZLEŞME: ${yontem} ${islem.sablon} ${durum} için \`${govde?.kod}\` yazılı değil (yazılı: ${kodlar.join(', ')})`);
  }
}

// ---------------------------------------------------------------- oturum (K54)
//
// Sunucuda yetki denetimi açıksa (GET /api/oturum → denetim: true; ör.
// paketlenmiş uygulama) paket bir kez giriş yapar ve her isteğe çerezi ekler.
// Hesap: SIIRTFISTIK_KULLANICI / SIIRTFISTIK_PAROLA; verilmezse örnek
// hesaplardan Yönetici (belgeye göre örnek hesapta parola = kullanıcı adı).
// Denetim kapalıysa hiçbir şey yapılmaz; testler oturumsuz çalışır.

let oturumCerezi = null;
let oturumHazir = null;

async function oturumuHazirla() {
  const durum = await (await fetch(ADRES + '/api/oturum')).json().catch(() => null);
  if (!durum?.denetim) return;
  let ad = process.env.SIIRTFISTIK_KULLANICI;
  let parola = process.env.SIIRTFISTIK_PAROLA;
  if (!ad) {
    const ornekler = await (await fetch(ADRES + '/api/oturum/ornek-hesaplar')).json();
    ad = ornekler.find((k) => k.rol === 'YONETICI')?.kullaniciAdi;
    parola = ad;
  }
  assert.ok(ad, 'Yetki denetimi açık ama giriş yapılacak hesap yok (SIIRTFISTIK_KULLANICI/SIIRTFISTIK_PAROLA verin)');
  const y = await fetch(ADRES + '/api/oturum', {
    method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify({ kullaniciAdi: ad, parola }),
  });
  assert.equal(y.status, 200, `Giriş yapılamadı (${ad}): ${y.status}`);
  oturumCerezi = (y.headers.get('set-cookie') ?? '').split(';')[0];
}

/** Tek HTTP isteği. Gövde JSON değilse metin olarak döner. */
export async function istek(yontem, yol, govde, hamGovde) {
  oturumHazir ??= oturumuHazirla();
  await oturumHazir;
  const secenek = { method: yontem, headers: oturumCerezi ? { Cookie: oturumCerezi } : {} };
  if (hamGovde !== undefined) {
    secenek.body = hamGovde;
    secenek.headers['Content-Type'] = 'application/json';
  } else if (govde !== undefined) {
    secenek.body = JSON.stringify(govde);
    secenek.headers['Content-Type'] = 'application/json';
  }
  const yanit = await fetch(ADRES + yol, secenek);
  const metin = await yanit.text();
  let veri = metin;
  try { veri = metin ? JSON.parse(metin) : null; } catch { /* metin kalır */ }
  sozlesmeyeUyar(yontem, yol, yanit.status, veri);
  return { durum: yanit.status, govde: veri };
}

export const getir = (yol) => istek('GET', yol);
export const gonder = (yol, govde) => istek('POST', yol, govde);
export const guncelle = (yol, govde) => istek('PUT', yol, govde);
export const sil = (yol) => istek('DELETE', yol);

/** 200 bekler ve gövdeyi döner. */
export async function oku(yol) {
  const y = await getir(yol);
  assert.equal(y.durum, 200, `GET ${yol} → ${y.durum} ${JSON.stringify(y.govde)}`);
  return y.govde;
}

/** Kayıt bekler (201; kesinti bitirme ve güncelleme 200). */
export async function kaydet(yol, govde, beklenen = 201) {
  const y = await gonder(yol, govde);
  assert.equal(y.durum, beklenen, `POST ${yol} ${JSON.stringify(govde)} → ${y.durum} ${JSON.stringify(y.govde)}`);
  return y.govde;
}

/**
 * Hata yanıtını sözleşmeye göre denetler: durum, {kod, mesaj, alan}.
 * alan undefined verilirse denetlenmez.
 */
export function hataBekle(y, durum, kod, alan) {
  assert.equal(y.durum, durum, `beklenen ${durum} ${kod}, gelen ${y.durum} ${JSON.stringify(y.govde)}`);
  assert.equal(typeof y.govde, 'object', 'hata gövdesi JSON olmalı');
  assert.equal(y.govde.kod, kod);
  assert.equal(typeof y.govde.mesaj, 'string');
  assert.ok(y.govde.mesaj.length > 0, 'mesaj boş olmamalı');
  if (alan !== undefined) assert.equal(y.govde.alan ?? null, alan);
}

// ------------------------------------------------------------ test verisi

const rastgele = (n) => Math.floor(Math.random() * n);

/**
 * Kontrol haneleri doğru, rastgele bir TC kimlik no (ilk hane 0 değil).
 * ilkHane = 0 verilirse hane hesabı tutan ama 0 ile başlayan (geçersiz) numara.
 */
export function gecerliTc(ilkHane = 1 + rastgele(9)) {
  const d = [ilkHane, ...Array.from({ length: 8 }, () => rastgele(10))];
  const tek = d[0] + d[2] + d[4] + d[6] + d[8];
  const cift = d[1] + d[3] + d[5] + d[7];
  d.push((((tek * 7 - cift) % 10) + 10) % 10);
  d.push(d.reduce((t, x) => t + x, 0) % 10);
  return d.join('');
}

/** Geçerli TC'nin bir hanesini bozar: kontrol hanesi tutmaz. */
export function bozukTc() {
  const tc = gecerliTc();
  return tc.slice(0, 10) + String((Number(tc[10]) + 1) % 10);
}

/**
 * 10. hanesi yanlış, ama 11. hanesi (ilk 10 hanenin toplamı mod 10) yine tutan
 * TC: yalnız 10. hane kuralı reddeder.
 */
export function onuncuHanesiBozukTc() {
  const d = gecerliTc().split('').map(Number);
  d[9] = (d[9] + 1 + rastgele(9)) % 10;
  d[10] = d.slice(0, 10).reduce((t, x) => t + x, 0) % 10;
  return d.join('');
}

/** mod-97'si tutan rastgele bir TR IBAN. */
export function gecerliIban() {
  const bban = '00' + String(10 + rastgele(89)) + '0' + '0' + Array.from({ length: 16 }, () => rastgele(10)).join('');
  const sayi = BigInt(bban + '292700');   // T=29, R=27, kontrol "00"
  const kontrol = String(98n - (sayi % 97n)).padStart(2, '0');
  return 'TR' + kontrol + bban;
}

/** Çalıştırma başına benzersiz kısa etiket (kesinti türü adları vb.). */
export const ETIKET = Date.now().toString(36) + rastgele(1000).toString(36);

/** Sunucunun bugünü (YYYY-AA-GG): tarih verilmeyen stok sorgusu bugünü döner. */
let bugunOnbellek;
export async function sunucuBugunu() {
  bugunOnbellek ??= (await oku('/api/depo/stok')).tarih;
  return bugunOnbellek;
}

/** YYYY-AA-GG tarihine gün ekler (UTC üzerinden; saat dilimi kaymaz). */
export function gunEkle(tarih, gun) {
  const t = new Date(tarih + 'T00:00:00Z');
  t.setUTCDate(t.getUTCDate() + gun);
  return t.toISOString().slice(0, 10);
}

/** Yeni üretici; numarasını döner. */
export async function yeniUretici(ek = {}) {
  const y = await kaydet('/api/ureticiler', { adSoyad: `Doğrulama ${ETIKET}`, kimlikNo: gecerliTc(), kayitTuru: 'URETICI', ...ek });
  return y.uretici.id;
}

/** İlk aktif kalite sınıfının kodu. */
export async function aktifSinif(sira = 0) {
  const siniflar = (await oku('/api/parametreler/kalite-siniflari')).filter((s) => s.aktif);
  assert.ok(siniflar.length > sira, 'yeterince aktif kalite sınıfı yok');
  return siniflar[sira].kod;
}

/**
 * Bugün için bu sınıfın fiyatını garanti eder; birim fiyatı (metin) döner.
 * Fiyat zaten girilmişse (FIYAT_ZATEN_GIRILMIS) var olanı kullanır.
 */
export async function bugununFiyati(sinif, istenen = '280.00') {
  const bugun = await sunucuBugunu();
  const y = await gonder('/api/gunluk-fiyatlar', { tarih: bugun, kaliteSinifiKodu: sinif, birimFiyat: istenen });
  if (y.durum === 201) return y.govde.fiyat.birimFiyat;
  hataBekle(y, 422, 'FIYAT_ZATEN_GIRILMIS');
  const satir = (await oku(`/api/gunluk-fiyatlar?tarih=${bugun}`)).find((f) => f.kaliteSinifiKodu === sinif);
  assert.ok(satir, 'fiyat var dendi ama listede yok');
  return satir.birimFiyat;
}

/** Tartılmış fiş; KantarFisiYaniti döner. */
export async function tart(ureticiId, brut = '1010', dara = '10') {
  return (await kaydet('/api/kantar-fisleri', { ureticiId, brut, dara })).fis;
}

/** Kalite analizi kaydedilmiş fiş; analiz yanıtını döner. */
export async function analizEt(fisId, sinif, nem = '10', yabanci = '5') {
  return (await kaydet('/api/kalite-analizleri', { fisId, kaliteSinifiKodu: sinif, nemOrani: nem, yabanciMaddeOrani: yabanci })).analiz;
}

/** Tartılmış, analiz edilmiş ve fiyatlanmış fiş; {fis, analiz, fiyat} döner. */
export async function fiyatlanmisFis(ureticiId, sinif, brut = '1010', dara = '10', nem = '10', yabanci = '5') {
  await bugununFiyati(sinif);
  const fis = await tart(ureticiId, brut, dara);
  const analiz = await analizEt(fis.id, sinif, nem, yabanci);
  const fiyat = (await kaydet('/api/fis-fiyatlari', { fisId: fis.id })).fiyat;
  return { fis, analiz, fiyat };
}

/** Bugün geçerli kesinti oranları (sözleşme: KesintiParametresiYaniti[]). */
export async function bugunkuOranlar() {
  return (await import('./kahin.mjs')).gecerliOranlar(await oku('/api/parametreler/kesintiler'), await sunucuBugunu());
}
