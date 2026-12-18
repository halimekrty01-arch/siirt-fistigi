package siirtfistik.api.uretici;

import siirtfistik.cekirdek.model.Uretici;

/**
 * Üreticinin dışarıya gösterilen hâli. Kimlik no ve IBAN her zaman maskelidir —
 * VARSAYIM (DOĞRULANMALI), S21: tam değeri kimin görebileceği AÇIK.
 * Boş isteğe bağlı alanlar null olarak gider.
 */
public record UreticiYaniti(
        long id,
        String adSoyad,
        String kimlikTuru,
        String kimlikNoMaskeli,
        String kayitTuru,
        String telefon,
        String koyBolge,
        String ibanMaskeli) {

    static UreticiYaniti kaynak(Uretici u) {
        return new UreticiYaniti(
                u.id(),
                u.adSoyad(),
                u.kimlikNo().tur(),
                u.kimlikNo().maskeli(),
                u.kayitTuru().name(),
                u.telefon().map(Object::toString).orElse(null),
                u.koyBolge().orElse(null),
                u.iban().map(i -> i.maskeli()).orElse(null));
    }
}
