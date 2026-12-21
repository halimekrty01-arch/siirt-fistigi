// Oturum bağlamı (K54): kim giriş yaptı, hangi işlemleri yapabilir.
//
// Arayüz yetki KARARI vermez (K32): "bu rol bu işlemi yapabilir mi?"
// sorusunun cevabı GET /api/oturum'un `yetkiler` listesidir (cekirdek
// YetkiKurali). Burada yalnızca o liste saklanır ve sorulur. Formları
// kilitlemek kolaylık içindir; asıl denetim API'dedir (403 YETKI_YOK).

import { createContext, useCallback, useContext, useEffect, useMemo, useState, type ReactNode } from 'react';
import { apiDelete, apiGet, apiPost, OTURUM_DUSTU } from './api';
import type { OturumBilgisi } from './tipler';

/** Sayfaların kullandığı işlem kodları (cekirdek YetkiliIslem adlarıyla aynı). */
export type IslemKodu =
  | 'URETICI_KAYDI'
  | 'KANTAR_TARTIMI'
  | 'KALITE_ANALIZI'
  | 'FIYAT_GIRISI'
  | 'FIS_FIYATLANDIRMA'
  | 'AVANS_KAYDI'
  | 'KESINTI_PARAMETRESI'
  | 'ODEME_KAYDI'
  | 'KULLANICI_YONETIMI'
  | 'YEDEKLEME';

interface OturumBaglami {
  /** null: henüz soruluyor. */
  bilgi: OturumBilgisi | null;
  /** API'ye ulaşılamadıysa hata mesajı. */
  hata: string | null;
  giris: (kullaniciAdi: string, parola: string) => Promise<void>;
  cikis: () => Promise<void>;
  yapabilir: (islem: IslemKodu) => boolean;
  /** İşlemi yapabilen rollerin adları (kilit panelinde gösterilir). */
  yapabilenler: (islem: IslemKodu) => string[];
  /** Son düşen oturum için kısa not ("Oturumunuzun süresi doldu"). */
  not: string | null;
}

const Baglam = createContext<OturumBaglami | null>(null);

export function OturumSaglayici({ children }: { children: ReactNode }) {
  const [bilgi, setBilgi] = useState<OturumBilgisi | null>(null);
  const [hata, setHata] = useState<string | null>(null);
  const [not, setNot] = useState<string | null>(null);

  const yenile = useCallback(() => {
    apiGet<OturumBilgisi>('/api/oturum')
      .then((b) => { setBilgi(b); setHata(null); })
      .catch(() => setHata('Sunucuya ulaşılamadı. Uygulama penceresi (sunucu) açık mı?'));
  }, []);

  useEffect(yenile, [yenile]);

  // Sunucu henüz açılmadıysa (paket ya da `npm run gelistir` açılırken) 3 sn'de bir yeniden sor.
  useEffect(() => {
    if (!hata) return undefined;
    const zamanlayici = window.setInterval(yenile, 3000);
    return () => window.clearInterval(zamanlayici);
  }, [hata, yenile]);

  // Sunucu "oturum yok" derse (süre doldu, sunucu yeniden başladı) girişe dön.
  useEffect(() => {
    const dustu = () => {
      setNot('Oturumunuz kapandı (süre doldu ya da uygulama yeniden başlatıldı). Lütfen yeniden giriş yapın.');
      yenile();
    };
    window.addEventListener(OTURUM_DUSTU, dustu);
    return () => window.removeEventListener(OTURUM_DUSTU, dustu);
  }, [yenile]);

  const deger = useMemo<OturumBaglami>(() => ({
    bilgi,
    hata,
    not,
    giris: async (kullaniciAdi, parola) => {
      setBilgi(await apiPost<OturumBilgisi>('/api/oturum', { kullaniciAdi, parola }));
      setNot(null);
    },
    cikis: async () => {
      setBilgi(await apiDelete<OturumBilgisi>('/api/oturum'));
    },
    yapabilir: (islem) => bilgi?.yetkiler.includes(islem) ?? false,
    yapabilenler: (islem) => bilgi?.islemler.find((i) => i.kod === islem)?.roller ?? [],
  }), [bilgi, hata, not]);

  return <Baglam.Provider value={deger}>{children}</Baglam.Provider>;
}

export function useOturum(): OturumBaglami {
  const b = useContext(Baglam);
  if (!b) throw new Error('useOturum, OturumSaglayici içinde kullanılmalı.');
  return b;
}
