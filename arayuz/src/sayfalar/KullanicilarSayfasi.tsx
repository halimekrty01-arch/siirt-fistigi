// Kullanıcılar (K55, yalnız Yönetici): liste, yeni kullanıcı, ad-soyad / rol /
// aktiflik değiştirme, parola sıfırlama ve rol × işlem tablosu. Kurallar
// (ad biçimi, parola uzunluğu, son yönetici) API'de — cekirdek
// KullaniciYonetimi; burada yalnızca hata alanın altında gösterilir (K32).
// Tablo GET /api/oturum'daki `islemler`den gelir (YetkiKurali), kopya değil.

import { useCallback, useEffect, useState, type FormEvent } from 'react';
import { Check, Minus, UserPlus } from 'lucide-react';
import { ApiHatasi, apiGet, apiPost, apiPut } from '../api';
import { Etiket } from '../bilesenler/Etiket';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { RolIkonu, SayfaIkonu } from '../bilesenler/Gorsel';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import { YetkiliAlan } from '../bilesenler/YetkiliAlan';
import { useOturum } from '../oturum';
import { ROLLER, type IslemOzeti, type KullaniciBilgisi } from '../tipler';

type Hatalar = Partial<Record<string, string>>;

function hatayaCevir(err: unknown, alanlar: string[]): Hatalar {
  if (err instanceof ApiHatasi && err.alan && alanlar.includes(err.alan)) return { [err.alan]: err.message };
  return { genel: err instanceof Error ? err.message : String(err) };
}

interface KullaniciIslemi { kullanici: KullaniciBilgisi; islem: IslemOzeti }

