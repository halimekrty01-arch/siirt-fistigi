// Avans ve Kesintiler ekranı (Gİ-12, Gİ-13, Gİ-14; K38): nakit avans girişi
// ve listesi, üreticilere göre açık avans, tarihli kesinti oranları ("Bitir"
// ile kapatma), kesinti önizlemesi, "Kurallar / Parametreler" paneli.
//
// Hiçbir tutar burada hesaplanmaz (K32): açık avans toplamı ve kesinti dökümü
// API'den (cekirdek: AvansDurumu, KesintiHesaplayici) gelir. Mahsup ve net
// ödeme Ödeme ekranında (K39).

import { SayfaBasligi } from '../bilesenler/SayfaBasligi';
import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { ApiHatasi, apiGet, apiPost } from '../api';
import { bugunMetni, tarihGoster, tlGoster, yuzdeGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import { YetkiliAlan, YetkiliDugme } from '../bilesenler/YetkiliAlan';
import type {
  Avans,
  AvansDurumu,
  AvansIstegi,
  IslemOzeti,
  KesintiIstegi,
  KesintiOnizlemesi,
  KesintiParametresi,
  Uretici,
} from '../tipler';

type Hatalar = Record<string, string>;

/** API hatasını formdaki alanına (varsa) ya da genel satıra yerleştirir. */
function hatayaCevir(err: unknown, alanlar: string[]): Hatalar {
  if (err instanceof ApiHatasi && err.alan && alanlar.includes(err.alan)) return { [err.alan]: err.message };
  return { genel: err instanceof Error ? err.message : 'Bilinmeyen hata.' };
}

const DUGME = 'dugme-ana';
const TABLO = 'w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2';

// ---------------------------------------------------------------- avans formu

function AvansFormu({ ureticiler, kaydedildi }: { ureticiler: Uretici[]; kaydedildi: (o: IslemOzeti) => void }) {
  const [form, setForm] = useState<AvansIstegi>({ ureticiId: null, verilisTarihi: bugunMetni(), tutar: '' });
  const [h, setH] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik: Hatalar = {};
    if (form.ureticiId === null) eksik.ureticiId = 'Üretici seçilmelidir.';
    if (!form.verilisTarihi) eksik.verilisTarihi = 'Tarih seçilmelidir.';
    if (!form.tutar.trim()) eksik.tutar = 'Tutar girilmelidir.';
    if (Object.keys(eksik).length > 0) return setH(eksik);
    setGonderiliyor(true);
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/avanslar', form);
      setForm((f) => ({ ...f, tutar: '' }));
      kaydedildi(y.islem);
    } catch (err) {
      setH(hatayaCevir(err, ['ureticiId', 'verilisTarihi', 'tutar']));
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <form onSubmit={gonder} noValidate className="space-y-3 kart p-4">
      <h3 className="font-semibold">Avans ver</h3>
      <Alan etiket="Üretici" zorunlu hata={h.ureticiId}>
        <select className={girdiSinifi(h.ureticiId)} value={form.ureticiId ?? ''}
          onChange={(e) => { setForm((f) => ({ ...f, ureticiId: e.target.value ? Number(e.target.value) : null })); setH({}); }}>
          <option value="">Seçin…</option>
          {ureticiler.map((u) => <option key={u.id} value={u.id}>{u.adSoyad}</option>)}
        </select>
      </Alan>
      <Alan etiket="Veriliş tarihi" zorunlu hata={h.verilisTarihi} ipucu="Bugünden sonra olamaz (VARSAYIM)">
        <input type="date" className={girdiSinifi(h.verilisTarihi)} value={form.verilisTarihi}
          onChange={(e) => { setForm((f) => ({ ...f, verilisTarihi: e.target.value })); setH({}); }} />
      </Alan>
      <Alan etiket="Tutar (TL)" zorunlu hata={h.tutar} ipucu="ör. 4000,50 — sıfırdan büyük, en fazla 2 ondalık">
        <input className={girdiSinifi(h.tutar)} value={form.tutar} inputMode="decimal"
          onChange={(e) => { setForm((f) => ({ ...f, tutar: e.target.value })); setH({}); }} />
      </Alan>
      {h.genel && <p role="alert" className="text-sm text-red-700">{h.genel}</p>}
      <button type="submit" disabled={gonderiliyor} className={DUGME}>{gonderiliyor ? 'Kaydediliyor…' : 'Avansı kaydet'}</button>
      <p className="text-xs text-slate-500">
        Yalnızca nakit TL avans; ayni avans (gübre, ilaç) desteklenmiyor <Etiket tur="VARSAYIM" /> (S18).
        Girilen avans düzeltilemez <Etiket tur="ACIK" /> (S27).
      </p>
    </form>
  );
}

