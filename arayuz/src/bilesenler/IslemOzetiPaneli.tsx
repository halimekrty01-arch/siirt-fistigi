// "Bu işlem ne yaptı?" paneli: API'nin döndürdüğü IslemOzeti'ni gösterir —
// hangi model, hangi kayıt, hangi alanlar yazıldı, hangi kurallar denetlendi.
// Arayüz burada hiçbir şey hesaplamaz; yalnızca API'nin söylediğini gösterir.

import type { IslemOzeti } from '../tipler';

const ISLEM_ADI: Record<string, string> = {
  EKLENDI: 'eklendi',
  GUNCELLENDI: 'güncellendi',
};

export function IslemOzetiPaneli({ ozet, kapat }: { ozet: IslemOzeti; kapat?: () => void }) {
  return (
    <section
      aria-label="İşlem özeti"
      className="rounded-2xl border border-emerald-300 bg-emerald-50 p-4 shadow-sm text-sm"
    >
      <div className="flex items-start justify-between gap-2">
        <h3 className="font-semibold text-emerald-900">
          Bu işlem ne yaptı? — <code>{ozet.model}</code> #{ozet.kayitId}{' '}
          {ISLEM_ADI[ozet.islem] ?? ozet.islem}
        </h3>
        {kapat && (
          <button type="button" onClick={kapat} className="text-emerald-800 hover:underline">
            Kapat
          </button>
        )}
      </div>
      <p className="text-xs text-emerald-800">
        {ozet.zaman.replace('T', ' ').slice(0, 19)}
        {ozet.yapan && <> · yapan: <strong>{ozet.yapan}</strong></>}
      </p>
      <div className="mt-2 grid gap-4 md:grid-cols-2">
        <div>
          <h4 className="font-medium">Yazılan alanlar</h4>
          <table className="mt-1 w-full">
            <tbody>
              {/* Aynı alan birden çok satırda olabilir (ör. Odeme.kesintiler); anahtar sıra numarasıyla. */}
              {ozet.alanlar.map((a, i) => (
                <tr key={`${i}-${a.alan}`} className="border-t border-emerald-200">
                  <td className="py-0.5 pr-2 font-mono text-xs">{a.alan}</td>
                  <td className="py-0.5">{a.deger}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
        <div>
          <h4 className="font-medium">Denetlenen kurallar (cekirdek)</h4>
          <ul className="mt-1 list-disc pl-5">
            {ozet.kurallar.map((k) => (
              <li key={k}>{k}</li>
            ))}
          </ul>
        </div>
      </div>
    </section>
  );
}
