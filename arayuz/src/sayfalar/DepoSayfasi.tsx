// Depo Stoku ekranı (Gİ-19, Gİ-20; K40): kalite sınıfına göre stok (seçilen
// günün sonunda), kantarda bekleyen (depoya girmemiş) fıstık, giriş hareketleri
// ve "Kurallar / Parametreler" paneli.
//
// Hiçbir miktar burada toplanmaz (K32): stok API'den (cekirdek: StokHesaplayici)
// gelir. Girişler kalite analiziyle kendiliğinden oluşur; bu ekranda yazma yok.
// Çıkışlar (satış) ve depo firesi AÇIK (S12, S17).

import { useEffect, useMemo, useState } from 'react';
import { Link } from 'react-router';
import { apiGet } from '../api';
import { bugunMetni, kgGoster, tarihGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import type { DepoGirisi, KaliteSinifi, StokDurumu, Uretici } from '../tipler';

const TABLO = 'w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2';

function StokTablosu({ s }: { s: StokDurumu }) {
  return (
    <table className={TABLO} aria-label="Sınıflara göre stok">
      <thead className="text-left text-slate-500">
        <tr><th>Kalite sınıfı</th><th className="text-right">Giriş</th><th className="text-right">Miktar</th></tr>
      </thead>
      <tbody className="[&_td]:py-1.5">
        {s.siniflar.map((x) => (
          <tr key={x.kod} className="border-t border-slate-100">
            <td>{x.ad} <span className="text-xs text-slate-500">{x.kod}</span></td>
            <td className="text-right">{x.girisSayisi}</td>
            <td className="text-right">{kgGoster(x.miktar)}</td>
          </tr>
        ))}
        {s.siniflar.length === 0 && <tr><td colSpan={3} className="text-slate-500">Bu tarihte depoda fıstık yok.</td></tr>}
        <tr className="border-t-2 border-slate-400 font-semibold">
          <td>Toplam stok</td><td className="text-right">{s.girisSayisi}</td><td className="text-right">{kgGoster(s.toplam)}</td>
        </tr>
        <tr className="text-slate-600">
          <td className="whitespace-normal">Kantarda bekleyen — kalitesi belirlenmemiş, depoya girmedi (tartım neti)</td>
          <td className="text-right">{s.bekleyenFisSayisi}</td>
          <td className="text-right">{kgGoster(s.kantardaBekleyen)}</td>
        </tr>
      </tbody>
    </table>
  );
}

function KurallarPaneli() {
  return (
    <section aria-label="Kurallar ve parametreler" className="space-y-2 rounded-lg border border-slate-200 bg-white p-4 text-sm">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <ul className="list-disc space-y-1 pl-5">
        <li>Fıstık depoya <strong>kalite analizi kaydedilince</strong> girer: kesin net (nem ve yabancı madde düşülmüş), sınıfıyla <Etiket tur="VARSAYIM" /> (Gİ-19, S4).</li>
        <li>Giriş ödemeyi beklemez; her fiş depoya bir kez girer.</li>
        <li>Giriş tarihi fişin <strong>teslim (tartım) günüdür</strong>, analiz günü değil <Etiket tur="VARSAYIM" /> (S4).</li>
        <li>Stok = seçilen günün sonuna kadarki girişlerin toplamı; sınıf listesi <Link to="/kalite" className="text-emerald-700 hover:underline">Kalite</Link> parametrelerinden (K36).</li>
        <li>Tek depo; birden çok ambar ayrımı yok <Etiket tur="VARSAYIM" /> (S12).</li>
        <li>Depodan çıkış (satış, işleme) ve <strong>depo firesi</strong> (bekleme/kuruma kaybı) bu sistemde izlenmiyor; stok yalnızca artar <Etiket tur="ACIK" /> (S12, S17).</li>
        <li>Kalite analizi düzeltilirse depo girişinin ne olacağı <Etiket tur="ACIK" /> (S29).</li>
      </ul>
    </section>
  );
}

export function DepoSayfasi() {
  const [tarih, setTarih] = useState(bugunMetni());
  const [stok, setStok] = useState<StokDurumu | null>(null);
  const [stokHatasi, setStokHatasi] = useState<string | null>(null);
  const [girisler, setGirisler] = useState<DepoGirisi[] | null>(null);
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [siniflar, setSiniflar] = useState<KaliteSinifi[]>([]);
  const [sinif, setSinif] = useState('');
  const [hata, setHata] = useState<string | null>(null);

  useEffect(() => {
    Promise.all([apiGet<Uretici[]>('/api/ureticiler'), apiGet<KaliteSinifi[]>('/api/parametreler/kalite-siniflari')])
      .then(([u, s]) => { setUreticiler(u); setSiniflar(s); })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  useEffect(() => {
    setStokHatasi(null);
    if (!tarih) return;
    apiGet<StokDurumu>(`/api/depo/stok?tarih=${tarih}`)
      .then(setStok)
      .catch((e: unknown) => { setStok(null); setStokHatasi(e instanceof Error ? e.message : String(e)); });
  }, [tarih]);

  useEffect(() => {
    apiGet<DepoGirisi[]>(`/api/depo/girisler${sinif ? `?sinif=${encodeURIComponent(sinif)}` : ''}`)
      .then(setGirisler)
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, [sinif]);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);
  const sinifAdi = useMemo(() => new Map(siniflar.map((s) => [s.kod, s.ad])), [siniflar]);

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <h2 className="text-2xl font-semibold">Depo Stoku</h2>
        <Etiket tur="TASLAK" />
      </div>
      <p className="text-sm text-slate-600">
        Kalitesi belirlenen her fişin kesin net ağırlığı ambara girer. Çıkışlar ve depo firesi bu sistemde izlenmiyor <Etiket tur="ACIK" />.
      </p>
      {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-4">
          <section aria-label="Stok" className="rounded-lg border border-slate-200 bg-white p-4">
            <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
              <h3 className="font-semibold">Stok — {stok ? tarihGoster(stok.tarih) : '…'} günü sonunda</h3>
              <label className="flex items-center gap-2 text-sm">
                Tarih
                <input type="date" value={tarih} onChange={(e) => setTarih(e.target.value)}
                  className="rounded border border-slate-300 px-2 py-1" />
              </label>
            </div>
            {stokHatasi && <p role="alert" className="text-sm text-red-700">{stokHatasi}</p>}
            {stok && <div className="overflow-x-auto"><StokTablosu s={stok} /></div>}
          </section>

          <section aria-label="Giriş hareketleri" className="rounded-lg border border-slate-200 bg-white p-4">
            <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
              <h3 className="font-semibold">Giriş hareketleri</h3>
              <select value={sinif} onChange={(e) => setSinif(e.target.value)} aria-label="Sınıf süzgeci"
                className="rounded border border-slate-300 px-2 py-1 text-sm">
                <option value="">Tüm sınıflar</option>
                {siniflar.map((s) => <option key={s.kod} value={s.kod}>{s.ad}</option>)}
              </select>
            </div>
            {girisler === null ? <p className="text-sm text-slate-500">Yükleniyor…</p> : girisler.length === 0 ? (
              <p className="text-sm text-slate-500">Giriş yok.</p>
            ) : (
              <div className="overflow-x-auto">
                <table className={TABLO}>
                  <thead className="text-left text-slate-500">
                    <tr><th>#</th><th>Tarih</th><th>Fiş</th><th>Üretici</th><th>Sınıf</th><th className="text-right">Miktar</th></tr>
                  </thead>
                  <tbody className="[&_td]:py-1.5">
                    {girisler.map((g) => (
                      <tr key={g.id} className="border-t border-slate-100">
                        <td>{g.id}</td>
                        <td>{tarihGoster(g.tarih)}</td>
                        <td><Link to={`/kantar?fis=${g.fisId}`} className="text-emerald-700 hover:underline">Fiş #{g.fisId}</Link></td>
                        <td className="min-w-32 whitespace-normal">{g.ureticiId !== null ? ureticiAdi.get(g.ureticiId) ?? `#${g.ureticiId}` : '—'}</td>
                        <td>{sinifAdi.get(g.kaliteSinifiKodu) ?? g.kaliteSinifiKodu}</td>
                        <td className="text-right">{kgGoster(g.miktar)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <p className="mt-2 text-xs text-slate-500">
              Giriş, <Link to="/kalite" className="text-emerald-700 hover:underline">Kalite</Link> ekranında analiz kaydedilince oluşur; burada elle giriş yok.
            </p>
          </section>
        </div>
        <div className="space-y-4">
          <KurallarPaneli />
        </div>
      </div>
    </div>
  );
}
