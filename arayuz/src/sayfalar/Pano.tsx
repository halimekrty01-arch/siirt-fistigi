// Açılış sayfası (Pano): karşılama bandı, bugünün API'den gelen özet sayıları,
// fıstığın sistemdeki yolculuğu, modül kartları ve ders teslimi bağlantıları.
//
// Burada hiçbir sayı hesaplanmaz (K32): stok `GET /api/depo/stok`'tan, bugünkü
// alım `GET /api/raporlar/gunluk-alim`'dan gelir; "bugün" sunucunun günüdür
// (stok yanıtındaki tarih), tarayıcınınki değil (K49).

import { useEffect, useState } from 'react';
import { Link } from 'react-router';
import { ArrowRight, BookOpenText, ClipboardCheck, GraduationCap, ShieldCheck, Sparkles } from 'lucide-react';
import { apiGet } from '../api';
import { kgGoster, tarihGoster, tlGoster, zamanGoster } from '../bicim';
import { EtiketAciklamasi } from '../bilesenler/Etiket';
import { DURUM_ADI } from '../bilesenler/FisDurumAkisi';
import { FistikLogo, ModulIkonu, RolIkonu } from '../bilesenler/Gorsel';
import { GRUPLAR, MODULLER } from '../moduller';
import { useOturum } from '../oturum';
import type { GunlukAlimOzeti, IslemOzeti, KullaniciBilgisi, StokDurumu } from '../tipler';
import { MODEL_ADI } from './IslemGunluguSayfasi';

// ---------------------------------------------------------------- bugünün özeti

function OzetKutusu({ baslik, deger, alt, yol, renk }: { baslik: string; deger: string; alt: string; yol: string; renk: string }) {
  return (
    <Link to={yol} className="kart group relative overflow-hidden p-5 transition hover:-translate-y-0.5 hover:shadow-lg">
      <span className={`absolute inset-x-0 top-0 h-1 ${renk}`} aria-hidden />
      <div className="flex items-start justify-between gap-3">
        <p className="text-sm font-medium text-slate-500">{baslik}</p>
        <span className="grid h-9 w-9 place-items-center rounded-xl bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100">
          <ModulIkonu yol={yol} className="h-4.5 w-4.5" />
        </span>
      </div>
      <p className="mt-2 text-[1.7rem] leading-tight font-bold tracking-tight text-emerald-950 tabular-nums">{deger}</p>
      <p className="mt-1 text-xs text-slate-500">{alt}</p>
    </Link>
  );
}

function BugununOzeti() {
  const [stok, setStok] = useState<StokDurumu | null>(null);
  const [alim, setAlim] = useState<GunlukAlimOzeti | null>(null);
  const [hata, setHata] = useState(false);

  useEffect(() => {
    apiGet<StokDurumu>('/api/depo/stok')
      .then((s) => {
        setStok(s);
        return apiGet<GunlukAlimOzeti>(`/api/raporlar/gunluk-alim?baslangic=${s.tarih}&bitis=${s.tarih}`);
      })
      .then(setAlim)
      .catch(() => setHata(true));
  }, []);

  if (hata) return null;
  const bekle = '…';
  return (
    <section aria-label="Bugünün özeti">
      <div className="mb-3 flex items-baseline justify-between gap-2">
        <h3 className="text-lg font-semibold text-emerald-950">Bugünün özeti</h3>
        <p className="text-xs text-slate-500">{stok ? `${tarihGoster(stok.tarih)} · sayılar API'den` : 'yükleniyor…'}</p>
      </div>
      <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
        <OzetKutusu
          baslik="Bugün tartılan"
          deger={alim ? kgGoster(alim.toplam.tartimNeti) : bekle}
          alt={alim ? `${alim.toplam.fisSayisi} kantar fişi (tartım neti)` : ' '}
          yol="/kantar"
          renk="bg-emerald-500"
        />
        <OzetKutusu
          baslik="Bugünkü alım tutarı"
          deger={alim ? tlGoster(alim.toplam.tutar) : bekle}
          alt={alim ? `${alim.toplam.fiyatliFisSayisi} fiş fiyatlandı` : ' '}
          yol="/fiyat"
          renk="bg-amber-400"
        />
        <OzetKutusu
          baslik="Depodaki fıstık"
          deger={stok ? kgGoster(stok.toplam) : bekle}
          alt={stok ? `${stok.girisSayisi} giriş, kesin net` : ' '}
          yol="/depo"
          renk="bg-emerald-700"
        />
        <OzetKutusu
          baslik="Kalite bekleyen"
          deger={stok ? kgGoster(stok.kantardaBekleyen) : bekle}
          alt={stok ? `${stok.bekleyenFisSayisi} fiş kantarda, depoya girmedi` : ' '}
          yol="/kalite"
          renk="bg-murdum-500"
        />
      </div>
    </section>
  );
}

