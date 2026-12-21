// Yedekleme (K56, GİO-05; yalnız Yönetici): günlük otomatik yedeklerin listesi,
// şu anki verinin anlık yedeğini indirme ve geri yükleme adımları. Dosyalar
// API'den doğrudan indirilir (oturum çerezi aynı adreste gider); burada hesap
// yok (K32).

import { useEffect, useState } from 'react';
import { CircleCheck, Download, FolderOpen, RotateCcw, ShieldAlert } from 'lucide-react';
import { apiGet } from '../api';
import { zamanGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { SayfaBasligi } from '../bilesenler/SayfaBasligi';
import { YetkiliAlan } from '../bilesenler/YetkiliAlan';

interface YedekDosyasi { ad: string; boyutBayt: number; zaman: string }
interface YedekDurumu { otomatik: boolean; klasor: string | null; saklanan: number; yedekler: YedekDosyasi[] }

/** Bayt → okunur boyut; yalnız gösterim. */
function boyutGoster(bayt: number): string {
  if (bayt < 1024) return `${bayt} B`;
  if (bayt < 1024 * 1024) return `${(bayt / 1024).toLocaleString('tr-TR', { maximumFractionDigits: 1 })} KB`;
  return `${(bayt / 1024 / 1024).toLocaleString('tr-TR', { maximumFractionDigits: 1 })} MB`;
}

export function YedeklemeSayfasi() {
  const [durum, setDurum] = useState<YedekDurumu | null>(null);
  const [hata, setHata] = useState<string | null>(null);

  useEffect(() => {
    apiGet<YedekDurumu>('/api/yedekler')
      .then(setDurum)
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  return (
    <div className="space-y-6">
      <SayfaBasligi yol="/yedekleme" baslik="Yedekleme">
        Veriler her gün kendiliğinden yedeklenir; istediğiniz an şu anki verinin bir kopyasını da indirebilirsiniz.
        Yedek, üreticilerin kimlik ve IBAN bilgilerini içerir: güvenli bir yerde saklayın.
      </SayfaBasligi>
      <YetkiliAlan islem="YEDEKLEME">
        {hata && <p role="alert" className="mb-4 text-sm text-red-700">Yedek bilgisi alınamadı: {hata}</p>}
        <div className="iki-sutun">
          <div className="space-y-4">
            <section aria-label="Anlık yedek" className="kart flex flex-wrap items-center gap-4 p-5">
              <span className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100">
                <Download className="h-6 w-6" />
              </span>
              <div className="min-w-0 flex-1">
                <h3>Şimdi yedek al</h3>
                <p className="text-sm text-slate-600">
                  Şu anki verinin tutarlı bir kopyası tek dosya olarak iner (uygulama çalışırken de güvenli). İndirme İşlem
                  Günlüğü'ne yazılır.
                </p>
              </div>
              <a href="/api/yedekler/simdi" download className="dugme-ana">
                <Download className="h-4 w-4" /> Yedeği indir
              </a>
            </section>

            <section aria-label="Günlük yedekler" className="kart overflow-x-auto p-4">
              <div className="mb-2 flex flex-wrap items-center gap-2">
                <h3>Günlük otomatik yedekler</h3>
                <Etiket tur="VARSAYIM" />
                <span className="text-xs text-slate-500">S37 · en yeni {durum?.saklanan ?? 7} gün saklanır</span>
              </div>
              {durum === null && !hata ? (
                <p className="text-sm text-slate-500">Yükleniyor…</p>
              ) : durum && !durum.otomatik ? (
                <p className="bos-durum">Bu çalıştırmada otomatik yedek kapalı (bellek içi veritabanı ya da ayarla kapatılmış).</p>
              ) : durum && durum.yedekler.length === 0 ? (
                <p className="bos-durum">Henüz günlük yedek yok. Uygulama açıldıktan bir dakika sonra bugünün yedeği alınır.</p>
              ) : (
                <table className="w-full text-sm [&_td]:px-2 [&_td]:py-2 [&_th]:px-2">
                  <thead className="text-left">
                    <tr><th>Dosya</th><th>Alınma zamanı</th><th className="text-right">Boyut</th><th /></tr>
                  </thead>
                  <tbody>
                    {durum?.yedekler.map((y, i) => (
                      <tr key={y.ad}>
                        <td className="font-mono text-xs">
                          {y.ad}
                          {i === 0 && <span className="ml-2 rounded-full bg-emerald-100 px-2 py-0.5 font-sans text-[11px] text-emerald-800">en yeni</span>}
                        </td>
                        <td className="whitespace-nowrap">{zamanGoster(y.zaman)}</td>
                        <td className="text-right whitespace-nowrap">{boyutGoster(y.boyutBayt)}</td>
                        <td className="text-right">
                          <a href={`/api/yedekler/${encodeURIComponent(y.ad)}`} download
                            className="inline-flex items-center gap-1 rounded-lg border border-slate-300 px-2.5 py-1 text-xs hover:bg-slate-100">
                            <Download className="h-3.5 w-3.5" /> İndir
                          </a>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              )}
              {durum?.klasor && (
                <p className="mt-3 flex items-start gap-1.5 text-xs text-slate-500">
                  <FolderOpen className="mt-0.5 h-3.5 w-3.5 shrink-0" /> Klasör: <code className="break-all">{durum.klasor}</code>
                </p>
              )}
            </section>
          </div>

          <aside className="space-y-4">
            <section className="kart p-5">
              <h3 className="mb-2 flex items-center gap-2"><RotateCcw className="h-4 w-4" /> Geri yükleme (≤ 1 saat)</h3>
              <ol className="list-decimal space-y-1.5 pl-5 text-sm text-slate-700">
                <li>Uygulamayı kapatın (pencereyi ya da <code>SiirtFistik.exe</code>'yi).</li>
                <li>Uygulama klasöründeki <code>siirtfistik.db</code> dosyasının adını değiştirin (ör. <code>siirtfistik-bozuk.db</code>).</li>
                <li>Seçtiğiniz yedeği aynı klasöre <code>siirtfistik.db</code> adıyla koyun.</li>
                <li>Uygulamayı açın; veriler yedeğin alındığı andaki hâline döner.</li>
              </ol>
              <p className="mt-3 text-xs text-slate-500">
                Çalışırken dosya değiştirmek veri kaybına yol açar; bu yüzden geri yükleme ekrandan yapılmaz. Ayrıntı:
                CALISTIRMA_VE_DAGITIM belgesi.
              </p>
            </section>
            <section className="kart space-y-2 p-5 text-sm">
              <h3 className="flex items-center gap-2"><ShieldAlert className="h-4 w-4" /> Neden yalnız Yönetici?</h3>
              <p className="text-slate-600">Yedekte üreticilerin kimlik numarası ve IBAN'ı maskesiz durur (S21, KVKK).</p>
              <p className="flex items-start gap-1.5 text-slate-600">
                <CircleCheck className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" /> Kim, ne zaman indirdi: İşlem Günlüğü → kayıt türü "Yedek".
              </p>
            </section>
          </aside>
        </div>
      </YetkiliAlan>
    </div>
  );
}
