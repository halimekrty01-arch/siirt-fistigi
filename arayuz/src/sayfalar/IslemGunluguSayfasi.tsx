// İşlem Günlüğü (K55): kayıt yapan her işlemin kalıcı izi — ne zaman, hangi
// model, hangi kayıt, kim yaptı; satıra tıklayınca yazılan alanlar ve
// denetlenen kurallar. Süzme API'de yapılır (`?yapan`, `?model`, `?enFazla`);
// burada hesap yok (K32).

import { Fragment, useEffect, useMemo, useState } from 'react';
import { ChevronDown, ChevronRight, RefreshCw } from 'lucide-react';
import { apiGet } from '../api';
import { zamanGoster } from '../bicim';
import { SayfaIkonu } from '../bilesenler/Gorsel';
import type { IslemOzeti, OturumKullanicisi } from '../tipler';

/** Model adlarının ekrandaki karşılığı; yalnız gösterim (bilinmeyen ad olduğu gibi). */
const MODEL_ADI: Record<string, string> = {
  Uretici: 'Üretici',
  KantarFisi: 'Kantar fişi',
  KaliteAnalizi: 'Kalite analizi',
  GunlukFiyat: 'Günlük fiyat',
  FisFiyati: 'Fiş fiyatı',
  Avans: 'Avans',
  KesintiParametresi: 'Kesinti oranı',
  Odeme: 'Ödeme',
  Kullanici: 'Kullanıcı',
};

const ISLEM_RENGI: Record<string, string> = {
  EKLENDI: 'bg-emerald-100 text-emerald-900',
  GUNCELLENDI: 'bg-sky-100 text-sky-900',
  PAROLA_DEGISTI: 'bg-amber-100 text-amber-900',
  PAROLA_SIFIRLANDI: 'bg-amber-100 text-amber-900',
};

const SINIRLAR = [50, 200, 500, 2000];

