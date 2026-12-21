// Her sayfanın ortak çerçevesi: koyu yeşil kenar çubuğu (logo + gruplu modül
// menüsü), üst bant (bulunulan sayfa, API durumu) ve içerik alanı.
// Menü MODULLER listesinden üretilir; gruplar yalnızca görünüm içindir.
// Dar ekranda kenar çubuğu üstteki düğmeyle açılır.

import { useEffect, useState } from 'react';
import { NavLink, Outlet, useLocation } from 'react-router';
import { Eye, LogOut, Menu, X } from 'lucide-react';
import { GRUPLAR, MODULLER, grupAdi } from '../moduller';
import { useOturum } from '../oturum';
import { ApiGostergesi, FistikLogo, ModulIkonu, RolIkonu } from './Gorsel';

/** Menü grupları: fıstığın sistemdeki yolculuğu sırasıyla. */

function menuSinifi({ isActive }: { isActive: boolean }) {
  return `group relative flex items-center gap-3 rounded-xl px-3 py-1.5 text-sm transition ${
    isActive
      ? 'bg-white/12 font-semibold text-white shadow-inner ring-1 ring-white/15 before:absolute before:top-2 before:bottom-2 before:-left-3 before:w-1 before:rounded-r-full before:bg-emerald-300'
      : 'text-emerald-100/80 hover:bg-white/6 hover:text-white'
  }`;
}

function MenuOgesi({ yol, baslik }: { yol: string; baslik: string }) {
  const { yapabilir } = useOturum();
  const modul = MODULLER.find((m) => m.yol === yol);
  const islemler = modul?.islemler ?? [];
  if (modul?.gerekli && !yapabilir(modul.gerekli)) return null;
  // Sekmede kayıt işlemi var ama rol hiçbirini yapamıyorsa: yalnız okuma.
  const yalnizOkuma = islemler.length > 0 && !islemler.some(yapabilir);
  return (
    <NavLink to={yol} end={yol === '/'} className={menuSinifi}>
      {({ isActive }) => (
        <>
          <span
            className={`grid h-7 w-7 shrink-0 place-items-center rounded-lg transition ${
              isActive ? 'bg-emerald-300 text-emerald-950' : 'bg-white/8 text-emerald-200 group-hover:bg-white/12'
            }`}
          >
            <ModulIkonu yol={yol} className="h-4 w-4" />
          </span>
          <span className="leading-snug">{baslik}</span>
          {yalnizOkuma && (
            <span title="Rolünüz bu sayfada yalnızca okuyabilir" className="ml-auto text-emerald-200/50">
              <Eye className="h-3.5 w-3.5" aria-label="yalnız okuma" />
            </span>
          )}
        </>
      )}
    </NavLink>
  );
}

function KenarCubugu() {
  const modul = new Map(MODULLER.map((m) => [m.yol, m]));
  return (
    <div className="flex h-full flex-col bg-[radial-gradient(120%_60%_at_0%_0%,#3b5a24_0%,transparent_60%),linear-gradient(180deg,#1d3311_0%,#16260d_100%)] text-white">
      <NavLink to="/" className="flex items-center gap-3 px-5 pt-5 pb-4">
        <FistikLogo className="h-11 w-11 drop-shadow" />
        <span className="leading-tight">
          <span className="block text-[15px] font-bold tracking-tight">Siirt Fıstığı</span>
          <span className="block text-xs text-emerald-200/80">Alım ve Üretici Ödeme</span>
        </span>
      </NavLink>
      <nav aria-label="Modüller" className="ince-kaydirma koyu flex-1 space-y-4 overflow-y-auto px-3 pb-6">
        <MenuOgesi yol="/" baslik="Pano" />
        {GRUPLAR.map((g) => (
          <div key={g.ad}>
            <p className="mb-1 px-3 text-[11px] font-semibold tracking-wider text-emerald-300/70 uppercase">{g.ad}</p>
            <ul className="space-y-0.5">
              {g.yollar.map((y) => {
                const m = modul.get(y);
                return m ? (
                  <li key={y}>
                    <MenuOgesi yol={m.yol} baslik={m.baslik} />
                  </li>
                ) : null;
              })}
            </ul>
          </div>
        ))}
        {/* Gruplarda olmayan yeni bir modül de menüde görünsün. */}
        {MODULLER.filter((m) => !GRUPLAR.some((g) => g.yollar.includes(m.yol))).map((m) => (
          <MenuOgesi key={m.yol} yol={m.yol} baslik={m.baslik} />
        ))}
      </nav>
      <div className="flex items-center gap-3 border-t border-white/10 px-5 py-3.5 text-xs text-emerald-200/70">
        <span className="grid h-8 w-8 shrink-0 place-items-center rounded-lg bg-white/8 text-[10px] font-bold tracking-wide text-emerald-200">405</span>
        <span className="leading-tight">
          <span className="block font-medium text-emerald-100">BMH-405 Yazılım Mühendisliği</span>
          <span className="block">Prototip — ders projesi</span>
        </span>
      </div>
    </div>
  );
}