function YeniKullaniciFormu({ kaydedildi }: { kaydedildi: (o: IslemOzeti) => void }) {
  const bos = { kullaniciAdi: '', adSoyad: '', rol: 'KANTAR_GOREVLISI', parola: '' };
  const [f, setF] = useState(bos);
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  async function gonder(e: FormEvent) {
    e.preventDefault();
    setGonderiliyor(true);
    setHatalar({});
    try {
      const y = await apiPost<KullaniciIslemi>('/api/kullanicilar', f);
      setF(bos);
      kaydedildi(y.islem);
    } catch (err) {
      setHatalar(hatayaCevir(err, ['kullaniciAdi', 'adSoyad', 'rol', 'parola']));
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <form onSubmit={gonder} noValidate className="kart space-y-3 p-4">
      <h3 className="flex items-center gap-2 font-semibold text-emerald-950"><UserPlus className="h-4 w-4" /> Yeni kullanıcı</h3>
      <Alan etiket="Kullanıcı adı" zorunlu hata={hatalar.kullaniciAdi} ipucu="3–32 karakter: harf, rakam, . _ - (küçük harfe çevrilir).">
        <input value={f.kullaniciAdi} onChange={(e) => setF({ ...f, kullaniciAdi: e.target.value })} autoComplete="off" className={girdiSinifi(hatalar.kullaniciAdi)} />
      </Alan>
      <Alan etiket="Ad soyad" zorunlu hata={hatalar.adSoyad}>
        <input value={f.adSoyad} onChange={(e) => setF({ ...f, adSoyad: e.target.value })} className={girdiSinifi(hatalar.adSoyad)} />
      </Alan>
      <Alan etiket="Rol" zorunlu hata={hatalar.rol}>
        <select value={f.rol} onChange={(e) => setF({ ...f, rol: e.target.value })} className={girdiSinifi(hatalar.rol)}>
          {ROLLER.map((r) => <option key={r.kod} value={r.kod}>{r.ad}</option>)}
        </select>
      </Alan>
      <Alan etiket="İlk parola" zorunlu hata={hatalar.parola} ipucu="En az 8 karakter; kullanıcı adıyla aynı olamaz. Kişiye iletin; girince değiştirebilir.">
        <input type="password" autoComplete="new-password" value={f.parola} onChange={(e) => setF({ ...f, parola: e.target.value })} className={girdiSinifi(hatalar.parola)} />
      </Alan>
      {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}
      <button type="submit" disabled={gonderiliyor} className="dugme-ana">{gonderiliyor ? 'Kaydediliyor…' : 'Kullanıcıyı ekle'}</button>
      <p className="text-xs text-slate-500">Kurallar <Etiket tur="VARSAYIM" /> (S22): kullanıcı silinmez, pasifleştirilir.</p>
    </form>
  );
}

function DuzenlemePaneli({ k, bitti, vazgec }: { k: KullaniciBilgisi; bitti: (o: IslemOzeti) => void; vazgec: () => void }) {
  const [f, setF] = useState({ adSoyad: k.adSoyad, rol: k.rol, aktif: k.aktif });
  const [parola, setParola] = useState('');
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);

  async function kaydet(e: FormEvent) {
    e.preventDefault();
    setGonderiliyor(true);
    setHatalar({});
    try {
      const y = await apiPut<KullaniciIslemi>(`/api/kullanicilar/${encodeURIComponent(k.kullaniciAdi)}`, f);
      bitti(y.islem);
    } catch (err) {
      setHatalar(hatayaCevir(err, ['adSoyad', 'rol', 'aktif']));
    } finally {
      setGonderiliyor(false);
    }
  }

  async function sifirla(e: FormEvent) {
    e.preventDefault();
    setGonderiliyor(true);
    setHatalar({});
    try {
      const y = await apiPost<KullaniciIslemi>(`/api/kullanicilar/${encodeURIComponent(k.kullaniciAdi)}/parola`, { parola });
      setParola('');
      bitti(y.islem);
    } catch (err) {
      const h = hatayaCevir(err, ['parola']);
      setHatalar(h.parola ? { sifre: h.parola } : h);
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <div className="space-y-4">
      <form onSubmit={kaydet} noValidate className="kart space-y-3 p-4">
        <div className="flex items-center justify-between gap-2">
          <h3 className="font-semibold text-emerald-950">Düzenle: <code>{k.kullaniciAdi}</code></h3>
          <button type="button" onClick={vazgec} className="text-sm text-slate-500 hover:underline">Kapat</button>
        </div>
        <Alan etiket="Ad soyad" zorunlu hata={hatalar.adSoyad}>
          <input value={f.adSoyad} onChange={(e) => setF({ ...f, adSoyad: e.target.value })} className={girdiSinifi(hatalar.adSoyad)} />
        </Alan>
        <Alan etiket="Rol" zorunlu hata={hatalar.rol}>
          <select value={f.rol} onChange={(e) => setF({ ...f, rol: e.target.value })} className={girdiSinifi(hatalar.rol)}>
            {ROLLER.map((r) => <option key={r.kod} value={r.kod}>{r.ad}</option>)}
          </select>
        </Alan>
        <label className="flex items-center gap-2 text-sm">
          <input type="checkbox" checked={f.aktif} onChange={(e) => setF({ ...f, aktif: e.target.checked })} className="h-4 w-4 accent-emerald-700" />
          <span><strong>Aktif</strong> — işaret kaldırılırsa giriş yapamaz, açık oturumu kapanır</span>
        </label>
        {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}
        <button type="submit" disabled={gonderiliyor} className="dugme-ana">{gonderiliyor ? 'Kaydediliyor…' : 'Değişiklikleri kaydet'}</button>
      </form>
      <form onSubmit={sifirla} noValidate className="kart space-y-3 p-4">
        <h3 className="font-semibold text-emerald-950">Parolayı sıfırla</h3>
        <Alan etiket="Yeni parola" zorunlu hata={hatalar.sifre} ipucu="Kullanıcının bütün açık oturumları kapanır.">
          <input type="password" autoComplete="new-password" value={parola} onChange={(e) => setParola(e.target.value)} className={girdiSinifi(hatalar.sifre)} />
        </Alan>
        <button type="submit" disabled={gonderiliyor || !parola} className="rounded-lg border border-emerald-700 px-3 py-1.5 text-sm font-medium text-emerald-800 hover:bg-emerald-50 disabled:opacity-50">Parolayı sıfırla</button>
      </form>
    </div>
  );
}

function YetkiTablosu() {
  const { bilgi } = useOturum();
  if (!bilgi) return null;
  return (
    <section aria-label="Rol × işlem tablosu" className="kart overflow-x-auto p-4">
      <div className="mb-2 flex flex-wrap items-center gap-2">
        <h3 className="font-semibold text-emerald-950">Kim neyi yapabilir?</h3>
        <Etiket tur="VARSAYIM" />
        <span className="text-xs text-slate-500">S22 · cekirdek YetkiKurali · okuma herkese açık</span>
      </div>
      <table className="w-full text-sm [&_td]:px-2 [&_td]:py-1.5 [&_th]:px-2 [&_th]:py-1.5">
        <thead>
          <tr className="text-left text-xs text-slate-600">
            <th>İşlem</th>
            {ROLLER.map((r) => (
              <th key={r.kod} className="text-center">
                <span className="inline-flex flex-col items-center gap-1"><RolIkonu rol={r.kod} className="h-4 w-4 text-emerald-700" />{r.ad}</span>
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {bilgi.islemler.map((i) => (
            <tr key={i.kod} className="border-t border-slate-100">
              <td>{i.ad}</td>
              {ROLLER.map((r) => (
                <td key={r.kod} className="text-center">
                  {i.roller.includes(r.ad)
                    ? <Check className="mx-auto h-4 w-4 text-emerald-600" aria-label="yapabilir" />
                    : <Minus className="mx-auto h-4 w-4 text-slate-300" aria-label="yapamaz" />}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </section>
  );
}

export function KullanicilarSayfasi() {
  const { bilgi } = useOturum();
  const [liste, setListe] = useState<KullaniciBilgisi[] | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [secili, setSecili] = useState<string | null>(null);
  const [ozet, setOzet] = useState<IslemOzeti | null>(null);

  const yukle = useCallback(() => {
    apiGet<KullaniciBilgisi[]>('/api/kullanicilar')
      .then((l) => { setListe(l); setHata(null); })
      .catch((e: unknown) => setHata(e instanceof Error ? e.message : String(e)));
  }, []);
  useEffect(yukle, [yukle]);

  function islemYapildi(o: IslemOzeti) {
    setOzet(o);
    yukle();
  }

  const k = liste?.find((x) => x.kullaniciAdi === secili) ?? null;

  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <SayfaIkonu yol="/kullanicilar" />
        <h2 className="sayfa-basligi">Kullanıcılar</h2>
      </div>
      <p className="text-sm text-slate-600">
        Sisteme kimlerin girebileceğini ve hangi rolle çalıştığını yönetin. Kullanıcı silinmez, pasifleştirilir: İşlem
        Günlüğü'ndeki her kayıt bir kişiye bağlı kalır. Son aktif yönetici korunur.
      </p>
      <YetkiliAlan islem="KULLANICI_YONETIMI">
        {hata && <p role="alert" className="text-sm text-red-700">Liste alınamadı: {hata}</p>}
        {ozet && <div className="mb-4"><IslemOzetiPaneli ozet={ozet} kapat={() => setOzet(null)} /></div>}
        <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_24rem]">
          <div className="space-y-4">
            <section aria-label="Kullanıcı listesi" className="kart overflow-x-auto p-0">
              <table className="w-full text-sm [&_td]:px-3 [&_td]:py-2 [&_th]:px-3 [&_th]:py-2">
                <thead className="bg-emerald-50/70 text-left text-xs tracking-wide text-slate-600 uppercase">
                  <tr><th>Kişi</th><th>Kullanıcı adı</th><th>Rol</th><th>Durum</th><th /></tr>
                </thead>
                <tbody>
                  {(liste ?? []).map((x) => (
                    <tr key={x.kullaniciAdi} className={`border-t border-slate-100 ${secili === x.kullaniciAdi ? 'bg-emerald-50/60' : ''} ${x.aktif ? '' : 'text-slate-400'}`}>
                      <td>
                        <span className="flex items-center gap-2">
                          <span className={`grid h-8 w-8 place-items-center rounded-lg text-white ${x.aktif ? 'bg-gradient-to-br from-emerald-500 to-emerald-800' : 'bg-slate-300'}`}>
                            <RolIkonu rol={x.rol} className="h-4 w-4" />
                          </span>
                          <span className="font-medium">{x.adSoyad}</span>
                          {x.kullaniciAdi === bilgi?.kullanici?.kullaniciAdi && <span className="rounded-full bg-emerald-100 px-2 text-xs text-emerald-800">siz</span>}
                        </span>
                      </td>
                      <td><code>{x.kullaniciAdi}</code></td>
                      <td>{x.rolAdi}</td>
                      <td>
                        {x.aktif
                          ? <span className="rounded-full bg-emerald-100 px-2 py-0.5 text-xs text-emerald-900">aktif</span>
                          : <span className="rounded-full bg-slate-100 px-2 py-0.5 text-xs text-slate-600">pasif</span>}
                      </td>
                      <td className="text-right">
                        <button type="button" onClick={() => setSecili(x.kullaniciAdi)} className="rounded-lg border border-slate-300 px-3 py-1 text-xs hover:bg-slate-100">Düzenle</button>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
              {liste === null && !hata && <p className="p-4 text-sm text-slate-500">Yükleniyor…</p>}
            </section>
            <YetkiTablosu />
          </div>
          {k
            ? <DuzenlemePaneli key={k.kullaniciAdi} k={k} bitti={islemYapildi} vazgec={() => setSecili(null)} />
            : <YeniKullaniciFormu kaydedildi={islemYapildi} />}
        </div>
      </YetkiliAlan>
    </div>
  );
}
