// Fişin beş adımlı durum akışı (K35, K36).
// "Kalite Belirlendi" kullanıcı isteğindeki akışta yoktu — VARSAYIM (S24). Hangi adımın ne zaman geçildiği
// fişin durum geçmişinden okunur; henüz yazılmamış adımlar AÇIK rozetli.

import { Etiket } from './Etiket';
import { zamanGoster } from '../bicim';
import type { FisDurumu, KantarFisi } from '../tipler';

export const DURUM_ADI: Record<FisDurumu, string> = {
  TARTILDI: 'Tartıldı',
  KALITE_BEKLIYOR: 'Kalite Bekliyor',
  KALITE_BELIRLENDI: 'Kalite Belirlendi',
  FIYATLANDI: 'Fiyatlandı',
  ODEMEYE_HAZIR: 'Ödemeye Hazır',
};

const SIRA: FisDurumu[] = ['TARTILDI', 'KALITE_BEKLIYOR', 'KALITE_BELIRLENDI', 'FIYATLANDI', 'ODEMEYE_HAZIR'];

/** Henüz yazılmamış modüllere bağlı adımlar. */
const ACIK: Partial<Record<FisDurumu, string>> = {
  FIYATLANDI: 'Fiyat modülü',
  ODEMEYE_HAZIR: 'Ödeme modülü',
};

export function DurumRozeti({ durum }: { durum: FisDurumu }) {
  const renk =
    durum === 'KALITE_BEKLIYOR' ? 'bg-amber-100 text-amber-900' : 'bg-emerald-100 text-emerald-900';
  return <span className={`rounded px-1.5 py-0.5 text-xs font-medium ${renk}`}>{DURUM_ADI[durum]}</span>;
}

export function FisDurumAkisi({ fis }: { fis: KantarFisi }) {
  return (
    <ol className="flex flex-wrap items-start gap-2 text-sm" aria-label="Durum akışı">
      {SIRA.map((d, i) => {
        const kayit = fis.durumGecmisi.find((k) => k.durum === d);
        const simdiki = fis.durum === d;
        return (
          <li key={d} className="flex items-start gap-2">
            {i > 0 && <span className="pt-2 text-slate-400" aria-hidden>→</span>}
            <div
              className={`rounded border px-3 py-1.5 ${
                simdiki
                  ? 'border-amber-400 bg-amber-50'
                  : kayit
                    ? 'border-emerald-300 bg-emerald-50'
                    : 'border-dashed border-slate-300 bg-white text-slate-500'
              }`}
              aria-current={simdiki ? 'step' : undefined}
            >
              <div className="font-medium">{DURUM_ADI[d]}</div>
              <div className="text-xs">
                {kayit ? zamanGoster(kayit.zaman) : ACIK[d] ? <><Etiket tur="ACIK" /> {ACIK[d]}</> : 'bekliyor'}
              </div>
            </div>
          </li>
        );
      })}
    </ol>
  );
}
