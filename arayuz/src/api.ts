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

async function yanitiOku<T>(yanit: Response): Promise<T> {
  if (yanit.ok) {
    return (await yanit.json()) as T;
  }
  let govde: HataYaniti;
  try {
    govde = (await yanit.json()) as HataYaniti;
  } catch {
    govde = { kod: `HTTP_${yanit.status}`, mesaj: `Sunucu ${yanit.status} döndü.`, alan: null };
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

async function govdeli<T>(method: 'POST' | 'PUT', yol: string, govde: unknown): Promise<T> {
  return yanitiOku<T>(
    await fetch(yol, {
      method,
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(govde),
    }),
  );
}
