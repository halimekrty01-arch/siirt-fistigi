// Henüz içeriği yazılmamış modüllerin ortak yer tutucusu. Ne zaman ve nasıl
// dolacağını açıkça söyler; boş bir tabloyla "çalışıyor" izlenimi vermez.

import { Link } from 'react-router';
import type { Modul } from '../moduller';

export function ModulSayfasi({ modul }: { modul: Modul }) {
  return (
    <div className="space-y-4">
      <h2 className="text-2xl font-semibold">{modul.baslik}</h2>
      <p className="text-slate-600">{modul.aciklama}</p>
      <div className="rounded-lg border border-dashed border-slate-300 bg-white p-6 text-sm text-slate-600">
        <p>Bu ekran henüz boş. Örnek veriler bir sonraki adımlarda (R3) eklenecek.</p>
        <p className="mt-2">
          Bu modülü etkileyen gereksinimler ve açık sorular{' '}
          <Link to="/kayit" className="text-emerald-700 underline">
            Gereksinim ve Belirsizlik Kaydı
          </Link>{' '}
          sekmesinde gösterilecek (R4).
        </p>
      </div>
    </div>
  );
}
