// Kalite Sınıflandırması ekranı (Gİ-05, Gİ-07; K36): "Kalite Bekliyor"
// fişlerine sınıf, nem ve yabancı madde girişi; canlı kesin net; tamamlanan
// analizler; "Kurallar / Parametreler" paneli.
//
// Hiçbir sayı burada hesaplanmaz (K32): düşümler ve net, API'nin önizleme
// uç noktasından gelir. Sınıf listesi koda yazılı değil, parametreden okunur.

import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { useSearchParams } from 'react-router';
import { ApiHatasi, apiGet, apiPost } from '../api';
import { kgGoster, yuzdeGoster, zamanGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import type {
  IslemOzeti,
  KaliteAnalizi,
  KaliteIstegi,
  KaliteOnizlemesi,
  KaliteSinifi,
  KantarFisi,
  Uretici,
} from '../tipler';

type Hatalar = Partial<Record<'fisId' | 'kaliteSinifiKodu' | 'nemOrani' | 'yabanciMaddeOrani' | 'genel', string>>;

function hatayaCevir(err: unknown): Hatalar {
  if (err instanceof ApiHatasi && err.alan && ['fisId', 'kaliteSinifiKodu', 'nemOrani', 'yabanciMaddeOrani'].includes(err.alan)) {
    return { [err.alan]: err.message };
  }
  return { genel: err instanceof Error ? err.message : 'Bilinmeyen hata.' };
}

// ---------------------------------------------------------------- parametreler

/** Kurallar / Parametreler: sınıf listesi ve bu ekranı etkileyen VARSAYIM'lar. */
function ParametrePaneli({ siniflar }: { siniflar: KaliteSinifi[] }) {
  return (
    <section aria-label="Kurallar ve parametreler" className="space-y-3 rounded-lg border border-slate-200 bg-white p-4 text-sm">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <div>
        <h4 className="font-medium">Kalite sınıfları <Etiket tur="TASLAK" /></h4>
        <p className="text-xs text-slate-500">
          Liste koda yazılı değil; parametre kaydından okunuyor (K36). Gerçek sınıf listesi ve ölçütleri AÇIK (S6).
        </p>
        <table className="mt-2 w-full whitespace-nowrap [&_td]:px-2 [&_th]:px-2">
          <thead className="text-left text-slate-500">
            <tr><th>Kod</th><th>Ad</th><th>Fiyat çarpanı</th><th>Sınıfa özgü fire</th></tr>
          </thead>
          <tbody>
            {siniflar.map((s) => (
              <tr key={s.kod} className={`border-t border-slate-100 ${s.aktif ? '' : 'text-slate-400 line-through'}`}>
                <td className="py-1 font-mono text-xs">{s.kod}</td>
                <td>{s.ad}</td>
                <td><Etiket tur="ACIK" /></td>
                <td><Etiket tur="ACIK" /></td>
              </tr>
            ))}
          </tbody>
        </table>
        <p className="mt-1 text-xs text-slate-500">
          Çarpan ve fire hiçbir hesapta kullanılmıyor; sınıfın fiyata etkisi Fiyat modülünde belirlenecek (S6).
        </p>
      </div>
      <div>
        <h4 className="font-medium">Net ağırlık kuralları <Etiket tur="VARSAYIM" /></h4>
        <ul className="mt-1 list-disc space-y-0.5 pl-5">
          <li>Nem ve yabancı madde düşümü aynı tabandan, (brüt − dara) üzerinden; zincirleme değil (S4).</li>
          <li>Ölçülen oranın tamamı düşülür; "standart nem" eşiği yok (S4).</li>
          <li>Her düşüm grama yuvarlanır, yarım yukarı (S4, S5).</li>
          <li>Boş kabuk ve çürük yabancı maddeye dahil; ayrı düşüm yok (S17).</li>
          <li>Net 0 kg ya da altıysa analiz kaydedilmez.</li>
          <li>Bir teslimat tek sınıf alır; sınıflara bölme AÇIK (Gİ-08).</li>
        </ul>
      </div>
    </section>
  );
}

// ---------------------------------------------------------------- form

function AnalizFormu({
  fis,
  uretici,
  siniflar,
  kaydedildi,
}: {
  fis: KantarFisi;
  uretici: string;
  siniflar: KaliteSinifi[];
  kaydedildi: (a: KaliteAnalizi, o: IslemOzeti) => void;
}) {
  const bos: KaliteIstegi = { fisId: fis.id, kaliteSinifiKodu: '', nemOrani: '', yabanciMaddeOrani: '' };
  const [form, setForm] = useState<KaliteIstegi>(bos);
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [onizleme, setOnizleme] = useState<KaliteOnizlemesi | null>(null);
  const [onizlemeHatasi, setOnizlemeHatasi] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  // Oranların ikisi de girilince (300 ms sonra) API'den kesin neti iste.
  useEffect(() => {
    if (!form.nemOrani.trim() || !form.yabanciMaddeOrani.trim()) {
      setOnizleme(null);
      setOnizlemeHatasi({});
      return;
    }
    let gecerli = true;
    const z = setTimeout(() => {
      apiPost<KaliteOnizlemesi>('/api/kalite-analizleri/onizleme', form)
        .then((o) => gecerli && (setOnizleme(o), setOnizlemeHatasi({})))
        .catch((e: unknown) => gecerli && (setOnizleme(null), setOnizlemeHatasi(hatayaCevir(e))));
    }, 300);
    return () => {
      gecerli = false;
      clearTimeout(z);
    };
  }, [form]);

  function degistir<K extends keyof KaliteIstegi>(alan: K, deger: KaliteIstegi[K]) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setHatalar({});
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik: Hatalar = {};
    if (!form.kaliteSinifiKodu) eksik.kaliteSinifiKodu = 'Kalite sınıfı seçilmelidir.';
    if (!form.nemOrani.trim()) eksik.nemOrani = 'Nem oranı girilmelidir (yoksa 0).';
    if (!form.yabanciMaddeOrani.trim()) eksik.yabanciMaddeOrani = 'Yabancı madde oranı girilmelidir (yoksa 0).';
    if (Object.keys(eksik).length > 0) {
      setHatalar(eksik);
      return;
    }
    setGonderiliyor(true);
    try {
      const y = await apiPost<{ analiz: KaliteAnalizi; islem: IslemOzeti }>('/api/kalite-analizleri', form);
      kaydedildi(y.analiz, y.islem);
    } catch (err) {
      setHatalar(hatayaCevir(err));
    } finally {
      setGonderiliyor(false);
    }
  }

  const h = { ...onizlemeHatasi, ...hatalar };
  const satirlar: [string, string | undefined][] = [
    ['Tartım neti (brüt − dara)', onizleme?.tartimNeti ?? fis.tartimNeti],
    ['− Nem düşümü', onizleme?.nemDusumu],
    ['− Yabancı madde düşümü', onizleme?.yabanciMaddeDusumu],
  ];

  return (
    <form onSubmit={gonder} noValidate className="space-y-3 rounded-lg border border-slate-200 bg-white p-4">
      <h3 className="font-semibold">Fiş #{fis.id} — {uretici}</h3>
      <p className="text-xs text-slate-500">
        Tartım {zamanGoster(fis.tartimZamani)} · brüt {kgGoster(fis.brut)} · dara {kgGoster(fis.dara)}
      </p>

      <Alan etiket="Kalite sınıfı" zorunlu hata={h.kaliteSinifiKodu}
        ipucu="Liste Kurallar / Parametreler'den gelir (K36)">
        <select className={girdiSinifi(h.kaliteSinifiKodu)} value={form.kaliteSinifiKodu}
          onChange={(e) => degistir('kaliteSinifiKodu', e.target.value)}>
          <option value="">Seçin…</option>
          {siniflar.filter((s) => s.aktif).map((s) => (
            <option key={s.kod} value={s.kod}>{s.ad}</option>
          ))}
        </select>
      </Alan>

      <div className="grid grid-cols-2 gap-3">
        <Alan etiket="Nem (%)" zorunlu hata={h.nemOrani} ipucu="ör. 12,50">
          <input className={girdiSinifi(h.nemOrani)} value={form.nemOrani} inputMode="decimal"
            onChange={(e) => degistir('nemOrani', e.target.value)} />
        </Alan>
        <Alan etiket="Yabancı madde (%)" zorunlu hata={h.yabanciMaddeOrani}
          ipucu={<>Taş, dal, boş kabuk, çürük dahil <Etiket tur="VARSAYIM" /> (S17)</>}>
          <input className={girdiSinifi(h.yabanciMaddeOrani)} value={form.yabanciMaddeOrani} inputMode="decimal"
            onChange={(e) => degistir('yabanciMaddeOrani', e.target.value)} />
        </Alan>
      </div>

      <div className="rounded border border-slate-200 bg-slate-50 p-3 text-sm" aria-live="polite">
        <div className="mb-1 text-xs text-slate-500">Kesin net — API hesaplar (NetAgirlikHesaplayici)</div>
        <table className="w-full tabular-nums">
          <tbody>
            {satirlar.map(([ad, deger]) => (
              <tr key={ad}><td className="text-slate-600">{ad}</td><td className="text-right">{deger ? kgGoster(deger) : '—'}</td></tr>
            ))}
            <tr className="border-t border-slate-300 text-lg font-semibold">
              <td>Net</td><td className="text-right">{onizleme ? kgGoster(onizleme.net) : '—'}</td>
            </tr>
          </tbody>
        </table>
      </div>

      {h.fisId && <p role="alert" className="text-sm text-red-700">{h.fisId}</p>}
      {h.genel && <p role="alert" className="text-sm text-red-700">{h.genel}</p>}

      <button type="submit" disabled={gonderiliyor}
        className="rounded bg-emerald-700 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50">
        {gonderiliyor ? 'Kaydediliyor…' : 'Analizi kaydet'}
      </button>
      <p className="text-xs text-slate-500">
        Kaydedince fiş <strong>Kalite Belirlendi</strong> durumuna geçer; analiz bir kez girilir, düzeltme yok
        <Etiket tur="VARSAYIM" /> (S24).
      </p>
    </form>
  );
}

