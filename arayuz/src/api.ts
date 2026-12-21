// API ile konuşmanın tek yeri. Sayfalar fetch'i doğrudan çağırmaz; hata
// yanıtını (HataYaniti) burada tek biçime çevirir, böylece her form hatayı
// aynı yolla ilgili alanın altında gösterebilir.

import type { HataYaniti } from './tipler';

/** API'nin döndürdüğü hata; alan doluysa hata o form alanına aittir. */
export class ApiHatasi extends Error {
  readonly kod: string;
  readonly alan: string | null;

  constructor(h: HataYaniti) {
    super(h.mesaj);
    this.kod = h.kod;
    this.alan = h.alan;
  }
}

/**
 * Oturum düştüğünde (401 OTURUM_GEREKLI: süre doldu ya da sunucu yeniden
 * başladı) yayılan olay; oturum bağlamı (oturum.tsx) dinler ve giriş
 * ekranına döner. Sayfalar bununla uğraşmaz.
 */
export const OTURUM_DUSTU = 'siirtfistik:oturum-dustu';

async function yanitiOku<T>(yanit: Response): Promise<T> {
  if (yanit.ok) {
    return (await yanit.json()) as T;
  }
  let govde: HataYaniti;
  try {
    govde = (await yanit.json()) as HataYaniti;
  } catch {
    // Gövde JSON değil: çoğunlukla API hiç çalışmıyordur (geliştirme vekili 500/502 döner).
    govde = yanit.status >= 500
      ? { kod: 'SUNUCU_YOK', mesaj: 'Sunucuya ulaşılamadı: uygulamanın arka ucu (API) çalışmıyor. Uygulamayı yeniden başlatıp tekrar deneyin.', alan: null }
      : { kod: `HTTP_${yanit.status}`, mesaj: `Sunucu ${yanit.status} döndü.`, alan: null };
  }
  if (govde.kod === 'OTURUM_GEREKLI') {
    window.dispatchEvent(new Event(OTURUM_DUSTU));
  }
  throw new ApiHatasi(govde);
}

export async function apiGet<T>(yol: string): Promise<T> {
  return yanitiOku<T>(await fetch(yol));
}

export async function apiPost<T>(yol: string, govde: unknown): Promise<T> {
  return govdeli<T>('POST', yol, govde);
}

export async function apiPut<T>(yol: string, govde: unknown): Promise<T> {
  return govdeli<T>('PUT', yol, govde);
}

export async function apiDelete<T>(yol: string): Promise<T> {
  return yanitiOku<T>(await fetch(yol, { method: 'DELETE' }));
}

async function govdeli<T>(method: 'POST' | 'PUT', yol: string, govde: unknown): Promise<T> {
  return yanitiOku<T>(
    await fetch(yol, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(govde),
    }),
  );
}
