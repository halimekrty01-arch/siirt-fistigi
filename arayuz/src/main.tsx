// Uygulamanın giriş noktası: yönlendirmeleri (hangi adres hangi sayfa)
// tanımlar ve React'i index.html'deki #kok öğesine bağlar.

import { lazy, StrictMode, Suspense } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Route, Routes } from 'react-router';
import { Yerlesim } from './bilesenler/Yerlesim';
import { Pano } from './sayfalar/Pano';
import { AvansKesintiSayfasi } from './sayfalar/AvansKesintiSayfasi';
import { DepoSayfasi } from './sayfalar/DepoSayfasi';
import { FiyatSayfasi } from './sayfalar/FiyatSayfasi';
import { KaliteSayfasi } from './sayfalar/KaliteSayfasi';
import { KantarSayfasi } from './sayfalar/KantarSayfasi';
import { OdemeSayfasi } from './sayfalar/OdemeSayfasi';
import { RaporSayfasi } from './sayfalar/RaporSayfasi';
import { UreticiSayfasi } from './sayfalar/UreticiSayfasi';
import { MODULLER } from './moduller';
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
  '/kayit': (
    <Suspense fallback={<p className="text-sm text-slate-500">Belgeler yükleniyor…</p>}>
      <KayitSayfasi />
    </Suspense>
  ),
};

const kok = document.getElementById('kok');
if (!kok) {
  throw new Error('index.html içinde #kok öğesi bulunamadı.');
}

createRoot(kok).render(
  <StrictMode>
    <BrowserRouter>
      <Routes>
        <Route element={<Yerlesim />}>
          <Route index element={<Pano />} />
          {MODULLER.map((m) => (
            <Route key={m.yol} path={m.yol} element={OZEL_SAYFALAR[m.yol] ?? <p>Sayfa bulunamadı.</p>} />
          ))}
          <Route path="*" element={<p>Sayfa bulunamadı.</p>} />
        </Route>
      </Routes>
    </BrowserRouter>
  </StrictMode>,
);
