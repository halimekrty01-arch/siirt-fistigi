// Ödeme ekranı (Gİ-15, Gİ-16, Gİ-17; K39): üreticilere göre ödenecek tutarlar,
// seçilen üreticinin dökümü (K16 zinciri), "Ödemeyi kaydet", ödemeye girmeyen
// fişler, geçmiş ödemeler ve "Kurallar / Parametreler" paneli.
//
// Hiçbir tutar burada hesaplanmaz (K32): döküm, net ödeme ve açık avans API'den
// (cekirdek: OdemeHesaplayici, UreticiOdemesi, AvansDurumu) gelir.

import { useCallback, useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router';
import { apiGet, apiPost } from '../api';
import { tarihGoster, tlGoster, yuzdeGoster, zamanGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { DurumRozeti } from '../bilesenler/FisDurumAkisi';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import type { BekleyenFis, HesapOzeti, IslemOzeti, Odeme, OdemeDokumu, Uretici } from '../tipler';

const DUGME = 'rounded bg-emerald-700 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50';
const TABLO = 'w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2';

// ---------------------------------------------------------------- döküm

/** K16 zinciri satır satır; her sayı API'den. */
function DokumTablosu({ d }: { d: OdemeDokumu }) {
  const ara = 'border-t border-slate-300 font-medium';
  return (
    <table className={TABLO} aria-label="Ödeme dökümü">
      <tbody className="[&_td]:py-1">
        {d.fisler.map((f) => (
          <tr key={f.fisId}>
            <td>Fiş #{f.fisId} tutarı</td>
            <td className="text-right">{tlGoster(f.tutar)}</td>
          </tr>
        ))}
        <tr className={ara}><td>= Ödeme brütü</td><td className="text-right">{tlGoster(d.odemeBrutu)}</td></tr>
        {d.kesintiler.map((k) => (
          <tr key={k.tur} className="text-slate-700">
            <td>− {k.tur} ({yuzdeGoster(k.oran)})</td>
            <td className="text-right">{tlGoster(k.tutar)}</td>
          </tr>
        ))}
        {d.kesintiler.length === 0 && <tr className="text-slate-500"><td>− Kesinti yok</td><td /></tr>}
        <tr className={ara}><td>= Net alacak</td><td className="text-right">{tlGoster(d.netAlacak)}</td></tr>
        {d.avansMahsuplari.map((m) => (
          <tr key={m.avansId} className="text-slate-700">
            <td>− Avans #{m.avansId} mahsubu</td>
            <td className="text-right">{tlGoster(m.tutar)}</td>
          </tr>
        ))}
        {d.avansMahsuplari.length === 0 && <tr className="text-slate-500"><td>− Mahsup edilecek avans yok</td><td /></tr>}
        <tr className="border-t-2 border-slate-400 text-base font-semibold">
          <td>= Net ödeme</td>
          <td className="text-right">{tlGoster(d.netOdeme)}</td>
        </tr>
      </tbody>
    </table>
  );
}

function SeciliUretici({ uretici, odendi }: { uretici: Uretici; odendi: (o: IslemOzeti) => void }) {
  const [dokum, setDokum] = useState<OdemeDokumu | null>(null);
  const [dokumHatasi, setDokumHatasi] = useState<string | null>(null);
  const [bekleyenler, setBekleyenler] = useState<BekleyenFis[]>([]);
  const [hata, setHata] = useState<string | null>(null);
  const [gonderiliyor, setGonderiliyor] = useState(false);

  useEffect(() => {
    setDokum(null);
    setDokumHatasi(null);
    setHata(null);
    apiGet<OdemeDokumu>(`/api/odemeler/onizleme?ureticiId=${uretici.id}`)
      .then(setDokum)
      .catch((e: unknown) => setDokumHatasi(e instanceof Error ? e.message : String(e)));
    apiGet<BekleyenFis[]>(`/api/odemeler/bekleyen-fisler?ureticiId=${uretici.id}`).then(setBekleyenler).catch(() => setBekleyenler([]));
  }, [uretici.id]);

  async function ode() {
    setGonderiliyor(true);
    setHata(null);
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/odemeler', { ureticiId: uretici.id });
      odendi(y.islem);
    } catch (e) {
      setHata(e instanceof Error ? e.message : String(e));
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <section aria-label="Ödeme dökümü" className="space-y-3 rounded-lg border border-slate-200 bg-white p-4">
      <div className="flex flex-wrap items-baseline justify-between gap-2">
        <h3 className="font-semibold">{uretici.adSoyad} — ödeme dökümü</h3>
        {dokum && <span className="text-sm text-slate-500">Ödeme tarihi: {tarihGoster(dokum.odemeTarihi)} (bugün)</span>}
      </div>
      {dokumHatasi && <p className="text-sm text-slate-600">{dokumHatasi}</p>}
      {dokum && (
        <>
          <DokumTablosu d={dokum} />
          {hata && <p role="alert" className="text-sm text-red-700">{hata}</p>}
          <div className="flex flex-wrap items-center gap-3">
            <button type="button" onClick={ode} disabled={gonderiliyor} className={DUGME}>
              {gonderiliyor ? 'Kaydediliyor…' : 'Ödemeyi kaydet'}
            </button>
            <span className="text-xs text-slate-500">
              Kaydedince {dokum.fisler.length} fiş “Ödemeye Hazır” olur. Onay ve “ödendi” adımı <Etiket tur="ACIK" /> (S20).
            </span>
          </div>
        </>
      )}

      {bekleyenler.length > 0 && (
        <div className="border-t border-slate-200 pt-3">
          <h4 className="mb-1 text-sm font-medium">Bu ödemeye girmeyen fişler ({bekleyenler.length})</h4>
          <ul className="space-y-1 text-sm">
            {bekleyenler.map((f) => (
              <li key={f.fisId} className="flex flex-wrap items-center gap-2">
                <span>Fiş #{f.fisId}</span>
                <span className="text-slate-500">{zamanGoster(f.tartimZamani)}</span>
                <DurumRozeti durum={f.durum} />
                <Link to={f.durum === 'KALITE_BELIRLENDI' ? '/fiyat' : '/kalite'} className="text-emerald-700 hover:underline">
                  {f.neden}
                </Link>
              </li>
            ))}
          </ul>
          <p className="mt-1 text-xs text-slate-500">
            Kalite ya da fiyatı belirlenmemiş fiş bekler, sonraki ödemeye girer <Etiket tur="VARSAYIM" /> (S11).
          </p>
        </div>
      )}
    </section>
  );
}

// ---------------------------------------------------------------- geçmiş

function GecmisOdemeler({ odemeler, ureticiAdi }: { odemeler: Odeme[]; ureticiAdi: Map<number, string> }) {
  if (odemeler.length === 0) return <p className="text-sm text-slate-500">Henüz ödeme yok.</p>;
  return (
    <ul className="space-y-2">
      {odemeler.map((o) => (
        <li key={o.id} className="rounded border border-slate-200">
          <details>
            <summary className="flex cursor-pointer flex-wrap items-center gap-x-4 gap-y-1 px-3 py-2 text-sm">
              <span className="font-medium">Ödeme #{o.id}</span>
              <span>{ureticiAdi.get(o.ureticiId) ?? `Üretici #${o.ureticiId}`}</span>
              <span className="text-slate-500">{tarihGoster(o.odemeTarihi)}</span>
              <span className="text-slate-500">Fiş {o.fisler.map((f) => `#${f.fisId}`).join(', ')}</span>
              <span className="tabular-nums">Brüt {tlGoster(o.odemeBrutu)}</span>
              <span className="font-semibold tabular-nums">Net {tlGoster(o.netOdeme)}</span>
              <span className="rounded bg-slate-100 px-1.5 py-0.5 text-xs">Hesaplandı</span>
            </summary>
            <table className={`${TABLO} border-t border-slate-200`}>
              <tbody className="[&_td]:py-0.5">
                {o.fisler.map((f) => (
                  <tr key={f.fisId}><td>Fiş #{f.fisId} tutarı</td><td className="text-right">{f.tutar ? tlGoster(f.tutar) : '—'}</td></tr>
                ))}
                {o.kesintiler.map((k) => (
                  <tr key={k.tur}><td>− {k.tur} ({yuzdeGoster(k.oran)})</td><td className="text-right">{tlGoster(k.tutar)}</td></tr>
                ))}
                {o.avansMahsuplari.map((m) => (
                  <tr key={m.avansId}><td>− Avans #{m.avansId} mahsubu</td><td className="text-right">{tlGoster(m.tutar)}</td></tr>
                ))}
                <tr className="border-t border-slate-300 font-semibold"><td>= Net ödeme</td><td className="text-right">{tlGoster(o.netOdeme)}</td></tr>
              </tbody>
            </table>
          </details>
        </li>
      ))}
    </ul>
  );
}

// ---------------------------------------------------------------- kurallar

function KurallarPaneli() {
  return (
    <section aria-label="Kurallar ve parametreler" className="space-y-2 rounded-lg border border-slate-200 bg-white p-4 text-sm">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <ul className="list-disc space-y-1 pl-5">
        <li>Hesap zinciri sabit (K16): fiş tutarları → ödeme brütü → kesintiler → net alacak → avans mahsubu → net ödeme.</li>
        <li>Üreticinin <strong>“Fiyatlandı”</strong> durumundaki bütün fişleri tek seferde ödenir; kısmi ödeme yok <Etiket tur="VARSAYIM" /> (S11).</li>
        <li>Fiş tutarı fiyatlandırmada bir kez yuvarlandı; ödeme brütü yuvarlanmış tutarların toplamı (S9).</li>
        <li>Kesintiler ödeme brütü üzerinden, <strong>ödeme günü</strong> (bugün) geçerli oranla <Etiket tur="VARSAYIM" /> (S8, S14). Oranlar: <Link to="/avans-kesinti" className="text-emerald-700 hover:underline">Avans ve Kesintiler</Link>.</li>
        <li>Avans <strong>en eskisinden</strong> başlanarak mahsup edilir; kısmen mahsup edilenin kalanı açık kalır <Etiket tur="VARSAYIM" /> (S10).</li>
        <li>Net ödeme 0'ın altına düşmez; kalan avans sonraki ödemede düşülür, faiz yok <Etiket tur="VARSAYIM" /> (Gİ-16, S10).</li>
        <li>Net ödeme 0 olsa da ödeme kaydı oluşur, fişler kapanır; ödenen fiş ikinci kez ödenmez (Gİ-17).</li>
        <li>Ödeme tarihi bugündür; geçmiş tarihli ödeme girilmez <Etiket tur="VARSAYIM" />.</li>
        <li>Ödemenin onayı, “ödendi” durumu, IBAN'a gönderim ve iptal <Etiket tur="ACIK" /> (S20, S28).</li>
      </ul>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

export function OdemeSayfasi() {
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [ozetler, setOzetler] = useState<HesapOzeti[]>([]);
  const [odemeler, setOdemeler] = useState<Odeme[] | null>(null);
  const [secili, setSecili] = useState<number | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);
  const [yenileme, setYenileme] = useState(0);

  const yenile = useCallback(() => {
    apiGet<Uretici[]>('/api/ureticiler')
      .then(async (u) => {
        setUreticiler(u);
        const [o, ...oz] = await Promise.all([
          apiGet<Odeme[]>('/api/odemeler'),
          ...u.map((x) => apiGet<HesapOzeti>(`/api/ureticiler/${x.id}/hesap-ozeti`)),
        ]);
        setOdemeler(o as Odeme[]);
        setOzetler(oz as HesapOzeti[]);
        setYenileme((n) => n + 1);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  useEffect(() => yenile(), [yenile]);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);
  const seciliUretici = ureticiler.find((u) => u.id === secili) ?? null;

  function odendi(o: IslemOzeti) {
    setSonIslem(o);
    yenile();
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <h2 className="text-2xl font-semibold">Ödeme</h2>
        <Etiket tur="TASLAK" />
      </div>
      <p className="text-sm text-slate-600">
        Fiyatlandırılmış fişlerin tutarından kesintiler ve açık avanslar düşülür; kalan net ödemedir. Önce dökümü
        görün, sonra kaydedin.
      </p>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}
      {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-4">
          <section aria-label="Üreticiler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Üreticilere göre ödenecek</h3>
            <div className="overflow-x-auto">
              <table className={TABLO}>
                <thead className="text-left text-slate-500">
                  <tr>
                    <th>Üretici</th><th className="text-right">Ödenecek fiş</th><th className="text-right">Bekleyen fiş</th>
                    <th className="text-right">Açık avans</th><th className="text-right">Net ödeme</th><th />
                  </tr>
                </thead>
                <tbody className="[&_td]:py-1.5">
                  {ozetler.map((o) => (
                    <tr key={o.ureticiId} className={`border-t border-slate-100 ${o.ureticiId === secili ? 'bg-emerald-50' : ''}`}>
                      <td className="min-w-32 whitespace-normal">{ureticiAdi.get(o.ureticiId)}</td>
                      <td className="text-right">{o.odenecekFisSayisi}</td>
                      <td className="text-right text-slate-500">{o.bekleyenFisSayisi}</td>
                      <td className="text-right">{tlGoster(o.acikAvans)}</td>
                      <td className="text-right font-medium">{o.netOdeme !== null ? tlGoster(o.netOdeme) : '—'}</td>
                      <td className="text-right">
                        <button type="button" onClick={() => setSecili(o.ureticiId)}
                          disabled={o.odenecekFisSayisi === 0 && o.bekleyenFisSayisi === 0}
                          className="text-emerald-700 hover:underline disabled:text-slate-400 disabled:no-underline">
                          Dökümü gör
                        </button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          {seciliUretici && <SeciliUretici key={`${seciliUretici.id}-${yenileme}`} uretici={seciliUretici} odendi={odendi} />}

          <section aria-label="Geçmiş ödemeler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Geçmiş ödemeler</h3>
            {odemeler === null ? <p className="text-sm text-slate-500">Yükleniyor…</p> : <GecmisOdemeler odemeler={odemeler} ureticiAdi={ureticiAdi} />}
          </section>
        </div>
        <div className="space-y-4">
          <KurallarPaneli />
        </div>
      </div>
    </div>
  );
}