export function IslemGunluguSayfasi() {
  const [yapan, setYapan] = useState('');
  const [model, setModel] = useState('');
  const [sinir, setSinir] = useState(200);
  const [liste, setListe] = useState<IslemOzeti[] | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [acik, setAcik] = useState<number | null>(null);
  const [kisiler, setKisiler] = useState<string[]>([]);
  const [yenileme, setYenileme] = useState(0);

  useEffect(() => {
    // Kişi süzgeci için adlar: kullanıcı listesi yalnız Yönetici'ye açık; yoksa günlükteki adlar yeter.
    apiGet<OturumKullanicisi[]>('/api/kullanicilar')
      .then((k) => setKisiler(k.map((x) => x.kullaniciAdi)))
      .catch(() => setKisiler([]));
  }, []);

  useEffect(() => {
    const p = new URLSearchParams({ enFazla: String(sinir) });
    if (yapan) p.set('yapan', yapan);
    if (model) p.set('model', model);
    setHata(null);
    apiGet<IslemOzeti[]>(`/api/islemler?${p.toString()}`)
      .then((l) => { setListe(l); setAcik(null); })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, [yapan, model, sinir, yenileme]);

  const yapanlar = useMemo(() => {
    const adlar = new Set(kisiler);
    liste?.forEach((g) => g.yapan && adlar.add(g.yapan));
    if (yapan) adlar.add(yapan);
    return [...adlar].sort();
  }, [kisiler, liste, yapan]);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <SayfaIkonu yol="/islem-gunlugu" />
        <h2 className="sayfa-basligi">İşlem Günlüğü</h2>
      </div>
      <p className="text-sm text-slate-600">
        Kayıt yapan her işlem burada kalıcı olarak durur: ne zaman, hangi kayıt, kim yaptı, hangi alanlar yazıldı ve
        hangi kurallar denetlendi. Kayıtlar değiştirilemez, silinemez. Ayrıntı için satıra tıklayın.
      </p>

      <section aria-label="Süzgeç" className="kart flex flex-wrap items-end gap-3 p-4 text-sm">
        <label className="flex flex-col gap-1">
          <span className="font-medium">Kim yaptı</span>
          <select value={yapan} onChange={(e) => setYapan(e.target.value)} className="rounded-lg border border-slate-300 px-2 py-1.5">
            <option value="">Herkes</option>
            {yapanlar.map((a) => <option key={a} value={a}>{a}</option>)}
          </select>
        </label>
        <label className="flex flex-col gap-1">
          <span className="font-medium">Kayıt türü</span>
          <select value={model} onChange={(e) => setModel(e.target.value)} className="rounded-lg border border-slate-300 px-2 py-1.5">
            <option value="">Hepsi</option>
            {Object.entries(MODEL_ADI).map(([k, ad]) => <option key={k} value={k}>{ad}</option>)}
          </select>
        </label>
        <label className="flex flex-col gap-1">
          <span className="font-medium">En çok</span>
          <select value={sinir} onChange={(e) => setSinir(Number(e.target.value))} className="rounded-lg border border-slate-300 px-2 py-1.5">
            {SINIRLAR.map((s) => <option key={s} value={s}>{s} satır</option>)}
          </select>
        </label>
        <button type="button" onClick={() => setYenileme((n) => n + 1)}
          className="ml-auto inline-flex items-center gap-1.5 rounded-lg border border-slate-300 px-3 py-1.5 hover:bg-slate-100">
          <RefreshCw className="h-4 w-4" /> Yenile
        </button>
      </section>

      {hata && <p role="alert" className="text-sm text-red-700">Günlük alınamadı: {hata}</p>}

      <section aria-label="İşlemler" className="kart overflow-x-auto p-0">
        {liste === null ? (
          <p className="p-4 text-sm text-slate-500">Yükleniyor…</p>
        ) : liste.length === 0 ? (
          <p className="p-4 text-sm text-slate-500">Bu süzgece uyan işlem yok. (Açılışta yüklenen TASLAK örnek veriler günlüğe yazılmaz; bir kayıt yapınca burada görünür.)</p>
        ) : (
          <table className="w-full text-sm [&_td]:px-3 [&_td]:py-2 [&_th]:px-3 [&_th]:py-2">
            <thead className="bg-emerald-50/70 text-left text-xs tracking-wide text-slate-600 uppercase">
              <tr><th className="w-8" /><th>Zaman</th><th>Kayıt</th><th>İşlem</th><th>Kim</th><th className="hidden md:table-cell">Özet</th></tr>
            </thead>
            <tbody>
              {liste.map((g, i) => (
                <Fragment key={`${g.zaman}-${g.model}-${g.kayitId}-${i}`}>
                  <tr onClick={() => setAcik(acik === i ? null : i)}
                    className={`cursor-pointer border-t border-slate-100 hover:bg-emerald-50/40 ${acik === i ? 'bg-emerald-50/60' : ''}`}>
                    <td className="text-slate-400">{acik === i ? <ChevronDown className="h-4 w-4" /> : <ChevronRight className="h-4 w-4" />}</td>
                    <td className="whitespace-nowrap tabular-nums">{zamanGoster(g.zaman)}</td>
                    <td className="whitespace-nowrap">
                      {MODEL_ADI[g.model] ?? g.model}
                      {g.kayitId > 0 && <span className="text-slate-500"> #{g.kayitId}</span>}
                    </td>
                    <td><span className={`rounded-full px-2 py-0.5 text-xs font-medium ${ISLEM_RENGI[g.islem] ?? 'bg-slate-100 text-slate-700'}`}>{g.islem}</span></td>
                    <td>{g.yapan ? <code className="text-emerald-800">{g.yapan}</code> : <span className="text-xs text-slate-400">oturumsuz</span>}</td>
                    <td className="hidden max-w-md truncate text-slate-600 md:table-cell">
                      {g.alanlar.slice(0, 3).map((a) => `${a.alan}: ${a.deger}`).join(' · ')}
                    </td>
                  </tr>
                  {acik === i && (
                    <tr className="bg-emerald-50/40">
                      <td />
                      <td colSpan={5}>
                        <div className="grid gap-4 py-1 md:grid-cols-2">
                          <div>
                            <h4 className="mb-1 text-xs font-semibold tracking-wide text-slate-600 uppercase">Yazılan alanlar</h4>
                            <table className="w-full"><tbody>
                              {g.alanlar.map((a, j) => (
                                <tr key={`${j}-${a.alan}`} className="border-t border-emerald-100">
                                  <td className="!px-0 !py-0.5 pr-2 font-mono text-xs">{a.alan}</td><td className="!py-0.5">{a.deger}</td>
                                </tr>
                              ))}
                            </tbody></table>
                          </div>
                          <div>
                            <h4 className="mb-1 text-xs font-semibold tracking-wide text-slate-600 uppercase">Denetlenen kurallar</h4>
                            <ul className="list-disc pl-5">{g.kurallar.map((k) => <li key={k}>{k}</li>)}</ul>
                          </div>
                        </div>
                      </td>
                    </tr>
                  )}
                </Fragment>
              ))}
            </tbody>
          </table>
        )}
      </section>
      {liste && liste.length === sinir && (
        <p className="text-xs text-slate-500">İlk {sinir} satır gösteriliyor; daha eskiler için "En çok" değerini artırın ya da süzgeç kullanın.</p>
      )}
    </div>
  );
}
