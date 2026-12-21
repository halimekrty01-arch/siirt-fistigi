// Giriş ekranı (K54, K58). Solda sistemin tanıtımı (fıstığın yolu, güvenceler),
// sağda giriş kartı ve her rolden örnek hesap kartları
// (GET /api/oturum/ornek-hesaplar; parola yanıtta yoktur — örnek hesaplarda
// parola kullanıcı adıyla aynıdır, bu TASLAK VERİ kuralı ekranda yazılı).
// Parola denetimi API'dedir; bu ekran yalnızca gösterir ve yol gösterir.

import { useEffect, useRef, useState, type FormEvent, type KeyboardEvent } from 'react';
import {
  ArrowRight, Check, DatabaseBackup, Eye, EyeOff, History, Info, KeyRound, Loader2, LockKeyhole, LogIn, Scale,
  ShieldCheck, TriangleAlert, UserRound,
} from 'lucide-react';
import { ApiHatasi, apiGet } from '../api';
import { ApiGostergesi, FistikLogo, ModulIkonu, RolIkonu } from '../bilesenler/Gorsel';
import { useOturum } from '../oturum';
import type { OturumKullanicisi } from '../tipler';

/** Kartta rolün kısa görev cümlesi: yalnız tanıtım metni, yetki kararı değil. */
const ROL_CUMLESI: Record<string, string> = {
  KANTAR_GOREVLISI: 'Üreticiyi karşılar, fıstığı tartar.',
  KALITE_KONTROLCU: 'Numune alır, sınıf ve nemi girer.',
  MUHASEBE: 'Fiyat, avans, kesinti ve ödemeyi yürütür.',
  DEPO_SORUMLUSU: 'Ambardaki stoku izler.',
  YONETICI: 'Her işlemi yapar; kullanıcıları ve yedekleri yönetir.',
};

/** Soldaki "fıstığın yolu": modül simgeleriyle dört adım (yalnız tanıtım). */
const YOL = [
  { yol: '/kantar', baslik: 'Tartım', metin: 'Brüt ve dara; fiş açılır' },
  { yol: '/kalite', baslik: 'Kalite', metin: 'Sınıf, nem, yabancı madde' },
  { yol: '/fiyat', baslik: 'Fiyat', metin: 'Teslim gününün sınıf fiyatı' },
  { yol: '/odeme', baslik: 'Ödeme', metin: 'Kesinti, avans mahsubu, net' },
];

const GUVENCELER = [
  { ikon: Scale, metin: 'Kuruşu kuruşuna hesap; her kural testli' },
  { ikon: ShieldCheck, metin: 'Rol bazlı yetki; herkes kendi işini kaydeder' },
  { ikon: History, metin: 'Kim, ne zaman, ne yaptı: kalıcı işlem günlüğü' },
  { ikon: DatabaseBackup, metin: 'Her gün kendiliğinden yedek' },
];

