// Her sayfanın ortak çerçevesi: üst başlık, soldaki modül menüsü ve içerik alanı.
// Menü MODULLER listesinden üretilir.

import { NavLink, Outlet } from 'react-router';
import { MODULLER } from '../moduller';

function menuSinifi({ isActive }: { isActive: boolean }) {
  return `block rounded px-3 py-2 text-sm ${
    isActive ? 'bg-emerald-700 text-white' : 'text-slate-700 hover:bg-emerald-50'
  }`;
}

export function Yerlesim() {
  return (
    <div className="min-h-screen bg-slate-50 text-slate-900">
      <header className="border-b print:hidden border-slate-200 bg-white px-6 py-3">
        <h1 className="text-lg font-bold text-emerald-800">
          Siirt Fıstığı Alım ve Üretici Ödeme Sistemi
        </h1>
        <p className="text-xs text-slate-500">Prototip — ders projesi (BMH-405)</p>
      </header>
      <div className="flex">
        <nav aria-label="Modüller" className="print:hidden w-64 shrink-0 border-r border-slate-200 bg-white p-3">
          <NavLink to="/" end className={menuSinifi}>
            Pano
          </NavLink>
          <hr className="my-2 border-slate-200" />
          <ul className="space-y-1">
            {MODULLER.map((m) => (
              <li key={m.yol}>
                <NavLink to={m.yol} className={menuSinifi}>
                  {m.baslik}
                </NavLink>
              </li>
            ))}
          </ul>
        </nav>
        <main className="min-w-0 flex-1 p-6">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
