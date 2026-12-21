// Kantar Tartımı ekranı (Gİ-04, Gİ-06, Gİ-22; K35): tartım formu, fiş listesi,
// seçili fişin durum akışı. "Otomatik net" arayüzde HESAPLANMAZ (K32): brüt ve
// dara yazıldıkça API'nin önizleme uç noktası çağrılır, kaydetmeden tartım
// netini döner. Kurallar (brüt > 0, dara < brüt …) yalnızca cekirdek'te.

import { SayfaBasligi } from '../bilesenler/SayfaBasligi';
import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link, useSearchParams } from 'react-router';
import { ApiHatasi, apiGet, apiPost } from '../api';
import { kgGoster, tarihGoster, tlGoster, tlKgGoster, yuzdeGoster, zamanGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { DURUM_ADI, DurumRozeti, FisDurumAkisi } from '../bilesenler/FisDurumAkisi';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import type { DepoGirisi, FisDurumu, FisFiyati, IslemOzeti, KaliteAnalizi, KantarFisi, KantarIstegi, KantarOnizlemesi, Uretici } from '../tipler';
import { YetkiliAlan } from '../bilesenler/YetkiliAlan';

const BOS_FORM: KantarIstegi = { ureticiId: null, brut: '', dara: '', plakaVeyaPartiNo: '' };

type Hatalar = Partial<Record<'ureticiId' | 'brut' | 'dara' | 'plakaVeyaPartiNo' | 'genel', string>>;

function hatayaCevir(err: unknown): Hatalar {
  if (err instanceof ApiHatasi && err.alan && ['ureticiId', 'brut', 'dara', 'plakaVeyaPartiNo'].includes(err.alan)) {
    return { [err.alan]: err.message };
  }
  return { genel: err instanceof Error ? err.message : 'Bilinmeyen hata.' };
}

/** "Aynı gün birden fazla tartım" bilgi notu — VARSAYIM S15, müşteri onayına tabi. */
function AyniGunNotu({ sayi }: { sayi: number }) {
  if (sayi === 0) return null;
  return (
    <div role="note" className="rounded border border-amber-300 bg-amber-50 p-3 text-sm text-amber-900">
      <p className="font-medium">Bu üreticinin bugün {sayi} tartımı daha var.</p>
      <p className="mt-1">
        Bu tartım da <strong>ayrı bir fiş</strong> olarak kaydedilir; aynı günün tartımları birleştirilmez.{' '}
        <Etiket tur="VARSAYIM" /> Bu kural müşteri onayına tabidir (S15): tek fişte birleştirme ya da her yük için
        ayrı kalite analizi istenebilir.
      </p>
    </div>
  );
}

/** Seçili fişin kalite analizi (varsa), API'den. */
function KaliteKutusu({ fis }: { fis: KantarFisi }) {
  const [analiz, setAnaliz] = useState<KaliteAnalizi | null | undefined>(undefined);

  useEffect(() => {
    setAnaliz(undefined);
    apiGet<KaliteAnalizi[]>(`/api/kalite-analizleri?fisId=${fis.id}`)
      .then((l) => setAnaliz(l[0] ?? null))
      .catch(() => setAnaliz(null));
  }, [fis.id]);

  if (analiz === undefined) return <p className="text-sm text-slate-500">Kalite analizi yükleniyor…</p>;
  if (analiz === null) {
    return (
      <p className="text-sm">
        Kalite analizi henüz girilmedi.{' '}
        {fis.durum === 'KALITE_BEKLIYOR' && (
          <Link to={`/kalite?fis=${fis.id}`} className="text-emerald-700 underline">Analiz gir</Link>
        )}
      </p>
    );
  }
  return (
    <dl className="grid grid-cols-[11rem_1fr] gap-y-0.5 text-sm tabular-nums">
      <dt className="text-slate-500">Kalite sınıfı</dt><dd className="font-mono text-xs">{analiz.kaliteSinifiKodu}</dd>
      <dt className="text-slate-500">Nem / yabancı madde</dt>
      <dd>{yuzdeGoster(analiz.nemOrani)} / {yuzdeGoster(analiz.yabanciMaddeOrani)}</dd>
      <dt className="text-slate-500">Tartım neti</dt><dd>{kgGoster(fis.tartimNeti)}</dd>
      <dt className="text-slate-500">− Nem düşümü</dt><dd>{kgGoster(analiz.nemDusumu)}</dd>
      <dt className="text-slate-500">− Yabancı madde düşümü</dt><dd>{kgGoster(analiz.yabanciMaddeDusumu)}</dd>
      <dt className="font-medium">Kesin net</dt><dd className="font-semibold">{kgGoster(analiz.net)}</dd>
    </dl>
  );
}

/** Seçili fişin fiyatı ve tutarı (varsa), API'den. */
/** Fişin depo girişi (K40): kalite analiziyle oluşur, kesin net ve sınıfla. */
function DepoKutusu({ fis }: { fis: KantarFisi }) {
  const [giris, setGiris] = useState<DepoGirisi | null | undefined>(undefined);

  useEffect(() => {
    setGiris(undefined);
    apiGet<DepoGirisi[]>(`/api/depo/girisler?fisId=${fis.id}`)
      .then((l) => setGiris(l[0] ?? null))
      .catch(() => setGiris(null));
  }, [fis.id, fis.durum]);

  if (giris === undefined) return null;
  if (giris === null) return <p className="text-sm text-slate-600">Depoya henüz girmedi (kalite analizi bekleniyor).</p>;
  return (
    <p className="text-sm">
      Depoya giriş: <span className="font-medium tabular-nums">{kgGoster(giris.miktar)}</span> ({giris.kaliteSinifiKodu},{' '}
      {tarihGoster(giris.tarih)}) · <Link to="/depo" className="text-emerald-700 hover:underline">Depo stoku</Link>
    </p>
  );
}

function FiyatKutusu({ fis }: { fis: KantarFisi }) {
  const [fiyat, setFiyat] = useState<FisFiyati | null | undefined>(undefined);

  useEffect(() => {
    setFiyat(undefined);
    apiGet<FisFiyati[]>(`/api/fis-fiyatlari?fisId=${fis.id}`)
      .then((l) => setFiyat(l[0] ?? null))
      .catch(() => setFiyat(null));
  }, [fis.id]);

  if (fiyat === undefined) return null;
  if (fiyat === null) {
    return (
      <p className="text-sm">
        Henüz fiyatlandırılmadı.{' '}
        {fis.durum === 'KALITE_BELIRLENDI' && (
          <Link to="/fiyat" className="text-emerald-700 underline">Fiyatlandır</Link>
        )}
      </p>
    );
  }
  return (
    <dl className="grid grid-cols-[11rem_1fr] gap-y-0.5 text-sm tabular-nums">
      <dt className="text-slate-500">Fiyat günü</dt><dd>{tarihGoster(fiyat.fiyatTarihi)}</dd>
      <dt className="text-slate-500">Birim fiyat</dt><dd>{tlKgGoster(fiyat.birimFiyat)}</dd>
      <dt className="font-medium">Fiş tutarı</dt><dd className="font-semibold">{tlGoster(fiyat.tutar)}</dd>
    </dl>
  );
}

// ---------------------------------------------------------------- form

function TartimFormu({
  ureticiler,
  kaydedildi,
}: {
  ureticiler: Uretici[];
  kaydedildi: (f: KantarFisi, o: IslemOzeti) => void;
}) {
  const [form, setForm] = useState<KantarIstegi>(BOS_FORM);
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [onizleme, setOnizleme] = useState<KantarOnizlemesi | null>(null);
  const [onizlemeHatasi, setOnizlemeHatasi] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  // Yazma durunca (300 ms) API'den önizleme iste; eski yanıt yenisini ezmesin.
  useEffect(() => {
    if (form.ureticiId === null && !form.brut.trim() && !form.dara.trim()) {
      setOnizleme(null);
      setOnizlemeHatasi({});
      return;
    }
    let gecerli = true;
    const zamanlayici = setTimeout(() => {
      apiPost<KantarOnizlemesi>('/api/kantar-fisleri/onizleme', {
        ...form,
        // Biri boşken diğerini denetlemeyelim: ikisi de dolunca hesap istenir.
        brut: form.brut.trim() && form.dara.trim() ? form.brut : '',
        dara: form.brut.trim() && form.dara.trim() ? form.dara : '',
      })
        .then((o) => {
          if (gecerli) {
            setOnizleme(o);
            setOnizlemeHatasi({});
          }
        })
        .catch((e: unknown) => {
          if (gecerli) {
            setOnizleme(null);
            setOnizlemeHatasi(hatayaCevir(e));
          }
        });
    }, 300);
    return () => {
      gecerli = false;
      clearTimeout(zamanlayici);
    };
  }, [form]);

  function degistir<K extends keyof KantarIstegi>(alan: K, deger: KantarIstegi[K]) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setHatalar({});
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik: Hatalar = {};
    if (form.ureticiId === null) eksik.ureticiId = 'Üretici seçilmelidir.';
    if (!form.brut.trim()) eksik.brut = 'Brüt girilmelidir.';
    if (!form.dara.trim()) eksik.dara = 'Dara girilmelidir (dara yoksa 0).';
    if (Object.keys(eksik).length > 0) {
      setHatalar(eksik);
      return;
    }
    setGonderiliyor(true);
    try {
      const y = await apiPost<{ fis: KantarFisi; islem: IslemOzeti }>('/api/kantar-fisleri', form);
      setForm({ ...BOS_FORM, ureticiId: form.ureticiId });
      kaydedildi(y.fis, y.islem);
    } catch (err) {
      setHatalar(hatayaCevir(err));
    } finally {
      setGonderiliyor(false);
    }
  }

  const h = { ...onizlemeHatasi, ...hatalar };

  return (
    <form onSubmit={gonder} noValidate className="space-y-3 kart p-4">
      <h3 className="font-semibold">Yeni tartım</h3>

      <Alan etiket="Üretici" zorunlu hata={h.ureticiId}>
        <select className={girdiSinifi(h.ureticiId)} value={form.ureticiId ?? ''}
          onChange={(e) => degistir('ureticiId', e.target.value ? Number(e.target.value) : null)}>
          <option value="">Seçin…</option>
          {ureticiler.map((u) => (
            <option key={u.id} value={u.id}>#{u.id} {u.adSoyad}{u.koyBolge ? ` — ${u.koyBolge}` : ''}</option>
          ))}
        </select>
      </Alan>

      <AyniGunNotu sayi={onizleme?.bugunkuTartimSayisi ?? 0} />

      <Alan etiket="Araç plakası / parti no" hata={h.plakaVeyaPartiNo}
        ipucu={<>İsteğe bağlı, serbest metin <Etiket tur="VARSAYIM" /> (S25)</>}>
        <input className={girdiSinifi(h.plakaVeyaPartiNo)} value={form.plakaVeyaPartiNo}
          onChange={(e) => degistir('plakaVeyaPartiNo', e.target.value)} />
      </Alan>

      <div className="grid grid-cols-2 gap-3">
        <Alan etiket="Brüt (kg)" zorunlu hata={h.brut} ipucu="ör. 1250,500">
          <input className={girdiSinifi(h.brut)} value={form.brut} inputMode="decimal"
            onChange={(e) => degistir('brut', e.target.value)} />
        </Alan>
        <Alan etiket="Dara (kg)" zorunlu hata={h.dara} ipucu="Çuval/kap toplamı">
          <input className={girdiSinifi(h.dara)} value={form.dara} inputMode="decimal"
            onChange={(e) => degistir('dara', e.target.value)} />
        </Alan>
      </div>

      <div className="rounded-xl border border-slate-200 bg-slate-50 p-3" aria-live="polite">
        <div className="text-xs text-slate-500">Tartım neti (brüt − dara) — API hesaplar</div>
        <div className="text-xl font-semibold tabular-nums">
          {onizleme?.tartimNeti ? kgGoster(onizleme.tartimNeti) : '—'}
        </div>
        <p className="mt-1 text-xs text-slate-600">
          Kesin net, nem ve yabancı madde girildikten sonra Kalite adımında hesaplanır (K35).
        </p>
      </div>

      <p className="text-xs text-slate-500">
        Tartım zamanı kayıt anında sunucu saatinden alınır, elle girilmez <Etiket tur="VARSAYIM" /> (S16).
      </p>

      {h.genel && <p role="alert" className="text-sm text-red-700">{h.genel}</p>}

      <button type="submit" disabled={gonderiliyor}
        className="dugme-ana">
        {gonderiliyor ? 'Kaydediliyor…' : 'Tartımı kaydet'}
      </button>
    </form>
  );
}

