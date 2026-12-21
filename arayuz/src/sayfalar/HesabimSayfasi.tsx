// Hesabım (K55): giriş yapan kişinin bilgisi, rolünün yapabildiği ve
// yapamadığı işlemler (API'deki YetkiKurali tablosundan) ve parola değiştirme.
// Parola kuralını API denetler; burada yalnızca iki kutunun aynı olması
// sorulur (yazım hatasına karşı, iş kuralı değil).

import { useState, type FormEvent } from 'react';
import { CheckCircle2, KeyRound, XCircle } from 'lucide-react';
import { ApiHatasi, apiPost } from '../api';
import { Alan, girdiSinifi } from '../bilesenler/FormAlani';
import { RolIkonu, SayfaIkonu } from '../bilesenler/Gorsel';
import { IslemOzetiPaneli } from '../bilesenler/IslemOzetiPaneli';
import { useOturum } from '../oturum';
import type { IslemOzeti } from '../tipler';

type Hatalar = Partial<Record<'eskiParola' | 'parola' | 'tekrar' | 'genel', string>>;

function ParolaFormu() {
  const [eski, setEski] = useState('');
  const [yeni, setYeni] = useState('');
  const [tekrar, setTekrar] = useState('');
  const [hatalar, setHatalar] = useState<Hatalar>({});
  const [gonderiliyor, setGonderiliyor] = useState(false);
  const [ozet, setOzet] = useState<IslemOzeti | null>(null);

  async function gonder(e: FormEvent) {
    e.preventDefault();
    if (yeni !== tekrar) {
      setHatalar({ tekrar: 'İki kutudaki yeni parola aynı değil.' });
      return;
    }
    setGonderiliyor(true);
    setHatalar({});
    try {
      const y = await apiPost<{ islem: IslemOzeti }>('/api/oturum/parola', { eskiParola: eski, parola: yeni });
      setOzet(y.islem);
      setEski(''); setYeni(''); setTekrar('');
    } catch (err) {
      if (err instanceof ApiHatasi && (err.alan === 'eskiParola' || err.alan === 'parola')) {
        setHatalar({ [err.alan]: err.message });
      } else {
        setHatalar({ genel: err instanceof Error ? err.message : String(err) });
      }
    } finally {
      setGonderiliyor(false);
    }
  }

  return (
    <div className="space-y-3">
      <form onSubmit={gonder} noValidate className="kart space-y-3 p-4">
        <h3 className="flex items-center gap-2 font-semibold text-emerald-950"><KeyRound className="h-4 w-4" /> Parolamı değiştir</h3>
        <Alan etiket="Mevcut parola" zorunlu hata={hatalar.eskiParola}>
          <input type="password" autoComplete="current-password" value={eski} onChange={(e) => setEski(e.target.value)} className={girdiSinifi(hatalar.eskiParola)} />
        </Alan>
        <Alan etiket="Yeni parola" zorunlu hata={hatalar.parola} ipucu="En az 8 karakter; kullanıcı adınızla aynı olamaz (VARSAYIM, S22).">
          <input type="password" autoComplete="new-password" value={yeni} onChange={(e) => setYeni(e.target.value)} className={girdiSinifi(hatalar.parola)} />
        </Alan>
        <Alan etiket="Yeni parola (tekrar)" zorunlu hata={hatalar.tekrar}>
          <input type="password" autoComplete="new-password" value={tekrar} onChange={(e) => setTekrar(e.target.value)} className={girdiSinifi(hatalar.tekrar)} />
        </Alan>
        {hatalar.genel && <p role="alert" className="text-sm text-red-700">{hatalar.genel}</p>}
        <button type="submit" disabled={gonderiliyor} className="dugme-ana">{gonderiliyor ? 'Kaydediliyor…' : 'Parolayı değiştir'}</button>
        <p className="text-xs text-slate-500">Değişince başka tarayıcılardaki oturumlarınız kapanır; bu oturum açık kalır.</p>
      </form>
      {ozet && <IslemOzetiPaneli ozet={ozet} kapat={() => setOzet(null)} />}
    </div>
  );
}

export function HesabimSayfasi() {
  const { bilgi } = useOturum();
  const k = bilgi?.kullanici;
  if (!bilgi || !k) return null;
  return (
    <div className="space-y-4">
      <div className="flex flex-wrap items-center gap-2">
        <SayfaIkonu yol="/hesabim" />
        <h2 className="sayfa-basligi">Hesabım</h2>
      </div>
      <div className="grid grid-cols-1 gap-4 xl:grid-cols-[minmax(0,1fr)_24rem]">
        <div className="space-y-4">
          <section className="kart flex items-center gap-4 p-5">
            <span className="grid h-14 w-14 place-items-center rounded-2xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white shadow-md">
              <RolIkonu rol={k.rol} className="h-7 w-7" />
            </span>
            <div>
              <p className="text-lg font-semibold text-emerald-950">{k.adSoyad}</p>
              <p className="text-sm text-slate-600"><code>{k.kullaniciAdi}</code> · {k.rolAdi}</p>
              {!bilgi.denetim && (
                <p className="mt-1 text-xs text-slate-500">Bu sunucuda iş uç noktalarının yetki denetimi kapalı (VARSAYIM, S35); ekrandaki kilitler rolünüze göredir.</p>
              )}
            </div>
          </section>
          <section aria-label="Yetkilerim" className="kart p-4">
            <h3 className="mb-2 font-semibold text-emerald-950">Rolümün yapabildikleri</h3>
            <ul className="grid gap-1.5 sm:grid-cols-2">
              {bilgi.islemler.map((i) => {
                const var_ = bilgi.yetkiler.includes(i.kod);
                return (
                  <li key={i.kod} className={`flex items-start gap-2 rounded-lg px-2 py-1.5 text-sm ${var_ ? 'bg-emerald-50 text-emerald-950' : 'text-slate-500'}`}>
                    {var_ ? <CheckCircle2 className="mt-0.5 h-4 w-4 shrink-0 text-emerald-600" /> : <XCircle className="mt-0.5 h-4 w-4 shrink-0 text-slate-300" />}
                    <span>{i.ad}{!var_ && <span className="block text-xs">Yapabilen: {i.roller.join(', ')}</span>}</span>
                  </li>
                );
              })}
            </ul>
            <p className="mt-3 text-xs text-slate-500">Listeleri, stoku, raporları ve İşlem Günlüğü'nü herkes görebilir. Tablo: VARSAYIM (DOĞRULANMALI), S22.</p>
          </section>
        </div>
        <ParolaFormu />
      </div>
    </div>
  );
}
