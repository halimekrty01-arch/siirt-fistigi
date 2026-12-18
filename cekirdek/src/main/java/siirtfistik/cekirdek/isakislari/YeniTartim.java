package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Agirlik;

/**
 * Kantar formundan gelen girdi. Brüt ve dara zaten {@link Agirlik}'tır (metni
 * sayıya çevirmek api'nin işi); kurallar {@link KantarTartimi}'nde denetlenir.
 * plakaVeyaPartiNo boş ya da null ise "girilmedi" demektir.
 */
public record YeniTartim(long ureticiId, Agirlik brut, Agirlik dara, String plakaVeyaPartiNo) {

    public YeniTartim {
        Objects.requireNonNull(brut, "brut");
        Objects.requireNonNull(dara, "dara");
    }
}
