package siirtfistik.api.ortak;

/**
 * Hatalı isteğin yanıt gövdesi (K33). VARSAYIM (DOĞRULANMALI) — S1: dış
 * sözleşme başka bir biçim isteyebilir.
 *
 * @param kod   makine için sabit kod (IsKuraliKodu adı ya da GECERSIZ_ISTEK)
 * @param mesaj insan için Türkçe açıklama
 * @param alan  hatanın ait olduğu form alanı; bilinmiyorsa null
 */
public record HataYaniti(String kod, String mesaj, String alan) {
}
