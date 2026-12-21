// Makinece okunabilir arayüz sözleşmesi (Hafta 9: "hangi istekler, hangi
// alanlar, hangi cevaplar, hangi hatalar — makinece okunabilir"; OpenAPI).
//
// TEK KAYNAK docs/API_SOZLESMESI.md'dir (K25, K45): bu betik o belgedeki
// tablolardan docs/openapi.json üretir. openapi.json elle düzenlenmez.
//
//   node araclar/openapi-uret.mjs            # docs/openapi.json'u yeniden yazar
//   node araclar/openapi-uret.mjs --denetle  # dosya belgeyle aynı değilse çıkış kodu 1
//
// Belgeden alınanlar: uç noktalar (yöntem, adres), istek alanları ve sorgu
// parametreleri (isteğe bağlılık "?" ile), başarı kodu (200/201), yanıt tipi,
// her uç noktanın 422 hata kodları, 404 olan detay adresleri, yanıt tiplerinin
// alanları ve bütün hata kodları. Alan türleri belgede yazılı değildir: sayılar
// istekte ve yanıtta METİNdir (API_SOZLESMESI §1), numaralar (…Id) tam sayıdır.

import { readFileSync, writeFileSync } from 'node:fs';
import { dirname, join } from 'node:path';
import { fileURLToPath } from 'node:url';

const KOK = join(dirname(fileURLToPath(import.meta.url)), '..');
const BELGE = join(KOK, 'docs', 'API_SOZLESMESI.md');
const CIKTI = join(KOK, 'docs', 'openapi.json');

/** İş kuralı dışındaki ortak kodlar (API_SOZLESMESI §1). */
const ORTAK = {
  GECERSIZ_ISTEK: 400, KAYIT_CAKISMASI: 409, BEKLENMEYEN_HATA: 500,
  // Oturum ve yetki (K54; §1 "Oturum ve yetki"): 401/403 yalnızca yetki denetimi açıkken.
  GIRIS_BASARISIZ: 401, OTURUM_GEREKLI: 401, YETKI_YOK: 403,
  // Giriş denemesi sınırı (K55).
  COK_FAZLA_DENEME: 429,
};
/** Ayardan bağımsız her zaman oturum isteyen adresler (K55; @Yetki(herZaman) ve kendi parolası). */
const herZamanMi = (adres) => adres.startsWith('/api/kullanicilar') || adres.startsWith('/api/yedekler') || adres === '/api/oturum/parola';
/** Oturum gerektirmeyen adresler (YetkiDenetimi.serbest). */
const serbestMi = (adres) => adres === '/api/durum' || adres === '/api/oturum' || adres.startsWith('/api/oturum/');

const md = readFileSync(BELGE, 'utf8').replace(/\r\n/g, '\n');
const bolum = (bas) => {
  const i = md.indexOf(bas);
  if (i < 0) throw new Error(`Belgede bölüm yok: ${bas}`);
  const j = md.indexOf('\n## ', i + bas.length);
  return md.slice(i, j < 0 ? undefined : j);
};

/** Tablo satırını hücrelere böler; `\|` kaçışını korur. */
function hucreler(satir) {
  return satir.replace(/\\\|/g, '\u0000').split('|').slice(1, -1).map((h) => h.replace(/\u0000/g, '|').trim());
}
const tabloSatirlari = (metin, ilkHucre) =>
  metin.split('\n').filter((s) => s.startsWith('| ') && ilkHucre.test(hucreler(s)[0] ?? '')).map(hucreler);

