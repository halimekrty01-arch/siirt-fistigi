// Üretici Kaydı ekranı (Gİ-01, Gİ-02, Gİ-03): liste, arama, filtre, ekleme formu,
// detay kartı ve düzenleme formu. Kurallar (TC kontrol hanesi, IBAN, benzersizlik) API'de, cekirdek'te
// denetlenir (K9, K32); bu ekran yalnızca "boş bırakılamaz" denetimini kendisi
// yapar ve API'nin hatasını ilgili alanın altında gösterir.

import { useEffect, useMemo, useState, type FormEvent } from 'react';
import { Link } from 'react-router';
import { ApiHatasi, apiGet, apiPost, apiPut } from '../api';
import { kgGoster, tlGoster, zamanGoster } from '../bicim';
import { DurumRozeti } from '../bilesenler/FisDurumAkisi';
import { Etiket } from '../bilesenler/Etiket';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import type { AvansDurumu, FisFiyati, HesapOzeti, IslemOzeti, KaliteAnalizi, KantarFisi, KayitTuru, Uretici, UreticiGuncellemeIstegi, UreticiIstegi } from '../tipler';

const KAYIT_TURLERI: { deger: KayitTuru; ad: string }[] = [
  { deger: 'URETICI', ad: 'Üretici' },
  { deger: 'TUCCAR', ad: 'Tüccar' },
  { deger: 'ORTAK', ad: 'Ortak' },
];

function turAdi(t: KayitTuru) {
  return KAYIT_TURLERI.find((k) => k.deger === t)?.ad ?? t;
}

const BOS_FORM: UreticiIstegi = {
  adSoyad: '',
  kimlikNo: '',
  kayitTuru: '',
  telefon: '',
  koyBolge: '',
  iban: '',
};

type Hatalar = Partial<Record<keyof UreticiIstegi | 'genel', string>>;

/** Yalnızca zorunluluk: biçim kuralları API'de (tek yerde). */
function zorunluAlanlar(f: UreticiIstegi): Hatalar {
  const h: Hatalar = {};
  if (!f.adSoyad.trim()) h.adSoyad = 'Ad-soyad / ünvan girilmelidir.';
  if (!f.kimlikNo.trim()) h.kimlikNo = 'TC ya da vergi numarası girilmelidir.';
  if (!f.kayitTuru) h.kayitTuru = 'Kayıt türü seçilmelidir.';
  return h;
}

// ---------------------------------------------------------------- form