function TanitimPaneli() {
  return (
    <section className="relative hidden overflow-hidden bg-[radial-gradient(120%_70%_at_0%_0%,#4b6e2c_0%,transparent_60%),linear-gradient(160deg,#1d3311_0%,#16260d_100%)] px-12 py-10 text-white lg:flex lg:flex-col">
      <FistikLogo className="pointer-events-none absolute -right-28 -bottom-28 h-[26rem] w-[26rem] opacity-10" />
      <div className="pointer-events-none absolute -top-24 right-10 h-64 w-64 rounded-full bg-emerald-300/10 blur-3xl" aria-hidden />

      <div className="relative flex items-center gap-3">
        <FistikLogo className="h-12 w-12 drop-shadow" />
        <div className="leading-tight">
          <p className="text-lg font-bold tracking-tight">Siirt Fıstığı</p>
          <p className="text-sm text-emerald-200/80">Alım ve Üretici Ödeme Sistemi</p>
        </div>
      </div>

      <div className="relative my-auto max-w-lg py-10">
        <p className="inline-flex items-center gap-1.5 rounded-full bg-white/10 px-3 py-1 text-xs font-medium text-emerald-100 ring-1 ring-white/15">
          Kooperatif alım sistemi
        </p>
        <h1 className="mt-4 text-4xl leading-tight font-bold tracking-tight">
          Kantardan ödemeye,<br /><span className="text-emerald-300">her fıstık kayıt altında.</span>
        </h1>
        <p className="mt-4 leading-relaxed text-emerald-100/85">
          Üretici kaydı, tartım, kalite, günlük fiyat, avans ve kesinti, ödeme, depo ve raporlar tek yerde. Her hesap
          sunucuda, kuralları denetlenerek yapılır.
        </p>

        <ol className="mt-8 grid grid-cols-4 gap-2" aria-label="Fıstığın yolu">
          {YOL.map((a, i) => (
            <li key={a.yol} className="relative">
              {i < YOL.length - 1 && <span className="absolute top-5 left-11 h-px w-[calc(100%-2.25rem)] bg-emerald-300/30" aria-hidden />}
              <span className="relative grid h-10 w-10 place-items-center rounded-xl bg-emerald-300/15 text-emerald-200 ring-1 ring-emerald-300/30">
                <ModulIkonu yol={a.yol} className="h-5 w-5" />
              </span>
              <p className="mt-2 text-sm font-semibold">{a.baslik}</p>
              <p className="text-xs leading-snug text-emerald-100/70">{a.metin}</p>
            </li>
          ))}
        </ol>

        <ul className="mt-8 grid gap-2.5 text-sm sm:grid-cols-2">
          {GUVENCELER.map(({ ikon: Ikon, metin }) => (
            <li key={metin} className="flex items-start gap-2.5 rounded-xl bg-white/5 px-3 py-2.5 ring-1 ring-white/10">
              <Ikon className="mt-0.5 h-4 w-4 shrink-0 text-emerald-300" />
              <span className="text-emerald-50/90">{metin}</span>
            </li>
          ))}
        </ul>
      </div>

      <div className="relative flex items-center justify-between gap-4 text-xs text-emerald-200/60">
        <span>BMH-405 Yazılım Mühendisliği — ders projesi</span>
        <span>Kurgusal örnek veri (TASLAK VERİ)</span>
      </div>
    </section>
  );
}

