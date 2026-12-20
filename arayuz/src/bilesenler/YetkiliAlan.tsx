// Rolün yapamadığı işlemin formunu kilitli gösterir (K54). Form gizlenmez:
// kullanıcı orada ne yapılabileceğini ve kimin yapabileceğini görür.
// Karar API'nin yetki listesinden gelir (oturum.tsx); burada hesap yok.

import type { ReactNode } from 'react';
import { LockKeyhole } from 'lucide-react';
import { useOturum, type IslemKodu } from '../oturum';

/** İşlem yapılamıyorsa çocukları kilit katmanının arkasında gösterir. */
export function YetkiliAlan({ islem, children }: { islem: IslemKodu; children: ReactNode }) {
  const { yapabilir, yapabilenler, bilgi } = useOturum();
  if (yapabilir(islem)) {
    return <>{children}</>;
  }
  const islemAdi = bilgi?.islemler.find((i) => i.kod === islem)?.ad ?? islem;
  return (
    <div className="relative">
      <div aria-hidden="true" inert className="pointer-events-none select-none opacity-35 blur-[1.5px] grayscale">
        {children}
      </div>
      <div role="note" className="absolute inset-0 grid place-items-center p-4">
        <div className="max-w-sm rounded-2xl border border-kabuk bg-white/95 p-5 text-center shadow-xl backdrop-blur">
          <span className="mx-auto grid h-11 w-11 place-items-center rounded-full bg-murdum-500/10 text-murdum-600">
            <LockKeyhole className="h-5 w-5" />
          </span>
          <p className="mt-3 font-semibold text-emerald-950">{islemAdi}: yetkiniz yok</p>
          <p className="mt-1 text-sm text-slate-600">
            {bilgi?.kullanici?.rolAdi} olarak giriş yaptınız. Bu işlemi{' '}
            <strong>{yapabilenler(islem).join(', ') || 'hiçbir rol'}</strong> yapabilir.
          </p>
          <p className="mt-2 text-xs text-slate-500">Listeleri ve raporları görmeye devam edebilirsiniz.</p>
        </div>
      </div>
    </div>
  );
}

/** Tek düğme için: yetki yoksa düğme yerine küçük kilit notu. */
export function YetkiliDugme({ islem, children }: { islem: IslemKodu; children: ReactNode }) {
  const { yapabilir, yapabilenler } = useOturum();
  if (yapabilir(islem)) {
    return <>{children}</>;
  }
  return (
    <span title={`Bu işlemi ${yapabilenler(islem).join(', ')} yapabilir.`}
      className="inline-flex items-center gap-1 rounded-lg bg-slate-100 px-2 py-1 text-xs text-slate-500">
      <LockKeyhole className="h-3.5 w-3.5" /> Yetki yok
    </span>
  );
}
