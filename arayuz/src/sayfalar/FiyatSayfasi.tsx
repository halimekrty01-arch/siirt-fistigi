// Günlük Fiyat ekranı (Gİ-09, Gİ-10, Gİ-11; K37): gün + sınıf için TL/kg
// girişi, günlük fiyat tablosu, fiyatlandırılmayı bekleyen fişler ve fiş
// tutarları, "Kurallar / Parametreler" paneli.
//
// Hiçbir tutar burada hesaplanmaz (K32): hangi fiyatın uygulanacağı ve fiş
// tutarı API'den (cekirdek: FiyatBelirlemeKurali, BirimFiyat.tutar) gelir.
// Fiyatlandırma fiş başına, kullanıcının düğmesiyle olur (K37).

import { useCallback, useEffect, useMemo, useState, type FormEvent } from 'react';
import { ApiHatasi, apiGet, apiPost } from '../api';
import { kgGoster, tarihGoster, tlGoster, tlKgGoster, zamanGoster } from '../bicim';
import { Etiket } from '../bilesenler/Etiket';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import type { BekleyenFis, FisFiyati, FiyatIstegi, GunlukFiyat, IslemOzeti, KaliteSinifi, Uretici } from '../tipler';

type Hatalar = Partial<Record<'tarih' | 'kaliteSinifiKodu' | 'birimFiyat' | 'genel', string>>;

