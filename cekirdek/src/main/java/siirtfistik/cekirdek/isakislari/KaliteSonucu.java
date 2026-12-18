package siirtfistik.cekirdek.isakislari;

import java.util.Objects;
import siirtfistik.cekirdek.model.KaliteAnalizi;
import siirtfistik.cekirdek.model.KantarFisi;

/** Kalite iş akışının sonucu: eklenen analiz ve durumu ilerlemiş fiş (iki model değişti). */
public record KaliteSonucu(KaliteAnalizi analiz, KantarFisi fis) {

    public KaliteSonucu {
        Objects.requireNonNull(analiz, "analiz");
        Objects.requireNonNull(fis, "fis");
    }
}
