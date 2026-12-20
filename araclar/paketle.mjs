// "npm run paketle": uygulamayı başka bir bilgisayarda çalışacak tek parça
// hâline getirir (K53). Sonuç dagitim/ klasöründe:
//
//   dagitim/SiirtFistik/                 Java gerektirmeyen uygulama klasörü
//     SiirtFistik.exe                    çift tıklayınca sunucu açılır, tarayıcıda uygulama gelir
//     BENI_OKU.txt                       hoca için kısa kullanım notu
//     runtime/  app/                     gömülü Java ve uygulama (dokunulmaz)
//   dagitim/SiirtFistik-Windows.zip      yukarıdaki klasörün sıkıştırılmışı (gönderilecek dosya)
//   dagitim/SiirtFistik.jar              Java 21 kurulu bilgisayar için tek dosya
//
// Adımlar:
//   1. Arayüzü derler (arayuz/dist); api/pom.xml onu jar'ın içine static/ olarak koyar.
//   2. Java modüllerini testsiz derler; api jar'ı hem sayfaları hem /api'yi verir.
//   3. jpackage (JDK 21 ile gelir) jar'ı gömülü bir Java ile birlikte .exe'li bir
//      klasöre çevirir. Açılış ayarları:
//        server.port=8765                  az kullanılan bir port (8080 başka programla çakışmasın)
//        siirtfistik.tarayici-ac=true      açılınca tarayıcıyı açar (TarayiciAcici)
//        siirtfistik.yetki-denetimi=true   giriş ve rol yetkisi zorunlu (K54, S35)
//        siirtfistik.veritabani=…          veritabanı uygulama klasöründe; silinirse TASLAK VERİ ile başlar
//   4. Windows'ta klasörü zip'ler.
//
// Testler burada çalışmaz; paketten önce ".\mvnw.cmd verify" çalıştırın.

