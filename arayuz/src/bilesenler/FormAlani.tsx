// Formların ortak alan görünümü: etiket, zorunluluk yıldızı, ipucu ve hata
// mesajı. Hata, API'nin döndürdüğü `alan` adına göre ilgili kutunun altında
// gösterilir (K33). Üretici ve Kantar formları kullanır.

import type { ReactNode } from 'react';

export function Alan({
  etiket,
  hata,
  zorunlu,
  ipucu,
  children,
}: {
  etiket: string;
  hata?: string;
  zorunlu?: boolean;
  ipucu?: ReactNode;
  children: ReactNode;
}) {
  return (
    <label className="block text-sm">
      <span className="font-medium">
        {etiket}
        {zorunlu && <span className="text-red-600"> *</span>}
      </span>
      {children}
      {ipucu && !hata && <span className="mt-0.5 block text-xs text-slate-500">{ipucu}</span>}
      {hata && (
        <span role="alert" className="mt-0.5 block text-xs text-red-700">
          {hata}
        </span>
      )}
    </label>
  );
}

export function girdiSinifi(hata?: string) {
  return `mt-1 w-full rounded-lg border px-2.5 py-1.5 ${
    hata ? 'border-red-500 bg-red-50' : 'border-slate-300'
  }`;
}