export function GirisSayfasi() {
  const { giris, not, bilgi, hata: baglantiHatasi } = useOturum();
  const [ad, setAd] = useState('');
  const [parola, setParola] = useState('');
  const [hata, setHata] = useState<{ mesaj: string; alan: string | null } | null>(null);
  const [gonderiliyor, setGonderiliyor] = useState(false);
  const [secilenOrnek, setSecilenOrnek] = useState<string | null>(null);
  const [ornekler, setOrnekler] = useState<OturumKullanicisi[]>([]);
  const parolaKutusu = useRef<HTMLInputElement>(null);
  const [parolaGorunur, setParolaGorunur] = useState(false);
  const [buyukHarfKilidi, setBuyukHarfKilidi] = useState(false);
  const [unuttumAcik, setUnuttumAcik] = useState(false);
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
      setSecilenOrnek(null);
    }
  }

  function gonder(e: FormEvent) {
    e.preventDefault();
    void girisYap(ad, parola);
  }

  function ornekSec(k: OturumKullanicisi) {
    setAd(k.kullaniciAdi);
    setParola(k.kullaniciAdi);
    setSecilenOrnek(k.kullaniciAdi);
    void girisYap(k.kullaniciAdi, k.kullaniciAdi);
  }

  const girdi = (hatali: boolean) =>
    `w-full rounded-xl border py-2.5 pl-10 ${hatali ? 'border-red-400 bg-red-50/50' : 'border-slate-300'}`;

  return (
    <div className="grid min-h-screen bg-krem lg:grid-cols-[minmax(0,5fr)_minmax(0,6fr)]">
      <TanitimPaneli />

      <section className="flex flex-col px-4 py-6 sm:px-10">
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 lg:invisible">
            <FistikLogo className="h-10 w-10" />
            <div className="leading-tight">
              <p className="font-bold text-emerald-950">Siirt Fıstığı</p>
              <p className="text-xs text-slate-500">Alım ve Üretici Ödeme</p>
            </div>
          </div>
          <ApiGostergesi />
        </div>

        <div className="mx-auto my-auto w-full max-w-lg py-8">
          <div className="kart p-6 sm:p-8">
            <span className="grid h-12 w-12 place-items-center rounded-2xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white shadow-md shadow-emerald-900/20">
              <LockKeyhole className="h-6 w-6" />
            </span>
            <h2 className="mt-4 text-2xl font-bold tracking-tight text-emerald-950">Giriş yap</h2>
            <p className="mt-1 text-sm text-slate-600">
              Kullanıcı adınız ve parolanızla girin. Her rol yalnızca kendi işlemlerini kaydeder; listeleri herkes görür.
            </p>

            {(not || baglantiHatasi) && (
              <p role="alert" className="mt-4 flex items-start gap-2 rounded-xl border border-amber-300 bg-amber-50 px-3 py-2 text-sm text-amber-900">
                <TriangleAlert className="mt-0.5 h-4 w-4 shrink-0" /> {baglantiHatasi ?? not}
              </p>
            )}

            <form onSubmit={gonder} noValidate className="mt-6 space-y-4">
              <label className="block text-sm">
                <span className="font-medium text-slate-700">Kullanıcı adı</span>
                <span className="relative mt-1 block">
                  <UserRound className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-slate-400" />
                  <input value={ad} onChange={(e) => setAd(e.target.value)} autoComplete="username" autoFocus
                    autoCapitalize="none" autoCorrect="off" spellCheck={false} onKeyUp={harfKilidiniOku}
                    placeholder="ör. muhasebe" aria-invalid={hata?.alan === 'kullaniciAdi'}
                    className={`${girdi(hata?.alan === 'kullaniciAdi')} pr-3`} />
                </span>
                {hata?.alan === 'kullaniciAdi' && <span className="mt-1 block text-xs text-red-700">{hata.mesaj}</span>}
              </label>

              <label className="block text-sm">
                <span className="flex items-center justify-between">
                  <span className="font-medium text-slate-700">Parola</span>
                  <button type="button" onClick={() => setUnuttumAcik((a) => !a)} className="text-xs font-medium text-emerald-700 hover:underline">
                    Parolamı unuttum
                  </button>
                </span>
                <span className="relative mt-1 block">
                  <KeyRound className="pointer-events-none absolute top-1/2 left-3 h-4 w-4 -translate-y-1/2 text-slate-400" />
                  <input ref={parolaKutusu} type={parolaGorunur ? 'text' : 'password'} value={parola} onChange={(e) => setParola(e.target.value)}
                    autoComplete="current-password" aria-invalid={hata?.alan === 'parola'}
                    autoCapitalize="none" autoCorrect="off" spellCheck={false} onKeyUp={harfKilidiniOku} onKeyDown={harfKilidiniOku}
                    placeholder="••••••••" className={`${girdi(hata?.alan === 'parola')} pr-10`} />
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

              {unuttumAcik && (
                <div className="rounded-xl bg-emerald-50 px-3 py-2.5 text-xs leading-relaxed text-emerald-950 ring-1 ring-emerald-200">
                  <p className="font-semibold">Parolanızı mı unuttunuz?</p>
                  <p>
                    Parolayı <strong>Yönetici</strong> sıfırlar (Yönetim → Kullanıcılar → Düzenle → Parolayı sıfırla). Yeni
                    parolayla girdikten sonra sağ üstte adınıza tıklayıp <strong>Hesabım</strong>'dan kendiniz
                    değiştirebilirsiniz. Güvenlik için e-postayla sıfırlama yoktur.
                  </p>
                </div>
              )}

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
                <p role="alert" className="flex items-start gap-2 text-sm text-red-700">
                  <TriangleAlert className="mt-0.5 h-4 w-4 shrink-0" /> {hata.mesaj}
                </p>
              )}

              <button type="submit" disabled={gonderiliyor} className="dugme-ana flex w-full items-center justify-center gap-2 py-2.5">
                {gonderiliyor ? <Loader2 className="h-4 w-4 animate-spin" /> : <LogIn className="h-4 w-4" />}
                {gonderiliyor ? 'Giriş yapılıyor…' : 'Giriş yap'}
              </button>
              <p className="text-center text-xs text-slate-500">
                Kayıt olmak gerekmez: hesapları Yönetici açar. Oturum 12 saat açık kalır.
              </p>
            </form>
          </div>

          {ornekler.length > 0 && (
            <div className="mt-8">
              <div className="flex items-center gap-3">
                <span className="h-px flex-1 bg-kabuk" />
                <h3 className="text-xs font-semibold tracking-[0.12em] text-emerald-800 uppercase">ya da örnek hesapla dene</h3>
                <span className="h-px flex-1 bg-kabuk" />
              </div>
              <p className="mt-2 flex items-start justify-center gap-1.5 text-center text-xs text-slate-600">
                <Info className="mt-0.5 h-3.5 w-3.5 shrink-0" />
                Karta tıklamak yeter. Örnek hesaplarda parola kullanıcı adıyla aynıdır (TASLAK VERİ).
              </p>
              <ul className="mt-4 grid gap-2.5 sm:grid-cols-2">
                {ornekler.map((k) => {
                  const yonetici = k.rol === 'YONETICI';
                  return (
                    <li key={k.kullaniciAdi} className={yonetici ? 'sm:col-span-2' : ''}>
                      <button type="button" disabled={gonderiliyor} onClick={() => ornekSec(k)}
                        className={`group flex w-full items-center gap-3 rounded-2xl border p-3 text-left shadow-sm transition hover:-translate-y-0.5 hover:shadow-md disabled:opacity-60 ${
                          yonetici ? 'border-emerald-300 bg-gradient-to-r from-emerald-50 to-white hover:border-emerald-500' : 'border-kabuk bg-white hover:border-emerald-400'}`}>
                        <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white">
                          <RolIkonu rol={k.rol} className="h-5 w-5" />
                        </span>
                        <span className="min-w-0 flex-1">
                          <span className="flex items-center gap-2 text-sm font-semibold text-emerald-950">
                            {k.rolAdi}
                            {yonetici && <span className="rounded-full bg-emerald-700 px-2 py-0.5 text-[10px] font-semibold tracking-wide text-white uppercase">Tüm yetkiler</span>}
                          </span>
                          <span className="block text-xs leading-snug text-slate-500">{ROL_CUMLESI[k.rol] ?? k.adSoyad}</span>
                          <span className="mt-0.5 block text-[11px] text-slate-400">{k.adSoyad} · <code className="text-emerald-700">{k.kullaniciAdi}</code></span>
                        </span>
                        {secilenOrnek === k.kullaniciAdi
                          ? <Loader2 className="h-4 w-4 animate-spin text-emerald-600" />
                          : <ArrowRight className="h-4 w-4 text-slate-300 transition group-hover:translate-x-0.5 group-hover:text-emerald-600" />}
                      </button>
                    </li>
                  );
                })}
              </ul>
            </div>
          )}

          {bilgi && !bilgi.denetim && (
            <p className="mt-6 flex items-start gap-2 rounded-xl bg-emerald-50 px-3 py-2 text-xs text-emerald-900">
              <Check className="mt-0.5 h-3.5 w-3.5 shrink-0" />
              Geliştirme kipi: API'de yetki denetimi kapalı (VARSAYIM, S35). Giriş, ekranda rolleri göstermek ve
              işlemi kimin yaptığını kaydetmek içindir; paketlenmiş uygulamada denetim açıktır.
            </p>
          )}
        </div>

        <p className="text-center text-xs text-slate-400 lg:hidden">BMH-405 Yazılım Mühendisliği — ders projesi · Kurgusal örnek veri</p>
      </section>
    </div>
  );
}