/** Tarayıcının bugünü, yalnızca formdaki varsayılan değer için (hesapta kullanılmaz). */
function bugunMetni(): string {
  const d = new Date();
  const iki = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${iki(d.getMonth() + 1)}-${iki(d.getDate())}`;
}

// ---------------------------------------------------------------- fiyat girişi

function FiyatFormu({ siniflar, kaydedildi }: { siniflar: KaliteSinifi[]; kaydedildi: (o: IslemOzeti) => void }) {
  const [form, setForm] = useState<FiyatIstegi>({ tarih: bugunMetni(), kaliteSinifiKodu: '', birimFiyat: '' });
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  function degistir<K extends keyof FiyatIstegi>(alan: K, deger: FiyatIstegi[K]) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setHatalar({});
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik: Hatalar = {};
    if (!form.tarih) eksik.tarih = 'Tarih seçilmelidir.';
    if (!form.kaliteSinifiKodu) eksik.kaliteSinifiKodu = 'Kalite sınıfı seçilmelidir.';
    if (!form.birimFiyat.trim()) eksik.birimFiyat = 'Birim fiyat girilmelidir.';
    if (Object.keys(eksik).length > 0) {
      setHatalar(eksik);
      return;
    }
    setGonderiliyor(true);
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/gunluk-fiyatlar', form);
      setForm((f) => ({ ...f, kaliteSinifiKodu: '', birimFiyat: '' }));
      kaydedildi(y.islem);
    } catch (err) {
      if (err instanceof ApiHatasi && (err.alan === 'tarih' || err.alan === 'kaliteSinifiKodu' || err.alan === 'birimFiyat')) {
        setHatalar({ [err.alan]: err.message });
      } else {
        setHatalar({ genel: err instanceof Error ? err.message : 'Bilinmeyen hata.' });
      }
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <form onSubmit={gonder} noValidate className="space-y-3 rounded-lg border border-slate-200 bg-white p-4">
      <h3 className="font-semibold">Günlük fiyat gir</h3>
      <Alan etiket="Tarih" zorunlu hata={hatalar.tarih} ipucu="Fiyatın geçerli olduğu gün">
        <input type="date" className={girdiSinifi(hatalar.tarih)} value={form.tarih}
          onChange={(e) => degistir('tarih', e.target.value)} />
      </Alan>
      <Alan etiket="Kalite sınıfı" zorunlu hata={hatalar.kaliteSinifiKodu} ipucu="Fiyat sınıfa bağlı (VARSAYIM, S6)">
        <select className={girdiSinifi(hatalar.kaliteSinifiKodu)} value={form.kaliteSinifiKodu}
          onChange={(e) => degistir('kaliteSinifiKodu', e.target.value)}>
          <option value="">Seçin…</option>
          {siniflar.filter((s) => s.aktif).map((s) => <option key={s.kod} value={s.kod}>{s.ad}</option>)}
        </select>
      </Alan>
      <Alan etiket="Birim fiyat (TL/kg)" zorunlu hata={hatalar.birimFiyat} ipucu="ör. 285,50 — sıfırdan büyük, en fazla 2 ondalık">
        <input className={girdiSinifi(hatalar.birimFiyat)} value={form.birimFiyat} inputMode="decimal"
          onChange={(e) => degistir('birimFiyat', e.target.value)} />
      </Alan>
      {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}
      <button type="submit" disabled={gonderiliyor}
        className="rounded bg-emerald-700 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50">
        {gonderiliyor ? 'Kaydediliyor…' : 'Fiyatı kaydet'}
      </button>
      <p className="text-xs text-slate-500">
        Bir gün ve sınıf için tek fiyat; girilen fiyat düzeltilemez <Etiket tur="VARSAYIM" /> (S16, S26).
        Fiyat girmek fişleri kendiliğinden fiyatlandırmaz.
      </p>
    </form>
  );
}

// ---------------------------------------------------------------- parametreler

function ParametrePaneli() {
  return (
    <section aria-label="Kurallar ve parametreler" className="space-y-2 rounded-lg border border-slate-200 bg-white p-4 text-sm">
      <h3 className="font-semibold">Kurallar / Parametreler</h3>
      <ul className="list-disc space-y-1 pl-5">
        <li>Fiyat kalite sınıfına bağlıdır: tarih + sınıf → TL/kg <Etiket tur="VARSAYIM" /> (S6).
          "Tek baz fiyat × sınıf çarpanı" seçeneği <Etiket tur="ACIK" />.</li>
        <li>Fişe <strong>teslim (tartım) gününün</strong> fiyatı uygulanır, ödeme gününki değil <Etiket tur="VARSAYIM" /> (S7).</li>
        <li>O gün o sınıfın fiyatı yoksa önceki güne bakılmaz; fiş fiyatlandırılamaz (Gİ-10).</li>
        <li>Günde tek fiyat; gün içi değişim ve düzeltme yok <Etiket tur="VARSAYIM" /> (S16, S26).</li>
        <li>Fiş tutarı = kesin net × birim fiyat, kuruşa <strong>bir kez</strong> yuvarlanır, yarım yukarı <Etiket tur="VARSAYIM" /> (Gİ-11, S9).</li>
        <li>Fiyatlandırılan fişin tutarı, günün fiyatı sonradan değişse de değişmez (S26).</li>
      </ul>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

export function FiyatSayfasi() {
  const [fiyatlar, setFiyatlar] = useState<GunlukFiyat[]>([]);
  const [bekleyenler, setBekleyenler] = useState<BekleyenFis[] | null>(null);
  const [fisFiyatlari, setFisFiyatlari] = useState<FisFiyati[]>([]);
  const [siniflar, setSiniflar] = useState<KaliteSinifi[]>([]);
  const [ureticiler, setUreticiler] = useState<Uretici[]>([]);
  const [hata, setHata] = useState<string | null>(null);
  const [satirHatasi, setSatirHatasi] = useState<Record<number, string>>({});
  const [isleniyor, setIsleniyor] = useState<number | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);

  const yenile = useCallback(() => {
    Promise.all([
      apiGet<GunlukFiyat[]>('/api/gunluk-fiyatlar'),
      apiGet<BekleyenFis[]>('/api/fis-fiyatlari/bekleyenler'),
      apiGet<FisFiyati[]>('/api/fis-fiyatlari'),
    ])
      .then(([g, b, f]) => {
        setFiyatlar(g);
        setBekleyenler(b);
        setFisFiyatlari(f);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);

  useEffect(() => {
    yenile();
    Promise.all([
      apiGet<KaliteSinifi[]>('/api/parametreler/kalite-siniflari'),
      apiGet<Uretici[]>('/api/ureticiler'),
    ])
      .then(([s, u]) => {
        setSiniflar(s);
        setUreticiler(u);
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, [yenile]);

  const ureticiAdi = useMemo(() => new Map(ureticiler.map((u) => [u.id, u.adSoyad])), [ureticiler]);
  const sinifAdi = useMemo(() => new Map(siniflar.map((s) => [s.kod, s.ad])), [siniflar]);
  // Tablo için yalnızca gruplama (hesap değil): gün → sınıf → fiyat.
  const gunler = useMemo(() => {
    const m = new Map<string, Map<string, string>>();
    for (const f of fiyatlar) {
      if (!m.has(f.tarih)) m.set(f.tarih, new Map());
      m.get(f.tarih)?.set(f.kaliteSinifiKodu, f.birimFiyat);
    }
    return [...m.entries()];
  }, [fiyatlar]);

  async function fiyatlandir(fisId: number) {
    setIsleniyor(fisId);
    setSatirHatasi({});
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/fis-fiyatlari', { fisId });
      setSonIslem(y.islem);
      yenile();
    } catch (err) {
      setSatirHatasi({ [fisId]: err instanceof Error ? err.message : 'Bilinmeyen hata.' });
    } finally {
      setIsleniyor(null);
    }
  }

  function fiyatKaydedildi(o: IslemOzeti) {
    setSonIslem(o);
    yenile();
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <h2 className="text-2xl font-semibold">Günlük Fiyat</h2>
        <Etiket tur="TASLAK" />
      </div>
      <p className="text-sm text-slate-600">
        Her gün her kalite sınıfı için TL/kg fiyat girilir. Kalitesi belirlenen fiş, teslim gününün fiyatıyla
        fiyatlandırılır; tutarı sistem hesaplar.
      </p>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}
      {hata && <p role="alert" className="text-sm text-red-700">Veri alınamadı: {hata}</p>}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-4">
          <section aria-label="Fiyatlandırılmayı bekleyen fişler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Fiyatlandırılmayı bekleyen fişler ({bekleyenler?.length ?? 0})</h3>
            {!bekleyenler && !hata && <p className="text-sm text-slate-500">Yükleniyor…</p>}
            {bekleyenler && bekleyenler.length === 0 && (
              <p className="text-sm text-slate-500">Kalitesi belirlenmiş, fiyat bekleyen fiş yok.</p>
            )}
            {bekleyenler && bekleyenler.length > 0 && (
              <div className="overflow-x-auto">
                <table className="w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-1.5 [&_th]:px-1.5">
                  <thead className="text-left text-slate-500">
                    <tr>
                      <th>Fiş</th><th>Üretici</th><th>Fiyat günü</th><th>Sınıf</th>
                      <th className="text-right">Kesin net</th><th className="text-right">Birim fiyat</th>
                      <th className="text-right">Tutar</th><th />
                    </tr>
                  </thead>
                  <tbody>
                    {bekleyenler.map((b) => (
                      <tr key={b.fisId} className="border-t border-slate-100 align-top">
                        <td className="py-1.5">#{b.fisId}</td>
                        <td className="min-w-32 whitespace-normal">{ureticiAdi.get(b.ureticiId) ?? `#${b.ureticiId}`}</td>
                        <td>{tarihGoster(b.fiyatTarihi)}</td>
                        {b.onizleme ? (
                          <>
                            <td>{sinifAdi.get(b.onizleme.kaliteSinifiKodu) ?? b.onizleme.kaliteSinifiKodu}</td>
                            <td className="text-right">{kgGoster(b.onizleme.net)}</td>
                            <td className="text-right">{tlKgGoster(b.onizleme.birimFiyat)}</td>
                            <td className="text-right font-semibold">{tlGoster(b.onizleme.tutar)}</td>
                            <td>
                              <button type="button" disabled={isleniyor !== null} onClick={() => fiyatlandir(b.fisId)}
                                className="rounded bg-emerald-700 px-2 py-0.5 text-white hover:bg-emerald-800 disabled:opacity-50">
                                {isleniyor === b.fisId ? 'İşleniyor…' : 'Fiyatlandır'}
                              </button>
                              {satirHatasi[b.fisId] && <div role="alert" className="text-xs text-red-700">{satirHatasi[b.fisId]}</div>}
                            </td>
                          </>
                        ) : (
                          <td colSpan={5} className="max-w-0 whitespace-normal text-red-700">
                            Fiyatlandırılamaz: {b.hata?.mesaj}
                          </td>
                        )}
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            )}
          </section>

          <section aria-label="Günlük fiyatlar" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Günlük fiyatlar (TL/kg)</h3>
            <div className="overflow-x-auto">
              <table className="w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2">
                <thead className="text-left text-slate-500">
                  <tr>
                    <th>Gün</th>
                    {siniflar.map((s) => <th key={s.kod} className="text-right">{s.ad}</th>)}
                  </tr>
                </thead>
                <tbody>
                  {gunler.map(([gun, sinifFiyatlari]) => (
                    <tr key={gun} className="border-t border-slate-100">
                      <td className="py-1.5">{tarihGoster(gun)}</td>
                      {siniflar.map((s) => {
                        const f = sinifFiyatlari.get(s.kod);
                        return (
                          <td key={s.kod} className="text-right">
                            {f ? tlKgGoster(f) : <span className="text-xs text-red-700">fiyat yok</span>}
                          </td>
                        );
                      })}
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <section aria-label="Fiyatlandırılmış fişler" className="rounded-lg border border-slate-200 bg-white p-4">
            <h3 className="mb-2 font-semibold">Fiyatlandırılmış fişler ({fisFiyatlari.length})</h3>
            <div className="overflow-x-auto">
              <table className="w-full whitespace-nowrap text-sm tabular-nums [&_td]:px-2 [&_th]:px-2">
                <thead className="text-left text-slate-500">
                  <tr>
                    <th>Fiş</th><th>Fiyatlandırma</th><th>Fiyat günü</th><th>Sınıf</th>
                    <th className="text-right">Kesin net</th><th className="text-right">Birim fiyat</th>
                    <th className="text-right">Tutar</th>
                  </tr>
                </thead>
                <tbody>
                  {fisFiyatlari.map((f) => (
                    <tr key={f.fisId} className="border-t border-slate-100">
                      <td className="py-1.5">#{f.fisId}</td>
                      <td>{zamanGoster(f.zaman)}</td>
                      <td>{tarihGoster(f.fiyatTarihi)}</td>
                      <td>{sinifAdi.get(f.kaliteSinifiKodu) ?? f.kaliteSinifiKodu}</td>
                      <td className="text-right">{kgGoster(f.net)}</td>
                      <td className="text-right">{tlKgGoster(f.birimFiyat)}</td>
                      <td className="text-right font-semibold">{tlGoster(f.tutar)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          </section>

          <ParametrePaneli />
        </div>

        <FiyatFormu siniflar={siniflar} kaydedildi={fiyatKaydedildi} />
      </div>
    </div>
  );
}