// ---------------------------------------------------------------- fıstığın yolculuğu

/** Fişin adım adım yolu. Durum adları FisDurumAkisi'ndeki tek listeden. */
const YOLCULUK: { yol: string; baslik: string; aciklama: string; durum?: keyof typeof DURUM_ADI }[] = [
  { yol: '/uretici', baslik: 'Üretici', aciklama: 'Kimlik ve IBAN doğrulanır' },
  { yol: '/kantar', baslik: 'Kantar', aciklama: 'Brüt − dara = tartım neti', durum: 'KALITE_BEKLIYOR' },
  { yol: '/kalite', baslik: 'Kalite', aciklama: 'Nem ve yabancı madde düşülür; depoya girer', durum: 'KALITE_BELIRLENDI' },
  { yol: '/fiyat', baslik: 'Fiyat', aciklama: 'Teslim gününün sınıf fiyatı', durum: 'FIYATLANDI' },
  { yol: '/odeme', baslik: 'Ödeme', aciklama: 'Kesinti ve avans mahsubu, net ödeme', durum: 'ODEMEYE_HAZIR' },
  { yol: '/rapor', baslik: 'Rapor', aciklama: 'Döküm, günlük alım, kesinti özeti' },
];

function Yolculuk() {
  return (
    <section aria-label="Fıstığın yolculuğu" className="kart p-5 sm:p-6">
      <div className="mb-5 flex flex-wrap items-baseline justify-between gap-2">
        <h3 className="text-lg font-semibold text-emerald-950">Fıstığın yolculuğu</h3>
        <p className="text-xs text-slate-500">Her adım bir modül; kantar fişinin durumu adım adım ilerler</p>
      </div>
      <ol className="grid gap-3 sm:grid-cols-3 xl:grid-cols-6">
        {YOLCULUK.map((a, i) => (
          <li key={a.yol} className="relative">
            <Link to={a.yol} className="group flex h-full flex-col rounded-xl border border-transparent p-3 transition hover:border-emerald-200 hover:bg-emerald-50/60">
              <div className="flex items-center gap-2">
                <span className="grid h-10 w-10 place-items-center rounded-full bg-gradient-to-br from-emerald-500 to-emerald-800 text-white shadow-md ring-4 ring-emerald-50">
                  <ModulIkonu yol={a.yol} className="h-4.5 w-4.5" />
                </span>
                <span className="text-xs font-semibold text-emerald-700/70 tabular-nums">{String(i + 1).padStart(2, '0')}</span>
                {i < YOLCULUK.length - 1 && (
                  <span className="hidden h-px flex-1 bg-gradient-to-r from-emerald-300 to-transparent xl:block" aria-hidden />
                )}
              </div>
              <p className="mt-3 font-semibold text-emerald-950">{a.baslik}</p>
              <p className="mt-0.5 text-xs leading-relaxed text-slate-600">{a.aciklama}</p>
              {a.durum && (
                <span className="mt-2 inline-flex w-fit items-center rounded-full bg-emerald-100 px-2 py-0.5 text-[11px] font-medium text-emerald-900">
                  fiş: {DURUM_ADI[a.durum]}
                </span>
              )}
            </Link>
          </li>
        ))}
      </ol>
    </section>
  );
}

// ---------------------------------------------------------------- ders teslimi

const DERS_BELGELERI: [string, string, string][] = [
  ['ARA_TESLIM', 'Ara Teslim kontrol listesi', 'Hafta 9 · altı parça ve kanıtları'],
  ['KAPSAM_VE_SENARYOLAR', 'Kapsam diyagramı', 'Sistem sınırı, senaryolar'],
  ['BELIRSIZLIK_KAYDI', 'Belirsizlik kaydı', 'Altı tür, ilk üç soru'],
  ['DURUM_VE_SOZLESMELER', 'Durum makinesi', 'Geçiş tablosu, değişmezler'],
  ['KARARLAR', 'Karar kayıtları (ADR)', 'Gerekçe ve olumsuz sonuçlar'],
  ['API_SOZLESMESI', 'API sözleşmesi + OpenAPI', 'Makinece okunabilir'],
  ['SAVUNMA_REHBERI', 'Savunma rehberi', 'Kural haritası, provalar'],
  ['PROMPT_KAYDI', 'Prompt kaydı', 'Yapay zekâ ile çalışma'],
];