// ---------------------------------------------------------------- sayfa

export function KaliteSayfasi() {
  const [fisler, setFisler] = useState<KantarFisi[] | null>(null);
  const [analizler, setAnalizler] = useState<KaliteAnalizi[]>([]);
  const [siniflar, setSiniflar] = useState<KaliteSinifi[]>([]);
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [hata, setHata] = useState<string | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);
  const [params, setParams] = useSearchParams();

  useEffect(() => {
    Promise.all([
      apiGet<KantarFisi[]>('/api/kantar-fisleri'),
      apiGet<KaliteAnalizi[]>('/api/kalite-analizleri'),
      apiGet<KaliteSinifi[]>('/api/parametreler/kalite-siniflari'),
      apiGet<Uretici[]>('/api/ureticiler'),
    ])
      .then(([f, a, s, u]) => {
        setFisler(f);
        setAnalizler(a);
        setSiniflar(s);
        setUreticiler(u);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);
  const sinifAdi = useMemo(() => new Map(siniflar.map((s) => [s.kod, s.ad])), [siniflar]);
  const bekleyenler = (fisler ?? []).filter((f) => f.durum === 'KALITE_BEKLIYOR');
  const seciliId = params.get('fis') ? Number(params.get('fis')) : null;
  const secili = bekleyenler.find((f) => f.id === seciliId) ?? null;

  function kaydedildi(a: KaliteAnalizi, o: IslemOzeti) {
    setAnalizler((l) => [a, ...l]);
    // Durum API'de değişti; listeyi API'den yeniden al (durumu arayüz uydurmasın).
    apiGet<KantarFisi[]>('/api/kantar-fisleri').then(setFisler).catch(() => undefined);
    setParams({});
    setSonIslem(o);
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <h2 className="text-2xl font-semibold">Kalite Sınıflandırması</h2>
        <Etiket tur="TASLAK" />
      </div>
      <p className="text-sm text-slate-600">
        Kantarda tartılan fişler burada bekler. Sınıf, nem ve yabancı madde girilince kesin net hesaplanır.
      </p>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}
      {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_26rem]">
        <div className="space-y-4">
          <section aria-label="Kalite bekleyen fişler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Kalite bekleyen fişler ({bekleyenler.length})</h3>
            {!fisler && !hata && <p className="text-sm text-slate-500">Yükleniyor…</p>}
            {fisler && bekleyenler.length === 0 && <p className="text-sm text-slate-500">Bekleyen fiş yok.</p>}
            {bekleyenler.length > 0 && (
              <div className="overflow-x-auto">
                <table className="w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2">
                  <thead className="text-left text-slate-500">
                    <tr><th>Fiş</th><th>Tartım</th><th>Üretici</th><th className="text-right">Tartım neti</th><th /></tr>
                  </thead>
                  <tbody>
                    {bekleyenler.map((f) => (
                      <tr key={f.id} className={`border-t border-slate-100 ${f.id === seciliId ? 'bg-emerald-100' : ''}`}>
                        <td className="py-1.5">#{f.id}</td>
                        <td>{zamanGoster(f.tartimZamani)}</td>
                        <td>{ureticiAdi.get(f.ureticiId) ?? `#${f.ureticiId}`}</td>
                        <td className="text-right">{kgGoster(f.tartimNeti)}</td>
                        <td>
                          <button type="button" onClick={() => setParams({ fis: String(f.id) })}
                            className="text-emerald-700 hover:underline">Analiz gir</button>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

          <section aria-label="Tamamlanan analizler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Tamamlanan analizler ({analizler.length})</h3>
            <div className="overflow-x-auto">
              <table className="w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2">
                <thead className="text-left text-slate-500">
                  <tr>
                    <th>Fiş</th><th>Analiz</th><th>Sınıf</th><th className="text-right">Nem</th>
                    <th className="text-right">Y. madde</th><th className="text-right">Nem düş.</th>
                    <th className="text-right">Y.m. düş.</th><th className="text-right">Net</th>
                  </tr>
                </thead>
                <tbody>
                  {analizler.map((a) => (
                    <tr key={a.fisId} className="border-t border-slate-100">
                      <td className="py-1.5">#{a.fisId}</td>
                      <td>{zamanGoster(a.zaman)}</td>
                      <td>{sinifAdi.get(a.kaliteSinifiKodu) ?? a.kaliteSinifiKodu}</td>
                      <td className="text-right">{yuzdeGoster(a.nemOrani)}</td>
                      <td className="text-right">{yuzdeGoster(a.yabanciMaddeOrani)}</td>
                      <td className="text-right">{kgGoster(a.nemDusumu)}</td>
                      <td className="text-right">{kgGoster(a.yabanciMaddeDusumu)}</td>
                      <td className="text-right font-medium">{kgGoster(a.net)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <ParametrePaneli siniflar={siniflar} />
        </div>

        {secili ? (
          <AnalizFormu key={secili.id} fis={secili} siniflar={siniflar}
            uretici={ureticiAdi.get(secili.ureticiId) ?? `Üretici #${secili.ureticiId}`} kaydedildi={kaydedildi} />
        ) : (
          <p className="text-sm text-slate-500">Analiz girmek için bekleyen bir fiş seçin.</p>
        )}
      </div>
    </div>
  );
}
