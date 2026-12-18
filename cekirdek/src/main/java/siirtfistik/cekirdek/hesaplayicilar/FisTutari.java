package siirtfistik.cekirdek.hesaplayicilar;

import java.util.Objects;
import siirtfistik.cekirdek.degerler.Para;

/** Ödemeye giren bir fişin tutarı (FisFiyati'ndan; fiş başına yuvarlanmış, S9). */
public record FisTutari(long fisId, Para tutar) {

    public FisTutari {
        Objects.requireNonNull(tutar, "tutar");
    }
}
