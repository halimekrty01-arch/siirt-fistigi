// Spring Boot api'yi geliştirme için başlatır ("npm run gelistir" bunu çağırır).
//
// İki adım:
//   1. Java modüllerini testsiz derleyip yerel Maven deposuna kurar; api,
//      cekirdek ve veri modüllerinin güncel hâlini böyle görür.
//   2. api modülünü spring-boot:run ile 8080 portunda çalıştırır.
//
// Windows'ta mvnw.cmd, Linux/macOS'ta ./mvnw kullanılır; bu yüzden düz bir npm
// betiği yerine küçük bir Node dosyası.

import { spawnSync, spawn } from 'node:child_process';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const kok = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const windows = process.platform === 'win32';
// Tam yol: bazı Windows ortamlarında cmd, bulunduğu klasördeki dosyayı
// kendiliğinden aramaz (NoDefaultCurrentDirectoryInExePath).
const mvnw = path.join(kok, windows ? 'mvnw.cmd' : 'mvnw');
const ortak = { cwd: kok, stdio: 'inherit', shell: windows };

const kurulum = spawnSync(mvnw, ['-q', '-B', 'install', '-DskipTests'], ortak);
if (kurulum.status !== 0) {
  // Konsol kod sayfası Türkçe karakterleri bozabildiği için mesaj ASCII.
  console.error('Java modulleri derlenemedi; yukaridaki hatayi inceleyin.');
  process.exit(kurulum.status ?? 1);
}

const api = spawn(mvnw, ['-q', '-B', '-f', 'api/pom.xml', 'spring-boot:run'], ortak);
api.on('exit', (kod) => process.exit(kod ?? 0));