function DersTeslimi() {
  return (
    <section aria-label="Ders teslimi" className="kart overflow-hidden">
      <div className="flex flex-wrap items-center gap-3 border-b border-kabuk/70 bg-gradient-to-r from-emerald-50 to-white px-5 py-4">
        <span className="grid h-10 w-10 place-items-center rounded-xl bg-emerald-800 text-emerald-50">
          <GraduationCap className="h-5 w-5" aria-hidden />
        </span>
        <div>
          <h3 className="font-semibold text-emerald-950">Ders teslimi (BMH-405)</h3>
          <p className="text-sm text-slate-600">Gereksinimden savunmaya her belge, uygulamanın içinde ve birbirine bağlı.</p>
        </div>
      </div>
      <div className="grid gap-px bg-kabuk/50 sm:grid-cols-2 xl:grid-cols-4">
        {DERS_BELGELERI.map(([belge, ad, alt]) => (
          <Link key={belge} to={`/kayit?belge=${belge}`} className="group flex items-start gap-3 bg-white px-5 py-4 transition hover:bg-emerald-50/60">
            {belge === 'ARA_TESLIM' ? (
              <ClipboardCheck className="mt-0.5 h-5 w-5 shrink-0 text-murdum-500" aria-hidden />
            ) : (
              <BookOpenText className="mt-0.5 h-5 w-5 shrink-0 text-emerald-600" aria-hidden />
            )}
            <span className="min-w-0">
              <span className="flex items-center gap-1 font-medium text-emerald-950">
                {ad}
                <ArrowRight className="h-3.5 w-3.5 -translate-x-1 opacity-0 transition group-hover:translate-x-0 group-hover:opacity-100" aria-hidden />
              </span>
              <span className="block text-xs text-slate-500">{alt}</span>
            </span>
          </Link>
        ))}
      </div>
    </section>
  );
}

// ---------------------------------------------------------------- sayfa

// ---------------------------------------------------------------- sizin işleriniz

/**
 * Giriş yapan kişinin kayıt yapabildiği sekmeler (K54). Hangi işlemi
 * yapabildiği API'den gelir (oturum.tsx); burada yalnızca sekmelere eşlenir.
 */
function SizinIsleriniz() {
  const { bilgi, yapabilir } = useOturum();
  const k = bilgi?.kullanici;
  if (!k) return null;
  const sekmeler = MODULLER.filter((m) => m.islemler?.some(yapabilir));
  return (
    <section aria-label="Sizin işleriniz" className="kart flex flex-col gap-4 p-5 md:flex-row md:items-center">
      <div className="flex shrink-0 items-center gap-3 md:w-60">
        <span className="grid h-12 w-12 shrink-0 place-items-center rounded-2xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white shadow-md">
          <RolIkonu rol={k.rol} className="h-6 w-6" />
        </span>
        <div className="leading-tight">
          <p className="text-sm text-slate-500">Hoş geldiniz,</p>
          <p className="truncate font-semibold text-emerald-950">{k.adSoyad}</p>
          <p className="text-xs text-emerald-700">{k.rolAdi}</p>
        </div>
      </div>
      <div className="min-w-0 flex-1 md:border-l md:border-kabuk/80 md:pl-5">
        {sekmeler.length === 0 ? (
          <p className="text-sm text-slate-600">Rolünüz kayıt yapmaz; listeleri, stoku ve raporları görebilirsiniz.</p>
        ) : (
          <div className="flex flex-wrap gap-2">
            {sekmeler.map((m) => (
              <Link key={m.yol} to={m.yol}
                className="inline-flex items-center gap-2 rounded-xl border border-emerald-200 bg-emerald-50 px-3 py-2 text-sm font-medium text-emerald-900 transition hover:border-emerald-400 hover:bg-emerald-100">
                <ModulIkonu yol={m.yol} className="h-4 w-4" /> {m.baslik}
              </Link>
            ))}
          </div>
        )}
      </div>
    </section>
  );
}

// ---------------------------------------------------------------- yönetim

interface YedekDurumu { otomatik: boolean; saklanan: number; yedekler: { ad: string; zaman: string }[] }

