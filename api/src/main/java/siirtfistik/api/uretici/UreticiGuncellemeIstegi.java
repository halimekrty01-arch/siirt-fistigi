package siirtfistik.api.uretici;

/**
 * {@code PUT /api/ureticiler/{id}} gövdesi (Gİ-02, K47).
 *
 * <p>Ad-soyad, kayıt türü, telefon ve köy/bölge formdaki hâliyle yeni
 * değerdir (boş = sil). IBAN dışarıya maskeli verildiği için ayrı kuralı var:
 * {@code null} ya da hiç gönderilmemiş → değişmez; {@code ""} → silinir;
 * dolu → yeni IBAN. {@code kimlikNo} gönderilirse istek reddedilir: kimlik
 * no değiştirilemez (VARSAYIM, S3) ve sessizce yok sayılmamalıdır.
 */
public record UreticiGuncellemeIstegi(
        String adSoyad, String kayitTuru, String telefon, String koyBolge, String iban, String kimlikNo) {
}
