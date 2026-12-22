// Proje raporunun ekleri (K58): docs/*.md'den her PDF üretiminde yeniden okunur.
//
// Rapor ekleri elle kopyalanmaz (K25: belgelerin tek kaynağı docs/). rapor.html
// içindeki <!-- EK:ad --> işaretleri buradaki HTML ile değiştirilir. Belge
// biçimi değişir de bir ek boş kalırsa üretim hata verir (sessizce boş ek yok).
import { readFileSync } from 'node:fs';
import { resolve } from 'node:path';

const kacis = (t) => t.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');

/** Markdown satır içi biçimini sade HTML'e çevirir: bağlantı metni kalır, `kod` → <code>, **kalın** → <b>. */
function satirIci(md) {
  let t = md.replace(/\[([^\]]+)\]\([^)]*\)/g, '$1');
  t = kacis(t);
  t = t.replace(/`([^`]+)`/g, '<code>$1</code>');
  t = t.replace(/\*\*([^*]+)\*\*/g, '<b>$1</b>');
  return t.trim();
}

/** Tablo satırını hücrelere böler; `\|` (kaçışlı çizgi) hücre ayırıcı değildir. */
const hucreler = (satir) => satir.replace(/\\\|/g, '\u0000').split('|').map((x) => x.replace(/\u0000/g, '|').trim());

/** Gereksinim grubu → kabul kriterlerinin başlıkları (docs/KABUL_KRITERLERI.md). */
function kriterler(kok) {
  const satirlar = readFileSync(resolve(kok, 'docs/KABUL_KRITERLERI.md'), 'utf8').split(/\r?\n/);
  const html = [];
  let sayi = 0;
  for (const satir of satirlar) {
    const grup = satir.match(/^## (\d+)\. (.+)$/);
    if (grup && Number(grup[1]) <= 9) html.push(`<div class="ek-grup">${grup[1]}. ${satirIci(grup[2])}</div>`);
    const gereksinim = satir.match(/^### (Gİ-\d+) — (.+)$/);
    if (gereksinim) html.push(`<div class="ek-gereksinim">${gereksinim[1]} · ${satirIci(gereksinim[2])}</div>`);
    const kriter = satir.match(/^\*\*Kriter (Gİ-[\d.]+) · (.+)\*\*\s*$/);
    if (kriter) {
      sayi++;
      html.push(`<div class="ek-satir"><b>${kriter[1]}</b><span>${satirIci(kriter[2])}</span></div>`);
    }
  }
  return { sayi, html: `<div class="ek-kolonlu">${html.join('\n')}</div>` };
}

/** Belirsizlik kaydının özet tablosu (docs/BELIRSIZLIK_KAYDI.md "Özet"). */
function belirsizlikler(kok) {
  const satirlar = readFileSync(resolve(kok, 'docs/BELIRSIZLIK_KAYDI.md'), 'utf8').split(/\r?\n/);
  const govde = [];
  for (const satir of satirlar) {
    const h = hucreler(satir);
    if (!/^S\d+$/.test(h[1] ?? '')) continue;
    const [, no, konu, tur, , gecici, yer] = h;
    const varsayim = gecici.includes('VARSAYIM');
    const aciklama = gecici.replace(/VARSAYIM \(DOĞRULANMALI\):?/, '').replace(/^—\s*/, '').trim();
    const rozet = varsayim
      ? '<span class="etiket varsayim">VARSAYIM</span>'
      : '<span class="etiket acik">AÇIK</span>';
    govde.push(`<tr><td><b>${no}</b></td><td>${satirIci(konu)}</td><td>${satirIci(tur)}</td>`
      + `<td>${rozet} ${satirIci(aciklama)}</td><td>${satirIci(yer)}</td></tr>`);
  }
  return {
    sayi: govde.length,
    html: `<table class="kucuk"><thead><tr><th style="width:6%">No</th><th style="width:24%">Belirsizlik</th>`
      + `<th style="width:13%">Tür</th><th style="width:35%">Geçici seçim</th><th>Koddaki yeri</th></tr></thead>`
      + `<tbody>${govde.join('\n')}</tbody></table>`,
  };
}

/** API Sözleşmesi §2'deki uç noktalar ve 422 hata kodları (docs/API_SOZLESMESI.md). */
function ucNoktalar(kok) {
  const metin = readFileSync(resolve(kok, 'docs/API_SOZLESMESI.md'), 'utf8');
  const bolum = metin.slice(metin.indexOf('## 2. Uç noktalar'), metin.indexOf('## 3. '));
  const govde = [];
  let grup = '';
  for (const satir of bolum.split(/\r?\n/)) {
    const g = satir.match(/^### (.+)$/);
    if (g) grup = g[1];
    const h = hucreler(satir);
    if (!/^(GET|POST|PUT|DELETE)$/.test(h[1] ?? '')) continue;
    const kodlar = [...new Set((h[5] ?? '').match(/\b[A-Z][A-Z_]{3,}\b/g) ?? [])];
    govde.push(`<tr><td>${kacis(grup)}</td><td><span class="yontem ${h[1].toLowerCase()}">${h[1]}</span></td>`
      + `<td>${satirIci(h[2])}</td><td class="kodlar">${kodlar.join(', ') || satirIci(h[5] ?? '—')}</td><td>${satirIci(h[6] ?? '')}</td></tr>`);
  }
  return {
    sayi: govde.length,
    html: `<table class="kucuk"><thead><tr><th style="width:13%">Grup</th><th style="width:8%">Yöntem</th>`
      + `<th style="width:33%">Adres</th><th>Hata kodları</th><th style="width:13%">Karar</th></tr></thead>`
      + `<tbody>${govde.join('\n')}</tbody></table>`,
  };
}

const ANAHTAR = /\b(?:public|private|static|final|return|new|if|for|throw|record|class|void|long|int|boolean|break|continue|null|CREATE|TABLE|IF|NOT|EXISTS|INTEGER|NULL|REFERENCES|UNIQUE|PRIMARY|KEY)\b/;
const PARCA = new RegExp(`(//.*$|--.*$)|("(?:[^"\\\\]|\\\\.)*")|(@\\w+)|(${ANAHTAR.source})`, 'gm');

/** Kod metnini renkli HTML'e çevirir (yorum, metin, etiket, anahtar sözcük). */
function renklendir(kod) {
  let html = '';
  let son = 0;
  for (const m of kod.matchAll(PARCA)) {
    const sinif = m[1] ? 'yorum' : m[2] ? 'metin' : m[3] ? 'etk' : 'anahtar';
    html += `${kacis(kod.slice(son, m.index))}<span class="${sinif}">${kacis(m[0])}</span>`;
    son = m.index + m[0].length;
  }
  return html + kacis(kod.slice(son));
}

/**
 * Kaynak dosyadan bir parça: `ilk` metnini içeren satırdan `son` metnini içeren ilk satıra kadar.
 * Rapora kod elle kopyalanmaz; `ilk` tek bir satırda geçmiyorsa ya da `son` yoksa üretim durur.
 */
function kodParcasi(kok, dosya, ilk, son) {
  const satirlar = readFileSync(resolve(kok, dosya), 'utf8').split(/\r?\n/);
  const adaylar = satirlar.flatMap((x, i) => (x.includes(ilk) ? [i] : []));
  if (adaylar.length !== 1) throw new Error(`Kod parçası: "${ilk}" ${dosya} içinde ${adaylar.length} satırda geçiyor (1 olmalı)`);
  const bas = adaylar[0];
  const bit = satirlar.findIndex((x, i) => i >= bas && x.includes(son));
  if (bit < 0) throw new Error(`Kod parçası: "${son}" ${dosya} içinde "${ilk}" satırından sonra yok`);
  const parca = satirlar.slice(bas, bit + 1);
  const girinti = Math.min(...parca.filter((x) => x.trim()).map((x) => x.match(/^ */)[0].length));
  return renklendir(parca.map((x) => x.slice(girinti)).join('\n'));
}

/** rapor.html metnindeki <!-- EK:ad -->, <!-- SAYI:ad --> ve <!-- KOD:dosya|ilk|son --> işaretlerini doldurur. */
export function ekleriYerlestir(kok, html) {
  const ekler = { kriterler: kriterler(kok), belirsizlikler: belirsizlikler(kok), 'uc-noktalar': ucNoktalar(kok) };
  for (const [ad, ek] of Object.entries(ekler)) {
    if (ek.sayi === 0) throw new Error(`Ek boş kaldı: ${ad} (belgenin biçimi değişmiş olabilir)`);
    html = html.replaceAll(`<!-- EK:${ad} -->`, ek.html).replaceAll(`<!-- SAYI:${ad} -->`, String(ek.sayi));
  }
  html = html.replace(/<!-- KOD:([^|]+)\|(.+?)\|(.+?) -->/g, (_, dosya, ilk, son) => kodParcasi(kok, dosya, ilk, son));
  const kalan = html.match(/<!-- (EK|SAYI|KOD):.+? -->/);
  if (kalan) throw new Error(`Doldurulmayan işaret: ${kalan[0]}`);
  return { html, sayilar: Object.fromEntries(Object.entries(ekler).map(([ad, ek]) => [ad, ek.sayi])) };
}