function YonetimKarti({ yol, baslik, deger, alt }: { yol: string; baslik: string; deger: string; alt: string }) {
  return (
    <Link to={yol} className="group flex items-start gap-3 rounded-2xl border border-kabuk bg-white p-4 transition hover:-translate-y-0.5 hover:border-emerald-400 hover:shadow-md">
      <span className="grid h-10 w-10 shrink-0 place-items-center rounded-xl bg-gradient-to-br from-emerald-500 to-emerald-800 text-white">
        <ModulIkonu yol={yol} className="h-5 w-5" />
      </span>
      <span className="min-w-0 flex-1">
        <span className="flex items-center gap-1 text-sm font-semibold text-emerald-950">
          {baslik}
          <ArrowRight className="h-3.5 w-3.5 text-slate-300 transition group-hover:translate-x-0.5 group-hover:text-emerald-600" aria-hidden />
        </span>
        <span className="mt-0.5 block truncate text-base font-bold text-emerald-900">{deger}</span>
        <span className="block truncate text-xs text-slate-500">{alt}</span>
      </span>
    </Link>
  );
}

/**
 * Yalnızca kullanıcı yönetimi yetkisi olana (Yönetici) görünür: kullanıcılar,
 * son işlem ve son yedek API'den. Sayılar listelerin uzunluğudur, iş hesabı değil.
 */
function YonetimPaneli() {
  const { yapabilir } = useOturum();
  const yetkili = yapabilir('KULLANICI_YONETIMI');
  const [kullanicilar, setKullanicilar] = useState<KullaniciBilgisi[] | null>(null);
  const [sonIslem, setSonIslem] = useState<IslemOzeti | null | undefined>(undefined);
  const [yedek, setYedek] = useState<YedekDurumu | null>(null);

  useEffect(() => {
    if (!yetkili) return;
    apiGet<KullaniciBilgisi[]>('/api/kullanicilar').then(setKullanicilar).catch(() => setKullanicilar([]));
    apiGet<IslemOzeti[]>('/api/islemler').then((l) => setSonIslem(l[0] ?? null)).catch(() => setSonIslem(null));
    apiGet<YedekDurumu>('/api/yedekler').then(setYedek).catch(() => setYedek(null));
  }, [yetkili]);

  if (!yetkili) return null;
  const aktif = kullanicilar?.filter((k) => k.aktif).length ?? 0;
  const yonetici = kullanicilar?.filter((k) => k.aktif && k.rol === 'YONETICI').length ?? 0;
  const sonYedek = yedek?.yedekler[0];
  return (
    <section aria-label="Yönetim" className="kart p-5">
      <div className="mb-4 flex flex-wrap items-baseline justify-between gap-2">
        <h3 className="flex items-center gap-2 text-lg font-semibold text-emerald-950">
          <ShieldCheck className="h-5 w-5 text-emerald-700" aria-hidden /> Yönetim
        </h3>
        <p className="text-xs text-slate-500">Yalnızca Yönetici görür</p>
      </div>
      <div className="grid gap-3 md:grid-cols-3">
        <YonetimKarti yol="/kullanicilar" baslik="Kullanıcılar"
          deger={kullanicilar ? `${aktif} aktif kullanıcı` : '…'}
          alt={kullanicilar ? `${yonetici} yönetici · ${kullanicilar.length - aktif} pasif` : 'yükleniyor'} />
        <YonetimKarti yol="/islem-gunlugu" baslik="İşlem Günlüğü"
          deger={sonIslem === undefined ? '…' : sonIslem ? `${MODEL_ADI[sonIslem.model] ?? sonIslem.model} · ${sonIslem.islem.toLocaleLowerCase('tr').replace(/_/g, ' ')}` : 'Henüz kayıt yok'}
          alt={sonIslem ? `Son: ${zamanGoster(sonIslem.zaman)}${sonIslem.yapan ? ` · ${sonIslem.yapan}` : ''}` : 'kim, ne zaman, ne yaptı'} />
        <YonetimKarti yol="/yedekleme" baslik="Yedekleme"
          deger={sonYedek ? `Son yedek ${zamanGoster(sonYedek.zaman)}` : yedek?.otomatik ? 'Günlük yedek açık' : 'Anlık yedek indir'}
          alt={yedek ? `${yedek.yedekler.length} yedek saklanıyor (en çok ${yedek.saklanan})` : 'veritabanının kopyası'} />
      </div>
    </section>
  );
}

