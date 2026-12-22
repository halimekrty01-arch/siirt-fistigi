// npm run rapor — rapor/rapor.html'den rapor/Siirt_Fistigi_Proje_Raporu.pdf üretir (K58).
// npm run slayt — rapor/slaytlar.html'den rapor/Siirt_Fistigi_Slaytlar.pdf (hocaya yansıtılan 10 slayt).
// npm run sunum — rapor/sunum.html'den rapor/Siirt_Fistigi_Sunum_Notu.pdf (10 dakikalık sunum çalışma notu).
//
// Bilgisayardaki Chrome ya da Edge'i "headless" (penceresiz) açar, sayfayı
// yazdırır. Çizimler (mermaid) sayfa içinde çizilir; çizimlerin bitmesi için
// sanal zaman bütçesi verilir. Ek paket gerekmez. Başka tarayıcı yolu için
// $env:TARAYICI="C:\...\chrome.exe".
//
// Ekler (kabul kriterleri, belirsizlikler, uç noktalar) docs/*.md'den her
// seferinde okunur (rapor-ekler.mjs); doldurulmuş sayfa rapor/ içinde geçici
// bir dosyaya yazılır (göreli yollar çalışsın diye), yazdırılıp silinir.
import { spawnSync } from 'node:child_process';
import { existsSync, readFileSync, rmSync, statSync, writeFileSync } from 'node:fs';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';
import { ekleriYerlestir } from './rapor-ekler.mjs';

const kok = resolve(import.meta.dirname, '..');
const BELGELER = {
  rapor: ['rapor/rapor.html', 'rapor/Siirt_Fistigi_Proje_Raporu.pdf'],
  slayt: ['rapor/slaytlar.html', 'rapor/Siirt_Fistigi_Slaytlar.pdf'],
  sunum: ['rapor/sunum.html', 'rapor/Siirt_Fistigi_Sunum_Notu.pdf'],
};
const secim = BELGELER[process.argv[2] ?? 'rapor'];
if (!secim) {
  console.error(`Bilinmeyen belge: ${process.argv[2]} (rapor, slayt ya da sunum)`);
  process.exit(1);
}
const kaynak = resolve(kok, secim[0]);
const hedef = resolve(kok, secim[1]);
const gecici = resolve(kok, 'rapor/.derlenmis.html');

const { html, sayilar } = ekleriYerlestir(kok, readFileSync(kaynak, 'utf8'));
writeFileSync(gecici, html);
console.log(`Ekler belgelerden okundu: ${sayilar.kriterler} kabul kriteri, ${sayilar.belirsizlikler} belirsizlik, ${sayilar['uc-noktalar']} uç nokta`);

const adaylar = [
  process.env.TARAYICI,
  'C:/Program Files/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Google/Chrome/Application/chrome.exe',
  'C:/Program Files (x86)/Microsoft/Edge/Application/msedge.exe',
  'C:/Program Files/Microsoft/Edge/Application/msedge.exe',
  '/usr/bin/google-chrome',
  '/usr/bin/chromium',
].filter(Boolean);
const tarayici = adaylar.find((y) => existsSync(y));
if (!tarayici) {
  console.error('Chrome ya da Edge bulunamadı. $env:TARAYICI ile yolunu verin.');
  process.exit(1);
}

const once = existsSync(hedef) ? statSync(hedef).mtimeMs : 0;
const sonuc = spawnSync(tarayici, [
  '--headless=new',
  '--disable-gpu',
  '--no-first-run',
  '--allow-file-access-from-files',
  '--no-pdf-header-footer',
  '--virtual-time-budget=20000',
  `--print-to-pdf=${hedef}`,
  pathToFileURL(gecici).href,
], { stdio: 'inherit', timeout: 120_000 });
rmSync(gecici, { force: true });

if (sonuc.status !== 0 || !existsSync(hedef) || statSync(hedef).mtimeMs === once) {
  console.error('PDF üretilemedi.');
  process.exit(1);
}
console.log(`Rapor hazır: ${hedef} (${Math.round(statSync(hedef).size / 1024)} KB)`);
