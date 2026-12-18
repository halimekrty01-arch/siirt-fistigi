package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.KantarFisi;

/**
 * Tartım iş akışının sonucu.
 *
 * @param ayniGunOncekiTartimSayisi bu fişten önce aynı üreticinin aynı gün kaç
 *        tartımı vardı. Ekran buna bakarak "müşteri onayına tabi" notunu
 *        gösterir (VARSAYIM S15).
 */
public record TartimSonucu(KantarFisi fis, int ayniGunOncekiTartimSayisi) {

    public TartimSonucu {
        Objects.requireNonNull(fis, "fis");
    }
}