// ---------------------------------------------------------------- kesinti formu

function KesintiFormu({ turler, kaydedildi }: { turler: string[]; kaydedildi: (o: IslemOzeti) => void }) {
  const [form, setForm] = useState<KesintiIstegi>({ tur: '', oran: '', baslangic: bugunMetni(), bitis: '' });
  const [h, setH] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  function degistir<K extends keyof KesintiIstegi>(alan: K, deger: string) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setH({});
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik: Hatalar = {};
    if (!form.tur.trim()) eksik.tur = 'Kesinti türü girilmelidir.';
    if (!form.oran.trim()) eksik.oran = 'Oran girilmelidir.';
    if (!form.baslangic) eksik.baslangic = 'Başlangıç seçilmelidir.';
    if (Object.keys(eksik).length > 0) return setH(eksik);
    setGonderiliyor(true);
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/parametreler/kesintiler', form);
      setForm({ tur: '', oran: '', baslangic: bugunMetni(), bitis: '' });
      kaydedildi(y.islem);
    } catch (err) {
      setH(hatayaCevir(err, ['tur', 'oran', 'baslangic', 'bitis']));
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <form onSubmit={gonder} noValidate className="space-y-3 kart p-4">
      <h3 className="font-semibold">Kesinti oranı gir</h3>
      <Alan etiket="Tür" zorunlu hata={h.tur} ipucu="Mevcut türlerden seçin ya da yeni yazın (türler AÇIK, S8)">
        <input className={girdiSinifi(h.tur)} value={form.tur} list="kesinti-turleri"
          onChange={(e) => degistir('tur', e.target.value)} />
      </Alan>
      <datalist id="kesinti-turleri">{turler.map((t) => <option key={t} value={t} />)}</datalist>
      <Alan etiket="Oran (%)" zorunlu hata={h.oran} ipucu="ör. 0,30 — 0–100, en fazla 2 ondalık">
        <input className={girdiSinifi(h.oran)} value={form.oran} inputMode="decimal"
          onChange={(e) => degistir('oran', e.target.value)} />
      </Alan>
      <div className="grid grid-cols-2 gap-3">
        <Alan etiket="Başlangıç" zorunlu hata={h.baslangic} ipucu="Dahil">
          <input type="date" className={girdiSinifi(h.baslangic)} value={form.baslangic}
            onChange={(e) => degistir('baslangic', e.target.value)} />
        </Alan>
        <Alan etiket="Bitiş" hata={h.bitis} ipucu="Dahil; boşsa süresiz">
          <input type="date" className={girdiSinifi(h.bitis)} value={form.bitis}
            onChange={(e) => degistir('bitis', e.target.value)} />
        </Alan>
      </div>
      {h.genel && <p role="alert" className="text-sm text-red-700">{h.genel}</p>}
      <button type="submit" disabled={gonderiliyor} className={DUGME}>{gonderiliyor ? 'Kaydediliyor…' : 'Oranı kaydet'}</button>
      <p className="text-xs text-slate-500">
        Oran değişince: eski kaydı tablodan <strong>Bitir</strong> ile kapatın, sonra yeni oranı girin.
        Aynı tür için tarih aralıkları çakışamaz (Gİ-13).
      </p>
    </form>
  );
}

// ---------------------------------------------------------------- bitir

