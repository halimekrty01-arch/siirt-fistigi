// Her iç sayfanın üst kısmı tek biçimde: modül simgesi, grup adı (kenar
// çubuğundaki), başlık, etiketler ve kısa açıklama; altında ince çizgi.
// Yalnızca görünüm (K52).

import type { ReactNode } from 'react';
import { grupAdi } from '../moduller';
import { SayfaIkonu } from './Gorsel';

export function SayfaBasligi({ yol, baslik, ek, children }: { yol: string; baslik: string; ek?: ReactNode; children?: ReactNode }) {
  const grup = grupAdi(yol);
  return (
    <header className="flex items-start gap-4 border-b border-kabuk/80 pb-5">
      <SayfaIkonu yol={yol} />
      <div className="min-w-0 flex-1">
        <p className="text-[11px] font-semibold tracking-[0.14em] text-emerald-700/80 uppercase">{grup ?? 'Hesap'}</p>
        <div className="flex flex-wrap items-center gap-2">
          <h2 className="sayfa-basligi">{baslik}</h2>
          {ek}
        </div>
        {children && <p className="mt-1.5 max-w-3xl text-sm leading-relaxed text-slate-600">{children}</p>}
      </div>
    </header>
  );
}
