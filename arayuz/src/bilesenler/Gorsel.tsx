// Görsel kimlik: fıstık logosu, modül simgeleri ve API durum göstergesi.
// Yalnızca görünüm; hiçbir iş kuralı ya da hesap yok (K32). Simgeler
// lucide-react'tan; hangi modülün hangi simgeyi kullandığı tek yerde (burada).

import { useEffect, useState } from 'react';
import {
  BookOpenText,
  Calculator,
  FileChartColumn,
  HandCoins,
  History,
  DatabaseBackup,
  UserCog,
  UserRound,
  LayoutDashboard,
  Microscope,
  Scale,
  ShieldCheck,
  Tags,
  Users,
  Wallet,
  Warehouse,
  type LucideIcon,
} from 'lucide-react';

/** Modül yolu → simge. Listede olmayan modül Pano simgesini alır. */
const IKONLAR: Record<string, LucideIcon> = {
  '/': LayoutDashboard,
  '/uretici': Users,
  '/kantar': Scale,
  '/kalite': Microscope,
  '/fiyat': Tags,
  '/avans-kesinti': HandCoins,
  '/odeme': Wallet,
  '/depo': Warehouse,
  '/rapor': FileChartColumn,
  '/kayit': BookOpenText,
  '/islem-gunlugu': History,
  '/kullanicilar': UserCog,
  '/yedekleme': DatabaseBackup,
  '/hesabim': UserRound,
};

export function ModulIkonu({ yol, className }: { yol: string; className?: string }) {
  const Ikon = IKONLAR[yol] ?? LayoutDashboard;
  return <Ikon className={className} aria-hidden strokeWidth={1.9} />;
}

/** Rol kodu (cekirdek Rol) → simge; yalnız görünüm. */
const ROL_IKONLARI: Record<string, LucideIcon> = {
  KANTAR_GOREVLISI: Scale,
  KALITE_KONTROLCU: Microscope,
  MUHASEBE: Calculator,
  DEPO_SORUMLUSU: Warehouse,
  YONETICI: ShieldCheck,
};

export function RolIkonu({ rol, className }: { rol: string; className?: string }) {
  const Ikon = ROL_IKONLARI[rol] ?? Users;
  return <Ikon className={className} aria-hidden strokeWidth={1.9} />;
}

/** Sayfa başlığının yanındaki simge kutusu (menüdekiyle aynı simge). */
export function SayfaIkonu({ yol }: { yol: string }) {
  return (
    <span className="mr-1 grid h-11 w-11 place-items-center rounded-2xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white shadow-md shadow-emerald-900/20 print:hidden">
      <ModulIkonu yol={yol} className="h-5 w-5" />
    </span>
  );
}

/**
 * Fıstık logosu: ağzı açık krem kabuk, içinde yeşil fıstık ve mürdüm zarı.
 * Boyut dışarıdan sınıfla verilir.
 */
export function FistikLogo({ className }: { className?: string }) {
  return (
    <svg viewBox="0 0 64 64" className={className} aria-hidden>
      <defs>
        <linearGradient id="kabuk" x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor="#fbf4e2" />
          <stop offset="1" stopColor="#d9c59b" />
        </linearGradient>
        <linearGradient id="ic" x1="0" y1="0" x2="0" y2="1">
          <stop offset="0" stopColor="#b9dc7a" />
          <stop offset="1" stopColor="#5f8f2f" />
        </linearGradient>
      </defs>
      <g transform="rotate(-24 32 32)">
        {/* arka kabuk */}
        <ellipse cx="32" cy="34" rx="18" ry="24" fill="#d9c59b" stroke="#a88d5c" strokeWidth="1.4" />
        {/* mürdüm zarlı yeşil iç, kabuğun ağzından görünür */}
        <ellipse cx="35" cy="28" rx="12.5" ry="18" fill="#9b3d63" />
        <ellipse cx="35.6" cy="27.5" rx="10.6" ry="16.2" fill="url(#ic)" />
        <path d="M31 16 C 29 22, 29 30, 31 36" stroke="#e7f3cf" strokeWidth="2" strokeLinecap="round" fill="none" opacity=".85" />
        {/* ön kabuk yarısı */}
        <path d="M30 10 C 13 15, 11 50, 30 58 C 41 62, 50 53, 50 42 C 39 44, 29 32, 30 10 Z" fill="url(#kabuk)" stroke="#a88d5c" strokeWidth="1.4" strokeLinejoin="round" />
        <path d="M20 26 C 18 34, 19 44, 25 51" stroke="#fffaf0" strokeWidth="1.6" strokeLinecap="round" fill="none" opacity=".7" />
      </g>
    </svg>
  );
}

type ApiDurumu = 'bekleniyor' | 'calisiyor' | 'ulasilamiyor';

/** API'nin ayakta olup olmadığını gösteren küçük rozet (`GET /api/durum`). */
export function ApiGostergesi({ koyu = false }: { koyu?: boolean }) {
  const [durum, setDurum] = useState<ApiDurumu>('bekleniyor');

  useEffect(() => {
    fetch('/api/durum')
      .then((yanit) => setDurum(yanit.ok ? 'calisiyor' : 'ulasilamiyor'))
      .catch(() => setDurum('ulasilamiyor'));
  }, []);

  const gorunum = {
    bekleniyor: ['bg-slate-300', 'API kontrol ediliyor…'],
    calisiyor: ['bg-emerald-400', 'API çalışıyor'],
    ulasilamiyor: ['bg-red-500', 'API’ye ulaşılamıyor — kökte "npm run gelistir" çalışıyor mu?'],
  } as const;
  const [renk, metin] = gorunum[durum];

  return (
    <p
      role="status"
      className={`inline-flex items-center gap-2 rounded-full px-3 py-1 text-xs font-medium ${
        koyu ? 'bg-white/10 text-emerald-50 ring-1 ring-white/15' : 'bg-white text-slate-700 ring-1 ring-slate-200'
      }`}
    >
      <span className="relative inline-flex h-2 w-2">
        {durum === 'calisiyor' && (
          <span className={`absolute inline-flex h-full w-full animate-ping rounded-full opacity-60 ${renk}`} />
        )}
        <span className={`relative inline-flex h-2 w-2 rounded-full ${renk}`} />
      </span>
      {metin}
    </p>
  );
}
