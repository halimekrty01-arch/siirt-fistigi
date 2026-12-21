// Olmayan bir adres (ör. elle yazılmış ya da eski bir bağlantı): ne olduğunu
// söyler ve Pano'ya ya da menüdeki modüllere yönlendirir.

import { Link, useLocation } from 'react-router';
import { ArrowLeft, MapPinOff } from 'lucide-react';

export function SayfaBulunamadi() {
  const { pathname } = useLocation();
  return (
    <div className="kart mx-auto max-w-lg p-8 text-center">
      <span className="mx-auto grid h-14 w-14 place-items-center rounded-2xl bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100">
        <MapPinOff className="h-7 w-7" />
      </span>
      <h2 className="mt-4 text-xl font-bold text-emerald-950">Sayfa bulunamadı</h2>
      <p className="mt-2 text-sm text-slate-600">
        <code className="rounded bg-krem px-1.5 py-0.5">{pathname}</code> adresinde bir sayfa yok. Adres yanlış yazılmış ya
        da bağlantı eski olabilir; soldaki menüden istediğiniz modülü seçebilirsiniz.
      </p>
      <Link to="/" className="dugme-ana mt-6">
        <ArrowLeft className="h-4 w-4" /> Pano'ya dön
      </Link>
    </div>
  );
}
