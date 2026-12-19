// Üretici listesinde arama ve süzme (Gİ-03). İş kuralı DEĞİL, görüntüleme:
// hiçbir şey hesaplamaz, yalnızca API'den gelen listeden hangi satırların
// gösterileceğini seçer (K32). React'tan bağımsız saf bir fonksiyon olduğu için
// `npm test` ile tarayıcısız denenir (arayuz/test/arama.test.ts).

import type { KayitTuru, Uretici } from './tipler';

/**
 * Arama metni şunlardan biriyle eşleşen üreticiler (boş metin = hepsi):
 * - üretici numarası, tam olarak: "3" ya da "#3" (13 değil);
 * - ad soyad ya da köy/bölge içinde geçen parça, Türkçe büyük/küçük harf
 *   duyarsız ("ıŞIK" = "Işık");
 * - maskeli kimlik numarasının başı ("100" → "100******46"). Tam kimlik no
 *   API'den hiç gelmez (K34); bu yüzden yalnızca baştaki açık haneler aranır.
 * Tür süzgeci boşsa her tür; değilse yalnız o tür.
 */
export function ureticiAra(liste: readonly Uretici[], arama: string, tur: KayitTuru | ''): Uretici[] {
  const q = arama.trim().toLocaleLowerCase('tr');
  return liste.filter(
    (u) =>
      (tur === '' || u.kayitTuru === tur) &&
      (q === '' ||
        String(u.id) === q.replace(/^#/, '') ||
        u.adSoyad.toLocaleLowerCase('tr').includes(q) ||
        (u.koyBolge ?? '').toLocaleLowerCase('tr').includes(q) ||
        u.kimlikNoMaskeli.startsWith(q)),
  );
}
