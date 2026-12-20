// Açılış sayfası (Dashboard): modüllere giriş kartları, etiketlerin anlamı ve
// API bağlantısının durumu. Burada hiçbir sayı hesaplanmaz (K32).

import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { MODULLER } from '../moduller';
import { EtiketAciklamasi } from '../bilesenler/Etiket';

type ApiDurumu = 'bekleniyor' | 'calisiyor' | 'ulasilamiyor';

function ApiGostergesi() {
  const [durum, setDurum] = useState<ApiDurumu>('bekleniyor');

  useEffect(() => {
    fetch('/api/durum')
      .then((yanit) => setDurum(yanit.ok ? 'calisiyor' : 'ulasilamiyor'))
      .catch(() => setDurum('ulasilamiyor'));
  }, []);

  const gorunum = {
    bekleniyor: ['bg-slate-300', 'API kontrol ediliyor…'],
    calisiyor: ['bg-emerald-500', 'API çalışıyor'],
    ulasilamiyor: ['bg-red-500', 'API’ye ulaşılamıyor — kökte "npm run gelistir" çalışıyor mu?'],
  } as const;
  const [renk, metin] = gorunum[durum];

  return (
    <p className="flex items-center gap-2 text-sm" role="status">
      <span className={`inline-block h-2.5 w-2.5 rounded-full ${renk}`} aria-hidden />
      {metin}
    </p>
  );
}

export function Pano() {
  return (
    <div className="space-y-6">
      <section className="flex flex-wrap items-start justify-between gap-4">
        <div>
          <h2 className="text-2xl font-semibold">Pano</h2>
          <p className="text-sm text-slate-600">
            Bir modül seçin. Ekranlardaki veriler kurgusal örnektir (TASLAK VERİ); her hesap API'den gelir.
          </p>
        </div>
        <ApiGostergesi />
      </section>

      <section aria-label="Ders teslimi" className="rounded-lg border border-emerald-200 bg-emerald-50 p-4">
        <h3 className="font-semibold text-emerald-900">Ders teslimi (BMH-405)</h3>
        <p className="mt-1 text-sm text-slate-700">
          Ara teslimin altı parçası, her birinin kanıtı ve haftalara göre ders konuları tek sayfada.
        </p>
        <div className="mt-3 flex flex-wrap gap-2 text-sm">
          {[
            ['ARA_TESLIM', 'Ara Teslim kontrol listesi'],
            ['KAPSAM_VE_SENARYOLAR', 'Kapsam diyagramı'],
            ['DURUM_VE_SOZLESMELER', 'Durum makinesi'],
            ['KARARLAR', 'Karar kayıtları (ADR)'],
            ['API_SOZLESMESI', 'API sözleşmesi + OpenAPI'],
            ['PROMPT_KAYDI', 'Prompt kaydı'],
          ].map(([belge, ad]) => (
            <Link key={belge} to={`/kayit?belge=${belge}`}
              className="rounded border border-emerald-300 bg-white px-3 py-1.5 text-emerald-800 hover:border-emerald-600">
              {ad}
            </Link>
          ))}
        </div>
      </section>

      <section aria-label="Modüller" className="grid gap-4 sm:grid-cols-2 xl:grid-cols-3">
        {MODULLER.map((m) => (
          <Link
            key={m.yol}
            to={m.yol}
            className="rounded-lg border border-slate-200 bg-white p-4 shadow-sm hover:border-emerald-600"
          >
            <h3 className="font-semibold text-emerald-800">{m.baslik}</h3>
            <p className="mt-1 text-sm text-slate-600">{m.aciklama}</p>
          </Link>
        ))}
      </section>

      <section className="rounded-lg border border-slate-200 bg-white p-4">
        <h3 className="mb-2 font-semibold">Etiketler ne anlama geliyor?</h3>
        <EtiketAciklamasi />
      </section>
    </div>
  );
}
