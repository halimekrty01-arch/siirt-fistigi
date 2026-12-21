// Uygulamanın giriş noktası: yönlendirmeleri (hangi adres hangi sayfa)
// tanımlar ve React'i index.html'deki #kok öğesine bağlar.

import { lazy, StrictMode, Suspense } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Route, Routes } from 'react-router';
import { Yerlesim } from './bilesenler/Yerlesim';
import { FistikLogo } from './bilesenler/Gorsel';
import { OturumSaglayici, useOturum } from './oturum';
import { GirisSayfasi } from './sayfalar/GirisSayfasi';
import { Pano } from './sayfalar/Pano';
import { AvansKesintiSayfasi } from './sayfalar/AvansKesintiSayfasi';
import { DepoSayfasi } from './sayfalar/DepoSayfasi';
import { FiyatSayfasi } from './sayfalar/FiyatSayfasi';
import { KaliteSayfasi } from './sayfalar/KaliteSayfasi';
import { KantarSayfasi } from './sayfalar/KantarSayfasi';
import { OdemeSayfasi } from './sayfalar/OdemeSayfasi';
import { RaporSayfasi } from './sayfalar/RaporSayfasi';
import { UreticiSayfasi } from './sayfalar/UreticiSayfasi';
import { HesabimSayfasi } from './sayfalar/HesabimSayfasi';
import { IslemGunluguSayfasi } from './sayfalar/IslemGunluguSayfasi';
import { KullanicilarSayfasi } from './sayfalar/KullanicilarSayfasi';
import { YedeklemeSayfasi } from './sayfalar/YedeklemeSayfasi';
import { MODULLER } from './moduller';
import { SayfaBulunamadi } from './sayfalar/SayfaBulunamadi';
import './index.css';

// Belge ekranı (Markdown kütüphanesi + bütün docs/*.md) büyük olduğu için
// ayrı parça: yalnızca o sekme açılınca indirilir.
const KayitSayfasi = lazy(() => import('./sayfalar/KayitSayfasi').then((m) => ({ default: m.KayitSayfasi })));

// Her menü maddesinin sayfası.
const OZEL_SAYFALAR: Record<string, React.ReactNode> = {
  '/uretici': <UreticiSayfasi />,
  '/kantar': <KantarSayfasi />,
  '/kalite': <KaliteSayfasi />,
  '/fiyat': <FiyatSayfasi />,
  '/avans-kesinti': <AvansKesintiSayfasi />,
  '/odeme': <OdemeSayfasi />,
  '/depo': <DepoSayfasi />,
  '/rapor': <RaporSayfasi />,
  '/islem-gunlugu': <IslemGunluguSayfasi />,
  '/kullanicilar': <KullanicilarSayfasi />,
  '/yedekleme': <YedeklemeSayfasi />,
  '/kayit': (
    <Suspense fallback={<p className="text-sm text-slate-500">Belgeler yükleniyor…</p>}>
      <KayitSayfasi />
    </Suspense>
  ),
};

/**
 * Giriş yapılmadıysa giriş ekranı, yapıldıysa uygulama (K54). Yetki
 * denetimi API'de kapalı olsa da arayüz girişle başlar: rol, formların
 * kilidini ve işlem özetindeki "yapan"ı belirler.
 */
function OturumKapisi() {
  const { bilgi, hata } = useOturum();
  if (!bilgi && !hata) {
    return (
      <div className="grid min-h-screen place-items-center bg-krem">
        <FistikLogo className="h-16 w-16 animate-pulse" />
      </div>
    );
  }
  if (!bilgi?.kullanici) {
    return <GirisSayfasi />;
  }
  return (
    <Routes>
      <Route element={<Yerlesim />}>
        <Route index element={<Pano />} />
        <Route path="/hesabim" element={<HesabimSayfasi />} />
        {MODULLER.map((m) => (
          <Route key={m.yol} path={m.yol} element={OZEL_SAYFALAR[m.yol] ?? <SayfaBulunamadi />} />
        ))}
        <Route path="*" element={<SayfaBulunamadi />} />
      </Route>
    </Routes>
  );
}

const kok = document.getElementById('kok');
if (!kok) {
  throw new Error('index.html içinde #kok öğesi bulunamadı.');
}

createRoot(kok).render(
  <StrictMode>
    <BrowserRouter>
      <OturumSaglayici>
        <OturumKapisi />
      </OturumSaglayici>
    </BrowserRouter>
  </StrictMode>,
);