import { spawnSync } from 'node:child_process';
import { copyFileSync, existsSync, mkdirSync, rmSync, writeFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';
import path from 'node:path';

const kok = path.resolve(path.dirname(fileURLToPath(import.meta.url)), '..');
const windows = process.platform === 'win32';
const dagitim = path.join(kok, 'dagitim');
const AD = 'SiirtFistik';
const PORT = 8765;

function calistir(komut, argumanlar, aciklama) {
  // Konsol kod sayfası Türkçe karakterleri bozabildiği için mesajlar ASCII.
  console.log(`\n>> ${aciklama}`);
  const sonuc = spawnSync(komut, argumanlar, { cwd: kok, stdio: 'inherit', shell: windows });
  if (sonuc.status !== 0) {
    console.error(`HATA: ${aciklama} basarisiz.`);
    process.exit(sonuc.status ?? 1);
  }
}

// JDK araçları: önce JAVA_HOME, yoksa PATH.
function jdkAraci(ad) {
  const dosya = windows ? `${ad}.exe` : ad;
  const evi = process.env.JAVA_HOME;
  if (evi && existsSync(path.join(evi, 'bin', dosya))) return `"${path.join(evi, 'bin', dosya)}"`;
  return ad;
}

calistir('npm', ['--prefix', 'arayuz', 'run', 'build'], '1/4 Arayuz derleniyor');
calistir(path.join(kok, windows ? 'mvnw.cmd' : 'mvnw'), ['-B', '-q', 'install', '-DskipTests'], '2/4 Java modulleri derleniyor');

rmSync(dagitim, { recursive: true, force: true });
const girdi = path.join(dagitim, 'girdi');
mkdirSync(girdi, { recursive: true });
const jar = path.join(kok, 'api', 'target', 'siirtfistik-api-0.1.0-SNAPSHOT.jar');
copyFileSync(jar, path.join(girdi, `${AD}.jar`));
copyFileSync(jar, path.join(dagitim, `${AD}.jar`));

const javaAyarlari = [
  `-Dserver.port=${PORT}`,
  '-Dsiirtfistik.tarayici-ac=true',
  '-Dsiirtfistik.yetki-denetimi=true',
  '-Dsiirtfistik.veritabani=$APPDIR/../siirtfistik.db',
  '-Dfile.encoding=UTF-8',
];
calistir(
  jdkAraci('jpackage'),
  [
    '--type', 'app-image',
    '--name', AD,
    '--app-version', '1.0.0',
    '--vendor', '"BMH-405 ders projesi"',
    '--description', '"Siirt Fistigi Alim ve Uretici Odeme Sistemi"',
    '--input', `"${girdi}"`,
    '--main-jar', `${AD}.jar`,
    '--dest', `"${dagitim}"`,
    ...(windows ? ['--win-console', '--icon', `"${path.join(kok, 'araclar', 'paket', 'siirtfistik.ico')}"`] : []),
    ...javaAyarlari.flatMap((a) => ['--java-options', `"${a}"`]),
  ],
  '3/4 Uygulama paketleniyor (gomulu Java ile)',
);
rmSync(girdi, { recursive: true, force: true });

writeFileSync(
  path.join(dagitim, AD, 'BENI_OKU.txt'),
  [
    'Siirt Fistigi Alim ve Uretici Odeme Sistemi',
    '==========================================',
    '',
    'Calistirmak icin: SiirtFistik.exe dosyasina cift tiklayin.',
    '',
    '- Siyah bir pencere acilir (sunucu) ve birkac saniye sonra tarayicida',
    `  uygulama gelir: http://localhost:${PORT}`,
    '- Tarayici kendiliginden acilmazsa bu adresi elle yazin.',
    '- Ayni Wi-Fi agindaki baska bir cihazdan (telefon, baska bilgisayar)',
    '  acmak icin siyah pencerede yazan "Ayni agdaki cihazlar" adresini kullanin.',
    '  Windows guvenlik duvari izin sorarsa "Ozel aglar"a izin verin.',
    '- Kapatmak icin siyah pencereyi kapatin.',
    '',
    'GIRIS: Uygulama once giris ekranini acar. Her rolden bir ornek hesap',
    'vardir; parola kullanici adiyla aynidir (ekrandaki kartlara tiklamak yeter):',
    '  kantar    (Kantar gorevlisi)   kalite   (Kalite kontrolcu)',
    '  muhasebe  (Muhasebe)           depo     (Depo sorumlusu)',
    '  yonetici  (Yonetici - her islemi yapar)',
    'Her rol yalnizca kendi islemlerini kaydedebilir; okumak herkese acik.',
    '',
    'Bilgisayarda Java kurulu olmasi GEREKMEZ; gerekli her sey bu klasorde.',
    'Klasoru oldugu gibi kopyalayin; icindeki dosyalari ayirmayin.',
    '',
    'Veriler bu klasordeki siirtfistik.db dosyasindadir. Dosya silinirse',
    'uygulama bir sonraki acilista ornek verilerle (TASLAK VERI) yeniden baslar.',
    '',
    `Port ${PORT} baska bir programca kullaniliyorsa pencerede hata gorunur;`,
    'o programi kapatip yeniden deneyin.',
    '',
  ].join('\r\n'),
);

if (windows) {
  const zip = path.join(dagitim, `${AD}-Windows.zip`);
  calistir(
    'powershell',
    ['-NoProfile', '-Command', `"Compress-Archive -Path '${path.join(dagitim, AD)}' -DestinationPath '${zip}' -Force"`],
    '4/4 Zip hazirlaniyor',
  );
}

console.log(`\nHazir: ${dagitim}`);
console.log(`  ${AD}\\${AD}.exe  (cift tiklayin)`);
if (windows) console.log(`  ${AD}-Windows.zip  (gonderilecek dosya)`);
console.log(`  ${AD}.jar  (Java 21 kurulu bilgisayar icin: java -jar ${AD}.jar --siirtfistik.tarayici-ac=true --siirtfistik.yetki-denetimi=true)`);
