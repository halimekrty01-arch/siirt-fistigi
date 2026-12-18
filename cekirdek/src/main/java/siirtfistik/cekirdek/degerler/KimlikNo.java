package siirtfistik.cekirdek.degerler;

import siirtfistik.cekirdek.kurallar.IsKuraliIhlali;
import siirtfistik.cekirdek.kurallar.IsKuraliKodu;

/**
 * Üreticinin kimlik numarası: ya TC kimlik no (gerçek kişi) ya vergi no
 * (tüzel kişi, tüccar). Formdaki tek "TC/Vergi No" alanının karşılığı.
 *
 * <p>VARSAYIM (DOĞRULANMALI) — S3: üreticiyi bu numara tanımlar ve benzersizdir.
 *
 * <p>{@code sealed}: yalnızca bu iki tür olabilir; derleyici her yerde ikisinin
 * de ele alındığını denetleyebilir.
 */
public sealed interface KimlikNo permits TcKimlikNo, VergiNo {

    /** Rakamlardan oluşan değer, boşluksuz. */
    String deger();

    /** Listelerde gösterilecek, ortası gizlenmiş hâl (KVKK, VARSAYIM S21). */
    String maskeli();

    /** "TC" ya da "VKN". */
    String tur();

    /**
     * Formdan gelen metni ayrıştırır: boşluklar atılır; 11 hane TC, 10 hane
     * vergi no olarak denetlenir.
     *
     * @throws IsKuraliIhlali biçim ya da kontrol hanesi hatalıysa
     */
    static KimlikNo ayristir(String metin) {
        String rakamlar = metin == null ? "" : metin.replace(" ", "");
        if (!rakamlar.matches("\\d+")) {
            throw new IsKuraliIhlali(IsKuraliKodu.KIMLIK_NO_GECERSIZ,
                    "Kimlik numarası yalnızca rakamlardan oluşmalıdır.");
        }
        return switch (rakamlar.length()) {
            case 11 -> TcKimlikNo.ayristir(rakamlar);
            case 10 -> VergiNo.ayristir(rakamlar);
            default -> throw new IsKuraliIhlali(IsKuraliKodu.KIMLIK_NO_GECERSIZ,
                    "Kimlik numarası 11 haneli TC kimlik no ya da 10 haneli vergi no olmalıdır.");
        };
    }
}
