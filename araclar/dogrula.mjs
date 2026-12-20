// Kara kutu doğrulama paketini (dogrulama/) çalıştırır — "npm run dogrula" (K50).
//
// İki kip:
//   HEDEF_ADRES=http://baska-sunucu:8080 npm run dogrula
//       Paket yalnızca o adrese HTTP istekleri gönderir. Sunucunun hangi dille
//       yazıldığı önemli değildir; başka bir ekibin sistemi ya da bilerek
//       bozulmuş bir sürüm olabilir (Hafta 10: "hatalı sürümleri yakalama").
//   npm run dogrula
//       Bizim sunucumuzu (api/target/*.jar; önce ".\mvnw.cmd install") boş,
//       geçici bir veritabanıyla ayrı bir portta açar, paketi çalıştırır,
//       sunucuyu kapatır. Proje kökündeki siirtfistik.db'ye dokunmaz.
//
// Çıkış kodu paketin sonucudur (0 = hepsi geçti).

import { spawn, spawnSync } from 'node:child_process';
import { mkdtempSync, readdirSync, rmSync } from 'node:fs';
import { tmpdir } from 'node:os';
import path from 'node:path';
import { fileURLToPath } from 'node:url';

const kok = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const testler = ['--test', '--test-concurrency=1', 'dogrulama/*.test.mjs'];

function paketiCalistir(adres) {
  console.log(`Dogrulama paketi -> ${adres}`);
  const sonuc = spawnSync(process.execPath, testler, { cwd: kok, stdio: 'inherit', env: { ...process.env, HEDEF_ADRES: adres } });
  return sonuc.status ?? 1;
}

async function hazirOlana(adres, sureMs) {
  const son = Date.now() + sureMs;
  while (Date.now() < son) {
    try {
      if ((await fetch(adres + '/api/durum')).ok) return true;
    } catch { /* henüz açılmadı */ }
    await new Promise((r) => setTimeout(r, 300));
  }
  return false;
}

if (process.env.HEDEF_ADRES) {
  process.exit(paketiCalistir(process.env.HEDEF_ADRES));
}

const hedefKlasor = path.join(kok, 'api', 'target');
const jar = readdirSync(hedefKlasor, { withFileTypes: true })
  .map((d) => d.name).find((ad) => /^siirtfistik-api-.*\.jar$/.test(ad));
if (!jar) {
  console.error('api/target altinda jar yok; once: .\\mvnw.cmd install -DskipTests');
  process.exit(2);
}
const port = process.env.DOGRULAMA_PORT ?? '8099';
const klasor = mkdtempSync(path.join(tmpdir(), 'siirtfistik-dogrulama-'));
const java = process.env.JAVA_HOME ? path.join(process.env.JAVA_HOME, 'bin', 'java') : 'java';
const sunucu = spawn(java, ['-jar', path.join(hedefKlasor, jar), `--server.port=${port}`], {
  cwd: kok,
  stdio: ['ignore', 'ignore', 'inherit'],
  env: { ...process.env, SIIRTFISTIK_VERITABANI: path.join(klasor, 'dogrulama.db') },
});

const adres = `http://localhost:${port}`;
let kod = 1;
try {
  if (!(await hazirOlana(adres, 90_000))) {
    console.error('Sunucu 90 saniyede acilmadi.');
  } else {
    kod = paketiCalistir(adres);
  }
} finally {
  sunucu.kill();
  await new Promise((r) => setTimeout(r, 500));
  try { rmSync(klasor, { recursive: true, force: true }); } catch { /* Windows dosyayı geç bırakabilir */ }
}
process.exit(kod);