/** Üst bantta giriş yapan kişi ve çıkış düğmesi. */
function KullaniciRozeti() {
  const { bilgi, cikis } = useOturum();
  const k = bilgi?.kullanici;
  if (!k) return null;
  return (
    <div className="flex items-center gap-2">
      <NavLink to="/hesabim" title="Hesabım: yetkilerim, parola değiştir"
        className="flex items-center gap-2 rounded-full border border-kabuk bg-white/80 py-1 pr-3 pl-1 shadow-sm transition hover:border-emerald-400 hover:bg-white">
        <span className="grid h-7 w-7 place-items-center rounded-full bg-gradient-to-br from-emerald-500 to-emerald-800 text-white">
          <RolIkonu rol={k.rol} className="h-3.5 w-3.5" />
        </span>
        <span className="hidden leading-tight sm:block">
          <span className="block text-xs font-semibold text-emerald-950">{k.adSoyad}</span>
          <span className="block text-[11px] text-slate-500">{k.rolAdi}</span>
        </span>
      </NavLink>
      <button type="button" onClick={() => void cikis()} title="Çıkış yap"
        className="flex items-center gap-1 rounded-lg px-2 py-1.5 text-sm text-slate-600 hover:bg-emerald-100 hover:text-emerald-900">
        <LogOut className="h-4 w-4" /> <span className="hidden md:inline">Çıkış</span>
      </button>
    </div>
  );
}

export function Yerlesim() {
  const konum = useLocation();
  const [acik, setAcik] = useState(false);
  const simdiki = konum.pathname.startsWith('/hesabim')
    ? { baslik: 'Hesabım' }
    : MODULLER.find((m) => konum.pathname.startsWith(m.yol));

  // Sayfa değişince dar ekrandaki menüyü kapat.
  useEffect(() => setAcik(false), [konum.pathname]);

  return (
    <div className="min-h-screen bg-krem text-slate-900">
      {/* Geniş ekran: sabit kenar çubuğu */}
      <aside className="fixed inset-y-0 left-0 z-30 hidden w-68 print:hidden lg:block">
        <KenarCubugu />
      </aside>

      {/* Dar ekran: açılır kenar çubuğu */}
      {acik && (
        <div className="fixed inset-0 z-40 lg:hidden print:hidden">
          <button type="button" aria-label="Menüyü kapat" onClick={() => setAcik(false)} className="absolute inset-0 bg-emerald-950/50 backdrop-blur-sm" />
          <aside className="absolute inset-y-0 left-0 w-72 shadow-2xl">
            <KenarCubugu />
            <button type="button" onClick={() => setAcik(false)} aria-label="Kapat" className="absolute top-5 right-3 rounded-lg p-1.5 text-emerald-100 hover:bg-white/10">
              <X className="h-5 w-5" />
            </button>
          </aside>
        </div>
      )}

      <div className="lg:pl-68">
        <header className="sticky top-0 z-20 border-b border-kabuk/70 bg-krem/80 backdrop-blur-md print:hidden">
          <div className="flex items-center gap-3 px-4 py-3 sm:px-8">
            <button type="button" onClick={() => setAcik(true)} aria-label="Menüyü aç" className="rounded-lg p-1.5 text-emerald-900 hover:bg-emerald-100 lg:hidden">
              <Menu className="h-5 w-5" />
            </button>
            <div className="flex min-w-0 items-center gap-2 text-sm">
              <NavLink to="/" className="text-slate-500 hover:text-emerald-800">Siirt Fıstığı</NavLink>
              <span className="text-slate-300">/</span>
              {grupAdi(konum.pathname) && (
                <>
                  <span className="hidden text-slate-500 sm:inline">{grupAdi(konum.pathname)}</span>
                  <span className="hidden text-slate-300 sm:inline">/</span>
                </>
              )}
              <span className="truncate font-semibold text-emerald-950">{simdiki?.baslik ?? 'Pano'}</span>
            </div>
            <div className="ml-auto flex items-center gap-3">
              <span className="hidden md:block"><ApiGostergesi /></span>
              <KullaniciRozeti />
            </div>
          </div>
        </header>
        <main key={konum.pathname} className="belir mx-auto max-w-[1400px] min-w-0 px-4 py-6 sm:px-8 sm:py-8">
          <Outlet />
        </main>
        <footer className="mx-auto flex max-w-[1400px] flex-wrap items-center justify-between gap-2 border-t border-kabuk/70 px-4 py-4 text-xs text-slate-500 sm:px-8 print:hidden">
          <span className="flex items-center gap-2">
            <FistikLogo className="h-4 w-4" /> Siirt Fıstığı Alım ve Üretici Ödeme Sistemi
          </span>
          <span>Hesaplar sunucuda yapılır · ekrandaki veriler kurgusal örnektir (TASLAK VERİ)</span>
        </footer>
      </div>
    </div>
  );
}