function BitirHucresi({ p, bitti }: { p: KesintiParametresi; bitti: (o: IslemOzeti) => void }) {
  const [acik, setAcik] = useState(false);
  // Önerilen bitiş: bugün; oran ileri bir günde başlıyorsa o gün (aksi hâlde
  // önerilen tarih hemen "başlangıçtan önce olamaz" hatası verirdi). Yalnızca
  // varsayılan değer; kuralı API denetler. ISO tarihler metin olarak sıralanır.
  const [bitis, setBitis] = useState(() => (p.baslangic > bugunMetni() ? p.baslangic : bugunMetni()));
  const [hata, setHata] = useState<string | null>(null);

  if (p.bitis) return null;
  if (!acik) {
    return <button type="button" onClick={() => setAcik(true)} className="text-emerald-700 hover:underline">Bitir</button>;
  }
  async function onayla() {
    try {
      const y = await apiPost<{ islem: IslemOzeti }>(`/api/parametreler/kesintiler/${p.id}/bitir`, { bitis });
      bitti(y.islem);
    } catch (err) {
      setHata(err instanceof Error ? err.message : 'Bilinmeyen hata.');
    }
  }
  return (
    <div className="flex flex-col gap-1">
      <div className="flex items-center gap-1">
        <input type="date" aria-label={`#${p.id} bitiş tarihi`} value={bitis} onChange={(e) => { setBitis(e.target.value); setHata(null); }}
          className="rounded-lg border border-slate-300 px-1 py-0.5" />
        <button type="button" onClick={onayla} className="rounded bg-emerald-700 px-2 py-0.5 text-white">Onayla</button>
        <button type="button" onClick={() => setAcik(false)} className="text-slate-500">Vazgeç</button>
      </div>
      {hata && <span role="alert" className="max-w-xs whitespace-normal text-xs text-red-700">{hata}</span>}
    </div>
  );
}

// ---------------------------------------------------------------- önizleme

function KesintiOnizlemeKutusu({ yenileme }: { yenileme: number }) {
  const [brut, setBrut] = useState('');
  const [tarih, setTarih] = useState(bugunMetni());
  const [sonuc, setSonuc] = useState<KesintiOnizlemesi | null>(null);
  const [h, setH] = useState<Hatalar>({});

  useEffect(() => {
    if (!brut.trim() || !tarih) {
      setSonuc(null);
      setH({});
      return;
    }
    let gecerli = true;
    const z = setTimeout(() => {
      apiPost<KesintiOnizlemesi>('/api/kesintiler/onizleme', { brut, tarih })
        .then((s) => gecerli && (setSonuc(s), setH({})))
        .catch((e: unknown) => gecerli && (setSonuc(null), setH(hatayaCevir(e, ['brut', 'tarih']))));
    }, 300);
    return () => {
      gecerli = false;
      clearTimeout(z);
    };
  }, [brut, tarih, yenileme]);

  return (
    <section aria-label="Kesinti önizlemesi" className="space-y-3 kart p-4">
      <h3 className="font-semibold">Kesinti hesaplayıcı denemesi</h3>
      <p className="text-xs text-slate-500">
        Kayıt yapmaz. Ödeme modülü aynı hesabı (KesintiHesaplayici) kullanacak. Gİ-14 örneği: 20,50 TL, %2 → 0,41 TL.
      </p>
      <div className="grid grid-cols-2 gap-3">
        <Alan etiket="Ödeme brütü (TL)" hata={h.brut} ipucu="ör. 100000">
          <input className={girdiSinifi(h.brut)} value={brut} inputMode="decimal" onChange={(e) => setBrut(e.target.value)} />
        </Alan>
        <Alan etiket="Ödeme tarihi" hata={h.tarih} ipucu="Oranlar bu güne göre seçilir (S14)">
          <input type="date" className={girdiSinifi(h.tarih)} value={tarih} onChange={(e) => setTarih(e.target.value)} />
        </Alan>
      </div>
      {h.genel && <p role="alert" className="text-sm text-red-700">{h.genel}</p>}
      <div className="rounded-xl border border-slate-200 bg-slate-50 p-3 text-sm" aria-live="polite">
        <table className="w-full tabular-nums">
          <tbody>
            <tr><td className="text-slate-600">Ödeme brütü</td><td /><td className="text-right">{sonuc ? tlGoster(sonuc.brut) : '—'}</td></tr>
            {sonuc?.satirlar.map((s) => (
              <tr key={s.tur}>
                <td className="text-slate-600">− {s.tur}</td>
                <td className="text-right text-slate-500">{yuzdeGoster(s.oran)}</td>
                <td className="text-right">{tlGoster(s.tutar)}</td>
              </tr>
            ))}
            {sonuc && sonuc.satirlar.length === 0 && <tr><td colSpan={3} className="text-slate-500">O gün geçerli kesinti yok.</td></tr>}
            <tr className="border-t border-slate-300"><td>Kesintiler toplamı</td><td /><td className="text-right">{sonuc ? tlGoster(sonuc.toplam) : '—'}</td></tr>
            <tr className="text-lg font-semibold">
              <td>Kesintiler sonrası</td><td /><td className="text-right">{sonuc ? tlGoster(sonuc.kalan) : '—'}</td>
            </tr>
          </tbody>
        </table>
        <p className="mt-1 text-xs text-slate-500">Avans mahsubu bu tutardan, Ödeme modülünde düşülür.</p>
      </div>
    </section>
  );
}

