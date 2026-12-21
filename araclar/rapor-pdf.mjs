// npm run rapor — rapor/rapor.html'den rapor/Siirt_Fistigi_Proje_Raporu.pdf üretir (K58).
//
// Bilgisayardaki Chrome ya da Edge'i "headless" (penceresiz) açar, sayfayı
// yazdırır. Çizimler (mermaid) sayfa içinde çizilir; çizimlerin bitmesi için
// sanal zaman bütçesi verilir. Ek paket gerekmez. Başka tarayıcı yolu için
// $env:TARAYICI="C:\...\chrome.exe".
import { spawnSync } from 'node:child_process';
import { existsSync, statSync } from 'node:fs';
import { resolve } from 'node:path';
import { pathToFileURL } from 'node:url';

const kok = resolve(import.meta.dirname, '..');
const kaynak = resolve(kok, 'rapor/rapor.html');
const hedef = resolve(kok, 'rapor/Siirt_Fistigi_Proje_Raporu.pdf');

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
  pathToFileURL(kaynak).href,
], { stdio: 'inherit', timeout: 120_000 });

if (sonuc.status !== 0 || !existsSync(hedef) || statSync(hedef).mtimeMs === once) {
  console.error('PDF üretilemedi.');
  process.exit(1);
}
console.log(`Rapor hazır: ${hedef} (${Math.round(statSync(hedef).size / 1024)} KB)`);