// ---------------------------------------------------------------- sayfa

export function KantarSayfasi() {
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [fisler, setFisler] = useState<KantarFisi[] | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [ureticiFiltresi, setUreticiFiltresi] = useState('');
  const [durumFiltresi, setDurumFiltresi] = useState<FisDurumu | ''>('');
  const [params, setParams] = useSearchParams();
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);

  const seciliId = params.get('fis') ? Number(params.get('fis')) : null;

  useEffect(() => {
    Promise.all([apiGet<Uretici[]>('/api/ureticiler'), apiGet<KantarFisi[]>('/api/kantar-fisleri')])
      .then(([u, f]) => {
        setUreticiler(u);
        setFisler(f);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);

  const gorunen = (fisler ?? []).filter(
    (f) =>
      (ureticiFiltresi === '' || f.ureticiId === Number(ureticiFiltresi)) &&
      (durumFiltresi === '' || f.durum === durumFiltresi),
  );
  const secili = fisler?.find((f) => f.id === seciliId) ?? null;

  function sec(id: number) {
    setParams({ fis: String(id) });
  }

  function kaydedildi(f: KantarFisi, o: IslemOzeti) {
    setFisler((l) => [f, ...(l ?? [])]);
    sec(f.id);
    setSonIslem(o);
  }

  return (
    <div className="space-y-4">
      <SayfaBasligi yol="/kantar" baslik="Kantar Tartımı" ek={<Etiket tur="TASLAK" />}>
        Kantarda yalnızca brüt ve dara alınır; fiş <strong>Kalite Bekliyor</strong> durumunda kaydedilir. İlk yedi fiş
        kurgusal örnek veridir.
      </SayfaBasligi>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-4">
          <section aria-label="Fiş listesi" className="kart p-4">
            <div className="mb-3 flex flex-wrap gap-2">
              <select value={ureticiFiltresi} onChange={(e) => setUreticiFiltresi(e.target.value)}
                aria-label="Üretici filtresi" className="rounded-lg border border-slate-300 px-2 py-1.5 text-sm">
                <option value="">Tüm üreticiler</option>
                {ureticiler.map((u) => <option key={u.id} value={u.id}>{u.adSoyad}</option>)}
              </select>
              <select value={durumFiltresi} onChange={(e) => setDurumFiltresi(e.target.value as FisDurumu | '')}
                aria-label="Durum filtresi" className="rounded-lg border border-slate-300 px-2 py-1.5 text-sm">
                <option value="">Tüm durumlar</option>
                {(Object.keys(DURUM_ADI) as FisDurumu[]).map((d) => <option key={d} value={d}>{DURUM_ADI[d]}</option>)}
              </select>
            </div>

            {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}
            {!fisler && !hata && <p className="text-sm text-slate-500">Yükleniyor…</p>}
            {fisler && (
              <div className="overflow-x-auto">
              <table className="w-full whitespace-nowrap text-sm [&_td]:px-2 [&_th]:px-2">
                <thead className="text-left text-slate-500">
                  <tr>
                    <th className="py-1">Fiş</th>
                    <th>Zaman</th>
                    <th>Üretici / plaka</th>
                    <th className="text-right">Brüt</th>
                    <th className="hidden text-right 2xl:table-cell">Dara</th>
                    <th className="text-right">Tartım neti</th>
                    <th className="pl-3">Durum</th>
                  </tr>
                </thead>
                <tbody className="tabular-nums">
                  {gorunen.map((f) => (
                    <tr key={f.id} onClick={() => sec(f.id)}
                      className={`cursor-pointer border-t border-slate-100 hover:bg-emerald-50 ${
                        f.id === seciliId ? 'bg-emerald-100' : ''}`}>
                      <td className="py-1.5">
                        <button type="button" className="hover:underline" onClick={() => sec(f.id)}>#{f.id}</button>
                      </td>
                      <td>{zamanGoster(f.tartimZamani)}</td>
                      <td className="max-w-[12rem] py-1.5">
                        <span className="block truncate" title={ureticiAdi.get(f.ureticiId)}>{ureticiAdi.get(f.ureticiId) ?? `#${f.ureticiId}`}</span>
                        <span className="block text-xs text-slate-500">{f.plakaVeyaPartiNo ?? 'plaka yok'}</span>
                      </td>
                      <td className="text-right">{kgGoster(f.brut)}</td>
                      <td className="hidden text-right 2xl:table-cell">{kgGoster(f.dara)}</td>
                      <td className="text-right font-medium">{kgGoster(f.tartimNeti)}</td>
                      <td className="pl-3"><DurumRozeti durum={f.durum} /></td>
                    </tr>
                  ))}
                  {gorunen.length === 0 && (
                    <tr><td colSpan={7} className="py-3 text-center text-slate-500">Eşleşen fiş yok.</td></tr>
                  )}
                </tbody>
              </table>
              </div>
            )}
          </section>

          {secili ? (
            <section aria-label="Fiş detayı" className="space-y-3 kart p-4">
              <h3 className="font-semibold">
                Fiş #{secili.id} — {ureticiAdi.get(secili.ureticiId) ?? `Üretici #${secili.ureticiId}`}
              </h3>
              <FisDurumAkisi fis={secili} />
              <KaliteKutusu fis={secili} />
              <FiyatKutusu fis={secili} />
              <DepoKutusu fis={secili} />
              <p className="text-xs text-slate-500">
                <Etiket tur="VARSAYIM" /> Fiş yalnızca bir sonraki duruma ilerler; iptal ve düzeltme yok (S24).
              </p>
            </section>
          ) : (
            <p className="bos-durum">Durum akışı için listeden bir fiş seçin.</p>
          )}
        </div>

        <YetkiliAlan islem="KANTAR_TARTIMI"><TartimFormu ureticiler={ureticiler} kaydedildi={kaydedildi} /></YetkiliAlan>
      </div>
    </div>
  );
}
