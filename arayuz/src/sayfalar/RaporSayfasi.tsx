// Raporlama ekranı (Gİ-21; K41): üretici hesap dökümü, günlük alım özeti,
// dönemsel kesinti özeti. Ekranda gösterilir, tarayıcıdan yazdırılır (menü
// yazdırılmaz) ve CSV olarak indirilir (K57, src/csv.ts; VARSAYIM S13).
// PDF dosyası ve müstahsil makbuzu AÇIK (S13, S23).
//
// Hiçbir toplam burada hesaplanmaz (K32): hepsi API'den (cekirdek rapor
// hesaplayıcıları). Raporlar kayıt yazmaz.

import { SayfaBasligi } from '../bilesenler/SayfaBasligi';
import { useEffect, useMemo, useState } from 'react';
import { Link, useSearchParams } from 'react-router';
import { ApiHatasi, apiGet } from '../api';
import { bugunMetni, kgGoster, tarihGoster, tlGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { DURUM_ADI, DurumRozeti } from '../bilesenler/FisDurumAkisi';
import { csvIndir, gunlukAlimCsv, kesintiOzetiCsv, ureticiDokumuCsv } from '../csv';
import { Download, Printer } from 'lucide-react';
import type { AlimToplami, FisDurumu, GunlukAlimOzeti, HesapOzeti, KesintiOzeti, Uretici, UreticiDokumu } from '../tipler';

type RaporTuru = 'uretici' | 'gunluk' | 'kesinti';

const RAPORLAR: { tur: RaporTuru; baslik: string }[] = [
  { tur: 'uretici', baslik: 'Üretici hesap dökümü' },
  { tur: 'gunluk', baslik: 'Günlük alım özeti' },
  { tur: 'kesinti', baslik: 'Dönemsel kesinti özeti' },
];

const TABLO = 'w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2 [&_td]:py-1';
const TOPLAM = 'border-t-2 border-slate-400 font-semibold';

/** Değeri olmayan alan "—"; kaç fişin değeri olduğu yanında. */
function KesinNet({ t }: { t: AlimToplami }) {
  const deger = t.kaliteliFisSayisi === 0 ? '—' : kgGoster(t.kesinNet);
  return <>{deger} <span className="text-xs text-slate-500">({t.kaliteliFisSayisi}/{t.fisSayisi} fiş)</span></>;
}
function Tutar({ t }: { t: AlimToplami }) {
  const deger = t.fiyatliFisSayisi === 0 ? '—' : tlGoster(t.tutar);
  return <>{deger} <span className="text-xs text-slate-500">({t.fiyatliFisSayisi}/{t.fisSayisi} fiş)</span></>;
}

// ---------------------------------------------------------------- üretici dökümü

function UreticiDokumuRaporu({ d, uretici }: { d: UreticiDokumu; uretici: Uretici | undefined }) {
  const [ozet, setOzet] = useState<HesapOzeti | null>(null);
  useEffect(() => {
    apiGet<HesapOzeti>(`/api/ureticiler/${d.ureticiId}/hesap-ozeti`).then(setOzet).catch(() => setOzet(null));
  }, [d.ureticiId]);

  return (
    <div className="space-y-4">
      <h3 className="text-lg font-semibold">
        {uretici?.adSoyad ?? `Üretici #${d.ureticiId}`} — hesap dökümü, {tarihGoster(d.donem.baslangic)} – {tarihGoster(d.donem.bitis)}
      </h3>

      <section>
        <h4 className="mb-1 font-medium">Teslimatlar ({d.teslimatlar.length})</h4>
        <div className="overflow-x-auto">
          <table className={TABLO}>
            <thead className="text-left text-slate-500">
              <tr><th>Fiş</th><th>Teslim</th><th>Durum</th><th>Sınıf</th><th className="text-right">Tartım neti</th><th className="text-right">Kesin net</th><th className="text-right">Tutar</th></tr>
            </thead>
            <tbody>
              {d.teslimatlar.map((t) => (
                <tr key={t.fisId} className="border-t border-slate-100">
                  <td>#{t.fisId}</td><td>{tarihGoster(t.teslimGunu)}</td><td><DurumRozeti durum={t.durum} /></td>
                  <td>{t.kaliteSinifiKodu ?? '—'}</td>
                  <td className="text-right">{kgGoster(t.tartimNeti)}</td>
                  <td className="text-right">{t.kesinNet ? kgGoster(t.kesinNet) : '—'}</td>
                  <td className="text-right">{t.tutar ? tlGoster(t.tutar) : '—'}</td>
                </tr>
              ))}
              <tr className={TOPLAM}>
                <td colSpan={4}>Toplam</td>
                <td className="text-right">{kgGoster(d.teslimatToplami.tartimNeti)}</td>
                <td className="text-right"><KesinNet t={d.teslimatToplami} /></td>
                <td className="text-right"><Tutar t={d.teslimatToplami} /></td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>

      <div className="grid grid-cols-1 gap-4 lg:grid-cols-2">
        <section>
          <h4 className="mb-1 font-medium">Avanslar ({d.avanslar.length})</h4>
          <table className={TABLO}>
            <tbody>
              {d.avanslar.map((a) => (
                <tr key={a.id} className="border-t border-slate-100">
                  <td>Avans #{a.id}</td><td>{tarihGoster(a.verilisTarihi)}</td><td className="text-right">{tlGoster(a.tutar)}</td>
                </tr>
              ))}
              <tr className={TOPLAM}><td colSpan={2}>Verilen avans</td><td className="text-right">{tlGoster(d.avansToplami)}</td></tr>
            </tbody>
          </table>
        </section>
        <section>
          <h4 className="mb-1 font-medium">Bugünkü durum</h4>
          {ozet ? (
            <table className={TABLO}>
              <tbody>
                <tr><td>Açık avans</td><td className="text-right">{tlGoster(ozet.acikAvans)}</td></tr>
                <tr><td>Ödenecek fiş / bekleyen fiş</td><td className="text-right">{ozet.odenecekFisSayisi} / {ozet.bekleyenFisSayisi}</td></tr>
                <tr className="font-semibold"><td>Şimdi ödenecek net</td><td className="text-right">{ozet.netOdeme ? tlGoster(ozet.netOdeme) : '—'}</td></tr>
              </tbody>
            </table>
          ) : <p className="text-sm text-slate-500">—</p>}
          <p className="mt-1 text-xs text-slate-500">Dönemden bağımsız, bugünkü değer (Ödeme modülü).</p>
        </section>
      </div>

      <section>
        <h4 className="mb-1 font-medium">Ödemeler ({d.odemeler.length})</h4>
        <div className="overflow-x-auto">
          <table className={TABLO}>
            <thead className="text-left text-slate-500">
              <tr><th>Ödeme</th><th>Tarih</th><th>Fişler</th><th className="text-right">Brüt</th><th className="text-right">Kesinti</th><th className="text-right">Avans mahsubu</th><th className="text-right">Net</th></tr>
            </thead>
            <tbody>
              {d.odemeler.map((o) => (
                <tr key={o.id} className="border-t border-slate-100">
                  <td>#{o.id}</td><td>{tarihGoster(o.odemeTarihi)}</td><td>{o.fisIdleri.map((f) => `#${f}`).join(', ')}</td>
                  <td className="text-right">{tlGoster(o.odemeBrutu)}</td><td className="text-right">{tlGoster(o.kesintiToplami)}</td>
                  <td className="text-right">{tlGoster(o.mahsupToplami)}</td><td className="text-right">{tlGoster(o.netOdeme)}</td>
                </tr>
              ))}
              <tr className={TOPLAM}>
                <td colSpan={3}>Toplam</td>
                <td className="text-right">{tlGoster(d.odemeBrutuToplami)}</td><td className="text-right">{tlGoster(d.kesintiToplami)}</td>
                <td className="text-right">{tlGoster(d.mahsupToplami)}</td><td className="text-right">{tlGoster(d.netOdemeToplami)}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}

// ---------------------------------------------------------------- günlük alım

function GunlukAlimRaporu({ o }: { o: GunlukAlimOzeti }) {
  return (
    <div className="space-y-2">
      <h3 className="text-lg font-semibold">Günlük alım özeti — {tarihGoster(o.donem.baslangic)} – {tarihGoster(o.donem.bitis)}</h3>
      <div className="overflow-x-auto">
        <table className={TABLO}>
          <thead className="text-left text-slate-500">
            <tr><th>Teslim günü</th><th className="text-right">Fiş</th><th className="text-right">Tartım neti</th><th className="text-right">Kesin net</th><th className="text-right">Fiş tutarları</th></tr>
          </thead>
          <tbody>
            {o.gunler.map((g) => (
              <tr key={g.gun} className="border-t border-slate-100">
                <td>{tarihGoster(g.gun)}</td><td className="text-right">{g.toplam.fisSayisi}</td>
                <td className="text-right">{kgGoster(g.toplam.tartimNeti)}</td>
                <td className="text-right"><KesinNet t={g.toplam} /></td><td className="text-right"><Tutar t={g.toplam} /></td>
              </tr>
            ))}
            {o.gunler.length === 0 && <tr><td colSpan={5} className="text-slate-500">Bu dönemde teslimat yok.</td></tr>}
            <tr className={TOPLAM}>
              <td>Dönem toplamı</td><td className="text-right">{o.toplam.fisSayisi}</td>
              <td className="text-right">{kgGoster(o.toplam.tartimNeti)}</td>
              <td className="text-right"><KesinNet t={o.toplam} /></td><td className="text-right"><Tutar t={o.toplam} /></td>
            </tr>
          </tbody>
        </table>
      </div>
      <p className="text-xs text-slate-500">
        Kesin net ve tutar yalnızca kalitesi / fiyatı belirlenmiş fişlerden toplanır; parantezde kaç fişten geldiği yazar.
      </p>
    </div>
  );
}

// ---------------------------------------------------------------- kesinti özeti

function KesintiOzetiRaporu({ o }: { o: KesintiOzeti }) {
  return (
    <div className="space-y-2">
      <h3 className="text-lg font-semibold">Dönemsel kesinti özeti — {tarihGoster(o.donem.baslangic)} – {tarihGoster(o.donem.bitis)}</h3>
      <p className="text-sm">{o.odemeSayisi} ödeme, toplam ödeme brütü <span className="font-medium">{tlGoster(o.odemeBrutuToplami)}</span></p>
      <table className={TABLO}>
        <thead className="text-left text-slate-500">
          <tr><th>Kesinti türü</th><th className="text-right">Uygulandığı ödeme</th><th className="text-right">Toplam</th></tr>
        </thead>
        <tbody>
          {o.turler.map((t) => (
            <tr key={t.tur} className="border-t border-slate-100">
              <td>{t.tur}</td><td className="text-right">{t.odemeSayisi}</td><td className="text-right">{tlGoster(t.tutar)}</td>
            </tr>
          ))}
          {o.turler.length === 0 && <tr><td colSpan={3} className="text-slate-500">Bu dönemde kesinti yapılmış ödeme yok.</td></tr>}
          <tr className={TOPLAM}><td colSpan={2}>Toplam kesinti</td><td className="text-right">{tlGoster(o.kesintiToplami)}</td></tr>
        </tbody>
      </table>
      <p className="text-xs text-slate-500">
        Yalnızca kaydedilmiş ödemelerdeki kesintiler; vergi dairesine verilecek belgenin biçimi <Etiket tur="ACIK" /> (S23).
      </p>
    </div>
  );
}

// ---------------------------------------------------------------- kurallar

function KurallarPaneli() {
  return (
    <section aria-label="Kurallar ve parametreler" className="kurallar space-y-2 kart p-4 text-sm print:hidden">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <ul className="list-disc space-y-1 pl-5">
        <li>Hangi raporların istendiği <Etiket tur="ACIK" /> (S13); bu üçü geçici seçim <Etiket tur="VARSAYIM" />.</li>
        <li>Dönemin başlangıç ve bitiş günleri dahil; boşsa ayın ilk günü – bugün.</li>
        <li>Kayıt döneme şu güne göre girer <Etiket tur="VARSAYIM" /> (S30): fiş <strong>teslim (tartım) günü</strong>, avans <strong>veriliş günü</strong>, ödeme ve kesinti <strong>ödeme günü</strong>.</li>
        <li>Kalitesi ya da fiyatı olmayan fiş kesin net / tutar toplamına girmez, 0 sayılmaz; kaç fişten geldiği yazılır.</li>
        <li>Raporlar kayıt yazmaz; rakamlar diğer ekranlarla aynı hesaplardan gelir.</li>
        <li>Depo stok raporu: <Link to="/depo" className="text-emerald-700 hover:underline">Depo Stoku</Link> ekranında tarihli stok.</li>
        <li>Biçim: ekran, tarayıcıdan yazdırma ve CSV <Etiket tur="VARSAYIM" /> (S13: Türkçe Excel için ";" ayırıcı, ondalık virgül; değeri olmayan hücre boş). PDF dosyası ve müstahsil makbuzu <Etiket tur="ACIK" /> (S13, S23).</li>
      </ul>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

export function RaporSayfasi() {
  const [params, setParams] = useSearchParams();
  const tur = (RAPORLAR.find((r) => r.tur === params.get('rapor'))?.tur ?? 'uretici') as RaporTuru;
  const ureticiId = params.get('ureticiId') ? Number(params.get('ureticiId')) : null;
  const [baslangic, setBaslangic] = useState(bugunMetni().slice(0, 8) + '01');
  const [bitis, setBitis] = useState(bugunMetni());
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [veri, setVeri] = useState<UreticiDokumu | GunlukAlimOzeti | KesintiOzeti | null>(null);
  const [hata, setHata] = useState<{ alan: string | null; mesaj: string } | null>(null);

  useEffect(() => {
    apiGet<Uretici[]>('/api/ureticiler').then(setUreticiler).catch(() => setUreticiler([]));
  }, []);

  useEffect(() => {
    setVeri(null);
    setHata(null);
    const donem = `baslangic=${baslangic}&bitis=${bitis}`;
    let url: string | null = null;
    if (tur === 'uretici') url = ureticiId !== null ? `/api/raporlar/uretici-dokumu?ureticiId=${ureticiId}&${donem}` : null;
    else if (tur === 'gunluk') url = `/api/raporlar/gunluk-alim?${donem}`;
    else url = `/api/raporlar/kesinti-ozeti?${donem}`;
    if (!url) return;
    apiGet<UreticiDokumu | GunlukAlimOzeti | KesintiOzeti>(url)
      .then(setVeri)
      .catch((e: unknown) => setHata({ alan: e instanceof ApiHatasi ? e.alan : null, mesaj: e instanceof Error ? e.message : String(e) }));
  }, [tur, ureticiId, baslangic, bitis]);

  const uretici = useMemo(() => ureticiler.find((u) => u.id === ureticiId), [ureticiler, ureticiId]);

  function sec(degisim: Record<string, string | null>) {
    const yeni = new URLSearchParams(params);
    for (const [k, v] of Object.entries(degisim)) {
      if (v === null) yeni.delete(k);
      else yeni.set(k, v);
    }
    setParams(yeni, { replace: true });
  }

  /** Ekrandaki raporun aynısını CSV olarak indirir; dosya adı rapor ve dönemi taşır. */
  function csvAl() {
    if (!veri) return;
    const donem = `${baslangic}_${bitis}`;
    if (tur === 'uretici' && 'teslimatlar' in veri) {
      csvIndir(`uretici-dokumu-${veri.ureticiId}_${donem}.csv`,
        ureticiDokumuCsv(veri, uretici?.adSoyad ?? '', (k) => DURUM_ADI[k as FisDurumu] ?? k));
    } else if (tur === 'gunluk' && 'gunler' in veri) {
      csvIndir(`gunluk-alim_${donem}.csv`, gunlukAlimCsv(veri));
    } else if (tur === 'kesinti' && 'turler' in veri) {
      csvIndir(`kesinti-ozeti_${donem}.csv`, kesintiOzetiCsv(veri));
    }
  }

  const girdi = 'rounded border px-2 py-1 text-sm';
  return (
    <div className="space-y-6">
      <SayfaBasligi yol="/rapor" baslik="Raporlama" ek={<Etiket tur="TASLAK" />} />
      <p className="text-sm text-slate-600 print:hidden">
        Var olan kayıtlardan dönem raporları. Hiçbir şey kaydetmez; “CSV indir” ile Excel'de açılır, “Yazdır” ile kâğıda ya da tarayıcının PDF'ine alınır.
      </p>

      <div className="flex flex-wrap gap-2 print:hidden" role="tablist">
        {RAPORLAR.map((r) => (
          <button key={r.tur} type="button" role="tab" aria-selected={tur === r.tur} onClick={() => sec({ rapor: r.tur })}
            className={`rounded px-3 py-1.5 text-sm ${tur === r.tur ? 'bg-emerald-700 text-white' : 'border border-slate-300 bg-white hover:bg-slate-50'}`}>
            {r.baslik}
          </button>
        ))}
      </div>

      <div className="flex flex-wrap items-end gap-3 kart p-4 print:hidden">
        {tur === 'uretici' && (
          <label className="flex flex-col text-sm">
            Üretici
            <select className={`${girdi} border-slate-300`} value={ureticiId ?? ''} onChange={(e) => sec({ ureticiId: e.target.value || null })}>
              <option value="">Seçin…</option>
              {ureticiler.map((u) => <option key={u.id} value={u.id}>{u.adSoyad}</option>)}
            </select>
          </label>
        )}
        <label className="flex flex-col text-sm">
          Başlangıç
          <input type="date" value={baslangic} onChange={(e) => setBaslangic(e.target.value)}
            className={`${girdi} ${hata?.alan === 'baslangic' ? 'border-red-500' : 'border-slate-300'}`} />
        </label>
        <label className="flex flex-col text-sm">
          Bitiş
          <input type="date" value={bitis} onChange={(e) => setBitis(e.target.value)}
            className={`${girdi} ${hata?.alan === 'bitis' ? 'border-red-500' : 'border-slate-300'}`} />
        </label>
        <div className="ml-auto flex flex-wrap gap-2">
          <button type="button" onClick={csvAl} disabled={!veri}
            className="inline-flex items-center gap-1.5 rounded-xl border border-emerald-700 px-3.5 py-2 text-sm font-semibold text-emerald-800 hover:bg-emerald-50 disabled:opacity-50">
            <Download className="h-4 w-4" /> CSV indir
          </button>
          <button type="button" onClick={() => window.print()} disabled={!veri} className="dugme-ana">
            <Printer className="h-4 w-4" /> Yazdır
          </button>
        </div>
      </div>

      {hata && <p role="alert" className="text-sm text-red-700">{hata.mesaj}</p>}
      {tur === 'uretici' && ureticiId === null && <p className="bos-durum">Döküm için bir üretici seçin.</p>}

      <div className="iki-sutun">
        <section aria-label="Rapor" className="min-w-0 kart p-4 print:border-0 print:p-0">
          {veri && tur === 'uretici' && 'teslimatlar' in veri && <UreticiDokumuRaporu d={veri} uretici={uretici} />}
          {veri && tur === 'gunluk' && 'gunler' in veri && <GunlukAlimRaporu o={veri} />}
          {veri && tur === 'kesinti' && 'turler' in veri && <KesintiOzetiRaporu o={veri} />}
          {!veri && !hata && <p className="text-sm text-slate-500">—</p>}
        </section>
        <div><KurallarPaneli /></div>
      </div>
    </div>
  );
}