// ---------------------------------------------------------------- parametreler

function ParametrePaneli() {
  return (
    <section aria-label="Kurallar ve parametreler" className="kurallar space-y-2 kart p-4 text-sm">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <ul className="list-disc space-y-1 pl-5">
        <li>Kesinti türleri ve oranları koda yazılı değil; bu tablodaki tarihli kayıtlardan okunur (K14).
          Gerçek türler, oranlar ve kime uygulandıkları <Etiket tur="ACIK" /> (S8).</li>
        <li>Her kesinti <strong>ödeme brütü</strong> üzerinden hesaplanır, birbirinin ardından değil; avans kesinti matrahını azaltmaz <Etiket tur="VARSAYIM" /> (S8, S10).</li>
        <li>Her tür için <strong>bir kez</strong> yuvarlanır (fiş başına değil), kuruşa, yarım yukarı <Etiket tur="VARSAYIM" /> (Gİ-14, S9).</li>
        <li><strong>Ödeme günü</strong> geçerli oran uygulanır, teslim gününki değil <Etiket tur="VARSAYIM" /> (S14).</li>
        <li>Başlangıç ve bitiş günleri dahil; bitiş boşsa süresiz <Etiket tur="VARSAYIM" /> (K14).</li>
        <li>Kesintiler toplamı brütü aşarsa hesap yapılmaz.</li>
        <li>Oran en fazla 2 ondalık; %0,125 gibi oranlar girilemez <Etiket tur="ACIK" /> (S8).</li>
        <li>Avans en eskisinden başlanarak ödemede mahsup edilir; net ödeme 0'ın altına düşmez — Ödeme ekranı <Etiket tur="VARSAYIM" /> (S10).</li>
      </ul>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

export function AvansKesintiSayfasi() {
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [avanslar, setAvanslar] = useState<Avans[] | null>(null);
  const [durumlar, setDurumlar] = useState<AvansDurumu[]>([]);
  const [kesintiler, setKesintiler] = useState<KesintiParametresi[]>([]);
  const [suzgec, setSuzgec] = useState<number | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);
  const [yenileme, setYenileme] = useState(0);

  const yenile = useCallback(() => {
    apiGet<Uretici[]>('/api/ureticiler')
      .then(async (u) => {
        setUreticiler(u);
        const [a, k, ...d] = await Promise.all([
          apiGet<Avans[]>('/api/avanslar'),
          apiGet<KesintiParametresi[]>('/api/parametreler/kesintiler'),
          ...u.map((x) => apiGet<AvansDurumu>(`/api/ureticiler/${x.id}/avans-durumu`)),
        ]);
        setAvanslar(a as Avans[]);
        setKesintiler(k as KesintiParametresi[]);
        setDurumlar(d as AvansDurumu[]);
        setYenileme((n) => n + 1);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  useEffect(() => yenile(), [yenile]);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);
  const turler = useMemo(() => [...new Set(kesintiler.map((k) => k.tur))], [kesintiler]);
  const gorunenAvanslar = (avanslar ?? []).filter((a) => suzgec === null || a.ureticiId === suzgec);
  const avansliDurumlar = durumlar.filter((d) => d.avansSayisi > 0);

  function islemYapildi(o: IslemOzeti) {
    setSonIslem(o);
    yenile();
  }

  return (
    <div className="space-y-6">
      <SayfaBasligi yol="/avans-kesinti" baslik="Avans ve Kesintiler" ek={<Etiket tur="TASLAK" />}>
        Üreticiye verilen nakit avanslar ve ödemeden yapılacak kesintilerin tarihli oranları. Mahsup ve net ödeme
        Ödeme modülünde hesaplanır.
      </SayfaBasligi>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}
      {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}

      <div className="iki-sutun">
        <div className="space-y-4">
          <section aria-label="Avanslar" className="kart p-4">
            <div className="mb-2 flex flex-wrap items-center justify-between gap-2">
              <h3 className="font-semibold">Avanslar ({gorunenAvanslar.length})</h3>
              <select aria-label="Üreticiye göre süz" className="rounded-lg border border-slate-300 px-2 py-1 text-sm"
                value={suzgec ?? ''} onChange={(e) => setSuzgec(e.target.value ? Number(e.target.value) : null)}>
                <option value="">Tüm üreticiler</option>
                {ureticiler.map((u) => <option key={u.id} value={u.id}>{u.adSoyad}</option>)}
              </select>
            </div>
            {!avanslar && !hata && <p className="text-sm text-slate-500">Yükleniyor…</p>}
            {avanslar && gorunenAvanslar.length === 0 && <p className="text-sm text-slate-500">Avans yok.</p>}
            {gorunenAvanslar.length > 0 && (
              <div className="overflow-x-auto">
                <table className={TABLO}>
                  <thead className="text-left text-slate-500">
                    <tr><th>Avans</th><th>Üretici</th><th>Veriliş</th><th className="text-right">Tutar</th></tr>
                  </thead>
                  <tbody>
                    {gorunenAvanslar.map((a) => (
                      <tr key={a.id} className="border-t border-slate-100">
                        <td className="py-1.5">#{a.id}</td>
                        <td>{ureticiAdi.get(a.ureticiId) ?? `#${a.ureticiId}`}</td>
                        <td>{tarihGoster(a.verilisTarihi)}</td>
                        <td className="text-right">{tlGoster(a.tutar)}</td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
            <h4 className="mt-4 mb-1 font-medium">Üreticilere göre açık avans</h4>
            <div className="overflow-x-auto">
              <table className={TABLO}>
                <thead className="text-left text-slate-500">
                  <tr><th>Üretici</th><th className="text-right">Avans sayısı</th><th className="text-right">Mahsup edilen</th><th className="text-right">Açık avans</th></tr>
                </thead>
                <tbody>
                  {avansliDurumlar.map((d) => (
                    <tr key={d.ureticiId} className="border-t border-slate-100">
                      <td className="py-1.5">{ureticiAdi.get(d.ureticiId)}</td>
                      <td className="text-right">{d.avansSayisi}</td>
                      <td className="text-right text-slate-500">{tlGoster(d.mahsupEdilen)}</td>
                      <td className="text-right font-semibold">{tlGoster(d.acikAvansToplami)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <p className="mt-1 text-xs text-slate-500">Mahsup edilen: önceki ödemelerde bu üreticinin avanslarından düşülen toplam (Ödeme ekranı).</p>
          </section>

          <section aria-label="Kesinti parametreleri" className="kart p-4">
            <h3 className="mb-2 font-semibold">Kesinti parametreleri ({kesintiler.length}) <Etiket tur="TASLAK" /></h3>
            <div className="overflow-x-auto">
              <table className={TABLO}>
                <thead className="text-left text-slate-500">
                  <tr><th>#</th><th>Tür</th><th className="text-right">Oran</th><th>Başlangıç</th><th>Bitiş</th><th /></tr>
                </thead>
                <tbody>
                  {kesintiler.map((k) => (
                    <tr key={k.id} className="border-t border-slate-100 align-top">
                      <td className="py-1.5">{k.id}</td>
                      <td>{k.tur}</td>
                      <td className="text-right">{yuzdeGoster(k.oran)}</td>
                      <td>{tarihGoster(k.baslangic)}</td>
                      <td>{k.bitis ? tarihGoster(k.bitis) : <span className="text-slate-500">süresiz</span>}</td>
                      <td>{k.bitis ? null : <YetkiliDugme islem="KESINTI_PARAMETRESI"><BitirHucresi p={k} bitti={islemYapildi} /></YetkiliDugme>}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
            <p className="mt-1 text-xs text-slate-500">Örnek oranlar kurgusaldır, gerçek mevzuat değeri değildir.</p>
          </section>

          <YetkiliAlan islem="KESINTI_PARAMETRESI"><KesintiOnizlemeKutusu yenileme={yenileme} /></YetkiliAlan>
          <ParametrePaneli />
        </div>

        <div className="space-y-4">
          <YetkiliAlan islem="AVANS_KAYDI"><AvansFormu ureticiler={ureticiler} kaydedildi={islemYapildi} /></YetkiliAlan>
          <YetkiliAlan islem="KESINTI_PARAMETRESI"><KesintiFormu turler={turler} kaydedildi={islemYapildi} /></YetkiliAlan>
        </div>
      </div>
    </div>
  );
}
