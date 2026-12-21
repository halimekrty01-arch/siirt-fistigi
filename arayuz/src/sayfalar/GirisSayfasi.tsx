// Giriş ekranı (K54). Solda sistemin kısa tanıtımı, sağda giriş formu ve
// her rolden örnek hesap kartları (GET /api/oturum/ornek-hesaplar; parola
// yanıtta yoktur — örnek hesaplarda parola kullanıcı adıyla aynıdır, bu
// TASLAK VERİ kuralı ekranda yazılı). Parola denetimi API'dedir.

import { useEffect, useRef, useState, type FormEvent, type KeyboardEvent } from 'react';
import { ArrowRight, Eye, EyeOff, Info, LogIn, TriangleAlert } from 'lucide-react';
import { ApiHatasi, apiGet } from '../api';
import { FistikLogo, RolIkonu } from '../bilesenler/Gorsel';
import { useOturum } from '../oturum';
import type { OturumKullanicisi } from '../tipler';

/** Kartta rolün kısa görev cümlesi: yalnız tanıtım metni, yetki kararı değil. */
const ROL_CUMLESI: Record<string, string> = {
  KANTAR_GOREVLISI: 'Üreticiyi karşılar, fıstığı tartar.',
  KALITE_KONTROLCU: 'Numune alır, sınıf ve nemi girer.',
  MUHASEBE: 'Fiyat, avans, kesinti ve ödemeyi yürütür.',
  DEPO_SORUMLUSU: 'Ambardaki stoku izler.',
  YONETICI: 'Her işlemi yapabilir.',
};

