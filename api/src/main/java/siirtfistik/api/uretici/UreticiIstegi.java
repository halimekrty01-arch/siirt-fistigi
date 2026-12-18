package siirtfistik.api.uretici;

/**
 * POST /api/ureticiler gövdesi: formdaki alanlar, ham metin olarak.
 * Denetim cekirdek'teki {@code UreticiKaydi}'nde yapılır (K9).
 */
public record UreticiIstegi(
        String adSoyad, String kimlikNo, String kayitTuru, String telefon, String koyBolge, String iban) {
}