function UreticiFormu({ eklendi }: { eklendi: (u: Uretici, o: IslemOzeti) => void }) {
  const [form, setForm] = useState<UreticiIstegi>(BOS_FORM);
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  function degistir<K extends keyof UreticiIstegi>(alan: K, deger: UreticiIstegi[K]) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setHatalar((h) => ({ ...h, [alan]: undefined, genel: undefined }));
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    const eksik = zorunluAlanlar(form);
    if (Object.keys(eksik).length > 0) {
      setHatalar(eksik);
      return;
    }
    setGonderiliyor(true);
    try {
      const yanit = await apiPost<{ uretici: Uretici; islem: IslemOzeti }>('/api/ureticiler', form);
      setForm(BOS_FORM);
      setHatalar({});
      eklendi(yanit.uretici, yanit.islem);
    } catch (err) {
      if (err instanceof ApiHatasi && err.alan && err.alan in BOS_FORM) {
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
      <h3 className="font-semibold">Yeni üretici</h3>

      <Alan etiket="Ad-soyad / Ünvan" zorunlu hata={hatalar.adSoyad}>
        <input className={girdiSinifi(hatalar.adSoyad)} value={form.adSoyad}
          onChange={(e) => degistir('adSoyad', e.target.value)} />
      </Alan>

      <Alan etiket="TC Kimlik No / Vergi No" zorunlu hata={hatalar.kimlikNo}
        ipucu="11 hane: TC (kontrol haneleri denetlenir) · 10 hane: vergi no">
        <input className={girdiSinifi(hatalar.kimlikNo)} value={form.kimlikNo} inputMode="numeric"
          onChange={(e) => degistir('kimlikNo', e.target.value)} />
      </Alan>

      <Alan etiket="Kayıt türü" zorunlu hata={hatalar.kayitTuru}
        ipucu={<><Etiket tur="VARSAYIM" /> Seçenekler ve hesaba etkisi müşteriyle doğrulanacak (S3).</>}>
        <select className={girdiSinifi(hatalar.kayitTuru)} value={form.kayitTuru}
          onChange={(e) => degistir('kayitTuru', e.target.value as KayitTuru | '')}>
          <option value="">Seçin…</option>
          {KAYIT_TURLERI.map((k) => (
            <option key={k.deger} value={k.deger}>{k.ad}</option>
          ))}
        </select>
      </Alan>

      <Alan etiket="Telefon (cep)" hata={hatalar.telefon} ipucu="İsteğe bağlı · ör. 0532 123 45 67">
        <input className={girdiSinifi(hatalar.telefon)} value={form.telefon} inputMode="tel"
          onChange={(e) => degistir('telefon', e.target.value)} />
      </Alan>

      <Alan etiket="Köy / Bölge" hata={hatalar.koyBolge} ipucu="İsteğe bağlı · ör. Kurtalan">
        <input className={girdiSinifi(hatalar.koyBolge)} value={form.koyBolge}
          onChange={(e) => degistir('koyBolge', e.target.value)} />
      </Alan>

      <Alan etiket="IBAN" hata={hatalar.iban} ipucu="İsteğe bağlı · TR + 24 rakam, kontrol hanesi denetlenir">
        <input className={girdiSinifi(hatalar.iban)} value={form.iban}
          onChange={(e) => degistir('iban', e.target.value)} />
      </Alan>

      {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}

      <button type="submit" disabled={gonderiliyor}
        className="rounded bg-emerald-700 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50">
        {gonderiliyor ? 'Kaydediliyor…' : 'Kaydet'}
      </button>
    </form>
  );
}

// ---------------------------------------------------------------- düzenleme (Gİ-02)

type DuzenlemeHatalari = Partial<Record<keyof UreticiGuncellemeIstegi | 'genel', string>>;

/**
 * Seçili üreticinin bilgilerini değiştirir (K47). Kimlik no salt okunur: üreticiyi o
 * tanımlar (VARSAYIM, S3). IBAN maskeli geldiği için form onu dolduramaz; kullanıcı
 * "IBAN'ı değiştir"i işaretlemezse API'ye null gider ve IBAN aynen kalır.
 */
function DuzenlemeFormu({ u, guncellendi, vazgec }: {
  u: Uretici; guncellendi: (u: Uretici, o: IslemOzeti) => void; vazgec: () => void;
}) {
  const [form, setForm] = useState({
    adSoyad: u.adSoyad, kayitTuru: u.kayitTuru, telefon: u.telefon ?? '', koyBolge: u.koyBolge ?? '',
  });
  const [ibanDegisir, setIbanDegisir] = useState(false);
  const [iban, setIban] = useState('');
  const [hatalar, setHatalar] = useState<DuzenlemeHatalari>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  function degistir<K extends keyof typeof form>(alan: K, deger: (typeof form)[K]) {
    setForm((f) => ({ ...f, [alan]: deger }));
    setHatalar((h) => ({ ...h, [alan]: undefined, genel: undefined }));
  }

  async function gonder(e: FormEvent) {
    e.preventDefault();
    if (!form.adSoyad.trim()) {
      setHatalar({ adSoyad: 'Ad-soyad / ünvan girilmelidir.' });
      return;
    }
    setGonderiliyor(true);
    try {
      const govde: UreticiGuncellemeIstegi = { ...form, iban: ibanDegisir ? iban : null };
      const yanit = await apiPut<{ uretici: Uretici; islem: IslemOzeti }>(`/api/ureticiler/${u.id}`, govde);
      guncellendi(yanit.uretici, yanit.islem);
    } catch (err) {
      if (err instanceof ApiHatasi && err.alan && ['adSoyad', 'kayitTuru', 'telefon', 'koyBolge', 'iban'].includes(err.alan)) {
        setHatalar({ [err.alan]: err.message });
      } else {
        setHatalar({ genel: err instanceof Error ? err.message : 'Bilinmeyen hata.' });
      }
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <form onSubmit={gonder} noValidate aria-label="Üretici düzenleme"
      className="space-y-3 rounded-lg border border-amber-300 bg-amber-50/40 p-4">
      <h3 className="font-semibold">Düzenle: {u.adSoyad}</h3>

      <Alan etiket="TC Kimlik No / Vergi No"
        ipucu={<><Etiket tur="VARSAYIM" /> Değiştirilemez: üreticiyi kimlik no tanımlar (S3).</>}>
        <input className={girdiSinifi()} value={`${u.kimlikTuru} ${u.kimlikNoMaskeli}`} readOnly disabled />
      </Alan>

      <Alan etiket="Ad-soyad / Ünvan" zorunlu hata={hatalar.adSoyad}>
        <input className={girdiSinifi(hatalar.adSoyad)} value={form.adSoyad}
          onChange={(e) => degistir('adSoyad', e.target.value)} />
      </Alan>

      <Alan etiket="Kayıt türü" zorunlu hata={hatalar.kayitTuru}>
        <select className={girdiSinifi(hatalar.kayitTuru)} value={form.kayitTuru}
          onChange={(e) => degistir('kayitTuru', e.target.value as KayitTuru)}>
          {KAYIT_TURLERI.map((k) => (
            <option key={k.deger} value={k.deger}>{k.ad}</option>
          ))}
        </select>
      </Alan>

      <Alan etiket="Telefon (cep)" hata={hatalar.telefon} ipucu="Boş bırakılırsa silinir">
        <input className={girdiSinifi(hatalar.telefon)} value={form.telefon} inputMode="tel"
          onChange={(e) => degistir('telefon', e.target.value)} />
      </Alan>

      <Alan etiket="Köy / Bölge" hata={hatalar.koyBolge} ipucu="Boş bırakılırsa silinir">
        <input className={girdiSinifi(hatalar.koyBolge)} value={form.koyBolge}
          onChange={(e) => degistir('koyBolge', e.target.value)} />
      </Alan>

      <Alan etiket="IBAN" hata={hatalar.iban}
        ipucu={ibanDegisir ? 'Boş bırakılırsa IBAN silinir' : `Şu an: ${u.ibanMaskeli ?? '—'} (maskeli, değişmeyecek)`}>
        <label className="mb-1 flex items-center gap-2 text-sm">
          <input type="checkbox" checked={ibanDegisir}
            onChange={(e) => { setIbanDegisir(e.target.checked); setHatalar((h) => ({ ...h, iban: undefined })); }} />
          IBAN'ı değiştir
        </label>
        {ibanDegisir && (
          <input className={girdiSinifi(hatalar.iban)} value={iban} placeholder="TR + 24 rakam"
            onChange={(e) => { setIban(e.target.value); setHatalar((h) => ({ ...h, iban: undefined })); }} />
        )}
      </Alan>

      <p className="text-xs text-slate-500">
        Geçmiş fişler ve ödemeler değişmez (Gİ-02). Eski değerler yalnızca işlem özetinde görünür
        (<Etiket tur="VARSAYIM" />, S3).
      </p>

      {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}

      <div className="flex gap-2">
        <button type="submit" disabled={gonderiliyor}
          className="rounded bg-emerald-700 px-4 py-2 text-sm font-medium text-white hover:bg-emerald-800 disabled:opacity-50">
          {gonderiliyor ? 'Kaydediliyor…' : 'Değişiklikleri kaydet'}
        </button>
        <button type="button" onClick={vazgec}
          className="rounded border border-slate-300 px-4 py-2 text-sm hover:bg-slate-100">Vazgeç</button>
      </div>
    </form>
  );
}

// ---------------------------------------------------------------- detay

/** Üreticinin kantar fişleri, varsa kesin netleri ve tutarları, API'den (en yeni başta). Toplam alınmaz (K32). */
function GecmisTeslimatlar({ ureticiId }: { ureticiId: number }) {
  const [fisler, setFisler] = useState<KantarFisi[] | null>(null);
  const [netler, setNetler] = useState<Map<number, string>>(new Map());
  const [tutarlar, setTutarlar] = useState<Map<number, string>>(new Map());
  const [hata, setHata] = useState<string | null>(null);

  useEffect(() => {
    setFisler(null);
    Promise.all([
      apiGet<KantarFisi[]>(`/api/kantar-fisleri?ureticiId=${ureticiId}`),
      apiGet<KaliteAnalizi[]>('/api/kalite-analizleri'),
      apiGet<FisFiyati[]>('/api/fis-fiyatlari'),
    ])
      .then(([f, a, p]) => {
        setFisler(f);
        setNetler(new Map(a.map((x) => [x.fisId, x.net])));
        setTutarlar(new Map(p.map((x) => [x.fisId, x.tutar])));
      })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, [ureticiId]);

  if (hata) return <span className="text-red-700">Alınamadı: {hata}</span>;
  if (!fisler) return <span className="text-slate-500">Yükleniyor…</span>;
  if (fisler.length === 0) return <span className="text-slate-500">Henüz teslimat yok.</span>;
  return (
    <ul className="space-y-1">
      {fisler.map((f) => (
        <li key={f.id} className="flex flex-wrap items-center gap-2">
          <Link to={`/kantar?fis=${f.id}`} className="text-emerald-700 hover:underline">Fiş #{f.id}</Link>
          <span className="text-slate-500">{zamanGoster(f.tartimZamani)}</span>
          <span>tartım neti {kgGoster(f.tartimNeti)}</span>
          {netler.has(f.id) && <span className="font-medium">· kesin net {kgGoster(netler.get(f.id) ?? '')}</span>}
          {tutarlar.has(f.id) && <span className="font-medium">· tutar {tlGoster(tutarlar.get(f.id) ?? '')}</span>}
          <DurumRozeti durum={f.durum} />
        </li>
      ))}
    </ul>
  );
}

/** Üreticinin açık avans toplamı, API'den (K32). Mahsup Ödeme modülünde. */
function AcikAvans({ ureticiId }: { ureticiId: number }) {
  const [d, setD] = useState<AvansDurumu | null>(null);
  useEffect(() => {
    setD(null);
    apiGet<AvansDurumu>(`/api/ureticiler/${ureticiId}/avans-durumu`).then(setD).catch(() => setD(null));
  }, [ureticiId]);
  if (!d) return <span className="text-slate-500">—</span>;
  return (
    <span>
      <span className="font-medium">{tlGoster(d.acikAvansToplami)}</span>
      <span className="text-slate-500"> ({d.avansSayisi} avans) · </span>
      <Link to="/avans-kesinti" className="text-emerald-700 hover:underline">Avanslar</Link>
    </span>
  );
}

/**
 * Şimdi ödeme yapılsa üreticinin eline geçecek tutar: fiş tutarları − kesintiler −
 * avans mahsubu. Hesap cekirdek'te (OdemeHesaplayici), burada yalnızca gösterim (K32).
 */
function NetAlacak({ ureticiId }: { ureticiId: number }) {
  const [o, setO] = useState<HesapOzeti | null>(null);
  useEffect(() => {
    setO(null);
    apiGet<HesapOzeti>(`/api/ureticiler/${ureticiId}/hesap-ozeti`).then(setO).catch(() => setO(null));
  }, [ureticiId]);
  if (!o) return <span className="text-slate-500">—</span>;
  return (
    <span>
      {o.netOdeme !== null
        ? <span className="font-medium">{tlGoster(o.netOdeme)}</span>
        : <span className="text-slate-500">{o.aciklama}</span>}
      <span className="text-slate-500"> ({o.odenecekFisSayisi} fiş ödenecek, {o.bekleyenFisSayisi} fiş bekliyor) · </span>
      <Link to="/odeme" className="text-emerald-700 hover:underline">Ödeme</Link>
    </span>
  );
}

function DetayKarti({ u, duzenle }: { u: Uretici; duzenle: () => void }) {
  const satirlar: [string, React.ReactNode][] = [
    ['Kimlik', `${u.kimlikTuru} ${u.kimlikNoMaskeli}`],
    ['Kayıt türü', <>{turAdi(u.kayitTuru)} <Etiket tur="VARSAYIM" /></>],
    ['Telefon', u.telefon ?? '—'],
    ['Köy / Bölge', u.koyBolge ?? '—'],
    ['IBAN', u.ibanMaskeli ?? '—'],
  ];
  return (
    <section aria-label="Üretici detayı" className="space-y-3 rounded-lg border border-slate-200 bg-white p-4">
      <div className="flex items-start justify-between gap-2">
        <div>
          <h3 className="text-lg font-semibold">{u.adSoyad}</h3>
          <p className="text-xs text-slate-500">Uretici #{u.id}</p>
        </div>
        <button type="button" onClick={duzenle}
          className="rounded border border-slate-300 px-3 py-1 text-sm hover:bg-slate-100">Düzenle</button>
      </div>
      <dl className="grid grid-cols-[8rem_1fr] gap-y-1 text-sm">
        {satirlar.map(([k, v]) => (
          <div key={k} className="contents">
            <dt className="text-slate-500">{k}</dt>
            <dd>{v}</dd>
          </div>
        ))}
      </dl>
      <p className="text-xs text-slate-500">
        <Etiket tur="VARSAYIM" /> Kimlik ve IBAN maskeli gösterilir; tam değeri kimin göreceği AÇIK (S21, KVKK).
      </p>

      <h4 className="border-t border-slate-200 pt-3 font-medium">Özet</h4>
      <dl className="grid grid-cols-[10rem_1fr] gap-y-2 text-sm">
        <dt className="text-slate-500">Hesap dökümü</dt>
        <dd><Link to={`/rapor?rapor=uretici&ureticiId=${u.id}`} className="text-emerald-700 hover:underline">Raporlama → üretici hesap dökümü</Link></dd>
        <dt className="text-slate-500">Geçmiş teslimatlar</dt>
        <dd><GecmisTeslimatlar ureticiId={u.id} /></dd>
        <dt className="text-slate-500">Açık avans</dt>
        <dd><AcikAvans ureticiId={u.id} /></dd>
        <dt className="text-slate-500">Net alacak</dt>
        <dd><NetAlacak ureticiId={u.id} /></dd>
      </dl>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

export function UreticiSayfasi() {
  const [ureticiler, setUreticiler] = useState<Uretici[] | null>(null);
  const [yuklemeHatasi, setYuklemeHatasi] = useState<string | null>(null);
  const [arama, setArama] = useState('');
  const [turFiltresi, setTurFiltresi] = useState<KayitTuru | ''>('');
  const [seciliId, setSeciliId] = useState<number | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null>(null);
  const [duzenleniyor, setDuzenleniyor] = useState(false);

  useEffect(() => {
    apiGet<Uretici[]>('/api/ureticiler')
      .then(setUreticiler)
      .catch((e: unknown) => setYuklemeHatasi(e instanceof Error ? e.message : String(e)));
  }, []);

  // Arama bir iş kuralı değil, görüntüleme: üretici numarası (#3 ya da 3), ad, köy ya da maskeli kimliğin başı (Gİ-03).
  const gorunen = useMemo(() => {
    const q = arama.trim().toLocaleLowerCase('tr');
    return (ureticiler ?? []).filter(
      (u) =>
        (turFiltresi === '' || u.kayitTuru === turFiltresi) &&
        (q === '' ||
          String(u.id) === q.replace(/^#/, '') ||
          u.adSoyad.toLocaleLowerCase('tr').includes(q) ||
          (u.koyBolge ?? '').toLocaleLowerCase('tr').includes(q) ||
          u.kimlikNoMaskeli.startsWith(q)),
    );
  }, [ureticiler, arama, turFiltresi]);

  const secili = ureticiler?.find((u) => u.id === seciliId) ?? null;

  function eklendi(u: Uretici, o: IslemOzeti) {
    setUreticiler((l) => [...(l ?? []), u]);
    setSeciliId(u.id);
    setSonIslem(o);
  }

  function guncellendi(u: Uretici, o: IslemOzeti) {
    setUreticiler((l) => (l ?? []).map((x) => (x.id === u.id ? u : x)));
    setDuzenleniyor(false);
    setSonIslem(o);
  }

  function sec(id: number) {
    setSeciliId(id);
    setDuzenleniyor(false);
  }

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <h2 className="text-2xl font-semibold">Üretici Kaydı</h2>
        <Etiket tur="TASLAK" />
      </div>
      <p className="text-sm text-slate-600">
        İlk beş kayıt kurgusal örnek veridir. Kayıtlar veritabanında kalıcıdır; uygulama
        yeniden başlatılınca silinmez (K43).
      </p>

      {sonIslem && <IslemOzetiPaneli ozet={sonIslem} kapat={() => setSonIslem(null)} />}

      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_22rem]">
        <div className="space-y-4">
          <section aria-label="Üretici listesi" className="rounded-lg border border-slate-200 bg-white p-4">
            <div className="mb-3 flex flex-wrap gap-2">
              <input type="search" placeholder="No, ad, köy ya da kimlik no başı…" value={arama}
                onChange={(e) => setArama(e.target.value)}
                className="min-w-56 flex-1 rounded border border-slate-300 px-2 py-1.5 text-sm" />
              <select value={turFiltresi} onChange={(e) => setTurFiltresi(e.target.value as KayitTuru | '')}
                aria-label="Kayıt türü filtresi" className="rounded border border-slate-300 px-2 py-1.5 text-sm">
                <option value="">Tüm türler</option>
                {KAYIT_TURLERI.map((k) => (
                  <option key={k.deger} value={k.deger}>{k.ad}</option>
                ))}
              </select>
            </div>

            {yuklemeHatasi && <p role="alert" className="text-sm text-red-700">Liste alınamadı: {yuklemeHatasi}</p>}
            {!ureticiler && !yuklemeHatasi && <p className="text-sm text-slate-500">Yükleniyor…</p>}
            {ureticiler && (
              <table className="w-full text-sm">
                <thead className="text-left text-slate-500">
                  <tr>
                    <th className="py-1">#</th>
                    <th>Ad-soyad / Ünvan</th>
                    <th>Kimlik</th>
                    <th>Tür</th>
                    <th>Köy / Bölge</th>
                  </tr>
                </thead>
                <tbody>
                  {gorunen.map((u) => (
                    <tr key={u.id} onClick={() => sec(u.id)}
                      className={`cursor-pointer border-t border-slate-100 hover:bg-emerald-50 ${
                        u.id === seciliId ? 'bg-emerald-100' : ''}`}>
                      <td className="py-1.5 text-slate-500">{u.id}</td>
                      <td>
                        <button type="button" className="text-left hover:underline" onClick={() => sec(u.id)}>
                          {u.adSoyad}
                        </button>
                      </td>
                      <td className="font-mono text-xs">{u.kimlikTuru} {u.kimlikNoMaskeli}</td>
                      <td>{turAdi(u.kayitTuru)}</td>
                      <td>{u.koyBolge ?? '—'}</td>
                    </tr>
                  ))}
                  {gorunen.length === 0 && (
                    <tr><td colSpan={5} className="py-3 text-center text-slate-500">Eşleşen üretici yok.</td></tr>
                  )}
                </tbody>
              </table>
            )}
            <p className="mt-2 text-xs text-slate-500">
              {gorunen.length} / {ureticiler?.length ?? 0} üretici gösteriliyor.
            </p>
          </section>

          {secili ? (
            <DetayKarti u={secili} duzenle={() => setDuzenleniyor(true)} />
          ) : (
            <p className="text-sm text-slate-500">Detay için listeden bir üretici seçin.</p>
          )}
        </div>

        {secili && duzenleniyor
          ? <DuzenlemeFormu key={secili.id} u={secili} guncellendi={guncellendi} vazgec={() => setDuzenleniyor(false)} />
          : <UreticiFormu eklendi={eklendi} />}
      </div>
    </div>
  );
}
