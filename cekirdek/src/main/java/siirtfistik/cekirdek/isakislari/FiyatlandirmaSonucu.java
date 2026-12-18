package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.FisFiyati;
import siirtfistik.cekirdek.model.KantarFisi;

/** Fiyatlandırmanın sonucu: eklenen fiş fiyatı ve durumu ilerlemiş fiş (iki model değişti). */
public record FiyatlandirmaSonucu(FisFiyati fiyat, KantarFisi fis) {

    public FiyatlandirmaSonucu {
        Objects.requireNonNull(fiyat, "fiyat");
        Objects.requireNonNull(fis, "fis");
    }
}