/** Markdown'ı düz metne indirir (açıklamalar için). */
const duz = (s) => s.replace(/\[([^\]]+)\]\([^)]+\)/g, '$1').replace(/`/g, '').replace(/\*\*/g, '').trim();
const geriTirnakli = (s) => [...s.matchAll(/`([^`]+)`/g)].map((m) => m[1]);

// ---------------------------------------------------------------- hata kodları (§4)

const hataTablosu = tabloSatirlari(bolum('## 4. Hata kodları'), /^`[A-Z_]+`$/).map((h) => ({
  kod: h[0].replace(/`/g, ''),
  alan: h[2] === '—' ? null : h[2].replace(/`/g, ''),
  anlam: duz(h[3]),
}));
const isKurallari = new Set(hataTablosu.map((h) => h.kod));
const tumKodlar = [...hataTablosu.map((h) => h.kod), ...Object.keys(ORTAK)];

// ---------------------------------------------------------------- yanıt tipleri (§3)

/** Üst düzeydeki virgüllerden böler (köşeli/süslü/normal parantez içi hariç). */
function ustDuzeyBol(s) {
  const parcalar = [];
  let derinlik = 0, bas = 0, tirnak = false;
  for (let i = 0; i < s.length; i++) {
    const c = s[i];
    if (c === '`') tirnak = !tirnak;
    else if (!tirnak && '[{('.includes(c)) derinlik++;
    else if (!tirnak && ']})'.includes(c)) derinlik--;
    else if (!tirnak && c === ',' && derinlik === 0) { parcalar.push(s.slice(bas, i)); bas = i + 1; }
  }
  parcalar.push(s.slice(bas));
  return parcalar.map((p) => p.trim()).filter(Boolean);
}

const sayiAlani = (ad) => /^(id|kayitId|ureticiId|fisId|avansId)$/.test(ad);
const sayacAlani = (ad) => /(Sayisi)$/.test(ad);

function alanSemasi(ad, metin) {
  const aciklama = duz(metin);
  if (sayiAlani(ad) || sayacAlani(ad)) return { type: 'integer', description: aciklama };
  if (/^`\w+`: \[/.test(metin) || /^`\w+: \[/.test(metin)) return { type: 'array', items: {}, description: aciklama };
  if (/^`\w+`: \{/.test(metin) || /^`\w+: \{/.test(metin)) return { type: 'object', description: aciklama };
  return { description: aciklama };
}

const semalar = {};
for (const [tipHucre, alanlar] of tabloSatirlari(bolum('## 3. Yanıt tipleri'), /^`\w+`$/)) {
  const tip = tipHucre.replace(/`/g, '');
  const ozellikler = {};
  for (const parca of ustDuzeyBol(alanlar.split(/: `kesinNet` yalnızca/)[0])) {
    const ad = parca.match(/^`(\w+)/)?.[1];
    if (ad) ozellikler[ad] = alanSemasi(ad, parca);
  }
  semalar[tip] = { type: 'object', description: duz(alanlar), properties: ozellikler };
}
semalar.HataYaniti = {
  type: 'object',
  description: 'Her hatada aynı gövde (K33, K46). `alan`: mesajın gösterileceği form alanı; alana ait değilse null.',
  required: ['kod', 'mesaj', 'alan'],
  properties: {
    kod: { type: 'string', enum: tumKodlar },
    mesaj: { type: 'string' },
    alan: { type: ['string', 'null'] },
  },
};

// ---------------------------------------------------------------- uç noktalar (§2)

const ucNoktaSatirlari = tabloSatirlari(bolum('## 2. Uç noktalar'), /^(GET|POST|PUT|PATCH|DELETE)$/);
const paths = {};
let onceki = null;

for (const [yontem, adresHucre, istek, yanit, hatalar] of ucNoktaSatirlari) {
  const adres = adresHucre.replace(/`/g, '');
  const parametreler = [...adres.matchAll(/\{(\w+)\}/g)].map((m) => ({
    name: m[1], in: 'path', required: true, schema: { type: 'integer' },
  }));

  // İstek: "önizlemeyle aynı" → bir önceki satırın gövdesi ve hataları.
  const ayni = /önizlemeyle aynı/.test(istek);
  const istekMetni = ayni ? onceki.istek : istek;
  const hataMetni = /önizlemeyle aynı/.test(hatalar) ? onceki.hatalar : hatalar;

  const alanlar = geriTirnakli(istekMetni.split(' — ')[0])
    .filter((t) => /^\??\w+\??$/.test(t) && !/^[A-Z_]+$/.test(t));
  const govde = { type: 'object', properties: {}, required: [] };
  for (const t of alanlar) {
    const sorgu = t.startsWith('?');
    const ad = t.replace(/\?/g, '');
    const istegeBagli = t.endsWith('?');
    const sema = sayiAlani(ad) ? { type: 'integer' } : { type: 'string' };
    if (sorgu) parametreler.push({ name: ad, in: 'query', required: !istegeBagli, schema: sema });
    else {
      govde.properties[ad] = ad === 'kayitTuru' ? { type: 'string', enum: ['URETICI', 'TUCCAR', 'ORTAK'] } : sema;
      if (!istegeBagli) govde.required.push(ad);
    }
  }

  const basari = /^201\b/.test(yanit) ? '201' : '200';
  const tipAdi = yanit.match(/^(?:20[01] )?`(\w+Yaniti|IslemOzeti)(\[\])?`/);
  const icerik = tipAdi
    ? (tipAdi[2] ? { type: 'array', items: { $ref: `#/components/schemas/${tipAdi[1]}` } } : { $ref: `#/components/schemas/${tipAdi[1]}` })
    : { type: /^`?\[/.test(yanit) ? 'array' : 'object' };

  const kurallar = [...new Set([...geriTirnakli(hataMetni), ...geriTirnakli(yanit)].filter((k) => isKurallari.has(k)))];
  const kod404 = /404 `([A-Z_]+)`/.exec(yanit)?.[1];
  const hataYaniti = (aciklama, kodlar) => ({
    description: aciklama,
    ...(kodlar ? { 'x-hata-kodlari': kodlar } : {}),
    content: { 'application/json': { schema: { $ref: '#/components/schemas/HataYaniti' } } },
  });

  const responses = {
    [basari]: /^Dosya:/.test(yanit)
      ? { description: duz(yanit), content: { 'application/vnd.sqlite3': { schema: { type: 'string', format: 'binary' } } } }
      : { description: duz(yanit), content: { 'application/json': { schema: icerik } } },
    400: hataYaniti('Okunamayan istek, eksik/biçimsiz alan ya da parametre', ['GECERSIZ_ISTEK']),
  };
  if (kod404) responses[404] = hataYaniti('Adresteki numarayla kayıt yok', [kod404]);
  const kural422 = kurallar.filter((k) => !(k === kod404 && !geriTirnakli(hataMetni).includes(k)));
  if (kural422.length) responses[422] = hataYaniti('İş kuralı ihlali; yalnızca ilk çiğnenen bildirilir (K22)', kural422);
  if (adres === '/api/oturum' && yontem === 'POST') {
    responses[401] = hataYaniti('Kullanıcı adı ya da parola yanlış (K54)', ['GIRIS_BASARISIZ']);
    responses[429] = hataYaniti('Üst üste yanlış parola; bekleme süresi (K55)', ['COK_FAZLA_DENEME']);
  }
  if (herZamanMi(adres)) {
    responses[401] = hataYaniti('Oturum yok ya da süresi doldu; ayardan bağımsız her zaman (K55)', ['OTURUM_GEREKLI']);
    if (adres.startsWith('/api/kullanicilar')) responses[403] = hataYaniti('Yalnızca Yönetici (KULLANICI_YONETIMI, S22); her zaman', ['YETKI_YOK']);
    if (adres.startsWith('/api/yedekler')) responses[403] = hataYaniti('Yalnızca Yönetici (YEDEKLEME, S21); her zaman', ['YETKI_YOK']);
  } else if (!serbestMi(adres)) {
    responses[401] = hataYaniti('Oturum yok ya da süresi doldu; yalnızca yetki denetimi açıkken (K54, S35)', ['OTURUM_GEREKLI']);
    if (yontem !== 'GET') responses[403] = hataYaniti('Rol bu işlemi yapamaz (YetkiKurali, S22); yalnızca yetki denetimi açıkken', ['YETKI_YOK']);
  }
  if (yontem !== 'GET' && !adres.endsWith('/onizleme') && !serbestMi(adres)) responses[409] = hataYaniti('Veritabanı kısıtı ihlali (normalde görülmez; S32)', ['KAYIT_CAKISMASI']);
  responses[500] = hataYaniti('Beklenmeyen hata; yazmalar geri alınır (K50)', ['BEKLENMEYEN_HATA']);

  const islem = {
    summary: duz(yanit).split(';')[0].slice(0, 120),
    ...(parametreler.length ? { parameters: parametreler } : {}),
    ...(Object.keys(govde.properties).length
      ? { requestBody: { required: true, content: { 'application/json': { schema: govde.required.length ? govde : { ...govde, required: undefined } } } } }
      : {}),
    responses,
  };
  (paths[adres] ??= {})[yontem.toLowerCase()] = islem;
  onceki = { istek: istekMetni, hatalar: hataMetni };
}

const sozlesme = {
  openapi: '3.1.0',
  info: {
    title: 'Siirt Fıstığı Alım ve Üretici Ödeme Sistemi API',
    version: '0.1.0',
    description:
      'Makinece okunabilir sözleşme. ÜRETİLMİŞ dosyadır: kaynağı docs/API_SOZLESMESI.md ' +
      '(araclar/openapi-uret.mjs). Resmî (dersin verdiği) arayüz sözleşmesi değildir; o gelince ' +
      'karşılaştırma tabanıdır (K3, S1). Sayılar istekte ve yanıtta metindir ("1250,500" / "1055.555"); ' +
      'kişisel veri maskelidir; her hata {kod, mesaj, alan}.',
  },
  servers: [{ url: 'http://localhost:8080', description: 'Geliştirme' }],
  paths,
  components: { schemas: semalar },
  'x-hata-kodlari': Object.fromEntries([
    ...hataTablosu.map((h) => [h.kod, { http: 422, alan: h.alan, anlam: h.anlam }]),
    ...Object.entries(ORTAK).map(([kod, http]) => [kod, { http, alan: kod === 'GECERSIZ_ISTEK' ? 'parametre ya da alan adı' : kod === 'GIRIS_BASARISIZ' ? 'parola' : kod === 'COK_FAZLA_DENEME' ? 'kullaniciAdi' : null }]),
  ]),
};

const metin = JSON.stringify(sozlesme, null, 2) + '\n';
if (process.argv.includes('--denetle')) {
  let mevcut = '';
  try { mevcut = readFileSync(CIKTI, 'utf8').replace(/\r\n/g, '\n'); } catch { /* yok */ }
  if (mevcut !== metin) {
    console.error('docs/openapi.json, docs/API_SOZLESMESI.md ile aynı değil. Yeniden üretin: npm run openapi');
    process.exit(1);
  }
  console.log(`docs/openapi.json güncel (${Object.values(paths).reduce((t, p) => t + Object.keys(p).length, 0)} uç nokta).`);
} else {
  writeFileSync(CIKTI, metin);
  console.log(`docs/openapi.json yazıldı: ${Object.values(paths).reduce((t, p) => t + Object.keys(p).length, 0)} uç nokta, ${Object.keys(semalar).length} şema, ${tumKodlar.length} hata kodu.`);
}
