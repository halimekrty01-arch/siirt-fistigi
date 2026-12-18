package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.KayitTuru;

/**
 * Üretici formundan gelen ham girdi. Metinler henüz denetlenmemiştir;
 * denetim {@link UreticiKaydi#kaydet} içinde, tek yerde yapılır.
 * Boş ya da null metin "girilmedi" demektir (isteğe bağlı alanlar için).
 */
public record YeniUretici(
        String adSoyad, String kimlikNo, KayitTuru kayitTuru, String telefon, String koyBolge, String iban) {

    public YeniUretici {
        Objects.requireNonNull(kayitTuru, "kayitTuru");
    }
}