export function Pano() {
  const { yapabilir } = useOturum();
  return (
    <div className="space-y-8">
      {/* Karşılama bandı */}
      <section className="relative overflow-hidden rounded-3xl bg-[radial-gradient(90%_120%_at_100%_0%,#6f9e3f_0%,transparent_55%),linear-gradient(135deg,#1d3311_0%,#2e441f_55%,#385223_100%)] px-6 py-8 text-white shadow-xl sm:px-10 sm:py-10">
        <FistikLogo className="pointer-events-none absolute -right-12 -bottom-20 h-72 w-72 opacity-20 min-[1400px]:-right-6 min-[1400px]:opacity-90" />
        <div className="pointer-events-none absolute -top-24 -left-24 h-64 w-64 rounded-full bg-emerald-300/10 blur-3xl" aria-hidden />
        <div className="relative max-w-2xl min-[1400px]:max-w-xl">
          <p className="inline-flex items-center gap-1.5 rounded-full bg-white/10 px-3 py-1 text-xs font-medium text-emerald-100 ring-1 ring-white/15">
            <Sparkles className="h-3.5 w-3.5" aria-hidden /> Kooperatif alım ve üretici ödeme sistemi
          </p>
          <h2 className="mt-4 text-3xl leading-tight font-extrabold tracking-tight sm:text-4xl">
            Siirt fıstığı, <span className="text-emerald-300">kantardan ödemeye</span> kuruşu kuruşuna.
          </h2>
          <p className="mt-3 max-w-xl text-sm leading-relaxed text-emerald-50/85 sm:text-base">
            Tartım, kalite, günlük fiyat, avans ve kesinti, ödeme ve depo stoku tek yerde. Her hesap çekirdekte yapılır ve
            testlidir; ekran yalnızca gösterir. Ekrandaki veriler kurgusal örnektir (TASLAK VERİ).
          </p>
          <div className="mt-6 flex flex-wrap gap-3">
            <Link to="/kantar" className="inline-flex items-center gap-2 rounded-xl bg-emerald-300 px-4 py-2.5 text-sm font-semibold text-emerald-950 shadow-lg shadow-emerald-950/30 transition hover:bg-emerald-200">
              Kantara git <ArrowRight className="h-4 w-4" aria-hidden />
            </Link>
            <Link to="/kayit?belge=ARA_TESLIM" className="inline-flex items-center gap-2 rounded-xl bg-white/10 px-4 py-2.5 text-sm font-semibold text-white ring-1 ring-white/25 transition hover:bg-white/15">
              <ShieldCheck className="h-4 w-4" aria-hidden /> Ara teslim kontrol listesi
            </Link>
          </div>
        </div>
      </section>

      <SizinIsleriniz />

      <YonetimPaneli />

      <BugununOzeti />

      <Yolculuk />

      <section aria-label="Modüller">
        <h3 className="mb-3 text-lg font-semibold text-emerald-950">Modüller</h3>
        <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-4">
          {GRUPLAR.filter((g) => g.ad !== 'Ders teslimi').map((g) => {
            const moduller = MODULLER.filter((m) => g.yollar.includes(m.yol) && (!m.gerekli || yapabilir(m.gerekli)));
            return (
              <div key={g.ad} className="kart flex flex-col p-4">
                <p className="mb-2 px-2 text-[11px] font-semibold tracking-[0.14em] text-emerald-700/80 uppercase">{g.ad}</p>
                <ul className="space-y-1">
                  {moduller.map((m) => (
                    <li key={m.yol}>
                      <Link to={m.yol} className="group flex gap-3 rounded-xl p-2 transition hover:bg-emerald-50">
                        <span className="grid h-9 w-9 shrink-0 place-items-center rounded-lg bg-emerald-50 text-emerald-700 ring-1 ring-emerald-100 transition group-hover:bg-emerald-700 group-hover:text-white">
                          <ModulIkonu yol={m.yol} className="h-4 w-4" />
                        </span>
                        <span className="min-w-0">
                          <span className="flex items-center gap-1 text-sm font-semibold text-emerald-950">
                            {m.baslik}
                            <ArrowRight className="h-3.5 w-3.5 -translate-x-1 text-emerald-600 opacity-0 transition group-hover:translate-x-0 group-hover:opacity-100" aria-hidden />
                          </span>
                          <span className="mt-0.5 line-clamp-2 block text-xs leading-relaxed text-slate-600">{m.aciklama}</span>
                        </span>
                      </Link>
                    </li>
                  ))}
                </ul>
              </div>
            );
          })}
        </div>
      </section>

      <DersTeslimi />

      <section className="kart p-5">
        <h3 className="mb-3 font-semibold text-emerald-950">Etiketler ne anlama geliyor?</h3>
        <EtiketAciklamasi />
      </section>
    </div>
  );
}