export function GirisSayfasi() {
  const { giris, not, bilgi, hata: baglantiHatasi } = useOturum();
  const [ad, setAd] = useState('');
  const [parola, setParola] = useState('');
  const [hata, setHata] = useState<{ mesaj: string; alan: string | null } | null>(null);
  const [gonderiliyor, setGonderiliyor] = useState(false);
  const [ornekler, setOrnekler] = useState<OturumKullanicisi[]>([]);
  const parolaKutusu = useRef<HTMLInputElement>(null);
  const [parolaGorunur, setParolaGorunur] = useState(false);
  const [buyukHarfKilidi, setBuyukHarfKilidi] = useState(false);
  const harfKilidiniOku = (e: KeyboardEvent<HTMLInputElement>) => setBuyukHarfKilidi(e.getModifierState('CapsLock'));

  // Sunucuya ulaşılınca (bilgi geldiğinde) örnek hesapları sor.
  const sunucuHazir = bilgi !== null;
  useEffect(() => {
    if (!sunucuHazir) return;
    apiGet<OturumKullanicisi[]>('/api/oturum/ornek-hesaplar').then(setOrnekler).catch(() => setOrnekler([]));
  }, [sunucuHazir]);

  async function girisYap(kullaniciAdi: string, p: string) {
    setGonderiliyor(true);
    setHata(null);
    try {
      await giris(kullaniciAdi, p);
    } catch (e) {
      setHata(e instanceof ApiHatasi ? { mesaj: e.message, alan: e.alan } : { mesaj: 'Sunucuya ulaşılamadı.', alan: null });
      if (e instanceof ApiHatasi && e.alan === 'parola') parolaKutusu.current?.select();
    } finally {
      setGonderiliyor(false);
    }
  }

  function gonder(e: FormEvent) {
    e.preventDefault();
    void girisYap(ad, parola);
  }

  function ornekSec(k: OturumKullanicisi) {
    setAd(k.kullaniciAdi);
    setParola(k.kullaniciAdi);
    void girisYap(k.kullaniciAdi, k.kullaniciAdi);
  }

  return (
    <div className="grid min-h-screen bg-krem lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)]">
      {/* Tanıtım */}
      <section className="relative hidden overflow-hidden bg-[radial-gradient(120%_70%_at_0%_0%,#4b6e2c_0%,transparent_60%),linear-gradient(160deg,#1d3311_0%,#16260d_100%)] p-12 text-white lg:flex lg:flex-col">
        <div className="flex items-center gap-3">
          <FistikLogo className="h-12 w-12 drop-shadow" />
          <div className="leading-tight">
            <p className="text-lg font-bold tracking-tight">Siirt Fıstığı</p>
            <p className="text-sm text-emerald-200/80">Alım ve Üretici Ödeme Sistemi</p>
          </div>
        </div>
        <div className="my-auto max-w-md">
          <h1 className="text-4xl leading-tight font-bold tracking-tight">
            Kantardan ödemeye,<br />her fıstık kayıt altında.
          </h1>
          <p className="mt-4 text-emerald-100/85">
            Üretici kaydı, tartım, kalite, günlük fiyat, avans ve kesinti, ödeme, depo ve raporlar — her hesap
            sunucuda, kuralları denetlenerek yapılır.
          </p>
          <ol className="mt-8 space-y-3 text-sm">
            {['Kantar görevlisi tartar', 'Kalite kontrolcü sınıflar', 'Muhasebe fiyatlar ve öder', 'Depo sorumlusu stoku izler'].map((t, i) => (
              <li key={t} className="flex items-center gap-3">
                <span className="grid h-7 w-7 place-items-center rounded-full bg-emerald-300 text-xs font-bold text-emerald-950">{i + 1}</span>
                <span className="text-emerald-50">{t}</span>
              </li>
            ))}
          </ol>
        </div>
        <FistikLogo className="pointer-events-none absolute -right-24 -bottom-24 h-96 w-96 opacity-10" />
        <p className="text-xs text-emerald-200/60">BMH-405 Yazılım Mühendisliği — ders projesi</p>
      </section>

      {/* Form */}
      <section className="flex items-center justify-center px-4 py-10 sm:px-10">
        <div className="w-full max-w-lg">
          <div className="mb-6 flex items-center gap-3 lg:hidden">
            <FistikLogo className="h-11 w-11" />
            <div className="leading-tight">
              <p className="font-bold text-emerald-950">Siirt Fıstığı</p>
              <p className="text-xs text-slate-500">Alım ve Üretici Ödeme Sistemi</p>
            </div>
          </div>

          <h2 className="text-2xl font-bold tracking-tight text-emerald-950">Giriş yap</h2>
          <p className="mt-1 text-sm text-slate-600">Her rol yalnızca kendi işlemlerini kaydedebilir; listeleri herkes görür.</p>
          <p className="mt-2 text-sm text-slate-600">
            Kayıt olmak gerekmez: hesapları <strong>Yönetici</strong> açar. Denemek için aşağıdaki{' '}
            <strong>örnek hesaplardan</strong> birine tıklayın.
          </p>

          {(not || baglantiHatasi) && (
            <p role="alert" className="mt-4 rounded-xl border border-amber-300 bg-amber-50 px-3 py-2 text-sm text-amber-900">
              {baglantiHatasi ?? not}
            </p>
          )}

          <form onSubmit={gonder} noValidate className="kart mt-5 space-y-4 p-5">
            <label className="block text-sm">
              <span className="font-medium text-slate-700">Kullanıcı adı</span>
              <input value={ad} onChange={(e) => setAd(e.target.value)} autoComplete="username" autoFocus
                autoCapitalize="none" autoCorrect="off" spellCheck={false} onKeyUp={harfKilidiniOku}
                aria-invalid={hata?.alan === 'kullaniciAdi'} className="mt-1 w-full rounded-xl border border-slate-300 px-3 py-2" />
              {hata?.alan === 'kullaniciAdi' && <span className="mt-1 block text-xs text-red-700">{hata.mesaj}</span>}
            </label>
            <label className="block text-sm">
              <span className="font-medium text-slate-700">Parola</span>
              <span className="relative mt-1 block">
                <input ref={parolaKutusu} type={parolaGorunur ? 'text' : 'password'} value={parola} onChange={(e) => setParola(e.target.value)}
                  autoComplete="current-password" aria-invalid={hata?.alan === 'parola'}
                  autoCapitalize="none" autoCorrect="off" spellCheck={false} onKeyUp={harfKilidiniOku} onKeyDown={harfKilidiniOku}
                  className="w-full rounded-xl border border-slate-300 py-2 pr-10 pl-3" />
                <button type="button" onClick={() => setParolaGorunur((g) => !g)}
                  aria-label={parolaGorunur ? 'Parolayı gizle' : 'Parolayı göster'} title={parolaGorunur ? 'Parolayı gizle' : 'Parolayı göster'}
                  className="absolute inset-y-0 right-0 grid w-10 place-items-center rounded-r-xl text-slate-400 hover:text-emerald-700">
                  {parolaGorunur ? <EyeOff className="h-4 w-4" /> : <Eye className="h-4 w-4" />}
                </button>
              </span>
              {buyukHarfKilidi && (
                <span className="mt-1 flex items-center gap-1 text-xs text-amber-700">
                  <TriangleAlert className="h-3.5 w-3.5" /> Büyük harf kilidi (Caps Lock) açık; parolada büyük/küçük harf fark eder.
                </span>
              )}
              {hata?.alan === 'parola' && <span className="mt-1 block text-xs text-red-700">{hata.mesaj}</span>}
            </label>
            {hata?.alan === 'parola' && (
              <div className="rounded-xl bg-amber-50 px-3 py-2 text-xs leading-relaxed text-amber-900 ring-1 ring-amber-200">
                <p className="font-semibold">Hesabınız yok mu?</p>
                <p>
                  Bu sistemde kendi kendine kayıt yoktur; hesabı Yönetici açar. Denemek için aşağıdaki örnek hesap
                  kartlarından birine tıklayın. Örnek hesaplarda parola, kullanıcı adının <strong>küçük harfle</strong>{' '}
                  yazılışıdır: <code>yonetici</code> / <code>yonetici</code>.
                </p>
              </div>
            )}
            {hata && hata.alan !== 'parola' && hata.alan !== 'kullaniciAdi' && (
              <p role="alert" className="text-sm text-red-700">{hata.mesaj}</p>
            )}
            <button type="submit" disabled={gonderiliyor} className="dugme-ana flex w-full items-center justify-center gap-2">
              <LogIn className="h-4 w-4" />
              {gonderiliyor ? 'Giriş yapılıyor…' : 'Giriş yap'}
            </button>
          </form>

          {ornekler.length > 0 && (
            <div className="mt-8">
              <div className="flex items-baseline justify-between gap-2">
                <h3 className="text-sm font-semibold text-emerald-950">Örnek hesaplarla dene</h3>
                <span className="text-xs text-slate-500">TASLAK VERİ</span>
              </div>
              <p className="mt-1 flex items-start gap-1.5 text-xs text-slate-600">
                <Info className="mt-0.5 h-3.5 w-3.5 shrink-0" />
                Örnek hesaplarda parola kullanıcı adıyla aynıdır. Karta tıklamak yeter.
              </p>
              <ul className="mt-3 grid gap-2 sm:grid-cols-2">
                {ornekler.map((k) => (
                  <li key={k.kullaniciAdi}>
                    <button type="button" disabled={gonderiliyor} onClick={() => ornekSec(k)}
                      className="group flex w-full items-center gap-3 rounded-2xl border border-kabuk bg-white p-3 text-left shadow-sm transition hover:-translate-y-0.5 hover:border-emerald-400 hover:shadow-md disabled:opacity-60">
                      <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white">
                        <RolIkonu rol={k.rol} className="h-5 w-5" />
                      </span>
                      <span className="min-w-0 flex-1">
                        <span className="block text-sm font-semibold text-emerald-950">{k.rolAdi}</span>
                        <span className="block text-xs leading-snug text-slate-500">{ROL_CUMLESI[k.rol] ?? k.adSoyad}</span>
                        <code className="text-[11px] text-emerald-700">{k.kullaniciAdi}</code>
                      </span>
                      <ArrowRight className="h-4 w-4 text-slate-300 transition group-hover:translate-x-0.5 group-hover:text-emerald-600" />
                    </button>
                  </li>
                ))}
              </ul>
            </div>
          )}

          {bilgi && !bilgi.denetim && (
            <p className="mt-6 rounded-xl bg-emerald-50 px-3 py-2 text-xs text-emerald-900">
              Geliştirme kipi: API'de yetki denetimi kapalı (VARSAYIM, S35). Giriş, ekranda rolleri göstermek ve
              işlemi kimin yaptığını kaydetmek içindir; paketlenmiş uygulamada denetim açıktır.
            </p>
          )}
        </div>
      </section>
    </div>
  );
}
