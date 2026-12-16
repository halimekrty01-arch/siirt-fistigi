// Uygulamanın giriş noktası: yönlendirmeleri (hangi adres hangi sayfa)
// tanımlar ve React'i index.html'deki #kok öğesine bağlar.

import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { BrowserRouter, Route, Routes } from 'react-router';
import { Yerlesim } from './bilesenler/Yerlesim';
import { Pano } from './sayfalar/Pano';
import { ModulSayfasi } from './sayfalar/ModulSayfasi';
import { MODULLER } from './moduller';
import './index.css';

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
            <Route key={m.yol} path={m.yol} element={<ModulSayfasi modul={m} />} />
          ))}
          <Route path="*" element={<p>Sayfa bulunamadı.</p>} />
        </Route>
      </Routes>
    </BrowserRouter>
  </StrictMode>,
);
