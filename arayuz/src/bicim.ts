// Ekranda gösterim biçimi. HESAP DEĞİL (K32): API'den gelen metni yalnızca
// okunur hâle getirir — sayıya çevirmeden, karakterlerle: "1234.567" →
// "1.234,567". Böylece kayan nokta hatası (KS-01) imkânsız.

/** "1234.567" → "1.234,567" (Türkçe binlik nokta, ondalık virgül). */
export function sayiGoster(metin: string): string {
  const eksi = metin.startsWith('-');
  const [tam = '', ondalik] = (eksi ? metin.slice(1) : metin).split('.');
  const gruplu = tam.replace(/\B(?=(\d{3})+(?!\d))/g, '.');
  return (eksi ? '−' : '') + gruplu + (ondalik !== undefined ? ',' + ondalik : '');
}

export function kgGoster(metin: string): string {
  return `${sayiGoster(metin)} kg`;
}

/** "12.50" → "%12,50". */
export function yuzdeGoster(metin: string): string {
  return `%${sayiGoster(metin)}`;
}

/** "35246.69" → "35.246,69 TL". */
export function tlGoster(metin: string): string {
  return `${sayiGoster(metin)} TL`;
}

/** "285.50" → "285,50 TL/kg". */
export function tlKgGoster(metin: string): string {
  return `${sayiGoster(metin)} TL/kg`;
}

/** Tarayıcının bugünü "2026-12-18" — yalnızca formlardaki varsayılan değer için, hesapta kullanılmaz. */
export function bugunMetni(): string {
  const d = new Date();
  const iki = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${iki(d.getMonth() + 1)}-${iki(d.getDate())}`;
}

/** "2026-09-10" → "10.09.2026". */
export function tarihGoster(metin: string): string {
  const [y, a, g] = metin.split('-');
  return `${g}.${a}.${y}`;
}

/** "2026-09-10T14:30:15" → "10.09.2026 14:30". */
export function zamanGoster(metin: string): string {
  const [gun = '', saat = ''] = metin.split('T');
  const [y, a, g] = gun.split('-');
  return `${g}.${a}.${y} ${saat.slice(0, 5)}`;
}
